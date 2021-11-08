package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.enums.RolesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import es.futurespace.intranet.utils.mail.MailSender;

import javafx.util.Pair;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.env.Environment;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static java.time.temporal.ChronoUnit.DAYS;

@Service
public class VacacionesServiceImpl implements VacacionesService {

    private static final Logger log = FsLogManager.getLogger(VacacionesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

    /* Constantes de clase */
    // Opciones del gestor de envio de correos de vacaciones
    private static final String MAIL_OPTION_SAVE = "save";
    private static final String MAIL_OPTION_CANCEL = "cancel";
    private static final String MAIL_OPTION_REMINDER = "reminder";
    private static final String MAIL_OPTION_VALIDATION = "validation";
    private static final String MAIL_DATE_FORMAT = "dd/MM/yyyy";
    private static final String ENV_MAIL_RRHH = "mail.rrhh";

    private static final int ID_PENDIENTE_PL = 10;
    private static final int ID_PENDIENTE_MANAGER = 11;
    private static final int ID_PENDIENTE_RRHH = 12;
    private static final int ID_DISFRUTADA_PENDIENTE_RRHH = 19;

    private static final int ID_CIA_FUTURE_SPACE = 0;

    private final MailSender mailSender;
    private final Environment env;
    private final EmpleadosService empleadosService;
    private final EquiposTrabajoService equiposTrabajoService;
    private final SolicitudesVacacionesRepository solicitudesVacacionesRepository;
    private final SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository;
    private final VacacionesAuxService vacacionesAuxService;
    private final CalendarioRepository calendarioRepository;

    public VacacionesServiceImpl(@Qualifier("smtpMailSender") MailSender mailSender, Environment env,
                                 EmpleadosService empleadosService, EquiposTrabajoService equiposTrabajoService,
                                 SolicitudesVacacionesRepository solicitudesVacacionesRepository,
                                 SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository,
                                 @Lazy VacacionesAuxService vacacionesAuxService, CalendarioRepository calendarioRepository) {
        this.mailSender = mailSender;
        this.env = env;
        this.empleadosService = empleadosService;
        this.equiposTrabajoService = equiposTrabajoService;
        this.solicitudesVacacionesRepository = solicitudesVacacionesRepository;
        this.solicitudesVacacionesProyectoRepository = solicitudesVacacionesProyectoRepository;
        this.vacacionesAuxService = vacacionesAuxService;
        this.calendarioRepository = calendarioRepository;
    }

    //////////////////////////////////////////////// Solicitudes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    /**
     * Devuelve todos los empleados pendientes de validar la solicitud de vacaciones dada por su idSolicitud
     * @param idSolicitud id de la solicitud de la que obtener los validadores pendientes
     * @return List<VcSolicitudesVacaciones> lista con las solicitudes de vacaciones del empleado
     */
    @Override
    public List<EmEmpleados> getPendingValidatorsOfVacationRequest(Integer idSolicitud) {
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
     * @return List<VcSolicitudesVacaciones> lista con las solicitudes de vacaciones del empleado
     */
    @Override
    public List<VcSolicitudesVacaciones> getUserVacationRequests(Integer idCiaEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting vacation request of employee with idCia: {}"
                , userLoggedIn, idCiaEmpleado);

        try {
            return solicitudesVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve las solicitudes de vacaciones activas (PENDIENTES o VALIDADAS) dentro del rango de fechas especificado
     * @param idOffice id de oficina correspondiente a los empleados asociados a las solicitudes de vacaciones
     * @param fechaInicio fecha de inicio del rango
     * @param fechaFin fecha fin del rango
     * @return List<VcSolicitudesVacaciones> lista on las solicitudes activas dentro del rango
     */
    /*@Override
    public List<VcSolicitudesVacaciones> getActiveVacationRequestByIdOfficeBetweenDates(Integer idOffice, Date fechaInicio, Date fechaFin){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting active vacation request between {} and {} corresponding to the office with id {}"
                , userLoggedIn, fechaInicio, fechaFin, idOffice);
        try {
            return solicitudesVacacionesRepository.findActiveVacationRequestByIdOfficeBetweenDates(idOffice, fechaInicio,fechaFin);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }*/

    /**
     * Guarda todas las solicitudes de vacaciones de la lista vacationRequestList en BD del empleado dado por su idCia y
     * su idOficina
     * @param idCiaEmpleado idCia del empleado que al que se le quieren guardar vacaciones
     * @param diasSolicitados lista de solicitudes de vacaciones que se quieren guardar
     * @return List<VcSolicitudesVacaciones> lista de todas las solicitudes de vacaciones del empleado dado por su idCio e idOficina
     * @throws IntranetException: Error al validar las solicitudes o los parametros de entrada
     * @throws MessagingException: Error al enviar correos
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class, isolation = Isolation.SERIALIZABLE)
    public List<VcSolicitudesVacaciones> saveUserVacationRequests(List<Date> diasSolicitados, Integer idCiaEmpleado) throws IntranetException, MessagingException {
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
            CaCalendariosVacaciones calendariosVacaciones = vacacionesAuxService.getVacationDataByIdOfficeAndYear(
                    empleadoSolicitante.getIdOficina(), diasSolicitados.get(0).toLocalDate().getYear());
            if(calendariosVacaciones == null){
                log.error("[{}] Vacation calendar for year {} not found. Throwing {}",
                        userLoggedIn, idCiaEmpleado, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.VACATION_CALENDAR_NOT_FOUND);
            }
            /* Ordenacion de dias solicitados */
            Collections.sort(diasSolicitados);

            /* Validacion de dias, generacion de solicitudes y guardado */
            List<VcSolicitudesVacaciones> generatedRequest = new ArrayList<>();
            if(!diasSolicitados.isEmpty()) {
                List<PrProyectos> proyectsEmployeeList = equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(idCiaEmpleado, new Date(System.currentTimeMillis()));

                validateDatesRequested(diasSolicitados, empleadoSolicitante, calendariosVacaciones, userLoggedIn);
                generatedRequest = generateVacationRequest(diasSolicitados,
                        empleadoSolicitante, calendariosVacaciones,proyectsEmployeeList, userLoggedIn, userUidCia);

                /* Repeat operations for every vacation requests generated*/
                for (VcSolicitudesVacaciones vacationRequest : generatedRequest) {
                    /* Updating pending vacation days of the employee */
                    empleadosService.updateVacationDaysEmployee(
                            idCiaEmpleado,
                            Optional.ofNullable(vacationRequest.getDiasPasadoConsumidos()).orElse(0),
                            Optional.ofNullable(vacationRequest.getDiasPresenteConsumidos()).orElse(0),
                            userUidCia);

                    /* Save requested days */
                    solicitudesVacacionesRepository.saveAndFlush(vacationRequest);
                    saveVacationRequestsProject(vacationRequest, proyectsEmployeeList);

                    /* Sending mails to validators */
                    vacationRequestMailSender(vacationRequest, MAIL_OPTION_SAVE, userUidCia);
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
     * Cancela una solicitud de vacaciones dada por su idSolicitudVacaciones
     * @param idSolicitudVacaciones identificador único de la solicitud de vacaciones
     * @param userUidCia idCia del usuario que cancela las vacaciones
     * @return VcSolicitudesVacaciones objeto solicitud de vacaciones borrado
     * @throws IntranetException: Fallo de las validaciones
     * @throws MessagingException: Error al enviar correos NULL_ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    public VcSolicitudesVacaciones cancelVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException {
        String userLoggedIn = userUidCia == ID_CIA_FUTURE_SPACE?
                empleadosService.findEmpleadoByIdCia(ID_CIA_FUTURE_SPACE).getNombre() :
                SecurityUtils.getCurrentUserLogin();


        log.info("[{}] Canceling vacation request with id: {}",
                userLoggedIn, idSolicitudVacaciones);

        try {
            VcSolicitudesVacaciones cancelledVacationRequest;

            /* Validations */
            if(idSolicitudVacaciones == null){
                log.error("[{}] Id vacation request must not be null. Throwing {}",
                        userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NULL_ID);
            }

            Optional<VcSolicitudesVacaciones> response = solicitudesVacacionesRepository.findById(idSolicitudVacaciones);

            if(!response.isPresent()){
                log.error("[{}] Vacation request with id: {} not found. Throwing {}",
                        userLoggedIn, idSolicitudVacaciones, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NULL_ID);
            }
            else{
                cancelledVacationRequest = response.get();
                validateCancelVacationRequest(cancelledVacationRequest, userUidCia);
            }

            CaCalendarios diasFestivos = calendarioRepository.findFestiveDateBetweenDates(response.get().getFechaInicio(), response.get().getFechaFin());

            /* Choosing proper description */
            String descripcionCancelacion;
            if(userUidCia == ID_CIA_FUTURE_SPACE && diasFestivos == null){
                descripcionCancelacion = "Cancelada por FUTURE SPACE";
            }
            else if (cancelledVacationRequest.getIdCiaEmpleado().equals(userUidCia) && diasFestivos == null){
                descripcionCancelacion = "Cancelada por el usuario";

            }
            else if(diasFestivos != null){
                descripcionCancelacion = "Cancelada por establecerse el/los día/s "+ diasFestivos.getFechaCalendario() + " como no laborables. Por favor, vuelva a solicitarlas";
            }

            else{
                EmEmpleados empleadoCancelador = empleadosService.findEmpleadoByIdCia(userUidCia);
                descripcionCancelacion = "Cancelada por " + empleadoCancelador.getNombre() + " " + empleadoCancelador.getPrimerApellido() + " " + empleadoCancelador.getSegundoApellido();
            }

            /* Updating vacation state to cancel */
            empleadosService.updateVacationDaysEmployee(
                    cancelledVacationRequest.getIdCiaEmpleado(),
                    - Optional.ofNullable(cancelledVacationRequest.getDiasPasadoConsumidos()).orElse(0),
                    - Optional.ofNullable(cancelledVacationRequest.getDiasPresenteConsumidos()).orElse(0),
                    userUidCia);

            solicitudesVacacionesRepository.updateEstadoVacaciones(
                    idSolicitudVacaciones,
                    EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones(),
                    userUidCia, descripcionCancelacion);

            solicitudesVacacionesProyectoRepository.updateStateByIdVacationRequest(
                    idSolicitudVacaciones,
                    EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());

            /* Sending mails only if the user is not FUTURE SPACE */
            if(userUidCia != ID_CIA_FUTURE_SPACE) {
                vacationRequestMailSender(cancelledVacationRequest, MAIL_OPTION_CANCEL, userUidCia);
            }

            return cancelledVacationRequest;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Actualiza el estado de una solicitud de vacaciones a disfrutada
     * @param idSolicitudVacaciones id de la solicitud de vacaciones a actualizar
     * @param userUidCia idCia del usuario que realiza la operacion
     */
    @Override
    public void enjoyVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException {
        String userLoggedIn = userUidCia == ID_CIA_FUTURE_SPACE?
                empleadosService.findEmpleadoByIdCia(ID_CIA_FUTURE_SPACE).getNombre() :
                SecurityUtils.getCurrentUserLogin();

        log.info("[{}] Updating state of vacation request with id {} to [{}]",
                userLoggedIn, idSolicitudVacaciones, EstadoVacacionesEnum.DISFRUTADA);

        try {
            VcSolicitudesVacaciones enjoyedVacationRequest;

            /* Validations */
            if(idSolicitudVacaciones == null){
                log.error("[{}] Id vacation request must not be null. Throwing {}",
                        userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NULL_ID);
            }

            Optional<VcSolicitudesVacaciones> response = solicitudesVacacionesRepository.findById(idSolicitudVacaciones);

            if(!response.isPresent()){
                log.error("[{}] Vacation request with id: {} not found. Throwing {}",
                        userLoggedIn, idSolicitudVacaciones, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NULL_ID);
            }
            else{
                enjoyedVacationRequest = response.get();
                if(!enjoyedVacationRequest.getIdEstadoVacaciones().equals(EstadoVacacionesEnum.VALIDADA.getIdEstadoVacaciones())){
                    log.error("[{}] Only vacation request with \"Validated\" can be enjoyed: Current state [{}]. Throwing {}",
                            userLoggedIn, enjoyedVacationRequest.getEstadoVacaciones().getEstado(), IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.INVALID_VACATION_STATE);
                }

            }

            /* Updating vacation state to enjoyed */
            solicitudesVacacionesRepository.updateEstadoVacaciones(
                    idSolicitudVacaciones,
                    EstadoVacacionesEnum.DISFRUTADA.getIdEstadoVacaciones(),
                    userUidCia,
                    EstadoVacacionesEnum.DISFRUTADA.getDescripcion());

            solicitudesVacacionesProyectoRepository.updateStateByIdVacationRequest(
                    idSolicitudVacaciones,
                    EstadoVacacionesEnum.DISFRUTADA.getIdEstadoVacaciones());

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
    public void vacationRequestMailSender(VcSolicitudesVacaciones solicitudVacaciones, String tipoOperacion, Integer userUidCia) throws IntranetException, MessagingException {
        String userLoggedIn = userUidCia == ID_CIA_FUTURE_SPACE ?
                empleadosService.findEmpleadoByIdCia(ID_CIA_FUTURE_SPACE).getNombre() :
                SecurityUtils.getCurrentUserLogin();

        EmEmpleados empleadoSolicitante = empleadosService.findEmpleadoByIdCia(solicitudVacaciones.getIdCiaEmpleado());
        List<PrProyectos> proyectosEmpleadoList;

        log.info("[{}] Sending vacation mails for operation: \"{}\"; idVacationRequest: {}; requestDates: {} - {}",
                userLoggedIn, tipoOperacion, solicitudVacaciones.getIdSolicitudVacaciones(),
                solicitudVacaciones.getFechaInicio().toLocalDate(), solicitudVacaciones.getFechaFin().toLocalDate());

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
                proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(solicitudVacaciones.getIdSolicitudVacaciones());
                sendMailCancelVacationRequest(solicitudVacaciones, empleadoSolicitante, proyectosEmpleadoList);
            }

            /* Enviar correo de RECORDATORIO*/
            if (tipoOperacion.equals(MAIL_OPTION_REMINDER)) {

                boolean urgente = 1 >= vacacionesAuxService.getWorkdaysBetweenDates(
                        Date.valueOf(LocalDate.now()),
                        solicitudVacaciones.getFechaInicio(),
                        solicitudVacaciones.getEmpleado().getIdOficina()).size();

                proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(solicitudVacaciones.getIdSolicitudVacaciones());
                sendMailReminderVacationRequest(solicitudVacaciones, urgente, proyectosEmpleadoList);
            }

            /* Enviar correo de VALIDACION*/
            if (tipoOperacion.equals(MAIL_OPTION_VALIDATION)) {
                // TODO v: Implementar al realizar validaciones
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
    private void sendMailReminderVacationRequest(VcSolicitudesVacaciones solicitudVacaciones, boolean urgente, List<PrProyectos> proyectosEmpleadoList) throws MessagingException {
        LocalDate fechaInicio = solicitudVacaciones.getFechaInicio().toLocalDate();
        LocalDate fechaFin = solicitudVacaciones.getFechaFin().toLocalDate();
        EmEmpleados empleado = solicitudVacaciones.getEmpleado();

        String emailManager = empleado.getManager().getEmail();
        String emailPL;
        String fechaInicioFormated = fechaInicio.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
        String fechaFinFormated = fechaFin.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));

        String asunto;
        String cuerpo;
        String nombreCompletoEmpleado = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String nombreCompletoIdCiaEmpleado = empleado.getIdCiaEmpleado() + " - " + empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String proyectoIdNombre;
        String asuntoUrgente = urgente? MailConstants.URGENT_VACATION_VALIDATION_MAIL_SUBJET: "";
        String cuerpoUrgente = urgente? MailConstants.URGENT_VACATION_VALIDATION_MAIL_BODY: "";

        switch (solicitudVacaciones.getIdEstadoVacaciones()){
            case ID_PENDIENTE_PL:
                for (PrProyectos proyectoAux : proyectosEmpleadoList) {

                    proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                    emailPL = proyectoAux.getResponsableTecnico().getEmail();

                    asunto = asuntoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_PL_SUBJECT, nombreCompletoEmpleado);
                    cuerpo = cuerpoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_PL_BODY,
                            nombreCompletoEmpleado, proyectoIdNombre, fechaInicioFormated, fechaFinFormated);

                    mailSender.send(emailPL, "", asunto, cuerpo);
                }
                break;

            case ID_PENDIENTE_MANAGER:

                asunto = asuntoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_MANAGER_SUBJECT, nombreCompletoEmpleado);
                cuerpo = cuerpoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_MANAGER_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated);

                mailSender.send(emailManager, "", asunto, cuerpo);
                break;

            case ID_PENDIENTE_RRHH:
                asunto = asuntoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_SUBJECT, nombreCompletoIdCiaEmpleado);
                cuerpo = cuerpoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated);

                mailSender.send(env.getProperty(ENV_MAIL_RRHH), "", asunto, cuerpo);
                break;

            case ID_DISFRUTADA_PENDIENTE_RRHH:
                asunto = String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_SUBJECT, nombreCompletoIdCiaEmpleado);
                cuerpo = String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated);

                mailSender.send(env.getProperty(ENV_MAIL_RRHH), "", asunto, cuerpo);
                break;
            default: break;

        }

    }

