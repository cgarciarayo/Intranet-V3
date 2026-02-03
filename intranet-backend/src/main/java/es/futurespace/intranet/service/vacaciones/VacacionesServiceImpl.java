package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.vacaciones.*;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.excel.ConsultaAdminVacacionesExcelView;
import es.futurespace.intranet.excel.ConsultaDiasVacacionesPasadasExcelView;
import es.futurespace.intranet.excel.ConsultaVacacionesRestantesExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.solicitudes.SolicitudesSobreesfuerzoRepository;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.constants.VacacionesConstants;
import es.futurespace.intranet.utils.empleados.EmpleadosUtil;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.enums.RolesEnum;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;
import static es.futurespace.intranet.utils.enums.EstadoVacacionesEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_ADMIN;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_JEFE_PROYECTO;
import static java.time.temporal.ChronoUnit.DAYS;

@Service
@Log4j2
public class VacacionesServiceImpl implements VacacionesService {

    /* Constantes de clase */
    private static final String CONTENIDO_LITERAL = Constants.CONTENIDO_LITERAL;

    private static final String VACACIONES_RESTANTES = Constants.VACACIONES_RESTANTES;

    private static final String CONTENT_DISPOSITION = Constants.CONTENT_DISPOSITION;
    private static final String ADMINISTRACION = Constants.ADMINISTRACION;
    private static final String DIRECTOR = Constants.DIRECTOR;
    private static final String MANAGER = Constants.MANAGER;
    private static final String RT = Constants.RT;
    private static final String VALIDADOR = Constants.VALIDADOR;
    private static final String FORMATO_EXCEL = Constants.FORMATO_EXCEL;
    private static final String ESTADO = Constants.ESTADO;
    private static final String PROYECTOS = VacacionesConstants.PROYECTOS_VACACIONES;

    // Opciones del gestor de envio de correos de vacaciones
    private static final String MAIL_OPTION_SAVE = VacacionesConstants.MAIL_OPTION_SAVE;
    private static final String MAIL_OPTION_CANCEL = VacacionesConstants.MAIL_OPTION_CANCEL;
    private static final String MAIL_OPTION_VALIDATED = VacacionesConstants.MAIL_OPTION_VALIDATED;
    private static final String MAIL_OPTION_REJECTED = VacacionesConstants.MAIL_OPTION_REJECTED;
    private static final String MAIL_DATE_FORMAT = VacacionesConstants.DATE_FORMAT_DDMMYYYY;
    private static final String HOLIDAYS = VacacionesConstants.PETICIONESVACACIONES_VACACIONES;

    /* Constantes de respuesta al completar la validación*/
    private static final Integer RESPONSE_VALIDATION_COMPLETED_BY_ALL_PL_AND_MANAGER = 1;
    private static final Integer RESPONSE_VALIDATION_COMPLETED_BY_ALL_PL = 2;
    private static final Integer RESPONSE_VALIDATION_BY_PL_AND_MANAGER = 3;
    private static final Integer RESPONSE_VALIDATION_BY_PL = 4;
    private static final Integer RESPONSE_REJECTED_BY_PL = 5;

    private final EmpleadosService empleadosService;
    private final RolesService rolesService;
    private final EquiposTrabajoRepository equiposTrabajoRepository;
    private final EmpleadosRepository empleadosRepository;
    private final EquiposTrabajoService equiposTrabajoService;
    private final CalendarioService calendarioService;
    private final PeriodosVacacionesRepository periodosVacacionesRepository;
    private final SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository;
    private final SolicitudesVacacionesRepository solicitudesVacacionesRepository;
    private final ProyectoRepository proyectoRepository;
    private final PeriodoImputacionesRepository periodoImputacionesRepository;
    private final IaImputacionesHorasRepository imputacionesHorasRepository;
    private final IaImputacionesProyectosRepository imputacionesProyectosRepository;
    private final ConsultaAdminVacacionesExcelView consultaAdminVacaciones;
    private final ConsultaVacacionesRestantesExcelView consultaVacacionesRestantes;
    private final ConsultaDiasVacacionesPasadasExcelView consultaDiasVacacionesPasadas;
    private final EmailService mailService;
    private final RolesEmpleadoRepository rolesEmpleadoRepository;
    private final SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository;

    public VacacionesServiceImpl(EmpleadosService empleadosService, RolesService rolesService, EmpleadosRepository empleadosRepository,
                                 EquiposTrabajoService equiposTrabajoService, CalendarioService calendarioService,
                                 PeriodosVacacionesRepository periodosVacacionesRepository,
                                 SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository,
                                 SolicitudesVacacionesRepository solicitudesVacacionesRepository, ProyectoRepository proyectoRepository,
                                 PeriodoImputacionesRepository periodoImputacionesRepository, IaImputacionesHorasRepository imputacionesHorasRepository,
                                 IaImputacionesProyectosRepository imputacionesProyectosRepository, ConsultaAdminVacacionesExcelView consultaAdminVacaciones, ConsultaDiasVacacionesPasadasExcelView consultaDiasVacacionesPasadas,
                                 EmailService mailService, ConsultaVacacionesRestantesExcelView consultaVacacionesRestantes, RolesEmpleadoRepository rolesEmpleadoRepository, EquiposTrabajoRepository equiposTrabajoRepository,
                                 SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository) {

        this.rolesService = rolesService;
        this.mailService = mailService;
        this.empleadosService = empleadosService;
        this.empleadosRepository = empleadosRepository;
        this.equiposTrabajoService = equiposTrabajoService;
        this.calendarioService = calendarioService;
        this.periodosVacacionesRepository = periodosVacacionesRepository;
        this.solicitudesVacacionesRepository = solicitudesVacacionesRepository;
        this.solicitudesVacacionesProyectoRepository = solicitudesVacacionesProyectoRepository;
        this.proyectoRepository = proyectoRepository;
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.consultaAdminVacaciones = consultaAdminVacaciones;
        this.consultaDiasVacacionesPasadas = consultaDiasVacacionesPasadas;
        this.consultaVacacionesRestantes = consultaVacacionesRestantes;
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;
        this.equiposTrabajoRepository = equiposTrabajoRepository;
        this.solicitudesSobreesfuerzoRepository = solicitudesSobreesfuerzoRepository;
    }

