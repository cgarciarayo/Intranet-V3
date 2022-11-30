package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import es.futurespace.intranet.utils.rentabilidad.RentabilidadUtil;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMethod;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.*;

/**
 * Servicio de rentabilidad.
 */
@Service
public class RentabilidadServiceImpl implements RentabilidadService {

    private static final Logger errorLog = FsLogManager.getErrorLog();

    private static final Logger log = FsLogManager.getLogger(RentabilidadServiceImpl.class);

    private final EstadosRentabilidadService estadosRentabilidadService;

    private final EjecucionesService ejecucionesService;

    private final EjecucionesRepository ejecucionesRepository;

    private final RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    /**
     * Instancia un nuevo servicio de rentabilidad
     *
     * @param estadosRentabilidadService      Servicio de estados de rentabilidad
     * @param ejecucionesService              Servicio de ejecuciones
     * @param ejecucionesRepository           Repositorio de ejecuciones
     * @param rtEstadosRentabilidadRepository Respositorio de estados de rentabilidad
     */
    @Autowired
    public RentabilidadServiceImpl(EstadosRentabilidadService estadosRentabilidadService,
                                   EjecucionesService ejecucionesService,
                                   EjecucionesRepository ejecucionesRepository,
                                   RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository) {

        this.estadosRentabilidadService = estadosRentabilidadService;
        this.ejecucionesService = ejecucionesService;
        this.ejecucionesRepository = ejecucionesRepository;
        this.rtEstadosRentabilidadRepository = rtEstadosRentabilidadRepository;
    }

    //////////////////////////////////////////////ACTUALIZACIÓN DATOS RENTABILIDAD//////////////////////////////////////

