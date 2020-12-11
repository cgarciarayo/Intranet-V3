package es.futurespace.intranet.service.proyectos.rentabilidad;

import com.google.inject.Inject;
import es.futurespace.intranet.controller.proyectos.ProyectoResource;
import es.futurespace.intranet.controller.proyectos.Rentabilidad.RentabilidadResource;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.proyectos.RentabilidadDTO;
import es.futurespace.intranet.entity.ia.ImputacionHoras;
import es.futurespace.intranet.entity.mantenimiento.CtClientes;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.entity.proyectos.RtEjecuciones;
import es.futurespace.intranet.entity.proyectos.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.ImputacionHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.rentabilidad.RtEjecucionesRepository;
import es.futurespace.intranet.repository.proyectos.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.service.proyectos.rentabilidad.RentabilidadService;
import es.futurespace.intranet.utils.Mail;
import es.futurespace.intranet.utils.PuestosEnum;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static es.futurespace.intranet.utils.EstadoIAEnum.PENDIENTE;
import static es.futurespace.intranet.utils.EstadoIAEnum.RECHAZADO;

@Service
public class RentabilidadServiceImpl implements RentabilidadService {

    private static final Logger log = LogManager.getLogger(RentabilidadServiceImpl.class);
    private final Logger logError = FsLogManager.getErrorLog();
    private static final int rolRT = 1;
    private static final int rolRC = 2;
    private static final int rolDirector = 3;
    private static final int rolRCRT = 5;
    private static final int rolTodos = 4;
    private static final int rolAdmin=6;
    private static final int rolPM_TAM = 7;
    private int filtroRol;

    @Autowired
    private EntityManager em;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    @Autowired
    private RtEjecucionesRepository rtEjecucionesRepository;

    @Inject
    private PuestosRepository puestosRepository;

    @Inject
    private ImputacionHorasRepository imputacionHorasRepository;

    @Autowired
    private ProyectoResource proyectoResource;

    @Autowired
    private ProyectoService proyectoService;

    @Autowired
    private RentabilidadResource rentabilidadResource;

    @Inject
    private ProyectoRepository proyectoRepo;

    @Inject
    private Environment env;

