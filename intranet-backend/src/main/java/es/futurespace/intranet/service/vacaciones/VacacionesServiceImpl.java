package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesConflictoDTO;
import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesDTO;
import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesGroupByEmpleadoDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.*;
import es.futurespace.intranet.excel.ConsultaDiasVacacionesPasadasExcelView;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.ImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.ia.ImputacionesActividadRepository;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.excel.ConsultaAdminVacacionesExcelView;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import es.futurespace.intranet.utils.mail.MailSender;

import javafx.util.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import javax.mail.MessagingException;
import javax.validation.constraints.NotNull;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static es.futurespace.intranet.exception.ErroresEnum.*;
import static es.futurespace.intranet.utils.Constants.*;
import static es.futurespace.intranet.utils.definitions.MailConstants.*;
import static es.futurespace.intranet.utils.enums.EstadoVacacionesEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;
import static java.time.temporal.ChronoUnit.DAYS;

@Service
public class VacacionesServiceImpl implements VacacionesService {

    private static final Logger log = FsLogManager.getLogger(VacacionesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

    /* Constantes de clase */
    private static final String CONTENIDO_LITERAL   = "contenido";
    private static final String CONTENT_DISPOSITION = "Content-Disposition";
    // Opciones del gestor de envio de correos de vacaciones
    private static final String MAIL_OPTION_SAVE = "save";
    private static final String MAIL_OPTION_CANCEL = "cancel";
    private static final String MAIL_OPTION_REMINDER = "reminder";
    private static final String MAIL_OPTION_VALIDATION = "validation";
    private static final String MAIL_DATE_FORMAT = "dd/MM/yyyy";
    private static final String ENV_MAIL_RRHH = "mail.rrhh";
    private static final String HOLIDAYS = "vacaciones";

    private static final int ID_PENDIENTE_PL = 10;
    private static final int ID_PENDIENTE_MANAGER = 11;
    private static final int ID_PENDIENTE_RRHH = 12;
    private static final int ID_DISFRUTADA_PENDIENTE_RRHH = 19;

    /* Constantes de respuesta al completar la validación*/
    private static final Integer RESPONSE_VALIDATION_COMPLETED_BY_ALL_PL_AND_MANAGER = 1;
    private static final Integer RESPONSE_VALIDATION_COMPLETED_BY_ALL_PL = 2;
    private static final Integer RESPONSE_VALIDATION_BY_PL_AND_MANAGER = 3;
    private static final Integer RESPONSE_VALIDATION_BY_PL = 4;
    private static final Integer RESPONSE_REJECTED_BY_PL = 5;

    private final MailSender mailSender;
    private final Environment env;
    private final EmpleadosService empleadosService;
    private final EmpleadosRepository empleadosRepository;
    private final EquiposTrabajoService equiposTrabajoService;
    private final CalendarioService calendarioService;
    private final PeriodosVacacionesRepository periodosVacacionesRepository;
    private final SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository;
    private final SolicitudesVacacionesRepository solicitudesVacacionesRepository;
    private final ProyectoRepository proyectoRepository;
    private final PeriodoImputacionesRepository periodoImputacionesRepository;
    private final IaImputacionesHorasRepository imputacionesHorasRepository;
    private final ImputacionesProyectosRepository imputacionesProyectosRepository;
    private final ConsultaAdminVacacionesExcelView consultaAdminVacaciones;
    private final ConsultaDiasVacacionesPasadasExcelView consultaDiasVacacionesPasadas;
    private final RolesEmpleadoRepository rolesEmpleadoRepository;
    private final EmailService mailService;

    @Autowired
    public VacacionesServiceImpl(@Qualifier("smtpMailSender") MailSender mailSender, Environment env,
                                 EmpleadosService empleadosService, EmpleadosRepository empleadosRepository,
                                 EquiposTrabajoService equiposTrabajoService, CalendarioService calendarioService,
                                 PeriodosVacacionesRepository periodosVacacionesRepository,
                                 SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository,
                                 SolicitudesVacacionesRepository solicitudesVacacionesRepository, ProyectoRepository proyectoRepository,
                                 PeriodoImputacionesRepository periodoImputacionesRepository, ImputacionesActividadRepository imputacionesActividadRepository, IaImputacionesHorasRepository imputacionesHorasRepository, ImputacionesProyectosRepository imputacionesProyectosRepository, ConsultaAdminVacacionesExcelView consultaAdminVacaciones, ConsultaDiasVacacionesPasadasExcelView consultaDiasVacacionesPasadas,
                                 RolesEmpleadoRepository rolesEmpleadoRepository, EmailService mailService) {

        this.mailService = mailService;
        this.mailSender = mailSender;
        this.env = env;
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
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;
    }

    //////////////////////////////////////////////// Solicitudes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    /**
     * Devuelve todos los empleados pendientes de validar la solicitud de vacaciones dada por su idSolicitud
     * @param idSolicitud id de la solicitud de la que obtener los validadores pendientes
     * @return List<VcPeriodosVacaciones> lista con las solicitudes de vacaciones del empleado
     */
    @Override
    public List<EmEmpleados> getPendingValidatorsOfVacationPeriod(Integer idSolicitud) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting pending validators of vacation request with id: {}"
                , userLoggedIn, idSolicitud);

        try {
            return solicitudesVacacionesProyectoRepository.getPLsByVacationId(idSolicitud);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve todas las solicitudes de vacaciones del empleado dado por su idCiaEmpleado
     * @param idCiaEmpleado idCia del empleado a obener sus solicitudes de vacaciones
     * @return List<VcPeriodosVacaciones> lista con las solicitudes de vacaciones del empleado
     */
    @Override
    public List<ValidacionesVacacionesDTO> getUserVacationPeriods(Integer idCiaEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info("[{}] Getting vacation request of employee with idCia: {}"
                , userLoggedIn, idCiaEmpleado);

        try {
            List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);

            return getValidacionesVacacionesDTOS(periodosVacaciones);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Guarda todas las solicitudes de vacaciones de la lista vacationPeriodList en BD del empleado dado por su idCia y
     * su idOficina
     * @param idCiaEmpleado idCia del empleado que al que se le quieren guardar vacaciones
     * @param diasSolicitados lista de solicitudes de vacaciones que se quieren guardar
     * @return List<VcPeriodosVacaciones> lista de todas las solicitudes de vacaciones del empleado dado por su idCio e idOficina
     * @throws IntranetException: Error al validar las solicitudes o los parametros de entrada
     * @throws MessagingException: Error al enviar correos
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class, isolation = Isolation.SERIALIZABLE)
    public List<VcPeriodosVacaciones> saveUserVacationPeriods(List<Date> diasSolicitados, Integer idCiaEmpleado) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("[{}] Saving vacation request of employee with idCia: {}; number of days requested: {}",
                userLoggedIn, idCiaEmpleado, diasSolicitados.size());

        try {
            /* Validaciones iniciales */
            EmEmpleados empleadoSolicitante = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            if(empleadoSolicitante == null){
                log.error("[{}] Employee with idCia {} not found. Throwing {}",
                        userLoggedIn, idCiaEmpleado, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
            }
            CaCalendariosVacaciones calendariosVacaciones = calendarioService.getVacationDataByIdOfficeAndYear(
                    empleadoSolicitante.getIdOficina(), diasSolicitados.get(0).toLocalDate().getYear());
            if(calendariosVacaciones == null){
                log.error("[{}] Vacation calendar for year {} not found. Throwing {}",
                        userLoggedIn, idCiaEmpleado, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.VACATION_CALENDAR_NOT_FOUND);
            }
            /* Ordenacion de dias solicitados */
            Collections.sort(diasSolicitados);

            /* Validacion de dias, generacion de solicitudes y guardado */
            List<VcPeriodosVacaciones> generatedRequest = new ArrayList<>();
            if(!diasSolicitados.isEmpty()) {
                /*Compruebo que no se pidan días a pasado y a futuro en la misma solicitud*/
                if (diasSolicitados.get(0).before(new java.util.Date()) || diasSolicitados.get(0).equals(new java.util.Date())){
                    for (Date fecha : diasSolicitados.subList( 1, diasSolicitados.size() )) {
                        if (fecha.after(new java.util.Date()) ) {
                            log.error("[{}] You can't request past and future days at once. Throwing {}",
                                    userLoggedIn, IntranetException.class.getSimpleName());
                            throw new IntranetException(ErroresEnum.CAN_NOT_REQUEST_PAST_AND_PRESENT_DAYS_AT_ONCE);
                        }
                    }
                }


                List<PrProyectos> proyectsEmployeeList = equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(idCiaEmpleado, new Date(System.currentTimeMillis()));

                validateDatesRequested(diasSolicitados, empleadoSolicitante, calendariosVacaciones, userLoggedIn);
                generatedRequest = generateVacationPeriod(diasSolicitados,
                        empleadoSolicitante, calendariosVacaciones,proyectsEmployeeList, userLoggedIn, userUidCia);

                /* Updating pending vacation days of the employee */
                VcSolicitudesVacaciones vcSolicitudesVacaciones;
                vcSolicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(generatedRequest.get(0).getIdSolicitudVacaciones());

                empleadosService.updateVacationDaysEmployee(
                        idCiaEmpleado,
                        Optional.ofNullable(vcSolicitudesVacaciones.getDiasPasadoConsumidos()).orElse(0),
                        Optional.ofNullable(vcSolicitudesVacaciones.getDiasPresenteConsumidos()).orElse(0),
                        Optional.ofNullable(vcSolicitudesVacaciones.getDiasSobreEsfuerzoConsumidos()).orElse(0),
                        userUidCia);

                /* Save projects of employee */
                saveSolicitudProjecto(vcSolicitudesVacaciones.getIdSolicitudVacaciones(),proyectsEmployeeList);

                /* Repeat operations for every vacation requests generated*/
                for (VcPeriodosVacaciones vacationPeriod : generatedRequest) {

                    /* Save requested days */
                    periodosVacacionesRepository.saveAndFlush(vacationPeriod);

                    /* Sending mails to validators */

                    VcSolicitudesVacaciones solicitudVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(vacationPeriod.getIdSolicitudVacaciones());
                    vacationPeriodMailSender(solicitudVacaciones, MAIL_OPTION_SAVE, userUidCia);

                }
            }
            return generatedRequest;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Cancela una solicitud de vacaciones dada por su idPeriodoVacaciones
     * @param idSolicitudVacaciones identificador único de la solicitud de vacaciones
     * @param userUidCia idCia del usuario que cancela las vacaciones
     * @return VcPeriodosVacaciones objeto solicitud de vacaciones borrado
     * @throws IntranetException: Fallo de las validaciones
     * @throws MessagingException: Error al enviar correos NULL_ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    public VcSolicitudesVacaciones cancelVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException {
        String userLoggedIn = userUidCia == 0 ?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
                SecurityUtils.getCurrentUserLogin();


        log.info("[{}] Canceling vacation request with id: {}",
                userLoggedIn, idSolicitudVacaciones);

        try {
            VcSolicitudesVacaciones cancelledVacationRequest;

            /* Validations */
            if (idSolicitudVacaciones == null) {
                log.error("[{}] Id vacation request must not be null. Throwing {}",
                        userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NULL_ID);
            }

            Optional<VcSolicitudesVacaciones> response = solicitudesVacacionesRepository.findById(idSolicitudVacaciones);

            if (!response.isPresent()) {
                log.error("[{}] Vacation request with id: {} not found. Throwing {}",
                        userLoggedIn, idSolicitudVacaciones, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NULL_ID);
            } else {
                cancelledVacationRequest = response.get();
                validateCancelVacationRequest(cancelledVacationRequest, userUidCia);
            }

            /* Updating vacation state to cancel */
            empleadosService.updateVacationDaysEmployee(
                    cancelledVacationRequest.getIdCiaEmpleado(),
                    -Optional.ofNullable(cancelledVacationRequest.getDiasPasadoConsumidos()).orElse(0),
                    -Optional.ofNullable(cancelledVacationRequest.getDiasPresenteConsumidos()).orElse(0),
                    -Optional.ofNullable(cancelledVacationRequest.getDiasSobreEsfuerzoConsumidos()).orElse(0),
                    userUidCia);

            solicitudesVacacionesRepository.updateEstadoVacaciones(
                    idSolicitudVacaciones,
                    EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones(),
                    userUidCia,
                    userUidCia != 0 ? EstadoVacacionesEnum.CANCELADA.getDescripcion() : "Cancelada por FUTURE SPACE");


            /*Comprobación inicial a tabla ias horas, posteriormente a ias proyecto y finalmente a ias periodo*/

            List<VcPeriodosVacaciones> periodoVacacionesSolicitadoValidadoRRHHList = periodosVacacionesRepository.findByIdSolicitudVacacionesEntityList(idSolicitudVacaciones);

            //VcPeriodosVacaciones periodoVacacionesSolicitadoValidadoRRHH = periodosVacacionesRepository.findByIdSolicitudVacacionesEntity(idSolicitudVacaciones);
            //VcSolicitudesVacaciones solicitudVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(idSolicitudVacaciones);

            for(int i = 0; i<periodoVacacionesSolicitadoValidadoRRHHList.size(); i++){
                VcSolicitudesVacaciones solicitudVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(idSolicitudVacaciones);
                //Si se encuentra validada se procede al borrado de las imputaciones
                if (solicitudVacaciones.getIdEstadoVacaciones() == 16) {

                    Date fechaInicio = periodoVacacionesSolicitadoValidadoRRHHList.get(i).getFechaInicio();
                    Date fechaFin = periodoVacacionesSolicitadoValidadoRRHHList.get(i).getFechaFin();

                    Integer idPeriodoImputacion = periodoImputacionesRepository.getIdPeriodoImputacion(periodoVacacionesSolicitadoValidadoRRHHList.get(i).getIdCiaEmpleado(),
                            fechaInicio, fechaFin, HOLIDAYS);
                    Integer idImputacionProyecto = imputacionesProyectosRepository.getIdImputacionProyecto(idPeriodoImputacion,
                            0, 1, 3);

                    //Borrado de filas en IAs de la solicitud de vacaciones rechazada
                    imputacionesHorasRepository.deleteIaImputacionHorasByIdImputacionProyecto(idImputacionProyecto);
                    imputacionesProyectosRepository.deleteIaImputacionProyectoByIdImputacionProyecto(idImputacionProyecto);
                    periodoImputacionesRepository.deleteById(idPeriodoImputacion);
                }
            }

                /* Sending mails only if the user is not FUTURE SPACE */
                if (userUidCia != 0) {
                    vacationPeriodMailSender(cancelledVacationRequest, MAIL_OPTION_CANCEL, userUidCia);
                }
                return cancelledVacationRequest;
            }catch(Exception e){
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
                throw e;
            }
        }


    /**
     * Actualiza el estado de una solicitud de vacaciones a disfrutada
     * @param idPeriodoVacaciones id de la solicitud de vacaciones a actualizar
     * @param userUidCia idCia del usuario que realiza la operacion
     */
    @Override
    public void enjoyVacationPeriod(Integer idPeriodoVacaciones, Integer userUidCia) throws IntranetException {
        String userLoggedIn = userUidCia == 0?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
                SecurityUtils.getCurrentUserLogin();

        log.info("[{}] Updating state of vacation request with id {} to [{}]",
                userLoggedIn, idPeriodoVacaciones, EstadoVacacionesEnum.DISFRUTADA);

        try {
            VcPeriodosVacaciones enjoyedvacationPeriod;

            /* Validations */
            if(idPeriodoVacaciones == null){
                log.error("[{}] Id vacation request must not be null. Throwing {}",
                        userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NULL_ID);
            }

            Optional<VcPeriodosVacaciones> response = periodosVacacionesRepository.findById(idPeriodoVacaciones);

            if(!response.isPresent()){
                log.error("[{}] Vacation request with id: {} not found. Throwing {}",
                        userLoggedIn, idPeriodoVacaciones, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NULL_ID);
            }
            else{
                enjoyedvacationPeriod = response.get();
                VcSolicitudesVacaciones vcSolicitudesVacaciones;
                vcSolicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(enjoyedvacationPeriod.getIdSolicitudVacaciones());

                if(!vcSolicitudesVacaciones.getIdEstadoVacaciones().equals(EstadoVacacionesEnum.VALIDADA.getIdEstadoVacaciones())){
                    log.error("[{}] Only vacation request with \"Validated\" can be enjoyed: Current state [{}]. Throwing {}",
                            userLoggedIn, vcSolicitudesVacaciones.getEstadoVacaciones().getEstado(), IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.INVALID_VACATION_STATE);
                }

            }


        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Gestor de envio de correos de vacaciones, dependiendo de la operacion envia un tipo de correo u otro
     * @param solicitudVacaciones solicitud de vacaciones a notificar
     * @param tipoOperacion tipo de correo a enviar, puede ser de cancelacion, guardado, recordatorio o validacion
     * @param userUidCia idCia del usuario que va a enviar los correos
     * @throws IntranetException Si no se pudo obtener el empleado que realizo la solicitud o los proyectos en los que se encuentra
     * @throws MessagingException Si no se pudo enviar los correos
     */
    public void vacationPeriodMailSender(VcSolicitudesVacaciones solicitudVacaciones, String tipoOperacion, Integer userUidCia) throws IntranetException, MessagingException {
        String userLoggedIn = userUidCia == 0 ?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
                SecurityUtils.getCurrentUserLogin();

        EmEmpleados empleadoSolicitante = empleadosService.findEmpleadoByIdCia(solicitudVacaciones.getIdCiaEmpleado());
        List<PrProyectos> proyectosEmpleadoList;

        log.info("[{}] Sending vacation mails for operation: \"{}\"; idVacationRequest: {}",
                userLoggedIn, tipoOperacion, solicitudVacaciones.getIdSolicitudVacaciones());

        try {
            /* Enviar correo de REALIZACION de solicitud */
            if (tipoOperacion.equals(MAIL_OPTION_SAVE)) {
                proyectosEmpleadoList = equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(
                        solicitudVacaciones.getIdCiaEmpleado(),
                        new Date(System.currentTimeMillis()));

                sendMailSaveVacationRequest(solicitudVacaciones, empleadoSolicitante, proyectosEmpleadoList);
            }

            /* Enviar correo de CANCELACION de solicitud */
            if (tipoOperacion.equals(MAIL_OPTION_CANCEL)) {
                proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(
                        solicitudVacaciones.getIdSolicitudVacaciones());
                sendMailCancelVacationRequest(solicitudVacaciones, empleadoSolicitante, proyectosEmpleadoList);
            }

            /* Enviar correo de RECORDATORIO*/
            if (tipoOperacion.equals(MAIL_OPTION_REMINDER)) {
                List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());
                VcPeriodosVacaciones periodoVacaciones =  periodosVacaciones.get(0);

                int idCiaEmpleado = solicitudVacaciones.getIdCiaEmpleado();
                EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);

                boolean urgente = 1 >= calendarioService.getWorkdaysBetweenDates(
                        Date.valueOf(LocalDate.now()),
                        periodoVacaciones.getFechaInicio(),
                        empleado.getIdOficina()).size();

                proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(
                        solicitudVacaciones.getIdSolicitudVacaciones());
                sendMailReminderVacationPeriod(solicitudVacaciones, urgente, proyectosEmpleadoList);
            }

            /* Enviar correo de VALIDACION*/
            if (tipoOperacion.equals(MAIL_OPTION_VALIDATION)) {
                //Correo de validación de solicitud
                if(solicitudVacaciones.getIdEstadoVacaciones().equals(16) || solicitudVacaciones.getIdEstadoVacaciones().equals(18)){
                    proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(
                            solicitudVacaciones.getIdSolicitudVacaciones());
                    sendMailValidateOrRejectVacationPeriodRRHH(solicitudVacaciones,empleadoSolicitante,proyectosEmpleadoList, true);
                }
                //Correo de rechazo de solicitud
                if(solicitudVacaciones.getIdEstadoVacaciones().equals(15)){
                    proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(
                            solicitudVacaciones.getIdSolicitudVacaciones());
                    sendMailValidateOrRejectVacationPeriodRRHH(solicitudVacaciones,empleadoSolicitante,proyectosEmpleadoList, false);
                }
            }
        }
        catch (MessagingException e){
            log.error("[{}] Unexpected error occurred during vacation mail sending", userLoggedIn);
            throw e;
        }
    }

    /**
     * Envia correos correspondientes al recordatorio de validacion de vacaciones
     * @param solicitudVacaciones Solicitud de vacaciones que se debe recordar validar
     * @param urgente Indica si el contenido del correo recordatorio es urgente
     * @param proyectosEmpleadoList lista de proyectos en los que se encuentra el empleado
     */
    private void sendMailReminderVacationPeriod(VcSolicitudesVacaciones solicitudVacaciones, boolean urgente, List<PrProyectos> proyectosEmpleadoList) throws MessagingException {
        List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());
        VcPeriodosVacaciones primerPeriodoVaccoines = periodosVacaciones.get(0);

        String usserLoggedin = SecurityUtils.getCurrentUserLogin();
        LocalDate fechaInicio = primerPeriodoVaccoines.getFechaInicio().toLocalDate();
        LocalDate fechaFin = primerPeriodoVaccoines.getFechaFin().toLocalDate();

        int idCiaEmpleado = solicitudVacaciones.getIdCiaEmpleado();
        EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);

        String emailManager = empleado.getManager().getEmail();
        String emailPL;
        String fechaInicioFormated = fechaInicio.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
        String fechaFinFormated = fechaFin.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));


