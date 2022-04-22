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
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static es.futurespace.intranet.utils.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.*;

@Service
public class RentabilidadServiceImpl implements RentabilidadService {

    private final Logger errorLog = FsLogManager.getErrorLog();

    private static final Logger log = FsLogManager.getLogger(RentabilidadServiceImpl.class);

    private final EstadosRentabilidadService estadosRentabilidadService;

    private final EjecucionesService ejecucionesService;

    private final EjecucionesRepository ejecucionesRepository;

    private final RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    @Autowired
    public RentabilidadServiceImpl(EstadosRentabilidadService estadosRentabilidadService,
                                   EjecucionesService ejecucionesService,
                                   EjecucionesRepository ejecucionesRepository, RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository) {
        this.estadosRentabilidadService = estadosRentabilidadService;
        this.ejecucionesService = ejecucionesService;
        this.ejecucionesRepository = ejecucionesRepository;
        this.rtEstadosRentabilidadRepository = rtEstadosRentabilidadRepository;
    }

    //////////////////////////////////////////////ACTUALIZACIÓN DATOS RENTABILIDAD//////////////////////////////////////

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEjecucionesAndUpdateRentabilidad(EjecucionesProyectoDTO ejecucionesProyectoDTO, Double valorOferta) throws IntranetException{
        double costeTotalProyecto = ejecucionesProyectoDTO.getCosteTotal().values().stream().mapToDouble(f -> f).sum();

        if ((((valorOferta - costeTotalProyecto) / valorOferta) * 100) < -200){
            throw new IntranetException(ErroresEnum.RENTABILITY_TOO_LOW);
        }

        else{
            this.ejecucionesService.saveEjecuciones(ejecucionesProyectoDTO);
            this.estadosRentabilidadService.updateRentabilidadActualFinal(ejecucionesProyectoDTO.getIdProyecto());
        }


    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEstadosRentabilidadAndUpdateDistribucionesAndCostes(Integer idProyecto, Double valorOferta,
                                                                        Double rentabilidadInicial,
                                                                        Double rentabilidadMinimaObjetivo) throws IntranetException{

        this.estadosRentabilidadService.saveEstadosOferta(idProyecto,valorOferta,rentabilidadInicial,rentabilidadMinimaObjetivo);
        this.ejecucionesService.updateDistribucionIngresos(idProyecto);
        this.estadosRentabilidadService.updateRentabilidadActualFinal(idProyecto);
    }

    /**
     * Método para calcular (ingresos - gastos) del proyecto pasado por parámetro
     * @param idProyecto el id del proyecto hijo
     * @return BigDecimal de (ingresos - gastos) del hijo pasado por parámetro
     */
    public BigDecimal ingresosMenosGastos(Integer idProyecto){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        //Variable para el gasto total del proyecto
        BigDecimal gastos = new BigDecimal(0);
        BigDecimal ingresos;
        try {
            //Obtenemos los costes por puesto: 0:specialist, 1:pl, 2:developer, 3:designer, 4:becario
            List<BigDecimal> costesPuesto = ejecucionesService.getCostePuestosMedio(idProyecto);
            //Obtenemos los ingresos que corresponen al valor Oferta
            ingresos = rtEstadosRentabilidadRepository.getValorOfertaNotNull(idProyecto);
            if(ingresos == null){
                ingresos = new BigDecimal(0);
            }
            log.info("[ingresosMenosGastos] Ingresos del hijo: [{}] son: [{}]", idProyecto, ingresos);
            //Obtenemos los gastos: horas por puesto y otros costes
            List<Integer> idsTipoCalRentabilidad = new ArrayList<>();

            idsTipoCalRentabilidad.add(HORAS_OTROS.getIdTipoCal());
            idsTipoCalRentabilidad.add(HORAS_PL.getIdTipoCal());
            idsTipoCalRentabilidad.add(HORAS_DESIGNER.getIdTipoCal());
            idsTipoCalRentabilidad.add(HORAS_DEVELOPER.getIdTipoCal());
            idsTipoCalRentabilidad.add(HORAS_OTROS.getIdTipoCal());
            idsTipoCalRentabilidad.add(HORAS_BECARIO.getIdTipoCal());

            List<RtEjecuciones> horasPuestoOtrosCostes = rtEstadosRentabilidadRepository.findGastosByProyecto(idProyecto, idsTipoCalRentabilidad);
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
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

        log.info("[ingresosMenosGastos]"+"Gastos finales del hijo: [{}] son: [{}]", idProyecto, gastos);
        return ingresos.subtract(gastos);
    }

    @Transactional(rollbackFor = Exception.class)
    @Scheduled(cron = "${integracion.rentabilidad.rentabilidadPadre}")
    public void getProyectosHijosToUpdateProyectoPadre(){
        List<PrProyectos> proyectosActualizarPadre;
        List<Integer> proyectosActualizarRent;
        BigDecimal cero = new BigDecimal(0);
        Integer userUidCia = 0;
        try{
            proyectosActualizarRent = ejecucionesRepository.getProyectosUpdateRent();
            for(int idProyecto : proyectosActualizarRent){
                RtEstadosRentabilidad estadosRentabilidad;
                estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
                BigDecimal ingresosMenosGastos = this.ingresosMenosGastos(idProyecto);
                if(estadosRentabilidad != null && ingresosMenosGastos!=null) {
                    BigDecimal valorOferta = estadosRentabilidad.getValorOferta();
                    if (valorOferta != null){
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
            for(PrProyectos p : proyectosActualizarPadre){
                if(p.getIdProyectoPadre() != 0){
                    this.rentabilidadPadre(p, userUidCia);
                }
            }
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

    }

    public void rentabilidadPadre(PrProyectos p, Integer userUidCia){
        log.info("[rentabilidadPadre] Inicio Calculo Rentabilidad Final: [{}]", p.getIdProyecto());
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
                        log.info("[rentabilidadPadre]"+"Ingresos-gastos del hijo: [{}] es: [{}]", hijo.getProyecto(), rentabilidadHijo);
                        rentFinalPadre = rentFinalPadre.add(rentabilidadHijo);
                    }
                    rentFinalPadre = rentFinalPadre.divide(ofertaPadre, 4, RoundingMode.HALF_UP);
                    rentFinalPadre = rentFinalPadre.multiply(new BigDecimal(100));
                    log.info("[rentabilidadPadre] Rentabilidad del padre: [{}]", padre.getIdProyecto());
                    //Guardo la rentabilidad Actual-Final del padre en BDD
                    if(rentFinalPadre.compareTo(new BigDecimal(1000)) < 0 && rentFinalPadre.compareTo(new BigDecimal(-1000)) > 0){
                        padre.setRentabilidadActualFinal(rentFinalPadre);
                        rtEstadosRentabilidadRepository.updateEstadosRent(padre.getIdProyecto(), padre.getValorOferta(),
                                padre.getRentabilidadMinimaObjetivo(), padre.getRentabilidadInicial(), padre.getRentabilidadActualFinal(),
                                userUidCia);
                    }
                }
            }
        }
        catch(Exception e){
            log.error(e);
            errorLog.error("[rentabilidadPadre] {}", Utilities.printStackTrace(e));
            throw e;

        }
        log.info("Fin Calculo Rentabilidad Final: [{}]", p.getIdProyecto());
    }





    ////////////////////////////////////////////////ESTADOS RENTABILIDAD//////////////////////////////////////////////////////
//
////    @Override
////    public BigDecimal updateValorOferta(Integer idProyecto, BigDecimal valorOferta, String userLoggedIn) throws IntranetException {
////        try{
////            idEstadoProyecto = proyectoRepository.findProyectoById(idProyecto).getEstadoproyecto();
////            if (idEstadoProyecto == estadoPropuesta && (filtroRol == rolRC || filtroRol == rolAdmin)){
////                RtEstadosRentabilidad estadoRentabilidadProyecto = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
////                estadoRentabilidadProyecto.setValorOferta(valorOferta);
////                rtEstadosRentabilidadRepository.save(estadoRentabilidadProyecto);
////            }
////            return valorOferta;
////        } catch (Exception e){
////            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
////            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
////            throw e;
////        }
////    }
//
////    @Override
////    public BigDecimal updateRentMinObjetivo(Integer idProyecto, BigDecimal rentMinObjetivo, String userLoggedIn) throws IntranetException{
////        try{
////            idEstadoProyecto = proyectoRepository.findProyectoById(idProyecto).getEstadoproyecto();
////            boolean correctRol = SecurityUtils.isCurrentUserInRole(RolesEnum.ROLE_ADMIN.getNombre());
////            if (idEstadoProyecto == estadoPropuesta && correctRol){
////                RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
////                estadosRentabilidad.setRentabilidadMinimaObjetivo(rentMinObjetivo);
////                rtEstadosRentabilidadRepository.save(estadosRentabilidad);
////            }
////            return null;
////        } catch (Exception e){
////            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
////            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
////            throw e;
////        }
////    }
//
//    /**
//     * Metodo para obtener los datos de la estados de rentabilidad de un proyecto por su id
//     * @param idProyecto - ide del proyecto
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
//     */
//    public RtEstadosRentabilidad getEstadosRentabilidadProyecto(Integer idProyecto, String userLoggedIn) {
//        try{
//            String trid = SecurityUtils.getCurrentUserLogin();
//            log.info("[{}] - getDatosAsignarNuevoPadre", trid);
//
//            return rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
//        }  catch (Exception e){
//            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//
//    /**
//     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo. Tambien devuelve si es padre o hijo
//     * @param idProyecto - Id del proyecto
//     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
//     */
//    public List<Object> getValorOfertaDisponiblePadre(Integer idProyecto) {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getPadre", trid);
//        BigDecimal ofertaDisponible = null;
//        //Compruebo si el proyecto es padre
//        boolean esPadre = proyectoRepository.isProyectFather(idProyecto.intValue());
//        //Compruebo si el proyecto es hijo
//        boolean esHijo = proyectoRepository.isProyectHijo(idProyecto.intValue());
//        if(esHijo){
//            Integer idProyectoPadre = proyectoRepository.getPadre(idProyecto.intValue());
//            ofertaDisponible = rtEstadosRentabilidadRepository.getValorOfertaPadre(idProyectoPadre);
//            List<Integer> hijos = proyectoRepository.getProyectosHijos(idProyectoPadre);
//            for(Integer id : hijos){
//                if(id != idProyecto){
//                    BigDecimal ofertaHijo = rtEstadosRentabilidadRepository.getValorOfertaPadre(id);
//                    if(ofertaHijo != null && ofertaDisponible != null){
//                        ofertaDisponible = ofertaDisponible.subtract(ofertaHijo);
//                    }
//                }
//            }
//        }
//        List<Object> ofertaDisponibleProyecto = new ArrayList<>();
//        ofertaDisponibleProyecto.add(esPadre);
//        ofertaDisponibleProyecto.add(esHijo);
//        ofertaDisponibleProyecto.add(ofertaDisponible);
//        return ofertaDisponibleProyecto;
//    }
//
//    /**
//     *  Metodo que se utiliza para guardar o editar los estados de rentabilidad de un proyecto
//     * @ Return devuelve una lista del tipo correo con los correos que tiene que mandar el servicio de envio de correos*/
//    @Transactional(rollbackFor = Exception.class)
////    @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_RESP_COMERCIAL, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_ADMINIQA')")
//    public List<Mail> saveEstadosRentabilidad(Integer idProyecto, RtEstadosRentabilidad estadosRentabilidad,
//                                              Boolean cambioEstado, String userLoggedIn) throws IntranetException {
//        Integer idCiaUsuario = SecurityUtils.getCurrentUserUidCia();
//        List<Mail> correos = new ArrayList<>();
//        PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
//        BigDecimal valOfer = estadosRentabilidad.getValorOferta();
//        BigDecimal rentMinObjetivo = estadosRentabilidad.getRentabilidadMinimaObjetivo();
//        BigDecimal rentInicial = estadosRentabilidad.getRentabilidadInicial();
//        BigDecimal rentActualFinal = estadosRentabilidad.getRentabilidadActualFinal();
//
//
//        try {
//            //Rellenamos el usuario que da de alta el estado de rentabilidad o que lo modifica
//            RtEstadosRentabilidad estadoRent = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(proyecto.getIdProyecto());
//            if (estadoRent == null) {
//                estadosRentabilidad.setIdProyecto(idProyecto);
//                estadosRentabilidad.setIdCiaUsuarioAlta(idCiaUsuario);
//                rtEstadosRentabilidadRepository.save(estadosRentabilidad);
//            } else {
//                rtEstadosRentabilidadRepository.updateEstadosRent(idProyecto, rentMinObjetivo, rentInicial,
//                        rentActualFinal, idCiaUsuario);
//            }
//        } catch (Exception e) {
//            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
//            throw new IntranetException(ErroresEnum.RenEjecucionDataValidation);
//        }
//        try {
////            if(null != proyecto){
//                EmEmpleados responsableCM = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRC());
//                EmEmpleados responsablePR = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRT());
//                //Envío de mail a Admin en el caso de que la rentabilidad del proyecto haya bajado en relación
//                //a la rentabilidad mínima objetivo
//                if(rentMinObjetivo != null && rentActualFinal != null){
//                    if(rentActualFinal.compareTo(rentMinObjetivo) < 0){
//                        correos.add(new Mail(env.getProperty("mail.rrhh"),
//                                "",
//                                "Rentabilidad del proyecto " +proyecto.getIdProyecto()+" - "+proyecto.getNombre(),
//                                "La rentabilidad ("+estadosRentabilidad.getRentabilidadActualFinal()
//                                        + "%) del proyecto "+proyecto.getNombre()
//                                        +" con ID: " +proyecto.getIdProyecto()+", cuyos responsables son "
//                                        +responsableCM.getNombre()+" "+responsableCM.getPrimerApellido()
//                                        +" "+responsableCM.getSegundoApellido()+" y "
//                                        +responsablePR.getNombre()+" "+responsablePR.getPrimerApellido()
//                                        +responsablePR.getSegundoApellido()
//                                        +", es inferior a la Rentabilidad Mínima Objetivo: "
//                                        +estadosRentabilidad.getRentabilidadMinimaObjetivo()+"%"));
//                    }
//                    if(rentActualFinal.compareTo(rentMinObjetivo) < 0 && responsablePR.getIdEmpleado().equals(idCiaUsuario)){
//                        correos.add(new Mail(responsableCM.getEmail(),
//                                "",
//                                "Rentabilidad del proyecto " +proyecto.getIdProyecto()+" - "+proyecto.getNombre(),
//                                "La rentabilidad ("+estadosRentabilidad.getRentabilidadActualFinal()
//                                        +"%) del proyecto "
//                                        +proyecto.getNombre()+" con ID: " +proyecto.getIdProyecto()
//                                        +", es inferior a la Rentabilidad Mínima Objetivo: "
//                                        +estadosRentabilidad.getRentabilidadMinimaObjetivo()+"%"));
//                    }
//                }
//                if(cambioEstado){
//                    CtEstadosProyecto estadoProyecto = estadosProyectoRepository.getEstadoProyectoById(proyecto.getIdProyecto());
//                    String textSubject = String.format(MailConstants.CAMBIO_ESTADO_SUBJECT, proyecto.getIdProyecto(), proyecto.getNombre());
//                    String textBody = String.format(MailConstants.CAMBIO_ESTADO_BODY, proyecto.getIdProyecto(), proyecto.getNombre(), estadoProyecto.getNombre());
//
//                    correos.add(new Mail(responsablePR.getEmail(), "", textSubject, textBody));
//                }
////            }
////            else{
////                log.info(ErroresEnum.SendingMailError.getValue());
////                throw new IntranetException(ErroresEnum.SendingMailError);
////            }
//        } catch (Exception ex) {
//            log.info(ErroresEnum.SendingMailError.getValue());
//            throw new IntranetException(ErroresEnum.SendingMailError);
//        }
//        return correos;
//    }
//
//    /**
//     * Método que calcula la Rentabilidad Actual-Final de un proyecto padre al pasarle por parámetro uno de sus hijos
//     * @param proyectoDTO PanelProyectoDTO de un proyecto hijo
//     * @return lista de Mail enviado al proyecto padre en el caso de que aún no se haya actualizado su Rentabilidad
//     * Actual-Final
//     */
//    public List<Mail> rentabilidadActualFinalPadre(PanelProyectoDTO proyectoDTO){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - rentabilidadActualFinalPadre", trid);
//
//        List<Mail> correos = new ArrayList<>();
//        Integer idPadre = proyectoDTO.getProyecto().getIdProyectoPadre();
//        //Variable para la rentabilidad final del padre
//        BigDecimal rentFinalPadre = new BigDecimal(0);
//        List<RtEstadosRentabilidad> hijos;
//        RtEstadosRentabilidad hijoBDD = null;
//        // Obtengo RtEstadoRentabilidad del padre
//        RtEstadosRentabilidad padre = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(Math.toIntExact(idPadre));
//        //Obtengo el valor Oferta del padre
//        BigDecimal ofertaPadre = padre.getValorOferta();
//        //Obtengo la rentabilidad Actual-Final del padre
//        BigDecimal rentabilidadPadre = padre.getRentabilidadActualFinal();
//        //Obtengo el valor oferta de los hijos
//        hijos = rtEstadosRentabilidadRepository.getRtEstadosRentHijos(idPadre);
//        //Me creo dos variables auxiliares para la media de la rentabilidad
//        BigDecimal ofertaHijosTotal = proyectoDTO.getEstadosRentabilidad().getValorOferta();
//        for(RtEstadosRentabilidad r : hijos){
//            if(!r.getIdProyecto().equals(proyectoDTO.getProyecto().getIdProyecto())){
//                ofertaHijosTotal = ofertaHijosTotal.add(r.getValorOferta());
//            }
//            else{
//                hijoBDD = r;
//            }
//        }
//        //Si no es igual la suma de ofertas de hijos a la del padre y además el padre tiene rentabilidad final en BDD, se elimina dato
//        if(!ofertaHijosTotal.equals(ofertaPadre) && rentabilidadPadre != null){
//            padre.setRentabilidadActualFinal(null);
//            rtEstadosRentabilidadRepository.save(padre);
//        }
//        //Si la suma de ofertas de hijos es igual a la del padre se realiza el cálculo de la rentabilidad del padre
//        if(ofertaHijosTotal.equals(ofertaPadre)){
//            //Recorro la lista de hijos para obtener (ingresos - gastos) y sumarlo a la rentabilidad del padre
//            for(RtEstadosRentabilidad hijo : hijos){
//                BigDecimal rentabilidadHijo = rentabilidadService.ingresosMenosGastos(hijo.getIdProyecto());
//                rentFinalPadre = rentFinalPadre.add(rentabilidadHijo);
//            }
//            rentFinalPadre = rentFinalPadre.divide(ofertaPadre,4, RoundingMode.HALF_UP);
//            rentFinalPadre = rentFinalPadre.multiply(new BigDecimal(100));
//            //Guardo la rentabilidad Actual-Final del padre en BDD
//            padre.setRentabilidadActualFinal(rentFinalPadre);
//            rtEstadosRentabilidadRepository.save(padre);
//        }
//        if(hijoBDD != null) {
//            if (!hijoBDD.getValorOferta().equals(proyectoDTO.getEstadosRentabilidad().getValorOferta()) && !ofertaHijosTotal.equals(ofertaPadre)) {
//                Integer idCiaDirector = proyectoDTO.getProyecto().getProyectoPadre().getUnidadEjecucion().getIdCiaDirector();
//                EmEmpleados directorUnidadEjecucion = empleadosRepository.findByIdCiaEmpleado(idCiaDirector);
//                String textSubject = String.format(MailConstants.RENTABILIDAD_PADRE_SUBJECT, proyectoDTO.getProyecto().getIdProyectoPadre(),
//                        proyectoDTO.getProyecto().getProyectoPadre().getNombre());
//                String textBody = String.format(MailConstants.RENTABILIDAD_PADRE_BODY, proyectoDTO.getProyecto().getIdProyectoPadre(),
//                        proyectoDTO.getProyecto().getProyectoPadre().getNombre());
//                correos.add(new Mail(directorUnidadEjecucion.getEmail(), proyectoDTO.getProyecto().getProyectoPadre().getResponsableComercial().getEmail(),
//                        textSubject, textBody));
//            }
//        } else if(!ofertaHijosTotal.equals(ofertaPadre)){
//            Integer idCiaDirector = proyectoDTO.getProyecto().getProyectoPadre().getUnidadEjecucion().getIdCiaDirector();
//            EmEmpleados directorUnidadEjecucion = empleadosRepository.findByIdCiaEmpleado(idCiaDirector);
//            String textSubject = String.format(MailConstants.RENTABILIDAD_PADRE_SUBJECT, proyectoDTO.getProyecto().getIdProyectoPadre(),
//                    proyectoDTO.getProyecto().getProyectoPadre().getNombre());
//            String textBody = String.format(MailConstants.RENTABILIDAD_PADRE_BODY, proyectoDTO.getProyecto().getIdProyectoPadre(),
//                    proyectoDTO.getProyecto().getProyectoPadre().getNombre());
//            correos.add(new Mail(directorUnidadEjecucion.getEmail(), proyectoDTO.getProyecto().getProyectoPadre().getResponsableComercial().getEmail(),
//                    textSubject, textBody));
//        }
//
//        return correos;
//    }
//
//
////////////////////////////////////////////////////////EJECUCIÓN/////////////////////////////////////////////////////////
//
//    /**
//     * Metodo para obtener los datos de la ejecucion de rentabilidad de un proyecto por su id
//     * @param idProyecto - ide del proyecto
//     * @param userLoggedIn usuario persistido en sesión
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
//     */
//    @Override
//    public List<RtEjecuciones> getEjecuciones(Integer idProyecto, String userLoggedIn) throws IntranetException{
//        try{
//            return rtEjecucionesRepository.getDatosEjecucionByIdProyecto(idProyecto);
//        } catch (Exception e){
//            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//
//    /**
//     *  Metodo que devuelve las fechas para la tabla de ejecucion cuando se amplia la fecha fin de proyecto
//     * @param fInicio - fecha de inicio
//     * @param fFin - fecha de fin
//     * @return - Lista de dias
//     */
//    public List<Object[]> periodoFechaFinAmpliada(String fInicio, String fFin) {
//        ArrayList<Date> diasLista = new ArrayList<>();
//        ArrayList<Date> diasOLista = new ArrayList<>();
//        ArrayList<Boolean> diasdLista = new ArrayList<>();
//        ArrayList<Boolean> diasdELista = new ArrayList<>();
//        int contAux = 0;
//        int contAux1 = 0;
//        int contAux2 = 0;
//        int contAux3 = 0;
//
//        Date fechaInicio = java.sql.Date.valueOf(fInicio);
//        Date fechaFin = java.sql.Date.valueOf(fFin);
//
//        Calendar finicio = Calendar.getInstance();
//        finicio.setTime(fechaInicio);
//
//        Calendar ffin = Calendar.getInstance();
//        ffin.setTime(fechaFin);
//        int ultimoDiaMes = ffin.getActualMaximum(Calendar.DAY_OF_MONTH);
//        int anioFin = ffin.get(Calendar.YEAR);
//        int mesFin = ffin.get(Calendar.MONTH);
//        ffin.set(anioFin,mesFin,ultimoDiaMes);
//        Calendar fechaAux = Calendar.getInstance();
//        Calendar cActual = Calendar.getInstance();
//        cActual.set(Calendar.HOUR_OF_DAY, 0);
//        cActual.set(Calendar.MINUTE, 0);
//        cActual.set(Calendar.SECOND, 0);
//        cActual.set(Calendar.MILLISECOND, 0);
//        Date fechaActual = new Date(cActual.getTime().getTime());
//
//        while ((finicio.compareTo(ffin))<=0 ) {
//            fechaAux.setTime(fechaInicio);
//            fechaAux.add(Calendar.DAY_OF_YEAR, 1);
//
//            if ((finicio.get(Calendar.MONTH)+1) != (fechaAux.get(Calendar.MONTH)+1)) {
//                diasLista.add(fechaInicio);
//                diasOLista.add(fechaInicio);
//                diasdLista.add(false);
//                if((fechaInicio.compareTo(fechaActual))<0){
//                    diasdELista.add(true);
//                }
//                else{
//                    diasdELista.add(false);
//                }
//                finicio.add(Calendar.DAY_OF_YEAR, 1);
//                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
//            } else {
//                finicio.add(Calendar.DAY_OF_YEAR, 1);
//                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
//            }
//
//
//        }
//        diasdLista.add(true);
//        diasdELista.add(true);
//
//        int tamanyo = diasLista.size();
//        Date [] dias = new Date[tamanyo];
//        for(Date fecha : diasLista){
//            dias[contAux] = fecha;
//            contAux++;
//        }
//
//        tamanyo = diasOLista.size();
//        Date [] diasO = new Date[tamanyo];
//        for(Date fecha : diasOLista){
//            diasO[contAux1] = fecha;
//            contAux1++;
//        }
//
//        tamanyo = diasdLista.size();
//        Boolean [] d = new Boolean[tamanyo];
//        for(Boolean fecha : diasdLista){
//            d[contAux2] = fecha;
//            contAux2++;
//        }
//
//        tamanyo = diasdELista.size();
//        Boolean [] dE = new Boolean[tamanyo];
//        for(Boolean fecha : diasdELista){
//            dE[contAux3] = fecha;
//            contAux3++;
//        }
//
//
//        List<Object []> lista = new ArrayList<>();
//        lista.add(dias);
//        lista.add(diasO);
//        lista.add(d);
//        lista.add(dE);
//
//        return lista;
//    }
//
//    /**
//     *  Metodo que devuelve las fechas para la tabla de ejecucion
//     * @return - Lista de dias
//     */
//    public List<Object[]> getPeriodoEjecucion(Integer idP) {
//        String trid = SecurityUtils.getCurrentUserLogin();
////        log.info("[{}] {} - getPeriodo", trid, RequestMethod.GET);
//
//        ArrayList<Date> diasLista = new ArrayList<>();
//        ArrayList<Date> diasOLista = new ArrayList<>();
//        ArrayList<Boolean> diasdLista = new ArrayList<>();
//        ArrayList<Boolean> diasdELista = new ArrayList<>();
//        int contAux = 0;
//        int contAux1 = 0;
//        int contAux2 = 0;
//        int contAux3 = 0;
//
//
//        PrProyectos proyecto = proyectoRepository.findById(idP.intValue()).orElse(null);
//
//        Date fechaInicio = proyecto.getFechaInicio();
//        Calendar finicio = Calendar.getInstance();
//        finicio.setTime(fechaInicio);
//        Date fechaFin = proyecto.getFechaFin();
//        Calendar ffin = Calendar.getInstance();
//        ffin.setTime(fechaFin);
//        int ultimoDiaMes = ffin.getActualMaximum(Calendar.DAY_OF_MONTH);
//        int anioFin = ffin.get(Calendar.YEAR);
//        int mesFin = ffin.get(Calendar.MONTH);
//        ffin.set(anioFin,mesFin,ultimoDiaMes);
//        Calendar fechaAux = Calendar.getInstance();
//        Calendar cActual = Calendar.getInstance();
//        cActual.set(Calendar.HOUR_OF_DAY, 0);
//        cActual.set(Calendar.MINUTE, 0);
//        cActual.set(Calendar.SECOND, 0);
//        cActual.set(Calendar.MILLISECOND, 0);
//        Date fechaActual = new Date(cActual.getTime().getTime());
//
//        Calendar cMesSiguiente = Calendar.getInstance();
//        cMesSiguiente.set(Calendar.HOUR_OF_DAY, 0);
//        cMesSiguiente.set(Calendar.MINUTE, 0);
//        cMesSiguiente.set(Calendar.SECOND, 0);
//        cMesSiguiente.set(Calendar.MILLISECOND, 0);
//        cMesSiguiente.add(Calendar.MONTH, 1);
//        Date mesSiguiente = new Date(cMesSiguiente.getTime().getTime());
//
//        while ((finicio.compareTo(ffin))<=0 ) {
//            fechaAux.setTime(fechaInicio);
//            fechaAux.add(Calendar.DAY_OF_YEAR, 1);
//
//            if ((finicio.get(Calendar.MONTH)+1) != (fechaAux.get(Calendar.MONTH)+1)) {
//                diasLista.add(fechaInicio);
//                diasOLista.add(fechaInicio);
//                if((fechaInicio.compareTo(fechaActual))<0){
//                    diasdELista.add(true);
//                }
//                else{
//                    diasdELista.add(false);
//                }
//                if((fechaInicio.compareTo(mesSiguiente))<0){
//                    diasdLista.add(true);
//                }
//                else{
//                    diasdLista.add(false);
//                }
//                finicio.add(Calendar.DAY_OF_YEAR, 1);
//                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
//            } else {
//                finicio.add(Calendar.DAY_OF_YEAR, 1);
//                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
//            }
//
//
//        }
//        diasdLista.add(true);
//        diasdELista.add(true);
//
//        int tamanyo = diasLista.size();
//
//        Date [] dias = new Date[tamanyo];
//        for(Date fecha : diasLista){
//            dias[contAux] = fecha;
//            contAux++;
//        }
//
//        tamanyo = diasOLista.size();
//        Date [] diasO = new Date[tamanyo];
//        for(Date fecha : diasOLista){
//            diasO[contAux1] = fecha;
//            contAux1++;
//        }
//
//        tamanyo = diasdLista.size();
//        Boolean [] d = new Boolean[tamanyo];
//        for(Boolean fecha : diasdLista){
//            d[contAux2] = fecha;
//            contAux2++;
//        }
//
//        tamanyo = diasdELista.size();
//        Boolean [] dE = new Boolean[tamanyo];
//        for(Boolean fecha : diasdELista){
//            dE[contAux3] = fecha;
//            contAux3++;
//        }
//
//        List<Object []> lista = new ArrayList<>();
//        lista.add(dias);
//        lista.add(diasO);
//        lista.add(d);
//        lista.add(dE);
//
//        return lista;
//    }
//
//    /**
//     * Metodo para obtener los costes hora de los puestos de un proyecto utilizando la tabla historico y master
//     * @param idP - id del proyecto
//     * @return - Lista con los costes
//     */
//    public List<BigDecimal> getCosteHora(Integer idP) {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getCosteHora", trid);
//        Integer i =  idP.intValue();
//        java.util.Date fInicioProyecto = new Date(proyectoRepository.findFechaInicio(i).getTime());
//        List<Integer> idPuestos = new ArrayList<>();
//        idPuestos.add(PuestosEnum.SPECIALIST.getIdPuesto());
//        idPuestos.add(PuestosEnum.PROJECT_LEADER.getIdPuesto());
//        idPuestos.add(PuestosEnum.DESIGNER.getIdPuesto());
//        idPuestos.add(PuestosEnum.DEVELOPER.getIdPuesto());
//        idPuestos.add(PuestosEnum.BECARIO.getIdPuesto());
//        idPuestos.add(PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto());
//        idPuestos.add(PuestosEnum.ANALISTA_JUNIOR.getIdPuesto());
//        idPuestos.add(PuestosEnum.ANALISTA_DATOS.getIdPuesto());
//        idPuestos.add(PuestosEnum.ANALISTA_JUNIOR_DATOS.getIdPuesto());
//
//        List<BigDecimal> costesMedio = new ArrayList<>();
//        BigDecimal costeHora;
//
//        for(int idPuesto: idPuestos){
//            costeHora = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto,idPuesto);
//            if(costeHora != null){
//                costesMedio.add(costeHora);
//            }else{
//                costesMedio.add(puestosRepository.costeHoraByCategoria(idPuesto));
//            }
//        }
//
//        return costesMedio;
//    }
//
//    /**
//     * Método para guardar los datos de la tabla ejecucion RtEjecuciones del proyecto pasado por parámetro
//     * */
////    @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_RESP_COMERCIAL, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_ADMINIQA')")
//    @Transactional(rollbackFor = Exception.class)
//    public void saveRtEjecuciones(List<RtEjecuciones> ejecuciones, Integer idProyecto) throws IntranetException{
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - saveRtEjecuciones", trid);
//
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
////        int idProyecto = (int) idP;
//        try {
//            List<RtEjecuciones> ejecucionesBDD = rtEjecucionesRepository.findAllById(idProyecto);
//            List<RtEjecuciones> rentabilidadDTOBDD = new ArrayList<>();
//            List<RtEjecuciones> ejecucionesComunes = new ArrayList<>();
//            for(RtEjecuciones ej : ejecuciones){
//                java.sql.Date fMes = ej.getMes();
//                int idTipocal = ej.getIdTipoCalculoRentabilidad();
//                BigDecimal valor = ej.getValor();
//                //Rellenamos el usuario que da de alta el dato de la tabla oferta o que lo modifica
//                if( !rtEjecucionesRepository.datoEjecucionExist(idProyecto,idTipocal,fMes)) {
//                    int idUsuAlta = empleado.getIdCiaEmpleado();
//                    rtEjecucionesRepository.save(idProyecto,idTipocal, fMes,valor,idUsuAlta);
//                }else{
//                    int idUsuModi = empleado.getIdEmpleado();
////                    rtEjecucionesRepository.update(idProyecto,idTipocal,fMes,valor,idUsuModi);
//                }
//                for(RtEjecuciones ejBDD: ejecucionesBDD){
//                    if(!rentabilidadDTOBDD.contains(ejBDD)) {
//                        rentabilidadDTOBDD.add(ejBDD);
//                    }
//                    if(ej.getMes().equals(ejBDD.getMes())  && ej.getIdTipoCalculoRentabilidad().equals(ejBDD.getIdTipoCalculoRentabilidad())){
//                        ejecucionesComunes.add(ejBDD);
//                    }
//                }
//            }
//            deleteRtEjecuciones(ejecucionesComunes, ejecucionesBDD, idProyecto);
//
//        } catch (Exception e) {
//            log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
//            throw new IntranetException(ErroresEnum.RenEjecucionDataValidation);
//        }
//    }
//
//    @Override
//    public RtEjecuciones updateDatosEjecucion(Integer idProyecto, List<RtEjecuciones> datosEjecucion, String userLoggedIn) throws IntranetException{
//        try{
//            PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
//            RtEjecuciones datosEjecuciones = new RtEjecuciones();
//            if (proyecto == null){
//                for (RtEjecuciones ejecuciones : datosEjecucion){
//                    ejecuciones.setIdProyecto(idProyecto);
//                    datosEjecuciones = rtEjecucionesRepository.save(ejecuciones);
//                }
//            }
//            else {
//                for (RtEjecuciones ejecuciones : datosEjecucion){
//                    ejecuciones.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
//                    datosEjecuciones = rtEjecucionesRepository.updateEjecucion(ejecuciones.getIdEjecucion(),
//                            ejecuciones.getIdProyecto(),
//                            ejecuciones.getIdTipoCalculoRentabilidad(),
//                            ejecuciones.getMes(),
//                            ejecuciones.getValor(),
//                            ejecuciones.getIdCiaUsuarioModi());
//                }
//            }
//            return datosEjecuciones;
//        } catch (Exception e){
//            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            logError.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//
//    /**
//     * Este método actualiza el grado de avance y la distribución de ingresos mensual a 0 del mes pasado
//     * en el caso de que no se haya informado tal valor
//     * @param idProyecto id del proyecto a actualizar
//     * @param esPrimerViernes true si es primer viernes de mes
//     * @param mes mes a actualizar
//     */
//    public void updateGradoAvance(Integer idProyecto, Boolean esPrimerViernes, java.sql.Date mes) throws IntranetException{
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - updateGradoAvance", trid);
//
//        int idCiaSistema = 0;
//        BigDecimal cero = new BigDecimal(0);
//        try {
//            //Si es primer viernes de mes debemos comprobar si el grado de avance de dicho mes es nulo, y si es así lo seteamos a cero
//            if (esPrimerViernes) {
//                if (!rtEjecucionesRepository.datoEjecucionExist(idProyecto, RentabilidadEnum.GRADO_AVANCE.getIdTipoCal(), mes)) {
//                    //Seteo a cero el grado de avance
//                    rtEjecucionesRepository.save(idProyecto, RentabilidadEnum.GRADO_AVANCE.getIdTipoCal(), mes, cero, idCiaSistema);
//                }
//                if (!rtEjecucionesRepository.datoEjecucionExist(idProyecto, RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal(), mes)) {
//                    //Seteo a cero el grado de avance
//                    rtEjecucionesRepository.save(idProyecto, RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal(), mes, cero, idCiaSistema);
//                }
//            }
//        } catch(Exception e){
//            log.error("[updateGradoAvance]");
//            log.error(e);
//        }
//    }
//
//    /**
//     * Eliminar los datos de la tabla ejecucion de rentabilidad borrados desde front
//     *
//     */
//    @Transactional(rollbackFor = Exception.class)
//    public void deleteRtEjecuciones(List<RtEjecuciones> ejecucionesFront, List<RtEjecuciones> ejecucionesBDD,
//                                    Integer idProyecto) throws IntranetException {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - deleteRtEjecuciones", trid);
//        try{
//            for(RtEjecuciones ejBDD: ejecucionesBDD){
//                if(!ejecucionesFront.contains(ejBDD)){
//                    rtEjecucionesRepository.delete(idProyecto,ejBDD.getIdTipoCalculoRentabilidad(),ejBDD.getMes());
//                }
//            }
//        } catch (Exception e) {
//            log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
//            throw new IntranetException(ErroresEnum.RenEjecucionDataValidation);
//        }
//
//    }
//
//    /**
//     * Método para calcular (ingresos - gastos) del proyecto pasado por parámetro
//     * @param idP el id del proyecto hijo
//     * @return BigDecimal de (ingresos - gastos) del hijo pasado por parámetro
//     */
//    public BigDecimal ingresosMenosGastos(Integer idP){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - ingresosMenosGastos", trid);
//
//        Integer idProyecto = Math.toIntExact(idP);
//        //Variable para el gasto total del proyecto
//        BigDecimal gastos = new BigDecimal(0);
//        BigDecimal ingresos = new BigDecimal(0);
//        try {
//            //Obtenemos los costes por puesto: 0:specialist, 1:pl, 2:developer, 3:designer, 4:becario
//            List<BigDecimal> costesPuesto = getCosteHora(idP);
//            //Obtenemos los ingresos que corresponen al valor Oferta
//            ingresos = rtEstadosRentabilidadRepository.getValorOfertaNotNull(idProyecto);
//            if(ingresos == null){
//                ingresos = new BigDecimal(0);
//            }
//            log.info("[ingresosMenosGastos]" + "Ingresos del hijo: " + idProyecto + " son: " + ingresos);
//            //Obtenemos los gastos: horas por puesto y otros costes
//            List<RtEjecuciones> horasPuestoOtrosCostes = rtEjecucionesRepository.findGastosByProyecto(idProyecto);
//            for (RtEjecuciones gasto : horasPuestoOtrosCostes) {
//
//                switch (RentabilidadEnum.getValue(gasto.getIdTipoCalculoRentabilidad())){
//                    case HORAS_OTROS:
//                        gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(0)));
//                        break;
//                    case HORAS_PL:
//                        gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(0)));
//                        break;
//                    case HORAS_DESIGNER:
//                        gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(2)));
//                        break;
//                    case HORAS_DEVELOPER:
//                        gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(3)));
//                        break;
//                    case OTROS_COSTES:
//                        gastos = gastos.add(gasto.getValor());
//                        break;
//                    case HORAS_ANALISTA_INTELIGENCIA:
//                        gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(5)));
//                        break;
//                    case HORAS_ANALISTA_JR_INTELIGENCIA:
//                        gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(6)));
//                        break;
//                    case HORAS_ANALISTA_DATOS:
//                        gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(7)));
//                        break;
//                    case HORAS_ANALISTA_JR_DATOS:
//                        gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(8)));
//                        break;
//                    default:
//                        gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(4)));
//                }
//
//                log.info("[ingresosMenosGastos]" + "Gastos parciales del hijo: " + idProyecto + " son: " + gastos);
//            }
//        } catch (Exception e){
//            log.error("[ingresosMenosGastos]"+e);
//        }
//
//        log.info("[ingresosMenosGastos]"+"Gastos finales del hijo: "+idProyecto+" son: "+gastos);
//        return ingresos.subtract(gastos);
//    }
//
//    /**
//     * Método que elimina los datos de Rentabilidad (tablas: RtEstadosRentabilidad y RtEjecuciones) del proyecto
//     * pasado por parámetro
//     * @param idProyecto id del proyecto del cual se eliminan sus datos de Rentabilidad
//     */
//    public void deleteRentabilidad(Integer idProyecto){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - deleteRentabilidad", trid);
//
//        rtEstadosRentabilidadRepository.deleteEstadosRentabilidad(idProyecto);
//        rtEjecucionesRepository.deleteEjecucion(idProyecto);
//    }
//
/////////////////////////////////////////////////////CONSULTA RENTABILIDAD///////////////////////////////////////////////
//
////    public List<RtEstadosRentabilidad> getAllConRentabilidad(boolean activos, String userTextFilter, String filtro, int rol,
////                                                              List<Integer> seccionesElegidas,
////                                                              Date fInicio, Date fFin, List<Integer> idsProyectos,
////                                                              List<Integer> idsCliente, List<Integer> idsResponsablesComercial,
////                                                              List<Integer> idsResponsablesTecnicos) {
////        String trid = SecurityUtils.getCurrentUserLogin();
////        log.info("[{}] - getAllConRentabilidad", trid);
////
////        List<RtEstadosRentabilidad> proyectos = new ArrayList<>();
////        EmEmpleados empleado = SecurityUtils.getCurrentUser();
////
////        filtroRol = rol;
////
////        try {
////            StringBuilder queryBuilder = new StringBuilder();
////
////            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE,er.valorOferta,")
////                    .append(" er.rentMinObjetivo,er.rentInicial,er.rentActualFinal")
////                    .append(" FROM PR_PROYECTOS p, RT_ESTADOS_RENTABILIDAD er, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
////                    .append(" WHERE er.idProyecto = p.ID_PROYECTO")
////                    .append(" AND p.ID_CLIENTE = c.ID_CLIENTE")
////                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO");
////
////            if (filtroRol == rolRT) {
////                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado());
////            } else if (filtroRol == rolRC) {
////                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado());
////            } else if (filtroRol == rolRCRT) {
////                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado())
////                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado() + ")");
////            } else if (filtroRol == rolTodos) {
////                log.info("No se filtra por nada");
////            } else if (filtroRol == rolDirector) {
////                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
////                        .replace("[", "(").replace("]", ")"));
////            } else if (filtroRol == rolAdmin){
////
////                if(!seccionesElegidas.isEmpty()){
////                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsProyectos.isEmpty()){
////                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsResponsablesComercial.isEmpty()){
////                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsResponsablesTecnicos.isEmpty()){
////                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////
////                if(!idsCliente.isEmpty()){
////                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////
////                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
////                if(activos){
////                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
////                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
////                }
////
////            } else if (filtroRol == rolPM_TAM) {
////                if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
////                    if (idsCliente.isEmpty()) {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getIdEmpleado() + ")");
////                    } else {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                                .replace("[", "(").replace("]", ")"));
////                    }
////                } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
////
////                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");
////
////                    if (!idsCliente.isEmpty()) {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                                .replace("[", "(").replace("]", ")"));
////                    }
////                }
////            }
////
////            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
////                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
////                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");
////
////            }
////
////            if (activos && filtroRol!=rolAdmin) {
////                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
////                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
////            }
////
////
////            Query query = em.createNativeQuery(queryBuilder.toString());
////            List<Object[]> data = query.getResultList();
////            for (Object[] fields : data) {
////                RtEstadosRentabilidad rtEstadosRentabilidad = new RtEstadosRentabilidad();
////                rtEstadosRentabilidad.setIdProyecto(Integer.valueOf(fields[0].toString()));
////                PrProyectos datosProyecto = new PrProyectos();
////                PrProyectos datosProyectoPadre = new PrProyectos();
////
////                ClClientes datosCliente = new ClClientes();
////                datosCliente.setNombre(fields[4].toString());
////                datosProyecto.setCliente(datosCliente);
////                datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
////                datosProyecto.setNombre(fields[1].toString());
////                datosProyecto.setFechaInicio((java.sql.Date) fields[2]);
////                datosProyecto.setFechaFin((java.sql.Date) fields[3]);
////                datosProyecto.setProyectopadre(datosProyectoPadre);
////                rtEstadosRentabilidad.setValorOferta((BigDecimal) fields[6]);
////                if((filtroRol != rolRT)) { // La rentabilidad Minima Objetivo no es visible por la vista de  RT
////                    rtEstadosRentabilidad.setRentabilidadMinimaObjetivo((BigDecimal) fields[7]);
////                }
////                rtEstadosRentabilidad.setRentabilidadInicial((BigDecimal) fields[8]);
////                rtEstadosRentabilidad.setRentabilidadActualFinal((BigDecimal) fields[9]);
////
////                rtEstadosRentabilidad.setProyecto(datosProyecto);
////
////                proyectos.add(rtEstadosRentabilidad);
////            }
////
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return proyectos;
////    }
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
////    /**
////     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
////     */
////    public List<PrProyectos>  getAllSinRentabilidad(boolean activos, String userTextFilter, String filtro, int rol, List<Integer> seccionesElegidas, Date fInicio, Date fFin, List<Integer> idsProyectos,
////                                                 List<Integer> idsCliente, List<Integer> idsResponsablesComercial, List<Integer> idsResponsablesTecnicos) {
////        String trid = SecurityUtils.getCurrentUserLogin();
////        log.info("[{}] - getAllSinRentabilidad", trid);
////
////        List<PrProyectos> proyectos = new ArrayList<>();
////        EmEmpleados empleado = SecurityUtils.getCurrentUser();
////
////        filtroRol = rol;
////
////        try {
////            StringBuilder queryBuilder = new StringBuilder();
////
////            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE")
////                    .append(" FROM PR_PROYECTOS p, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
////                    .append(" WHERE p.ID_CLIENTE = c.ID_CLIENTE")
////                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO")
////                    .append(" AND  p.ID_PROYECTO NOT IN (SELECT idProyecto FROM RT_ESTADOS_RENTABILIDAD)");
////
////            if (filtroRol == rolRT) {
////                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado());
////            } else if (filtroRol == rolRC) {
////                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado());
////            } else if (filtroRol == rolRCRT) {
////                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado())
////                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado() + ")");
////            } else if (filtroRol == rolTodos) {
////                log.info("No se filtra por nada");
////            } else if (filtroRol == rolDirector) {
////                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
////                        .replace("[", "(").replace("]", ")"));
////            } else if (filtroRol == rolAdmin){
////
////                if(!seccionesElegidas.isEmpty()){
////                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsProyectos.isEmpty()){
////                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsResponsablesComercial.isEmpty()){
////                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsResponsablesTecnicos.isEmpty()){
////                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////
////                if(!idsCliente.isEmpty()){
////                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////
////                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
////                if(activos){
////                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
////                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
////                }
////
////            } else if (filtroRol == rolPM_TAM) {
////                if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
////                    if (idsCliente.isEmpty()) {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getIdEmpleado() + ")");
////                    } else {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                                .replace("[", "(").replace("]", ")"));
////                    }
////                } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
////                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");
////
////                    if (!idsCliente.isEmpty()) {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                                .replace("[", "(").replace("]", ")"));
////                    }
////                }
////            }
////
////            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
////                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
////                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");
////
////            }
////
////            if (activos && filtroRol!=rolAdmin) {
////                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
////                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
////            }
////
////
////            Query query = em.createNativeQuery(queryBuilder.toString());
////            List<Object[]> data = query.getResultList();
////            for (Object[] fields : data) {
////                PrProyectos datosProyecto = new PrProyectos();
////                PrProyectos datosProyectoPadre = new PrProyectos();
////                ClClientes datosCliente = new ClClientes();
////                datosProyecto.setId(Integer.valueOf(fields[0].toString()));
////                datosCliente.setNombre(fields[4].toString());
////                datosProyecto.setCliente(datosCliente);
////                if(fields[5]!=null){
////                    datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
////                }
////                datosProyecto.setNombre(fields[1].toString());
////                datosProyecto.setFechaInicio((java.sql.Date) fields[2]);
////                datosProyecto.setFechaFin((java.sql.Date) fields[3]);
////                datosProyecto.setProyectopadre(datosProyectoPadre);
////                proyectos.add(datosProyecto);
////            }
////
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return proyectos;
////    }
////
////    public Page<RtEstadosRentabilidad> getAllConRentabilidadPageable(Pageable pageable, boolean activos, String userTextFilter, String filtro, int rol, List<Integer> seccionesElegidas, Date fInicio, Date fFin, List<Integer> idsProyectos,
////                                                                     List<Integer> idsCliente, List<Integer> idsResponsablesComercial, List<Integer> idsResponsablesTecnicos) {
////        String trid = SecurityUtils.getCurrentUserLogin();
////        log.info("[{}] - getAllConRentabilidadPageable", trid);
////        Integer resultsNumber=0;// Number of results of the query. Is used for pagination
////        List<RtEstadosRentabilidad> proyectos = new ArrayList<>();
////        EmEmpleados empleado = SecurityUtils.getCurrentUser();
////
////        filtroRol = rol;
////
////        try {
////            StringBuilder queryBuilder = new StringBuilder();
////
////            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE,er.valorOferta,")
////                    .append(" er.rentMinObjetivo,er.rentInicial,er.rentActualFinal")
////                    .append(" FROM PR_PROYECTOS p, RT_ESTADOS_RENTABILIDAD er, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
////                    .append(" WHERE er.idProyecto = p.ID_PROYECTO")
////                    .append(" AND p.ID_CLIENTE = c.ID_CLIENTE")
////                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO");
////
////            if (filtroRol == rolRT) {
////                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado());
////            } else if (filtroRol == rolRC) {
////                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado());
////            } else if (filtroRol == rolRCRT) {
////                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado())
////                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado() + ")");
////            } else if (filtroRol == rolTodos) {
////                log.info("No se filtra por nada");
////            } else if (filtroRol == rolDirector) {
////                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
////                        .replace("[", "(").replace("]", ")"));
////            } else if (filtroRol == rolAdmin){
////
////                if(!seccionesElegidas.isEmpty()){
////                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsProyectos.isEmpty()){
////                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsResponsablesComercial.isEmpty()){
////                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsResponsablesTecnicos.isEmpty()){
////                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////
////                if(!idsCliente.isEmpty()){
////                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////
////                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
////                if(activos){
////                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
////                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
////                }
////
////            } else if (filtroRol == rolPM_TAM) {
////                if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
////                    if (idsCliente.isEmpty()) {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getIdEmpleado() + ")");
////                    } else {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                                .replace("[", "(").replace("]", ")"));
////                    }
////                } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
////                    queryBuilder.append(" AND p.ID_SECCION IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");
////                    if (!idsCliente.isEmpty()) {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                                .replace("[", "(").replace("]", ")"));
////                    }
////                }
////            }
////
////            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
////                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
////                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");
////
////            }
////
////            if (activos && filtroRol!=rolAdmin) {
////                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
////                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
////            }
////
////            // sort by column
////            if(pageable.getSort()!=null){
////                String sort = "";
////                String orderBy = "";
////                Iterator<Sort.Order> i = pageable.getSort().iterator();
////                while (i.hasNext()) {// solo va a tener un resultado
////                    Sort.Order order = i.next();
////                    orderBy = order.getProperty();
////                    sort = order.getDirection().name();
////                }
////                if(orderBy != null && (!orderBy.equals(""))) {
////                    switch (orderBy) {
////                        case "id":
////                            queryBuilder.append(" ORDER BY p.ID_PROYECTO");
////                            break;
////
////                        case "proyecto.descripcion":
////                            queryBuilder.append(" ORDER BY p.TX_NOMBRE");
////                            break;
////
////                        case "proyecto.finicio":
////                            queryBuilder.append(" ORDER BY p.F_INICIO");
////                            break;
////
////                        case "proyecto.ffin":
////                            queryBuilder.append(" ORDER BY p.F_FIN");
////                            break;
////
////                        case "proyecto.proyectopadre.id":
////                            queryBuilder.append(" ORDER BY p.ID_PROYECTO_PADRE");
////                            break;
////
////                        case "proyecto.cliente.descripcion":
////                            queryBuilder.append(" ORDER BY c.TX_NOMBRE");
////                            break;
////
////                        case "valorOferta":
////                            queryBuilder.append(" ORDER BY er.valorOferta");
////                            break;
////
////                        case "rentabilidadMinimaObjetivo":
////                            queryBuilder.append(" ORDER BY er.rentMinObjetivo");
////                            break;
////
////                        case "rentabilidadInicial":
////                            queryBuilder.append(" ORDER BY er.rentInicial");
////                            break;
////
////                        case "rentabilidadActualFinal":
////                            queryBuilder.append(" ORDER BY er.rentActualFinal");
////                            break;
////
////                        default:
////                            break;
////                    }
////
////                    queryBuilder.append(" " + sort);
////                }
////            }
////
////            Query query = em.createNativeQuery(queryBuilder.toString());
////            query.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
////            query.setMaxResults(pageable.getPageSize());
////
////            List<Object[]> data = query.getResultList();
////            if(!data.isEmpty()){
////                resultsNumber = getResultsNumber(queryBuilder.toString());
////            }
////
////            for (Object[] fields : data) {
////                RtEstadosRentabilidad rtEstadosRentabilidad = new RtEstadosRentabilidad();
////                rtEstadosRentabilidad.setIdProyecto(Integer.valueOf(fields[0].toString()));
////                PrProyectos datosProyecto = new PrProyectos();
////                PrProyectos datosProyectoPadre = new PrProyectos();
////
////                ClClientes datosCliente = new ClClientes();
////                datosCliente.setNombre(fields[4].toString());
////                datosProyecto.setCliente(datosCliente);
////                datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
////                datosProyecto.setNombre(fields[1].toString());
////                datosProyecto.setFechaInicio((java.sql.Date) fields[2]);
////                datosProyecto.setFechaFin((java.sql.Date) fields[3]);
////                datosProyecto.setProyectopadre(datosProyectoPadre);
////                rtEstadosRentabilidad.setValorOferta((BigDecimal) fields[6]);
////                if((filtroRol != rolRT)) { // La rentabilidad Minima Objetivo no es visible por la vista de  RT
////                    rtEstadosRentabilidad.setRentabilidadMinimaObjetivo((BigDecimal) fields[7]);
////                }
////                rtEstadosRentabilidad.setRentabilidadInicial((BigDecimal) fields[8]);
////                rtEstadosRentabilidad.setRentabilidadActualFinal((BigDecimal) fields[9]);
////
////                rtEstadosRentabilidad.setProyecto(datosProyecto);
////
////                proyectos.add(rtEstadosRentabilidad);
////            }
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////        return new PageImpl<>(proyectos,pageable,resultsNumber);
////    }
////
////    /**
////     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
////     */
////    public Page<PrProyectos>  getAllSinRentabilidadPageable(Pageable pageable, boolean activos, String userTextFilter, String filtro, int rol, List<Integer> seccionesElegidas, Date fInicio, Date fFin, List<Integer> idsProyectos,
////                                                            List<Integer> idsCliente, List<Integer> idsResponsablesComercial, List<Integer> idsResponsablesTecnicos) {
////        String trid = SecurityUtils.getCurrentUserLogin();
////        log.info("[{}] - getAllSinRentabilidadPageable", trid);
////
////        Integer resultsNumber=0;// Number of results of the query. It s used for pagination
////        List<PrProyectos> proyectos = new ArrayList<>();
////        EmEmpleados empleado = SecurityUtils.getCurrentUser();
////        filtroRol = rol;
////
////        try {
////            StringBuilder queryBuilder = new StringBuilder();
////
////            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE")
////                    .append(" FROM PR_PROYECTOS p, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
////                    .append(" WHERE p.ID_CLIENTE = c.ID_CLIENTE")
////                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO")
////                    .append(" AND  p.ID_PROYECTO NOT IN (SELECT idProyecto FROM RT_ESTADOS_RENTABILIDAD)");
////
////            if (filtroRol == rolRT) {
////                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado());
////            } else if (filtroRol == rolRC) {
////                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado());
////            } else if (filtroRol == rolRCRT) {
////                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getIdEmpleado())
////                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getIdEmpleado() + ")");
////            } else if (filtroRol == rolTodos) {
////                log.info("No se filtra por nada");
////            } else if (filtroRol == rolDirector) {
////                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
////                        .replace("[", "(").replace("]", ")"));
////            } else if (filtroRol == rolAdmin){
////
////                if(!seccionesElegidas.isEmpty()){
////                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsProyectos.isEmpty()){
////                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsResponsablesComercial.isEmpty()){
////                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////                if(!idsResponsablesTecnicos.isEmpty()){
////                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////
////                if(!idsCliente.isEmpty()){
////                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                            .replace("[", "(").replace("]", ")"));
////                }
////
////                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
////                if(activos){
////                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
////                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
////                }
////
////            } else if (filtroRol == rolPM_TAM) {
////                if ((empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
////                    if (idsCliente.isEmpty()) {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getIdEmpleado() + ")");
////                    } else {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                                .replace("[", "(").replace("]", ")"));
////                    }
////                } else if (empleado.getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
////                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdCiaEmpleado() + ")");
////
////                    if (!idsCliente.isEmpty()) {
////                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
////                                .replace("[", "(").replace("]", ")"));
////                    }
////                }
////            }
////
////            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
////                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
////                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
////                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");
////
////            }
////
////            if (activos && filtroRol!=rolAdmin) {
////                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
////                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
////            }
////
////            // sort by column
////            if(pageable.getSort()!=null){
////                String sort = "";
////                String orderBy = "";
////                Iterator<Sort.Order> i = pageable.getSort().iterator();
////                while (i.hasNext()) {// solo va a tener un resultado
////                    Sort.Order order = i.next();
////                    orderBy = order.getProperty();
////                    sort = order.getDirection().name();
////                }
////                if(orderBy != null && (!orderBy.equals(""))) {
////                    switch (orderBy) {
////                        case "id":
////                            queryBuilder.append(" ORDER BY p.ID_PROYECTO");
////                            break;
////
////                        case "descripcion":
////                            queryBuilder.append(" ORDER BY p.TX_NOMBRE");
////                            break;
////
////                        case "finicio":
////                            queryBuilder.append(" ORDER BY p.F_INICIO");
////                            break;
////
////                        case "ffin":
////                            queryBuilder.append(" ORDER BY p.F_FIN");
////                            break;
////
////                        case "proyectopadre.id":
////                            queryBuilder.append(" ORDER BY p.ID_PROYECTO_PADRE");
////                            break;
////
////                        case "cliente.descripcion":
////                            queryBuilder.append(" ORDER BY c.TX_NOMBRE");
////                            break;
////
////                        default:
////                            break;
////                    }
////
////                    queryBuilder.append(" " + sort);
////                }
////            }
////
////            Query query = em.createNativeQuery(queryBuilder.toString());
////            query.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
////            query.setMaxResults(pageable.getPageSize());
////
////            List<Object[]> data = query.getResultList();
////
////            if(!data.isEmpty()){
////                resultsNumber = getResultsNumber(queryBuilder.toString());
////            }
////
////            for (Object[] fields : data) {
////                PrProyectos datosProyecto = new PrProyectos();
////                PrProyectos datosProyectoPadre = new PrProyectos();
////                ClClientes datosCliente = new ClClientes();
////                datosProyecto.setId(Integer.valueOf(fields[0].toString()));
////                datosCliente.setNombre(fields[4].toString());
////                datosProyecto.setCliente(datosCliente);
////                if(fields[5]!=null){
////                    datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
////                }
////                datosProyecto.setNombre(fields[1].toString());
////                datosProyecto.setFechaInicio((java.sql.Date) fields[2]);
////                datosProyecto.setFechaFin((java.sql.Date) fields[3]);
////                datosProyecto.setProyectopadre(datosProyectoPadre);
////                proyectos.add(datosProyecto);
////            }
////
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return new PageImpl<>(proyectos,pageable,resultsNumber);
////    }
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
////
////    public Integer getResultsNumber(String queryAux){
////        Query query = em.createNativeQuery("SELECT COUNT(*) FROM ("+ queryAux +") AS total;");
////        return (Integer) query.getSingleResult();
////    }
////
////    /**
////     * Metodo que comprueba si el proyecto introducido por parametros tiene analistas
////     * @param idP - ide del proyecto a comprobar
////     * @return Boolean indicando si contiene empleados con puesto de analista
////     */
////    public Boolean projectWithAnalysts(Integer idP) {
////        String trid = SecurityUtils.getCurrentUserLogin();
////        log.info("[{}] - projectWithAnalysts", trid);
////        List<Integer> puestosAnalysts = new ArrayList<>();
////        puestosAnalysts.add(PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto());
////        puestosAnalysts.add(PuestosEnum.ANALISTA_JUNIOR_DATOS.getIdPuesto());
////        puestosAnalysts.add(PuestosEnum.ANALISTA_DATOS.getIdPuesto());
////        puestosAnalysts.add(PuestosEnum.ANALISTA_JUNIOR.getIdPuesto());
////        //TODO
////        return proyectoService.projectWithAnalysts(idP, puestosAnalysts);
////    }
//
//
//    /**
//     * Metodo para calcular la rentabilidad de los proyectos padre en funcion del los hijos
//     */
//    @Transactional(rollbackFor = Exception.class)
//    public void getProyectosHijosToUpdateProyectoPadre() {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getProyectosHijosToUpdateProyectoPadre", trid);
//
//        List<PrProyectos> proyectosActualizarPadre;
//        List<Integer> proyectosActualizarRent;
//        BigDecimal cero = new BigDecimal(0);
//        try{
//            proyectosActualizarRent = rtEjecucionesRepository.getProyectosUpdateRent();
//            for(int idProyecto : proyectosActualizarRent){
//                RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);
//                BigDecimal ingresosMenosGastos = ingresosMenosGastos(idProyecto);
//                if(estadosRentabilidad != null && ingresosMenosGastos!=null) {
//                    BigDecimal valorOferta = estadosRentabilidad.getValorOferta();
//                    if (valorOferta != null){
//                        if (!valorOferta.equals(cero) && !ingresosMenosGastos.equals(cero)) {
//                            BigDecimal rentFinal = ingresosMenosGastos.divide(valorOferta, 4, RoundingMode.HALF_DOWN);
//                            rentFinal = rentFinal.multiply(new BigDecimal(100));
//                            if (rentFinal.compareTo(new BigDecimal(1000)) < 0 && rentFinal.compareTo(new BigDecimal(-1000)) > 0) {
//                                estadosRentabilidad.setRentabilidadActualFinal(rentFinal);
//                                rtEstadosRentabilidadRepository.save(estadosRentabilidad);
//                            }
//                        }
//                    }
//                }
//            }
//            proyectosActualizarPadre = rtEstadosRentabilidadRepository.getProyectosRent();
//            for(PrProyectos p : proyectosActualizarPadre){
//                if(p.getIdProyectoPadre() != 0){
//                    rentabilidadPadre(p);
//                }
//            }
//        } catch (Exception e){
//            log.error("[getProyectosHijosToUpdateProyectoPadre]"+e);
//            logError.error("[getProyectosHijosToUpdateProyectoPadre] "+ Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//
//    /**
//     * Metodo que calcula la rentabilidad del proyecto padre
//     * @param p - proyecto
//     */
//    private void rentabilidadPadre(PrProyectos p){
//        String trid = SecurityUtils.getCurrentUserLogin();
////        log.info("[{}] {} - rentabilidadPadre", trid, RequestMethod.GET);
//        log.info("[rentabilidadPadre]"+"Inicio Calculo Rentabilidad Final:" +p.getIdProyecto());
//        try {
//            Integer idPadre = p.getIdProyectoPadre();
//            //Variable para la rentabilidad final del padre
//            BigDecimal rentFinalPadre = new BigDecimal(0);
//            List<RtEstadosRentabilidad> hijos;
//            // Obtengo RtEstadoRentabilidad del padre
//            RtEstadosRentabilidad padre = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(Math.toIntExact(idPadre));
//            if (padre != null) {
//                //Obtengo el valor Oferta del padre
//                BigDecimal ofertaPadre = padre.getValorOferta();
//                //Obtengo la rentabilidad Actual-Final del padre
//                BigDecimal rentabilidadPadre = padre.getRentabilidadActualFinal();
//                //Obtengo el valor oferta de los hijos
//                hijos = rtEstadosRentabilidadRepository.getRtEstadosRentHijos(idPadre);
//                //Me creo dos variables auxiliares para la media de la rentabilidad
//                BigDecimal ofertaHijosTotal = rtEstadosRentabilidadRepository.getValorOferta(p.getIdProyecto());
//                for (RtEstadosRentabilidad r : hijos) {
//                    if (!r.getIdProyecto().equals(p.getIdProyecto())) {
//                        ofertaHijosTotal = ofertaHijosTotal.add(r.getValorOferta());
//                    }
//                }
//                log.info("[rentabilidadPadre]"+" Oferta del padre: " +ofertaPadre+" Oferta hijos: "+ofertaHijosTotal);
//                //Si no es igual la suma de ofertas de hijos a la del padre y además el padre tiene rentabilidad final en BDD, se elimina dato
//                if (!ofertaHijosTotal.equals(ofertaPadre) && rentabilidadPadre != null) {
//                    padre.setRentabilidadActualFinal(null);
//                    rtEstadosRentabilidadRepository.save(padre);
//                }
//                //Si la suma de ofertas de hijos es igual a la del padre se realiza el cálculo de la rentabilidad del padre
//                if (ofertaHijosTotal.equals(ofertaPadre)) {
//                    log.info("[rentabilidadPadre]"+"Oferta hijos == oferta Padre:" +ofertaPadre);
//                    //Recorro la lista de hijos para obtener (ingresos - gastos) y sumarlo a la rentabilidad del padre
//                    for (RtEstadosRentabilidad hijo : hijos) {
//                        BigDecimal rentabilidadHijo = ingresosMenosGastos(hijo.getIdProyecto());
//                        log.info("[rentabilidadPadre]"+"Ingresos-gastos del hijo: " +hijo.getProyecto()+" es: "+rentabilidadHijo);
//                        rentFinalPadre = rentFinalPadre.add(rentabilidadHijo);
//                    }
//                    rentFinalPadre = rentFinalPadre.divide(ofertaPadre, 4, RoundingMode.HALF_UP);
//                    rentFinalPadre = rentFinalPadre.multiply(new BigDecimal(100));
//                    log.info("[rentabilidadPadre]"+"Rentabilidad del padre: " +padre.getIdProyecto());
//                    //Guardo la rentabilidad Actual-Final del padre en BDD
//                    if(rentFinalPadre.compareTo(new BigDecimal(1000)) < 0 && rentFinalPadre.compareTo(new BigDecimal(-1000)) > 0){
//                        padre.setRentabilidadActualFinal(rentFinalPadre);
//                        rtEstadosRentabilidadRepository.save(padre);
//                    }
//                }
//            }
//        }
//        catch(Exception e){
//            log.error(e);
//            logError.error("[rentabilidadPadre]"+ Utilities.printStackTrace(e));
//            throw e;
//
//        }
//        log.info("Fin Calculo Rentabilidad Final:" +p.getIdProyecto());
//    }
//
////////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////////
//
//    /**
//     * Metodo que valida los datos de la tabla de datos de ejecucion
//     *
//     * */
//    public void validarEjecuacioRentabilidad(List<RtEjecuciones> tablaEjecucion, PrProyectos proyecto, String trid) throws IntranetException {
//        log.info("[{}]  - validarEjecucionRentabilidad", trid);
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//
//        if(proyecto.getFechaAlta()!=null && ((proyecto.getEstadoProyecto().getIdEstadoProyecto()==6)||(proyecto.getEstadoProyecto().getIdEstadoProyecto()==4)) && (!empleado.getRoles().contains(new CtRoles("ROLE_ADMIN")))){
//            if ((!empleado.getRoles().contains(new CtRoles("ROLE_ADMIN"))) && (!empleado.getRoles().contains(new CtRoles("ROLE_DIRECTOR"))) && (!proyecto.getResponsableComercial().getIdEmpleado().equals(empleado.getIdEmpleado())) && (!proyecto.getResponsableTecnico().getIdEmpleado().equals(empleado.getIdEmpleado()))) {
//                log.error("[{}] Los estados de Rentabilidad solo pueden ser editados por el responsable comercial del  proyecto o Administracion {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentValidationNoAdminRcRt);
//            }
//
//            // Las casilla de la tabla de ejecucion se bloquean a mes vencido, no puede editarse dato de un mes que no sea el actual
//            Integer idProyectoInteger=proyecto.getIdProyecto();
//            int idProyecto = (int)idProyectoInteger;
//            List<RtEjecuciones> tablaEjecucionBBDD=rtEjecucionesRepository.findAllById(idProyecto);
//            java.sql.Date actualMonth = getFirstDayofActualMonth();
//            BigDecimal totalgradoAvance = new BigDecimal("0.00");
//
//            for(RtEjecuciones ejecucionAValidar : tablaEjecucion){
//                if((!actualMonth.equals(ejecucionAValidar.getMes()))&& (actualMonth.getTime() > ejecucionAValidar.getMes().getTime())){ // Solamente se puede inserta la ejecucion de meses presentes o futuros
//                    if(!tablaEjecucionBBDD.contains(ejecucionAValidar)){
//                        throw new IntranetException(ErroresEnum.RentValidationExecutionTable);
//                    }
//                }
//                if(ejecucionAValidar.getIdTipoCalculoRentabilidad() == RentabilidadEnum.GRADO_AVANCE.getIdTipoCal()){
//                    totalgradoAvance = totalgradoAvance.add(ejecucionAValidar.getValor());
//                }
//            }
//            // El grado de avance del proyecto debe sumar 100 en total
//            BigDecimal gradoavanceMax = new BigDecimal("100.00");
//            if(gradoavanceMax.compareTo(totalgradoAvance)!=0){
//                throw new IntranetException(ErroresEnum.RentAvanceGrade);
//            }
//        }
//    }
//
//    /**
//     * Valida la tabla de estados de rentabilidad
//     *
//     */
//    public void validarEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad, PrProyectos proyecto, String trid) throws IntranetException {
//        log.info("[{}]  - validarEstadosRentabilidad", trid);
//        Integer estado = proyecto.getEstadoProyecto().getIdEstadoProyecto();
//        BigDecimal valorOfertaBDD = rtEstadosRentabilidadRepository.getValorOferta(proyecto.getIdProyecto());
//        BigDecimal rentabilidadInicialBDD = rtEstadosRentabilidadRepository.getRentabilidadInicialByIdProyecto(proyecto.getIdProyecto());
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//
//        if(proyecto.getFechaAlta()!=null && proyecto.getEstadoProyecto().getIdEstadoProyecto()==3 && (!empleado.getRoles().contains(new CtRoles("ROLE_ADMIN")))) {
//            BigDecimal rentabilidadInicial = estadosRentabilidad.getRentabilidadInicial();
//            if(estadosRentabilidad.getRentabilidadMinimaObjetivo().equals (rentabilidadInicial.intValue() - rentabilidadInicial.intValue()*0.25)){
//                log.error("[{}] El valor de la Rentabilidad Minima Objetivo no es valido en relación con el de Rentabilidad Inicial{}" , trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentMinimoObjetivoValidation);
//            }
//
//            if ((!empleado.getRoles().contains(new CtRoles("ROLE_ADMIN"))) && (!empleado.getRoles().contains(new CtRoles("ROLE_DIRECTOR"))) && (!proyecto.getResponsableComercial().getIdEmpleado().equals(empleado.getIdEmpleado())) && (!proyecto.getResponsableTecnico().getIdEmpleado().equals(empleado.getIdEmpleado()))) {
//                log.error("[{}] Los estados de Rentabilidad solo pueden ser editados por el responsable comercial del  proyecto o Administracion {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentValidationNoAdminRcRt);
//            }
//
//            if ((estadosRentabilidad.getRentabilidadMinimaObjetivo() == null) || (estadosRentabilidad.getValorOferta() == null) || (estadosRentabilidad.getRentabilidadInicial() == null)) {
//                log.error("[{}] Rentabilidad Minima objetivo, valor oferta o rentabilidad inicial Nulos {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentMinimoObjetivoValorOfertaValidation);
//            }
//
//            if (estadosRentabilidad.getRentabilidadInicial().compareTo(estadosRentabilidad.getRentabilidadMinimaObjetivo()) < 0) {
//                log.error("[{}] Rentabilidad Incial es menor que rentabilidad minima objetivo {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentRInicialMayorRMinimaValidation);
//            }
//
//            if (estadosRentabilidad.getRentabilidadInicial().compareTo(new BigDecimal(0)) < 0) {
//                log.error("[{}] Rentabilidad Incial es menor que 0 {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentRInicialNoNegativeValidation);
//            }
//            if (estadosRentabilidad.getValorOferta().compareTo(new BigDecimal(0)) < 0) {
//                log.error("[{}] Valor Oferta es menor que 0 {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentValorOfertaNoNegativeValidation);
//            }
//
//            // Comprobacion padre-hijo
//            if(proyecto.getIdProyectoPadre()!=null && proyecto.getIdProyectoPadre()!=0){
//                RtEstadosRentabilidad estadosRentabilidadPadreBBDD = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(Integer.valueOf(proyecto.getIdProyectoPadre()));
//                if(estadosRentabilidadPadreBBDD.getValorOferta()==null){
//                    throw new IntranetException(ErroresEnum.RentValorOfertaPadreValidation);
//                }
//                if(estadosRentabilidadPadreBBDD.getValorOferta().compareTo(estadosRentabilidad.getValorOferta())<0){
//                    throw new IntranetException(ErroresEnum.RentValorOfertaHijoValorOfertaPadreValidation);
//                }
//            }
//        }
//        else if(estado!=3 && valorOfertaBDD != null && (!empleado.getRoles().contains(new CtRoles("ROLE_ADMIN"))
//                && (!empleado.getRoles().contains(new CtRoles("ROLE_DIRECTOR"))))){
//            // Si el proyecto no esta en estado PROPUESTA no se puede editar los datos de estados de rentabilidad
//            if ((valorOfertaBDD.compareTo(estadosRentabilidad.getValorOferta()) != 0) || (rentabilidadInicialBDD.compareTo(estadosRentabilidad.getRentabilidadInicial()) != 0)) {
//                log.error("[{}] Los estados de Rentabilidad solo pueden ser editables en estado PROPUESTA  {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RenStatusProjectEstadosRentValidation);
//            }
//        }
//
//    }
//
//    /** Metodo del cual se obtiene el primer del dia del mes en curso
//     * por ejemplo si el dia actual es 17-06-2020 obtendriamos el
//     * 01-06-2020 */
//    private java.sql.Date getFirstDayofActualMonth(){
//        Calendar calendar = Calendar.getInstance();
//        calendar.set(Calendar.HOUR_OF_DAY, 0); // ! clear would not reset the hour of day !
//        calendar.clear(Calendar.MINUTE);
//        calendar.clear(Calendar.SECOND);
//        calendar.clear(Calendar.MILLISECOND);
//        calendar.set(Calendar.DAY_OF_MONTH, 1);
//        while (calendar.get(Calendar.DATE) > 1) {
//            calendar.add(Calendar.DATE, -1); // Substract 1 day until first day of month.
//        }
//        Integer firstDayOfMonthTimestamp = Math.toIntExact(calendar.getTimeInMillis());
//        return new java.sql.Date(firstDayOfMonthTimestamp);
//    }
//
//    /**
//     * Validar  ofertas de rentabilidad
//     */
//    /*
//    public void validarOfertaRentabilidad (List<RtEjecuciones> tablaOferta, RtEstadosRentabilidad estadosRentabilidad, PrProyectos proyecto, String trid) throws IntranetException{
//        log.info("[{}]  - validarOfertaRentabilidad", trid);
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//
//        if(proyecto.getFechaAlta()!=null && (proyecto.getEstadoproyecto().getidEstadoProyecto()==3) && (!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")))) {
//            if ((!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))) && (!empleado.getAuthorities().contains(new Authority("ROLE_DIRECTOR"))) && (!proyecto.getResponsableCM().getIdEmpleado().equals(empleado.getIdEmpleado())) && (!proyecto.getResponsablePR().getIdEmpleado().equals(empleado.getIdEmpleado()))) {
//                log.error("[{}] Los estados de Rentabilidad solo pueden ser editados por el responsable comercial del  proyecto o Administracion {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.RentValidationNoAdminRcRt);
//            }
//
//            // Las casilla de la tabla de ejecucion se bloquean a mes vencido, no puede editarse dato de un mes que no sea el actual
//            BigDecimal totalDistribucionIncialIngresos = new BigDecimal("0.00");
//
//            for(RtEjecuciones ej : tablaOferta){
//                int idTipocal = ej.getIdTipoCalculoRentabilidad();
//                BigDecimal valor = ej.getValor();
//
//                if(idTipocal == RentabilidadEnum.DISTRIBUCION_INICIAL.getIdTipoCal()){
//                    totalDistribucionIncialIngresos = totalDistribucionIncialIngresos.add(valor);
//                }
//            }
//            // El sumatorio de TOTAL PROYECTO de la distribución de ingresos inicial siempre tiene que ser igual al valor de la oferta
//            if(estadosRentabilidad.getValorOferta().compareTo(totalDistribucionIncialIngresos)!=0){
//                throw new IntranetException(ErroresEnum.RentTotalProyectoAndDistribucionIngresosValidation);
//            }
//
//        }
//    }
//     */

}