    /**Método para guardar los datos de la tabla ejecucion RtEjecuciones del proyecto pasado por parámetro*/
    @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_RESP_COMERCIAL, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_ADMINIQA')")
    @Transactional(rollbackFor = Exception.class)
    public void saveRtEjecuciones(List<RentabilidadDTO> ejecuciones, long idP) throws Exception{
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - saveRtEjecuciones", trid);

        Empleado empleado = SecurityUtils.getCurrentUser();
        RtEjecuciones aux = new RtEjecuciones();
        int idProyecto = (int) idP;
        try {
            List<RentabilidadDTO> ejecucionesBDD = rtEjecucionesRepository.findAllById(idProyecto);
            List<RentabilidadDTO> rentabilidadDTOBDD = new ArrayList<>();
            List<RentabilidadDTO> ejecucionesComunes = new ArrayList<>();
            for(RentabilidadDTO ej : ejecuciones){
                java.sql.Date fMes = ej.getfMes();
                int idTipocal = ej.getIdTipocal();
                BigDecimal valor = ej.getValor();
                //Rellenamos el usuario que da de alta el dato de la tabla oferta o que lo modifica
                if( rtEjecucionesRepository.rentEjecucionByIds(idProyecto,idTipocal,fMes) == false) {
                    int idUsuAlta = empleado.getIdEmpleadoCia();
                    rtEjecucionesRepository.save(idProyecto,idTipocal, fMes,valor,idUsuAlta);
                }else{
                    int idUsuModi = empleado.getIdEmpleadoCia();
                    rtEjecucionesRepository.update(idProyecto,idTipocal,fMes,valor,idUsuModi);
                }
                for(Object ejBDD: ejecucionesBDD){
                    Object[] fields = (Object[]) ejBDD;
                    int idTipocalBDD = Integer.parseInt(fields[0].toString());
                    java.sql.Date fMesBDD = (java.sql.Date) fields[1];
                    RentabilidadDTO ejDTO = new RentabilidadDTO();
                    ejDTO.setfMes(fMesBDD);
                    ejDTO.setIdTipocal(idTipocalBDD);
                    ejDTO.setValor(null);
                    if(!rentabilidadDTOBDD.contains(ejDTO)) {
                        rentabilidadDTOBDD.add(ejDTO);
                    }
                    if(ej.getfMes().equals(fMesBDD)  && ej.getIdTipocal() == idTipocalBDD){
                        ejecucionesComunes.add(ejDTO);
                    }
                }
            }
            deleteRtEjecuciones(ejecucionesComunes, rentabilidadDTOBDD, idProyecto);

        } catch (Exception e) {
            log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.RenEjecucionDataValidation);
        }
    }

    /**Eliminar los datos de la tabla ejecucion de rentabilidad borrados desde front*/
    @Transactional(rollbackFor = Exception.class)
    public void deleteRtEjecuciones(List<RentabilidadDTO> ejecucionesFront, List<RentabilidadDTO> ejecucionesBDD,
                                    int idProyecto) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - deleteRtEjecuciones", trid);
        try{
            for(RentabilidadDTO ejBDD: ejecucionesBDD){
                if(!ejecucionesFront.contains(ejBDD)){
                    rtEjecucionesRepository.delete(idProyecto,ejBDD.getIdTipocal(),ejBDD.getfMes());
                }
            }
        } catch (Exception e) {
            log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.RenEjecucionDataValidation);
        }

    }

    /** Metodo que se utiliza para guardar o editar los estados de rentabilidad de un proyecto
     * @ Return devuelve una lista del tipo correo con los correos que tiene que mandar el servicio de envio de correos*/
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_RESP_COMERCIAL, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_ADMINIQA')")
    public List<Mail> saveEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad,
                                              boolean cambioEstado, String estado) throws Exception {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - saveEstadosRentabilidad", trid);
        Empleado empleado = SecurityUtils.getCurrentUser();
        RtEstadosRentabilidad aux;
        List<Mail> correos = new ArrayList<>();

        try {
            Long idProyecto = estadosRentabilidad.getIdProyecto();
            BigDecimal valOfer = estadosRentabilidad.getValorOferta();
            BigDecimal rentMinObjetivo = estadosRentabilidad.getRentabilidadMinimaObjetivo();
            BigDecimal rentIni = estadosRentabilidad.getRentabilidadInicial();
            BigDecimal rentActualFinal = estadosRentabilidad.getRentabilidadActualFinal();

            //Rellenamos el usuario que da de alta el estado de rentabilidad o que lo modifica

            aux= rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(idProyecto.intValue());
            if(aux== null){
                estadosRentabilidad.setUsualta(empleado.getIdEmpleadoCia());
                int idUsualta= estadosRentabilidad.getUsualta();
                rtEstadosRentabilidadRepository.saveEstadosRent(idProyecto,valOfer,rentMinObjetivo,
                        rentIni,rentActualFinal,idUsualta);

            }else{
                estadosRentabilidad.setUsumodi(empleado.getIdEmpleadoCia());
                int idUsuModi=estadosRentabilidad.getUsumodi();
                rtEstadosRentabilidadRepository.updateEstadosRent(idProyecto,valOfer,rentMinObjetivo,rentIni,
                        rentActualFinal,idUsuModi);
            }

        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(ErroresEnum.RenEjecucionDataValidation);
        }

        try {
            Proyecto p = proyectoRepo.findById(estadosRentabilidad.getIdProyecto());

            /* Envío de mail a Admin en el caso de que la rentabilidad del proyecto haya bajado en relación
            a la rentabilidad mínima objetivo
             */
            if(estadosRentabilidad.getRentabilidadMinimaObjetivo() != null
                    && estadosRentabilidad.getRentabilidadActualFinal() != null){

                if(estadosRentabilidad.getRentabilidadActualFinal().compareTo
                        (estadosRentabilidad.getRentabilidadMinimaObjetivo()) < 0){
                    correos.add(new Mail(env.getProperty("mail.rrhh"), "", "Rentabilidad del proyecto "
                            +p.getId()+" - "+p.getDescripcion(),
                            "La rentabilidad ("+estadosRentabilidad.getRentabilidadActualFinal()
                                    + "%) del proyecto "+p.getDescripcion()
                                    +" con ID: " +p.getId()+", cuyos responsables son "
                                    +p.getEmpcomercial().getNombre()+" "+p.getEmpcomercial().getPrimerApellido()
                                    +" "+p.getEmpcomercial().getSegundoApellido()+" y "
                                    +p.getEmpresponsable().getNombre()+" "+p.getEmpresponsable().getPrimerApellido()
                                    +p.getEmpresponsable().getSegundoApellido()
                                    +", es inferior a la Rentabilidad Mínima Objetivo: "
                                    +estadosRentabilidad.getRentabilidadMinimaObjetivo()+"%"));
                }

                if(estadosRentabilidad.getRentabilidadActualFinal().compareTo
                        (estadosRentabilidad.getRentabilidadMinimaObjetivo()) < 0
                        && p.getEmpresponsable().getId().equals(empleado.getId())){
                    correos.add(new Mail(p.getEmpcomercial().getEmail(), "", "Rentabilidad del proyecto "
                            +p.getId()+" - "+p.getDescripcion(),
                            "La rentabilidad ("+estadosRentabilidad.getRentabilidadActualFinal()
                                    +"%) del proyecto "
                                    +p.getDescripcion()+" con ID: " +p.getId()
                                    +", es inferior a la Rentabilidad Mínima Objetivo: "
                                    +estadosRentabilidad.getRentabilidadMinimaObjetivo()+"%"));
                }
            }
            if(cambioEstado){
                String text_subject = String.format(MailConstants.CAMBIO_ESTADO_SUBJECT, p.getId(), p.getDescripcion());
                String text_Body = String.format(MailConstants.CAMBIO_ESTADO_BODY, p.getId(), p.getDescripcion(), estado);

                correos.add(new Mail(p.getEmpresponsable().getEmail(), "", text_subject, text_Body));
            }
        } catch (Exception ex) {
            log.info(ErroresEnum.SendingMailError.getValue());
            throw new IntranetException(ErroresEnum.SendingMailError);
        }
        return correos;
    }



    /**
     * Método para consultar el puesto de un empleado en una fecha determinada
     * @param idCiaEmpleado id cia del empleado por el que se consulta el cambio de categoría
     * @param fechaActividad fecha por la que se consulta
     * @return devuelve el puesto del empleado para la fecha consultada
     */
    public Long getCategoriaEnFechaIAS (Integer idCiaEmpleado, java.sql.Date fechaActividad) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getCategoriaEnFechaIAS", trid);

        Long categoriaActual = empleadoRepository.findTipoCategoria(idCiaEmpleado);

        //Buscar en histórico cambio en tipo categoria con fecha modificación menor a la fecha de la ia
        Long categoriaHistorico = empleadoRepository.findTipoCategoriaHistorico(idCiaEmpleado, categoriaActual, fechaActividad);

        if(categoriaHistorico != null){
            return categoriaHistorico;
        }
        else{
            return categoriaActual;
        }
    }


    /**
     * Este método actualiza el grado de avance y la distribución de ingresos mensual a 0 del mes pasado
     * en el caso de que no se haya informado tal valor
     * @param idProyecto id del proyecto a actualizar
     * @param esPrimerViernes true si es primer viernes de mes
     * @param mes mes a actualizar
     */
    public void updateGradoAvance(int idProyecto, boolean esPrimerViernes, java.sql.Date mes) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - updateGradoAvance", trid);

        Integer idCiaSistema = 0;
        int idGradoAvance = 1;
        int idDistribucionIngresos = 2;
        BigDecimal cero = new BigDecimal(0);
        try {
            //Si es primer viernes de mes debemos comprobar si el grado de avance de dicho mes es nulo, y si es así lo seteamos a cero
            if (esPrimerViernes) {
                if (!rtEjecucionesRepository.rentEjecucionByIds(idProyecto, idGradoAvance, mes)) {
                    //Seteo a cero el grado de avance
                    rtEjecucionesRepository.save(idProyecto, idGradoAvance, mes, cero, idCiaSistema);
                }
                if (!rtEjecucionesRepository.rentEjecucionByIds(idProyecto, idDistribucionIngresos, mes)) {
                    //Seteo a cero el grado de avance
                    rtEjecucionesRepository.save(idProyecto, idDistribucionIngresos, mes, cero, idCiaSistema);
                }
            }
        } catch(Exception e){
            log.error("[updateGradoAvance]"+e);
        }
    }

    /**
     * Método que calcula la Rentabilidad Actual-Final de un proyecto padre al pasarle por parámetro uno de sus hijos
     * @param proyectoDTO PanelProyectoDTO de un proyecto hijo
     * @return lista de Mail enviado al proeycto padre en el caso de que aún no se haya actualizado su Rentabilidad
     * Actual-Final
     */
    public List<Mail> rentabilidadActualFinalPadre(PanelProyectoDTO proyectoDTO){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - rentabilidadActualFinalPadre", trid);

        List<Mail> correos = new ArrayList<>();
        long idPadre = proyectoDTO.getProyecto().getProyectopadre().getId();
        //Variable para la rentabilidad final del padre
        BigDecimal rentFinalPadre = new BigDecimal(0);
        List<RtEstadosRentabilidad> hijos;
        RtEstadosRentabilidad hijoBDD = null;
        // Obtengo RtEstadoRentabilidad del padre
        RtEstadosRentabilidad padre = rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(Math.toIntExact(idPadre));
        //Obtengo el valor Oferta del padre
        BigDecimal ofertaPadre = padre.getValorOferta();
        //Obtengo la rentabilidad Actual-Final del padre
        BigDecimal rentabilidadPadre = padre.getRentabilidadActualFinal();
        //Obtengo el valor oferta de los hijos
        hijos = rtEstadosRentabilidadRepository.getRtEstadosRentHijos(idPadre);
        //Me creo dos variables auxiliares para la media de la rentabilidad
        BigDecimal ofertaHijosTotal = proyectoDTO.getEstadosRentabilidad().getValorOferta();
        for(RtEstadosRentabilidad r : hijos){
            if(!r.getIdProyecto().equals(proyectoDTO.getProyecto().getId())){
                ofertaHijosTotal = ofertaHijosTotal.add(r.getValorOferta());
            }
            else{
                hijoBDD = r;
            }
        }
        //Si no es igual la suma de ofertas de hijos a la del padre y además el padre tiene rentabilidad final en BDD, se elimina dato
        if(!ofertaHijosTotal.equals(ofertaPadre) && rentabilidadPadre != null){
            padre.setRentabilidadActualFinal(null);
            rtEstadosRentabilidadRepository.save(padre);
        }
        //Si la suma de ofertas de hijos es igual a la del padre se realiza el cálculo de la rentabilidad del padre
        if(ofertaHijosTotal.equals(ofertaPadre)){
            //Recorro la lista de hijos para obtener (ingresos - gastos) y sumarlo a la rentabilidad del padre
            for(RtEstadosRentabilidad hijo : hijos){
                BigDecimal rentabilidadHijo = ingresosMenosGastos(hijo.getIdProyecto());
                rentFinalPadre = rentFinalPadre.add(rentabilidadHijo);
            }
            rentFinalPadre = rentFinalPadre.divide(ofertaPadre,4, RoundingMode.HALF_UP);
            rentFinalPadre = rentFinalPadre.multiply(new BigDecimal(100));
            //Guardo la rentabilidad Actual-Final del padre en BDD
            padre.setRentabilidadActualFinal(rentFinalPadre);
            rtEstadosRentabilidadRepository.save(padre);
        }
        if(hijoBDD != null) {
            if (hijoBDD.getValorOferta() != proyectoDTO.getEstadosRentabilidad().getValorOferta() && !ofertaHijosTotal.equals(ofertaPadre)) {
                Integer idCiaDirector = (int) (long) proyectoDTO.getProyecto().getProyectopadre().getUnidadEjecucion().getIdCiaDirector();
                Empleado directorUnidadEjecucion = empleadoRepository.findByIdEmpleadoCia(idCiaDirector);
                String texto_subject = String.format(MailConstants.RENTABILIDAD_PADRE_SUBJECT, proyectoDTO.getProyecto().getProyectopadre().getId(),
                        proyectoDTO.getProyecto().getProyectopadre().getDescripcion());
                String texto_body = String.format(MailConstants.RENTABILIDAD_PADRE_BODY, proyectoDTO.getProyecto().getProyectopadre().getId(),
                        proyectoDTO.getProyecto().getProyectopadre().getDescripcion());
                correos.add(new Mail(directorUnidadEjecucion.getEmail(), proyectoDTO.getProyecto().getProyectopadre().getEmpcomercial().getEmail(),
                        texto_subject, texto_body));
            }
        } else if(!ofertaHijosTotal.equals(ofertaPadre)){
            Integer idCiaDirector = (int) (long) proyectoDTO.getProyecto().getProyectopadre().getUnidadEjecucion().getIdCiaDirector();
            Empleado directorUnidadEjecucion = empleadoRepository.findByIdEmpleadoCia(idCiaDirector);
            String texto_subject = String.format(MailConstants.RENTABILIDAD_PADRE_SUBJECT, proyectoDTO.getProyecto().getProyectopadre().getId(),
                    proyectoDTO.getProyecto().getProyectopadre().getDescripcion());
            String texto_body = String.format(MailConstants.RENTABILIDAD_PADRE_BODY, proyectoDTO.getProyecto().getProyectopadre().getId(),
                    proyectoDTO.getProyecto().getProyectopadre().getDescripcion());
            correos.add(new Mail(directorUnidadEjecucion.getEmail(), proyectoDTO.getProyecto().getProyectopadre().getEmpcomercial().getEmail(),
                    texto_subject, texto_body));
        }

        return correos;
    }

    /**
     * Método para calcular (ingresos - gastos) del proyecto pasado por parámetro
     * @param idP el id del proyecto hijo
     * @return BigDecimal de (ingresos - gastos) del hijo pasado por parámetro
     */
    public BigDecimal ingresosMenosGastos(long idP){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - ingresosMenosGastos", trid);

        Integer idProyecto = Math.toIntExact(idP);
        //Variable para el gasto total del proyecto
        BigDecimal gastos = new BigDecimal(0);
        BigDecimal ingresos = new BigDecimal(0);
        try {
            //Obtenemos los costes por puesto: 0:specialist, 1:pl, 2:developer, 3:designer, 4:becario
            ResponseEntity<List<BigDecimal>> responseCostesPuesto = rentabilidadResource.getCosteHora(Math.toIntExact(idP));
            List<BigDecimal> costesPuesto = responseCostesPuesto.getBody();
            //Obtenemos los ingresos que corresponen al valor Oferta
            ingresos = rtEstadosRentabilidadRepository.getValorOfertaNotNull(idProyecto);
            if(ingresos == null){
                ingresos = new BigDecimal(0);
            }
            log.info("[ingresosMenosGastos]" + "Ingresos del hijo: " + idProyecto + " son: " + ingresos);
            //Obtenemos los gastos: horas por puesto y otros costes
            List<RtEjecuciones> horasPuestoOtrosCostes = rtEjecucionesRepository.findGastosByProyecto(idProyecto);
            for (RtEjecuciones gasto : horasPuestoOtrosCostes) {
                int idTipoCal = gasto.getRtEjecucionesPk().getIdTipoCal();
                if (idTipoCal == 4) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(0)));
                } else if (idTipoCal == 5) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(1)));
                } else if (idTipoCal == 6) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(2)));
                } else if (idTipoCal == 7) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(3)));
                } else if (idTipoCal == 8) {
                    gastos = gastos.add(gasto.getValor());
                } else if (idTipoCal == 14) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(5)));
                } else if (idTipoCal == 15) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(6)));
                } else if (idTipoCal == 16) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(7)));
                } else if (idTipoCal == 17) {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(8)));
                } else {
                    gastos = gastos.add(gasto.getValor().multiply(costesPuesto.get(4)));
                }
                log.info("[ingresosMenosGastos]" + "Gastos parciales del hijo: " + idProyecto + " son: " + gastos);
            }
        } catch (Exception e){
            log.error("[ingresosMenosGastos]"+e);
        }

        log.info("[ingresosMenosGastos]"+"Gastos finales del hijo: "+idProyecto+" son: "+gastos);
        return ingresos.subtract(gastos);
    }

    /**
     * Método que elimina los datos de Rentabilidad (tablas: RtEstadosRentabilidad y RtEjecuciones) del proyecto
     * pasado por parámetro
     * @param idProyecto id del proyecto del cual se eliminan sus datos de Rentabilidad
     */
    public void deleteRentabilidad(long idProyecto){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - deleteRentabilidad", trid);

        rtEstadosRentabilidadRepository.deleteEstadosRentabilidad(idProyecto);
        rtEjecucionesRepository.deleteEjecucion(idProyecto);
    }

    public List<RtEstadosRentabilidad>  getAllConRentabilidad(boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, Date fInicio, Date fFin, List<Long> idsProyectos,
                                                              List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllConRentabilidad", trid);

        List<RtEstadosRentabilidad> proyectos = new ArrayList<>();
        Empleado empleado = SecurityUtils.getCurrentUser();

        filtroRol = rol;

        try {
            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE,er.valorOferta,")
                    .append(" er.rentMinObjetivo,er.rentInicial,er.rentActualFinal")
                    .append(" FROM PR_PROYECTOS p, RT_ESTADOS_RENTABILIDAD er, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
                    .append(" WHERE er.idProyecto = p.ID_PROYECTO")
                    .append(" AND p.ID_CLIENTE = c.ID_CLIENTE")
                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO");

            if (filtroRol == rolRT) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getId());
            } else if (filtroRol == rolRC) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getId());
            } else if (filtroRol == rolRCRT) {
                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getId())
                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getId() + ")");
            } else if (filtroRol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (filtroRol == rolDirector) {
                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                        .replace("[", "(").replace("]", ")"));
            } else if (filtroRol == rolAdmin){

                if(!seccionesElegidas.isEmpty()){
                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsProyectos.isEmpty()){
                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesComercial.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesTecnicos.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                if(!idsCliente.isEmpty()){
                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
                if(activos){
                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
                }

            } else if (filtroRol == rolPM_TAM) {
                if ((empleado.getPuestos().getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getId() + ")");
                    } else {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {

                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdEmpleadoCia() + ")");

                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos && filtroRol!=rolAdmin) {
                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
            }


            Query query = em.createNativeQuery(queryBuilder.toString());
            List<Object[]> data = query.getResultList();
            for (Object[] fields : data) {
                RtEstadosRentabilidad rtEstadosRentabilidad = new RtEstadosRentabilidad();
                rtEstadosRentabilidad.setIdProyecto(Long.valueOf(fields[0].toString()));
                Proyecto datosProyecto = new Proyecto();
                Proyecto datosProyectoPadre = new Proyecto();

                CtClientes datosCliente = new CtClientes();
                datosCliente.setDescripcion(fields[4].toString());
                datosProyecto.setCliente(datosCliente);
                datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
                datosProyecto.setDescripcion(fields[1].toString());
                datosProyecto.setFinicio((java.sql.Date) fields[2]);
                datosProyecto.setFfin((java.sql.Date) fields[3]);
                datosProyecto.setProyectopadre(datosProyectoPadre);
                rtEstadosRentabilidad.setValorOferta((BigDecimal) fields[6]);
                if((filtroRol != rolRT)) { // La rentabilidad Minima Objetivo no es visible por la vista de  RT
                    rtEstadosRentabilidad.setRentabilidadMinimaObjetivo((BigDecimal) fields[7]);
                }
                rtEstadosRentabilidad.setRentabilidadInicial((BigDecimal) fields[8]);
                rtEstadosRentabilidad.setRentabilidadActualFinal((BigDecimal) fields[9]);

                rtEstadosRentabilidad.setProyecto(datosProyecto);

                proyectos.add(rtEstadosRentabilidad);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        return proyectos;
    }
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /**
     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
     */
    public List<Proyecto>  getAllSinRentabilidad(boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, Date fInicio, Date fFin, List<Long> idsProyectos,
                                                 List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllSinRentabilidad", trid);

        List<Proyecto> proyectos = new ArrayList<>();
        Empleado empleado = SecurityUtils.getCurrentUser();

        filtroRol = rol;

        try {
            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE")
                    .append(" FROM PR_PROYECTOS p, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
                    .append(" WHERE p.ID_CLIENTE = c.ID_CLIENTE")
                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO")
                    .append(" AND  p.ID_PROYECTO NOT IN (SELECT idProyecto FROM RT_ESTADOS_RENTABILIDAD)");

            if (filtroRol == rolRT) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getId());
            } else if (filtroRol == rolRC) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getId());
            } else if (filtroRol == rolRCRT) {
                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getId())
                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getId() + ")");
            } else if (filtroRol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (filtroRol == rolDirector) {
                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                        .replace("[", "(").replace("]", ")"));
            } else if (filtroRol == rolAdmin){

                if(!seccionesElegidas.isEmpty()){
                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsProyectos.isEmpty()){
                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesComercial.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesTecnicos.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                if(!idsCliente.isEmpty()){
                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
                if(activos){
                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
                }

            } else if (filtroRol == rolPM_TAM) {
                if ((empleado.getPuestos().getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getId() + ")");
                    } else {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdEmpleadoCia() + ")");

                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos && filtroRol!=rolAdmin) {
                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
            }


            Query query = em.createNativeQuery(queryBuilder.toString());
            List<Object[]> data = query.getResultList();
            for (Object[] fields : data) {
                Proyecto datosProyecto = new Proyecto();
                Proyecto datosProyectoPadre = new Proyecto();
                CtClientes datosCliente = new CtClientes();
                datosProyecto.setId(Integer.valueOf(fields[0].toString()));
                datosCliente.setDescripcion(fields[4].toString());
                datosProyecto.setCliente(datosCliente);
                if(fields[5]!=null){
                    datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
                }
                datosProyecto.setDescripcion(fields[1].toString());
                datosProyecto.setFinicio((java.sql.Date) fields[2]);
                datosProyecto.setFfin((java.sql.Date) fields[3]);
                datosProyecto.setProyectopadre(datosProyectoPadre);
                proyectos.add(datosProyecto);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        return proyectos;
    }

    public Page<RtEstadosRentabilidad> getAllConRentabilidadPageable(Pageable pageable, boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, Date fInicio, Date fFin, List<Long> idsProyectos,
                                                                     List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllConRentabilidadPageable", trid);
        long resultsNumber=0;// Number of results of the query. Is used for pagination
        List<RtEstadosRentabilidad> proyectos = new ArrayList<>();
        Empleado empleado = SecurityUtils.getCurrentUser();

        filtroRol = rol;

        try {
            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE,er.valorOferta,")
                    .append(" er.rentMinObjetivo,er.rentInicial,er.rentActualFinal")
                    .append(" FROM PR_PROYECTOS p, RT_ESTADOS_RENTABILIDAD er, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
                    .append(" WHERE er.idProyecto = p.ID_PROYECTO")
                    .append(" AND p.ID_CLIENTE = c.ID_CLIENTE")
                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO");

            if (filtroRol == rolRT) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getId());
            } else if (filtroRol == rolRC) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getId());
            } else if (filtroRol == rolRCRT) {
                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getId())
                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getId() + ")");
            } else if (filtroRol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (filtroRol == rolDirector) {
                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                        .replace("[", "(").replace("]", ")"));
            } else if (filtroRol == rolAdmin){

                if(!seccionesElegidas.isEmpty()){
                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsProyectos.isEmpty()){
                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesComercial.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesTecnicos.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                if(!idsCliente.isEmpty()){
                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
                if(activos){
                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
                }

            } else if (filtroRol == rolPM_TAM) {
                if ((empleado.getPuestos().getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getId() + ")");
                    } else {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
                    queryBuilder.append(" AND p.ID_SECCION IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdEmpleadoCia() + ")");
                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos && filtroRol!=rolAdmin) {
                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
            }

            // sort by column
            if(pageable.getSort()!=null){
                String sort = "";
                String orderBy = "";
                Iterator<Sort.Order> i = pageable.getSort().iterator();
                while (i.hasNext()) {// solo va a tener un resultado
                    Sort.Order order = i.next();
                    orderBy = order.getProperty();
                    sort = order.getDirection().name();
                }
                if(orderBy != null && (!orderBy.equals(""))) {
                    switch (orderBy) {
                        case "id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO");
                            break;

                        case "proyecto.descripcion":
                            queryBuilder.append(" ORDER BY p.TX_NOMBRE");
                            break;

                        case "proyecto.finicio":
                            queryBuilder.append(" ORDER BY p.F_INICIO");
                            break;

                        case "proyecto.ffin":
                            queryBuilder.append(" ORDER BY p.F_FIN");
                            break;

                        case "proyecto.proyectopadre.id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO_PADRE");
                            break;

                        case "proyecto.cliente.descripcion":
                            queryBuilder.append(" ORDER BY c.TX_NOMBRE");
                            break;

                        case "valorOferta":
                            queryBuilder.append(" ORDER BY er.valorOferta");
                            break;

                        case "rentabilidadMinimaObjetivo":
                            queryBuilder.append(" ORDER BY er.rentMinObjetivo");
                            break;

                        case "rentabilidadInicial":
                            queryBuilder.append(" ORDER BY er.rentInicial");
                            break;

                        case "rentabilidadActualFinal":
                            queryBuilder.append(" ORDER BY er.rentActualFinal");
                            break;

                        default:
                            break;
                    }

                    queryBuilder.append(" " + sort);
                }
            }

            Query query = em.createNativeQuery(queryBuilder.toString());
            query.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
            query.setMaxResults(pageable.getPageSize());

            List<Object[]> data = query.getResultList();
            if(!data.isEmpty()){
                resultsNumber = getResultsNumber(queryBuilder.toString());
            }

            for (Object[] fields : data) {
                RtEstadosRentabilidad rtEstadosRentabilidad = new RtEstadosRentabilidad();
                rtEstadosRentabilidad.setIdProyecto(Long.valueOf(fields[0].toString()));
                Proyecto datosProyecto = new Proyecto();
                Proyecto datosProyectoPadre = new Proyecto();

                CtClientes datosCliente = new CtClientes();
                datosCliente.setDescripcion(fields[4].toString());
                datosProyecto.setCliente(datosCliente);
                datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
                datosProyecto.setDescripcion(fields[1].toString());
                datosProyecto.setFinicio((java.sql.Date) fields[2]);
                datosProyecto.setFfin((java.sql.Date) fields[3]);
                datosProyecto.setProyectopadre(datosProyectoPadre);
                rtEstadosRentabilidad.setValorOferta((BigDecimal) fields[6]);
                if((filtroRol != rolRT)) { // La rentabilidad Minima Objetivo no es visible por la vista de  RT
                    rtEstadosRentabilidad.setRentabilidadMinimaObjetivo((BigDecimal) fields[7]);
                }
                rtEstadosRentabilidad.setRentabilidadInicial((BigDecimal) fields[8]);
                rtEstadosRentabilidad.setRentabilidadActualFinal((BigDecimal) fields[9]);

                rtEstadosRentabilidad.setProyecto(datosProyecto);

                proyectos.add(rtEstadosRentabilidad);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Page<RtEstadosRentabilidad> page = new PageImpl<>(proyectos,pageable,resultsNumber);
        return page;
    }

    /**
     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
     */
    public Page<Proyecto>  getAllSinRentabilidadPageable(Pageable pageable,boolean activos, String userTextFilter, String filtro, int rol, List<Long> seccionesElegidas, Date fInicio, Date fFin, List<Long> idsProyectos,
                                                         List<Long> idsCliente, List<Long> idsResponsablesComercial, List<Long> idsResponsablesTecnicos) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllSinRentabilidadPageable", trid);

        long resultsNumber=0;// Number of results of the query. It s used for pagination
        List<Proyecto> proyectos = new ArrayList<>();
        Empleado empleado = SecurityUtils.getCurrentUser();
        filtroRol = rol;

        try {
            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT p.ID_PROYECTO,p.TX_NOMBRE,p.F_INICIO,p.F_FIN,c.TX_NOMBRE AS nombreCliente,p.ID_PROYECTO_PADRE")
                    .append(" FROM PR_PROYECTOS p, PR_CLIENTES c, CM_ESTADOS_PROYECTO ep")
                    .append(" WHERE p.ID_CLIENTE = c.ID_CLIENTE")
                    .append(" AND p.ID_ESTADO_PRO = ep.ID_ESTADO_PRO")
                    .append(" AND  p.ID_PROYECTO NOT IN (SELECT idProyecto FROM RT_ESTADOS_RENTABILIDAD)");

            if (filtroRol == rolRT) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_PR = ").append(empleado.getId());
            } else if (filtroRol == rolRC) {
                queryBuilder.append(" AND p.ID_RESPONSABLE_CM = ").append(empleado.getId());
            } else if (filtroRol == rolRCRT) {
                queryBuilder.append(" AND ( p.ID_RESPONSABLE_CM = ").append(empleado.getId())
                        .append(" OR p.ID_RESPONSABLE_PR = ").append(empleado.getId() + ")");
            } else if (filtroRol == rolTodos) {
                log.info("No se filtra por nada");
            } else if (filtroRol == rolDirector) {
                queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                        .replace("[", "(").replace("]", ")"));
            } else if (filtroRol == rolAdmin){

                if(!seccionesElegidas.isEmpty()){
                    queryBuilder.append(" AND p.ID_SECCION IN ").append(seccionesElegidas.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsProyectos.isEmpty()){
                    queryBuilder.append(" AND p.ID_PROYECTO IN ").append(idsProyectos.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesComercial.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_CM IN ").append(idsResponsablesComercial.toString()
                            .replace("[", "(").replace("]", ")"));
                }
                if(!idsResponsablesTecnicos.isEmpty()){
                    queryBuilder.append(" AND p.ID_RESPONSABLE_PR IN ").append(idsResponsablesTecnicos.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                if(!idsCliente.isEmpty()){
                    queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                            .replace("[", "(").replace("]", ")"));
                }

                //REVISAR ESTA PARTE PARA FIJAR EL MARGEN DE UN PERIODO
                if(activos){
                    queryBuilder.append(" AND ((p.F_INICIO<=\""+fFin+"\") AND ((F_GARANTIA IS NULL AND F_FIN >= curdate() ) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= curdate() )))\n" +
                            "AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
                }

            } else if (filtroRol == rolPM_TAM) {
                if ((empleado.getPuestos().getIdPuesto() == PuestosEnum.TAM.getIdPuesto())) {
                    if (idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append("(SELECT ID_CLIENTE FROM PR_CLIENTES WHERE ID_EMPLEADO_TAM =" + empleado.getId() + ")");
                    } else {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                } else if (empleado.getPuestos().getIdPuesto() == PuestosEnum.PRODUCT_MANAGER.getIdPuesto()) {
                    queryBuilder.append(" AND p.ID_SECCION  IN (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM =" + empleado.getIdEmpleadoCia() + ")");

                    if (!idsCliente.isEmpty()) {
                        queryBuilder.append(" AND p.ID_CLIENTE IN ").append(idsCliente.toString()
                                .replace("[", "(").replace("]", ")"));
                    }
                }
            }

            if (userTextFilter != null && !userTextFilter.equals("undefined") && !userTextFilter.equals("null")) {
                queryBuilder.append(" AND ( p.ID_PROYECTO LIKE CONCAT('%','").append(userTextFilter).append("','%')")
                        .append(" OR LOWER(p.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(p.ID_PROYECTO_PADRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(ep.TX_DESCRIPCION) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%'))")
                        .append(" OR LOWER(c.TX_NOMBRE) LIKE LOWER(CONCAT('%','").append(userTextFilter).append("','%')))");

            }

            if (activos && filtroRol!=rolAdmin) {
                queryBuilder.append(" AND (((F_GARANTIA IS NULL AND F_FIN >= CURDATE()) OR (F_GARANTIA IS NOT NULL AND F_GARANTIA >= CURDATE())))")
                        .append(" AND (p.ID_ESTADO_PRO = 3 OR p.ID_ESTADO_PRO = 4 OR p.ID_ESTADO_PRO = 6)");
            }

            // sort by column
            if(pageable.getSort()!=null){
                String sort = "";
                String orderBy = "";
                Iterator<Sort.Order> i = pageable.getSort().iterator();
                while (i.hasNext()) {// solo va a tener un resultado
                    Sort.Order order = i.next();
                    orderBy = order.getProperty();
                    sort = order.getDirection().name();
                }
                if(orderBy != null && (!orderBy.equals(""))) {
                    switch (orderBy) {
                        case "id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO");
                            break;

                        case "descripcion":
                            queryBuilder.append(" ORDER BY p.TX_NOMBRE");
                            break;

                        case "finicio":
                            queryBuilder.append(" ORDER BY p.F_INICIO");
                            break;

                        case "ffin":
                            queryBuilder.append(" ORDER BY p.F_FIN");
                            break;

                        case "proyectopadre.id":
                            queryBuilder.append(" ORDER BY p.ID_PROYECTO_PADRE");
                            break;

                        case "cliente.descripcion":
                            queryBuilder.append(" ORDER BY c.TX_NOMBRE");
                            break;

                        default:
                            break;
                    }

                    queryBuilder.append(" " + sort);
                }
            }

            Query query = em.createNativeQuery(queryBuilder.toString());
            query.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
            query.setMaxResults(pageable.getPageSize());

            List<Object[]> data = query.getResultList();

            if(!data.isEmpty()){
                resultsNumber = getResultsNumber(queryBuilder.toString());
            }

            for (Object[] fields : data) {
                Proyecto datosProyecto = new Proyecto();
                Proyecto datosProyectoPadre = new Proyecto();
                CtClientes datosCliente = new CtClientes();
                datosProyecto.setId(Integer.valueOf(fields[0].toString()));
                datosCliente.setDescripcion(fields[4].toString());
                datosProyecto.setCliente(datosCliente);
                if(fields[5]!=null){
                    datosProyectoPadre.setId(Integer.valueOf(fields[5].toString()));
                }
                datosProyecto.setDescripcion(fields[1].toString());
                datosProyecto.setFinicio((java.sql.Date) fields[2]);
                datosProyecto.setFfin((java.sql.Date) fields[3]);
                datosProyecto.setProyectopadre(datosProyectoPadre);
                proyectos.add(datosProyecto);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        Page<Proyecto> page = new PageImpl<>(proyectos,pageable,resultsNumber);

        return page;
    }
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public long getResultsNumber(String queryAux){
        Query query = em.createNativeQuery("SELECT COUNT(*) FROM ("+ queryAux +") AS total;");
        return  ((BigInteger) query.getSingleResult()).longValue();
    }

    public Calendar primerViernesMes(){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - primerViernesMes", trid);

        //Obtenemos el primer viernes del mes en curso
        Calendar cActual=java.util.GregorianCalendar.getInstance();
        int anioActual = cActual.get(GregorianCalendar.YEAR);
        int mesActual = cActual.get(GregorianCalendar.MONTH);
        Calendar primerViernesMes=java.util.GregorianCalendar.getInstance();
        primerViernesMes.set(GregorianCalendar.YEAR,anioActual);
        primerViernesMes.set(GregorianCalendar.MONTH,mesActual);
        primerViernesMes.set(GregorianCalendar.DAY_OF_WEEK,GregorianCalendar.FRIDAY);
        primerViernesMes.set(GregorianCalendar.DAY_OF_WEEK_IN_MONTH, 1);
        return primerViernesMes;
    }

    /**
     *  Metodo que devuelve las fechas para la tabla de ejecucion cuando se amplia la fecha fin de proyecto
     * @param fInicio - fecha de inicio
     * @param fFin - fecha de fin
     * @return - Lista de dias
     */
    public List<Object[]> periodoFechaFinAmpliada(String fInicio, String fFin) {
        int totalDias = 0;
        ArrayList<Date> diasLista = new ArrayList<Date>();
        ArrayList<Date> diasOLista = new ArrayList<Date>();
        ArrayList<Boolean> diasdLista = new ArrayList<Boolean>();
        ArrayList<Boolean> diasdELista = new ArrayList<Boolean>();
//        Object[] arrayResultado = new Object[4];
        int contAux = 0;
        int contAux1 = 0;
        int contAux2 = 0;
        int contAux3 = 0;

        Date fechaInicio = java.sql.Date.valueOf(fInicio);
        Date fechaFin = java.sql.Date.valueOf(fFin);


        //Proyecto proyecto = proyectoRepo.findByIdProAndIsActive(idP);

        //Date fechaInicio = proyecto.getFinicio();
        Calendar finicio = Calendar.getInstance();
        finicio.setTime(fechaInicio);
        //Date fechaFin = proyecto.getFfin();
        Calendar ffin = Calendar.getInstance();
        ffin.setTime(fechaFin);
        int ultimoDiaMes = ffin.getActualMaximum(Calendar.DAY_OF_MONTH);
        int anioFin = ffin.get(Calendar.YEAR);
        int mesFin = ffin.get(Calendar.MONTH);
        ffin.set(anioFin,mesFin,ultimoDiaMes);
        Calendar fechaAux = Calendar.getInstance();
        Date fAux = null;
        Calendar cActual = Calendar.getInstance();
        cActual.set(Calendar.HOUR_OF_DAY, 0);
        cActual.set(Calendar.MINUTE, 0);
        cActual.set(Calendar.SECOND, 0);
        cActual.set(Calendar.MILLISECOND, 0);
        Date fechaActual = new Date(cActual.getTime().getTime());

        while ((finicio.compareTo(ffin))<=0 ) {
            fechaAux.setTime(fechaInicio);
            fechaAux.add(Calendar.DAY_OF_YEAR, 1);

            if ((finicio.get(Calendar.MONTH)+1) != (fechaAux.get(Calendar.MONTH)+1)) {
                diasLista.add(fechaInicio);
                diasOLista.add(fechaInicio);
                diasdLista.add(new Boolean(false));
                if((fechaInicio.compareTo(fechaActual))<0){
                    diasdELista.add(new Boolean(true));
                }
                else{
                    diasdELista.add(new Boolean(false));
                }
                finicio.add(Calendar.DAY_OF_YEAR, 1);
                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
                totalDias++;
            } else {
                finicio.add(Calendar.DAY_OF_YEAR, 1);
                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
            }


        }
        diasdLista.add((new Boolean(true)));
        diasdELista.add((new Boolean(true)));
        int tamaño = diasLista.size();
        Date [] dias = new Date[tamaño];
        for(Date fecha : diasLista){
            dias[contAux] = fecha;
            contAux++;
        }

        int tamaño1 = diasOLista.size();
        Date [] diasO = new Date[tamaño1];
        for(Date fecha : diasOLista){
            diasO[contAux1] = fecha;
            contAux1++;
        }

        int tamaño2 = diasdLista.size();
        Boolean [] d = new Boolean[tamaño2];
        for(Boolean fecha : diasdLista){
            d[contAux2] = fecha;
            contAux2++;
        }

        int tamaño3 = diasdELista.size();
        Boolean [] dE = new Boolean[tamaño3];
        for(Boolean fecha : diasdELista){
            dE[contAux3] = fecha;
            contAux3++;
        }

//        vm.diasO.push("Total Proyecto ");
//        vm.dias.push("Total Proyecto ");
//        vm.dias.push("Horas Disponibles ");
//        vm.dias.push("% Horas Disponibles ");
        List<Object []> lista = new ArrayList<Object[]>();
        lista.add(dias);
        lista.add(diasO);
//        List<Date> periodo = diasLista;
        lista.add(d);
        lista.add(dE);

        return lista;
    }

    /**
     *  Metodo que devuelve las fechas para la tabla de ejecucion
     * @return - Lista de dias
     */
    public List<Object[]> getPeriodo(Long idP) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getPeriodo", trid, RequestMethod.GET);

        int totalDias = 0;
        ArrayList<Date> diasLista = new ArrayList<Date>();
        ArrayList<Date> diasOLista = new ArrayList<Date>();
        ArrayList<Boolean> diasdLista = new ArrayList<Boolean>();
        ArrayList<Boolean> diasdELista = new ArrayList<Boolean>();
        int contAux = 0;
        int contAux1 = 0;
        int contAux2 = 0;
        int contAux3 = 0;


        Proyecto proyecto = proyectoRepo.findById(idP);

        Date fechaInicio = proyecto.getFinicio();
        Calendar finicio = Calendar.getInstance();
        finicio.setTime(fechaInicio);
        Date fechaFin = proyecto.getFfin();
        Calendar ffin = Calendar.getInstance();
        ffin.setTime(fechaFin);
        int ultimoDiaMes = ffin.getActualMaximum(Calendar.DAY_OF_MONTH);
        int anioFin = ffin.get(Calendar.YEAR);
        int mesFin = ffin.get(Calendar.MONTH);
        ffin.set(anioFin,mesFin,ultimoDiaMes);
        Calendar fechaAux = Calendar.getInstance();
        Date fAux = null;
        Calendar cActual = Calendar.getInstance();
        cActual.set(Calendar.HOUR_OF_DAY, 0);
        cActual.set(Calendar.MINUTE, 0);
        cActual.set(Calendar.SECOND, 0);
        cActual.set(Calendar.MILLISECOND, 0);
        Date fechaActual = new Date(cActual.getTime().getTime());

        Calendar cMesSiguiente = Calendar.getInstance();
        cMesSiguiente.set(Calendar.HOUR_OF_DAY, 0);
        cMesSiguiente.set(Calendar.MINUTE, 0);
        cMesSiguiente.set(Calendar.SECOND, 0);
        cMesSiguiente.set(Calendar.MILLISECOND, 0);
        cMesSiguiente.add(Calendar.MONTH, 1);
        Date mesSiguiente = new Date(cMesSiguiente.getTime().getTime());

        while ((finicio.compareTo(ffin))<=0 ) {
            fechaAux.setTime(fechaInicio);
            fechaAux.add(Calendar.DAY_OF_YEAR, 1);

            if ((finicio.get(Calendar.MONTH)+1) != (fechaAux.get(Calendar.MONTH)+1)) {
                diasLista.add(fechaInicio);
                diasOLista.add(fechaInicio);
                if((fechaInicio.compareTo(fechaActual))<0){
                    diasdELista.add(new Boolean(true));
                }
                else{
                    diasdELista.add(new Boolean(false));
                }
                if((fechaInicio.compareTo(mesSiguiente))<0){
                    diasdLista.add(new Boolean(true));
                }
                else{
                    diasdLista.add(new Boolean(false));
                }
                finicio.add(Calendar.DAY_OF_YEAR, 1);
                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
                totalDias++;
            } else {
                finicio.add(Calendar.DAY_OF_YEAR, 1);
                fechaInicio = (new java.sql.Date(finicio.getTimeInMillis()));
            }


        }
        diasdLista.add((new Boolean(true)));
        diasdELista.add((new Boolean(true)));
        int tamaño = diasLista.size();
        Date [] dias = new Date[tamaño];
        for(Date fecha : diasLista){
            dias[contAux] = fecha;
            contAux++;
        }

        int tamaño1 = diasOLista.size();
        Date [] diasO = new Date[tamaño1];
        for(Date fecha : diasOLista){
            diasO[contAux1] = fecha;
            contAux1++;
        }

        int tamaño2 = diasdLista.size();
        Boolean [] d = new Boolean[tamaño2];
        for(Boolean fecha : diasdLista){
            d[contAux2] = fecha;
            contAux2++;
        }

        int tamaño3 = diasdELista.size();
        Boolean [] dE = new Boolean[tamaño3];
        for(Boolean fecha : diasdELista){
            dE[contAux3] = fecha;
            contAux3++;
        }

        List<Object []> lista = new ArrayList<Object[]>();
        lista.add(dias);
        lista.add(diasO);
        lista.add(d);
        lista.add(dE);

        return lista;
    }

    /**
     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo cuando se asigna un nuevo padre. Tambien devuelve si es padre o hijo
     * @param idProyecto - Id del proyecto
     * @param idProyectoPadre - Id del proyecto Padre
     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
     */
    public List<Object> getDatosAsignarNuevoPadre(Long idProyecto, Long idProyectoPadre) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getDatosAsignarNuevoPadre", trid);

        List<Long> hijos = null;
        BigDecimal ofertaDisponible = null;
        //Compruebo si el proyecto es padre
        boolean esPadre = proyectoRepo.isProyectFather(idProyecto.intValue());
        boolean esHijo = false;
        //Compruebo si el proyecto es hijo
        if(idProyectoPadre!=0){
            esHijo=true;
        }
        if(esHijo){ // Si el padre es el 0 tiene disponible la oferta que le de la gana
            ofertaDisponible = rtEstadosRentabilidadRepository.getValorOferta(idProyectoPadre);
            hijos = proyectoRepo.getProyectosHijos(idProyectoPadre);
            for(long id : hijos){
                if(id != idProyecto){
                    BigDecimal ofertaHijo = rtEstadosRentabilidadRepository.getValorOferta(id);
                    if(ofertaHijo != null){
                        ofertaDisponible = ofertaDisponible.subtract(ofertaHijo);
                    }
                }
            }
        }
        List<Object> cosas = new ArrayList<>();
        cosas.add(esPadre);
        cosas.add(esHijo);
        cosas.add(ofertaDisponible);
        return cosas;
    }

    /**
     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo. Tambien devuelve si es padre o hijo
     * @param idProyecto - Id del proyecto
     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
     */
    public List<Object> getPadre(Long idProyecto) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getPadre", trid);
        List<Long> hijos = null;
        BigDecimal ofertaDisponible = null;
        //Compruebo si el proyecto es padre
        boolean esPadre = proyectoRepo.isProyectFather(idProyecto.intValue());
        //Compruebo si el proyecto es hijo
        boolean esHijo = proyectoRepo.isProyectHijo(idProyecto.intValue());
        if(esHijo == true){
            long idProyectoPadre = proyectoRepo.getPadre(idProyecto.intValue());
            ofertaDisponible = rtEstadosRentabilidadRepository.getValorOfertaPadre(idProyectoPadre);
            hijos = proyectoRepo.getProyectosHijos(idProyectoPadre);
            for(long id : hijos){
                if(id != idProyecto){
                    BigDecimal ofertaHijo = rtEstadosRentabilidadRepository.getValorOfertaPadre(id);
                    if(ofertaHijo != null && ofertaDisponible != null){
                        ofertaDisponible = ofertaDisponible.subtract(ofertaHijo);
                    }
                }
            }
        }
        List<Object> cosas = new ArrayList<>();
        cosas.add(esPadre);
        cosas.add(esHijo);
        cosas.add(ofertaDisponible);
        return cosas;
    }

    /**
     * Metodo para obtener los costes hora de los puestos de un proyecto utilizando la tabla historico y master
     * @param idP - id del proyecto
     * @return - Lista con los costes
     */
    public List<BigDecimal> getCosteHora(Long idP) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getCosteHora", trid);
        java.sql.Date fInicioProyecto = proyectoRepo.findFechaInicio(Math.toIntExact(idP));
        long idSpecialist = 14;
        long idPl = 13;
        long idDesigner = 6;
        long idDeveloper = 7;
        long idBecario = 4;
        long idAnalistaInteligencia = 16;
        long idAnalistaJuniorInteligencia = 2;
        long idAnalistaDatos = 18;
        long idAnalistaJuniorDatos = 19;
        BigDecimal specialist;
        BigDecimal specialistMaster;
        BigDecimal specialistHistorico;
        specialistMaster = puestosRepository.costeHoraByCategoria(Math.toIntExact(idSpecialist));
        specialistHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto,Math.toIntExact(idSpecialist));
        if(specialistHistorico != null){
            specialist = specialistHistorico;
        }
        else{
            specialist = specialistMaster;
        }

        BigDecimal pl;
        BigDecimal plMaster;
        BigDecimal plHistorico;
        plMaster = puestosRepository.costeHoraByCategoria(Math.toIntExact(idPl));
        plHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, Math.toIntExact(idPl));
        if(plHistorico != null){
            pl = plHistorico;
        }
        else{
            pl = plMaster;
        }

        BigDecimal designer;
        BigDecimal designerMaster;
        BigDecimal designerHistorico;
        designerMaster = puestosRepository.costeHoraByCategoria(Math.toIntExact(idDesigner));
        designerHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, Math.toIntExact(idDesigner));
        if(designerHistorico != null){
            designer = designerHistorico;
        }
        else{
            designer = designerMaster;
        }

        BigDecimal developer;
        BigDecimal developerMaster;
        BigDecimal developerHistorico;
        developerMaster = puestosRepository.costeHoraByCategoria(Math.toIntExact(idDeveloper));
        developerHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, Math.toIntExact(idDeveloper));
        if(developerHistorico != null){
            developer = developerHistorico;
        }
        else{
            developer = developerMaster;
        }

        BigDecimal becario;
        BigDecimal becarioMaster;
        BigDecimal becarioHistorico;
        becarioMaster = puestosRepository.costeHoraByCategoria(Math.toIntExact(idBecario));
        becarioHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, Math.toIntExact(idBecario));
        if(becarioHistorico != null){
            becario = becarioHistorico;
        }
        else{
            becario = becarioMaster;
        }

        BigDecimal analistaInteligencia;
        BigDecimal analistaInteligenciaMaster;
        BigDecimal analistaInteligenciaHistorico;
        analistaInteligenciaMaster = puestosRepository.costeHoraByCategoria(Math.toIntExact(idAnalistaInteligencia));
        analistaInteligenciaHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, Math.toIntExact(idAnalistaInteligencia));
        if(analistaInteligenciaHistorico != null){
            analistaInteligencia = analistaInteligenciaHistorico;
        }
        else{
            analistaInteligencia = analistaInteligenciaMaster;
        }

        BigDecimal analistaJuniorInteligencia;
        BigDecimal analistaJuniorInteligenciaMaster;
        BigDecimal analistaJuniorInteligenciaHistorico;
        analistaJuniorInteligenciaMaster = puestosRepository.costeHoraByCategoria(Math.toIntExact(idAnalistaJuniorInteligencia));
        analistaJuniorInteligenciaHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, Math.toIntExact(idAnalistaJuniorInteligencia));
        if(analistaJuniorInteligenciaHistorico != null){
            analistaJuniorInteligencia = analistaJuniorInteligenciaHistorico;
        }
        else{
            analistaJuniorInteligencia = analistaJuniorInteligenciaMaster;
        }

        BigDecimal analistaDatos;
        BigDecimal analistaDatosMaster;
        BigDecimal analistaDatosHistorico;
        analistaDatosMaster = puestosRepository.costeHoraByCategoria(Math.toIntExact(idAnalistaDatos));
        analistaDatosHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, Math.toIntExact(idAnalistaDatos));
        if(analistaJuniorInteligenciaHistorico != null){
            analistaDatos = analistaDatosHistorico;
        }
        else{
            analistaDatos = analistaDatosMaster;
        }

        BigDecimal analistaJuniorDatos;
        BigDecimal analistaJuniorDatosMaster;
        BigDecimal analistaJuniorDatosHistorico;
        analistaJuniorDatosMaster = puestosRepository.costeHoraByCategoria(Math.toIntExact(idAnalistaJuniorDatos));
        analistaJuniorDatosHistorico = puestosRepository.costeHoraBycategoriaHistorico(fInicioProyecto, Math.toIntExact(idAnalistaJuniorDatos));
        if(analistaJuniorInteligenciaHistorico != null){
            analistaJuniorDatos = analistaJuniorDatosHistorico;
        }
        else{
            analistaJuniorDatos = analistaJuniorDatosMaster;
        }

        List<BigDecimal> costesMedio = new ArrayList<>();
        costesMedio.add(specialist);
        costesMedio.add(pl);
        costesMedio.add(designer);
        costesMedio.add(developer);
        costesMedio.add(becario);
        costesMedio.add(analistaInteligencia);
        costesMedio.add(analistaJuniorInteligencia);
        costesMedio.add(analistaDatos);
        costesMedio.add(analistaJuniorDatos);

        return costesMedio;
    }

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
     */
    public List<RtEstadosRentabilidad> getAllrentabilidadEstados() {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getAllrentabilidadEstados", trid);

        return rtEstadosRentabilidadRepository.proyectosRentabilidadGetAll();
    }

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos activos
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
     */
    public List<RtEstadosRentabilidad> getActivosrentabilidadEstados() {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getActivosrentabilidadEstados", trid);

        return rtEstadosRentabilidadRepository.proyectosRentabilidadGetActivos();
    }

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de un proyecto por su id
     * @param idProyecto - ide del proyecto
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
     */
    public RtEstadosRentabilidad getProyectosRentabilidad(Integer idProyecto) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getDatosAsignarNuevoPadre", trid);

        return rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(idProyecto);
    }

    /**
     * Metodo para obtener los datos de la ejecucion de rentabilidad de un proyecto por su id
     * @param idP - ide del proyecto
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
     */
    public List<RentabilidadDTO> getProyectoEjecucion(long idP) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getProyectoEjecucion", trid);

        int idProyecto = (int)idP;
        //Lista final que hay que pasarle al front
        List<RentabilidadDTO> ejecucionesDTO = new ArrayList<>();
        try{
            ejecucionesDTO = rtEjecucionesRepository.findAllById(idProyecto);

        }
        catch (Exception e) {
            log.error(e);
        }

        return ejecucionesDTO;
    }

    /**
     * Metodo que comprueba si el proyecto introducido por parametros tiene analistas
     * @param idP - ide del proyecto a comprobar
     * @return Boolean indicando si contiene empleados con puesto de analista
     */
    public Boolean projectWithAnalysts(Long idP) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - projectWithAnalysts", trid);
        List<Long> puestosAnalysts = new ArrayList<>();
        puestosAnalysts.add((long) PuestosEnum.ANALISTA_INTELIGENCIA.getIdPuesto());
        puestosAnalysts.add((long) PuestosEnum.ANALISTA_JUNIOR_DATOS.getIdPuesto());
        puestosAnalysts.add((long) PuestosEnum.ANALISTA_DATOS.getIdPuesto());
        puestosAnalysts.add((long) PuestosEnum.ANALISTA_JUNIOR.getIdPuesto());

        boolean hasAnalysts = proyectoService.projectWithAnalysts(idP, puestosAnalysts);
        return hasAnalysts;
    }

    /**
     * Metodo que vuelva los datos de las tablas de imputaciones en la tabla de ejecucion de rentabilidad
     * @param fechaInicioRango - fecha de inicio
     * @param fechaFinRango - fecha de fin
     * @param idsProyecto - lista con los ids de proyecto
     */
    public void integrarIAsRentabilidad(String fechaInicioRango, String fechaFinRango, List<Integer> idsProyecto) throws ParseException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - integrarIAsRentabilidad", trid);

        Integer idCiaSistema = 0; //ID del usuario de alta o modificadión: 0
        log.info("[CRON VOLCADO DE DATOS IAS] "+"HA COMENZADO EL CRON DE LA INTEGRACION DE IA'S CON RENTABILIDAD");
        log.info("[CRON VOLCADO DE DATOS IAS] "+"Fecha Inicio Rango: {}, Fecha Fin Rango: {}", fechaInicioRango, fechaFinRango);
        String fechaInicio = "2019-01-01";
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        Date inicio = null;
        try{
            inicio = new Date((formato.parse(fechaInicio)).getTime());
            // Fecha a partir de la cual entra en Producción Rentabilidad
            String fRent = "2020-08-05";
            java.sql.Date fInicioRent = null;
            fInicioRent = (java.sql.Date) new Date((formato.parse(fRent)).getTime());
            List<RtEjecuciones> ejecuciones;
            //Si hubiesen datos de horas habría que eliminarlos para actualizarlos a las IAs
            java.sql.Date fActual = new java.sql.Date(Calendar.getInstance().getTime().getTime());
            java.sql.Date inicioRango = (java.sql.Date) new Date((formato.parse(fechaInicioRango)).getTime());
            java.sql.Date finRango = (java.sql.Date) new Date((formato.parse(fechaFinRango)).getTime());
            List<Integer> idsProyectoInt = new ArrayList<>();

            if(idsProyecto != null){
                for(Integer idP : idsProyecto){
                    Integer id = (int) (long) idP;
                    idsProyectoInt.add(id);
                }
                ejecuciones = rtEjecucionesRepository.findHorasToUpdateByProyectos(fActual, inicioRango, finRango, idsProyectoInt);
            } else{
                ejecuciones = rtEjecucionesRepository.findHorasToUpdate(fActual, inicioRango, finRango);
            }

            if(ejecuciones != null || ejecuciones.size() != 0) {
                rtEjecucionesRepository.deleteInBatch(ejecuciones);
            }
            // Fecha actual
            Calendar cActual = java.util.GregorianCalendar.getInstance();
            //Obtenemos el primer viernes del mes en curso
            Calendar primerViernesMes = primerViernesMes();
            log.info("[CRON VOLCADO DE DATOS IAS] "+"PRIMER VIERNES MES: "+primerViernesMes.get(GregorianCalendar.DATE));
            //Si es el primer viernes de mes debemos eliminar los datos de esta columna de mes para horas total, horas pl...
            boolean esPrimerViernes = false;
            if(primerViernesMes.get(Calendar.YEAR)==cActual.get(Calendar.YEAR)&&primerViernesMes.get(Calendar.MONTH)==cActual.get(Calendar.MONTH)
                    &&primerViernesMes.get(Calendar.DAY_OF_MONTH)==cActual.get(Calendar.DAY_OF_MONTH)){
                esPrimerViernes = true;
                cActual.set(Calendar.DAY_OF_MONTH,1);
                cActual.add(Calendar.MONTH,-1);
                java.sql.Date mesActual = (java.sql.Date) new Date (cActual.getTimeInMillis());
                List<Integer> idsProyectos = rtEjecucionesRepository.findIds();
                for(int idProyecto : idsProyectos) {
                    updateGradoAvance(idProyecto,esPrimerViernes,mesActual);
                }
            }
            List<Integer> idsPadres = new ArrayList<>();
            idsPadres = proyectoRepo.getIdsPadres();
            idsPadres.removeIf(Objects::isNull);
            //Para la subida excepcional del 18/09/2020 (cuando se haga la subida se elimina)
            Calendar c = Calendar.getInstance();
            java.sql.Timestamp fechaInicioIAs = new Timestamp(c.getTimeInMillis());

            List<ImputacionHoras> ias = new ArrayList<>();
            //Se obtienen todas las IAs de proyectos activos a partir de Enero de 2019, cuya tipo de actividad sea 21
            //(Desarrollo del proyecto)
            try {
                if(idsProyecto != null){
                    ias = imputacionHorasRepository.imputacionesProyectoActivoByFechaInicioAndIdsProyectos(fInicioRent, idsPadres,
                            fechaInicioIAs, inicioRango, finRango, idsProyecto);
                } else{
                    ias = imputacionHorasRepository.imputacionesProyectoActivoByFechaInicio(fInicioRent, idsPadres, fechaInicioIAs, inicioRango, finRango);
                }

                log.info("[CRON VOLCADO DE DATOS IAS] "+"FIN OBTENCION IAS");
                log.info("[CRON VOLCADO DE DATOS IAS] "+"NUMERO IAS A ANALIZAR: "+ias.size());
            } catch (Exception e) {
                log.error("[CRON VOLCADO DE DATOS IAS] "+"Error al obtener las IA's a analizar"+e);
            }

            for(ImputacionHoras ia : ias) {
                try {

                    long idProyectoLong = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getProyecto().getId();
                    int idProyecto = (int) idProyectoLong;
                    Integer idEmpleadoCia = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getEmpleado().getIdEmpleadoCia();
                    BigDecimal valorIA = ia.getNumeroHoras();
                    java.sql.Date fechaIA = ia.getImputacionHorasPK().getfActividad();
                    Calendar fechaIACalendar = Calendar.getInstance();
                    fechaIACalendar.setTime(fechaIA);
                    fechaIACalendar.set(Calendar.DAY_OF_MONTH, 1);
                    java.sql.Date mes = (java.sql.Date) new Date(fechaIACalendar.getTimeInMillis());
                    int idTipocal;
                    long categoria = getCategoriaEnFechaIAS(idEmpleadoCia,fechaIA);
                    log.info("[CRON VOLCADO DE DATOS IAS] "+"IA numero: " + ias.indexOf(ia)+" idCiaEmpleado: "+ia.getImputacionHorasPK().
                            getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getEmpleado().getIdEmpleadoCia()+
                            " idProyecto: "+idProyecto+" Fecha Imputacion: "+fechaIA);

                    if (categoria == 13) {
                        idTipocal = 5;
                    } else if (categoria == 6) {
                        idTipocal = 6;
                    } else if (categoria == 7) {
                        idTipocal = 7;
                    } else if (categoria == 4) {
                        idTipocal = 13;
                    } else if (categoria == 16) {
                        idTipocal = 14;
                    } else if (categoria == 2) {
                        idTipocal = 15;
                    } else if (categoria == 18) {
                        idTipocal = 16;
                    } else if (categoria == 19) {
                        idTipocal = 17;
                    }
                    else {
                        idTipocal = 4;
                    }
                    if (rtEjecucionesRepository.rentEjecucionByIds(idProyecto, idTipocal, mes) == false) {
                        try{
                            rtEjecucionesRepository.save(idProyecto, idTipocal, mes, valorIA, idCiaSistema);
                        } catch(Exception e){
                            log.error("[CRON VOLCADO DE DATOS IAS] "+"Error al insertar la IA "+ias.indexOf(ia));
                            logError.error("[CRON VOLCADO DE DATOS IAS] "+ Utilities.printStackTrace(e));
                            throw e;
                        }
                    } else {
                        BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
                        valorAux = valorAux.add(valorIA);
                        try{
                            rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
                        } catch(Exception e){
                            log.error("[CRON VOLCADO DE DATOS IAS] "+"Error al hacer update de la IA "+ias.indexOf(ia));
                            logError.error("[CRON VOLCADO DE DATOS IAS] "+ Utilities.printStackTrace(e));
                            throw e;
                        }

                    }
                }catch(Exception e){
                    log.error("[CRON VOLCADO DE DATOS IAS] "+"Error al obtener los datos de la IA "+e);
                    logError.error("[CRON VOLCADO DE DATOS IAS] "+ Utilities.printStackTrace(e));
                    throw e;
                }

            }

        } catch (Exception e) {
            log.error("[CRON VOLCADO DE DATOS IAS] "+"Error en cron Integración IA's con Rentabilidad"+e);
            logError.error("[CRON VOLCADO DE DATOS IAS] "+ Utilities.printStackTrace(e));
            throw e;
        }

        log.info("[CRON VOLCADO DE DATOS IAS] "+"HA FINALIZADO EL CRON DE LA INTEGRACION DE IA'S CON RENTABILIDAD");
    }

    /**
     * Metodo para calcular la rentabilidad de los proyectos padre en funcion del los hijos
     */
    @Transactional(rollbackFor = Exception.class)
    public void getProyectosHijosToUpdateProyectoPadre() {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getProyectosHijosToUpdateProyectoPadre", trid);

        List<Proyecto> proyectosActualizarPadre = new ArrayList<>();
        List<Integer> proyectosActualizarRent = new ArrayList<>();
        BigDecimal cero = new BigDecimal(0);
        try{
            proyectosActualizarRent = rtEjecucionesRepository.getProyectosUpdateRent();
            for(int idProyecto : proyectosActualizarRent){
                long idProyectoLong = (long) idProyecto;
                RtEstadosRentabilidad estadosRentabilidad = new RtEstadosRentabilidad();
                estadosRentabilidad = rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(Math.toIntExact(idProyectoLong));
                BigDecimal ingresosMenosGastos = ingresosMenosGastos(idProyectoLong);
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
            for(Proyecto p : proyectosActualizarPadre){
                if(p.getProyectopadre().getId() != 0){
                    rentabilidadPadre(p);
                }
            }
        } catch (Exception e){
            log.error("[getProyectosHijosToUpdateProyectoPadre]"+e);
            logError.error("[getProyectosHijosToUpdateProyectoPadre] "+ Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que integra las ias con la tabla ejecucion semana a semana y realiza los correspondientes calculos
     */
    public void integrarIAsRentabilidadSemanal() {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - integrarIAsRentabilidadSemanal", trid);

        log.info("[CRON SEMANAL RENTABILIDAD]"+"INICIO INTEGRACION IAS");
        //ID del usuario de alta o modificadión: 0
        Integer idCiaSistema = 0;
        // Fecha actual
        Calendar cActual = java.util.GregorianCalendar.getInstance();
        //Obtener fecha de la semana anterior (lanzamiento del cron anterior) para saber qué IA's debemos tener en cuenta
        Calendar c = Calendar.getInstance();

        try {
            //Le quito una semana para PRO
            //c.add(Calendar.WEEK_OF_YEAR, -1);
            //Le quito un día (para las pruebas en PRE y poder probar cada día en vez de cada semana como será en PRO)
            c.add(Calendar.DATE, -1);
            //Convierto a Date ya que las fechas de la entidad IMPUTACIONES HORAS están en Date
            java.sql.Timestamp fechaInicioIAs = new Timestamp(c.getTimeInMillis());
            //Obtenemos el primer viernes del mes en curso
            Calendar primerViernesMes = primerViernesMes();
            log.info("[CRON SEMANAL RENTABILIDAD]" + "PRIMER VIERNES MES: " + primerViernesMes.get(GregorianCalendar.DATE));
            //Si es el primer viernes de mes debemos eliminar los datos de esta columna de mes para horas total, horas pl...
            List<RtEjecuciones> ejecuciones;
            boolean esPrimerViernes = false;
            String mesAnioAux = null;
            if (primerViernesMes.get(Calendar.YEAR) == cActual.get(Calendar.YEAR) && primerViernesMes.get(Calendar.MONTH) == cActual.get(Calendar.MONTH) && primerViernesMes.get(Calendar.DAY_OF_MONTH) == cActual.get(Calendar.DAY_OF_MONTH)) {
                esPrimerViernes = true;
                cActual.set(Calendar.DAY_OF_MONTH, 1);
                java.sql.Date mesActual = (java.sql.Date) new Date(cActual.getTimeInMillis());
                ejecuciones = rtEjecucionesRepository.findByUpdateFirstFriday(mesActual);
                rtEjecucionesRepository.deleteInBatch(ejecuciones);
                cActual.add(Calendar.MONTH, -1);
                java.sql.Date mesAnterior = (java.sql.Date) new Date(cActual.getTimeInMillis());
                List<Integer> idsProyectos = rtEjecucionesRepository.findIds();
                for (int idProyecto : idsProyectos) {
                    updateGradoAvance(idProyecto, esPrimerViernes, mesAnterior);
                }
            }
            List<Integer> idsPadres = new ArrayList<>();
            idsPadres = proyectoRepo.getIdsPadres();
            idsPadres.removeIf(Objects::isNull);
            //Obtenemos las IAs de la ultima semana pasando por parametro la fecha a la que se lanzo por ultima vez el cron
            List<ImputacionHoras> ias = new ArrayList<>();
            ias = imputacionHorasRepository.imputacionesUltimaSemana(fechaInicioIAs, idsPadres);
            log.info("[CRON SEMANAL RENTABILIDAD]" + "NUMERO IAS A ANALIZAR: " + ias.size());
            log.info("[CRON SEMANAL RENTABILIDAD]" + "FIN OBTENCION IAS");
            for (ImputacionHoras ia : ias) {
                long idProyectoLong = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getProyecto().getId();
                int idProyecto = (int) idProyectoLong;
                long idEmpleado = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getEmpleado().getId();
                Integer idEmpleadoCia = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getEmpleado().getIdEmpleadoCia();
                java.sql.Date fechaInicioIA = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getfInicio();
                java.sql.Date fechaFinIA = ia.getImputacionHorasPK().getProyectoImputado().getProyectoImputadoPK().getPeriodoImputacion().getPeriodoImputacionPK().getfFin();
                java.sql.Date fechaIA = ia.getImputacionHorasPK().getfActividad();
                long tipoAct = ia.getImputacionHorasPK().getTipoActividad().getIdTipoActividad();
                Character estadoIA = ia.getImputacionHorasPK().getProyectoImputado().getEstado();
                Calendar fechaIACalendar = Calendar.getInstance();
                fechaIACalendar.setTime(fechaIA);
                fechaIACalendar.set(Calendar.DAY_OF_MONTH, 1);
                java.sql.Date mes = (java.sql.Date) new Date(fechaIACalendar.getTimeInMillis());
                long categoria = getCategoriaEnFechaIAS(idEmpleadoCia,fechaIA);
                log.info("[CRON SEMANAL RENTABILIDAD]" + "Categoría del empleado " + idEmpleado + " en la fecha de imputación " + fechaIA + " :" + categoria);
                int idTipocal;
                BigDecimal nHoras = ia.getNumeroHoras();
                log.info("[CRON SEMANAL RENTABILIDAD]" + "ANALIZANDO IA: " + idEmpleado + "-" + idProyecto + "-" + estadoIA + "-" + nHoras);
                if (categoria == 13) {
                    idTipocal = 5;
                } else if (categoria == 6) {
                    idTipocal = 6;
                } else if (categoria == 7) {
                    idTipocal = 7;
                } else if (categoria == 4) {
                    idTipocal = 13;
                } else if (categoria == 16) {
                    idTipocal = 14;
                } else if (categoria == 2) {
                    idTipocal = 15;
                } else if (categoria == 18) {
                    idTipocal = 16;
                } else if (categoria == 19) {
                    idTipocal = 17;
                }
                else {
                    idTipocal = 4;
                }
                //Obtenemos el histórico anterior a la ultima fecha de lanzaminto del cron
                BigDecimal nHorasH;
                nHorasH = imputacionHorasRepository.iaNHorasHistorico2(idEmpleado, idProyectoLong, fechaInicioIA, fechaFinIA, fechaIA, tipoAct, fechaInicioIAs);
                Character estadoH;
                estadoH = imputacionHorasRepository.iaEstadoHistorico2(idEmpleado, idProyectoLong, fechaInicioIA, fechaFinIA, fechaInicioIAs);
                if(estadoH == null){
                    estadoH = PENDIENTE.getValue().charAt(0);
                }
                log.info("[CRON SEMANAL RENTABILIDAD]" + "IA HISTORICO: " + nHorasH + "-" + estadoH);

                //Las horas imputadas en esta semana se suman directamenre para los siguientes casos
                if ((estadoH.equals(PENDIENTE.getValue().charAt(0)) && nHorasH == null && !estadoIA.equals(RECHAZADO.getValue().charAt(0))) ||
                        (estadoH.equals(RECHAZADO.getValue().charAt(0)) && (!estadoIA.equals(RECHAZADO.getValue().charAt(0))))) {
                    log.info("[CRON SEMANAL RENTABILIDAD]" + "Se suman horas: " + nHoras);
                    if (!rtEjecucionesRepository.rentEjecucionByIds(idProyecto, idTipocal, mes)) {
                        rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHoras, idCiaSistema);
                    } else {
                        BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
                        valorAux = valorAux.add(nHoras);
                        rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
                    }
                } else if (nHorasH != null) {
                    //Se suma la diferencia de horas entre el histórcio y la imputación actual de esta semana en los siguientes casos
                    if ((estadoH.equals(PENDIENTE.getValue().charAt(0)) && nHoras.compareTo(nHorasH) != 0 && !estadoIA.equals(RECHAZADO.getValue().charAt(0))) ||
                            (!estadoH.equals(RECHAZADO.getValue().charAt(0)) && nHoras.compareTo(nHorasH) != 0 && !estadoIA.equals(RECHAZADO.getValue().charAt(0)))) {
                        BigDecimal nHorasFinal = nHoras.subtract(nHorasH);
                        log.info("[CRON SEMANAL RENTABILIDAD]" + "Se suman horas: " + nHorasFinal);
                        if (!rtEjecucionesRepository.rentEjecucionByIds(idProyecto, idTipocal, mes)) {
                            rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHorasFinal, idCiaSistema);
                        } else {
                            BigDecimal horasAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
                            nHorasFinal = nHorasFinal.add(horasAux);
                            rtEjecucionesRepository.update(idProyecto, idTipocal, mes, nHorasFinal, idCiaSistema);
                        }
                    }
                    //Se restan las horas de la semana anterior (tabla master) en los siguientes casos
                    else if (!estadoH.equals(RECHAZADO.getValue().charAt(0)) && nHoras.compareTo(nHorasH) == 0 && estadoIA.equals(RECHAZADO.getValue().charAt(0))) {
                        log.info("[CRON SEMANAL RENTABILIDAD]" + "Se restan horas: " + nHoras);
                        BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
                        if(valorAux == null){
                            nHoras = new BigDecimal(0).subtract(nHoras);
                            rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHoras, idCiaSistema);
                        } else{
                            valorAux = valorAux.subtract(nHoras);
                            rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
                        }

                    }
                    //Se restan las horas de la semana anterior (tabla histórico) en los siguientes casos
                    else if (!estadoH.equals(RECHAZADO.getValue().charAt(0)) && nHoras.compareTo(nHorasH) != 0 && estadoIA.equals(RECHAZADO.getValue().charAt(0))) {
                        log.info("[CRON SEMANAL RENTABILIDAD]" + "Se restan horas: " + nHorasH);
                        BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
                        if(valorAux == null){
                            nHorasH = new BigDecimal(0).subtract(nHorasH);
                            rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHorasH, idCiaSistema);
                        } else{
                            valorAux = valorAux.subtract(nHorasH);
                            rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
                        }

                    }
                }
                //Se restan las horas de la semana anterior (tabla master) en los siguientes casos
                else if (nHorasH == null && !estadoH.equals(RECHAZADO) && estadoIA.equals(RECHAZADO)) {
                    log.info("[CRON SEMANAL RENTABILIDAD]" + "Se restan horas: " + nHoras);
                    BigDecimal valorAux = rtEjecucionesRepository.findValorByPK(idProyecto, idTipocal, mes);
                    if(valorAux == null){
                        nHoras = new BigDecimal(0).subtract(nHoras);
                        rtEjecucionesRepository.save(idProyecto, idTipocal, mes, nHoras, idCiaSistema);
                    } else{
                        valorAux = valorAux.subtract(nHoras);
                        rtEjecucionesRepository.update(idProyecto, idTipocal, mes, valorAux, idCiaSistema);
                    }

                }
            }
        } catch(Exception e){
            log.error("[CRON SEMANAL RENTABILIDAD]"+" Error: "+e);
        }
        log.info("[CRON SEMANAL RENTABILIDAD]"+"HA FINALIZADO EL CRON DE LA INTEGRACION DE IA'S CON RENTABILIDAD");
    }

    /**
     * Metodo que calcula la rentabilidad del proyecto padre
     * @param p - proyecto
     */
    private void rentabilidadPadre(Proyecto p){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - rentabilidadPadre", trid, RequestMethod.GET);
        log.info("[rentabilidadPadre]"+"Inicio Calculo Rentabilidad Final:" +p.getId());
        try {
            long idPadre = p.getProyectopadre().getId();
            //Variable para la rentabilidad final del padre
            BigDecimal rentFinalPadre = new BigDecimal(0);
            List<RtEstadosRentabilidad> hijos;
            RtEstadosRentabilidad hijoBDD = null;
            // Obtengo RtEstadoRentabilidad del padre
            RtEstadosRentabilidad padre = rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(Math.toIntExact(idPadre));
            if (padre != null) {
                //Obtengo el valor Oferta del padre
                BigDecimal ofertaPadre = padre.getValorOferta();
                //Obtengo la rentabilidad Actual-Final del padre
                BigDecimal rentabilidadPadre = padre.getRentabilidadActualFinal();
                //Obtengo el valor oferta de los hijos
                hijos = rtEstadosRentabilidadRepository.getRtEstadosRentHijos(idPadre);
                //Me creo dos variables auxiliares para la media de la rentabilidad
                BigDecimal ofertaHijosTotal = rtEstadosRentabilidadRepository.getValorOferta(p.getId());
                for (RtEstadosRentabilidad r : hijos) {
                    if (!r.getIdProyecto().equals(p.getId())) {
                        ofertaHijosTotal = ofertaHijosTotal.add(r.getValorOferta());
                    } else {
                        hijoBDD = r;
                    }
                }
                log.info("[rentabilidadPadre]"+" Oferta del padre: " +ofertaPadre+" Oferta hijos: "+ofertaHijosTotal);
                //Si no es igual la suma de ofertas de hijos a la del padre y además el padre tiene rentabilidad final en BDD, se elimina dato
                if (!ofertaHijosTotal.equals(ofertaPadre) && rentabilidadPadre != null) {
                    padre.setRentabilidadActualFinal(null);
                    rtEstadosRentabilidadRepository.save(padre);
                }
                //Si la suma de ofertas de hijos es igual a la del padre se realiza el cálculo de la rentabilidad del padre
                if (ofertaHijosTotal.equals(ofertaPadre)) {
                    log.info("[rentabilidadPadre]"+"Oferta hijos == oferta Padre:" +ofertaPadre);
                    //Recorro la lista de hijos para obtener (ingresos - gastos) y sumarlo a la rentabilidad del padre
                    for (RtEstadosRentabilidad hijo : hijos) {
                        BigDecimal rentabilidadHijo = ingresosMenosGastos(hijo.getIdProyecto());
                        log.info("[rentabilidadPadre]"+"Ingresos-gastos del hijo: " +hijo.getProyecto()+" es: "+rentabilidadHijo);
                        rentFinalPadre = rentFinalPadre.add(rentabilidadHijo);
                    }
                    rentFinalPadre = rentFinalPadre.divide(ofertaPadre, 4, RoundingMode.HALF_UP);
                    rentFinalPadre = rentFinalPadre.multiply(new BigDecimal(100));
                    log.info("[rentabilidadPadre]"+"Rentabilidad del padre: " +padre.getIdProyecto());
                    //Guardo la rentabilidad Actual-Final del padre en BDD
                    if(rentFinalPadre.compareTo(new BigDecimal(1000)) < 0 && rentFinalPadre.compareTo(new BigDecimal(-1000)) > 0){
                        padre.setRentabilidadActualFinal(rentFinalPadre);
                        rtEstadosRentabilidadRepository.save(padre);
                    }
                }
            }
        }
        catch(Exception e){
            log.error(e);
            logError.error("[rentabilidadPadre]"+ Utilities.printStackTrace(e));
            throw e;

        }
        log.info("Fin Calculo Rentabilidad Final:" +p.getId());
    }


}