        String cuerpo;
        String nombreCompletoEmpleado = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String nombreCompletoIdCiaEmpleado = empleado.getIdCiaEmpleado() + " - " + empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String proyectoIdNombre;
        String asuntoUrgente = urgente? MailConstants.URGENT_VACATION_VALIDATION_MAIL_SUBJET: "";
        String cuerpoUrgente = urgente? MailConstants.URGENT_VACATION_VALIDATION_MAIL_BODY: "";

        VcSolicitudesVacaciones vcSolicitudesVacaciones;
        vcSolicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());


        switch (vcSolicitudesVacaciones.getIdEstadoVacaciones()){
            case ID_PENDIENTE_PL:
                for (PrProyectos proyectoAux : proyectosEmpleadoList) {

                    proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                    emailPL = proyectoAux.getResponsableTecnico().getEmail();
                    cuerpo = cuerpoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_PL_BODY,
                            nombreCompletoEmpleado, proyectoIdNombre, fechaInicioFormated, fechaFinFormated);


                    try {
                        mailService.recordatorioValidacion(usserLoggedin, emailPL, cuerpo);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                break;

            case ID_PENDIENTE_MANAGER:


                cuerpo = cuerpoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_MANAGER_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated);

                try {
                    mailService.recordatorioValidacion(usserLoggedin, emailManager, cuerpo);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                break;

            case ID_PENDIENTE_RRHH:

                cuerpo = cuerpoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated);

                try {
                    mailService.recordatorioValidacion(usserLoggedin, env.getProperty(ENV_MAIL_RRHH), cuerpo);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                break;

            case ID_DISFRUTADA_PENDIENTE_RRHH:

                cuerpo = String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated);

                try {
                    mailService.recordatorioValidacion(usserLoggedin, env.getProperty(ENV_MAIL_RRHH), cuerpo);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                break;
            default: break;

        }

    }

    /**
     * Envia correos correspondientes de cancelacion de vacaciones
     * @param solicitudVacaciones solicitud de vacaciones cancelada
     * @param empleado empleado que cancelo la solicitud
     * @param proyectosEmpleadoList lista de proyectos en los que se encuentra el empleado
     * @throws MessagingException Si falla el envio de correos
     */
    private void sendMailCancelVacationRequest(VcSolicitudesVacaciones solicitudVacaciones, EmEmpleados empleado, List<PrProyectos> proyectosEmpleadoList) throws MessagingException, IntranetException {
        VcSolicitudesVacaciones vcSolicitudesVacaciones;
        vcSolicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());
        List <VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(vcSolicitudesVacaciones.getIdSolicitudVacaciones());
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        List<String> periodos = new ArrayList<>();
        String periodo;

        for( VcPeriodosVacaciones per: periodosVacaciones){

            LocalDate fechaInicio = per.getFechaInicio().toLocalDate();
            LocalDate fechaFin = per.getFechaFin().toLocalDate();

            String fechaInicioFormated = fechaInicio.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
            String fechaFinFormated = fechaFin.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));

            if(fechaInicio.equals(fechaFin)){
                periodo = fechaInicioFormated;
            }else{
                periodo = fechaInicioFormated + " - " + fechaFinFormated;
            }
            periodos.add(periodo);
        }

        CtEstadosVacaciones estadoSolicitud = vcSolicitudesVacaciones.getEstadoVacaciones();

        String emailManager = empleado.getManager().getEmail();
        String emailPL;
        String emailEmpleado = empleado.getEmail();

        String asunto;
        String cuerpo;
        String nombreCompletoEmpleado = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String nombreCompletoIdCiaEmpleado = empleado.getIdCiaEmpleado() + " - " + empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String proyectoIdNombre;

        // Si la solicitud a cancelar esta PENDIENTE de VALIDACION PL/RT
        if(estadoSolicitud.getIdEstadoVacaciones().equals(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones())){
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {


                //Email nuevo: Solicitud a cancelar pendiente de validacion PL

                proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                emailPL = proyectoAux.getResponsableTecnico().getEmail();
                cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_PL_BODY,
                        nombreCompletoEmpleado, proyectoIdNombre, periodos) +
                        MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;

                try {
                    mailService.cancelaVacaciones(userLoggedIn,emailPL,cuerpo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        // Si la solicitud a cancelar esta PENDIENTE de VALIDACION MANAGER
        if(estadoSolicitud.getIdEstadoVacaciones().equals(EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones())){
            //Email nuevo
            cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_MANAGER_BODY,
                    nombreCompletoEmpleado, periodos) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            try {
                mailService.cancelaVacaciones(userLoggedIn, emailManager,cuerpo);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        // Si la solicitud a cancelar esta PENDIENTE de VALIDACION RRHH o esta VALIDADA
        if(estadoSolicitud.getIdEstadoVacaciones().equals(PENDIENTE_RRHH.getIdEstadoVacaciones()) ||
                estadoSolicitud.getIdEstadoVacaciones().equals(EstadoVacacionesEnum.VALIDADA.getIdEstadoVacaciones())){

            //Aviso a RRHH
            cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_RRHH_BODY,
                    nombreCompletoEmpleado, periodos) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            try {
                mailService.cancelaVacaciones(userLoggedIn,env.getProperty(ENV_MAIL_RRHH),cuerpo);
            } catch (Exception e) {
                e.printStackTrace();
            }

            //Aviso a Manager
            cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_MANAGER_BODY,
                    nombreCompletoEmpleado, periodos) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            try {
                mailService.cancelaVacaciones(userLoggedIn,emailManager,cuerpo);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        //Email nuevo - Confirmación al empleado de cancelación de solicitud de vacaciones

        cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_EMPLOYEE_BODY,
                periodos) +
                MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
        try {
            mailService.cancelaVacaciones(userLoggedIn,empleado.getEmail(), cuerpo);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Envia correos correspondientes de solicitud de vacaciones
     * @param solicitudVacaciones solicitud de vacaciones creada
     * @param empleado empleado que ha solicitado las vacaciones
     * @param proyectosEmpleadoList proyectos en los que se encuentra el empleado
     * @throws MessagingException Si falla el envio de correso
     */
    private void sendMailSaveVacationRequest(VcSolicitudesVacaciones solicitudVacaciones, EmEmpleados empleado, List<PrProyectos> proyectosEmpleadoList) throws MessagingException {
        List <VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());
        VcPeriodosVacaciones primerPeriodo = periodosVacaciones.get(0);
        String userLoggedIn =  SecurityUtils.getCurrentUserLogin();
        List<String> periodos = new ArrayList<>();
        String periodo;

        for( VcPeriodosVacaciones per: periodosVacaciones){

            LocalDate fechaInicio = per.getFechaInicio().toLocalDate();
            LocalDate fechaFin = per.getFechaFin().toLocalDate();

            String fechaInicioFormated = fechaInicio.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
            String fechaFinFormated = fechaFin.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));

            if(fechaInicio.equals(fechaFin)){
                periodo = fechaInicioFormated;
            }else{
                periodo = fechaInicioFormated + " - " + fechaFinFormated;
            }
            periodos.add(periodo);
        }


        LocalDate fechaInicio = primerPeriodo.getFechaInicio().toLocalDate();
        int diasEntreInicioActual = (int) DAYS.between(LocalDate.now(), fechaInicio);

        String emailManager = empleado.getManager().getEmail();
        String emailPL;
        String emailEmpleado = empleado.getEmail();

        String asunto;
        String cuerpo;
        String nombreCompletoEmpleado = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String nombreCompletoIdCiaEmpleado = empleado.getIdCiaEmpleado() + " - " + empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String proyectoIdNombre;


        if(diasEntreInicioActual <= 0){             // Dia solicitado MENOR o IGUAL a fecha actual

            // Correito a RRHH para que valide
            cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_RRHH_BODY,
                    nombreCompletoEmpleado, periodos) +
                    MailConstants.NOT_INFORMATIVE_VACATION_REQUEST_MAIL;
            try {
                mailService.solicitudVacaciones(userLoggedIn, env.getProperty(ENV_MAIL_RRHH), cuerpo);
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Correito informativo al manager para que sepa lo que ha hecho el empleado
            cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_MANAGER_BODY,
                    nombreCompletoEmpleado, periodos) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            try {
                mailService.solicitudVacaciones(userLoggedIn, emailManager, cuerpo);
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
        else{                                       // Dia solicitado MAYOR a fecha actual
            if(proyectosEmpleadoList.isEmpty()) {    // El empleado solicitante NO esta en ningun proyecto

                cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_MANAGER_BODY,
                        nombreCompletoEmpleado, periodos) +
                        MailConstants.NOT_INFORMATIVE_VACATION_REQUEST_MAIL;

                try {
                    mailService.solicitudVacaciones(userLoggedIn, emailManager, cuerpo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            else{                               // El empleado solicitante SI esta en algun proyecto
                for (PrProyectos proyectoAux : proyectosEmpleadoList) {

                    proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                    emailPL = proyectoAux.getResponsableTecnico().getEmail();

                    cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_PL_BODY,
                            nombreCompletoEmpleado, proyectoIdNombre, periodos) +
                            MailConstants.NOT_INFORMATIVE_VACATION_REQUEST_MAIL;

                    try {
                        mailService.solicitudVacaciones(userLoggedIn, emailPL, cuerpo);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        // Por ultimo enviamos mail al empleado solicitante
        asunto = String.format(MailConstants.SAVE_VACATION_REQUEST_EMPLOYEE_SUBJECT, nombreCompletoEmpleado);
        cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_EMPLOYEE_BODY,
                periodos) +
                MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;

        try {
            mailService.solicitudVacaciones(userLoggedIn, emailEmpleado, cuerpo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * Guarda un registro de SolicitudesVacacionesProyecto en BD por cada proyecto en la lista de idProjectsEmployee
     * Estos registros facilitan la búsqueda del PL actual en el proyecto para validar la solicitud de vacaciones
     * @param idSolicitud el id de la solicitud a la que se quieren asociar los proyectos
     * @param projectsEmployee lista de de proyectos asociados al empleado que ha solicitado las vacaciones
     */
    private void saveSolicitudProjecto(Integer idSolicitud, List<PrProyectos> projectsEmployee){

        Integer userIdCia = SecurityUtils.getCurrentUserUidCia();

        for(PrProyectos proyecto : projectsEmployee){

            VcSolicitudesVacacionesProyecto solicitudVacacionesProyecto = new VcSolicitudesVacacionesProyecto();
            solicitudVacacionesProyecto.setIdSolicitudVacaciones(idSolicitud);
            solicitudVacacionesProyecto.setIdProyecto(proyecto.getIdProyecto());
            solicitudVacacionesProyecto.setIdEstadoVacaciones(PENDIENTE_PL.getIdEstadoVacaciones());
            solicitudVacacionesProyecto.setIdCiaUsuarioAlta(userIdCia);

            solicitudesVacacionesProyectoRepository.save(solicitudVacacionesProyecto);
        }
    }

    /**
     * Metodo que genera una lista de solicitudes vacaciones a partir de lo dias solicitados.
     * Se tiene en cuenta la fecha de caducidad, los datos del calendario asociado al empleado
     * @param diasSolicitados List<Date> lista de fechas solicitadas
     * @param empleadoSolicitante Empleado al cual le corresponden las vacaciones
     * @param calendariosVacaciones CaCalendariosVacaciones correspondiente a los datos de vacaciones del calendario
     * @param proyectosEmpleadoList List<PrProyectos> lista de proyectos en los que el empleado se encuentra actualmente
     * @param userLoggedIn Nombre de usuario de quien invoca el método
     * @param userUidCia IdCia del usuario que invoca el método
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
        int diasPasadoEmpleado =  Optional.ofNullable(empleadoSolicitante.getDiasVacacionesPasado()).orElse(0);
        int diasSobreEsfuerzoEmpleado = Optional.ofNullable(empleadoSolicitante.getDiasSobreesfuerzo()).orElse(0);
        int contadorPresente = 0;
        int contadorPasado = 0;
        int contadorSobreEsfuerzo =0;

        for (int i=0; i<diasSolicitados.size(); i++) {
            if(i==0){
                fechasSolicitud = new ArrayList<>();
                fechasSolicitud.add(diasSolicitados.get(i));
            }
            else{
                fechaPuntero = diasSolicitados.get(i);
                isDateConsecutive = DAYS.between(diasSolicitados.get(i-1).toLocalDate(), fechaPuntero.toLocalDate()) <= 1;
                isPrevDateToday = LocalDate.now().isEqual(diasSolicitados.get(i-1).toLocalDate());

                if(!isDateConsecutive || isPrevDateToday){
                    fechasSolicitudes.add(fechasSolicitud);
                    fechasSolicitud = new ArrayList<>();
                }
                fechasSolicitud.add(fechaPuntero);
            }
        }
        fechasSolicitudes.add(fechasSolicitud);

        log.debug("[{}] Generating {} vacation request for dates {}",
                userLoggedIn, fechasSolicitudes.size(), diasSolicitados.stream().map(Date::toLocalDate).collect(Collectors.toList()));

        // Generamos tantas solicitudes como divisiones de fechas se hayan hecho anteriormente
        int i = 0;

        for (List<Date> fechasList : fechasSolicitudes) {
            log.debug("[{}] Dates corresponding to the vacation request {}",
                    userLoggedIn, fechasList.stream().map(Date::toLocalDate).collect(Collectors.toList()));

            Optional<Triple<Integer,Integer,Integer>> contadoresDias = calculateVacationCounters(
                    fechasList, calendariosVacaciones.getFechaCaducidad(), diasPresenteEmpleado,
                    diasPasadoEmpleado,diasSobreEsfuerzoEmpleado, !empleadoSolicitante.isVacacionesPasadoNoCaducan());

            if(!contadoresDias.isPresent()){
                log.error("[{}] Consumed days and requested days do not match. Throwing {}",
                        userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.VACATION_DAYS_DATES_MISMATCH);
            }

            // Establecemos parámetros y guardamos en la lista
            VcPeriodosVacaciones periodosVacaciones = new VcPeriodosVacaciones();

            periodosVacaciones.setFechaInicio(fechasList.get(0));
            periodosVacaciones.setFechaFin(fechasList.get(fechasList.size()-1));
            periodosVacaciones.setIdCiaEmpleado(empleadoSolicitante.getIdCiaEmpleado());
            periodosVacaciones.setIdCiaUsuarioAlta(userUidCia);
            periodosVacaciones.setFechaAlta(new Date(System.currentTimeMillis()));


            result.add(periodosVacaciones);

            contadorPresente = diasPresenteEmpleado - contadoresDias.get().getLeft();
            contadorPasado = diasPasadoEmpleado - contadoresDias.get().getMiddle();
            contadorSobreEsfuerzo = diasSobreEsfuerzoEmpleado - contadoresDias.get().getRight();

            //Ejecuto esta parte del código sólo en la última iteración del bucle
            if(++i == fechasSolicitudes.size()){

                VcSolicitudesVacaciones solicitudVacaciones = new VcSolicitudesVacaciones();

                solicitudVacaciones.setIdEstadoVacaciones(
                        calculateVacationPeriodState(periodosVacaciones.getFechaFin(), periodosVacaciones.getIdCiaEmpleado(), !proyectosEmpleadoList.isEmpty())
                                .getIdEstadoVacaciones());


                solicitudVacaciones.setIdCiaEmpleado(empleadoSolicitante.getIdCiaEmpleado());
                solicitudVacaciones.setIdCiaUsuarioAlta(userUidCia);
                solicitudVacaciones.setIdEstadoVacaciones(PENDIENTE_PL.getIdEstadoVacaciones());
                solicitudVacaciones.setDiasPresenteConsumidos(contadorPresente);
                solicitudVacaciones.setDiasPasadoConsumidos(contadorPasado);
                solicitudVacaciones.setDiasSobreEsfuerzoConsumidos(contadorSobreEsfuerzo);


                //Guardo la solicitud en base de datos para que se genere su ID y después lo recupero
                VcSolicitudesVacaciones solicitudVacacionesAux = solicitudesVacacionesRepository.save(solicitudVacaciones);
                solicitudesVacacionesRepository.flush();
                int idSolicitud = solicitudVacacionesAux.getIdSolicitudVacaciones();

                //Añado el idSolicitud a los períodos de vacaciones guardados anteriormente
                for (VcPeriodosVacaciones periodo : result){
                    periodo.setIdSolicitudVacaciones(idSolicitud);
                }

            }

        }


        return result;
    }

    //////////////////////////////////////////////// Validaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    public List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesVacacionesPendienteValidarPL(Integer userUidCia){

        String userLoggedIn =  SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        List<ValidacionesVacacionesGroupByEmpleadoDTO> validacionesAgrupadasPorEmpleado = new ArrayList<>();

        ValidacionesVacacionesGroupByEmpleadoDTO vacacionesPorEmpleadoDTOAux;

        List<VcSolicitudesVacaciones> solicitudesVacaciones = solicitudesVacacionesRepository.
                findSolicitudPendienteDeValidarPorPLByIdCiaEmpleado(empleadoLogged.getIdCiaEmpleado());
        if (solicitudesVacaciones.isEmpty()){
            log.info("[{}] - PL has not vacations pending of validation", userLoggedIn);
            return new ArrayList<>();
        }

        List<VcPeriodosVacaciones> periodosVacacionesList;
        ValidacionesVacacionesDTO validacionesVacacionesDTO;
        for(VcSolicitudesVacaciones solicitud : solicitudesVacaciones){

            validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
            periodosVacacionesList = periodosVacacionesRepository.findByIdSolicitudVacacionesAndPendienteValidarPL(solicitud.getIdSolicitudVacaciones());

            // Encontrar los proyectos en los que influye esta solicitud y evaluar si hay conflicto con otras solicitudes
            List<PrProyectos> proyectosList = proyectoRepository.findByIdSolicitudVacaciones(solicitud.getIdSolicitudVacaciones());

            validacionesVacacionesDTO.setSolicitudesVacaciones(solicitud);
            validacionesVacacionesDTO.setPeriodosVacaciones(periodosVacacionesList);

            //Se busca si el empleado ya está añadido al DTO y si no es asi, se añade.
            vacacionesPorEmpleadoDTOAux = validacionesAgrupadasPorEmpleado.stream().filter(
                    dto -> dto.getEmpleado().getIdCiaEmpleado().equals(solicitud.getIdCiaEmpleado()))
                    .findAny().orElse(null);
            if(vacacionesPorEmpleadoDTOAux==null){
                vacacionesPorEmpleadoDTOAux = new ValidacionesVacacionesGroupByEmpleadoDTO();
                vacacionesPorEmpleadoDTOAux.setEmpleado(solicitud.getEmpleado());
                vacacionesPorEmpleadoDTOAux.setValidacionesVacacionesDTOList(new ArrayList<>());
                validacionesAgrupadasPorEmpleado.add(vacacionesPorEmpleadoDTOAux);
            }
            //Se añade la solicitud en la lista asociada al empleado correspondiente
            vacacionesPorEmpleadoDTOAux.getValidacionesVacacionesDTOList().add(validacionesVacacionesDTO);
        }
        log.info("[{}] - RT vacations pending of validation obtained successfully, {} requests found",
                userLoggedIn, solicitudesVacaciones.size());

        return validacionesAgrupadasPorEmpleado;
    }

    /**
     * Método para obtener los dias de vacaciones solicitados de otros empleados de los equipos de trabajo
     * @return lista con los empleados y sus vacaciones que forman parte del equipo de trabajo del PL/validador
     */
    public List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesTeamWork(){
        String userLoggedIn =  SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        List<ValidacionesVacacionesGroupByEmpleadoDTO> validacionesAgrupadasPorEmpleado = new ArrayList<>();

        ValidacionesVacacionesGroupByEmpleadoDTO vacacionesPorEmpleadoDTOAux;

        List<VcSolicitudesVacaciones> solicitudesVacaciones = solicitudesVacacionesRepository.
                findSolicitudesByIdCiaRT(empleadoLogged.getIdCiaEmpleado());
        if (solicitudesVacaciones.isEmpty()){
            log.info("[{}] - Team work of PL has no pending or validated vacation request available", userLoggedIn);
            return new ArrayList<>();
        }

        List<VcPeriodosVacaciones> periodosVacacionesList;
        ValidacionesVacacionesDTO validacionesVacacionesDTO;
        for(VcSolicitudesVacaciones solicitud : solicitudesVacaciones){

            validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
            periodosVacacionesList = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitud.getIdSolicitudVacaciones());

            validacionesVacacionesDTO.setSolicitudesVacaciones(solicitud);
            validacionesVacacionesDTO.setPeriodosVacaciones(periodosVacacionesList);

            //Se busca si el empleado ya está añadido al DTO y si no es asi, se añade.
            vacacionesPorEmpleadoDTOAux = validacionesAgrupadasPorEmpleado.stream().filter(
                    dto -> dto.getEmpleado().getIdCiaEmpleado().equals(solicitud.getIdCiaEmpleado()))
                    .findAny().orElse(null);
            if(vacacionesPorEmpleadoDTOAux==null){
                vacacionesPorEmpleadoDTOAux = new ValidacionesVacacionesGroupByEmpleadoDTO();
                vacacionesPorEmpleadoDTOAux.setEmpleado(solicitud.getEmpleado());
                vacacionesPorEmpleadoDTOAux.setValidacionesVacacionesDTOList(new ArrayList<>());
                validacionesAgrupadasPorEmpleado.add(vacacionesPorEmpleadoDTOAux);
            }
            //Se añade la solicitud en la lista asociada al empleado correspondiente
            vacacionesPorEmpleadoDTOAux.getValidacionesVacacionesDTOList().add(validacionesVacacionesDTO);
        }
        log.info("[{}] - TeamWork vacations obtained successfully",userLoggedIn);

        return validacionesAgrupadasPorEmpleado;
    }

    /**
     * Método para revisar las solicitudes de vacaciones que pueden tener conflicto con la solicitud indicada
     * @param idSolicitud la solicitud que se quiere revisar
     * @return una lista de los conflictos detectados con otras solicitudes
     */
    @Override
    public List<ValidacionesVacacionesConflictoDTO> findConflictos(@NotNull Integer idSolicitud) {
        String userLoggedIn =  SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        log.info("[{}] - Beginning of the vacation overlap detection process for the request {}",
                userLoggedIn,idSolicitud);
        List<ValidacionesVacacionesConflictoDTO> validacionesVacacionesConflictoDTOList = new ArrayList<>();
        List<VcPeriodosVacaciones> periodosUsuario = periodosVacacionesRepository.findByIdSolicitudVacaciones(idSolicitud);
        List<Integer> proyectosListForRt = proyectoRepository.findIdProyectosWhereEmployeeIsRTOrValidator(
                empleadoLogged.getIdCiaEmpleado());
        List<VcSolicitudesVacaciones> solicitudesARevisar = solicitudesVacacionesRepository.
                findSolicitudesWithSameProjects(idSolicitud,proyectosListForRt);

        if (solicitudesARevisar.isEmpty()){
            log.info("[{}] - There is not holidays request than can has overlap with request {}",
                    userLoggedIn,idSolicitud);
            return new ArrayList<>();
        }

        for (VcSolicitudesVacaciones solicitudARevisar : solicitudesARevisar){
            log.info("[{}] - Start review between request {} and request {}",
                    userLoggedIn,idSolicitud, solicitudARevisar.getIdSolicitudVacaciones());

            for (VcPeriodosVacaciones periodoUsuario : periodosUsuario){
                //Se comprueban si los periodos de la solicitud del usuario coincide con alguno de los demás
                List<VcPeriodosVacaciones> periodosCoincidentes = periodosVacacionesRepository.
                        findPeriodosByDateRangeAndIdSolicitud(solicitudARevisar.getIdSolicitudVacaciones(),
                                periodoUsuario.getFechaInicio(),periodoUsuario.getFechaFin());
                if (!periodosCoincidentes.isEmpty()){
                    log.info("[{}] - Overlap detected between request {} and request {}",
                            userLoggedIn,idSolicitud, solicitudARevisar.getIdSolicitudVacaciones());
                    //Se construye el DTO con la información del solape
                    ValidacionesVacacionesConflictoDTO vacacionesConflictoDTO = new ValidacionesVacacionesConflictoDTO();
                    vacacionesConflictoDTO.setEmpleado(solicitudARevisar.getEmpleado());
                    vacacionesConflictoDTO.setIdSolicitudVacaciones(solicitudARevisar.getIdSolicitudVacaciones());
                    vacacionesConflictoDTO.setEstadoVacaciones(solicitudARevisar.getEstadoVacaciones());

                    List<Integer> proyectosConConflicto = solicitudesVacacionesProyectoRepository.
                            findIdProyectosComunEntre2Solicitudes(idSolicitud,solicitudARevisar.getIdSolicitudVacaciones());
                    proyectosConConflicto.retainAll(proyectosListForRt);

                    vacacionesConflictoDTO.setIdProyectos(proyectosConConflicto);
                    vacacionesConflictoDTO.setPeriodosVacaciones(periodosVacacionesRepository.
                            findByIdSolicitudVacaciones(solicitudARevisar.getIdSolicitudVacaciones()));
                    validacionesVacacionesConflictoDTOList.add(vacacionesConflictoDTO);
                    break;
                }
            }
        }
        log.info("[{}] - Review finished, sending overlaps detected for request {}", userLoggedIn,idSolicitud);

        return validacionesVacacionesConflictoDTOList;
    }

    /**
     * Método que devuelve una lista de DTOs con el objeto solicitudes de vacaciones pendientes de validar por el PL y el Manager
     * y sus respectivos periodos de vacaciones
     * @return List<ValidacionesVacacionesDTO> lista de DTOs con el objeto solicitudes de vacaciones pendientes de
     * validar por el PL y el Manager y sus respectivos periodos de vacaciones
     */
    @Override
    public  List<ValidacionesVacacionesDTO> getSolicitudesVacacionesPendienteValidarPLManager(){

        String userLoggedIn =  SecurityUtils.getCurrentUserLogin();

        try {
                List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.getSolicitudesVacacionesPendienteValidarPLManager();

            return getValidacionesVacacionesDTOS(periodosVacaciones);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método que devuelve una lista de DTOs con el objeto solicitudes de vacaciones pendientes de validar por RRHH
     * y sus respectivos periodos de vacaciones
     * @return List<ValidacionesVacacionesDTO> lista de DTOs con el objeto solicitudes de vacaciones pendientes de
     * validar por RRHH y sus respectivos periodos de vacaciones
     */
    @Override
    public  List<ValidacionesVacacionesDTO> getSolicitudesVacacionesPendienteValidarRRHH(){

        String userLoggedIn =  SecurityUtils.getCurrentUserLogin();

        try {
            List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.getSolicitudesVacacionesPendienteValidarRRHH();

            return getValidacionesVacacionesDTOS(periodosVacaciones);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método que busca las solicitudes pendientes de validar del manager que está logueado. Si el empleado en cuestión
     * no es un manager devuelve una excepción
     * @return lista de validaciones pendientes agrupadas por empleado
     */
    @Override
    public List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesVacacionesPendienteValidarByManager()
            throws IntranetException{

        String userLoggedIn =  SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        List<ValidacionesVacacionesGroupByEmpleadoDTO> validacionesAgrupadasPorEmpleado = new ArrayList<>();

        log.info("[{}] - Manager getting vacations pending of validation from him", userLoggedIn);

        this.checkManagerPermissions();

        try {
            ValidacionesVacacionesGroupByEmpleadoDTO vacacionesPorEmpleadoDTOAux;
            //Se obtienen las solicitudes y se van agrupando por empleado
            List<VcSolicitudesVacaciones> solicitudesVacaciones = solicitudesVacacionesRepository.
                    findSolicitudPendienteDeValidarPorManagerByIdCiaManager(empleadoLogged.getIdCiaEmpleado());
            if (solicitudesVacaciones.isEmpty()){
                log.info("[{}] - Manager has not vacations pending of validation", userLoggedIn);
                return new ArrayList<>();
            }
            List<VcPeriodosVacaciones> periodosVacaciones;
            ValidacionesVacacionesDTO validacionesVacacionesDTO;

            for(VcSolicitudesVacaciones solicitud : solicitudesVacaciones){

                validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
                periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitud.getIdSolicitudVacaciones());
                validacionesVacacionesDTO.setSolicitudesVacaciones(solicitud);
                validacionesVacacionesDTO.setPeriodosVacaciones(periodosVacaciones);

                //Se busca si el empleado ya está añadido al al DTO y si no es asi, se añade.
                vacacionesPorEmpleadoDTOAux = validacionesAgrupadasPorEmpleado.stream().filter(
                        dto -> dto.getEmpleado().getIdCiaEmpleado().equals(solicitud.getIdCiaEmpleado()))
                        .findAny().orElse(null);
                if(vacacionesPorEmpleadoDTOAux==null){
                    vacacionesPorEmpleadoDTOAux = new ValidacionesVacacionesGroupByEmpleadoDTO();
                    vacacionesPorEmpleadoDTOAux.setEmpleado(solicitud.getEmpleado());
                    vacacionesPorEmpleadoDTOAux.setValidacionesVacacionesDTOList(new ArrayList<>());
                    validacionesAgrupadasPorEmpleado.add(vacacionesPorEmpleadoDTOAux);
                }
                //Se añade la solicitud en la lista asociada al empleado correspondiente
                vacacionesPorEmpleadoDTOAux.getValidacionesVacacionesDTOList().add(validacionesVacacionesDTO);
            }
            log.info("[{}] - Manager vacations pending of validation obtained successfully",userLoggedIn);

            return validacionesAgrupadasPorEmpleado;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.SERIALIZABLE)
    @Override
    public void checkResponseValidationSolicitudByManager(
            Integer idSolicitud, boolean isValidates, String comentario) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();

        log.info("[{}] - Processing response from manager to a holiday validation request", userLoggedIn);

        //Se comprueba que se tienen los roles necesarios
        this.checkManagerPermissions();

        VcSolicitudesVacaciones solicitudVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(
                idSolicitud);

        //Se comprueba que existe la solicitud
        if (solicitudVacaciones == null){
            log.error("[{}] - Holiday request with id {} not found ",userLoggedIn,idSolicitud);
            throw new IntranetException(SOLICITUD_NOT_FOUND);
        }
        //Se comprueba en caso de que el empleado no sea admin, si es el manager del empleado
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null
                &&!solicitudVacaciones.getEmpleado().getIdCiaManager().equals(empleadoLogged.getIdCiaEmpleado())){
            log.error("[{}] - Manager logged is not equals to manager of the employee that does the holiday request with id {}",
                    userLoggedIn, idSolicitud);
            throw new IntranetException(USER_LOGGED_IS_NOT_MANAGER_OF_EMPLOYEE);
        }
        //Se comprueba que la solicitud realmente esté pendiente de validar por el manager
        if (!solicitudVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_MANAGER.getIdEstadoVacaciones())){
            log.error("[{}] - Holidays request {} state is not pending of validation by manager",userLoggedIn,
                    idSolicitud);
            throw new IntranetException(REQUEST_IS_NOT_PENDING_OF_VALIDATION_BY_MANAGER);
        }
        try {
            if (isValidates){
                solicitudesVacacionesRepository.updateVacationStateAndDescription(
                        idSolicitud,PENDIENTE_RRHH.getIdEstadoVacaciones(),null,
                        empleadoLogged.getIdCiaEmpleado());
                log.info("[{}] - Manager validates holidays request with id {}",userLoggedIn, idSolicitud);
            }else {
                if (comentario==null || comentario.isEmpty() || comentario.equals("null")){
                    log.info("[{}] - Description for request {} is null when reject request",userLoggedIn,
                            idSolicitud);
                    throw new IntranetException(DESCRIPTION_CAN_NOT_BE_NULL_WHEN_REJECT_REQUEST);
                }
                //Como las solicitudes antiguas tienen los campos de dias a null, si los tienen a null, se ponen a 0 para
                //evitar conflictos con las antiguas solicitudes
                if (solicitudVacaciones.getDiasPasadoConsumidos()==null){
                    solicitudVacaciones.setDiasPasadoConsumidos(0);
                }
                if (solicitudVacaciones.getDiasPresenteConsumidos()==null){
                    solicitudVacaciones.setDiasPresenteConsumidos(0);
                }
                if (solicitudVacaciones.getDiasSobreEsfuerzoConsumidos()==null){
                    solicitudVacaciones.setDiasSobreEsfuerzoConsumidos(0);
                }
                //Hay que devolver los dias consumidos, los dias que se indican a la función son los dias que se restan
                //al contador del empleado, por lo que si queremos sumarle dias hay que poner un - delante del número
                empleadosService.updateVacationDaysEmployee(solicitudVacaciones.getIdCiaEmpleado(),
                        -Optional.ofNullable(solicitudVacaciones.getDiasPasadoConsumidos()).orElse(0),
                        -Optional.ofNullable(solicitudVacaciones.getDiasPresenteConsumidos()).orElse(0),
                        -Optional.ofNullable(solicitudVacaciones.getDiasSobreEsfuerzoConsumidos()).orElse(0),
                        empleadoLogged.getIdEmpleado());
                solicitudesVacacionesRepository.updateVacationStateAndDescription(
                        idSolicitud,RECHAZADA_MANAGER.getIdEstadoVacaciones(),comentario,
                        empleadoLogged.getIdCiaEmpleado());
                log.info("[{}] - Manager rejects holidays request with id {}",userLoggedIn, idSolicitud);
            }
            this.sendNotificationWithManagerResponse2ValidationRequest(solicitudVacaciones.getEmpleado(),
                    idSolicitud,isValidates,comentario);
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de manager o de administrador
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkManagerPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_MANAGER.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not manager role or admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de Jefe Proyecto o de administrador
     * @throws IntranetException cuando no tiene permisos ni de Jefe Proyecto ni de administrador
     */
    private void checkRTPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not project leader role or admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de administrador
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkAdminPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de director o de administrador
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkDirectorPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not manager role or admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }
    /**
     * Método que devuelve una lista de DTOs con el objeto solicitudes de vacaciones según el estado de la solicitud
     * y sus respectivos periodos de vacaciones
     * @param idEstadoVacaciones id del estado actual de la solicitud
     * @return List<VcPeriodosVacaciones> lista de DTOs con el objeto solicitudes de vacaciones según el estado de la solicitud
     * y sus respectivos periodos de vacaciones
     */
    @Override
    public List<ValidacionesVacacionesDTO> findByIdEstadoVacaciones(Integer idEstadoVacaciones){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdEstadoVacaciones(idEstadoVacaciones);

            return getValidacionesVacacionesDTOS(periodosVacaciones);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
       }

    }


    /**
     * Método privado para rellenar una lista de ValidacionesVacacionesDTO según el estado de la solicitud
     * @param periodosVacaciones lista de periodos segun el estado de la solicitud
     * @return List<ValidacionesVacacionesDTO> lista de DTOs con el objeto solicitudes de vacaciones según el
     * estado de la solicitud y sus respectivos periodos de vacaciones
     */
    private List<ValidacionesVacacionesDTO> getValidacionesVacacionesDTOS(List<VcPeriodosVacaciones> periodosVacaciones) {

        List<ValidacionesVacacionesDTO> result = new ArrayList<>();
        List<Integer> idSolicitudes = new ArrayList<>();


        for (VcPeriodosVacaciones per : periodosVacaciones) {

            if (!idSolicitudes.contains(per.getIdSolicitudVacaciones())) {
                ValidacionesVacacionesDTO validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
                VcSolicitudesVacaciones solicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(per.getIdSolicitudVacaciones());


                validacionesVacacionesDTO.setSolicitudesVacaciones(solicitudesVacaciones);

                if (solicitudesVacaciones.getIdSolicitudVacaciones().equals(per.getIdSolicitudVacaciones())) {

                    List<VcPeriodosVacaciones> periodosPorSolicitud = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitudesVacaciones.getIdSolicitudVacaciones());
                    validacionesVacacionesDTO.setPeriodosVacaciones(periodosPorSolicitud);
                }

                result.add(validacionesVacacionesDTO);
            }
          idSolicitudes.add(per.getIdSolicitudVacaciones());
        }

        return result;

    }

    /**
     * Método para Validar/Rechazar una solicitud de vacaciones por RRHH
     * @param validacionesVacacionesDTO DTO con la solicitud de vacaciones y su respectivos periodos
     * @return validacionesVacacionesDTO DTO con la solicitud de vacaciones y su respectivos periodos
     * @throws IntranetException Si no se pudo realizar la operación
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class, isolation = Isolation.SERIALIZABLE)
    public ValidacionesVacacionesDTO updateValidationDTOByRRHH (ValidacionesVacacionesDTO validacionesVacacionesDTO) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        log.info("[{}] updateValidation", userLoggedIn);
        try {
            //Solicitud Validada por RRHH
            if(validacionesVacacionesDTO.getSolicitudesVacaciones().getIdEstadoVacaciones().equals(10) ||
               validacionesVacacionesDTO.getSolicitudesVacaciones().getIdEstadoVacaciones().equals(11) ||
               validacionesVacacionesDTO.getSolicitudesVacaciones().getIdEstadoVacaciones().equals(12) ){

                validacionesVacacionesDTO.getSolicitudesVacaciones().setIdEstadoVacaciones(16);
                validacionesVacacionesDTO.getSolicitudesVacaciones().getEstadoVacaciones().setIdEstadoVacaciones(16);
                validacionesVacacionesDTO.getSolicitudesVacaciones().setDescripcion(EstadoVacacionesEnum.VALIDADA.getDescripcion());



                List<VcPeriodosVacaciones> periodo = validacionesVacacionesDTO.getPeriodosVacaciones();

                for(int j=0; j<periodo.size(); j++){
                    VcPeriodosVacaciones periodoVacaciones = periodo.get(j);
                    Date fechaInicio = periodoVacaciones.getFechaInicio();
                    Date fechaFin = periodoVacaciones.getFechaFin();

                    int idCiaEmpleado = validacionesVacacionesDTO.getSolicitudesVacaciones().getIdCiaEmpleado();

                    //Objeto empleado
                    EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);

                    /** Una vez validada las vacaciones se completan las filas de IAs imputadas al proyecto 0
                     * con el periodo de tiempo indicado en la solicitud
                     * Para empezar se insertan los dat**/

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



                    try {
                        periodoImputacionesRepository.save(iaPeriodoImputaciones);

                        /**Una vez se han insertado los datos a la tabla periodo imputaciones, se hace un get
                         * para obtener el parámetro idPeriodoImputación, que se genera automaticamente y será un dato
                         * de la siguiente tabla ia imputaciones proyecto**/

                        //Obtengo elidPeriodoImputacion para pasar todos los datos posteriormente a la siguiente tabla:
                        Integer idPeriodoImputacion = periodoImputacionesRepository.getIdPeriodoImputacion(
                                idCiaEmpleado,
                                fechaInicio,
                                fechaFin,
                                HOLIDAYS);

                        /**Post en la tabla de imputacion proyectos**/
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


                        /**
                         * A continuación habría que hacer un último post múltiple a la tabla de Imputación horas
                         * Pero antes, hay que revisar que jornada tiene el empleado a la hora de seleccionar
                         * las horas**/

                        //Jornada que tiene el empleado
                        BigDecimal jornadaEmpleado = empleado.getHorasSemanales();
                        int jornada = jornadaEmpleado.intValue();
                        float horasImputadas = jornada/5;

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

                        //Bucle para el rellenado de las tablas de IAs
                        for(int i = 0; i<= diffDays; i++){
                            if(i == 0){ //Guardo el dia inicial
                                iaImputacionesHoras.setFechaImputacion(fechaInicio);
                                imputacionesHorasRepository.save(iaImputacionesHoras);
                            }else if(i != 0){ //Guardo los demás días
                                //Creo otro objeto de la entidad porque al hacerlo con el mismo da error al cambiarle parámetros y hacer el save a BBDD
                                IaImputacionesHoras iaImputacionesHoras2 = new IaImputacionesHoras();
                                iaImputacionesHoras2.setIdImputacionProyecto(idImputacionProyecto);
                                iaImputacionesHoras2.setHorasImputadas(horasImputadas);
                                iaImputacionesHoras2.setFechaAlta(empleado.getFechaAlta());
                                iaImputacionesHoras2.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
                                iaImputacionesHoras2.setFechaModi(null);
                                iaImputacionesHoras2.setIdCiaUsuarioModi(null);


                                LocalDate localdateFechaImputacion = date.plusDays(i); //Añado 1 dia
                                Date fechaImputacion = Date.valueOf(localdateFechaImputacion); //Convierto a Date sql para posterarlo
                                iaImputacionesHoras2.setFechaImputacion(fechaImputacion);
                                int idImputacion = iaImputacionesHoras.getIdImputacion();
                                idImputacion = idImputacion + i;
                                iaImputacionesHoras2.setIdImputacion(idImputacion);
                                imputacionesHorasRepository.save(iaImputacionesHoras2);
                            }
                        }

                        log.info("[{}] - RRHH validate holidays request with id {}",userLoggedIn,
                                validacionesVacacionesDTO.getSolicitudesVacaciones().getIdSolicitudVacaciones());
                        vacationPeriodMailSender(validacionesVacacionesDTO.getSolicitudesVacaciones(), MAIL_OPTION_VALIDATION, userUidCia);

                    } catch (Exception e){
                        log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                        errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
                        throw e;
                    }
                }
            }
            //Solicitud Rechazada por RRHH
            if(validacionesVacacionesDTO.getSolicitudesVacaciones().getIdEstadoVacaciones().equals(15)){
                validacionesVacacionesDTO.getSolicitudesVacaciones().getEstadoVacaciones().setIdEstadoVacaciones(15);

                empleadosService.updateVacationDaysEmployee(
                        validacionesVacacionesDTO.getSolicitudesVacaciones().getIdCiaEmpleado(),
                        - Optional.ofNullable(validacionesVacacionesDTO.getSolicitudesVacaciones().getDiasPasadoConsumidos()).orElse(0),
                        - Optional.ofNullable(validacionesVacacionesDTO.getSolicitudesVacaciones().getDiasPresenteConsumidos()).orElse(0),
                        - Optional.ofNullable(validacionesVacacionesDTO.getSolicitudesVacaciones().getDiasSobreEsfuerzoConsumidos()).orElse(0),
                        validacionesVacacionesDTO.getSolicitudesVacaciones().getIdCiaEmpleado());

                log.info("[{}] - RRHH rejects holidays request with id {}",userLoggedIn,
                        validacionesVacacionesDTO.getSolicitudesVacaciones().getIdSolicitudVacaciones());

                vacationPeriodMailSender(validacionesVacacionesDTO.getSolicitudesVacaciones(), MAIL_OPTION_VALIDATION, userUidCia);
            }

            if(validacionesVacacionesDTO.getSolicitudesVacaciones().getIdEstadoVacaciones().equals(19)){
                validacionesVacacionesDTO.getSolicitudesVacaciones().setIdEstadoVacaciones(18);
                validacionesVacacionesDTO.getSolicitudesVacaciones().getEstadoVacaciones().setIdEstadoVacaciones(18);
                validacionesVacacionesDTO.getSolicitudesVacaciones().setDescripcion(EstadoVacacionesEnum.DISFRUTADA.getDescripcion());

                log.info("[{}] - RRHH validate holidays request in the past with id {}",userLoggedIn,
                        validacionesVacacionesDTO.getSolicitudesVacaciones().getIdSolicitudVacaciones());
                vacationPeriodMailSender(validacionesVacacionesDTO.getSolicitudesVacaciones(), MAIL_OPTION_VALIDATION, userUidCia);
            }

            solicitudesVacacionesRepository.updateVacationRequest(validacionesVacacionesDTO.getSolicitudesVacaciones().getIdSolicitudVacaciones(),
                    validacionesVacacionesDTO.getSolicitudesVacaciones().getIdCiaEmpleado(),validacionesVacacionesDTO.getSolicitudesVacaciones().getIdEstadoVacaciones(),
                    validacionesVacacionesDTO.getSolicitudesVacaciones().getDescripcion(),validacionesVacacionesDTO.getSolicitudesVacaciones().getDiasPasadoConsumidos(),
                    validacionesVacacionesDTO.getSolicitudesVacaciones().getDiasPresenteConsumidos());

            return validacionesVacacionesDTO;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para recoger la respuesta a la validación realizada por un PL y cambiar los estados según corresponda.
     * Para un PL o validador, si valida se valida en todos los proyectos en los que es PL o validador y si ademas
     * es el manager del empleado a quien valida, se utiliza el estado Pendiente_RRHH para saber que el manager ya ha
     * validado en esta fase.
     *
     * Cada vez que un PL valida se comprueba si han validado todos y se pasa la solicitud completa al estado que
     * corresponda y se envía correo al empleado y al manager o RRHH según a quien le toque hacer la siguiente validación.
     *
     * Si se rechaza una solicitud, el estado completo se pasa a rechazada por PL y se envia correo al empelado
     *
     * @param idSolicitud el id de la solicitud que se valida
     * @param isValidates booleano para indicar si se valida o se rechaza
     * @param comentario el comentario con el motivo por el que el PL rechaza la solicitud
     * @throws IntranetException si se lanza una excepción por cualquier razón
     * @return un número entero indicando si se ha completado la validación y a que estado pasa
    * */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.SERIALIZABLE)
    @Override
    public Integer checkResponseValidationSolicitudByPL(
            Integer idSolicitud, boolean isValidates, String comentario) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        List<Integer> idProyectos;
        List<Integer> estadosVacacionesProyectoList;
        Integer resultadoRevisionEstados;
        boolean isManager = false;

        log.info("[{}] - Processing response from PL to holiday validation request with id {}", userLoggedIn,
                idSolicitud);

        //Se comprueba que se tienen los roles necesarios
        this.checkPLPermissions();

        VcSolicitudesVacaciones solicitudVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(
                idSolicitud);

        //Se comprueba que existe la solicitud
        if (solicitudVacaciones == null){
            log.error("[{}] - Holiday request with id {} not found ",userLoggedIn,idSolicitud);
            throw new IntranetException(SOLICITUD_NOT_FOUND);
        }
        //Se comprueba que la solicitud realmente esté pendiente de validar por el PL
        if (!solicitudVacaciones.getIdEstadoVacaciones().equals(PENDIENTE_PL.getIdEstadoVacaciones())){
            log.error("[{}] - Holidays request {} state is not pending of validation by PL",userLoggedIn,
                    idSolicitud);
            throw new IntranetException(REQUEST_IS_NOT_PENDING_OF_VALIDATION_BY_MANAGER);
        }
        //Se comprueba si el empleado que valida es manager del empelado
        if (solicitudVacaciones.getEmpleado().getIdCiaManager().equals(empleadoLogged.getIdCiaEmpleado())){
            log.info("[{}] - The user is the employee's manager, if the request is validated, the validation of the " +
                            "manager also applies", userLoggedIn);
            isManager = true;
        }

        idProyectos = proyectoRepository.findIdProyectosWhereEmployeeIsRTOrValidator(empleadoLogged.getIdCiaEmpleado());
        try {
            if (isValidates){
                if (isManager){
                    //Se pasa a pendiente de RRHH la solicitud para los proyectos en cuestion
                    solicitudesVacacionesProyectoRepository.updateStateByIdSolicitudVacacionesAndIdProyectos(
                            idSolicitud,idProyectos,PENDIENTE_RRHH.getIdEstadoVacaciones(),
                            empleadoLogged.getIdCiaEmpleado());
                    log.info("[{}] - PL and manager validates holidays request with id {}",userLoggedIn, idSolicitud);
                }else {
                    //Se pasa a pendiente de manager la solicitud para los proyectos en cuestion
                    solicitudesVacacionesProyectoRepository.updateStateByIdSolicitudVacacionesAndIdProyectos(
                            idSolicitud,idProyectos,PENDIENTE_MANAGER.getIdEstadoVacaciones(),
                            empleadoLogged.getIdCiaEmpleado());
                    log.info("[{}] - PL validates holidays request with id {}",userLoggedIn, idSolicitud);
                }

                //Para comprobar si han validado todos los PLs se comprueba si hay algún registro de solicitudesProyecto
                //que no este validado por el PL ni por el manager
                solicitudesVacacionesProyectoRepository.flush();

                estadosVacacionesProyectoList = solicitudesVacacionesProyectoRepository.findIdEstadosByIdSolicitud(idSolicitud);

                resultadoRevisionEstados = estadosVacacionesProyectoList.stream().filter(estado ->
                        !PENDIENTE_MANAGER.getIdEstadoVacaciones().equals(estado) && !PENDIENTE_RRHH.getIdEstadoVacaciones().equals(estado)).findAny().orElse(null);

                if (resultadoRevisionEstados==null){
                    //Se pasa la solicitud entera a pendiente de RRHH y se avisa al empleado y a RRHH para que valide
                    //la solicitud
                    if (estadosVacacionesProyectoList.contains(PENDIENTE_RRHH.getIdEstadoVacaciones())||
                            empleadoLogged.getIdCiaManager()==null){
                        solicitudesVacacionesRepository.updateVacationStateAndDescription(
                                idSolicitud,PENDIENTE_RRHH.getIdEstadoVacaciones(),null,
                                empleadoLogged.getIdCiaEmpleado());
                        log.info("[{}] - Holidays has been validated by all PLs and manager for request with id {}, for" +
                                "employee with code {}",userLoggedIn,idSolicitud,solicitudVacaciones.getIdCiaEmpleado());
                        //Correo al empleado
                        this.sendNotificationWithPLValidationRequest(solicitudVacaciones.getEmpleado(),
                                empleadoLogged,idSolicitud,true,true,null);
                        //Correo a RRHH
                        this.sendNotification2RRHH2ValidateRequest(empleadoLogged,idSolicitud);
                        return RESPONSE_VALIDATION_COMPLETED_BY_ALL_PL_AND_MANAGER;
                    }else {
                        //Se pasa la solicitud entera a pendiente de manager y se avisa al empleado y a su manager para
                        //que valide la solicitud
                        solicitudesVacacionesRepository.updateVacationStateAndDescription(
                                idSolicitud,PENDIENTE_MANAGER.getIdEstadoVacaciones(),null,
                                empleadoLogged.getIdCiaEmpleado());
                        log.info("[{}] - Holidays has been validated by all PLs for request with id {}, for" +
                                "employee with code {}",userLoggedIn,idSolicitud,solicitudVacaciones.getIdCiaEmpleado());
                        //Correo al empleado
                        this.sendNotificationWithPLValidationRequest(solicitudVacaciones.getEmpleado(),
                                empleadoLogged,idSolicitud,true,false,null);
                        //Correo al manager
                        if (empleadoLogged.getManager()!=null){
                            this.sendNotification2Manager2ValidateRequest(empleadoLogged,idSolicitud);
                        }
                        return RESPONSE_VALIDATION_COMPLETED_BY_ALL_PL;
                    }
                }else {
                    if (isManager){
                        return RESPONSE_VALIDATION_BY_PL_AND_MANAGER;
                    }else {
                        return RESPONSE_VALIDATION_BY_PL;
                    }
                }
            }else {
                if (comentario==null || comentario.isEmpty() || comentario.equals("null")){
                    log.info("[{}] - Description for request {} is null when reject request",userLoggedIn,
                            idSolicitud);
                    throw new IntranetException(DESCRIPTION_CAN_NOT_BE_NULL_WHEN_REJECT_REQUEST);
                }
                //Como las solicitudes antiguas tienen los campos de dias a null, si los tienen a null, se ponen a 0 para
                //evitar conflictos con las antiguas solicitudes
                if (solicitudVacaciones.getDiasPasadoConsumidos()==null){
                    solicitudVacaciones.setDiasPasadoConsumidos(0);
                }
                if (solicitudVacaciones.getDiasPresenteConsumidos()==null){
                    solicitudVacaciones.setDiasPresenteConsumidos(0);
                }
                if (solicitudVacaciones.getDiasSobreEsfuerzoConsumidos()==null){
                    solicitudVacaciones.setDiasSobreEsfuerzoConsumidos(0);
                }


                //Hay que devolver los dias consumidos, los dias que se indican a la función son los dias que se restan
                //al contador del empleado, por lo que si queremos sumarle dias hay que poner un - delante del número
                empleadosService.updateVacationDaysEmployee(solicitudVacaciones.getIdCiaEmpleado(),
                        -Optional.ofNullable(solicitudVacaciones.getDiasPasadoConsumidos()).orElse(0),
                        -Optional.ofNullable(solicitudVacaciones.getDiasPresenteConsumidos()).orElse(0),
                        -Optional.ofNullable(solicitudVacaciones.getDiasSobreEsfuerzoConsumidos()).orElse(0),
                        empleadoLogged.getIdEmpleado());
                solicitudesVacacionesRepository.updateVacationStateAndDescription(
                        idSolicitud,RECHAZADA_PL.getIdEstadoVacaciones(),comentario,
                        empleadoLogged.getIdCiaEmpleado());
                solicitudesVacacionesProyectoRepository.updateStateByIdSolicitudVacacionesAndIdProyectos(
                        idSolicitud,idProyectos,RECHAZADA_PL.getIdEstadoVacaciones(),
                        empleadoLogged.getIdCiaEmpleado());

                log.info("[{}] - PL rejects holidays request with id {}",userLoggedIn, idSolicitud);
                this.sendNotificationWithPLValidationRequest(solicitudVacaciones.getEmpleado(),
                        empleadoLogged,idSolicitud,false,false,comentario);
                return RESPONSE_REJECTED_BY_PL;
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de PL, de validador o de administrador
     * @throws IntranetException cuando no tiene permisos ni de PL, ni de validador, ni de administrador
     */
    private void checkPLPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_VALIDADOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not PL role or validator role or admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    //////////////////////////////////////////////// Consultas \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    @Override
    public List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> getVacationRequestQueryAdmin(List<Integer> idEmpleadosList,
                                                                                                 List<Integer> idRTsList,
                                                                                                 Date fechaInicio,
                                                                                                 Date fechaFin,
                                                                                                 String estado) throws IntranetException {
        //Se comprueba que se tienen los roles necesarios
        this.checkAdminPermissions();

        if(estado.isEmpty()){
            if(!idRTsList.isEmpty()){
                idEmpleadosList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(idRTsList);
                return getAllByIdsCiaEmpleado(idEmpleadosList,fechaInicio, fechaFin);
            }
            if(idEmpleadosList.isEmpty()){
                idEmpleadosList = empleadosRepository.getAllIdCiaEmpleadoActive();
            }
            return getAllByIdsCiaEmpleado(idEmpleadosList,fechaInicio, fechaFin);
        }
        else {
            if(!idRTsList.isEmpty()){
                idEmpleadosList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(idRTsList);
                return getAllByIdsCiaEmpleadoAndEstado(idEmpleadosList,fechaInicio, fechaFin, estado);
            }
            if(idEmpleadosList.isEmpty()){
                idEmpleadosList = empleadosRepository.getAllIdCiaEmpleadoActive();
            }
            return getAllByIdsCiaEmpleadoAndEstado(idEmpleadosList,fechaInicio, fechaFin,estado);
        }
    }

    /**
     * Método que recoge los registros de solicitudes de vacaciones de los empleados en un rango de fechas
     * para la consulta del director
     * @param idEmpleadosList lista de id de empleados
     * @param fechaInicio fecha inicio del rango de fechas
     * @param fechaFin fecha fin del rango de fechas
     * @param estado Estado de la solicitud de vacaciones
     * @return
     * @throws IntranetException
     */
    @Override
    public List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> getVacationRequestQueryDirector(List<Integer> idEmpleadosList,
                                                                                                 Date fechaInicio,
                                                                                                 Date fechaFin,
                                                                                                 String estado) throws IntranetException {
        //Se comprueba que se tienen los roles necesarios
        this.checkDirectorPermissions();

        if(estado.isEmpty()){
            if(idEmpleadosList.isEmpty()){
                idEmpleadosList = empleadosRepository.getAllIdCiaEmpleadoActive();
            }
            return getAllByIdsCiaEmpleado(idEmpleadosList,fechaInicio, fechaFin);
        }
        else {
            if(idEmpleadosList.isEmpty()){
                idEmpleadosList = empleadosRepository.getAllIdCiaEmpleadoActive();
            }
            return getAllByIdsCiaEmpleadoAndEstado(idEmpleadosList,fechaInicio, fechaFin,estado);
        }
    }
    /**
     * Método que recoge los registros de solicitudes de vacaciones de los empleados en un rango de fechas
     * para la consulta del manager
     * @param idEmpleadosList lista de id de empleados
     * @param fechaInicio fecha inicio del rango de fechas
     * @param fechaFin fecha fin del rango de fechas
     * @param estado Estado de la solicitud de vacaciones
     * @return
     * @throws IntranetException
     */
    @Override
    public List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> getVacationRequestQueryManager(List<Integer> idEmpleadosList,
                                                                                                    Date fechaInicio,
                                                                                                    Date fechaFin,
                                                                                                    String estado) throws IntranetException {
        //Se comprueba que se tienen los roles necesarios
        this.checkManagerPermissions();

        if(estado.isEmpty()){
            if(idEmpleadosList.isEmpty()){

                EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();

                List<Integer> listIdCiaManager = new ArrayList<>();
                 Integer idCiaManager = empleadoLogged.getIdCiaEmpleado(); //Id del manager
                 listIdCiaManager.add(idCiaManager);

                idEmpleadosList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(listIdCiaManager);
            }
            return getAllByIdsCiaEmpleado(idEmpleadosList,fechaInicio, fechaFin);
        }
        else {
            if(idEmpleadosList.isEmpty()){
                EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();

                List<Integer> listIdCiaManager = new ArrayList<>();
                Integer idCiaManager = empleadoLogged.getIdCiaEmpleado(); //Id del manager
                listIdCiaManager.add(idCiaManager);

                idEmpleadosList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(listIdCiaManager);
            }
            return getAllByIdsCiaEmpleadoAndEstado(idEmpleadosList,fechaInicio, fechaFin,estado);
        }
    }

    /**
     * Método que recoge los registros de solicitudes de vacaciones de los empleados en un rango de fechas
     * para la consulta del Project Leader
     * @param idProyectos lista de id de proyectos
     * @param fechaInicio fecha inicio del rango de fechas
     * @param fechaFin fecha fin del rango de fechas
     * @param estado Estado de la solicitud de vacaciones
     * @return
     * @throws IntranetException
     */
    @Override
    public List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> getVacationRequestQueryRT(List<Integer> idEmpleadosList,
                                                                                                List<Integer> idProyectos,
                                                                                                Date fechaInicio,
                                                                                                Date fechaFin,
                                                                                                String estado) throws IntranetException {
        //Se comprueba que se tienen los roles necesarios
        this.checkRTPermissions();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        List<Integer> idsEmpleadosPorProyectos;
        if(idEmpleadosList.isEmpty() && idProyectos.isEmpty()){
            if (empleadoLogged.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null){
                idEmpleadosList = empleadosRepository.getAllIdCiaEmpleadoActive();
            }else{
                idProyectos = proyectoRepository.findIdsProyectoByRT(empleadoLogged.getIdCiaEmpleado());
                idsEmpleadosPorProyectos = empleadosRepository.findIdsCiaEmpleadosfromWorkTeamByIdProject(idProyectos);
                for (Integer id : idsEmpleadosPorProyectos) {
                    if (!idEmpleadosList.contains(id)) {
                        idEmpleadosList.add(id);
                    }
                }
            }
        }else {
            if (!idProyectos.isEmpty()) {
                idsEmpleadosPorProyectos = empleadosRepository.findIdsCiaEmpleadosfromWorkTeamByIdProject(idProyectos);
                for (Integer id : idsEmpleadosPorProyectos) {
                    if (!idEmpleadosList.contains(id)) {
                        idEmpleadosList.add(id);
                    }
                }
            }
        }
        if(estado.isEmpty()){
            return getAllByIdsCiaEmpleado(idEmpleadosList,fechaInicio, fechaFin);
        }
        else {
            return getAllByIdsCiaEmpleadoAndEstado(idEmpleadosList,fechaInicio, fechaFin,estado);
        }
    }

    @Override
    public List<EmEmpleados> getPastVacationDays(List<Integer> idEmpleadosList, List<Integer> idRTsList) throws IntranetException {
        this.checkManagerPermissions();

        if(!idRTsList.isEmpty()){
            idEmpleadosList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(idRTsList);
        }
        else if(idEmpleadosList.isEmpty()){
            try{
                this.checkAdminPermissions();
                return empleadosRepository.getAllActiveEmployees();
            }catch (IntranetException e){
                idEmpleadosList = empleadosRepository.findIdCiaEmpleadoByIdCiaManager(SecurityUtils.getCurrentUserUidCia());
            }
        }
        return empleadosRepository.getAllActiveEmployeesByIdCia(idEmpleadosList);
    }

    @Override
    public ModelAndView getConsultaAdminExcel(List<Integer> idEmpleadosList, List<Integer> idRTsList, Date fechaInicio,
                                              Date fechaFin, String estado, HttpServletResponse response, String userLogged)
                                                throws IntranetException{
        this.checkAdminPermissions();
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> result = getVacationRequestQueryAdmin(idEmpleadosList,
                                                                                                        idRTsList,
                                                                                                        fechaInicio,
                                                                                                        fechaFin,
                                                                                                        estado);
        mapaAuxiliar.put(CONTENIDO_LITERAL, result);

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"VacacionesConsultaAdmin.xlsx\"");
        return new ModelAndView(consultaAdminVacaciones, mapaAuxiliar);

    }

    /**
     * Método para crear el excel de la consulta de vacaciones de director
     * @param idEmpleadosList lista de id de empleados
     * @param fechaInicio fecha inicio del rango de fechas
     * @param fechaFin fecha fin del rango de fechas
     * @param estado Estado de la solicitud de vacaciones
     * @param response El response entity
     * @return The modelAndView of the Excel
     * @throws IntranetException
     */
    @Override
    public ModelAndView getConsultaDirectorExcel(List<Integer> idEmpleadosList, Date fechaInicio,
                                              Date fechaFin, String estado, HttpServletResponse response, String userLogged)
            throws IntranetException{
        this.checkDirectorPermissions();
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> result = getVacationRequestQueryDirector(idEmpleadosList,
                fechaInicio,
                fechaFin,
                estado);
        mapaAuxiliar.put(CONTENIDO_LITERAL, result);

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"VacacionesConsultaDirector.xlsx\"");
        return new ModelAndView(consultaAdminVacaciones, mapaAuxiliar);

    }

    /**
     * Método para crear el excel de la consulta de vacaciones de manager
     * @param idEmpleadosList lista de id de empleados
     * @param fechaInicio fecha inicio del rango de fechas
     * @param fechaFin fecha fin del rango de fechas
     * @param estado Estado de la solicitud de vacaciones
     * @param response El response entity
     * @return The modelAndView of the Excel
     * @throws IntranetException
     */
    @Override
    public ModelAndView getConsultaManagerExcel(List<Integer> idEmpleadosList, Date fechaInicio,
                                                 Date fechaFin, String estado, HttpServletResponse response, String userLogged)
            throws IntranetException{
        this.checkManagerPermissions();
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> result = getVacationRequestQueryManager(idEmpleadosList,
                fechaInicio,
                fechaFin,
                estado);
        mapaAuxiliar.put(CONTENIDO_LITERAL, result);

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"VacacionesConsultaManager.xlsx\"");
        return new ModelAndView(consultaAdminVacaciones, mapaAuxiliar);

    }

    /**
     * Método para crear el excel de la consulta de vacaciones de manager
     * @param idEmpleadosList lista de id de empleados
     *                             * @param idProyectos listado con los identificadores de los proyectos de los que se quiere hacer la consulta
     * @param fechaInicio fecha inicio del rango de fechas
     * @param fechaFin fecha fin del rango de fechas
     * @param estado Estado de la solicitud de vacaciones
     * @param response El response entity
     * @return The modelAndView of the Excel
     * @throws IntranetException
     */
    @Override
    public ModelAndView getConsultaRTExcel(List<Integer> idEmpleadosList, List<Integer> idProyectos, Date fechaInicio,
                                                Date fechaFin, String estado, HttpServletResponse response, String userLogged) throws IntranetException{
        this.checkRTPermissions();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        if(idEmpleadosList.isEmpty() && idProyectos.isEmpty()){
            if (empleadoLogged.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null){
                idEmpleadosList = empleadosRepository.getAllIdCiaEmpleadoActive();
            }else{
                idProyectos = proyectoRepository.findIdsProyectoByRT(empleadoLogged.getIdCiaEmpleado());
            }
        }
        List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> result = getVacationRequestQueryRT(idEmpleadosList,
                idProyectos,
                fechaInicio,
                fechaFin,
                estado);
        mapaAuxiliar.put(CONTENIDO_LITERAL, result);
        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"VacacionesConsultaRT.xlsx\"");
        return new ModelAndView(consultaAdminVacaciones, mapaAuxiliar);

    }

    @Override
    public ModelAndView getConsultaDiasVacacionesPasadasExcel(List<Integer> idEmpleadosList, List<Integer> idRTsList, HttpServletResponse response, String userLogged)
            throws IntranetException{
        this.checkManagerPermissions();
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        List<EmEmpleados> result = getPastVacationDays(idEmpleadosList, idRTsList);
        mapaAuxiliar.put(CONTENIDO_LITERAL, result);

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"ConsultaDiasVacacionesPasadas.xlsx\"");
        return new ModelAndView(consultaDiasVacacionesPasadas, mapaAuxiliar);

    }
    private List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> getAllByIdsCiaEmpleado(List<Integer> idEmpleadosList, Date fechaInicio, Date fechaFin) {
        List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> result = new ArrayList<>();
        for(Integer idCiaEmpleado : idEmpleadosList){
            List<VcSolicitudesVacaciones> vcSolicitudesVacacionesList = solicitudesVacacionesRepository.findByIdCiaEmpleadoAndFechasPeriodo(idCiaEmpleado, fechaInicio, fechaFin);
            if(!vcSolicitudesVacacionesList.isEmpty())
                result.add(createPairEmpleadoListValidaciones(fechaInicio, fechaFin, idCiaEmpleado, vcSolicitudesVacacionesList));
        }
        return result;
    }
    private List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> getAllByIdsCiaEmpleadoAndEstado(List<Integer> idEmpleadosList, Date fechaInicio, Date fechaFin, String estado) {
        List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> result = new ArrayList<>();
        for(Integer idCiaEmpleado : idEmpleadosList){
            List<VcSolicitudesVacaciones> vcSolicitudesVacacionesList = solicitudesVacacionesRepository.findByIdCiaEmpleadoAndFechasPeriodoAndEstado(idCiaEmpleado, fechaInicio, fechaFin, estado);
            if(!vcSolicitudesVacacionesList.isEmpty())
                result.add(createPairEmpleadoListValidaciones(fechaInicio, fechaFin, idCiaEmpleado, vcSolicitudesVacacionesList));
        }
        return result;
    }

    private Pair<EmEmpleados, List<ValidacionesVacacionesDTO>> createPairEmpleadoListValidaciones(Date fechaInicio,
                                                                                                  Date fechaFin,
                                                                                                  Integer idCiaEmpleado,
                                                                                                  List<VcSolicitudesVacaciones> vcSolicitudesVacacionesList) {
        List<ValidacionesVacacionesDTO> validacionesVacacionesDTOList = new ArrayList<>();
        for(VcSolicitudesVacaciones vcSolicitudesVacaciones : vcSolicitudesVacacionesList){
            validacionesVacacionesDTOList.add(new ValidacionesVacacionesDTO(
                    periodosVacacionesRepository.findByIdCiaEmpleadoAndFechaInicioAndFechaFin(
                            idCiaEmpleado,
                            fechaInicio,
                            fechaFin,
                            vcSolicitudesVacaciones.getIdSolicitudVacaciones()),
                    vcSolicitudesVacaciones,
                    fechaInicio,
                    fechaFin));
        }
        return new Pair<>(empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado), validacionesVacacionesDTOList);
    }

    /**
     * Método para saber si el usuario tiene el rol de ADMIN
     * @return un empleado
     */
    public EmEmpleados getAdminUser(){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try{
            //Guarda el usuario si es ADMIN o DIRECTOR
            List<Integer> rolesUser= rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(SecurityUtils.getCurrentUser().getIdCiaEmpleado());
            if(rolesUser.contains(ROLE_ADMIN.getIdRol())) {
                return empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getIdCiaEmpleado());

            }else{
                return null;
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    //////////////////////////////////////////////// Checks y Calculates \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Dada la fecha de fin de la solicitud, devuelve el estado en el que dicha solicitud debe guardarse
     * @param fechaFinSolicitud fecha fin de la solicitud
     * @param idCiaEmpleado IdCia del empleado para el que se solicitan las vacaciones
     * @param isEmployeeInProject Flag que indica si el empleado esta en algun proyecto
     * @return EstadoVacacionesEnum correspondiente a la solicitud a guardar
     */
    private EstadoVacacionesEnum calculateVacationPeriodState(@NonNull Date fechaFinSolicitud, Integer idCiaEmpleado, boolean isEmployeeInProject){
        EstadoVacacionesEnum result;
        LocalDate today = LocalDate.now();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (userUidCia.equals(idCiaEmpleado)){
            if(!fechaFinSolicitud.toLocalDate().isAfter(today)){
                result = EstadoVacacionesEnum.DISFRUTADA_PENDIENTE_RRHH;
            }
            else if(!isEmployeeInProject){
                result = EstadoVacacionesEnum.PENDIENTE_MANAGER;
            }
            else{
                result = EstadoVacacionesEnum.PENDIENTE_PL;
            }
        }

        else {
            if(!fechaFinSolicitud.toLocalDate().isAfter(today)){
                result = EstadoVacacionesEnum.DISFRUTADA;
            }
            else{
                result = EstadoVacacionesEnum.VALIDADA;
            }
        }

        return result;
    }

    /**
     * Dados los parámetros de entrada, calcula como quedaría los contadores de vacaciones del empleado tras solicitar
     * las fechas de la lista fechasSolicitadas. La prioridad a la hora de descontar de los contadores es, de mayor a
     * menor: dias a pasado, dias de sobreesfuerzo y dias a presente. Devuelve el estado final de los contadores en
     * un optional de Triple<diasPresente,diasPasado,diasSobreEsfuerzo>
     * En caso de haber algun error de calculo, devuelve un Optional vacío
     * @param fechasSolicitadas lista de fechas que el empleado solicita (DEBEN ESTAR ORDENADAS)
     * @param caducidad fecha de caducidad de los dias pasadoEmpleado
     * @param diasPresenteEmpleado dias de vacaciones para el año en curso de los que dispone el empleado
     * @param diasPasadoEmpleado dias de vacaciones pendientes del año anterior de los que dispone el empleado
     * @param diasSobreEsfuerzoEmpleado dias de sobreesfuerzo disponibles del empleado para gastar en vacaciones
     * @param caducanDiasPasado flag que indica si los diasPasadoEmpleado caducan en la fecha caducidad
     * @return Optional<Triple<Integer,Integer,Integer>> (En caso de haber error retorna Optional<Void>)
     */
    private Optional<Triple<Integer,Integer,Integer>> calculateVacationCounters(List<Date> fechasSolicitadas, @NonNull Date caducidad,
                                                                        Integer diasPresenteEmpleado, Integer diasPasadoEmpleado,
                                                                        Integer diasSobreEsfuerzoEmpleado, boolean caducanDiasPasado){
        int diasPresente = Optional.ofNullable(diasPresenteEmpleado).orElse(0);
        int diasPasado = Optional.ofNullable(diasPasadoEmpleado).orElse(0);
        int diasSobreEsfuerzo = Optional.ofNullable(diasSobreEsfuerzoEmpleado).orElse(0);
        LocalDate fechaCaducidad = caducidad.toLocalDate();

        for (Date fecha : fechasSolicitadas) {
            LocalDate fechaSolicitada = fecha.toLocalDate();
            /* Caso especial en el que se solicita fecha posterior a la caducidad y los dias a pasado caducan */
            if (fechaSolicitada.isAfter(fechaCaducidad) && caducanDiasPasado) {
                if(diasSobreEsfuerzo >0){         // Quedan dias de sobreesfuerzo
                    diasSobreEsfuerzo--;
                }else if (diasPresente > 0) {     // NO quedan dias de sobreesfuerzo pero si a presente
                    diasPresente--;
                } else {
                    return Optional.empty();
                }
            }
            /* Caso común en el que se intenta consumir algun dia por orden de preferencia */
            else {
                if (diasPasado > 0) {                     // Quedan dias PASADO
                    diasPasado--;
                } else if(diasSobreEsfuerzo >0){         // NO quedan dias a pasado pero si de sobreesfuerzo
                    diasSobreEsfuerzo--;
                } else if (diasPresente > 0) {             // NO quedan dias PASADO pero SI dias PRESENTE
                    diasPresente--;
                } else {                                           // NO quedan dias
                    return Optional.empty();
                }
            }
        }

        return Optional.of(Triple.of(diasPresente,diasPasado,diasSobreEsfuerzo));
    }

    /**
     * Valida que una solicitud de vacaciones es apta para ser cancelada
     * @param solicitudVacaciones solicitud de vacaciones a validar
     * @param userUidCia idCia del usuario que va a cancelar las vacaciones
     * @throws IntranetException: INVALID_VACATION_STATE
     */
    private void validateCancelVacationRequest(VcSolicitudesVacaciones solicitudVacaciones, Integer userUidCia) throws IntranetException {
        String userLoggedIn = userUidCia == 0?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
                SecurityUtils.getCurrentUserLogin();

        VcSolicitudesVacaciones vcSolicitudesVacaciones;
        vcSolicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());

        CtEstadosVacaciones estado = vcSolicitudesVacaciones.getEstadoVacaciones();

        if(!estado.getEstado().equals("Pendiente") && !estado.getEstado().equals("Validada")){
            log.error("[{}] Cancel vacation request is valid only on pending and validated request: Current state [{}]. Throwing {}",
                    userLoggedIn, estado.getDescripcion(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_VACATION_STATE);
        }

        if(!solicitudVacaciones.getIdCiaEmpleado().equals(userUidCia) && userUidCia != 0){
            log.error("[{}] Only the author of the vacation request or FUTURE SPACE is able to cancel it. Author idCia:{}; User idCia {}. Throwing {}",
                    userLoggedIn, solicitudVacaciones.getIdCiaEmpleado(), userUidCia, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }


    /**
     * Método encargado de validar los dias solicitados con los parámetros de entrada. En caso de no cumplir con alguna
     * validación se lanzara la exception correspondiente. Las fechas solicitadas son validas si:
     *  - Todas las fechas deben ser como mucho 10 dias laborales anteriores a la fecha actual
     *  - Todas las fechas deben ser solo jornada
     *  -
     * @param diasSolicitados List<Date> lista de fechas que se desean pedir como vacaciones en formato sql Date
     * @param empleadoSolicitante Empleado que desea tener los diasSolicitados como vacaciones
     * @param calendariosVacaciones Datos del calendario correspondientes a las vacaciones
     * @param userLoggedIn Usuario que realiza la operación
     * @throws IntranetException Si no cumple con las validaciones
     */
    private void validateDatesRequested(List<Date> diasSolicitados, EmEmpleados empleadoSolicitante, CaCalendariosVacaciones calendariosVacaciones,
                                         String userLoggedIn) throws IntranetException {

        LocalDate fechaActual = LocalDate.now();
        Date fechaCaducidad = calendariosVacaciones.getFechaCaducidad();
        List<VcPeriodosVacaciones> solicitudesExistentes = periodosVacacionesRepository.findByIdCiaEmpleado(empleadoSolicitante.getIdCiaEmpleado());

        for(Date fechaSolicitada : diasSolicitados){
            List<Date> diasJornada = calendarioService.getWorkdaysBetweenDates(fechaSolicitada,Date.valueOf(fechaActual),empleadoSolicitante.getIdOficina());
            if(diasJornada.size() > 10){
                log.error("[{}] Date requested must be at most 10 days before current date: dateRequested {}; currentDate {}. Throwing {}",
                        userLoggedIn, fechaSolicitada.toLocalDate(), fechaActual, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_DATES);
            }

            CaCalendarios calendarItem = calendarioService.getCalendarByDate(fechaSolicitada, empleadoSolicitante.getIdOficina());
            if(calendarItem != null && calendarItem.getIdTipoDia() != null){
                log.error("[{}] Date requested must be workdays only: dateRequested {}. Throwing {}",
                        userLoggedIn, fechaSolicitada.toLocalDate(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NOT_A_WORKDAY);
            }

            if(isDatesAlreadyRequested(solicitudesExistentes, fechaSolicitada, fechaSolicitada)){
                log.error("[{}] Date {} is already requested. Throwing {}",
                        userLoggedIn, fechaSolicitada.toLocalDate(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ALREADY_REQUESTED_DATE);
            }
        }

        if(!calculateVacationCounters(diasSolicitados,fechaCaducidad,
                empleadoSolicitante.getDiasVacacionesPresente(), empleadoSolicitante.getDiasVacacionesPasado(),
                empleadoSolicitante.getDiasSobreesfuerzo(),
                !empleadoSolicitante.isVacacionesPasadoNoCaducan()).isPresent()){
            log.error("[{}] Consumed days and requested days do not match. Throwing {}",
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.VACATION_DAYS_DATES_MISMATCH);
        }

    }

    /**
     * Comprueba que las fechas de los dias solicitados no se solapan con las fechas de otros dias solicitados
     * @param solicitudesVacacionesList Lista de las solicitudes de vacaciones del usuario
     * @param fechaInicioSolicitud Fecha de inicio de los dias de vacaciones de la solicitud a validar
     * @param fechaFinSolicitud Fecha de fin de los dias de vacaciones de la solicitud a validar
     * @return Devuelve TRUE si la validacion es correcta; FALSE en caso contrario
     */
    private boolean isDatesAlreadyRequested(List<VcPeriodosVacaciones> solicitudesVacacionesList ,
                                            java.sql.Date fechaInicioSolicitud, java.sql.Date fechaFinSolicitud){
        VcPeriodosVacaciones periodoVacacionesEmpleado;
        boolean error = false;
        Integer idEstado;
        for(int i=0; i<solicitudesVacacionesList.size() && !error; i++){
            periodoVacacionesEmpleado = solicitudesVacacionesList.get(i);

            VcSolicitudesVacaciones vcSolicitudesVacaciones;
            vcSolicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(periodoVacacionesEmpleado.getIdSolicitudVacaciones());

            idEstado = vcSolicitudesVacaciones.getIdEstadoVacaciones();

            // Solo se comprueban las solicitudes cuyo estado es "Pendiente", "Validada", "Disfrutada", "Disfrutada/Pendiente"
            // o aquellas que han sido creadas en la misma llamada a save
            if(!idEstado.equals(EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones()) &&
                            !idEstado.equals(EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones()) &&
                            !idEstado.equals(EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones()) &&
                            !idEstado.equals(EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones())){

                error = (fechaInicioSolicitud.getTime() <= periodoVacacionesEmpleado.getFechaFin().getTime()) &&
                        (fechaFinSolicitud.getTime() >= periodoVacacionesEmpleado.getFechaInicio().getTime());
            }
        }
        return error;
    }

    ////////////////////////////////////////////////// Correos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    /**
     * Envia correos correspondientes validacion/rechazo de solicitud de vacaciones
     * @param solicitudVacaciones solicitud de vacaciones a validar o rechazar
     * @param empleado empleado que ha solicitado las vacaciones
     * @param proyectosEmpleadoList proyectos en los que se encuentra el empleado
     * @param validacion boolean para saber si se envía un correo de validar o de rechazar
     * @throws MessagingException Si falla el envio de correos
     */
    private void sendMailValidateOrRejectVacationPeriodRRHH(VcSolicitudesVacaciones solicitudVacaciones, EmEmpleados empleado,List<PrProyectos> proyectosEmpleadoList, Boolean validacion ) throws MessagingException {

        List <VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findByIdSolicitudVacaciones(solicitudVacaciones.getIdSolicitudVacaciones());
        String userLoggedin = SecurityUtils.getCurrentUserLogin();
        List<String> periodos = new ArrayList<>();
        String periodo;

        for( VcPeriodosVacaciones per: periodosVacaciones){

            LocalDate fechaInicio = per.getFechaInicio().toLocalDate();
            LocalDate fechaFin = per.getFechaFin().toLocalDate();

            String fechaInicioFormated = fechaInicio.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
            String fechaFinFormated = fechaFin.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));

            if(fechaInicio.equals(fechaFin)){
                 periodo = fechaInicioFormated;
            }else{
                 periodo = fechaInicioFormated + " - " + fechaFinFormated;
            }
            periodos.add(periodo);
        }

        String emailEmpleado = empleado.getEmail();
        String emailManager = empleado.getManager().getEmail();
        String emailPL;
        String asunto;
        String cuerpo;
        String nombreCompletoEmpleado = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String proyectoIdNombre;

        //Si se valida una solicitud de vacaciones
        if(Boolean.TRUE.equals(validacion)){
            // Enviamos mail al empleado solicitante
            //asunto = String.format(MailConstants.VACATION_REQUEST_VALIDATED_BY_RRHH_SUBJECT, nombreCompletoEmpleado);
            cuerpo = String.format(MailConstants.VACATION_REQUEST_VALIDATED_BY_RRHH_BODY, periodos) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;

            try {
                mailService.solicitudVacacionesValidada(userLoggedin,emailEmpleado, cuerpo);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        //Si se rechaza una solicitud de vacaciones
        else{
            // Se envía correo al PL del empleado
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {

                proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                emailPL = proyectoAux.getResponsableTecnico().getEmail();
                cuerpo = String.format(MailConstants.VACATION_REQUEST_REJECTED_BY_RRHH_PL_BODY,
                        nombreCompletoEmpleado, proyectoIdNombre, periodos,solicitudVacaciones.getDescripcion()) +
                        MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
                try {
                    mailService.solicitudVacacionesRechazada(userLoggedin, emailPL, cuerpo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // Se envía correo al manager del empleado
            cuerpo = String.format(MailConstants.VACATION_REQUEST_REJECTED_BY_RRHH_MANAGER_BODY,
                    nombreCompletoEmpleado, periodos, solicitudVacaciones.getDescripcion()) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            try {
                mailService.solicitudVacacionesRechazada(userLoggedin, emailManager, cuerpo);
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Enviamos mail al empleado solicitante
            cuerpo = String.format(MailConstants.VACATION_REQUEST_REJECTED_BY_RRHH_BODY, periodos,solicitudVacaciones.getDescripcion()) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            try {
                mailService.solicitudVacacionesRechazada(userLoggedin, emailEmpleado, cuerpo);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    /**
     * Método para enviar correos de notificación a los empleados cuando el manager responde a la solicitud de vacaciones
     * @param empleado el empleado al que hay que enviarle el correo
     * @param idSolicitud el id de la solicitud a la que ha respondido el manager
     * @param isValidated true si se ha validado o false si se ha rechazado
     * @param comment el comentario del manager en caso de que haya rechazado la solicitud
     * @throws IntranetException si hay un fallo al enviar el correo
     */
    private void sendNotificationWithManagerResponse2ValidationRequest(@NotNull EmEmpleados empleado,
                                                                       @NotNull Integer idSolicitud,
                                                                       boolean isValidated,
                                                                       String comment)
            throws Exception {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Generating notification email with manager response to holiday request {}, to employee {} ",
                userLogged, idSolicitud, empleado.getIdCiaEmpleado());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT);
        String subject;
        String body;
        String nombreManager = empleado.getManager().getNombre() + " " + empleado.getManager().getPrimerApellido() +" "
                + empleado.getManager().getSegundoApellido();
        List<VcPeriodosVacaciones> periodosVacacionesList = periodosVacacionesRepository.findByIdSolicitudVacaciones(
                idSolicitud);

        StringBuilder periodosString = new StringBuilder();
        periodosString.append("[");
        for (VcPeriodosVacaciones periodo : periodosVacacionesList){
            periodosString.append(" ").append(periodo.getFechaInicio().toLocalDate().format(formatter)).append(" - ")
            .append(periodo.getFechaFin().toLocalDate().format(formatter)).append(",");
        }
        periodosString.append("]");

        if (isValidated){
            subject = String.format(VACATION_REQUEST_VALIDATED_BY_MANAGER_SUBJECT, idSolicitud);
            body = String.format(VACATION_REQUEST_VALIDATED_BY_MANAGER_BODY, nombreManager,
                    idSolicitud,periodosString);
        }else {
            subject = String.format(VACATION_REQUEST_REJECTED_BY_MANAGER_SUBJECT, idSolicitud);
            body = String.format(VACATION_REQUEST_REJECTED_BY_MANAGER_BODY, nombreManager,
                    idSolicitud,periodosString,comment);
        }
        try {
            log.info("[{}] - Sending notification email with manager response to holiday request {}, to employee {} ",
                    userLogged, idSolicitud, empleado.getIdCiaEmpleado());

            mailService.solicitudVacaciones(userLogged, empleado.getEmail(), body);

        } catch (MessagingException messagingException) {
            log.error(ERROR_SENDING_EMAIL, userLogged, empleado.getEmail());
            log.error(LOG_ERROR_RESPONSE, userLogged,messagingException.getClass().getSimpleName(),
                    messagingException.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged,Utilities.printStackTrace(messagingException));
            throw new IntranetException(ERROR_SENDING_NOTIFICATION_EMAIL);
        }
    }

    /**
     * Método para enviar correos de notificación a los empleados cuando se completa la validación de los PL o cuando
     * es rechazada
     * @param empleado el empleado al que hay que enviarle el correo
     * @param projectLeader el empleado que ha rechazado la solicitud
     * @param idSolicitud el id de la solicitud en la que se ha completado el proceso
     * @param isValidated true si se ha validado o false si se ha rechazado
     * @param isValidatedByManager si se ha validado también por el manager
     * @param comment el comentario en caso de que haya rechazado la solicitud
     * @throws IntranetException si hay un fallo al enviar el correo
     */
    private void sendNotificationWithPLValidationRequest(@NotNull EmEmpleados empleado,
                                                         EmEmpleados projectLeader,
                                                         @NotNull Integer idSolicitud,
                                                         boolean isValidated,
                                                         boolean isValidatedByManager,
                                                         String comment)
            throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Generating notification email with PLs to holiday request {}, to employee {} ",
                userLogged, idSolicitud, empleado.getIdCiaEmpleado());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT);
        String subject;
        String body;
        String nombrePL = projectLeader.getNombre() + " " + projectLeader.getPrimerApellido() +" "
                + projectLeader.getSegundoApellido();
        List<VcPeriodosVacaciones> periodosVacacionesList = periodosVacacionesRepository.findByIdSolicitudVacaciones(
                idSolicitud);

        StringBuilder periodosString = new StringBuilder();
        periodosString.append("[");
        for (VcPeriodosVacaciones periodo : periodosVacacionesList){
            periodosString.append(" ").append(periodo.getFechaInicio().toLocalDate().format(formatter)).append(" - ")
                    .append(periodo.getFechaFin().toLocalDate().format(formatter)).append(",");
        }
        periodosString.append("]");

        if (isValidated){
            if (isValidatedByManager){
                subject = String.format(VACATION_REQUEST_VALIDATED_BY_PLS_AND_MANAGER_SUBJECT, idSolicitud);
                body = String.format(VACATION_REQUEST_VALIDATED_BY_PLS_AND_MANAGER_BODY, idSolicitud,periodosString);
            }else {
                subject = String.format(VACATION_REQUEST_VALIDATED_BY_PLS_SUBJECT, idSolicitud);
                body = String.format(VACATION_REQUEST_VALIDATED_BY_PLS_BODY, idSolicitud,periodosString);
            }

        }else {
            subject = String.format(VACATION_REQUEST_REJECTED_BY_PL_SUBJECT, idSolicitud);
            body = String.format(VACATION_REQUEST_REJECTED_BY_PL_BODY, nombrePL,
                    idSolicitud,periodosString,comment);
        }
        try {
            log.info("[{}] - Sending notification email with response to holiday request {}, to employee {} ",
                    userLogged, idSolicitud, empleado.getIdCiaEmpleado());

             mailService.solicitudVacaciones(userLogged, empleado.getEmail(), body);

        } catch (MessagingException messagingException) {
            log.error(ERROR_SENDING_EMAIL, userLogged, empleado.getEmail());
            log.error(LOG_ERROR_RESPONSE, userLogged,messagingException.getClass().getSimpleName(),
                    messagingException.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged,Utilities.printStackTrace(messagingException));
            throw new IntranetException(ERROR_SENDING_NOTIFICATION_EMAIL);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * Metodo para avisar al manager de que ha recibido una solicitud de vacaciones
     * @param empleado el empleado que hace la solicitud
     * @param idSolicitud el id de la solicitud
     * @throws IntranetException si falla en envío del correo
     */
    private void sendNotification2Manager2ValidateRequest(@NotNull EmEmpleados empleado,
                                                         @NotNull Integer idSolicitud)
            throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Generating notification email to manager for request {} of employee {} ",
                userLogged, idSolicitud, empleado.getIdCiaEmpleado());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT);
        String subject;
        String body;
        String nombreEmpleado = empleado.getNombre() + " " + empleado.getPrimerApellido() +" "
                + empleado.getSegundoApellido();
        List<VcPeriodosVacaciones> periodosVacacionesList = periodosVacacionesRepository.findByIdSolicitudVacaciones(
                idSolicitud);

        StringBuilder periodosString = new StringBuilder();
        periodosString.append("[");
        for (VcPeriodosVacaciones periodo : periodosVacacionesList){
            periodosString.append(" ").append(periodo.getFechaInicio().toLocalDate().format(formatter)).append(" - ")
                    .append(periodo.getFechaFin().toLocalDate().format(formatter)).append(",");
        }
        periodosString.append("]");


        subject = String.format(MANAGER_PENDIENTE_SUBJECT, nombreEmpleado);
        body = String.format(MANAGER_PENDIENTE_BODY, nombreEmpleado, periodosString);

        try {
            log.info("[{}] - Sending notification email to manager for holiday request {} of employee {} ",
                    userLogged, idSolicitud, empleado.getIdCiaEmpleado());
            mailService.solicitudVacaciones(userLogged, empleado.getManager().getEmail(), body);

        } catch (MessagingException messagingException) {
            log.error(ERROR_SENDING_EMAIL, userLogged, empleado.getEmail());
            log.error(LOG_ERROR_RESPONSE, userLogged,messagingException.getClass().getSimpleName(),
                    messagingException.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged,Utilities.printStackTrace(messagingException));
            throw new IntranetException(ERROR_SENDING_NOTIFICATION_EMAIL);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Metodo para avisar a RRHH de que ha recibido una solicitud de vacaciones que tiene que validar
     * @param empleado el empleado que hace la solicitud
     * @param idSolicitud el id de la solicitud
     * @throws IntranetException si falla en envío del correo
     */
    private void sendNotification2RRHH2ValidateRequest(@NotNull EmEmpleados empleado,
                                                          @NotNull Integer idSolicitud)

            throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Generating notification email to RRHH for request {} of employee {} ",
                userLogged, idSolicitud, empleado.getIdCiaEmpleado());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT);
        String subject;
        String body;
        String nombreEmpleado = empleado.getNombre() + " " + empleado.getPrimerApellido() +" "
                + empleado.getSegundoApellido();
        List<VcPeriodosVacaciones> periodosVacacionesList = periodosVacacionesRepository.findByIdSolicitudVacaciones(
                idSolicitud);

        StringBuilder periodosString = new StringBuilder();
        periodosString.append("[");
        for (VcPeriodosVacaciones periodo : periodosVacacionesList){
            periodosString.append(" ").append(periodo.getFechaInicio().toLocalDate().format(formatter)).append(" - ")
                    .append(periodo.getFechaFin().toLocalDate().format(formatter)).append(",");
        }
        periodosString.append("]");


        subject = String.format(RRHH_PENDIENTE_SUBJECT, nombreEmpleado);
        body = String.format(RRHH_PENDIENTE_BODY, nombreEmpleado, periodosString);

        try {
            log.info("[{}] - Sending notification email to RRHH for holiday request {} of employee {} ",
                    userLogged, idSolicitud, empleado.getIdCiaEmpleado());
            mailService.solicitudVacaciones(userLogged, env.getProperty(ENV_MAIL_RRHH), body);

        } catch (MessagingException messagingException) {
            log.error(ERROR_SENDING_EMAIL, userLogged, empleado.getEmail());
            log.error(LOG_ERROR_RESPONSE, userLogged,messagingException.getClass().getSimpleName(),
                    messagingException.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged,Utilities.printStackTrace(messagingException));
            throw new IntranetException(ERROR_SENDING_NOTIFICATION_EMAIL);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
