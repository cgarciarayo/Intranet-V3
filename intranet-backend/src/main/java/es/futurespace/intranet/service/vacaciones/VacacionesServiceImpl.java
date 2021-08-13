package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.dto.vacaciones.SolicitudesVacacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import es.futurespace.intranet.utils.mail.MailSender;
import es.futurespace.intranet.utils.vacaciones.PeticionesVacacionesExcelView;

import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import javax.inject.Inject;
import javax.mail.MessagingException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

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

    private static final int PENDIENTE_PL = 10;
    private static final int PENDIENTE_MANAGER = 11;
    private static final int PENDIENTE_RRHH = 12;
    private static final int DISFRUTADO_PENDIENTE_RRHH = 19;

    private static final String NOMBRE = "nombre";
    private static final String APELLIDO1 = "apellido1";
    private static final String APELLIDO2 = "apellido2";
    private static final String PROYECTOS = "proyectos";
    private static final String FINICIO = "fechaInicio";
    private static final String FFIN = "fechaFin";
    private static final String DESCRIPCION = "descripcion";
    private static final String EMPLEADOS = "empleados";
    private static final String VALORES = "valores";
    private static final String ERRORJSON = "Error al parsear un JSON";
    private static final String CLIENTE = "cliente";
    private static final String NOMBREM = "nombreM";
    private static final String APELLIDO1M = "apellido1M";
    private static final String APELLIDO2M = "apellido2M";
    private static final String ESTADO = "estado";


    @Qualifier("smtpMailSender")
    @Autowired
    private MailSender mailSender;

    @Autowired
    private Environment env;

    @Autowired
    private EmpleadosService empleadosService;

    @Autowired
    private EquiposTrabajoService equiposTrabajoService;

    @Autowired
    private CalendarioService calendarioService;

    @Autowired
    private SolicitudesVacacionesRepository solicitudesVacacionesRepository;

    @Autowired
    private SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository;


    // TODO v: Reviar para utilizar solo los servicios externos y no los repositorios
    @Autowired
    private CalendarioRepository calendarioRepository;

    @Inject
    PeticionesVacacionesExcelView peticionesVacacionesExcelView;

    @Autowired
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    //////////////////////////////////////////////// Solicitudes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    /**
     * Devuelve todas las solicitudes de vacaciones del empleado dado por su idCiaEmpleado
     * @param idCiaEmpleado idCia del empleado a obener sus solicitudes de vacaciones
     * @return List<VcSolicitudesVacaciones> lista con las solicitudes de vacaciones del empleado
     */
    @Override
    public List<SolicitudesVacacionesDTO> getUserVacationRequests(Integer idCiaEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting vacation request of employee with idCia: {}"
                , userLoggedIn, idCiaEmpleado);

        try {
            List<SolicitudesVacacionesDTO> result = new ArrayList<>();
            List<VcSolicitudesVacaciones> listaSolicitudes = solicitudesVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);
            Integer idSolicitud;
            Integer idEstadoVacaciones;

            for(VcSolicitudesVacaciones solicitudVacaciones: listaSolicitudes){
                idSolicitud = solicitudVacaciones.getIdSolicitudVacaciones();
                idEstadoVacaciones = solicitudVacaciones.getIdEstadoVacaciones();
                SolicitudesVacacionesDTO solicitudDTO = new SolicitudesVacacionesDTO();

                solicitudDTO.setSolicitudVacaciones(solicitudVacaciones);
                solicitudDTO.setListaPLFaltaValidar(
                        idEstadoVacaciones.equals(PENDIENTE_PL)?
                                solicitudesVacacionesProyectoRepository.getPLsByVacationId(idSolicitud):
                                new ArrayList<>());

                result.add(solicitudDTO);
            }

            return result;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Guarda todas las solicitudes de vacaciones de la lista vacationRequestList en BD del empleado dado por su idCia y
     * su idOficina
     * @param idCiaEmpleado idCia del empleado que al que se le quieren guardar vacaciones
     * @param vacationRequestsList lista de solicitudes de vacaciones que se quieren guardar
     * @return List<VcSolicitudesVacaciones> lista de todas las solicitudes de vacaciones del empleado dado por su idCio e idOficina
     * @throws IntranetException: Error al validar las solicitudes o los parametros de entrada
     * @throws MessagingException: Error al enviar correos
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
    isolation = Isolation.SERIALIZABLE)
    public List<VcSolicitudesVacaciones> saveUserVacationRequests(Integer idCiaEmpleado, List<VcSolicitudesVacaciones> vacationRequestsList) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("[{}] Saving vacation request of employee with idCia: {}; number of vacation request: {}",
                userLoggedIn,idCiaEmpleado, vacationRequestsList.size());

        try {
            List<PrProyectos> proyectsEmployeeList = equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(idCiaEmpleado, new Date(System.currentTimeMillis()));

            /* Repeat operations for every vacation requests */
            for (VcSolicitudesVacaciones vacationRequestAux : vacationRequestsList) {
                VcSolicitudesVacaciones vacationRequest = new VcSolicitudesVacaciones();

                /* Setting params */
                vacationRequest.setIdCiaEmpleado(idCiaEmpleado);
                vacationRequest.setIdEstadoVacaciones(calculateVacationState(vacationRequestAux, proyectsEmployeeList));
                vacationRequest.setFechaInicio(vacationRequestAux.getFechaInicio());
                vacationRequest.setFechaFin(vacationRequestAux.getFechaFin());
                vacationRequest.setDiasPasadoConsumidos(vacationRequestAux.getDiasPasadoConsumidos());
                vacationRequest.setDiasPresenteConsumidos(vacationRequestAux.getDiasPresenteConsumidos());
                vacationRequest.setIdCiaUsuarioAlta(userUidCia);

                /* Validate vacations requested */
                validateSaveVacationRequest(vacationRequest);

                /* Updating pending vacation days of the employee */
                empleadosService.updateVacationDaysEmployee(
                        idCiaEmpleado,
                        Optional.ofNullable(vacationRequest.getDiasPasadoConsumidos()).orElse(0),
                        Optional.ofNullable(vacationRequest.getDiasPresenteConsumidos()).orElse(0),
                        userUidCia);

                /* Save requested days */
                solicitudesVacacionesRepository.save(vacationRequest);
                saveVacationRequestsProject(vacationRequest, proyectsEmployeeList);

                /* Sending mails to validators */
                vacationRequestMailSender(vacationRequest, MAIL_OPTION_SAVE, userUidCia);

            }
            return solicitudesVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Cancela una solicitud de vacaciones dada por su idSolicitudVacaciones
     * @param idSolicitudVacaciones identificador unico de la solicitud de vacaciones
     * @param userUidCia idCia del usuario que cancela las vacaciones
     * @return VcSolicitudesVacaciones objeto solicitud de vacaciones borrado
     * @throws IntranetException: Fallo de las validaciones
     * @throws MessagingException: Error al enviar correos
     */
    @Override
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    public VcSolicitudesVacaciones cancelVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException {
        String userLoggedIn = userUidCia == 0?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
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

            /* Updating vacation state to cancel */
            empleadosService.updateVacationDaysEmployee(
                    cancelledVacationRequest.getIdCiaEmpleado(),
                    - Optional.ofNullable(cancelledVacationRequest.getDiasPasadoConsumidos()).orElse(0),
                    - Optional.ofNullable(cancelledVacationRequest.getDiasPresenteConsumidos()).orElse(0),
                    userUidCia);

            solicitudesVacacionesRepository.updateEstadoVacaciones(
                    idSolicitudVacaciones,
                    EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones(),
                    userUidCia,
                    userUidCia !=0 ? EstadoVacacionesEnum.CANCELADA.getDescripcion() : "Cancelada por FUTURE SPACE");

            solicitudesVacacionesProyectoRepository.updateStateByIdVacationRequest(
                    idSolicitudVacaciones,
                    EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());

            /* Sending mails only if the user is not FUTURE SPACE */
            if(userUidCia != 0) {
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
        String userLoggedIn = userUidCia == 0?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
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
        String userLoggedIn = userUidCia == 0 ?
                empleadosService.findEmpleadoByIdCia(0).getNombre() :
                SecurityUtils.getCurrentUserLogin();

        EmEmpleados empleadoSolicitante = empleadosService.findEmpleadoByIdCia(solicitudVacaciones.getIdCiaEmpleado());
        List<PrProyectos> proyectosEmpleadoList;

        log.info("[{}] Sending vacation mails for operation: \"{}\"; idVacationRequest: {}; requestDates: {} - {}",
                userLoggedIn, tipoOperacion, solicitudVacaciones.getIdSolicitudVacaciones(), solicitudVacaciones.getFechaInicio().toLocalDate(), solicitudVacaciones.getFechaFin().toLocalDate());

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

                boolean urgente = 1 >= calendarioService.getWorkdaysBetweenDates(
                        new java.sql.Date(System.currentTimeMillis()),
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
            case PENDIENTE_PL:
                for (PrProyectos proyectoAux : proyectosEmpleadoList) {

                    proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                    emailPL = proyectoAux.getResponsableTecnico().getEmail();

                    asunto = asuntoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_PL_SUBJECT, nombreCompletoEmpleado);
                    cuerpo = cuerpoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_PL_BODY,
                            nombreCompletoEmpleado, proyectoIdNombre, fechaInicioFormated, fechaFinFormated);

                    mailSender.send(emailPL, "", asunto, cuerpo);
                }
                break;

            case PENDIENTE_MANAGER:

                asunto = asuntoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_MANAGER_SUBJECT, nombreCompletoEmpleado);
                cuerpo = cuerpoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_MANAGER_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated);

                mailSender.send(emailManager, "", asunto, cuerpo);
                break;

            case PENDIENTE_RRHH:
                asunto = asuntoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_SUBJECT, nombreCompletoIdCiaEmpleado);
                cuerpo = cuerpoUrgente + String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated);

                mailSender.send(env.getProperty(ENV_MAIL_RRHH), "", asunto, cuerpo);
                break;

            case DISFRUTADO_PENDIENTE_RRHH:
                asunto = String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_SUBJECT, nombreCompletoIdCiaEmpleado);
                cuerpo = String.format(MailConstants.REMINDER_VACATION_REQUEST_RRHH_BODY,
                        nombreCompletoEmpleado, fechaInicioFormated, fechaFinFormated);

                mailSender.send(env.getProperty(ENV_MAIL_RRHH), "", asunto, cuerpo);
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

        // Por ultimo enviamos mail informativo al empleado
        asunto = String.format(MailConstants.CANCEL_VACATION_REQUEST_EMPLOYEE_SUBJECT, nombreCompletoEmpleado);
        cuerpo = String.format(MailConstants.CANCEL_VACATION_REQUEST_EMPLOYEE_BODY,
                fechaInicioFormated, fechaFinFormated) +
                MailConstants.INFORMATIVE_VACATION_REQUEST_MAIL;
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
     * Estos registros facilitan la busqueda del PL actual en el proyecto para validar la solicitud de vacaciones
     * @param vacationRequest Solicitud de vacaciones
     * @param projectsEmployee lista de de proyectos asociados al empleado que ha solicitado las vacaciones
     */
    private void saveVacationRequestsProject(VcSolicitudesVacaciones vacationRequest, List<PrProyectos> projectsEmployee) {
        Iterator<PrProyectos> it = projectsEmployee.iterator();
        Integer idProject;
        Integer idVacationRequest = vacationRequest.getIdSolicitudVacaciones();
        while(it.hasNext()){
            idProject = it.next().getIdProyecto();
            VcSolicitudesVacacionesProyecto vacationRequestProject = new VcSolicitudesVacacionesProyecto();

            vacationRequestProject.setIdSolicitudVacaciones(idVacationRequest);
            vacationRequestProject.setIdProyecto(idProject);
            vacationRequestProject.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());

            solicitudesVacacionesProyectoRepository.save(vacationRequestProject);
        }
    }

    /**
     * Devuelve un entero correspondiente al id del estado de vacaciones que le corresponde a solicitudVacaciones
     * @param solicitudVacaciones solicitud a la que calcular el estado que debe tener
     * @param proyectosEmpleadoList lista de proyectos en los que se encuentra el empleado
     * @return int correspondiente al id del estado de vacaciones que le corres
     */
    private int calculateVacationState(VcSolicitudesVacaciones solicitudVacaciones, List<PrProyectos> proyectosEmpleadoList){
        int idEstadoVacaciones;

        idEstadoVacaciones = (proyectosEmpleadoList.isEmpty() ?
                EstadoVacacionesEnum.PENDIENTE_MANAGER :
                EstadoVacacionesEnum.PENDIENTE_PL).getIdEstadoVacaciones();

        if(solicitudVacaciones.getFechaInicio().getTime() <= new java.sql.Date(System.currentTimeMillis()).getTime()){
            idEstadoVacaciones = EstadoVacacionesEnum.DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones();
        }

        return idEstadoVacaciones;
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
        CtEstadosVacaciones estado = solicitudVacaciones.getEstadoVacaciones();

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
     * Valida que una solicitud de vacaciones es correcta:
     *  - Comprueba si los parametros que no pueden ser null, son null
     *  - Comprueba si la fecha de inicio de las vacaciones no supera los 10 dias a pasado
     *  - Comprueba que los dias solicitados no se solapan con otras solicitudes
     *  - Comprueba que el calculo de dias solicitados y consumidos es correcto
     *  - Comprueba que los dias solicitados son dias validos (jornada de calendario)
     * @param vacationRequest Solicitud de vacaciones a validar
     * @throws IntranetException Si alguna de las validaciones falla
     */
    private void validateSaveVacationRequest (VcSolicitudesVacaciones vacationRequest) throws IntranetException{
        // Parametros de la solicitud a validar
        Integer idCiaEmpleado = vacationRequest.getIdCiaEmpleado();
        java.sql.Date fechaInicio = vacationRequest.getFechaInicio();
        java.sql.Date fechaFin = vacationRequest.getFechaFin();
        int diasPasadoConsumidos = Optional.ofNullable(vacationRequest.getDiasPasadoConsumidos()).orElse(0);
        int diasPresenteConsumidos = Optional.ofNullable(vacationRequest.getDiasPresenteConsumidos()).orElse(0);

        // Parametros generales
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados employee = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
        LocalDate fechaActual = LocalDate.now();

        // Parametros del empleado para comparar
        List<VcSolicitudesVacaciones> solicitudesVacacionesEmpleado = solicitudesVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);
        Integer idOffice = employee.getIdOficina();
        boolean noCaducan = employee.isVacacionesPasadoNoCaducan();

        // Parametros del calendario para comparar
        //TODO vfernandez: corregir
        CalendarioDTO calendario = new CalendarioDTO();//calendarioService.getCalendario(idOffice,userLoggedIn);
        List<CaCalendarios> jornadasList = calendario.getListaJornadas();
        List<CaCalendarios> diasEspecialesList = calendario.getListaDias();
        java.sql.Date fechaCaducidad = calendarioService.getVacationDataByIdOfficeAndYear(idOffice, LocalDate.now().getYear()).getFechaCaducidad();

        /* Check null fields of the vacation request */
        if(idCiaEmpleado == null || fechaInicio == null || fechaFin == null){

            log.error("[{}] Null field {}. Throwing {}",
                    userLoggedIn, vacationRequest, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NULL_FIELD_VACATION_REQUEST);
        }

        /* Check if the dates are in order */
        if(fechaInicio.getTime() > fechaFin.getTime()){
            log.error("[{}] Start date cannot be after end date: startDate {}; endDate {}. Throwing {}",
                    userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DATES);
        }

        /* Check if the days requested to past is less than 10*/
        if(DAYS.between(fechaInicio.toLocalDate(), fechaActual) + 1 > 10){
            log.error("[{}] Days requested must be at most 10 days before current date: startDate {}; currentDay {}. Throwing {}",
                    userLoggedIn, fechaInicio.toLocalDate(), fechaActual, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DATES);
        }

        /* Check if dates and days requested match */
        if(checkDaysDatesMatch(diasPasadoConsumidos,diasPresenteConsumidos,
                fechaCaducidad, fechaInicio, fechaFin, noCaducan)){
            log.error("[{}] Consumed days and requested days do not match. Throwing {}",
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.VACATION_DAYS_DATES_MISMATCH);
        }

        /* Check if dates requested overlap with already existing vacation requests */
        if(checkOverlapingDates(solicitudesVacacionesEmpleado, fechaInicio, fechaFin)){
            log.error("[{}] Overlapping days with existing vacation request. Throwing {}",
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.VACATION_DAYS_DATES_MISMATCH);
        }

        /* Check if requested dates are valid dates (workday) */
        if(checkWorkdayDates(jornadasList, diasEspecialesList, fechaInicio, fechaFin)){
            log.error("[{}] The days requested must be workdays only: startDate {}; endDate {}. Throwing {}",
                    userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NOT_A_WORKDAY);
        }
    }

    /**
     * Comprueba que los calculos de consumo de dias de vacaciones han sido correctos
     * @param diasPasadoConsumidos dios de vacaciones pasado gastadas en la solicitud
     * @param diasPresenteConsumidos dios de vacaciones presentes gastadas en la solicitud
     * @param fechaCaducidad fecha de caducidad de los dias de vacaciones
     * @param fechaInicio fecha donde comienzan los dias de vacaciones solicitados
     * @param fechaFin fecha donde terminan los dias de vacaciones solicitados
     * @param noCaducan flag que indica si los dias a pasado caducan o no
     * @return Devuelve TRUE si la validacion es correcta; FALSE en caso contrario
     */
    private boolean checkDaysDatesMatch(int diasPasadoConsumidos, int diasPresenteConsumidos,
                                        java.sql.Date fechaCaducidad, java.sql.Date fechaInicio, java.sql.Date fechaFin,
                                        boolean noCaducan){
        boolean error = false;
        LocalDate fechaPuntero = fechaInicio.toLocalDate();
        int diasPasadoAux = 0;
        int diasPresenteAux = 0;
        int diasEntreInicioFin = (int) DAYS.between(fechaInicio.toLocalDate(), fechaFin.toLocalDate()) + 1;

        if(diasEntreInicioFin != diasPasadoConsumidos + diasPresenteConsumidos) error = true;

        /* Repetimos el calculo de front para comprobar si se hizo correctamente */
        for(int i=0; i<diasEntreInicioFin && !error; i++){

            // Dia solicitado POSTERIOR a fechaCaducidad
            if(fechaPuntero.isAfter(fechaCaducidad.toLocalDate())){
                if(noCaducan){      // Dias pasado NO caducan
                    if(diasPasadoAux < diasPasadoConsumidos){       // NO hemos llegado a los dias pasado consumidos
                        diasPasadoAux ++;
                    }
                    else{                                           // SI hemos llegado a los dias pasado consumidos
                        if(diasPresenteAux < diasPresenteConsumidos){       // NO hemos llegado a los dias PRESENTE consumidos
                            diasPresenteAux ++;
                        }
                        else{                                               // SI hemos llegado a los dias PRESENTE consumidos
                            error = true;
                        }
                    }
                }
                else{               // Dias pasado SI caducan
                    if(diasPresenteAux < diasPresenteConsumidos){   // NO hemos llegado a dias PRESENTE consumidos
                        diasPresenteAux ++;
                    }
                    else{                                           // NO hemos llegado a dias PRESENTE consumidos
                        if(diasPasadoAux != diasPasadoConsumidos){      // Se deben haber contado todos los dias pasado consumidos
                            error = true;
                        }
                    }
                }
            }

            // Dia solicitado ANTERIOR o IGUAL a fechaCaducidad
            else{
                if(diasPasadoAux < diasPasadoConsumidos){   // NO se han contado todos los dias pasado consumidos
                    diasPasadoAux++;
                }
                else{                                       // SI se han contado todos los dias pasado consumidos
                    if(diasPresenteAux < diasPresenteConsumidos){       // NO se han contado todos los dias presente consumidos
                        diasPresenteAux++;
                    }
                    else{                                               // SI se han contado todos los dias presente consumidos
                        error = true;
                    }
                }
            }
            fechaPuntero = fechaPuntero.plusDays(1);
        }

        if(diasPasadoAux != diasPasadoConsumidos ||
                diasPresenteAux != diasPresenteConsumidos){
            error = true;
        }

        return error;

    }

    /**
     * Comprueba que las fechas de los dias solicitados no se solapan con las fechas de otros dias solicitados
     * @param solicitudesVacacionesList Lista de las solicitudes de vacaciones del usuario
     * @param fechaInicioSolicitud Fecha de inicio de los dias de vacaciones de la solicitud a validar
     * @param fechaFinSolicitud Fecha de fin de los dias de vacaciones de la solicitud a validar
     * @return Devuelve TRUE si la validacion es correcta; FALSE en caso contrario
     */
    private boolean checkOverlapingDates(List<VcSolicitudesVacaciones> solicitudesVacacionesList ,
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

    /**
     * Comprueba que los dias comprendidos entre fechaInicioSolicitud y fechaFinSolicitud son dias laborales aptos para
     * pedir vacaciones en ellos
     * @param jornadasList Lista de jornadas del calendario
     * @param diasEspecialesList Lista de los dias especiales del calendario (festivos, future...)
     * @param fechaInicioSolicitud Fecha inicio de los dias de vacaciones que se solicitan
     * @param fechaFinSolicitud Fecha fin de los dias de vacaciones que se solicitan
     * @return Devuelve TRUE si la validacion es correcta; FALSE en caso contrario
     */
    private boolean checkWorkdayDates(List<CaCalendarios> jornadasList, List<CaCalendarios> diasEspecialesList,
                                      java.sql.Date fechaInicioSolicitud, java.sql.Date fechaFinSolicitud){
        CaCalendarios jornada;
        CaCalendarios diaEspecial;

        boolean error;
        boolean isInWorkday = false;
        boolean isInSpecialDay = false;

        for(int i=0; i<jornadasList.size() && !isInWorkday; i++){
            jornada = jornadasList.get(i);

            // Las fechas de la solicitud estan en una jornada
            if(jornada.getFechaInicio().getTime() <= fechaInicioSolicitud.getTime() &&
                    jornada.getFechaFin().getTime() >= fechaFinSolicitud.getTime()){

                isInWorkday = true;

                // No hay dias especiales entre las fechas de la solicitud
                for(int j=0; j<diasEspecialesList.size() && !isInSpecialDay; j++){
                    diaEspecial = diasEspecialesList.get(j);

                    if(fechaInicioSolicitud.getTime() <= diaEspecial.getFechaInicio().getTime() &&
                            fechaFinSolicitud.getTime() >= diaEspecial.getFechaFin().getTime()) {
                        isInSpecialDay = true;
                    }
                }
            }
        }

        error = !isInWorkday || isInSpecialDay;

        return error;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Override
    public List<VcSolicitudesVacaciones> findPeticionesByDateAndByEmployees(List<Integer> idsCiaEmpleados, Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn) {

        List<VcSolicitudesVacaciones> peticionesVacaciones;
        try{
            peticionesVacaciones =  solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados);
        }catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return peticionesVacaciones;
    }


    /*Consutla generica usada por Project Lider, usada en consutlas por projectLider*/
    @Override
    public List<VcSolicitudesVacaciones> findPeticionesByProjectID(Date fechaInicio, Date fechaFin, List<Integer> idsProyecto, List<Long> idsEstados, String userLoggedIn) {

        List<VcSolicitudesVacaciones> peticionesVacaciones = new ArrayList<>();
        try{
            peticionesVacaciones =  solicitudesVacacionesProyectoRepository.getVacationByProjectID(fechaInicio, fechaFin, idsProyecto,idsEstados);
        }catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return peticionesVacaciones;
    }

    @Override
    public List<VcSolicitudesVacaciones> findAllPeticionesOfAllEmployeesByDate(Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn) {
        List<VcSolicitudesVacaciones> peticionesVacaciones = new ArrayList<>();
        try{
            peticionesVacaciones =  solicitudesVacacionesRepository.findAllPeticionesOfAllEmployeesByDate(fechaInicio, fechaFin, idsEstados);
        }catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return peticionesVacaciones;
    }




    /********************************************************************************************************************************************
     ********************************************************************************************************************************************
     ********************************************************************************************************************************************
     *****************************************************CONSULTAS******************************************************************************
     ********************************************************************************************************************************************
     ********************************************************************************************************************************************
     */






   /* @Autowired
    private ProyectosEmpleadosRepository proyectosEmpleadosRepository;*/

    /* Metodo que devuelve la lista de Peticiones vacaciones a los metodos de
     * getPeticionesVacacionesString (devuelve un ResponseEntity) y a getPeticionesVacacionesExcel (devuelve un ModelAndView) */

    /**
     *
     * @param periodo Rango de fechas que se desea consultar
     * @param idsCiaEmpleados id cia de los emepleados si se desea consultar por empleado
     * @param idsEmpleadosManager id cia de los managers si se desea consultar por manager
     * @param estadoAbrev Estado en el que se encuentran las vacaciones (aprobadas, pendiente, etc)
     * @return Retorna un objeto json con los datos consultados
     */
    @Override
    public List<VcSolicitudesVacaciones> getPeticionesVacaciones(String periodo, List<Integer> idsCiaEmpleados, List<Integer> idsEmpleadosManager, char estadoAbrev) throws IntranetException {
        checkDateNullOrEmpty(periodo);

        String[] fechas = periodo.split(" ");
        Date fechaInicio = Date.valueOf(fechas[0]);
        Date fechaFin = Date.valueOf(fechas[1]);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        List<Integer> idsEmpleadosaConsultar = new ArrayList<>();
        List<Long> idsEstados = getIdsEstadosDeVacaciones(estadoAbrev); /* recuperamos los codigos de estado para la contulta */

       if(fechaInicio == null && fechaFin == null ) {
           try {
               throw new IntranetException(ErroresEnum.RANGE_PERIOT_NULL);
           } catch (IntranetException e) {
               e.printStackTrace();
           }
       }
       try{

           if(!idsCiaEmpleados.isEmpty()){  //Si hay filtro de empleados
               peticiones.addAll(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados));

           } else if(!idsEmpleadosManager.isEmpty()){ //Si se ha seleccionado uno o varios manager  en el filtro
                idsEmpleadosaConsultar.addAll(empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(idsEmpleadosManager)); //Carga empleados de manager a consultar
                if(!idsEmpleadosaConsultar.isEmpty()) { //Si los manager tienen empleados asociados
                   peticiones.addAll(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees
                           (idsEmpleadosaConsultar, fechaInicio, fechaFin, idsEstados)); //Carga las peticiones de los empleados cargados anteriormente
               }
           }
           else{ //En el caso de no seleccionar ningún filtro, carga los datos de todos los empleados
               peticiones.addAll(solicitudesVacacionesRepository.findAllPeticionesOfAllEmployeesByDate(fechaInicio, fechaFin, idsEstados));
           }
       } catch (Exception e) {
           log.error(LOG_ERROR_RESPONSE,  e.getClass().getSimpleName(), e.getMessage());
           errorLog.error(ERROR_LOG_RESPONSE, Utilities.printStackTrace(e));
           throw e;
       }

        if (!peticiones.isEmpty()) { // si se han cargado datos
            return peticiones;
        }
        return Collections.emptyList();
    }

    private void checkDateNullOrEmpty(String periodo) throws IntranetException {
        if(periodo == null || periodo.isEmpty()) {
            throw new IntranetException(ErroresEnum.RANGE_PERIOT_NULL);
        }
    }

    @Override
    public List<VcSolicitudesVacaciones> getPeticionesVacacionesPL(String periodo, List<Integer> idsEmpleados, List<Integer> idsProyectos, char estadoAbrev) {
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado

        List<Long> idsEmp = new ArrayList<>();
        String[] fechas = periodo.split(" ");
        Date fInicio = Date.valueOf(fechas[0]);
        Date fFin = Date.valueOf(fechas[1]);
        /*revisar codigo*/
        List<Long> idsEstados = getIdsEstadosDeVacaciones(estadoAbrev);

        if (null == fechas[0] || null == fechas[1])
            return Collections.emptyList();


        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        if(!idsEmpleados.isEmpty()) {
            peticiones = solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsEmpleados, fInicio, fFin, idsEstados);
        }

        return peticiones;
    }

    @Override
    public List<VcSolicitudesVacaciones> getPeticionesVacacionesManager(String periodo, List<Integer> idsEmpleados,
                                                                        char estadoAbrev)  throws IntranetException {

        String[] fechas = periodo.split(" ");
        Date fechaInicio = Date.valueOf(fechas[0]);
        Date fechaFin = Date.valueOf(fechas[1]);


        List<Long> idsEstados = getIdsEstadosDeVacaciones(estadoAbrev);

        if (null == fechas[0] || null == fechas[1])
            {
                try {
                    throw new IntranetException(ErroresEnum.RANGE_PERIOT_NULL);
                } catch (IntranetException e) {
                    e.printStackTrace();
                }
            }

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        try{
            if(!idsEmpleados.isEmpty()){
                peticiones = solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsEmpleados, fechaInicio,
                        fechaFin, idsEstados);
            }
            } catch (Exception e) {
                log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
                throw e;
            }
            if (!peticiones.isEmpty()) {
                return peticiones;
        }
        return Collections.emptyList();
    }

    private List<VcSolicitudesVacaciones> filtrarPeticiones(List<VcSolicitudesVacaciones> auxPeticiones) {
        List<Long> idsRechazadoOCancelado = new ArrayList<>();
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());//13L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones());//14L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones());//15L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());//17L

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        for(VcSolicitudesVacaciones auxPeticion : auxPeticiones){
            if (auxPeticiones.isEmpty()){
                auxPeticiones.add(auxPeticion);
            } else{
                boolean add = true;
                for(VcSolicitudesVacaciones peticion : peticiones){
                    if(peticion.getFechaInicio().equals(auxPeticion.getFechaInicio()) && idsRechazadoOCancelado.contains(auxPeticion.getEstadoVacaciones().getEstado())){
                        add = false;
                    }
                }
                if(add){
                    peticiones.add(auxPeticion);
                }
            }
        }

        return peticiones;
    }

    @Override
    public List<EmEmpleados> getEmpleadosManager(List<Integer> idsEmpleados, Date fIni, Date fFin) {


        Integer userLoggedIn = SecurityUtils.getCurrentUserUidCia();
        List<Integer> listCurrentUser = new ArrayList<>();
        listCurrentUser.add(userLoggedIn);
        List<EmEmpleados> empleados;
        List<Integer> idsEmpManager =empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(listCurrentUser);

        if(idsEmpleados.isEmpty()){
            List<Integer> idsEmp;
            idsEmp = idsEmpManager;
            empleados = empleadosRepository.getAllActiveEmployeesOnDateRangeByIdCIa(idsEmp, fIni, fFin);
        } else{
            List<Integer> idsEmp = new ArrayList<>();
            for(Integer id : idsEmpleados){
                idsEmp.add(id.intValue());
            }
            empleados = empleadosRepository.getAllActiveEmployeesOnDateRangeByIdCIa(idsEmp, fIni, fFin);
        }

        return empleados;
    }

    @Override
    public ModelAndView RetornarModelAndView(String periodo, List<VcSolicitudesVacaciones> peticiones, char estadoAbrev) {

        String[] fechas = periodo.split(" ");
        Map<String, Object> mapa = new HashMap<>();
        mapa.put(FINICIO, Date.valueOf(fechas[0]));
        mapa.put(FFIN, Date.valueOf(fechas[1]));
        mapa.put(ESTADO, estadoAbrev);
        mapa.put(VALORES, peticiones);
        return new ModelAndView(peticionesVacacionesExcelView, mapa);
    }

    @Override
    public JSONObject serializaDiasVacacionesManager(List<EmEmpleados> empleados) {
        JSONObject objetoEmpleados = new JSONObject();

        try {
            JSONArray arrayEmpleados = new JSONArray();

            for (EmEmpleados empleado : empleados) {
                JSONObject objetoEmpleado = new JSONObject();

                objetoEmpleado.put("id", empleado.getIdCiaEmpleado());
                objetoEmpleado.put(NOMBRE, empleado.getNombre());
                objetoEmpleado.put(APELLIDO1, empleado.getPrimerApellido());
                objetoEmpleado.put(APELLIDO2, empleado.getSegundoApellido());


                objetoEmpleado.put(NOMBREM, empleado.getManager().getNombre());
                objetoEmpleado.put(APELLIDO1M, empleado.getManager().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2M, empleado.getManager().getSegundoApellido());

                objetoEmpleado.put("diasPasado", empleado.getDiasVacacionesPasado());
                objetoEmpleado.put("diasPressente", empleado.getDiasVacacionesPresente());
                objetoEmpleado.put("diasfuturo", empleado.getDiasVacacionesFuturo());

                arrayEmpleados.put(objetoEmpleado);
            }
            objetoEmpleados.put(EMPLEADOS, arrayEmpleados);

        } catch (JSONException jsone) {
            log.error(ERRORJSON, jsone);
        }
        return objetoEmpleados;
    }

    @Override
    public JSONObject serializaPeticionVacacionesPL(List<VcSolicitudesVacaciones> peticiones, List<PrEquiposTrabajo> proyectosEmpleados, Date fInicio, Date fFin) {
        Map<PrProyectos, Map<EmEmpleados, List<VcSolicitudesVacaciones>>> mapaPrEmpPeticiones = new LinkedHashMap<>();
        JSONObject objetoPeticiones = new JSONObject();
        LocalDate fInicioLocalD = fInicio.toLocalDate();
        LocalDate fFinLocalD = fFin.toLocalDate();

        proyectosEmpleados.forEach(pr -> {
            peticiones.forEach(pet -> {
                // si el empleado de la peticion y de la relacion proyecto-empleado son el mismo
                if (pet.getEmpleado().equals(pr.getEmpleado())) {
                    // existen tres casos:  1. el mapa contiene el proyecto pero no el empleado, 2. el mapa no contiene el proyecto
                    //                      3. el mapa contiene el proyecto y el empleado
                    // los casos 1 y 2 los controlamos en los ifs, y para los 3 acabamos insertando la peticion en el mapa
                    if (mapaPrEmpPeticiones.containsKey(pr.getProyecto())) {
                        if (!mapaPrEmpPeticiones.get(pr.getProyecto()).containsKey(pr.getEmpleado())) {
                            mapaPrEmpPeticiones.get(pr.getProyecto()).put(pr.getEmpleado(), new LinkedList<>());
                        }
                    } else {
                        mapaPrEmpPeticiones.put(pr.getProyecto(), new LinkedHashMap<>());
                        mapaPrEmpPeticiones.get(pr.getProyecto()).put(pr.getEmpleado(), new LinkedList<>());
                    }
                    // insertamos la peticion
                    mapaPrEmpPeticiones.get(pr.getProyecto()).get(pr.getEmpleado()).add(pet);
                }
            });
        });
        try {
            //
            JSONObject objetoJson = new JSONObject();
            for (Map.Entry<PrProyectos, Map<EmEmpleados, List<VcSolicitudesVacaciones>>> proyectos : mapaPrEmpPeticiones.entrySet()) {
                JSONObject objetoProyecto = new JSONObject();
                JSONArray arrayEmpleados = new JSONArray();
                objetoProyecto.put("id", proyectos.getKey().getIdProyecto());
                objetoProyecto.put(DESCRIPCION, proyectos.getKey().getNombre());
                //objetoProyecto.put(CLIENTE, proyectos.getKey().getCliente().getNombre());
                for (Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado : proyectos.getValue().entrySet()) {
                    JSONObject objetoEmpleado = new JSONObject();

                    objetoEmpleado.put("id", empleado.getKey().getIdCiaEmpleado());
                    objetoEmpleado.put(NOMBRE, empleado.getKey().getNombre());
                    objetoEmpleado.put(APELLIDO1, empleado.getKey().getPrimerApellido());
                    objetoEmpleado.put(APELLIDO2, empleado.getKey().getSegundoApellido());

                //Condigo pendiente de desarrollar
                 /*   objetoEmpleado.put(NOMBREM, empleado.getKey().getEmpleadoResponsable().getNombre());
                    objetoEmpleado.put(APELLIDO1M, empleado.getKey().getEmpleadoResponsable().getPrimerApellido());
                    objetoEmpleado.put(APELLIDO2M, empleado.getKey().getEmpleadoResponsable().getSegundoApellido());
                */
                    /* lista con los dias que se han pedido */
                    float sumaTotal = 0;
                    ArrayList<JSONArray> arrays = new ArrayList<>();//obtieneArrays(fInicioLocalD, fFinLocalD, empleado);

                    JSONArray arrayHoras = arrays.get(0);
                    JSONArray arrayEstados = arrays.get(1);

                    for(int i=0; i<arrayHoras.length(); i++){
                        if(arrayHoras.getInt(i) != 0){
                            sumaTotal++;
                            arrayHoras.put(i, 1);
                        }
                    }

                    arrayHoras.put(sumaTotal);
                    insertarPrimeroEnArray(arrayHoras, sumaTotal);
                    insertarPrimeroEnArrayString(arrayEstados, "");
                    objetoEmpleado.put("peticionesVacaciones", arrayHoras);
                    objetoEmpleado.put("estadoPeticiones", arrayEstados);
                    arrayEmpleados.put(objetoEmpleado);


                }
                objetoProyecto.put(EMPLEADOS, arrayEmpleados);
                objetoJson.put(proyectos.getKey().getIdProyecto().toString(), objetoProyecto);
            }

            objetoPeticiones.put(PROYECTOS, objetoJson);
        } catch (JSONException jsone) {
            log.error(ERRORJSON, jsone);
        }
        return objetoPeticiones;

    }

    @Override
    public JSONObject serializaPeticionVacacionesManager(List<VcSolicitudesVacaciones> peticiones, java.sql.Date fInicio, java.sql.Date fFin) {
        JSONObject objetoPeticiones = new JSONObject();

        Map<EmEmpleados, List<VcSolicitudesVacaciones>> mapaEmpleadoPeticiones;
        //esta parte lo que hace es meter en un mapa de mapas la informacion, para ordenarla por proyecto y empleado
        LocalDate fInicioLocalD = fInicio.toLocalDate();
        LocalDate fFinLocalD = fFin.toLocalDate();
        /* devolveremos la ingo del protecto 0 (id, descripcion y cliente) */
        PrProyectos proyecto0 = proyectoRepository.getProyecto0();
        mapaEmpleadoPeticiones = crearMapaPeticiones(peticiones);

        try {

            // en el objeto devolvere la info preparada para imprimir: proyecto, empleados y pet. vacaciones por cada empleado
            JSONObject objetoJson = new JSONObject();
            JSONObject objetoProyecto = new JSONObject();
            objetoProyecto.put("id", proyecto0.getIdProyecto());
            objetoProyecto.put(DESCRIPCION, proyecto0.getNombre());
            objetoProyecto.put(CLIENTE, proyecto0.getCliente().getNombre());

            JSONArray arrayEmpleados = new JSONArray();

            for (Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado : mapaEmpleadoPeticiones.entrySet()) {
                JSONObject objetoEmpleado = new JSONObject();

                objetoEmpleado.put("id", empleado.getKey().getIdCiaEmpleado());
                objetoEmpleado.put(NOMBRE, empleado.getKey().getNombre());
                objetoEmpleado.put(APELLIDO1, empleado.getKey().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2, empleado.getKey().getSegundoApellido());

                objetoEmpleado.put(NOMBREM, empleado.getKey().getManager().getNombre());
                objetoEmpleado.put(APELLIDO1M, empleado.getKey().getManager().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2M, empleado.getKey().getManager().getSegundoApellido());

                /* lista con los dias que se han pedido */
                float sumaTotal = 0;
                ArrayList<JSONArray> arrays = new ArrayList<>(); //obtieneArrays(fInicioLocalD, fFinLocalD, empleado);

                JSONArray arrayHoras = arrays.get(0);
                JSONArray arrayEstados = arrays.get(1);

                for(int i=0; i<arrayHoras.length(); i++){
                    if(arrayHoras.getInt(i) != 0){
                        sumaTotal++;
                        arrayHoras.put(i, 1);
                    }
                }

                arrayHoras.put(sumaTotal);
                insertarPrimeroEnArray(arrayHoras, sumaTotal);
                insertarPrimeroEnArrayString(arrayEstados, "");
                objetoEmpleado.put("peticionesVacaciones", arrayHoras);
                objetoEmpleado.put("estadoPeticiones", arrayEstados);
                arrayEmpleados.put(objetoEmpleado);

            }
            objetoProyecto.put(EMPLEADOS, arrayEmpleados);
            objetoJson.put("0", objetoProyecto);
            objetoPeticiones.put(PROYECTOS, objetoJson);

        } catch (JSONException jsone) {
            log.error(ERRORJSON, jsone);
        }
        return objetoPeticiones;
    }


    @Override
    public JSONObject serializaPeticionVacaciones(List<VcSolicitudesVacaciones> peticiones, Date fInicio, Date fFin) {
        JSONObject objetoPeticiones = new JSONObject();

        Map<EmEmpleados, List<VcSolicitudesVacaciones>> mapaEmpleadoPeticiones = new LinkedHashMap<>();
        //esta parte lo que hace es meter en un mapa de mapas la informacion, para ordenarla por proyecto y empleado
        LocalDate fInicioLocalD = fInicio.toLocalDate();
        LocalDate fFinLocalD = fFin.toLocalDate();
        /* devolveremos la ingo del protecto 0 (id, descripcion y cliente) */
        PrProyectos proyecto0 = proyectoRepository.getProyecto0();
        for (VcSolicitudesVacaciones peti : peticiones) {
            EmEmpleados idEmpleadoAux = peti.getEmpleado();
            if(mapaEmpleadoPeticiones.containsKey(idEmpleadoAux)){
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            }else{
                mapaEmpleadoPeticiones.put(idEmpleadoAux, new ArrayList<VcSolicitudesVacaciones>());
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            }
        }
        try {
            // en el objeto devolvere la info preparada para imprimir: proyecto, empleados y pet. vacaciones por cada empleado
            JSONObject objetoJson = new JSONObject();
            JSONObject objetoProyecto = new JSONObject();
            objetoProyecto.put("id", proyecto0.getIdProyecto());
            objetoProyecto.put(DESCRIPCION, proyecto0.getNombre());
            objetoProyecto.put(CLIENTE, proyecto0.getCliente().getNombre());

            JSONArray arrayEmpleados = new JSONArray();

            for (Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado : mapaEmpleadoPeticiones.entrySet()) {
                JSONObject objetoEmpleado = new JSONObject();

                objetoEmpleado.put("id", empleado.getKey().getIdCiaEmpleado());
                objetoEmpleado.put(NOMBRE, empleado.getKey().getNombre());
                objetoEmpleado.put(APELLIDO1, empleado.getKey().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2, empleado.getKey().getSegundoApellido());


                objetoEmpleado.put(NOMBREM, empleado.getKey().getManager().getNombre());
                objetoEmpleado.put(APELLIDO1M, empleado.getKey().getManager().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2M, empleado.getKey().getManager().getSegundoApellido());

                /* lista con los dias que se han pedido */
                float sumaTotal = 0;
                ArrayList<JSONArray> arrays = new ArrayList<>(); //obtieneArrays(fInicioLocalD, fFinLocalD, empleado);

                JSONArray arrayHoras = arrays.get(0);
                JSONArray arrayEstados = arrays.get(1);

                for(int i=0; i<arrayHoras.length(); i++){
                    if(arrayHoras.getInt(i) != 0){
                        sumaTotal++;
                        arrayHoras.put(i, 1);
                    }
                }

                arrayHoras.put(sumaTotal);
                insertarPrimeroEnArray(arrayHoras, sumaTotal);
                insertarPrimeroEnArrayString(arrayEstados, "");
                objetoEmpleado.put("peticionesVacaciones", arrayHoras);
                objetoEmpleado.put("estadoPeticiones", arrayEstados);
                arrayEmpleados.put(objetoEmpleado);
            }
            objetoProyecto.put(EMPLEADOS, arrayEmpleados);
            objetoJson.put("0", objetoProyecto);
            objetoPeticiones.put(PROYECTOS, objetoJson);

        } catch (JSONException jsone) {
            log.error(ERRORJSON, jsone);
        }
        return objetoPeticiones;
    }

    @Override
    public List<Long> getIdsEstadosDeVacaciones(char estadoAbrev){
        List<Long> idsEstados = new ArrayList<>();

        /* recuperamos los codigos de estado para la contulta */
        if(estadoAbrev=='P'){
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones()); //PPL
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones()); //PM
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_RRHH.getIdEstadoVacaciones()); //PRRHH
            idsEstados.add((long) EstadoVacacionesEnum.DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones()); //DPRRHH
        } else if(estadoAbrev=='R'){
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones()); //RPL
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones()); //RM
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones()); //RRRHH
        } else if(estadoAbrev=='V'){
            idsEstados.add((long) EstadoVacacionesEnum.VALIDADA.getIdEstadoVacaciones()); //Validado
        }  else if(estadoAbrev=='D'){
            idsEstados.add((long) EstadoVacacionesEnum.DISFRUTADA.getIdEstadoVacaciones()); //Disfrutado
        } else if(estadoAbrev=='C'){
            idsEstados.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones()); //Cancelado
        } else { /* todos los estados */
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones()); //PPL
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones()); //PM
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_RRHH.getIdEstadoVacaciones()); //PRRHH
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones()); //RPL
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones()); //RM
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones()); //RRRHH
            idsEstados.add((long) EstadoVacacionesEnum.VALIDADA.getIdEstadoVacaciones()); //Validado
            idsEstados.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones()); //Cancelado
            idsEstados.add((long) EstadoVacacionesEnum.DISFRUTADA.getIdEstadoVacaciones()); //Disfrutado
            idsEstados.add((long) EstadoVacacionesEnum.DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones()); //DPRRHH
        }

        return idsEstados;
    }
    /**
     * @param array JSONArray
     * @param suma  float
     */
    public void insertarPrimeroEnArray(JSONArray array, float suma) {
        try {
            int pos = 0;
            // este bucle es para mover todos los objetos una posicion
            for (int i = array.length(); i > pos; i--) {
                array.put(i, array.get(i - 1));
            }
            array.put(pos, suma);
        } catch (JSONException e) {
            log.error("ERROR", e);
        }
    }

    public void insertarPrimeroEnArrayString(JSONArray array, String primero) {
        try {
            int pos = 0;
            // este bucle es para mover todos los objetos una posicion
            for (int i = array.length(); i > pos; i--) {
                array.put(i, array.get(i - 1));
            }
            array.put(pos, primero);
        } catch (JSONException e) {
            log.error("ERROR", e);
        }
    }