    //TODO vfernandez: Modificar los correos de cancelacion para que varie su contenido si la solicitud
    // de vacaciones es cancelada por otro usuario
    /**
     * Envia correos correspondientes de cancelacion de vacaciones
     * @param solicitudVacaciones solicitud de vacaciones cancelada
     * @param empleado empleado que cancelo la solicitud
     * @param proyectosEmpleadoList lista de proyectos en los que se encuentra el empleado
     * @throws MessagingException Si falla el envio de correos
     */
    private void sendMailCancelVacationRequest(VcSolicitudesVacaciones solicitudVacaciones, EmEmpleados empleado, List<PrProyectos> proyectosEmpleadoList) throws MessagingException {
        CtEstadosVacaciones estadoSolicitud = solicitudVacaciones.getEstadoVacaciones();
        LocalDate fechaInicio = solicitudVacaciones.getFechaInicio().toLocalDate();
        LocalDate fechaFin = solicitudVacaciones.getFechaFin().toLocalDate();

        String emailManager = empleado.getManager().getEmail();
        String emailPL;
        String emailEmpleado = empleado.getEmail();
        String fechaInicioFormated = fechaInicio.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
        String fechaFinFormated = fechaFin.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));

        String asunto;
        String cuerpo;
        String nombreCompletoEmpleado = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String nombreCompletoIdCiaEmpleado = empleado.getIdCiaEmpleado() + " - " + empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String proyectoIdNombre;

        // Si la solicitud a cancelar esta PENDIENTE de VALIDACION PL
        if(estadoSolicitud.getIdEstadoVacaciones().equals(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones())){
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {

                proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                emailPL = proyectoAux.getResponsableTecnico().getEmail();

                asunto = String.format(MailConstants.CANCEL_VACATION_REQUEST_PL_SUBJECT, nombreCompletoEmpleado);
                cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_PL_BODY,
                        nombreCompletoEmpleado, proyectoIdNombre, fechaInicioFormated, fechaFinFormated) +
                        MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;

                mailSender.send(emailPL, "", asunto, cuerpo);
            }
        }
        // Si la solicitud a cancelar esta PENDIENTE de VALIDACION MANAGER
        if(estadoSolicitud.getIdEstadoVacaciones().equals(EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones())){
            asunto = String.format(MailConstants.CANCEL_VACATION_REQUEST_MANAGER_SUBJECT, nombreCompletoEmpleado);
            cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_MANAGER_BODY,
                    nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            mailSender.send(emailManager,"", asunto , cuerpo);
        }
        // Si la solicitud a cancelar esta PENDIENTE de VALIDACION RRHH o esta VALIDADA
        if(estadoSolicitud.getIdEstadoVacaciones().equals(EstadoVacacionesEnum.PENDIENTE_RRHH.getIdEstadoVacaciones()) ||
                estadoSolicitud.getIdEstadoVacaciones().equals(EstadoVacacionesEnum.VALIDADA.getIdEstadoVacaciones())){

            asunto = String.format(MailConstants.CANCEL_VACATION_REQUEST_RRHH_SUBJECT, nombreCompletoIdCiaEmpleado);
            cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_RRHH_BODY,
                    nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            mailSender.send(env.getProperty(ENV_MAIL_RRHH), "", asunto , cuerpo);

            asunto = String.format(MailConstants.CANCEL_VACATION_REQUEST_MANAGER_SUBJECT, nombreCompletoEmpleado);
            cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_MANAGER_BODY,
                    nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            mailSender.send(emailManager,"", asunto , cuerpo);
        }

        CaCalendarios diasFestivos = calendarioRepository.findFestiveDateBetweenDates(solicitudVacaciones.getFechaInicio(),solicitudVacaciones.getFechaFin());

        // Por ultimo enviamos mail informativo al empleado
        asunto = String.format(MailConstants.CANCEL_VACATION_REQUEST_EMPLOYEE_SUBJECT, nombreCompletoEmpleado);

        if(diasFestivos != null){ //Si en el periodo de la solicitud hay un día festivo establecido

            LocalDate diaFestivo = diasFestivos.getFechaCalendario().toLocalDate();
            String diasFestivosFormated = diaFestivo.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));

            cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_HOLIDAYS_BODY,
                    fechaInicioFormated, fechaFinFormated, diasFestivosFormated) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
        }else {
            cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_EMPLOYEE_BODY,
                    fechaInicioFormated, fechaFinFormated) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
        }
        mailSender.send(emailEmpleado, "", asunto, cuerpo);

    }

    /**
     * Envia correos correspondientes de solicitud de vacaciones
     * @param solicitudVacaciones solicitud de vacaciones creada
     * @param empleado empleado que ha solicitado las vacaciones
     * @param proyectosEmpleadoList proyectos en los que se encuentra el empleado
     * @throws MessagingException Si falla el envio de correso
     */
    private void sendMailSaveVacationRequest(VcSolicitudesVacaciones solicitudVacaciones,  EmEmpleados empleado, List<PrProyectos> proyectosEmpleadoList) throws MessagingException {
        LocalDate fechaInicio = solicitudVacaciones.getFechaInicio().toLocalDate();
        LocalDate fechaFin = solicitudVacaciones.getFechaFin().toLocalDate();
        int diasEntreInicioActual = (int) DAYS.between(LocalDate.now(), fechaInicio);

        String emailManager = empleado.getManager().getEmail();
        String emailPL;
        String emailEmpleado = empleado.getEmail();
        String fechaInicioFormated = fechaInicio.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
        String fechaFinFormated = fechaFin.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));

        String asunto;
        String cuerpo;
        String nombreCompletoEmpleado = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String nombreCompletoIdCiaEmpleado = empleado.getIdCiaEmpleado() + " - " + empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        String proyectoIdNombre;


        if(diasEntreInicioActual <= 0){             // Dia solicitado MENOR o IGUAL a fecha actual

            // Correito a RRHH para que valide
            asunto = String.format(MailConstants.SAVE_VACATION_REQUEST_RRHH_SUBJECT, nombreCompletoIdCiaEmpleado);
            cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_RRHH_BODY,
                    nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated) +
                    MailConstants.NOT_INFORMATIVE_VACATION_REQUEST_MAIL;
            mailSender.send(env.getProperty(ENV_MAIL_RRHH),"", asunto , cuerpo);

            // Correito informativo al manager para que sepa lo que ha hecho el empleado
            asunto = String.format(MailConstants.SAVE_VACATION_REQUEST_MANAGER_SUBJECT, nombreCompletoEmpleado);
            cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_MANAGER_BODY,
                    nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated) +
                    MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
            mailSender.send(emailManager,"", asunto , cuerpo);
        }
        else{                                       // Dia solicitado MAYOR a fecha actual
            if(proyectosEmpleadoList.isEmpty()) {    // El empleado solicitante NO esta en ningun proyecto

                asunto = String.format(MailConstants.SAVE_VACATION_REQUEST_MANAGER_SUBJECT, nombreCompletoEmpleado);
                cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_MANAGER_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated) +
                        MailConstants.NOT_INFORMATIVE_VACATION_REQUEST_MAIL;
                mailSender.send(emailManager,"", asunto , cuerpo);
            }
            else{                               // El empleado solicitante SI esta en algun proyecto
                for (PrProyectos proyectoAux : proyectosEmpleadoList) {

                    proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                    emailPL = proyectoAux.getResponsableTecnico().getEmail();

                    asunto = String.format(MailConstants.SAVE_VACATION_REQUEST_PL_SUBJECT, nombreCompletoEmpleado);
                    cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_PL_BODY,
                            nombreCompletoEmpleado, proyectoIdNombre, fechaInicioFormated, fechaFinFormated) +
                            MailConstants.NOT_INFORMATIVE_VACATION_REQUEST_MAIL;

                    mailSender.send(emailPL, "", asunto, cuerpo);
                }
            }
        }


        // Por ultimo enviamos mail al empleado solicitante
        asunto = String.format(MailConstants.SAVE_VACATION_REQUEST_EMPLOYEE_SUBJECT, nombreCompletoEmpleado);
        cuerpo = String.format(MailConstants.SAVE_VACATION_REQUEST_EMPLOYEE_BODY,
                fechaInicioFormated, fechaFinFormated) +
                MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;

        mailSender.send(emailEmpleado, "", asunto, cuerpo);
    }


    /**
     * Guarda un registro de solicitudVacacionesProyecto en BD por cada proyecto en la lista de idProjectsEmployee
     * Estos registros facilitan la búsqueda del PL actual en el proyecto para validar la solicitud de vacaciones
     * @param vacationRequest Solicitud de vacaciones
     * @param projectsEmployee lista de de proyectos asociados al empleado que ha solicitado las vacaciones
     */
    private void saveVacationRequestsProject(VcSolicitudesVacaciones vacationRequest, List<PrProyectos> projectsEmployee) {
        for(PrProyectos proyecto : projectsEmployee){

            VcSolicitudesVacacionesProyecto vacationRequestProject = new VcSolicitudesVacacionesProyecto();
            vacationRequestProject.setIdSolicitudVacaciones(vacationRequest.getIdSolicitudVacaciones());
            vacationRequestProject.setIdProyecto(proyecto.getIdProyecto());
            vacationRequestProject.setIdEstadoVacaciones(vacationRequest.getIdEstadoVacaciones());

            solicitudesVacacionesProyectoRepository.save(vacationRequestProject);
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
     * @return List<VcSolicitudesVacaciones> lista de solicitudes de vacaciones generada
     * @throws IntranetException Si falla alguna validación
     */
    private List<VcSolicitudesVacaciones> generateVacationRequest(List<Date> diasSolicitados, EmEmpleados empleadoSolicitante,
                                                                  CaCalendariosVacaciones calendariosVacaciones, List<PrProyectos> proyectosEmpleadoList,
                                                                  String userLoggedIn, Integer userUidCia) throws IntranetException {
        List<VcSolicitudesVacaciones> result = new ArrayList<>();

        // Agrupamos las fechas de entrada en listas separadas cada una correspondiente a una solicitud
        List<List<Date>> fechasSolicitudes = new ArrayList<>();
        List<Date> fechasSolicitud = new ArrayList<>();
        Date fechaPuntero;
        boolean isDateConsecutive;
        boolean isPrevDateToday;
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
        int diasPresenteEmpleado = Optional.ofNullable(empleadoSolicitante.getDiasVacacionesPresente()).orElse(0);
        int diasPasadoEmpleado =  Optional.ofNullable(empleadoSolicitante.getDiasVacacionesPasado()).orElse(0);

        for (List<Date> fechasList : fechasSolicitudes) {
            log.debug("[{}] Dates corresponding to the vacation request {}",
                    userLoggedIn, fechasList.stream().map(Date::toLocalDate).collect(Collectors.toList()));

            Optional<Pair<Integer,Integer>> contadoresPresentePasado = calculateVacationCounters(
                    fechasList, calendariosVacaciones.getFechaCaducidad(), diasPresenteEmpleado,
                    diasPasadoEmpleado, !empleadoSolicitante.isVacacionesPasadoNoCaducan());

            if(!contadoresPresentePasado.isPresent()){
                log.error("[{}] Consumed days and requested days do not match. Throwing {}",
                        userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.VACATION_DAYS_DATES_MISMATCH);
            }

            // Establecemos parámetros y guardamos en la lista
            VcSolicitudesVacaciones solicitudVacaciones = new VcSolicitudesVacaciones();
            solicitudVacaciones.setFechaInicio(fechasList.get(0));
            solicitudVacaciones.setFechaFin(fechasList.get(fechasList.size()-1));
            solicitudVacaciones.setIdEstadoVacaciones(
                    calculateVacationRequestState(solicitudVacaciones.getFechaFin(), !proyectosEmpleadoList.isEmpty())
                            .getIdEstadoVacaciones());
            solicitudVacaciones.setIdCiaEmpleado(empleadoSolicitante.getIdCiaEmpleado());
            solicitudVacaciones.setIdCiaUsuarioAlta(userUidCia);
            solicitudVacaciones.setDiasPresenteConsumidos(diasPresenteEmpleado - contadoresPresentePasado.get().getKey());
            solicitudVacaciones.setDiasPasadoConsumidos(diasPasadoEmpleado - contadoresPresentePasado.get().getValue());

            result.add(solicitudVacaciones);

            // actualizamos contadores del empleado
            diasPresenteEmpleado = contadoresPresentePasado.get().getKey();
            diasPasadoEmpleado = contadoresPresentePasado.get().getValue();
        }

        return result;
    }

    /**
     * Dada la fecha de fin de la solicitud, devuelve el estado en el que dicha solicitud debe guardarse
     * @param fechaFinSolicitud fecha fin de la solicitud
     * @param isEmployeeInProject Flag que indica si el empleado esta en algun proyecto
     * @return EstadoVacacionesEnum correspondiente a la solicitud a guardar
     */
    private EstadoVacacionesEnum calculateVacationRequestState(@NonNull Date fechaFinSolicitud, boolean isEmployeeInProject){
        EstadoVacacionesEnum result;
        LocalDate today = LocalDate.now();
        if(!fechaFinSolicitud.toLocalDate().isAfter(today)){
            result = EstadoVacacionesEnum.DISFRUTADA_PENDIENTE_RRHH;
        }
        else if(!isEmployeeInProject){
            result = EstadoVacacionesEnum.PENDIENTE_MANAGER;
        }
        else{
            result = EstadoVacacionesEnum.PENDIENTE_PL;
        }
        return result;
    }

    /**
     * Dados los parámetros de entrada, calcula como quedaría los contadores de vacaciones del empleado tras solicitar
     * las fechas de la lista fechasSolicitadas. Devuelve el estado final de los contadores en un optional de Pair<diasPresente,diasPAsado>
     * En caso de haber algun error de calculo, devuelve un Optional vacío
     * @param fechasSolicitadas lista de fechas que el empleado solicita (DEBEN ESTAR ORDENADAS)
     * @param caducidad fecha de caducidad de los dias pasadoEmpleado
     * @param diasPresenteEmpleado dias de vacaciones para el año en curso de los que dispone el empleado
     * @param diasPasadoEmpleado dias de vacaciones pendientes del año anterior de los que dispone el empleado
     * @param caducanDiasPasado flag que indica si los diasPasadoEmpleado caducan en la fecha caducidad
     * @return Optional<Pair<Integer,Integer>> (En caso de haber error retorna Optional<Void>)
     */
    private Optional<Pair<Integer,Integer>> calculateVacationCounters(List<Date> fechasSolicitadas, @NonNull Date caducidad,
                                                            Integer diasPresenteEmpleado, Integer diasPasadoEmpleado,
                                                            boolean caducanDiasPasado){
        int diasPresente = Optional.ofNullable(diasPresenteEmpleado).orElse(0);
        int diasPasado = Optional.ofNullable(diasPasadoEmpleado).orElse(0);
        LocalDate fechaCaducidad = caducidad.toLocalDate();

        for (Date fecha : fechasSolicitadas) {
            LocalDate fechaSolicitada = fecha.toLocalDate();
            /* Caso especial en el que se solicita fecha posterior a la caducidad y los dias a pasado caducan */
            if (fechaSolicitada.isAfter(fechaCaducidad) && caducanDiasPasado) {
                if (diasPresente > 0) {
                    diasPresente--;
                } else {
                    return Optional.empty();
                }
            }
            /* Caso común en el que se intenta consumir algun dia por orden de preferencia */
            else {
                if (diasPasado > 0) {                     // Quedan dias PASADO
                    diasPasado--;
                } else if (diasPresente > 0) {             // NO quedan dias PASADO pero SI dias PRESENTE
                    diasPresente--;
                } else {                                           // NO quedan dias
                    return Optional.empty();
                }
            }
        }

        return Optional.of(new Pair<>(diasPresente,diasPasado));
    }

    /**
     * Valida que una solicitud de vacaciones es apta para ser cancelada
     * @param solicitudVacaciones solicitud de vacaciones a validar
     * @param userUidCia idCia del usuario que va a cancelar las vacaciones
     * @throws IntranetException: INVALID_VACATION_STATE
     */
    private void validateCancelVacationRequest(VcSolicitudesVacaciones solicitudVacaciones, Integer userUidCia) throws IntranetException {
       String userLoggedIn = userUidCia == ID_CIA_FUTURE_SPACE?
                empleadosService.findEmpleadoByIdCia(ID_CIA_FUTURE_SPACE).getNombre() :
                SecurityUtils.getCurrentUserLogin();
       CtEstadosVacaciones estado = solicitudVacaciones.getEstadoVacaciones();
       List<CtRoles> roles =empleadosService.findEmpleadoByIdCia(userUidCia).getRoles();

       boolean isAdmin = false;
       boolean isFuture = userUidCia == ID_CIA_FUTURE_SPACE;

       for(CtRoles r : roles){
           if (r.getNombre().equals(AuthoritiesConstants.ADMIN)) {
               isAdmin = true;
               break;
           }

       }
        if(!estado.getEstado().equals("Pendiente") && !estado.getEstado().equals("Validada") && !isAdmin){
            log.error("[{}] Cancel vacation request is valid only on pending and validated request: Current state [{}]. Throwing {}",
                    userLoggedIn, estado.getDescripcion(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_VACATION_STATE);
        }

        if(!solicitudVacaciones.getIdCiaEmpleado().equals(userUidCia) && !isFuture && !isAdmin){
            log.error("[{}] Only the author of the vacation request or FUTURE SPACE or ADMIN is able to cancel it. Author idCia:{}; User idCia {}. Throwing {}",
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
        List<VcSolicitudesVacaciones> solicitudesExistentes = solicitudesVacacionesRepository.findByIdCiaEmpleado(empleadoSolicitante.getIdCiaEmpleado());

        for(Date fechaSolicitada : diasSolicitados){
            List<Date> diasJornada = vacacionesAuxService.getWorkdaysBetweenDates(fechaSolicitada,Date.valueOf(fechaActual),empleadoSolicitante.getIdOficina());
            if(diasJornada.size() > 10){
                log.error("[{}] Date requested must be at most 10 days before current date: dateRequested {}; currentDate {}. Throwing {}",
                        userLoggedIn, fechaSolicitada.toLocalDate(), fechaActual, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_DATES);
            }

            CaCalendarios calendarItem = vacacionesAuxService.getCalendarByDate(fechaSolicitada, empleadoSolicitante.getIdOficina());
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
    private boolean isDatesAlreadyRequested(List<VcSolicitudesVacaciones> solicitudesVacacionesList ,
                                            java.sql.Date fechaInicioSolicitud, java.sql.Date fechaFinSolicitud){
        VcSolicitudesVacaciones solicitudVacacionesEmpleado;
        boolean error = false;
        Integer idEstado;
        for(int i=0; i<solicitudesVacacionesList.size() && !error; i++){
            solicitudVacacionesEmpleado = solicitudesVacacionesList.get(i);
            idEstado = solicitudVacacionesEmpleado.getIdEstadoVacaciones();

            // Solo se comprueban las solicitudes cuyo estado es "Pendiente", "Validada", "Disfrutada", "Disfrutada/Pendiente"
            // o aquellas que han sido creadas en la misma llamada a save
            if(!idEstado.equals(EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones()) &&
                            !idEstado.equals(EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones()) &&
                            !idEstado.equals(EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones()) &&
                            !idEstado.equals(EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones())){

                error = (fechaInicioSolicitud.getTime() <= solicitudVacacionesEmpleado.getFechaFin().getTime()) &&
                        (fechaFinSolicitud.getTime() >= solicitudVacacionesEmpleado.getFechaInicio().getTime());
            }
        }
        return error;
    }
}

/*
                                                      __
                                                    <(o )___
                                                      ( ._> /
                                                       `---'
 */