    //////////////////////////////////////////////// Solicitudes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Devuelve todas las solicitudes de vacaciones del empleado dado por su idCiaEmpleado
     *
     * @param idCiaEmpleado idCia del empleado a obener sus solicitudes de vacaciones
     * @return List<VcPeriodosVacaciones> lista con las solicitudes de vacaciones del empleado
     */
    @Override
    public List<ValidacionesVacacionesDTO> getUserVacationPeriods(Integer idCiaEmpleado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_GET_SOLICITUD_VACACIONES, userLoggedIn, idCiaEmpleado);
        try {
            List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);
            return getValidacionesVacacionesDTOS(periodosVacaciones);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
    @Override
    public List<ValidacionesVacacionesDTO> getUserVacationPeriodsEstado(Integer idCiaEmpleado,Integer idEstadoVacaciones) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_GET_SOLICITUD_VACACIONES, userLoggedIn, idCiaEmpleado);
        try {
            List<VcPeriodosVacaciones> periodosVacaciones = (idEstadoVacaciones ==null)? periodosVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado):
                    periodosVacacionesRepository.findByIdCiaEmpleadoEstado(idCiaEmpleado, idEstadoVacaciones);
            return getValidacionesVacacionesDTOS(periodosVacaciones);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<ValidacionesVacacionesDTO> getVacacionesValidadasEmpleado() throws IntranetException {
        Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();

        List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdCiaEmpleadoValidadas(idCiaEmpleado);
        return getValidacionesVacacionesDTOS(periodosVacaciones);
    }

    /**
     * Guarda todas las solicitudes de vacaciones de la lista vacationPeriodList en BD del empleado dado por su idCia y
     * su idOficina
     *
     * @param idCiaEmpleado   idCia del empleado que al que se le quieren guardar vacaciones
     * @param diasSolicitados lista de solicitudes de vacaciones que se quieren guardar
     * @return GeneratedRequestDTO objeto cuyos parámetros son:
     * 1- Una lista de todas las solicitudes de vacaciones del empleado dado por su idCio e idOficina
     * 2- Un booleano el cual sirve para saber si han ocurrido o no errores a la hora de enviar algún correo
     * @throws IntranetException:  Error al validar las solicitudes o los parametros de entrada
     * @throws MessagingException: Error al enviar correos
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class, isolation = Isolation.SERIALIZABLE)
    public List<VcPeriodosVacaciones> saveUserVacationPeriods(List<Date> diasSolicitados, Integer idCiaEmpleado,String vista) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info(LogConstants.LOG_SAVE_PERIODO_VACACIONES,
                userLoggedIn, idCiaEmpleado, diasSolicitados.size());
        int correoCodError=0;
        try {
            /* Validaciones iniciales */
            EmEmpleados empleadoSolicitante = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);

            CaCalendariosVacaciones calendariosVacaciones = calendarioService.getVacationDataByIdOfficeAndYear(
                    empleadoSolicitante.getIdOficina(), diasSolicitados.get(0).toLocalDate().getYear());
            if (calendariosVacaciones == null) {
                log.error(LogConstants.LOG_CALENDARIO_VACACIONES_NOT_FOUND,
                        userLoggedIn, idCiaEmpleado, IntranetException.class.getSimpleName());
                throw new IntranetException(VACATION_CALENDAR_NOT_FOUND);
            }

            /* Ordenacion de dias solicitados */
            Collections.sort(diasSolicitados);

            /* Validacion de dias, generacion de solicitudes y guardado */
            List<VcPeriodosVacaciones> generatedRequest = new ArrayList<>();
            if (!diasSolicitados.isEmpty()) {
                /*Compruebo que no se pidan días a pasado y a futuro en la misma solicitud*/
                if (diasSolicitados.get(0).before(new java.util.Date()) || diasSolicitados.get(0).equals(new java.util.Date())) {
                    for (Date fecha : diasSolicitados.subList(1, diasSolicitados.size())) {
                        if (fecha.after(new java.util.Date())) {
                            log.error(LogConstants.LOG_PETICION_PASADO_FUTURO_ERROR,
                                    userLoggedIn, IntranetException.class.getSimpleName());
                            throw new IntranetException(CAN_NOT_REQUEST_PAST_AND_PRESENT_DAYS_AT_ONCE);
                        }
                    }
                }

                List<PrProyectos> proyectsEmployeeListWithoutFilter = equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(idCiaEmpleado, diasSolicitados.get(0));
                List<PrProyectos> proyectosNoExentosDeValidarPorPL = comprobarExentosDeValidarPorPL(idCiaEmpleado, proyectsEmployeeListWithoutFilter);
                List<PrProyectos> proyectsEmployeeList = comprobarFechaFinEquipoDeTrabajoEmpleado(idCiaEmpleado, proyectosNoExentosDeValidarPorPL, diasSolicitados);
                validateDatesRequested(diasSolicitados, empleadoSolicitante, calendariosVacaciones, userLoggedIn);
                generatedRequest = generateVacationPeriod(diasSolicitados,
                        empleadoSolicitante, calendariosVacaciones, proyectsEmployeeList, userLoggedIn, userUidCia);

                /* Updating pending vacation days of the employee */
                VcSolicitudesVacaciones vcSolicitudesVacaciones = solicitudesVacacionesRepository
                        .findByIdSolicitudVacaciones(generatedRequest.get(0).getIdSolicitudVacaciones());


                empleadosService.updateVacationDaysEmployee(
                        idCiaEmpleado,
                        Optional.ofNullable(vcSolicitudesVacaciones.getDiasPasadoConsumidos()).orElse(0),
                        Optional.ofNullable(vcSolicitudesVacaciones.getDiasPresenteConsumidos()).orElse(0),
                        Optional.ofNullable(vcSolicitudesVacaciones.getDiasSobreEsfuerzoConsumidos()).orElse(0),
                        Optional.ofNullable(vcSolicitudesVacaciones.getDiasFuturoConsumidos()).orElse(0),
                        userUidCia);
                String vistaRRHH="solicitudVacacionesAdmin";
                if(vistaRRHH.equals(vista)){
                    saveSolicitudProyectos(vcSolicitudesVacaciones.getIdSolicitudVacaciones(),VALIDADA.getIdEstadoVacaciones(),proyectsEmployeeList);
                        solicitudesVacacionesRepository.updateEstadoVacaciones(vcSolicitudesVacaciones.getIdSolicitudVacaciones(),PENDIENTE_RRHH.getIdEstadoVacaciones(),
                                vcSolicitudesVacaciones.getIdCiaUsuarioModi(), null);
                }else{
                    /* Save projects of employee */
                    saveSolicitudProyectos(vcSolicitudesVacaciones.getIdSolicitudVacaciones(),
                            vcSolicitudesVacaciones.getIdEstadoVacaciones(), proyectsEmployeeList);
                }

                /* Repeat operations for every vacation requests generated*/
                for (VcPeriodosVacaciones vacationPeriod : generatedRequest) {
                    periodosVacacionesRepository.saveAndFlush(vacationPeriod);
                }

                /* Sending mails to validators */
                Integer idSolicitudVacaciones= generatedRequest.get(0).getIdSolicitudVacaciones();
                VcSolicitudesVacaciones solVac = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(idSolicitudVacaciones);
                SolicitudesVacacionesDTO solVacDto = new SolicitudesVacacionesDTO(solVac.getIdSolicitudVacaciones(), solVac.getIdEstadoVacaciones(), solVac.getEstadoVacaciones(), solVac.getIdCiaEmpleado(), null, solVac.getDescripcion(), solVac.getDiasPasadoConsumidos(), solVac.getDiasPresenteConsumidos(), solVac.getDiasSobreEsfuerzoConsumidos(), solVac.getFechaAlta());



                try {
                    vacationPeriodMailSender(solVacDto, MAIL_OPTION_SAVE, userUidCia, false);
                }
                catch (Exception e){
                    correoCodError = 1;
                    solicitudesVacacionesRepository.updateVacationRequestCorreoCodError(correoCodError,idSolicitudVacaciones);
                }
                
            }

            return generatedRequest;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Cancela una solicitud de vacaciones dada por su idPeriodoVacaciones
     *
     * @param idSolicitudVacaciones identificador único de la solicitud de vacaciones
     * @param userUidCia            idCia del usuario que cancela las vacaciones
     * @return VcPeriodosVacaciones objeto solicitud de vacaciones borrado
     * @throws IntranetException:  Fallo de las validaciones
     * @throws MessagingException: Error al enviar correos NULL_ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    public VcSolicitudesVacaciones cancelVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException {
        String userLoggedIn = userUidCia == 0 ?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
                SecurityUtils.getCurrentUserLogin();

        VcSolicitudesVacaciones cancelledVacationRequest;
        log.info(LogConstants.LOG_CANCEL_SOLICITUD_VACACIONES_ID,
                userLoggedIn, idSolicitudVacaciones);

        try {
            /* Validations */
            if (idSolicitudVacaciones == null) {
                log.error(LogConstants.LOG_SOLICITUD_VACACIONES_NULL_ID,
                        userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(NULL_ID);
            }

            Optional<VcSolicitudesVacaciones> response = solicitudesVacacionesRepository.findById(idSolicitudVacaciones);

            if (response.isEmpty()) {
                log.error(LogConstants.LOG_SOLICITUD_VACACIONES_ID_NOT_NULL,
                        userLoggedIn, idSolicitudVacaciones, IntranetException.class.getSimpleName());
                throw new IntranetException(NULL_ID);
            } else {
                cancelledVacationRequest = response.get();
                validateCancelVacationRequest(cancelledVacationRequest, userUidCia);
            }

            //Devolver días de sobreesfuerzo a los registros de EM_DIAS_SOBREESFUERZO
            int diasSobreEsfuerzoConsumidos  = cancelledVacationRequest.getDiasSobreEsfuerzoConsumidos();
            if(diasSobreEsfuerzoConsumidos>0){
                devolverDiasSobreesfuerzo(diasSobreEsfuerzoConsumidos, userUidCia, idSolicitudVacaciones);

            }

            /* Updating vacation state to cancel */
            empleadosService.updateVacationDaysEmployee(
                    cancelledVacationRequest.getIdCiaEmpleado(),
                    -Optional.ofNullable(cancelledVacationRequest.getDiasPasadoConsumidos()).orElse(0),
                    -Optional.ofNullable(cancelledVacationRequest.getDiasPresenteConsumidos()).orElse(0),
                    -Optional.ofNullable(cancelledVacationRequest.getDiasSobreEsfuerzoConsumidos()).orElse(0),
                    -Optional.ofNullable(cancelledVacationRequest.getDiasFuturoConsumidos()).orElse(0),
                    userUidCia);

            solicitudesVacacionesRepository.updateEstadoVacaciones(
                    idSolicitudVacaciones,
                    CANCELADA.getIdEstadoVacaciones(),
                    userUidCia,
                    userUidCia != 0 ? CANCELADA.getDescripcion() : VacacionesConstants.CANCELADA_POR_FS);


            /*Comprobación inicial a tabla ias horas, posteriormente a ias proyecto y finalmente a ias periodo*/

            List<VcPeriodosVacaciones> periodoVacacionesSolicitadoValidadoRRHHList = periodosVacacionesRepository.findByIdSolicitudVacacionesEntityList(idSolicitudVacaciones);
            VcSolicitudesVacaciones solicitudVacaciones = null;
            for (VcPeriodosVacaciones periodoVacacionesSolicitadoValidadoRRHH: periodoVacacionesSolicitadoValidadoRRHHList) {
                solicitudVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(idSolicitudVacaciones);
                //Si se encuentra validada se procede al borrado de las imputaciones
                if (solicitudVacaciones.getIdEstadoVacaciones().equals(VALIDADA.getIdEstadoVacaciones()) ||
                        solicitudVacaciones.getIdEstadoVacaciones().equals(DISFRUTADA.getIdEstadoVacaciones())) {
                    Date fechaInicio = periodoVacacionesSolicitadoValidadoRRHH.getFechaInicio();
                    Date fechaFin = periodoVacacionesSolicitadoValidadoRRHH.getFechaFin();

                    Integer idPeriodoImputacion = periodoImputacionesRepository.getIdPeriodoImputacion(periodoVacacionesSolicitadoValidadoRRHH.getIdCiaEmpleado(),
                            fechaInicio, fechaFin, HOLIDAYS);
                    Integer idImputacionProyecto = imputacionesProyectosRepository.getIdImputacionProyecto(idPeriodoImputacion,
                            0, 1, 3);

                    if (idPeriodoImputacion != null && idImputacionProyecto != null) {
                        //Borrado de filas en IAs de la solicitud de vacaciones cancelada
                        imputacionesHorasRepository.borrarIaImputacionHorasPorIdImputacionProyecto(idImputacionProyecto);
                        imputacionesProyectosRepository.deleteIaImputacionProyectoByIdImputacionProyecto(idImputacionProyecto);
                        periodoImputacionesRepository.deleteById(idPeriodoImputacion);
                    }
                }
            }

            /* Sending mails only if the user is not FUTURE SPACE */
            if (userUidCia != 0) {
                vacationPeriodMailSender(createSolicitudVacacionesDTO(cancelledVacationRequest), MAIL_OPTION_CANCEL, userUidCia, false);
            }
            return cancelledVacationRequest;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Devuelve los días de sobreesfuerzo a la tabla EM_DIAS_SOBREESFUERZO en caso de cancelación o rechazo
     *
     * @param diasSobreEsfuerzoConsumidos Los días de sobreesfuerzo que se utilizaron
     * @param empleado            idCia del empleado que solicitó las vacaciones
     */
    public void devolverDiasSobreesfuerzo(Integer diasSobreEsfuerzoConsumidos, Integer empleado, Integer idSolicitudVacaciones){
        List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(idSolicitudVacaciones);
        List<Date> diasSolicitados = new ArrayList<>();
        for(VcPeriodosVacaciones periodo: periodosVacaciones){

            LocalDate start = Instant.ofEpochMilli(periodo.getFechaInicio().getTime())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            LocalDate end = Instant.ofEpochMilli(periodo.getFechaFin().getTime())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            for (LocalDate fecha = start; !fecha.isAfter(end); fecha = fecha.plusDays(1)) {
                diasSolicitados.add(java.sql.Date.valueOf(fecha));
            }
        }

        HashMap<Date, Integer> diasMap = new LinkedHashMap<>();
        for(Date dia: diasSolicitados){
            diasMap.put(dia, 0);
        }

        // La fecha será la key de su posición. El valor será 0 ó 1.
        // 0 -> Fecha no utilizada para sobreesfuerzo
        // 1 -> Fecha utilizada para sobreesfuerzo
        // Con esto se comprobará si la fecha de vacaciones está dentro o fuera de la caducidad.
        for(Map.Entry<Date, Integer> dia: diasMap.entrySet()){
            List<EmDiasSobreesfuerzo> registrosSobreesfuerzo = solicitudesSobreesfuerzoRepository.getSolicitudesSEFechaValidaParaCancelar(empleado, dia.getKey());
            if(dia.getValue()==0){
                for(EmDiasSobreesfuerzo reg: registrosSobreesfuerzo){
                    Integer diferenciaDias = reg.getNumeroDias()-reg.getDiasPorConsumir();
                    if(diasSobreEsfuerzoConsumidos>0 && dia.getValue()==0 && diferenciaDias>0){
                        reg.setDiasPorConsumir(reg.getDiasPorConsumir()+1);
                        reg.setFechaModi(new Timestamp(System.currentTimeMillis()));
                        dia.setValue(1);
                        diasSobreEsfuerzoConsumidos--;
                    }
                }
            }
        }
    }

    public void cancelAllRequestVacaciones(Integer idCiaEmpleado) throws MessagingException, IntranetException {
        List<VcSolicitudesVacaciones> solicitudesVacaciones = solicitudesVacacionesRepository.findSolicitudesByIdCiaEmpleado(idCiaEmpleado);
        for(VcSolicitudesVacaciones vcSolicitudesVacaciones: solicitudesVacaciones) {
            if (vcSolicitudesVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_PL.getIdEstadoVacaciones()) || vcSolicitudesVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_MANAGER.getIdEstadoVacaciones()) ||
                    vcSolicitudesVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_RRHH.getIdEstadoVacaciones()) || vcSolicitudesVacaciones.getIdEstadoVacaciones().equals(VALIDADA.getIdEstadoVacaciones())) {
            cancelVacationRequest(vcSolicitudesVacaciones.getIdSolicitudVacaciones(),idCiaEmpleado);
            }
        }
            }

    /**
     * Actualiza el estado de una solicitud de vacaciones a disfrutada
     *
     * @param idSolicitudVacaciones id de la solicitud de vacaciones a actualizar
     * @param userUidCia            idCia del usuario que realiza la operacion
     */
    @Override
    public void enjoyVacationPeriod(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException {
        String userLoggedIn = userUidCia == 0 ?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
                SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_ACTUALIZAR_SOLICITUD_VACACIONES_ID,
                userLoggedIn, idSolicitudVacaciones, DISFRUTADA);

        try {
            /* Validations */
            if (idSolicitudVacaciones == null) {
                log.error(LogConstants.LOG_SOLICITUD_VACACIONES_NULL_ID,
                        userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(NULL_ID);
            }
            solicitudesVacacionesRepository.updateEstadoVacaciones(idSolicitudVacaciones, DISFRUTADA.getIdEstadoVacaciones(), 0, VacacionesConstants.DISFRUTADA);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Guarda un registro de SolicitudesVacacionesProyecto en BD por cada proyecto en la lista de idProjectsEmployee
     * Estos registros facilitan la búsqueda del PL actual en el proyecto para validar la solicitud de vacaciones
     *
     * @param idSolicitud      el id de la solicitud a la que se quieren asociar los proyectos
     * @param idEstado         el id del estado de la solicitud
     * @param projectsEmployee lista de proyectos asociados al empleado que ha solicitado las vacaciones
     */
    private void saveSolicitudProyectos(Integer idSolicitud, Integer idEstado, List<PrProyectos> projectsEmployee)
            throws IntranetException {

        Integer userIdCia = SecurityUtils.getCurrentUserUidCia();
        VcSolicitudesVacacionesProyecto solicitudVacacionesProyecto;
        for (PrProyectos proyecto : projectsEmployee) {
            if(!proyecto.getIdCiaRT().equals(userIdCia)) {
                solicitudVacacionesProyecto = new VcSolicitudesVacacionesProyecto();
                solicitudVacacionesProyecto.setIdSolicitudVacaciones(idSolicitud);
                solicitudVacacionesProyecto.setIdProyecto(proyecto.getIdProyecto());
                solicitudVacacionesProyecto.setIdCiaUsuarioAlta(userIdCia);
                solicitudVacacionesProyecto.setIdEstadoVacaciones(idEstado);
                solicitudesVacacionesProyectoRepository.save(solicitudVacacionesProyecto);
            }
        }
    }

    /**
     * Método para comprobar si el empleado que ha solicitado vacaciones es RT, en ese caso la solicitud
     * a su proyecto se autovalidará.
     * @param proyecto
     * @return
     * @throws IntranetException
     */
    private Integer obtenerEstadoSiRT(PrProyectos proyecto) throws IntranetException {
        Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();
        if(Objects.equals(proyecto.getResponsableTecnico().getIdCiaEmpleado(), idCiaEmpleado)){
            return PENDIENTE_MANAGER.getIdEstadoVacaciones();
        } else {
            return PENDIENTE_PL.getIdEstadoVacaciones();
        }
    }

    /**
     * Método que genera una lista de solicitudes vacaciones a partir de lo días solicitados.
     * Se tiene en cuenta la fecha de caducidad, los datos del calendario asociado al empleado
     *
     * @param diasSolicitados       List<Date> lista de fechas solicitadas
     * @param empleadoSolicitante   Empleado al cual le corresponden las vacaciones
     * @param calendariosVacaciones CaCalendariosVacaciones correspondiente a los datos de vacaciones del calendario
     * @param proyectosEmpleadoList List<PrProyectos> lista de proyectos en los que el empleado se encuentra actualmente
     * @param userLoggedIn          Nombre de usuario de quien invoca el método
     * @param userUidCia            IdCia del usuario que invoca el método
     * @return List<VcPeriodosVacaciones> lista de solicitudes de vacaciones generada
     * @throws IntranetException Si falla alguna validación
     */
    private List<VcPeriodosVacaciones> generateVacationPeriod(List<Date> diasSolicitados, EmEmpleados empleadoSolicitante,
                                                              CaCalendariosVacaciones calendariosVacaciones, List<PrProyectos> proyectosEmpleadoList,
                                                              String userLoggedIn, Integer userUidCia) throws IntranetException {
        List<VcPeriodosVacaciones> result = new ArrayList<>();

        // Agrupamos las fechas de entrada en listas separadas cada una correspondiente a una solicitud
        List<List<Date>> fechasSolicitudes = new ArrayList<>();
        List<Date> fechasSolicitud = new ArrayList<>();
        Date fechaPuntero;
        boolean isDateConsecutive;
        boolean isPrevDateToday;
        int diasPresenteEmpleado = Optional.ofNullable(empleadoSolicitante.getDiasVacacionesPresente()).orElse(0);
        int diasPasadoEmpleado = Optional.ofNullable(empleadoSolicitante.getDiasVacacionesPasado()).orElse(0);
        int diasSobreEsfuerzoEmpleado = Optional.ofNullable(empleadoSolicitante.getDiasSobreesfuerzo()).orElse(0);
        int diasFuturoEmpleado = Optional.ofNullable(empleadoSolicitante.getDiasVacacionesFuturo()).orElse(0);
        int contadorPresente;
        int contadorPasado;
        int contadorSobreEsfuerzo;
        int contadorFuturo;

        for (int i = 0; i < diasSolicitados.size(); i++) {
            if (i == 0) {
                fechasSolicitud = new ArrayList<>();
                fechasSolicitud.add(diasSolicitados.get(i));
            } else {
                fechaPuntero = diasSolicitados.get(i);
                isDateConsecutive = DAYS.between(diasSolicitados.get(i - 1).toLocalDate(), fechaPuntero.toLocalDate()) <= 1;
                isPrevDateToday = LocalDate.now().isEqual(diasSolicitados.get(i - 1).toLocalDate());

                if (!isDateConsecutive || isPrevDateToday) {
                    fechasSolicitudes.add(fechasSolicitud);
                    fechasSolicitud = new ArrayList<>();
                }
                fechasSolicitud.add(fechaPuntero);
            }
        }
        fechasSolicitudes.add(fechasSolicitud);

        log.debug(LogConstants.LOG_SOLICITUD_VACACIONES_FECHAS,
                userLoggedIn, fechasSolicitudes.size(), diasSolicitados.stream().map(Date::toLocalDate).collect(Collectors.toList()));

        LocalDate hoyLocal = LocalDate.now();
        int year = hoyLocal.getYear();

        Date caducidadActual =
                calendarioService.getVacationDataByIdOfficeAndYear(empleadoSolicitante.getIdOficina(), year).getFechaCaducidad();
        //Calculamos los días consumidos en la solicitud)
        Date caducidadSiguiente =
                    calendarioService.getVacationDataByIdOfficeAndYear(empleadoSolicitante.getIdOficina(), year+1).getFechaCaducidad();

        if(caducidadSiguiente == null){
            int actualYear = LocalDate.now().getYear();
            LocalDate ultimoDia = LocalDate.of(actualYear, 12, 31);
            caducidadSiguiente = Date.valueOf(ultimoDia);
        }
        List<EmDiasSobreesfuerzo> solicitudesSobreesfuerzo = solicitudesSobreesfuerzoRepository.getSolicitudesSEConDias(empleadoSolicitante.getIdCiaEmpleado());
        //Calculamos los días consumidos en la solicitud
        ContadorVacacionesDTO contadoresDias = calculateVacationCounters(
                diasSolicitados, caducidadActual, caducidadSiguiente, diasPresenteEmpleado,
                diasPasadoEmpleado, diasSobreEsfuerzoEmpleado, diasFuturoEmpleado, !empleadoSolicitante.isVacacionesPasadoNoCaducan(),
                solicitudesSobreesfuerzo);

        if (!contadoresDias.isPresent()) {
            log.error(LogConstants.LOG_DIAS_SOLICITADOS_CONSUMIDOS_MISMATCH,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(VACATION_DAYS_DATES_MISMATCH);
        }

        contadorPresente = diasPresenteEmpleado - contadoresDias.getDiasPresente();
        contadorPasado = diasPasadoEmpleado - contadoresDias.getDiasPasado();
        contadorFuturo = diasFuturoEmpleado - contadoresDias.getDiasFuturo();
        contadorSobreEsfuerzo = diasSobreEsfuerzoEmpleado - contadoresDias.getDiasSobreEsfuerzo();

        if(diasSobreEsfuerzoEmpleado!=contadoresDias.getDiasSobreEsfuerzo()){
            restarDiasSobreesfuerzo(contadorSobreEsfuerzo, empleadoSolicitante.getIdCiaEmpleado(), diasSolicitados);
        }


        // Generamos tantas solicitudes como divisiones de fechas se hayan hecho anteriormente
        int i = 0;
        VcPeriodosVacaciones periodosVacaciones = null;
        for (List<Date> fechasList : fechasSolicitudes) {
            log.debug(LogConstants.LOG_FECHA_SOLICITUD_VACACIONES,
                    userLoggedIn, fechasList.stream().map(Date::toLocalDate).collect(Collectors.toList()));

            // Establecemos parámetros y guardamos en la lista
            periodosVacaciones = new VcPeriodosVacaciones();

            periodosVacaciones.setFechaInicio(fechasList.get(0));
            periodosVacaciones.setFechaFin(fechasList.get(fechasList.size() - 1));
            periodosVacaciones.setIdCiaEmpleado(empleadoSolicitante.getIdCiaEmpleado());
            periodosVacaciones.setIdCiaUsuarioAlta(userUidCia);
            periodosVacaciones.setFechaAlta(new Date(System.currentTimeMillis()));
            result.add(periodosVacaciones);

            //Ejecuto esta parte del código solo en la última iteración del bucle
            if (++i == fechasSolicitudes.size()) {
                VcSolicitudesVacaciones solicitudVacaciones = new VcSolicitudesVacaciones();

                solicitudVacaciones.setIdEstadoVacaciones(
                        calcularEstadoVacaciones(periodosVacaciones.getFechaFin(),
                                periodosVacaciones.getIdCiaEmpleado(),
                                proyectosEmpleadoList));

                solicitudVacaciones.setIdCiaEmpleado(empleadoSolicitante.getIdCiaEmpleado());
                solicitudVacaciones.setIdCiaUsuarioAlta(userUidCia);
                solicitudVacaciones.setDiasPresenteConsumidos(contadorPresente);
                solicitudVacaciones.setDiasPasadoConsumidos(contadorPasado);
                solicitudVacaciones.setDiasSobreEsfuerzoConsumidos(contadorSobreEsfuerzo);
                solicitudVacaciones.setDiasFuturoConsumidos(contadorFuturo);


                //Guardo la solicitud en base de datos para que se genere su ID y después lo recupero
                VcSolicitudesVacaciones solicitudVacacionesAux = solicitudesVacacionesRepository.save(solicitudVacaciones);
                solicitudesVacacionesRepository.flush();
                int idSolicitud = solicitudVacacionesAux.getIdSolicitudVacaciones();

                //Añado el idSolicitud a los períodos de vacaciones guardados anteriormente
                for (VcPeriodosVacaciones periodo : result) {
                    periodo.setIdSolicitudVacaciones(idSolicitud);
                }
            }
        }
        return result;
    }

    public void restarDiasSobreesfuerzo(Integer contadorSobreEsfuerzo, Integer userUidCia, List<Date> diasSolicitados){

        HashMap<Date, Integer> diasMap = new LinkedHashMap<>();
        for(Date dia: diasSolicitados){
            diasMap.put(dia, 0);
        }
        int diasSobreesfuerzoADescontar = contadorSobreEsfuerzo;

        // La fecha será la key de su posición. El valor será 0 ó 1.
        // 0 -> Fecha no utilizada para sobreesfuerzo
        // 1 -> Fecha utilizada para sobreesfuerzo
        // Con esto se comprobará si la fecha de vacaciones está dentro o fuera de la caducidad.
        for(Map.Entry<Date, Integer> dia: diasMap.entrySet()){
            List<EmDiasSobreesfuerzo> registrosSobreesfuerzo = solicitudesSobreesfuerzoRepository.getSolicitudesSEConDiasFechaValida(userUidCia, dia.getKey());
            for(EmDiasSobreesfuerzo reg: registrosSobreesfuerzo){
                if(diasSobreesfuerzoADescontar>0 && dia.getValue()==0){
                    reg.setDiasPorConsumir(reg.getDiasPorConsumir()-1);
                    reg.setFechaModi(new Timestamp(System.currentTimeMillis()));
                    dia.setValue(1);
                }
            }
        }
    }

    //////////////////////////////////////////////// Validaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    public List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesVacacionesPendienteValidarPL(Integer userUidCia) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<ValidacionesVacacionesGroupByEmpleadoDTO> validacionesAgrupadasPorEmpleado = new ArrayList<>();

        ValidacionesVacacionesGroupByEmpleadoDTO vacacionesPorEmpleadoDTOAux;

        List<VcSolicitudesVacaciones> solicitudesVacaciones = solicitudesVacacionesRepository.
                findSolicitudPendienteDeValidarPorPLByIdCiaEmpleado(SecurityUtils.getCurrentUserUidCia());
        if (solicitudesVacaciones.isEmpty()) {
            log.info(LogConstants.LOG_PL_SIN_SOLICITUDES_VALIDACION, userLoggedIn);
            return new ArrayList<>();
        }

        List<VcPeriodosVacaciones> periodosVacacionesList;
        ValidacionesVacacionesDTO validacionesVacacionesDTO;
        for (VcSolicitudesVacaciones solicitud : solicitudesVacaciones) {

            validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
            periodosVacacionesList = periodosVacacionesRepository.findByIdSolicitudVacacionesAndPendienteValidarPL(solicitud.getIdSolicitudVacaciones());

            validacionesVacacionesDTO.setSolicitudesVacaciones(createSolicitudVacacionesDTO(solicitud));
            validacionesVacacionesDTO.setPeriodosVacaciones(periodosVacacionesList);

            //Se busca si el empleado ya está añadido al DTO y si no es asi, se añade.
            vacacionesPorEmpleadoDTOAux = validacionesAgrupadasPorEmpleado.stream().filter(
                            dto -> dto.getEmpleado().getIdCiaEmpleado().equals(solicitud.getIdCiaEmpleado()))
                    .findAny().orElse(null);
            if (vacacionesPorEmpleadoDTOAux == null) {
                vacacionesPorEmpleadoDTOAux = new ValidacionesVacacionesGroupByEmpleadoDTO();
                vacacionesPorEmpleadoDTOAux.setEmpleado(EmpleadosUtil.generarEmpleadosDTO(solicitud.getEmpleado()));
                vacacionesPorEmpleadoDTOAux.setValidacionesVacacionesDTOList(new ArrayList<>());
                validacionesAgrupadasPorEmpleado.add(vacacionesPorEmpleadoDTOAux);
            }
            //Se añade la solicitud en la lista asociada al empleado correspondiente
            vacacionesPorEmpleadoDTOAux.getValidacionesVacacionesDTOList().add(validacionesVacacionesDTO);
        }
        log.info(LogConstants.LOG_RT_SOLICITUDES_VALIDACION,
                userLoggedIn, solicitudesVacaciones.size());

        return validacionesAgrupadasPorEmpleado;
    }


        /**
         * Método para obtener los días de vacaciones solicitados de otros empleados de los equipos de trabajo
         *
         * @return lista con los empleados y sus vacaciones que forman parte del equipo de trabajo del PL/validador
         */
    public List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesTeamWork() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<ValidacionesVacacionesGroupByEmpleadoDTO> validacionesAgrupadasPorEmpleado = new ArrayList<>();

        ValidacionesVacacionesGroupByEmpleadoDTO vacacionesPorEmpleadoDTOAux;

        List<VcSolicitudesVacaciones> solicitudesVacaciones = solicitudesVacacionesRepository.
                findSolicitudesByIdCiaRT(SecurityUtils.getCurrentUserUidCia());
        if (solicitudesVacaciones.isEmpty()) {
            log.info(LogConstants.LOG_TEAMWORK_SIN_SOLICITUDES_VALIDACION, userLoggedIn);
            return new ArrayList<>();
        }

        List<VcPeriodosVacaciones> periodosVacacionesList;
        ValidacionesVacacionesDTO validacionesVacacionesDTO;
        for (VcSolicitudesVacaciones solicitud : solicitudesVacaciones) {

            validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
            periodosVacacionesList = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitud.getIdSolicitudVacaciones());

            validacionesVacacionesDTO.setSolicitudesVacaciones(createSolicitudVacacionesDTO(solicitud));
            validacionesVacacionesDTO.setPeriodosVacaciones(periodosVacacionesList);

            //Se busca si el empleado ya está añadido al DTO y si no es asi, se añade.
            vacacionesPorEmpleadoDTOAux = validacionesAgrupadasPorEmpleado.stream().filter(
                            dto -> dto.getEmpleado().getIdCiaEmpleado().equals(solicitud.getIdCiaEmpleado()))
                    .findAny().orElse(null);
            if (vacacionesPorEmpleadoDTOAux == null) {
                vacacionesPorEmpleadoDTOAux = new ValidacionesVacacionesGroupByEmpleadoDTO();
                vacacionesPorEmpleadoDTOAux.setEmpleado(EmpleadosUtil.generarEmpleadosDTO(solicitud.getEmpleado()));
                vacacionesPorEmpleadoDTOAux.setValidacionesVacacionesDTOList(new ArrayList<>());
                validacionesAgrupadasPorEmpleado.add(vacacionesPorEmpleadoDTOAux);
            }
            //Se añade la solicitud en la lista asociada al empleado correspondiente
            vacacionesPorEmpleadoDTOAux.getValidacionesVacacionesDTOList().add(validacionesVacacionesDTO);
        }
        log.info(LogConstants.LOG_TEAMWORK_SOLICITUDES_VALIDACION, userLoggedIn);

        return validacionesAgrupadasPorEmpleado;
    }

    /**
     * Método para revisar las solicitudes de vacaciones que pueden tener conflicto con la solicitud indicada
     *
     * @param idSolicitud la solicitud que se quiere revisar
     * @return una lista de los proyectos
     */
    public List<Integer> findProyectos(@NotNull Integer idSolicitud) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_BUSCAR_CONFLICTOS_VACACIONES,
                userLoggedIn, idSolicitud);
        List<ValidacionesVacacionesConflictoDTO> validacionesVacacionesConflictoDTOList = new ArrayList<>();
        List<Integer> proyectosConConflicto = new ArrayList<>();
        List<VcPeriodosVacaciones> periodosUsuario = periodosVacacionesRepository.findByIdSolicitudVacaciones(idSolicitud);
        List<Integer> proyectosListForRt = proyectoRepository.findIdProyectosWhereEmployeeIsRTOrValidator(
                SecurityUtils.getCurrentUser().getUid());
        List<VcSolicitudesVacaciones> solicitudesARevisar = solicitudesVacacionesRepository.
                findSolicitudesWithSameProjects(idSolicitud, proyectosListForRt);

        if (solicitudesARevisar.isEmpty()) {
            log.info(LogConstants.LOG_SOLICITUDES_REVISAR_VACIO,
                    userLoggedIn, idSolicitud);
            return new ArrayList<>();
        }

        for (VcSolicitudesVacaciones solicitudARevisar : solicitudesARevisar) {
            log.info(LogConstants.LOG_REVISAR_ENTRE_SOLICITUDES,
                    userLoggedIn, idSolicitud, solicitudARevisar.getIdSolicitudVacaciones());

            for (VcPeriodosVacaciones periodoUsuario : periodosUsuario) {
                //Se comprueban si los periodos de la solicitud del usuario coincide con alguno de los demás
                List<VcPeriodosVacaciones> periodosCoincidentes = periodosVacacionesRepository.
                        findPeriodosByDateRangeAndIdSolicitud(solicitudARevisar.getIdSolicitudVacaciones(),
                                periodoUsuario.getFechaInicio(), periodoUsuario.getFechaFin());
                if (!periodosCoincidentes.isEmpty()) {
                    log.info(LogConstants.LOG_COINCIDENCIA_ENTRE_SOLICITUDES,
                            userLoggedIn, idSolicitud, solicitudARevisar.getIdSolicitudVacaciones());
                    //Se construye el DTO con la información del solape
                    ValidacionesVacacionesConflictoDTO vacacionesConflictoDTO = new ValidacionesVacacionesConflictoDTO();
                    vacacionesConflictoDTO.setEmpleado(solicitudARevisar.getEmpleado());
                    vacacionesConflictoDTO.setIdSolicitudVacaciones(solicitudARevisar.getIdSolicitudVacaciones());
                    vacacionesConflictoDTO.setEstadoVacaciones(solicitudARevisar.getEstadoVacaciones());

                    proyectosConConflicto = solicitudesVacacionesProyectoRepository.
                            findIdProyectosComunEntre2Solicitudes(idSolicitud, solicitudARevisar.getIdSolicitudVacaciones());
                    proyectosConConflicto.retainAll(proyectosListForRt);

                    vacacionesConflictoDTO.setIdProyectos(proyectosConConflicto);
                    vacacionesConflictoDTO.setPeriodosVacaciones(periodosVacacionesRepository.
                            findByIdSolicitudVacaciones(solicitudARevisar.getIdSolicitudVacaciones()));
                    validacionesVacacionesConflictoDTOList.add(vacacionesConflictoDTO);
                    break;
                }
            }
        }

        log.info(LogConstants.LOG_REVISAR_ENTRE_SOLICITUDES_FINALIZADO, userLoggedIn, idSolicitud);
        return proyectosConConflicto;

    }
    /**
     * Método para revisar las solicitudes de vacaciones que pueden tener conflicto con la solicitud indicada
     *
     * @param idSolicitud la solicitud que se quiere revisar
     * @return una lista de los conflictos detectados con otras solicitudes
     */
    @Override
    public List<ValidacionesVacacionesConflictoDTO> findConflictos(@NotNull Integer idSolicitud) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_BUSCAR_CONFLICTOS_VACACIONES,
                userLoggedIn, idSolicitud);
        List<ValidacionesVacacionesConflictoDTO> validacionesVacacionesConflictoDTOList = new ArrayList<>();
        List<VcPeriodosVacaciones> periodosUsuario = periodosVacacionesRepository.findByIdSolicitudVacaciones(idSolicitud);
        List<Integer> proyectosListForRt = proyectoRepository.findIdProyectosWhereEmployeeIsRTOrValidator(
                SecurityUtils.getCurrentUser().getUid());
        List<VcSolicitudesVacaciones> solicitudesARevisar = solicitudesVacacionesRepository.
                findSolicitudesWithSameProjects(idSolicitud, proyectosListForRt);

        if (solicitudesARevisar.isEmpty()) {
            log.info(LogConstants.LOG_SOLICITUDES_REVISAR_VACIO,
                    userLoggedIn, idSolicitud);
            return new ArrayList<>();
        }

        for (VcSolicitudesVacaciones solicitudARevisar : solicitudesARevisar) {
            log.info(LogConstants.LOG_REVISAR_ENTRE_SOLICITUDES,
                    userLoggedIn, idSolicitud, solicitudARevisar.getIdSolicitudVacaciones());

            for (VcPeriodosVacaciones periodoUsuario : periodosUsuario) {
                //Se comprueban si los periodos de la solicitud del usuario coincide con alguno de los demás
                List<VcPeriodosVacaciones> periodosCoincidentes = periodosVacacionesRepository.
                        findPeriodosByDateRangeAndIdSolicitud(solicitudARevisar.getIdSolicitudVacaciones(),
                                periodoUsuario.getFechaInicio(), periodoUsuario.getFechaFin());
                if (!periodosCoincidentes.isEmpty()) {
                    log.info(LogConstants.LOG_COINCIDENCIA_ENTRE_SOLICITUDES,
                            userLoggedIn, idSolicitud, solicitudARevisar.getIdSolicitudVacaciones());
                    //Se construye el DTO con la información del solape
                    ValidacionesVacacionesConflictoDTO vacacionesConflictoDTO = new ValidacionesVacacionesConflictoDTO();
                    vacacionesConflictoDTO.setEmpleado(solicitudARevisar.getEmpleado());
                    vacacionesConflictoDTO.setIdSolicitudVacaciones(solicitudARevisar.getIdSolicitudVacaciones());
                    vacacionesConflictoDTO.setEstadoVacaciones(solicitudARevisar.getEstadoVacaciones());

                    List<Integer> proyectosConConflicto = solicitudesVacacionesProyectoRepository.
                            findIdProyectosComunEntre2Solicitudes(idSolicitud, solicitudARevisar.getIdSolicitudVacaciones());
                    proyectosConConflicto.retainAll(proyectosListForRt);

                    vacacionesConflictoDTO.setIdProyectos(proyectosConConflicto);
                    vacacionesConflictoDTO.setPeriodosVacaciones(periodosVacacionesRepository.
                            findByIdSolicitudVacaciones(solicitudARevisar.getIdSolicitudVacaciones()));
                    validacionesVacacionesConflictoDTOList.add(vacacionesConflictoDTO);
                    break;
                }
            }
        }
        log.info(LogConstants.LOG_REVISAR_ENTRE_SOLICITUDES_FINALIZADO, userLoggedIn, idSolicitud);

        return validacionesVacacionesConflictoDTOList;
    }

    /**
     * Método que devuelve una lista de DTOs con el objeto solicitudes de vacaciones pendientes de validar por el PL y el Manager
     * y sus respectivos periodos de vacaciones
     *
     * @return List<ValidacionesVacacionesDTO> lista de DTOs con el objeto solicitudes de vacaciones pendientes de
     * validar por el PL y el Manager y sus respectivos periodos de vacaciones
     */
    @Override
    public List<ValidacionesVacacionesDTO> getSolicitudesVacacionesPendienteValidarPLManager() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.getSolicitudesVacacionesPendienteValidarPLManager();

            return getValidacionesVacacionesDTOS(periodosVacaciones);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve una lista de DTOs con el objeto solicitudes de vacaciones pendientes de validar por RRHH
     * y sus respectivos periodos de vacaciones
     *
     * @return List<ValidacionesVacacionesDTO> lista de DTOs con el objeto solicitudes de vacaciones pendientes de
     * validar por RRHH y sus respectivos periodos de vacaciones
     */
    @Override
    public List<ValidacionesVacacionesDTO> getSolicitudesVacacionesPendienteValidarRRHH() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.getSolicitudesVacacionesPendienteValidarRRHH();

            return getValidacionesVacacionesDTOS(periodosVacaciones);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que busca las solicitudes pendientes de validar del manager que está logueado. Si el empleado en cuestión
     * no es un manager devuelve una excepción
     *
     * @return lista de validaciones pendientes agrupadas por empleado
     */
    @Override
    public List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesVacacionesPendienteValidarByManager()
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<ValidacionesVacacionesGroupByEmpleadoDTO> validacionesAgrupadasPorEmpleado = new ArrayList<>();

        log.info(LogConstants.LOG_MANAGER_SOLICITUDES_VALIDACION, userLoggedIn);
        try {
            ValidacionesVacacionesGroupByEmpleadoDTO vacacionesPorEmpleadoDTOAux;
            //Se obtienen las solicitudes y se van agrupando por empleado
            List<VcSolicitudesVacaciones> solicitudesVacaciones = solicitudesVacacionesRepository.
                    findSolicitudPendienteDeValidarPorManagerByIdCiaManager(SecurityUtils.getCurrentUserUidCia());
            if (solicitudesVacaciones.isEmpty()) {
                log.info(LogConstants.LOG_MANAGER_SIN_SOLICITUDES_VALIDACION, userLoggedIn);
                return new ArrayList<>();
            }
            List<VcPeriodosVacaciones> periodosVacaciones;
            ValidacionesVacacionesDTO validacionesVacacionesDTO;

            for (VcSolicitudesVacaciones solicitud : solicitudesVacaciones) {

                validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
                periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitud.getIdSolicitudVacaciones());

                validacionesVacacionesDTO.setSolicitudesVacaciones(createSolicitudVacacionesDTO(solicitud));
                validacionesVacacionesDTO.setPeriodosVacaciones(periodosVacaciones);

                //Se busca si el empleado ya está añadido al al DTO y si no es asi, se añade.
                vacacionesPorEmpleadoDTOAux = validacionesAgrupadasPorEmpleado.stream().filter(
                                dto -> dto.getEmpleado().getIdCiaEmpleado().equals(solicitud.getIdCiaEmpleado()))
                        .findAny().orElse(null);
                if (vacacionesPorEmpleadoDTOAux == null) {
                    vacacionesPorEmpleadoDTOAux = new ValidacionesVacacionesGroupByEmpleadoDTO();
                    vacacionesPorEmpleadoDTOAux.setEmpleado(EmpleadosUtil.generarEmpleadosDTO(solicitud.getEmpleado()));
                    vacacionesPorEmpleadoDTOAux.setValidacionesVacacionesDTOList(new ArrayList<>());
                    validacionesAgrupadasPorEmpleado.add(vacacionesPorEmpleadoDTOAux);
                }
                //Se añade la solicitud en la lista asociada al empleado correspondiente
                vacacionesPorEmpleadoDTOAux.getValidacionesVacacionesDTOList().add(validacionesVacacionesDTO);
            }
            log.info(LogConstants.LOG_MANAGER_SOLICITUDES_OBTENIDAS, userLoggedIn);

            return validacionesAgrupadasPorEmpleado;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que busca las solicitudes pendientes de validar del manager que está logueado. Si el empleado en cuestión
     * no es un manager devuelve una excepción
     *
     * @return lista de validaciones pendientes agrupadas por empleado
     */
    @Override
    public List<PeriodosVacacionesDTO> getSolicitudesVacacionesEmpleadosPorManager()
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<PeriodosVacacionesDTO> periodosVacacionesDTOList = new ArrayList<>();

        log.info(LogConstants.LOG_MANAGER_SOLICITUDES_VALIDACION, userLoggedIn);
        try {
            List<Integer> idCiaEmpleados = empleadosRepository.findIdCiaEmpleadoByIdCiaManager(SecurityUtils.getCurrentUserUidCia());
            //Se obtienen las solicitudes y se van agrupando por empleado
            List<VcSolicitudesVacaciones> solicitudesVacaciones = solicitudesVacacionesRepository.
                    findSolicitudesVacacionesByManager(idCiaEmpleados);
            if (solicitudesVacaciones.isEmpty()) {
                log.info(LogConstants.LOG_MANAGER_SIN_SOLICITUDES_VACACIONES, userLoggedIn);
                return new ArrayList<>();
            }

            List<VcPeriodosVacaciones> periodosVacaciones;
            ValidacionesVacacionesDTO validacionesVacacionesDTO;

            for (VcSolicitudesVacaciones solicitud : solicitudesVacaciones) {

                validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
                periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitud.getIdSolicitudVacaciones());

                validacionesVacacionesDTO.setSolicitudesVacaciones(createSolicitudVacacionesDTO(solicitud));
                validacionesVacacionesDTO.setPeriodosVacaciones(periodosVacaciones);

                PeriodosVacacionesDTO periodosVacacionesDTO = new PeriodosVacacionesDTO();
                periodosVacacionesDTO.setPeriodos(validacionesVacacionesDTO.getPeriodosVacaciones().size());
                periodosVacacionesDTO.setEstadosVacaciones(validacionesVacacionesDTO.getSolicitudesVacaciones().getEstadoVacaciones());
                periodosVacacionesDTO.setNombre(validacionesVacacionesDTO.getSolicitudesVacaciones().getEmpleado().getNombre());
                periodosVacacionesDTO.setPrimerApellido(validacionesVacacionesDTO.getSolicitudesVacaciones().getEmpleado().getPrimerApellido());
                periodosVacacionesDTO.setSegundoApellido(validacionesVacacionesDTO.getSolicitudesVacaciones().getEmpleado().getSegundoApellido());
                periodosVacacionesDTO.setIdCiaEmpleado(validacionesVacacionesDTO.getSolicitudesVacaciones().getEmpleado().getIdCiaEmpleado());
                periodosVacacionesDTO.setIdSolicitudVacaciones(validacionesVacacionesDTO.getSolicitudesVacaciones().getIdSolicitudVacaciones());
                periodosVacacionesDTO.setRtsPorValidar(validacionesVacacionesDTO.getSolicitudesVacaciones().getRtsPorValidar());

                if(validacionesVacacionesDTO.getPeriodosVacaciones().size() == 1){
                    periodosVacacionesDTO.setFechaInicioPeriodo(validacionesVacacionesDTO.getPeriodosVacaciones().get(0).getFechaInicio());
                    periodosVacacionesDTO.setFechaFinPeriodo(validacionesVacacionesDTO.getPeriodosVacaciones().get(0).getFechaFin());
                    periodosVacacionesDTOList.add(periodosVacacionesDTO);
                } else {
                    validacionesVacacionesDTO.getPeriodosVacaciones().forEach(periodo -> {
                        PeriodosVacacionesDTO periodosVacacionesDTOAux = new PeriodosVacacionesDTO();
                        periodosVacacionesDTOAux.setPeriodos(periodosVacacionesDTO.getPeriodos());
                        periodosVacacionesDTOAux.setEstadosVacaciones(periodosVacacionesDTO.getEstadosVacaciones());
                        periodosVacacionesDTOAux.setNombre(periodosVacacionesDTO.getNombre());
                        periodosVacacionesDTOAux.setPrimerApellido(periodosVacacionesDTO.getPrimerApellido());
                        periodosVacacionesDTOAux.setSegundoApellido(periodosVacacionesDTO.getSegundoApellido());
                        periodosVacacionesDTOAux.setIdCiaEmpleado(periodosVacacionesDTO.getIdCiaEmpleado());
                        periodosVacacionesDTOAux.setIdSolicitudVacaciones(periodosVacacionesDTO.getIdSolicitudVacaciones());
                        periodosVacacionesDTOAux.setRtsPorValidar(periodosVacacionesDTO.getRtsPorValidar());
                        periodosVacacionesDTOAux.setFechaInicioPeriodo(periodo.getFechaInicio());
                        periodosVacacionesDTOAux.setFechaFinPeriodo(periodo.getFechaFin());
                        periodosVacacionesDTOList.add(periodosVacacionesDTOAux);
                    });
                }
            }

            log.info(LogConstants.LOG_MANAGER_SOLICITUDES_OBTENIDAS, userLoggedIn);

            return periodosVacacionesDTOList;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.SERIALIZABLE)
    @Override
    public void checkResponseValidationSolicitudByManager(
            Integer idSolicitud, boolean isValidada, String comentario) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_MANAGER_CHECK_VALIDACION, userLoggedIn);

        VcSolicitudesVacaciones solicitudVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(
                idSolicitud);

        //Se comprueba que existe la solicitud
        if (solicitudVacaciones == null) {
            log.error(LogConstants.LOG_VACACIONES_ID_NOT_FOUND, userLoggedIn, idSolicitud);
            throw new IntranetException(SOLICITUD_NOT_FOUND);
        }
        //Se comprueba en caso de que el empleado no sea admin, si es el manager del empleado
        if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_ADMIN.getNombre()))
                && !solicitudVacaciones.getEmpleado().getIdCiaManager().equals(SecurityUtils.getCurrentUserUidCia())) {
            log.error(LogConstants.LOG_MANAGER_DISTINTO_EMPLEADO,
                    userLoggedIn, idSolicitud);
            throw new IntranetException(USER_LOGGED_IS_NOT_MANAGER_OF_EMPLOYEE);
        }
        //Se comprueba que la solicitud realmente esté pendiente de validar por el manager
        if (!solicitudVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_MANAGER.getIdEstadoVacaciones())) {
            log.error(LogConstants.LOG_MANAGER_SOLICITUD_NO_PENDIENTE, userLoggedIn,
                    idSolicitud);
            throw new IntranetException(REQUEST_IS_NOT_PENDING_OF_VALIDATION_BY_MANAGER);
        }
        try {
            if (isValidada) {
                solicitudesVacacionesRepository.updateVacationStateAndDescription(
                        idSolicitud, PENDIENTE_RRHH.getIdEstadoVacaciones(), null,
                        SecurityUtils.getCurrentUserUidCia());
                log.info(LogConstants.LOG_MANAGER_VALIDACION_VACACIONES_ID, userLoggedIn, idSolicitud);
                // Enviamos correo
                vacationPeriodMailSender(createSolicitudVacacionesDTO(solicitudVacaciones), MAIL_OPTION_VALIDATED, SecurityUtils.getCurrentUserUidCia(), false);
            } else {
                if (StringUtils.isBlank(comentario) || comentario.equals(VacacionesConstants.COMENTARIO_NULL)) {
                    log.info(LogConstants.LOG_NULL_SOLICITUD_RECHAZADA, userLoggedIn,
                            idSolicitud);
                    throw new IntranetException(DESCRIPTION_CAN_NOT_BE_NULL_WHEN_REJECT_REQUEST);
                }
                //Como las solicitudes antiguas tienen los campos de dias a null, si los tienen a null, se ponen a 0 para
                //evitar conflictos con las antiguas solicitudes

                validarDiasConsumidosNoNulos(solicitudVacaciones);

                //Devolver días de sobreesfuerzo a los registros de EM_DIAS_SOBREESFUERZO
                Integer diasSobreesfuerzoConsumidos = solicitudVacaciones.getDiasSobreEsfuerzoConsumidos();
                Integer idCiaEmpleado = solicitudVacaciones.getIdCiaEmpleado();
                if(diasSobreesfuerzoConsumidos>0){
                    devolverDiasSobreesfuerzo(diasSobreesfuerzoConsumidos, idCiaEmpleado, idSolicitud);
                }

                //Hay que devolver los dias consumidos, los dias que se indican a la función son los dias que se restan
                //al contador del empleado, por lo que si queremos sumarle dias hay que poner un - delante del número
                empleadosService.updateVacationDaysEmployee(solicitudVacaciones.getIdCiaEmpleado(),
                        -solicitudVacaciones.getDiasPasadoConsumidos(),
                        -solicitudVacaciones.getDiasPresenteConsumidos(),
                        -solicitudVacaciones.getDiasSobreEsfuerzoConsumidos(),
                        -solicitudVacaciones.getDiasFuturoConsumidos(),
                        SecurityUtils.getCurrentUserUidCia());
                solicitudesVacacionesRepository.updateVacationStateAndDescription(
                        idSolicitud, RECHAZADA_MANAGER.getIdEstadoVacaciones(), comentario,
                        SecurityUtils.getCurrentUserUidCia());
                log.info(LogConstants.LOG_MANAGER_SOLICITUD_RECHAZADA_ID, userLoggedIn, idSolicitud);
                solicitudVacaciones.setIdEstadoVacaciones(RECHAZADA_MANAGER.getIdEstadoVacaciones());
                solicitudVacaciones.setDescripcion(comentario);
                vacationPeriodMailSender(createSolicitudVacacionesDTO(solicitudVacaciones), MAIL_OPTION_REJECTED, SecurityUtils.getCurrentUserUidCia(), false);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    private static void validarDiasConsumidosNoNulos(VcSolicitudesVacaciones solicitudVacaciones) {
        solicitudVacaciones.setDiasPasadoConsumidos(Optional.ofNullable(
                solicitudVacaciones.getDiasPasadoConsumidos()).orElse(0));
        solicitudVacaciones.setDiasPresenteConsumidos(Optional.ofNullable(
                solicitudVacaciones.getDiasPresenteConsumidos()).orElse(0));
        solicitudVacaciones.setDiasSobreEsfuerzoConsumidos(Optional.ofNullable(
                solicitudVacaciones.getDiasSobreEsfuerzoConsumidos()).orElse(0));
    }

    /**
     * Método que devuelve una lista de DTOs con el objeto solicitudes de vacaciones según el estado de la solicitud
     * y sus respectivos periodos de vacaciones
     *
     * @param idEstadoVacaciones id del estado actual de la solicitud
     * @return List<VcPeriodosVacaciones> lista de DTOs con el objeto solicitudes de vacaciones según el estado de la solicitud
     * y sus respectivos periodos de vacaciones
     */
    @Override
    public List<ValidacionesVacacionesDTO> findByIdEstadoVacaciones(Integer idEstadoVacaciones) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdEstadoVacaciones(idEstadoVacaciones);
            return getValidacionesVacacionesDTOS(periodosVacaciones);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve una pagina de DTOs con el objeto solicitudes de vacaciones según el estado de la solicitud
     * y sus respectivos periodos de vacaciones
     *
     * @param idEstadoVacaciones id del estado actual de la solicitud
     * @return Page<VcPeriodosVacaciones> lista de DTOs con el objeto solicitudes de vacaciones según el estado de la solicitud
     * y sus respectivos periodos de vacaciones
     */
    @Override
    public Page<ValidacionesVacacionesDTO> findByIdEstadoVacacionesPageable(Pageable pageable, Integer idEstadoVacaciones, String filter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (filter == null){
            filter = "";
        }
        try {
            Page<VcSolicitudesVacaciones> solicitudes = solicitudesVacacionesRepository.findSolicitudesByEstado(pageable,idEstadoVacaciones,filter);
            return new PageImpl<>(getValidacionesVacacionesDTOSBySolicitud(solicitudes.getContent()),solicitudes.getPageable(), solicitudes.getTotalElements());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Método privado para rellenar una lista de ValidacionesVacacionesDTO según el estado de la solicitud
     *
     * @param periodosVacaciones lista de periodos segun el estado de la solicitud
     * @return List<ValidacionesVacacionesDTO> lista de DTOs con el objeto solicitudes de vacaciones según el
     * estado de la solicitud y sus respectivos periodos de vacaciones
     */
    private List<ValidacionesVacacionesDTO> getValidacionesVacacionesDTOS(List<VcPeriodosVacaciones> periodosVacaciones) throws IntranetException {
        List<ValidacionesVacacionesDTO> result = new ArrayList<>();
        List<Integer> idSolicitudes = new ArrayList<>();
        ValidacionesVacacionesDTO validacionesVacacionesDTO = null;
        for (VcPeriodosVacaciones per : periodosVacaciones) {
            if (!idSolicitudes.contains(per.getIdSolicitudVacaciones())) {
                validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
                VcSolicitudesVacaciones solicitudVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(per.getIdSolicitudVacaciones());

                validacionesVacacionesDTO.setSolicitudesVacaciones(createSolicitudVacacionesDTO(solicitudVacaciones));
                if (solicitudVacaciones.getIdSolicitudVacaciones().equals(per.getIdSolicitudVacaciones())) {
                    List<VcPeriodosVacaciones> periodosPorSolicitud = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());
                    validacionesVacacionesDTO.setPeriodosVacaciones(periodosPorSolicitud);
                }
                result.add(validacionesVacacionesDTO);
            }
            idSolicitudes.add(per.getIdSolicitudVacaciones());
        }
        return result;
    }

    /**
     * Método privado para rellenar una lista de ValidacionesVacacionesDTO según el estado de la solicitud
     *
     * @param solicitudesVacaciones lista de solicitudes
     * @return List<ValidacionesVacacionesDTO> lista de DTOs con el objeto solicitudes de vacaciones según el
     * estado de la solicitud y sus respectivos periodos de vacaciones
     */
    private List<ValidacionesVacacionesDTO> getValidacionesVacacionesDTOSBySolicitud(List<VcSolicitudesVacaciones> solicitudesVacaciones) throws IntranetException {
        List<ValidacionesVacacionesDTO> result = new ArrayList<>();
        ValidacionesVacacionesDTO validacionesVacacionesDTO;
        for (VcSolicitudesVacaciones per : solicitudesVacaciones) {
            validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
            validacionesVacacionesDTO.setSolicitudesVacaciones(createSolicitudVacacionesDTO(per));
            validacionesVacacionesDTO.setPeriodosVacaciones(periodosVacacionesRepository.findByIdSolicitudVacaciones(per.getIdSolicitudVacaciones()));
            result.add(validacionesVacacionesDTO);
        }
        return result;
    }

    /**
     * Método para Validar/Rechazar una solicitud de vacaciones por RRHH
     *
     * @param validacionesVacacionesDTO DTO con la solicitud de vacaciones y su respectivos periodos
     * @return validacionesVacacionesDTO DTO con la solicitud de vacaciones y su respectivos periodos
     * @throws IntranetException Si no se pudo realizar la operación
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class, isolation = Isolation.SERIALIZABLE)
    public ValidacionesVacacionesDTO updateValidationDTOByRRHH(ValidacionesVacacionesDTO validacionesVacacionesDTO) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        log.info(LogConstants.LOG_ACTUALIZAR_VALIDACION, userLoggedIn,validacionesVacacionesDTO.getSolicitudesVacaciones().getIdSolicitudVacaciones());
        try {
            //Solicitud Validada por RRHH

            SolicitudesVacacionesDTO solicitudesVacacionesDTO = validacionesVacacionesDTO.getSolicitudesVacaciones();
            if (isPendiente(solicitudesVacacionesDTO.getIdEstadoVacaciones())) {
                solicitudesVacacionesDTO.setIdEstadoVacaciones(VALIDADA.getIdEstadoVacaciones());
                solicitudesVacacionesDTO.getEstadoVacaciones().setIdEstadoVacaciones(VALIDADA.getIdEstadoVacaciones());
                solicitudesVacacionesDTO.setDescripcion(VALIDADA.getDescripcion());

                List<VcPeriodosVacaciones> periodosVacacionesList = validacionesVacacionesDTO.getPeriodosVacaciones();

                int idCiaEmpleado = solicitudesVacacionesDTO.getIdCiaEmpleado();

                EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);

                for (VcPeriodosVacaciones periodoVacaciones: periodosVacacionesList) {
                    Date fechaInicio = periodoVacaciones.getFechaInicio();
                    Date fechaFin = periodoVacaciones.getFechaFin();

                    //Objeto empleado

//                    Una vez validada las vacaciones se completan las filas de IAs imputadas al proyecto 0
//                    con el periodo de tiempo indicado en la solicitud
//                    Para empezar se insertan los datos

                    IaPeriodoImputaciones iaPeriodoImputaciones = new IaPeriodoImputaciones();
                    iaPeriodoImputaciones.setIdCiaEmpleado(idCiaEmpleado);
                    iaPeriodoImputaciones.setFechaInicio(fechaInicio);
                    iaPeriodoImputaciones.setFechaFin(fechaFin);
                    iaPeriodoImputaciones.setIdEstadoImputacion(3);
                    iaPeriodoImputaciones.setObservaciones(HOLIDAYS);
                    iaPeriodoImputaciones.setIdCiaValidador(userUidCia);
                    iaPeriodoImputaciones.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
                    iaPeriodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
                    iaPeriodoImputaciones.setIdCiaUsuarioModi(null);
                    iaPeriodoImputaciones.setFechaModi(null);

                    guardarIaImputaciones(solicitudesVacacionesDTO, fechaInicio, fechaFin, idCiaEmpleado, empleado, iaPeriodoImputaciones);
                }
            }
            //Solicitud Rechazada por RRHH
            if (solicitudesVacacionesDTO.getIdEstadoVacaciones().equals(RECHAZADA_RRHH.getIdEstadoVacaciones())) {
                solicitudesVacacionesDTO.getEstadoVacaciones().setIdEstadoVacaciones(RECHAZADA_RRHH.getIdEstadoVacaciones());

                empleadosService.updateVacationDaysEmployee(
                        solicitudesVacacionesDTO.getIdCiaEmpleado(),
                        -Optional.ofNullable(solicitudesVacacionesDTO.getDiasPasadoConsumidos()).orElse(0),
                        -Optional.ofNullable(solicitudesVacacionesDTO.getDiasPresenteConsumidos()).orElse(0),
                        -Optional.ofNullable(solicitudesVacacionesDTO.getDiasSobreEsfuerzoConsumidos()).orElse(0),
                        -Optional.ofNullable(solicitudesVacacionesDTO.getDiasFuturoConsumidos()).orElse(0),
                        solicitudesVacacionesDTO.getIdCiaEmpleado());

                log.info(LogConstants.LOG_RRHH_RECHAZADA_VACACIONES_ID, userLoggedIn,
                        solicitudesVacacionesDTO.getIdSolicitudVacaciones());

                vacationPeriodMailSender(solicitudesVacacionesDTO, MAIL_OPTION_REJECTED, userUidCia, false);
            }

            if (solicitudesVacacionesDTO.getIdEstadoVacaciones().equals(DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones())) {
                solicitudesVacacionesDTO.setIdEstadoVacaciones(DISFRUTADA.getIdEstadoVacaciones());
                solicitudesVacacionesDTO.getEstadoVacaciones().setIdEstadoVacaciones(DISFRUTADA.getIdEstadoVacaciones());
                solicitudesVacacionesDTO.setDescripcion(DISFRUTADA.getDescripcion());

                /*****************************************************************************************************
                 * Modificación: en este caso Disfrutada-Pendiente, también se guardan las horas, antes no se hacía. *
                 *****************************************************************************************************/

                List<VcPeriodosVacaciones> periodosVacacionesList = validacionesVacacionesDTO.getPeriodosVacaciones();

                int idCiaEmpleado = solicitudesVacacionesDTO.getIdCiaEmpleado();

                EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);

                for (VcPeriodosVacaciones periodoVacaciones: periodosVacacionesList)
                {
                    Date fechaInicio = periodoVacaciones.getFechaInicio();
                    Date fechaFin = periodoVacaciones.getFechaFin();

                    IaPeriodoImputaciones iaPeriodoImputaciones = new IaPeriodoImputaciones();
                    iaPeriodoImputaciones.setIdCiaEmpleado(idCiaEmpleado);
                    iaPeriodoImputaciones.setFechaInicio(fechaInicio);
                    iaPeriodoImputaciones.setFechaFin(fechaFin);
                    iaPeriodoImputaciones.setIdEstadoImputacion(3);
                    iaPeriodoImputaciones.setObservaciones(HOLIDAYS);
                    iaPeriodoImputaciones.setIdCiaValidador(userUidCia);
                    iaPeriodoImputaciones.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
                    iaPeriodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
                    iaPeriodoImputaciones.setIdCiaUsuarioModi(null);
                    iaPeriodoImputaciones.setFechaModi(null);

                    guardarIaImputaciones(solicitudesVacacionesDTO, fechaInicio, fechaFin, idCiaEmpleado, empleado, iaPeriodoImputaciones);
                }

                log.info(LogConstants.LOG_RRHH_VALIDACION_VACACIONES_PASADO_ID, userLoggedIn,
                        solicitudesVacacionesDTO.getIdSolicitudVacaciones());
                vacationPeriodMailSender(solicitudesVacacionesDTO, MAIL_OPTION_VALIDATED, userUidCia, false);
            }

            solicitudesVacacionesRepository.updateVacationRequest(solicitudesVacacionesDTO.getIdSolicitudVacaciones(),
                    solicitudesVacacionesDTO.getIdCiaEmpleado(), solicitudesVacacionesDTO.getIdEstadoVacaciones(),
                    solicitudesVacacionesDTO.getDescripcion(), solicitudesVacacionesDTO.getDiasPasadoConsumidos(),
                    solicitudesVacacionesDTO.getDiasPresenteConsumidos());

            validacionesVacacionesDTO.setSolicitudesVacaciones(solicitudesVacacionesDTO);

            return validacionesVacacionesDTO;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    private void guardarIaImputaciones(SolicitudesVacacionesDTO solicitudesVacacionesDTO, Date fechaInicio, Date fechaFin, int idCiaEmpleado, EmEmpleados empleado, IaPeriodoImputaciones iaPeriodoImputaciones) throws IntranetException, MessagingException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        try {
            periodoImputacionesRepository.save(iaPeriodoImputaciones);

//                        Una vez se han insertado los datos a la tabla periodo imputaciones, se hace un get
//                        para obtener el parámetro idPeriodoImputación, que se genera automaticamente y será un dato
//                        de la siguiente tabla ia imputaciones proyecto

            //Obtengo elidPeriodoImputacion para pasar todos los datos posteriormente a la siguiente tabla:
            Integer idPeriodoImputacion = periodoImputacionesRepository.getIdPeriodoImputacion(
                    idCiaEmpleado,
                    fechaInicio,
                    fechaFin,
                    HOLIDAYS);

            //Post en la tabla de imputacion proyectos
            IaImputacionesProyectos iaImputacionesProyectos = new IaImputacionesProyectos();
            iaImputacionesProyectos.setIdPeriodoImputacion(idPeriodoImputacion);
            iaImputacionesProyectos.setIdProyecto(0);
            iaImputacionesProyectos.setIdTipoActividad(1);
            iaImputacionesProyectos.setIdEstadoImputacion(3);
            iaImputacionesProyectos.setObservaciones(HOLIDAYS);
            iaImputacionesProyectos.setIdCiaValidador(userUidCia);
            iaImputacionesProyectos.setFechaAlta(empleado.getFechaAlta());
            iaImputacionesProyectos.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
            iaImputacionesProyectos.setFechaModi(null);
            iaImputacionesProyectos.setIdCiaUsuarioModi(null);
            imputacionesProyectosRepository.save(iaImputacionesProyectos);

            //Obtengo elidPeriodoImputacion para pasar todos los datos posteriormente a la siguiente tabla:
            Integer idImputacionProyecto = imputacionesProyectosRepository.getIdImputacionProyecto(
                    idPeriodoImputacion,
                    0,
                    1,
                    3
            );

//                         A continuacion, habría que hacer un último post múltiple a la tabla de Imputación horas
//                         Pero antes, hay que revisar que jornada tiene el empleado a la hora de seleccionar
//                         las horas

            //Jornada que tiene el empleado
            BigDecimal jornadaEmpleado = empleado.getHorasSemanales();
            if (jornadaEmpleado == null) {
                jornadaEmpleado = new BigDecimal(40);
            }
            int jornada = jornadaEmpleado.intValue();
            float horasImputadas = jornada / 5f;

            //Diferencia de tiempo

            LocalDate fIni = LocalDate.parse(fechaInicio.toString());
            LocalDate fFin = LocalDate.parse(fechaFin.toString());

            long diffDays = DAYS.between(fIni, fFin);

            IaImputacionesHoras iaImputacionesHoras = new IaImputacionesHoras();
            iaImputacionesHoras.setIdImputacionProyecto(idImputacionProyecto);
            iaImputacionesHoras.setHorasImputadas(horasImputadas);
            iaImputacionesHoras.setFechaAlta(empleado.getFechaAlta());
            iaImputacionesHoras.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
            iaImputacionesHoras.setFechaModi(null);
            iaImputacionesHoras.setIdCiaUsuarioModi(null);

            //Uso de variables LocalDate para poder sumar días, previamente al envío a BBDD se cambian a sql.date
            LocalDate date = LocalDate.parse(fechaInicio.toString());

            /*************************************************************************************************************************************
             * Modificación: se realiza la comprobación de si se han cogido días sueltos de vacaciones ó días seguidos (periodo) mediante        *
             * "diffDays". Se completa el array semana colocando las horas imputadas en el día que corresponda y los días restantes tendran      *
             * el valor de cero horas. Para hacer esto, se comprueba a que día de la semana corresponden los días de vacaciones escogidos        *
             * y el resto se rellena con ceros. Seguidamente, se guardarán todas las horas de la semana en la BBDD (iaImputacionesHoras),        *
             * para ello primero se localiza el lunes para guardar las filas en orden, y posteriormente                                          *
             * se guardan el resto de días en la tabla IA_IMPUTACIONES_HORAS.                                                                    *
             *                                                                                                                                   *
             * Días Sueltos de vacaciones---> línea 1366 a 1470.                                                                                 *
             * Periodo de vacaciones ---> línea 1471 a 1594.                                                                                     *
             *************************************************************************************************************************************/
            /*if(diffDays == 0) //Caso de ----> Días Sueltos de Vacaciones.
            {
                ArrayList<Float> semana = new ArrayList<>();
                semana.add((float) 0);//Lunes --> 1
                semana.add((float) 0); //Martes
                semana.add((float) 0); //Miércoles
                semana.add((float) 0);//Juves
                semana.add((float) 0); //Viernes
                semana.add((float) 0);//Sabado
                semana.add((float) 0);//Domingo --> 7

                DayOfWeek dayIni = fIni.getDayOfWeek(); //Se comprueba a que día de la semana corresponde la fecha.
                int diaInicial = dayIni.getValue();
                DayOfWeek dayFin = fFin.getDayOfWeek();
                dayFin.getValue();

                for (int i = 0; i < semana.size(); i++) //Dia de Inicio.
                {
                    if (dayIni.getValue() == 1) {
                        semana.set(0, horasImputadas);
                    } else if (dayIni.getValue() == 2) {
                        semana.set(1, horasImputadas);
                    } else if (dayIni.getValue() == 3) {
                        semana.set(2, horasImputadas);
                    } else if (dayIni.getValue() == 4) {
                        semana.set(3, horasImputadas);
                    } else if (dayIni.getValue() == 5) {
                        semana.set(4, horasImputadas);
                    }
                }
                //if (fechaInicio.equals(fechaFin)) {
                    for (int i = 0; i < semana.size(); i++) //Dia de Fin.
                    {
                        if (dayFin.getValue() == 1) {
                            semana.set(0, horasImputadas);
                        } else if (dayFin.getValue() == 2) {
                            semana.set(1, horasImputadas);
                        } else if (dayFin.getValue() == 3) {
                            semana.set(2, horasImputadas);
                        } else if (dayFin.getValue() == 4) {
                            semana.set(3, horasImputadas);
                        } else if (dayFin.getValue() == 5) {
                            semana.set(4, horasImputadas);
                        }
                    }
                //}

                LocalDate lun = null;
                for (int i = 0; i < semana.size(); i++) {
                    if (i == 0) {     //Guardo el dia inicial (BUSCO EL LUNES A PARTIR DE LA FECHA DE INICIO). Si uno de los días
                                     //seleccionado resulta ser lunes, se guardan las horas del empleado, en caso contrario, se busca el lunes
                                    //y se pondría dicho dia con cero horas.

                        IaImputacionesHoras iaImputacionesHorasLun = iaImputacionesHoras;
                        iaImputacionesHorasLun.setHorasImputadas((float) 0);

                        if (diaInicial == 1) {
                            lun = fIni;
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            iaImputacionesHorasLun.setHorasImputadas(horasImputadas);
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);

                        } else if (diaInicial == 2) {
                            lun = fIni.minusDays(1);
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);
                        } else if (diaInicial == 3) {
                            lun = fIni.minusDays(2);
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);
                        } else if (diaInicial == 4) {
                            lun = fIni.minusDays(3);
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);
                        } else if (diaInicial == 5) {
                            lun = fIni.minusDays(4);
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);
                        }
                    } else { //Guardo el resto de días
                            //Creo otro objeto de la entidad porque al hacerlo con el mismo da error al cambiarle parámetros y hacer el save a BBDD.
                        IaImputacionesHoras iaImputacionesHoras2 = new IaImputacionesHoras();
                        iaImputacionesHoras2.setIdImputacionProyecto(idImputacionProyecto);
                        iaImputacionesHoras2.setHorasImputadas(semana.get(i));
                        iaImputacionesHoras2.setFechaAlta(empleado.getFechaAlta());
                        iaImputacionesHoras2.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
                        iaImputacionesHoras2.setFechaModi(null);
                        iaImputacionesHoras2.setIdCiaUsuarioModi(null);


                        LocalDate localdateFechaImputacion = lun.plusDays(i); //Añado 1 dia
                        Date fechaImputacion = Date.valueOf(localdateFechaImputacion); //Convierto a Date sql para posterarlo
                        iaImputacionesHoras2.setFechaImputacion(fechaImputacion);
                        int idImputacion = iaImputacionesHoras.getIdImputacion();
                        idImputacion = idImputacion + i;
                        iaImputacionesHoras2.setIdImputacion(idImputacion);
                        imputacionesHorasRepository.save(iaImputacionesHoras2);
                    }
                }
            }
            else //Caso de ---> Periodo de Vacaciones.
            {*/
                ArrayList<Float> semana = new ArrayList<>();
                semana.add((float) 0);//Lunes --> 1
                semana.add((float) 0); //Martes
                semana.add((float) 0); //Miércoles
                semana.add((float) 0);//Juves
                semana.add((float) 0); //Viernes
                semana.add((float) 0);//Sabado
                semana.add((float) 0);//Domingo --> 7

                DayOfWeek dayIni = fIni.getDayOfWeek();
                int diaInicial = dayIni.getValue();
                DayOfWeek dayFin = fFin.getDayOfWeek();
                dayFin.getValue();

                //int indiceInicio = 0;
                //int indiceFin = 0;

                List<CaCalendarios> calendario = calendarioService.getCalendarsByEmployeeAndDates(idCiaEmpleado, Date.valueOf(fIni), Date.valueOf(fFin));
                //List<LocalDate> fechas = new ArrayList<>();

                /*for(CaCalendarios c: calendario){
                    fechas.add(c.getFechaCalendario().toLocalDate());
                }*/

                //Buscamos el lunes de esta semana para tener tomando la fecha de inicio como referencia
                LocalDate buscarLunes = fIni.with(DayOfWeek.MONDAY);

                List<LocalDate> semanaFechas = IntStream.range(0, 5)
                        .mapToObj(buscarLunes::plusDays)
                        .collect(Collectors.toList());

                EmEmpleados empleadoVacaciones = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
                int oficina = empleadoVacaciones.getIdOficina();

                for(int i=0; i<semanaFechas.size(); i++) //Dia de Inicio.
                {
                    LocalDate fechaFor = semanaFechas.get(i);

                    if ((fechaFor.isEqual(fIni) || fechaFor.isAfter(fIni)) &&
                            (fechaFor.isEqual(fFin) || fechaFor.isBefore(fFin))) {

                        //Comparación de la Jornada de Empleado.
                        //Si la comparación del BigDecimal es correcta devuelve 0. Si es menor devuelve -1. Si es mayor devuelve 1
                        if(jornadaEmpleado.compareTo(new BigDecimal("40")) == 0){
                            CaCalendarios fechaCalendario = calendarioService.getCalendarByDate(Date.valueOf(semanaFechas.get(i)), oficina);

                            String nombreJornada = "";
                            if(fechaCalendario!=null){
                                nombreJornada = fechaCalendario.getTipoJornada().getNombre();
                            }

                            if(nombreJornada.equals("Jornada Especial")){
                                horasImputadas = 7.5f;
                            }else{
                                horasImputadas = jornada / 5f;
                            }
                        }



                        if (fechaFor.getDayOfWeek().getValue() == 1) {
                            semana.set(0, horasImputadas);
                            //indiceInicio = 0;
                        } else if (fechaFor.getDayOfWeek().getValue() == 2) {
                            semana.set(1, horasImputadas);
                            //indiceInicio = 1;
                        } else if (fechaFor.getDayOfWeek().getValue() == 3) {
                            semana.set(2, horasImputadas);
                            //indiceInicio = 2;
                        } else if (fechaFor.getDayOfWeek().getValue() == 4) {
                            semana.set(3, horasImputadas);
                            //indiceInicio = 3;
                        } else if (fechaFor.getDayOfWeek().getValue() == 5 ) {
                            semana.set(4, horasImputadas);
                            //indiceInicio = 4;
                        }
                    }
                }
                /*for (int i = 0; i < semana.size(); i++) //Dia de Fin.
                {
                    if (dayFin.getValue() == 1) {
                        semana.set(0, horasImputadas);
                        indiceFin = 0;
                    } else if (dayFin.getValue() == 2) {
                        semana.set(1, horasImputadas);
                        indiceFin = 1;
                    } else if (dayFin.getValue() == 3) {
                        semana.set(2, horasImputadas);
                        indiceFin = 2;
                    } else if (dayFin.getValue() == 4) {
                        semana.set(3, horasImputadas);
                        indiceFin = 3;
                    } else if (dayFin.getValue() == 5) {
                        semana.set(4, horasImputadas);
                        indiceFin = 4;
                    }
                }
                for (int i = 0; i < semana.size(); i++) //Se rellenan los dias entre medias de Fecha Inicio y Fecha Fin.
                {
                    if((i>indiceInicio) && (i<indiceFin))
                    {
                        semana.set(i, horasImputadas);
                    }
                }*/

                LocalDate lun = null;
                for (int i = 0; i < semana.size(); i++)
                {
                    if (i == 0) {     //Guardo el dia inicial (BUSCO EL LUNES A PARTIR DE LA FECHA DE INICIO). Si uno de los días
                                     //seleccionado resulta ser lunes, se guardan las horas del empleado, en caso contrario, se busca el lunes
                                    //y se pondría dicho dia con cero horas.

                        IaImputacionesHoras iaImputacionesHorasLun = iaImputacionesHoras;
                        iaImputacionesHorasLun.setHorasImputadas((float) 0);

                        if (diaInicial == 1) {
                            lun = fIni;
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            iaImputacionesHorasLun.setHorasImputadas(semana.get(i));
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);

                        } else if (diaInicial == 2) {
                            lun = fIni.minusDays(1);
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);
                        } else if (diaInicial == 3) {
                            lun = fIni.minusDays(2);
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);
                        } else if (diaInicial == 4) {
                            lun = fIni.minusDays(3);
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);
                        } else if (diaInicial == 5) {
                            lun = fIni.minusDays(4);
                            Date fech = Date.valueOf(lun);
                            iaImputacionesHorasLun.setFechaImputacion(fech);
                            imputacionesHorasRepository.save(iaImputacionesHorasLun);
                        }
                    } else { //Guardo los demás días
                            //Creo otro objeto de la entidad porque al hacerlo con el mismo da error al cambiarle parámetros y hacer el save a BBDD
                        IaImputacionesHoras iaImputacionesHoras2 = new IaImputacionesHoras();
                        iaImputacionesHoras2.setIdImputacionProyecto(idImputacionProyecto);
                        iaImputacionesHoras2.setHorasImputadas(semana.get(i));
                        iaImputacionesHoras2.setFechaAlta(empleado.getFechaAlta());
                        iaImputacionesHoras2.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
                        iaImputacionesHoras2.setFechaModi(null);
                        iaImputacionesHoras2.setIdCiaUsuarioModi(null);


                        LocalDate localdateFechaImputacion = lun.plusDays(i); //Añado 1 dia
                        Date fechaImputacion = Date.valueOf(localdateFechaImputacion); //Convierto a Date sql para posterarlo
                        iaImputacionesHoras2.setFechaImputacion(fechaImputacion);
                        int idImputacion = iaImputacionesHoras.getIdImputacion();
                        idImputacion = idImputacion + i;
                        iaImputacionesHoras2.setIdImputacion(idImputacion);
                        imputacionesHorasRepository.save(iaImputacionesHoras2);
                    }
                }
            //}
            log.info(LogConstants.LOG_RRHH_VALIDACION_VACACIONES_ID, userLoggedIn,
                    solicitudesVacacionesDTO.getIdSolicitudVacaciones());
            vacationPeriodMailSender(solicitudesVacacionesDTO, MAIL_OPTION_VALIDATED, userUidCia, false);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(IMPUTATION_PERIOD_NOT_CREATE);
        }
    }

    /**
     * Método para recoger la respuesta a la validación realizada por un PL y cambiar los estados según corresponda.
     * Para un PL o validador, si valida se valida en todos los proyectos en los que es PL o validador y si ademas
     * es el manager del empleado a quien valida, se utiliza el estado Pendiente_RRHH para saber que el manager ya ha
     * validado en esta fase.
     * <p>
     * Cada vez que un PL valida se comprueba si han validado todos y se pasa la solicitud completa al estado que
     * corresponda y se envía correo al empleado y al manager o RRHH según a quien le toque hacer la siguiente validación.
     * <p>
     * Si se rechaza una solicitud, el estado completo se pasa a rechazada por PL y se envia correo al empelado
     *
     * @param idSolicitud el id de la solicitud que se valida
     * @param isValidada booleano para indicar si se valida o se rechaza
     * @param comentario  el comentario con el motivo por el que el PL rechaza la solicitud
     * @return un número entero indicando si se ha completado la validación y a que estado pasa
     * @throws IntranetException si se lanza una excepción por cualquier razón
     */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.SERIALIZABLE)
    @Override
    public Integer checkResponseValidationSolicitudByPL(
            Integer idSolicitud, boolean isValidada, String comentario) throws IntranetException, MessagingException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<Integer> idProyectos;

        EmEmpleados empleadoLogged = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUserUidCia())
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

        log.info(LogConstants.LOG_RESPUESTA_PL_SOLICITUD_VACACIONES, userLoggedIn,
                idSolicitud);

        //Se comprueba que existe la solicitud
        VcSolicitudesVacaciones solicitudVacaciones = Optional.ofNullable(solicitudesVacacionesRepository.findByIdSolicitudVacaciones(
                idSolicitud)).orElseThrow(() ->new IntranetException(SOLICITUD_NOT_FOUND));

        //Se comprueba que la solicitud realmente esté pendiente de validar por el PL
        if (!solicitudVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_PL.getIdEstadoVacaciones())) {
            log.error(LogConstants.LOG_PL_SOLICITUD_NO_PENDIENTE, userLoggedIn,
                    idSolicitud);
            throw new IntranetException(REQUEST_IS_NOT_PENDING_OF_VALIDATION_BY_MANAGER);
        }
        //Se comprueba si el empleado que valida es manager del empleado
        boolean isManager = solicitudVacaciones.getEmpleado().getIdCiaManager().equals(SecurityUtils.getCurrentUserUidCia());

        if(isManager){
            log.info(LogConstants.LOG_USER_ES_MANAGER_VALIDACION, userLoggedIn);
        }

        idProyectos = proyectoRepository.findIdProyectosWhereEmployeeIsRTOrValidator(SecurityUtils.getCurrentUserUidCia());
        try {
            if (isValidada) {
                return validarSolicitudesVacaciones(idSolicitud, idProyectos, isManager, empleadoLogged, solicitudVacaciones);
            }

            return rechazarSolicitudVacaciones(idSolicitud, comentario,isManager, idProyectos, solicitudVacaciones);        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    private Integer rechazarSolicitudVacaciones(Integer idSolicitud, String comentario, boolean isManager ,List<Integer> idProyectos, VcSolicitudesVacaciones solicitudVacaciones) throws IntranetException, MessagingException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (StringUtils.isBlank(comentario) || comentario.equals(VacacionesConstants.COMENTARIO_NULL)) {
            log.info(LogConstants.LOG_NULL_SOLICITUD_RECHAZADA, userLoggedIn,
                    idSolicitud);
            throw new IntranetException(DESCRIPTION_CAN_NOT_BE_NULL_WHEN_REJECT_REQUEST);
        }

        //Como las solicitudes antiguas tienen los campos de dias a null, si los tienen a null, se ponen a 0 para
        //evitar conflictos con las antiguas solicitudes

        validarDiasConsumidosNoNulos(solicitudVacaciones);

        //Devolver días de sobreesfuerzo a los registros de EM_DIAS_SOBREESFUERZO
        Integer diasSobreesfuerzoConsumidos = solicitudVacaciones.getDiasSobreEsfuerzoConsumidos();
        Integer idCiaEmpleado = solicitudVacaciones.getIdCiaEmpleado();
        if(diasSobreesfuerzoConsumidos>0){
            devolverDiasSobreesfuerzo(diasSobreesfuerzoConsumidos, idCiaEmpleado, idSolicitud);

        }

        //Hay que devolver los dias consumidos, los dias que se indican a la función son los dias que se restan
        //al contador del empleado, por lo que si queremos sumarle dias hay que poner un - delante del número
        empleadosService.updateVacationDaysEmployee(solicitudVacaciones.getIdCiaEmpleado(),
                -solicitudVacaciones.getDiasPasadoConsumidos(),
                -solicitudVacaciones.getDiasPresenteConsumidos(),
                -solicitudVacaciones.getDiasSobreEsfuerzoConsumidos(),
                -solicitudVacaciones.getDiasFuturoConsumidos(),
                SecurityUtils.getCurrentUserUidCia());
        solicitudesVacacionesRepository.updateVacationStateAndDescription(
                idSolicitud, RECHAZADA_PL.getIdEstadoVacaciones(), comentario,
                SecurityUtils.getCurrentUserUidCia());
        solicitudesVacacionesProyectoRepository.updateStateByIdSolicitudVacacionesAndIdProyectos(
                idSolicitud, idProyectos, RECHAZADA_PL.getIdEstadoVacaciones(),
                SecurityUtils.getCurrentUserUidCia());

        log.info(LogConstants.LOG_PL_SOLICITUD_RECHAZADA, userLoggedIn, idSolicitud);
        solicitudVacaciones.setIdEstadoVacaciones(RECHAZADA_PL.getIdEstadoVacaciones());
        solicitudVacaciones.setDescripcion(comentario);
        vacationPeriodMailSender(createSolicitudVacacionesDTO(solicitudVacaciones), MAIL_OPTION_REJECTED, SecurityUtils.getCurrentUserUidCia(), isManager);        return RESPONSE_REJECTED_BY_PL;
    }

    private int validarSolicitudesVacaciones(Integer idSolicitud, List<Integer> idProyectos, boolean isManager, EmEmpleados empleadoLogged, VcSolicitudesVacaciones solicitudVacaciones) throws IntranetException, MessagingException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<Integer> estadosVacacionesProyectoList;
        Integer resultadoRevisionEstados;
        Integer idEstadoVacaciones = PENDIENTE_MANAGER.getIdEstadoVacaciones();
        String mensajeLog = LogConstants.LOG_PL_VALIDACION_VACACIONES_ID;

        if(isManager){
            idEstadoVacaciones = PENDIENTE_RRHH.getIdEstadoVacaciones();
            mensajeLog = LogConstants.LOG_PL_MANAGER_VALIDACION_VACACIONES_ID;
        }

        //Se pasa a pendiente de RRHH/manager la solicitud para los proyectos en cuestión
        solicitudesVacacionesProyectoRepository.updateStateByIdSolicitudVacacionesAndIdProyectos(
                idSolicitud, idProyectos, idEstadoVacaciones,
                SecurityUtils.getCurrentUserUidCia());
        log.info(mensajeLog, userLoggedIn, idSolicitud);

        //Para comprobar si han validado todos los PLs se comprueba si hay algún registro de solicitudesProyecto
        //que no este validado por el PL ni por el manager
        solicitudesVacacionesProyectoRepository.flush();

        estadosVacacionesProyectoList = solicitudesVacacionesProyectoRepository.findIdEstadosByIdSolicitud(idSolicitud);

        resultadoRevisionEstados = estadosVacacionesProyectoList.stream().filter(estado ->
                !PENDIENTE_MANAGER.getIdEstadoVacaciones().equals(estado) && !PENDIENTE_RRHH.getIdEstadoVacaciones().equals(estado)).findAny().orElse(null);

        if (resultadoRevisionEstados == null) {
            //Se pasa la solicitud entera a pendiente de RRHH y se avisa al empleado y a RRHH para que valide
            //la solicitud
            if (estadosVacacionesProyectoList.contains(PENDIENTE_RRHH.getIdEstadoVacaciones()) ||
                    empleadoLogged.getIdCiaManager() == null) {
                solicitudesVacacionesRepository.updateVacationStateAndDescription(
                        idSolicitud, PENDIENTE_RRHH.getIdEstadoVacaciones(), null,
                        SecurityUtils.getCurrentUserUidCia());
                log.info(LogConstants.LOG_PL_MANAGER_VALIDACION_VACACIONES_ID_EMPLEADO, userLoggedIn, idSolicitud, solicitudVacaciones.getIdCiaEmpleado());
                vacationPeriodMailSender(createSolicitudVacacionesDTO(solicitudVacaciones), MAIL_OPTION_VALIDATED, SecurityUtils.getCurrentUserUidCia(), true);
                return RESPONSE_VALIDATION_COMPLETED_BY_ALL_PL_AND_MANAGER;
            } else {
                //Se pasa la solicitud entera a pendiente de manager y se avisa al empleado y a su manager para
                //que valide la solicitud
                solicitudesVacacionesRepository.updateVacationStateAndDescription(
                        idSolicitud, PENDIENTE_MANAGER.getIdEstadoVacaciones(), null,
                        SecurityUtils.getCurrentUserUidCia());
                log.info(LogConstants.LOG_PL_VALIDACION_VACACIONES_ID_EMPLEADO, userLoggedIn, idSolicitud, solicitudVacaciones.getIdCiaEmpleado());
                vacationPeriodMailSender(createSolicitudVacacionesDTO(solicitudVacaciones), MAIL_OPTION_VALIDATED, SecurityUtils.getCurrentUserUidCia(), false);

                return RESPONSE_VALIDATION_COMPLETED_BY_ALL_PL;
            }
        }

        if (isManager) {
            return RESPONSE_VALIDATION_BY_PL_AND_MANAGER;
        }

        return RESPONSE_VALIDATION_BY_PL;
    }


    //////////////////////////////////////////////// Consultas \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    @Override
    public List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> getVacationRequestQuery(String originView,
                                                                                                      List<Integer> idEmpleadosList,
                                                                                                      List<Integer> idProyectos,
                                                                                                      List<Integer> idManagersList,
                                                                                                      Date fechaInicio,
                                                                                                      Date fechaFin,
                                                                                                      String estado) throws IntranetException {
        switch (originView) {
            case ADMINISTRACION:
                if (!idManagersList.isEmpty()) {
                    idEmpleadosList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(idManagersList);
                    return devolverVacacionesEmpleado(estado, idEmpleadosList, fechaInicio, fechaFin);
                }
                if (idEmpleadosList.isEmpty()) {
                    idEmpleadosList = empleadosRepository.getAllIdCiaEmpleadoActive();
                }
                return devolverVacacionesEmpleado(estado, idEmpleadosList, fechaInicio, fechaFin);
            case DIRECTOR:
                if (idEmpleadosList.isEmpty()) {
                    idEmpleadosList = empleadosRepository.getAllIdCiaEmpleadoActive();
                }
                return devolverVacacionesEmpleado(estado, idEmpleadosList, fechaInicio, fechaFin);
            case MANAGER:
                if (idEmpleadosList.isEmpty()) {
                    List<Integer> listIdCiaManager = new ArrayList<>();
                    Integer idCiaManager = SecurityUtils.getCurrentUserUidCia(); //Id del manager
                    listIdCiaManager.add(idCiaManager);
                    idEmpleadosList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(listIdCiaManager);
                }
                return devolverVacacionesEmpleado(estado, idEmpleadosList, fechaInicio, fechaFin);
            case RT:
            case VALIDADOR:
                if(idProyectos.isEmpty() && idEmpleadosList.isEmpty()){ // AL NO SELECCIONAR EMPLEADO O PROYECTO, SE MUESTRAN TODOS LOS DE LOS PROYECTOS
                    idProyectos = proyectoRepository.findIdsProyectoByRT(SecurityUtils.getCurrentUserUidCia());

                    List<Integer> idsEmpleadosPorProyectos = empleadosRepository.findIdsCiaEmpleadosfromWorkTeamByIdProject(idProyectos);
                    Set<Integer> idEmpleadosSet = new HashSet<>(idsEmpleadosPorProyectos);
                    idEmpleadosList = new ArrayList<>(idEmpleadosSet);

                    return devolverVacacionesEmpleado(estado, idEmpleadosList, fechaInicio, fechaFin);

                } else if (idProyectos.isEmpty()) { // SE DEVUELVEN LOS EMPLEADOS SELECCIONADOS
                    return devolverVacacionesEmpleado(estado, idEmpleadosList, fechaInicio, fechaFin);

                } else if (idEmpleadosList.isEmpty()){  // SE DEVUELVEN LOS PROYECTOS SELECCIONADOS
                    List<Integer> idsEmpleadosPorProyectos = empleadosRepository.findIdsCiaEmpleadosfromWorkTeamByIdProject(idProyectos);
                    Set<Integer> idEmpleadosSet = new HashSet<>(idsEmpleadosPorProyectos);
                    idEmpleadosList = new ArrayList<>(idEmpleadosSet);

                    return devolverVacacionesEmpleado(estado, idEmpleadosList, fechaInicio, fechaFin);

                } else {    // SE DEVUELVEN LOS EMPLEADOS Y PROYECTOS SELECCIONADOS
                    List<Integer> idsEmpleadosPorProyectos = empleadosRepository.findIdsCiaEmpleadosfromWorkTeamByIdProject(idProyectos);
                    Set<Integer> idEmpleadosSet = new HashSet<>(idEmpleadosList);
                    idEmpleadosSet.addAll(idsEmpleadosPorProyectos);
                    idEmpleadosList = new ArrayList<>(idEmpleadosSet);

                    return devolverVacacionesEmpleado(estado, idEmpleadosList, fechaInicio, fechaFin);
                }

            default:
                return new ArrayList<>();
        }
    }

    @Override
    public List<VacacionesPasadasDTO> getPastVacationDays(List<Integer> idEmpleadosList, List<Integer> idManagerList) {
        List<EmEmpleados> emp;
        if (!idManagerList.isEmpty()) {
            idEmpleadosList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(idManagerList);
        } else if (idEmpleadosList.isEmpty()) {
            emp = empleadosRepository.getAllActiveEmployees();
            return emp.stream().map(e -> new VacacionesPasadasDTO(e.getIdCiaEmpleado(), e.getNombre(), e.getPrimerApellido(), e.getSegundoApellido(), (e.getManager() == null)? null:e.getManager().toEmEmpleado(), e.getDiasVacacionesPasado(), e.getDiasVacacionesPresente())).collect(Collectors.toList());
        }
        emp = empleadosRepository.getAllActiveEmployeesByIdCia(idEmpleadosList);
        return emp.stream().map(e -> new VacacionesPasadasDTO(e.getIdCiaEmpleado(), e.getNombre(), e.getPrimerApellido(), e.getSegundoApellido(), (e.getManager() == null)? null:e.getManager().toEmEmpleado(), e.getDiasVacacionesPasado(), e.getDiasVacacionesPresente())).collect(Collectors.toList());
    }

    @Override
    public ModelAndView getConsultaExcel(String originView, List<Integer> idEmpleadosList, List<Integer> idProyectos, List<Integer> idManagersList, Date fechaInicio,
                                         Date fechaFin, String estado, List<String> proyectos, HttpServletResponse response, String userLogged)
            throws IntranetException {

        Map<String, Object> mapaAuxiliar = new HashMap<>();
        if (RT.equals(originView) && idEmpleadosList.isEmpty() && idProyectos.isEmpty()) {
            if (SecurityUtils.getCurrentUser().getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals(ROLE_JEFE_PROYECTO.getNombre()))) {
                idEmpleadosList = empleadosRepository.getIdCiaEmpleadosActiveListByRT(SecurityUtils.getCurrentUserUidCia());
            } else {
                idProyectos = proyectoRepository.findIdsProyectoByRT(SecurityUtils.getCurrentUserUidCia());
            }
        }
        List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = getVacationRequestQuery(originView, idEmpleadosList, idProyectos, idManagersList, fechaInicio, fechaFin, estado);
        mapaAuxiliar.put(CONTENIDO_LITERAL, result);
        mapaAuxiliar.put(ESTADO, estado);
        if (proyectos != null) {
            mapaAuxiliar.put(PROYECTOS, proyectos);
        }

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"VacacionesConsulta" + originView + FORMATO_EXCEL);
        return new ModelAndView(consultaAdminVacaciones, mapaAuxiliar);
    }

    /**
     * Método que recibe la lista de empleados asignados a un manager junto a sus vacaciones pendientes, y devuelve
     * el ModelAndView con el archivo Excel.
     * @param listaVacacionesRestantes
     * @param response
     * @param userLogged
     * @return
     * @throws IntranetException
     */
    @Override
    public ModelAndView getConsultaExcelVacacionesRestantes(List<VacacionesRestantesDTO> listaVacacionesRestantes, HttpServletResponse response, String userLogged)
            throws IntranetException {

        Map<String, Object> mapaAuxiliar = new HashMap<>();

        mapaAuxiliar.put(VACACIONES_RESTANTES, listaVacacionesRestantes);

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"VacacionesConsulta" + FORMATO_EXCEL);
        return new ModelAndView(consultaVacacionesRestantes, mapaAuxiliar);
    }

    @Override
    public ModelAndView getConsultaDiasVacacionesPasadasExcel(List<Integer> idEmpleadosList, List<Integer> idRTsList, HttpServletResponse response, String userLogged) {
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        List<VacacionesPasadasDTO> result = getPastVacationDays(idEmpleadosList, idRTsList);
        mapaAuxiliar.put(CONTENIDO_LITERAL, result);

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"ConsultaDiasVacacionesPasadas" + FORMATO_EXCEL);
        return new ModelAndView(consultaDiasVacacionesPasadas, mapaAuxiliar);
    }

    private List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> getAllByIdsCiaEmpleado(List<Integer> idEmpleadosList, Date fechaInicio, Date fechaFin) throws IntranetException {
        List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = new ArrayList<>();
        List<VcSolicitudesVacaciones> vcSolicitudesVacacionesList = null;
        for (Integer idCiaEmpleado : idEmpleadosList) {
            vcSolicitudesVacacionesList = solicitudesVacacionesRepository.findByIdCiaEmpleadoAndFechasPeriodo(idCiaEmpleado, fechaInicio, fechaFin);
            if (!vcSolicitudesVacacionesList.isEmpty())
                result.add(createPairEmpleadoListValidaciones(fechaInicio, fechaFin, idCiaEmpleado, vcSolicitudesVacacionesList));
        }
        return result;
    }

    private List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> getAllByIdsCiaEmpleadoAndEstado(List<Integer> idEmpleadosList, Date fechaInicio, Date fechaFin, String estado) throws IntranetException {
        List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = new ArrayList<>();
        List<VcSolicitudesVacaciones> vcSolicitudesVacacionesList = null;
        for (Integer idCiaEmpleado : idEmpleadosList) {
            vcSolicitudesVacacionesList = solicitudesVacacionesRepository.findByIdCiaEmpleadoAndFechasPeriodoAndEstado(idCiaEmpleado, fechaInicio, fechaFin, estado);
            if (!vcSolicitudesVacacionesList.isEmpty())
                result.add(createPairEmpleadoListValidaciones(fechaInicio, fechaFin, idCiaEmpleado, vcSolicitudesVacacionesList));
        }
        return result;
    }



    private Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>> createPairEmpleadoListValidaciones(Date fechaInicio,
                                                                                                            Date fechaFin,
                                                                                                            Integer idCiaEmpleado,
                                                                                                            List<VcSolicitudesVacaciones> vcSolicitudesVacacionesList) throws IntranetException {
        List<ValidacionesVacacionesDTO> validacionesVacacionesDTOList = new ArrayList<>();
        for (VcSolicitudesVacaciones solVac : vcSolicitudesVacacionesList) {
            validacionesVacacionesDTOList.add(new ValidacionesVacacionesDTO(
                    periodosVacacionesRepository.findByIdCiaEmpleadoAndFechaInicioAndFechaFin(idCiaEmpleado, fechaInicio, fechaFin, solVac.getIdSolicitudVacaciones()),
                    createSolicitudVacacionesDTO(solVac),
                    fechaInicio,
                    fechaFin,"",true));
        }
        EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
        EmpleadosDTO managerDTO = EmpleadosUtil.generarEmpleadosDTO(emp.getManager().toEmEmpleado());
        VacacionesEmpleadoDTO empleadoDTO = new VacacionesEmpleadoDTO(emp.getIdCiaEmpleado(), emp.getNombre(), emp.getPrimerApellido(), emp.getSegundoApellido(), emp.getEmail(), managerDTO);
        return Pair.of(empleadoDTO, validacionesVacacionesDTOList);
    }

    //////////////////////////////////////////////// Checks y Calculates \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Dados los parámetros de entrada, calcula como quedaría los contadores de vacaciones del empleado tras solicitar
     * las fechas de la lista fechasSolicitadas. La prioridad a la hora de descontar de los contadores es, de mayor a
     * menor: días a pasado, días de sobreesfuerzo y días a presente. Devuelve el estado final de los contadores en
     * un optional de Triple<diasPresente,diasPasado,diasSobreEsfuerzo>
     * En caso de haber algún error de cálculo, devuelve un Optional vacío
     *
     * @param fechasSolicitadas         lista de fechas que el empleado solicita (DEBEN ESTAR ORDENADAS)
     * @param caducidad                 fecha de caducidad de los días pasadoEmpleado
     * @param diasPresenteEmpleado      días de vacaciones para el año en curso de los que dispone el empleado
     * @param diasPasadoEmpleado        días de vacaciones pendientes del año anterior de los que dispone el empleado
     * @param diasSobreEsfuerzoEmpleado días de sobreesfuerzo disponibles del empleado para gastar en vacaciones
     * @param caducanDiasPasado         flag que indica si los diasPasadoEmpleado caducan en la fecha caducidad
     * @return Optional<Triple < Integer, Integer, Integer>> (En caso de haber error retorna Optional<Void>)
     */
    private ContadorVacacionesDTO calculateVacationCounters(List<Date> fechasSolicitadas, @NonNull Date caducidad, Date caducidadSiguiente,
                                                                                    Integer diasPresenteEmpleado, Integer diasPasadoEmpleado,
                                                                                    Integer diasSobreEsfuerzoEmpleado,Integer diasFuturoEmpleado,
                                                                                    boolean caducanDiasPasado, List<EmDiasSobreesfuerzo> solicitudesSobreesfuerzo) {

        int diasPresente = Optional.ofNullable(diasPresenteEmpleado).orElse(0);
        int diasPasado = Optional.ofNullable(diasPasadoEmpleado).orElse(0);
        int diasSobreEsfuerzo = Optional.ofNullable(diasSobreEsfuerzoEmpleado).orElse(0);
        int diasFuturo = Optional.ofNullable(diasFuturoEmpleado).orElse(0);
        LocalDate fechaCaducidad = caducidad.toLocalDate();
        List<Date> copiaFechasSolicitadas = new ArrayList<>();
        HashMap<java.sql.Date, Integer> fechasMap = new LinkedHashMap<>();

        for(Date fecha: fechasSolicitadas){
            fechasMap.put(fecha, 0);
        }

        // La fecha será la key de su posición. El valor será 0 ó 1.
        // 0 -> Fecha no utilizada para sobreesfuerzo
        // 1 -> Fecha utilizada para sobreesfuerzo
        // Con esto se comprobará si la fecha de vacaciones está dentro o fuera de la caducidad.

        if(diasSobreEsfuerzo>0){
            if(!solicitudesSobreesfuerzo.isEmpty()){
                for(EmDiasSobreesfuerzo solicitudSE: solicitudesSobreesfuerzo){
                    Integer diasPorConsumir = solicitudSE.getDiasPorConsumir();
                    for(Map.Entry<Date, Integer> fecha: fechasMap.entrySet()){
                        boolean caducidadSEPosteriorIgual = solicitudSE.getFechaCaducidad().after(fecha.getKey()) || solicitudSE.getFechaCaducidad().equals(fecha.getKey());
                        if(diasSobreEsfuerzo>0 && caducidadSEPosteriorIgual &&
                                diasPorConsumir>0 && fecha.getValue()!=1){
                            diasSobreEsfuerzo--;
                            fechasMap.replace(fecha.getKey(), 1);
                            diasPorConsumir--;
                        }
                    }
                }
            }else{
                for (Map.Entry<Date, Integer> fecha : fechasMap.entrySet()) {
                    if (diasSobreEsfuerzo > 0 && fecha.getValue() != 1) {
                        fechasMap.put(fecha.getKey(), 1);
                        diasSobreEsfuerzo--;
                    }

                    if (diasSobreEsfuerzo == 0) {
                        break;
                    }
                }
            }
        }

        //Añadimos a una lista las fechas que no se han usado para Sobreesfuerzo
        //La lista resultante pasará al resto de tipos de día.
        for(Map.Entry<Date, Integer> fecha: fechasMap.entrySet()){
            if(fecha.getValue()==0){
                copiaFechasSolicitadas.add(fecha.getKey());
            }
        }

        for (Date fecha : copiaFechasSolicitadas) {
            LocalDate fechaSolicitada = fecha.toLocalDate();
            /* Caso especial en el que se solicita fecha anterior a la caducidad o días a pasado no caducan */
            if ((diasPasado > 0) && !(fechaSolicitada.isAfter(fechaCaducidad) && caducanDiasPasado)) {
                diasPasado--;
            } else if (diasPresente > 0 && (fecha.before(caducidadSiguiente) || fecha.equals(caducidadSiguiente))) {     // No quedan días a presente pero sí de sobreesfuerzo
                diasPresente--;
            } else if (diasFuturo > 0 && fechaSolicitada.getYear() == (LocalDate.now().getYear()) + 1) {
                diasFuturo--;
            }
        }
        return new ContadorVacacionesDTO(diasPresente,diasPasado,diasSobreEsfuerzo,diasFuturo);
    }

    /**
     * Dada la fecha de fin de la solicitud, devuelve el estado en el que dicha solicitud debe guardarse
     *
     * @param fechaFinSolicitud   fecha fin de la solicitud
     * @param idCiaEmpleado       IdCia del empleado para el que se solicitan las vacaciones
     * @param proyectos           lista de proyectos que pertenece el empleado
     * @return EstadoVacacionesEnum correspondiente a la solicitud a guardar
     */
    private Integer calcularEstadoVacaciones(@NonNull Date fechaFinSolicitud, Integer idCiaEmpleado,
                                             List<PrProyectos> proyectos) throws IntranetException {
        LocalDate today = LocalDate.now();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        if (userUidCia.equals(idCiaEmpleado)) {
            if (fechaFinSolicitud.toLocalDate().isBefore(today)) {
                return DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones();
            } else if (proyectos.isEmpty()) {
                return PENDIENTE_MANAGER.getIdEstadoVacaciones();
            } else {
                Integer estado = null;
                for(PrProyectos proyecto : proyectos) {
                    estado = obtenerEstadoSiRT(proyecto);
                    if(PENDIENTE_PL.getIdEstadoVacaciones().equals(estado)) {
                        return estado;
                    }
                }
                return estado;
            }
        }

        if (!fechaFinSolicitud.toLocalDate().isAfter(today)) {
            return DISFRUTADA.getIdEstadoVacaciones();
        } else {
            return VALIDADA.getIdEstadoVacaciones();
        }
    }
    /**
     * Valida que una solicitud de vacaciones es apta para ser cancelada, si eres admin puedes cancelar cualquier fecha,
     * en caso contrario solo puedes cancelar un periodo que sea inferior a 30 días desde la fecha de alta de la solicitud.
     * @param solicitudVacaciones solicitud de vacaciones a validar
     * @param userUidCia          idCia del usuario que va a cancelar las vacaciones
     * @throws IntranetException: INVALID_VACATION_STATE
     */
    private void validateCancelVacationRequest(VcSolicitudesVacaciones solicitudVacaciones, Integer userUidCia) throws IntranetException {
        String userLoggedIn = userUidCia == 0 ?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
                SecurityUtils.getCurrentUserLogin();

        //Obtenemos al empleado que está logeado y está realizando la operación para luego evaluar si es admin
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUserUidCia())
                                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

        VcSolicitudesVacaciones vcSolicitudesVacaciones;
        vcSolicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());

        //Se crea un array de los periodos de vacaciones seleccionados
        List <VcPeriodosVacaciones> vcPeriodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacacionesEntityList(solicitudVacaciones.getIdSolicitudVacaciones());

        CtEstadosVacaciones estado = vcSolicitudesVacaciones.getEstadoVacaciones();

        // Comprobar si el usuario no es administrador
        if(rolesEmpleadoRepository.isAdmin(empleado.getIdCiaEmpleado())==0){
            for(VcPeriodosVacaciones periodo : vcPeriodosVacaciones){
                //Guardamos en la variable la diferencia de días entre la fecha de inicio del periodo de vacaciones y el
                //día de hoy
                long diferenciaDias = DAYS.between(periodo.getFechaInicio().toLocalDate(), LocalDate.now());
                //Comprueba si hay más de 30 días desde la fecha de inicio a la de hoy
                if(diferenciaDias > 30){
                    log.error(LogConstants.LOG_ERROR_UNAUTHORIZED_PERIOD_CANCELLATION,
                            userLoggedIn, diferenciaDias, IntranetException.class.getSimpleName());
                    throw new IntranetException(UNAUTHORIZED_PERIOD_CANCELLATION);
                }
            }
        }

        if (!estado.getEstado().equals(Constants.PENDIENTE_STR) && !estado.getEstado().equals(Constants.VALIDADA_STR)
                && !estado.getEstado().equals(Constants.DISFRUTADA)) {
            log.error(LogConstants.LOG_ERROR_CANCEL_SOLICITUD_VACACIONES,
                    userLoggedIn, estado.getDescripcion(), IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_VACATION_STATE);
        }

        if (!solicitudVacaciones.getIdCiaEmpleado().equals(userUidCia) && userUidCia != 0) {
            log.error(LogConstants.LOG_ERROR_SOLO_AUTOR_FS_CANCELAR_VACACIONES,
                    userLoggedIn, solicitudVacaciones.getIdCiaEmpleado(), userUidCia, IntranetException.class.getSimpleName());
            throw new IntranetException(UNAUTHORIZED);
        }
    }

    public List<PrProyectos> comprobarExentosDeValidarPorPL(Integer idCiaEmpleado, List<PrProyectos> projects) throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try{
            List<Integer> rolesDelSolicitante = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(idCiaEmpleado);
            boolean rolDirector = rolesDelSolicitante.contains(4);

            boolean puestoExentoDeValidar = empleadosRepository.puestoExento(idCiaEmpleado);

            List<PrProyectos> listaNoExentos = new ArrayList<PrProyectos>();

            //Si no tiene:
            //  - Rol Director
            //  - Alguno de los siguientes puestos (id): 5, 8, 9, 10, 15, 21, 22, 23, 34
            if(!rolDirector && !puestoExentoDeValidar){
                for(PrProyectos proyecto : projects){
                    Optional<EmEmpleados> pl = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRT());
                    Integer managerDelPL = null;
                    if(pl.isPresent()) managerDelPL = pl.get().getIdCiaManager();

                    boolean solicitanteEsManagerDelPL = Objects.equals(idCiaEmpleado, managerDelPL) && managerDelPL != null;
                    boolean solicitanteEsRCDelProyecto = Objects.equals(proyecto.getIdCiaRC(), idCiaEmpleado);

                    //Si no es:
                    // - Manager del PL
                    // - RC del proyecto
                    if(!solicitanteEsManagerDelPL && !solicitanteEsRCDelProyecto){
                        listaNoExentos.add(proyecto);
                    }
                }
            }
            return listaNoExentos;

        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<PrProyectos> comprobarFechaFinEquipoDeTrabajoEmpleado(Integer idCiaEmpleado, List<PrProyectos> projects, List<Date> diasSolicitados) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            List<PrProyectos> listaFinal = new ArrayList<PrProyectos>();
            for(PrProyectos proyecto : projects){
                List <PrEquiposTrabajo> equipoTrabajo = equiposTrabajoRepository.findByIdCiaEmpleadoAndIdProyectoList(idCiaEmpleado, proyecto.getIdProyecto());
                Date fechaFinEquipoTrabajo = equipoTrabajo.get(equipoTrabajo.size()-1).getFechaFin();
                int diferencia = diasSolicitados.get(0).compareTo(fechaFinEquipoTrabajo);
                if(diferencia <= 0 ){
                    listaFinal.add(proyecto);
                }
            }
            return listaFinal;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
    /**
     * Método encargado de validar los dias solicitados con los parámetros de entrada. En caso de no cumplir con alguna
     * validación se lanzará la exception correspondiente. Las fechas solicitadas son validadas si:
     * - Todas las fechas deben ser como mucho 10 dias laborales anteriores a la fecha actual
     * - Todas las fechas deben ser solo jornada
     * -
     *
     * @param diasSolicitados       List<Date> lista de fechas que se desean pedir como vacaciones en formato sql Date
     * @param empleadoSolicitante   Empleado que desea tener los diasSolicitados como vacaciones
     * @param calendariosVacaciones Datos del calendario correspondientes a las vacaciones
     * @param userLoggedIn          Usuario que realiza la operación
     * @throws IntranetException Si no cumple con las validaciones
     */
    private void validateDatesRequested(List<Date> diasSolicitados, EmEmpleados empleadoSolicitante, CaCalendariosVacaciones calendariosVacaciones,
                                        String userLoggedIn) throws IntranetException {
        Integer idCiaEmpleado= SecurityUtils.getCurrentUserUidCia();
        EmpleadosDTO empleado=rolesService.getEmpleadoWithRoles(idCiaEmpleado);
        Boolean isAdmin= false;
        for (Integer rol:empleado.getIdRoles()){
            if(ROLE_ADMIN.getIdRol()==rol){
                isAdmin=true;
                break;
            }
        }
        LocalDate fechaActual = LocalDate.now();
        Date fechaCaducidad = calendariosVacaciones.getFechaCaducidad();
        List<VcPeriodosVacaciones> solicitudesExistentes = periodosVacacionesRepository.findByIdCiaEmpleado(empleadoSolicitante.getIdCiaEmpleado());

        for (Date fechaSolicitada : diasSolicitados) {
            List<Date> diasJornada = calendarioService.getWorkdaysBetweenDates(fechaSolicitada, Date.valueOf(fechaActual), empleadoSolicitante.getIdOficina());
            if (diasJornada.size() > 10 && Boolean.FALSE.equals(isAdmin)) {
                log.error(LogConstants.LOG_ERROR_FECHA_DEBE_SER_DIEZ_DIAS_ANTERIOR,
                        userLoggedIn, fechaSolicitada.toLocalDate(), fechaActual, IntranetException.class.getSimpleName());
                throw new IntranetException(INVALID_DATES);
            }

            CaCalendarios calendarItem = calendarioService.getCalendarByDate(fechaSolicitada, empleadoSolicitante.getIdOficina());
            if (calendarItem != null && calendarItem.getIdTipoDia() != null) {
                log.error(LogConstants.LOG_ERROR_FECHA_SOLO_WORKDAYS,
                        userLoggedIn, fechaSolicitada.toLocalDate(), IntranetException.class.getSimpleName());
                throw new IntranetException(NOT_A_WORKDAY);
            }

            if (isDatesAlreadyRequested(solicitudesExistentes, fechaSolicitada, fechaSolicitada)) {
                log.error(LogConstants.LOG_ERROR_FECHA_SOLICITADA_EXISTENTE,
                        userLoggedIn, fechaSolicitada.toLocalDate(), IntranetException.class.getSimpleName());
                throw new IntranetException(ALREADY_REQUESTED_DATE);
            }
        }

        LocalDate hoyLocal = LocalDate.now();
        int year = hoyLocal.getYear();
        Date caducidadActual =
                calendarioService.getVacationDataByIdOfficeAndYear(empleadoSolicitante.getIdOficina(), year).getFechaCaducidad();
        //Calculamos los días consumidos en la solicitud)
        Date caducidadSiguiente =
                    calendarioService.getVacationDataByIdOfficeAndYear(empleadoSolicitante.getIdOficina(), year+1).getFechaCaducidad();

        if(caducidadSiguiente == null){
            int actualYear = LocalDate.now().getYear();
            LocalDate ultimoDia = LocalDate.of(actualYear, 12, 31);
            caducidadSiguiente = Date.valueOf(ultimoDia);
        }

        List<EmDiasSobreesfuerzo> solicitudesSobreesfuerzo = solicitudesSobreesfuerzoRepository.getSolicitudesSEConDias(empleadoSolicitante.getIdCiaEmpleado());

        if (!calculateVacationCounters(diasSolicitados, caducidadActual, caducidadSiguiente,
                empleadoSolicitante.getDiasVacacionesPresente(), empleadoSolicitante.getDiasVacacionesPasado(),
                empleadoSolicitante.getDiasSobreesfuerzo(),empleadoSolicitante.getDiasVacacionesFuturo(),
                !empleadoSolicitante.isVacacionesPasadoNoCaducan(), solicitudesSobreesfuerzo).isPresent()) {
            log.error(LogConstants.LOG_DIAS_SOLICITADOS_CONSUMIDOS_MISMATCH,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(VACATION_DAYS_DATES_MISMATCH);
        }

    }

    /**
     * Comprueba que las fechas de los dáas solicitados no se solapan con las fechas de otros dias solicitados
     *
     * @param solicitudesVacacionesList Lista de las solicitudes de vacaciones del usuario
     * @param fechaInicioSolicitud      Fecha de inicio de los días de vacaciones de la solicitud a validar
     * @param fechaFinSolicitud         Fecha de fin de los días de vacaciones de la solicitud a validar
     * @return Devuelve TRUE si la validacion es correcta; FALSE en caso contrario
     */
    private boolean isDatesAlreadyRequested(List<VcPeriodosVacaciones> solicitudesVacacionesList,
                                            Date fechaInicioSolicitud, Date fechaFinSolicitud) {
        VcPeriodosVacaciones periodoVacacionesEmpleado;
        boolean error = false;
        Integer idEstado;
        for (int i = 0; i < solicitudesVacacionesList.size() && !error; i++) {
            periodoVacacionesEmpleado = solicitudesVacacionesList.get(i);

            VcSolicitudesVacaciones vcSolicitudesVacaciones;
            vcSolicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(periodoVacacionesEmpleado.getIdSolicitudVacaciones());

            idEstado = vcSolicitudesVacaciones.getIdEstadoVacaciones();

            // Solo se comprueban las solicitudes cuyo estado es "Pendiente", "Validada", "Disfrutada", "Disfrutada/Pendiente"
            // o aquellas que han sido creadas en la misma llamada a save
            if (!idEstado.equals(CANCELADA.getIdEstadoVacaciones()) &&
                    !isRechazada(idEstado)) {

                error = (fechaInicioSolicitud.getTime() <= periodoVacacionesEmpleado.getFechaFin().getTime()) &&
                        (fechaFinSolicitud.getTime() >= periodoVacacionesEmpleado.getFechaInicio().getTime());
            }
        }
        return error;
    }

    ////////////////////////////////////////////////// Correos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Gestor de envio de correos de vacaciones, dependiendo de la operacion envia un tipo de correo u otro
     *
     * @param solicitudVacaciones solicitud de vacaciones a notificar
     * @param tipoOperacion       tipo de correo a enviar, puede ser de cancelacion, guardado, recordatorio o validacion
     * @param userUidCia          idCia del usuario que va a enviar los correos
     * @throws IntranetException  Si no se pudo obtener el empleado que realizo la solicitud o los proyectos en los que se encuentra
     * @throws MessagingException Si no se pudo enviar los correos
     */
    private void vacationPeriodMailSender(SolicitudesVacacionesDTO solicitudVacaciones, String tipoOperacion, Integer userUidCia, boolean PLIsManager) throws IntranetException, MessagingException {
        String userLoggedIn = userUidCia == 0 ? empleadosService.findEmpleadoByIdCia(0).getNombre() : SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoOperante = empleadosService.findEmpleadoByIdCia(userUidCia);
        EmEmpleados empleadoSolicitante = empleadosRepository.findByIdCiaEmpleado(solicitudVacaciones.getIdCiaEmpleado())
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
        List<PrProyectos> proyectosEmpleadoList;

        log.info(LogConstants.LOG_ENVIANDO_MAILS_VACACIONES, userLoggedIn, tipoOperacion, solicitudVacaciones.getIdSolicitudVacaciones());

        List<String> periodos = new ArrayList<>();
        List<Date> listaComprobacionEquipoTrabajo = new ArrayList<>();
        List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());
        for (VcPeriodosVacaciones per : periodosVacaciones) {
            LocalDate fechaInicio = per.getFechaInicio().toLocalDate();
            LocalDate fechaFin = per.getFechaFin().toLocalDate();
            String fechaInicioFormated = fechaInicio.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
            String fechaFinFormated = fechaFin.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
            periodos.add(fechaInicio.equals(fechaFin) ? fechaInicioFormated : fechaInicioFormated + " - " + fechaFinFormated);
            listaComprobacionEquipoTrabajo.add(per.getFechaInicio());
            listaComprobacionEquipoTrabajo.add(per.getFechaFin());
        }

        try {
            switch (tipoOperacion) {
                case MAIL_OPTION_SAVE:
                    proyectosEmpleadoList = equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(solicitudVacaciones.getIdCiaEmpleado(), new Date(System.currentTimeMillis()));
                    List<PrProyectos> proyectosNoExentosDeValidarPorPL = comprobarExentosDeValidarPorPL(solicitudVacaciones.getIdCiaEmpleado(), proyectosEmpleadoList);
                    List<PrProyectos> proyectosValidosFechaFinEqTrabajo = comprobarFechaFinEquipoDeTrabajoEmpleado(solicitudVacaciones.getIdCiaEmpleado(), proyectosNoExentosDeValidarPorPL, listaComprobacionEquipoTrabajo);
                    mailService.solicitudVacaciones(userLoggedIn, empleadoSolicitante, proyectosValidosFechaFinEqTrabajo, periodos);
                    break;
                case MAIL_OPTION_CANCEL:
                    proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(solicitudVacaciones.getIdSolicitudVacaciones());
                    VcSolicitudesVacaciones solVac = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());
                    mailService.cancelaVacaciones(userLoggedIn, empleadoSolicitante, proyectosEmpleadoList, periodos, solVac.getIdEstadoVacaciones());
                    break;
                case MAIL_OPTION_VALIDATED:
                    proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(solicitudVacaciones.getIdSolicitudVacaciones());
                    String pls = getNamesPLs( solicitudVacaciones.getIdSolicitudVacaciones() );
                    mailService.solicitudVacacionesValidada(userLoggedIn, empleadoSolicitante, proyectosEmpleadoList, periodos, solicitudVacaciones.getIdEstadoVacaciones(), empleadoOperante, PLIsManager, pls);                    break;
                case MAIL_OPTION_REJECTED:
                    proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(solicitudVacaciones.getIdSolicitudVacaciones());
                    mailService.solicitudVacacionesRechazada(userLoggedIn, empleadoSolicitante,proyectosEmpleadoList, periodos, solicitudVacaciones.getIdEstadoVacaciones(), solicitudVacaciones.getDescripcion(), empleadoOperante,PLIsManager);                    break;
                default:
                    log.debug(LogConstants.LOG_OPERACION_NO_EXISTE, userLoggedIn, tipoOperacion);
            }
        } catch (MessagingException e) {
            log.error(LogConstants.LOG_ERROR_ENVIO_MAIL_VACACIONES, userLoggedIn);
            throw e;
        }
    }

    private String getNamesPLs(int idSolicitudVacaciones){

        //1. get ID de los proyectos de VC_SOLICITUES_VACACIONES_PROYECTO by idSolicitudVacaciones
        List <Integer> idProyectos = solicitudesVacacionesProyectoRepository.findIdProyectosByIdSolicitudVacaciones(idSolicitudVacaciones);

        //2. get idCIaEmpleado de los RT de PR_PROYECTOS by idProyecto
        List<Integer> idCiaRTs = solicitudesVacacionesProyectoRepository.getIdCiaRTByidProyecto(idProyectos);

        //3. get Empleados by idCIaEMpleado
        List<EmEmpleados> rts = empleadosRepository.getAllEmployeesByIdCia(idCiaRTs);

        String emailTagRT = "";

        int counter = 0;
        for(EmEmpleados rt: rts){
            counter++;
            emailTagRT = emailTagRT + rt.getNombre() + " " + rt.getPrimerApellido() + " " + rt.getSegundoApellido();
            if(counter < rts.size()){
                emailTagRT = emailTagRT + ", ";
            }
        }
        return emailTagRT;

    }

    private SolicitudesVacacionesDTO createSolicitudVacacionesDTO(VcSolicitudesVacaciones solVac) throws IntranetException {
        List<String> rtsPorValidar = new ArrayList<>();
        List<PrProyectos> proyectos;
        String nombreCompletoManager;
        EmEmpleados manager;
        String nombreRtRechazar;


        //Añadir mánager
        manager = empleadosRepository.getEmployeeNameByidCia(solVac.getEmpleado().getIdCiaManager());
        nombreCompletoManager = manager.getNombre() + " " + manager.getPrimerApellido() + " " + manager.getSegundoApellido();

        //Añadir responsables técnicos que falten por validar la solicitud
        proyectos = solicitudesVacacionesProyectoRepository.getProyectosByIdSolicitudAndIdEstado(solVac.getIdSolicitudVacaciones(), PENDIENTE_PL.getIdEstadoVacaciones());

        for (PrProyectos pr : proyectos) {
            EmEmpleados rt = empleadosRepository.getEmployeeNameByidCia(pr.getIdCiaRT());
            if (!rtsPorValidar.contains(rt.getNombre() + " " + rt.getPrimerApellido() + " " + rt.getSegundoApellido())) {
                rtsPorValidar.add(rt.getNombre() + " " + rt.getPrimerApellido() + " " + rt.getSegundoApellido());
            }
        }
        if (solVac.getIdEstadoVacaciones().equals(13)) {
            List<VcSolicitudesVacacionesProyecto> listaVcSolicitudes = solicitudesVacacionesProyectoRepository.findByidSolicitudVacacionesLista(solVac.getIdSolicitudVacaciones());

            if(!listaVcSolicitudes.isEmpty()) {
                EmEmpleados rtRechazar = empleadosRepository.findByIdCiaEmpleado(listaVcSolicitudes.get(0).getIdCiaUsuarioModi())
                        .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

                nombreRtRechazar = rtRechazar.getNombre() + " " + rtRechazar.getPrimerApellido() + " " + rtRechazar.getSegundoApellido();
                EmpleadosDTO empleado = new EmpleadosDTO(solVac.getIdCiaEmpleado(), solVac.getEmpleado().getNombre(), solVac.getEmpleado().getPrimerApellido(), solVac.getEmpleado().getSegundoApellido(), solVac.getEmpleado().getEmail(), solVac.getEmpleado().getRoles(), solVac.getEmpleado().getOficina(), solVac.getEmpleado().getPuesto(), nombreCompletoManager);
                return new SolicitudesVacacionesDTO(solVac.getIdSolicitudVacaciones(), solVac.getIdEstadoVacaciones(), solVac.getEstadoVacaciones(), solVac.getIdCiaEmpleado(), empleado, rtsPorValidar, nombreRtRechazar, solVac.getDescripcion(), solVac.getDiasPasadoConsumidos(), solVac.getDiasPresenteConsumidos(), solVac.getDiasSobreEsfuerzoConsumidos(), solVac.getFechaAlta());
            }
            else{
                EmpleadosDTO empleado = new EmpleadosDTO(solVac.getIdCiaEmpleado(), solVac.getEmpleado().getNombre(), solVac.getEmpleado().getPrimerApellido(), solVac.getEmpleado().getSegundoApellido(), solVac.getEmpleado().getEmail(), solVac.getEmpleado().getRoles(), solVac.getEmpleado().getOficina(), solVac.getEmpleado().getPuesto(), nombreCompletoManager);
                return new SolicitudesVacacionesDTO(solVac.getIdSolicitudVacaciones(), solVac.getIdEstadoVacaciones(), solVac.getEstadoVacaciones(), solVac.getIdCiaEmpleado(), empleado, rtsPorValidar, solVac.getDescripcion(), solVac.getDiasPasadoConsumidos(), solVac.getDiasPresenteConsumidos(), solVac.getDiasSobreEsfuerzoConsumidos(), solVac.getFechaAlta());
            }

        } else {
            EmpleadosDTO empleado = new EmpleadosDTO(solVac.getIdCiaEmpleado(), solVac.getEmpleado().getNombre(), solVac.getEmpleado().getPrimerApellido(), solVac.getEmpleado().getSegundoApellido(), solVac.getEmpleado().getEmail(), solVac.getEmpleado().getRoles(), solVac.getEmpleado().getOficina(), solVac.getEmpleado().getPuesto(), nombreCompletoManager);
            return new SolicitudesVacacionesDTO(solVac.getIdSolicitudVacaciones(), solVac.getIdEstadoVacaciones(), solVac.getEstadoVacaciones(), solVac.getIdCiaEmpleado(), empleado, rtsPorValidar, solVac.getDescripcion(), solVac.getDiasPasadoConsumidos(), solVac.getDiasPresenteConsumidos(), solVac.getDiasSobreEsfuerzoConsumidos(), solVac.getFechaAlta());
        }
    }





    private List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> devolverVacacionesEmpleado (String estado, List<Integer> idEmpleadosList, Date fechaInicio, Date fechaFin) throws IntranetException{
        if(estado == null){
            estado = "";
        }
        if(estado.isEmpty() || estado.equals("Todos")){
            return getAllByIdsCiaEmpleado(idEmpleadosList, fechaInicio, fechaFin);
        }

        return getAllByIdsCiaEmpleadoAndEstado(idEmpleadosList, fechaInicio, fechaFin, estado);
    }

}