//    private ArrayList<JSONArray> obtieneArrays(LocalDate fInicioLocalD, LocalDate fFinLocalD, Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado) throws JSONException {
//        JSONArray arrayHoras = new JSONArray();
//        JSONArray arrayEstados = new JSONArray();
//        List<Long> idsRechazadoOCancelado = new ArrayList<>();
//        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones());//13L
//        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones());//14L
//        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones());//15L
//        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());//17L
//
//        //Procedencia es la sede que se desea consultar 1 para Madrid 0 para Cuenca
//        Integer procedencia = 1;
//        EmEmpleados e = empleado.getKey();
//
//        if(e.getIdOficina().equals(1)){
//            procedencia=1;
//        } else if(e.getIdOficina().equals(2)){
//            procedencia=2;
//        }
//
//        int cont=0;
//        for (LocalDate dia = fInicioLocalD; dia.isBefore(fFinLocalD.plusDays(1)); dia = dia.plusDays(1)) {
//            //cada dia de la petición
//            arrayHoras.put(0);
//            arrayEstados.put("");
//            for (VcSolicitudesVacaciones p : empleado.getValue()) {
//                /* itero sobre las fechas de la peticion, ya que solo tiene f inicio y fin, y no del dia en si */
//                for (LocalDate diaVacac = p.getFechaInicio().toLocalDate(); diaVacac.isBefore(p.getFechaFin().toLocalDate().plusDays(1)); diaVacac = diaVacac.plusDays(1)) {
//                    /* si es el mismo dia lo introduzco en el array */
//                    if (diaVacac.equals(dia)) {
//                        if(arrayEstados.get(cont) !=""){
//                            if (!idsRechazadoOCancelado.contains(p.getEstadoVacaciones().getIdEstadoVacaciones())){
//                                if(calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia) == null){
//                                    procedencia = 1;
//                                }
//                                arrayHoras.put(cont, calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia).doubleValue());//8 horas a mano, ver si puedo comparar con IH
//                                //arrayHoras.put(cont, 8); //8 horas a mano, ver si puedo comparar con IH
//                                arrayEstados.put(cont, p.getEstadoVacaciones().getEstado());
//                            }
//                        } else{
//                            if(calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia) == null){
//                                procedencia = 1;
//                            }
//                            arrayHoras.put(cont, calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia).doubleValue()); //8 horas a mano, ver si puedo comparar con IH
//
//                            arrayEstados.put(cont, p.getEstadoVacaciones().getEstado());
//                        }
//                        break;
//                    }
//                }
//            }
//            cont++;
//        }
//
//        ArrayList<JSONArray> arrays = new ArrayList<>();
//        arrays.add(arrayHoras);
//        arrays.add(arrayEstados);
//        return arrays;
//    }
    private Map<EmEmpleados, List<VcSolicitudesVacaciones>> crearMapaPeticiones(List<VcSolicitudesVacaciones> peticiones){
        Map<EmEmpleados, List<VcSolicitudesVacaciones>> mapaEmpleadoPeticiones = new LinkedHashMap<>();
        for (VcSolicitudesVacaciones peti : peticiones) {

            EmEmpleados idEmpleadoAux = peti.getEmpleado();
            if(mapaEmpleadoPeticiones.containsKey(idEmpleadoAux)){

                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);

            } else{
                mapaEmpleadoPeticiones.put(idEmpleadoAux, new ArrayList<VcSolicitudesVacaciones>());
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            }
        }
        return mapaEmpleadoPeticiones;
    }



    /********************************************************************************************************************************************
     ********************************************************************************************************************************************
     ********************************************************************************************************************************************
     *****************************************************VALIDACIONES***************************************************************************
     ********************************************************************************************************************************************
     ********************************************************************************************************************************************
     */

    @Override
    public List<VcSolicitudesVacaciones> getValidateByPL(Integer idCiaPL) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getValidateByPL", userLoggedIn);

        try {
            List<VcSolicitudesVacaciones> listaSolicitudes = solicitudesVacacionesRepository.findSolicitudesPorPL(idCiaPL);

            return listaSolicitudes;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
    @Override
    public List<VcSolicitudesVacaciones> getValidateByManager(List<Integer> empleados) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getValidateByManager", userLoggedIn);

        try {
            List<VcSolicitudesVacaciones> listaSolicitudes = new ArrayList<>();

            for (Integer idCiaEmpleado:empleados){
                List<VcSolicitudesVacaciones> listaAux = solicitudesVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);

                listaSolicitudes.addAll(listaAux);
            }
            return listaSolicitudes;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<VcSolicitudesVacaciones> getValidateByRRHH() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getValidateByRRHH", userLoggedIn);

        try {
            List<VcSolicitudesVacaciones> listaSolicitudes = solicitudesVacacionesRepository.findSolicitudesPorRRHH();

            return listaSolicitudes;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public boolean setHollidaysValidated(Integer idSolicitudesVacaciones, Integer idEstadoVacaciones, Integer idCiaUsuarioModi) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] setHollidaysValidated", userLoggedIn);

        try {
            solicitudesVacacionesRepository.updateEstadoVacaciones(idSolicitudesVacaciones, idEstadoVacaciones, idCiaUsuarioModi, null);
            return true;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public boolean setHollidaysRejected(Integer idSolicitudesVacaciones, Integer idEstadoVacaciones, Integer idCiaUsuarioModi, String descripcion) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] setHollidaysRejected", userLoggedIn);

        try {
            solicitudesVacacionesRepository.updateEstadoVacaciones(idSolicitudesVacaciones, idEstadoVacaciones, idCiaUsuarioModi, descripcion);
            return true;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public VcSolicitudesVacaciones getSolicitudesVacaciones(Integer idSolicitudesVacaciones) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getSolicitudesVacaciones", userLoggedIn);

        try {
            VcSolicitudesVacaciones emSolicitudesVacaciones = solicitudesVacacionesRepository.getOne(idSolicitudesVacaciones);
            return emSolicitudesVacaciones;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public boolean todoValidadoPL(Integer idSolicitudesVacaciones, Integer idProyecto) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getSolicitudesVacaciones", userLoggedIn);

        try {
            boolean todoValidado = true;
            solicitudesVacacionesRepository.updateEstadoSolicitudesProyecto(idSolicitudesVacaciones, idProyecto, 11);

            List<Integer> estados = solicitudesVacacionesRepository.findEstadosPorSolicitudes(idSolicitudesVacaciones);
            if(estados!=null){
                for (Integer est: estados){
                    if (est==10)
                        todoValidado=false;
                }
            }
            return todoValidado;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }



}