    /**
     * Método que guarda los datos de ejecución de un proyecto y recalcula su rentabilidad actual final
     *
     * @param ejecucionesProyectoDTO datos de ejecución del proyecto a actualizar
     * @param valorOferta            calor de oferta del proyecto a actualizar
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEjecucionesAndUpdateRentabilidad(EjecucionesProyectoDTO ejecucionesProyectoDTO, Double valorOferta) throws IntranetException {
        double costeTotalProyecto = ejecucionesProyectoDTO.getCosteTotal().values().stream().mapToDouble(f -> f).sum();

        if ((((valorOferta - costeTotalProyecto) / valorOferta) * 100) < -200) {
            throw new IntranetException(ErroresEnum.RENTABILITY_TOO_LOW);
        } else {
            this.ejecucionesService.revisarGuardarEjecuciones(ejecucionesProyectoDTO);
            this.estadosRentabilidadService.updateRentabilidadActualFinal(ejecucionesProyectoDTO.getIdProyecto());
        }
    }


    /**
     * Método que guarda los estados de rentabilidad de un proyecto y actualiza su distribución de ingresos y costes
     *
     * @param idProyecto                 id del proyecto a actualizar
     * @param valorOferta                valor de la oferta del proyecto
     * @param rentabilidadInicial        porcentaje de rentabilidad incial del proyecto
     * @param rentabilidadMinimaObjetivo porcentaje de rentabilidad mínima objetivo del proyecto
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEstadosRentabilidadAndUpdateDistribucionesAndCostes(Integer idProyecto, Double valorOferta,
                                                                        Double rentabilidadInicial,
                                                                        Double rentabilidadMinimaObjetivo) throws IntranetException {

        this.estadosRentabilidadService.saveEstadosOferta(idProyecto, valorOferta, rentabilidadInicial, rentabilidadMinimaObjetivo);
        this.ejecucionesService.actualizarDistribucionIngresos(idProyecto);
        this.estadosRentabilidadService.updateRentabilidadActualFinal(idProyecto);
    }

    /**
     * Método para calcular (ingresos - gastos) del proyecto pasado por parámetro
     *
     * @param idProyecto id del proyecto hijo
     * @return BigDecimal de (ingresos - gastos) del hijo pasado por parámetro
     */
    public BigDecimal ingresosMenosGastos(Integer idProyecto) {
        //Variables para el gasto total del proyecto y los ingresos
        BigDecimal gastos, ingresos;
        try {
            //Obtenemos los costes por puesto: 0:specialist, 1:pl, 2:developer, 3:designer, 4:becario
            List<BigDecimal> costesPuesto = ejecucionesService.getCostePuestosMedio(idProyecto);
            //Obtenemos los ingresos que corresponen al valor Oferta
            ingresos = rtEstadosRentabilidadRepository.getValorOfertaNotNull(idProyecto);
            if (ingresos == null) {
                ingresos = new BigDecimal(0);
            }
            log.info("[ingresosMenosGastos] Ingresos del hijo: [{}] son: [{}]", idProyecto, ingresos);

            gastos = obtenerGastos(idProyecto, costesPuesto);
        } catch (Exception e) {
            String userLoggedIn = SecurityUtils.getCurrentUserLogin();
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

        log.info("[ingresosMenosGastos]" + "Gastos finales del hijo: [{}] son: [{}]", idProyecto, gastos);
        return ingresos.subtract(gastos);
    }

    private BigDecimal obtenerGastos(Integer idProyecto, List<BigDecimal> costesPuesto) {
        List<Integer> idsTipoCalRentabilidad = RentabilidadUtil.obtenerIdsTipoCalRentabilidad();

        BigDecimal gastos = new BigDecimal(0);
        List<RtEjecuciones> horasPuestoOtrosCostes = rtEstadosRentabilidadRepository.
                findGastosByProyecto(idProyecto, idsTipoCalRentabilidad);

        for (RtEjecuciones gasto : horasPuestoOtrosCostes) {
            int idTipoCal = gasto.getIdTipoCalculoRentabilidad();
            if (idTipoCal == HORAS_OTROS.getIdTipoCal()) {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()).multiply(costesPuesto.get(0)));
            } else if (idTipoCal == HORAS_PL.getIdTipoCal()) {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()).multiply(costesPuesto.get(1)));
            } else if (idTipoCal == HORAS_DESIGNER.getIdTipoCal()) {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()).multiply(costesPuesto.get(2)));
            } else if (idTipoCal == HORAS_DEVELOPER.getIdTipoCal()) {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()).multiply(costesPuesto.get(3)));
            } else if (idTipoCal == OTROS_COSTES.getIdTipoCal()) {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()));
            } else if (idTipoCal == HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal()) {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()).multiply(costesPuesto.get(5)));
            } else if (idTipoCal == HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal()) {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()).multiply(costesPuesto.get(6)));
            } else if (idTipoCal == HORAS_ANALISTA_DATOS.getIdTipoCal()) {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()).multiply(costesPuesto.get(7)));
            } else if (idTipoCal == HORAS_ANALISTA_JR_DATOS.getIdTipoCal()) {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()).multiply(costesPuesto.get(8)));
            } else {
                gastos = gastos.add(BigDecimal.valueOf(gasto.getValor()).multiply(costesPuesto.get(4)));
            }
            log.info("[ingresosMenosGastos]" + "Gastos parciales del hijo: [{}] son: [{}]", idProyecto, gastos);
        }

        return gastos;
    }

    /**
     * Metodo para calcular la rentabilidad de los proyectos padre en funcion del los hijos
     */
    @Transactional(rollbackFor = Exception.class)
    public void getProyectosHijosToUpdateProyectoPadre() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getProyectosHijosToUpdateProyectoPadre", userLoggedIn);
        List<PrProyectos> proyectosActualizarPadre;
        List<Integer> proyectosActualizarRent;
        BigDecimal cero = new BigDecimal(0);
        Integer userUidCia = 0;
        try {
            proyectosActualizarRent = ejecucionesRepository.getProyectosUpdateRent();
            for (int idProyecto : proyectosActualizarRent) {
                RtEstadosRentabilidad estadosRentabilidad;
                estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
                BigDecimal ingresosMenosGastos = this.ingresosMenosGastos(idProyecto);
                if (estadosRentabilidad != null && ingresosMenosGastos != null) {
                    BigDecimal valorOferta = estadosRentabilidad.getValorOferta();
                    if (valorOferta != null) {
                        if (!valorOferta.equals(cero) && !ingresosMenosGastos.equals(cero)) {
                            BigDecimal rentFinal = ingresosMenosGastos.divide(valorOferta, 4, RoundingMode.HALF_DOWN);
                            rentFinal = rentFinal.multiply(new BigDecimal(100));
                            if (rentFinal.compareTo(new BigDecimal(1000)) < 0 && rentFinal.compareTo(new BigDecimal(-1000)) > 0) {
                                estadosRentabilidad.setRentabilidadActualFinal(rentFinal);
                                rtEstadosRentabilidadRepository.save(estadosRentabilidad);
                            }
                        }
                    }
                }
            }
            proyectosActualizarPadre = rtEstadosRentabilidadRepository.getProyectosRent();
            for (PrProyectos p : proyectosActualizarPadre) {
                if (p.getIdProyectoPadre() != 0) {
                    this.calcularRentabilidadPadre(p, userUidCia);
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Metodo que calcula la rentabilidad del proyecto padre
     * @param p - proyecto
     * @param userUidCia - idCia del usuario
     */
    private void calcularRentabilidadPadre(PrProyectos p, Integer userUidCia) {
        log.info("[rentabilidadPadre] Inicio Calculo Rentabilidad Final: [{}]", p.getIdProyecto());
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - rentabilidadPadre", userLoggedIn, RequestMethod.GET);
        try {
            int idPadre = p.getIdProyectoPadre();

            //Variable para la rentabilidad final del padre
            BigDecimal rentFinalPadre = new BigDecimal(0);
            List<RtEstadosRentabilidad> hijos;

            // Obtengo RtEstadoRentabilidad del padre
            RtEstadosRentabilidad padre = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idPadre);
            if (padre != null) {
                //Obtengo el valor Oferta del padre
                BigDecimal ofertaPadre = padre.getValorOferta();
                //Obtengo la rentabilidad Actual-Final del padre
                BigDecimal rentabilidadPadre = padre.getRentabilidadActualFinal();
                //Obtengo el valor oferta de los hijos
                hijos = rtEstadosRentabilidadRepository.getRtEstadosRentHijos(idPadre);
                //Me creo dos variables auxiliares para la media de la rentabilidad
                BigDecimal ofertaHijosTotal = rtEstadosRentabilidadRepository.getValorOferta(p.getIdProyecto());
                for (RtEstadosRentabilidad r : hijos) {
                    if (!r.getIdProyecto().equals(p.getIdProyecto())) {
                        ofertaHijosTotal = ofertaHijosTotal.add(r.getValorOferta());
                    }
                }
                log.info("[rentabilidadPadre] Oferta del padre: [{}] Oferta hijos: [{}]", ofertaPadre, ofertaHijosTotal);

                //Si no es igual la suma de ofertas de hijos a la del padre y además el padre tiene rentabilidad final en BDD, se elimina dato
                if (!ofertaHijosTotal.equals(ofertaPadre) && rentabilidadPadre != null) {
                    padre.setRentabilidadActualFinal(null);
                    rtEstadosRentabilidadRepository.updateEstadosRent(padre.getIdProyecto(), padre.getValorOferta(),
                            padre.getRentabilidadMinimaObjetivo(), padre.getRentabilidadInicial(), padre.getRentabilidadActualFinal(),
                            userUidCia);
                }

                //Si la suma de ofertas de hijos es igual a la del padre se realiza el cálculo de la rentabilidad del padre
                if (ofertaHijosTotal.equals(ofertaPadre)) {
                    log.info("[rentabilidadPadre] Oferta hijos == oferta Padre: [{}]", ofertaPadre);
                    //Recorro la lista de hijos para obtener (ingresos - gastos) y sumarlo a la rentabilidad del padre
                    for (RtEstadosRentabilidad hijo : hijos) {
                        BigDecimal rentabilidadHijo = this.ingresosMenosGastos(hijo.getIdProyecto());
                        log.info("[rentabilidadPadre]" + "Ingresos-gastos del hijo: [{}] es: [{}]", hijo.getProyecto(), rentabilidadHijo);
                        rentFinalPadre = rentFinalPadre.add(rentabilidadHijo);
                    }
                    rentFinalPadre = rentFinalPadre.divide(ofertaPadre, 4, RoundingMode.HALF_UP);
                    rentFinalPadre = rentFinalPadre.multiply(new BigDecimal(100));
                    log.info("[rentabilidadPadre] Rentabilidad del padre: [{}]", padre.getIdProyecto());
                    //Guardo la rentabilidad Actual-Final del padre en BDD
                    if (rentFinalPadre.compareTo(new BigDecimal(1000)) < 0 && rentFinalPadre.compareTo(new BigDecimal(-1000)) > 0) {
                        padre.setRentabilidadActualFinal(rentFinalPadre);
                        rtEstadosRentabilidadRepository.updateEstadosRent(padre.getIdProyecto(), padre.getValorOferta(),
                                padre.getRentabilidadMinimaObjetivo(), padre.getRentabilidadInicial(), padre.getRentabilidadActualFinal(),
                                userUidCia);
                    }
                }
            }
        } catch (Exception e) {
            log.error(e);
            errorLog.error("[rentabilidadPadre] {}", Utilities.printStackTrace(e));
            throw e;

        }
        log.info("Fin Calculo Rentabilidad Final: [{}]", p.getIdProyecto());
    }

    @Override
    public void deleteEjecution(List<Date> meses, Integer idProyecto) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - deleteEjectuion", userLoggedIn);
        ejecucionesRepository.deleteEjecucionesByIdProyectoAndMonth(idProyecto, meses);
    }

}
