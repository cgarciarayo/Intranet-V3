package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@EnableScheduling
class VacacionesCron {

    private static final Logger log = FsLogManager.getLogger(VacacionesCron.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = LogConstants.LOG_ERROR_RESPONSE;
    private static final String ERROR_LOG_RESPONSE = LogConstants.ERROR_LOG;

    private static final String MAIL_DATE_FORMAT = Constants.DATE_FORMAT_DDMMYYYY;

    private static final String USER_LOGGED = Constants.USER_LOGGED;
    private static final Integer USER_UIDCIA = 0;

    private final EmailService emailService;
    private final Environment env;
    private final CalendarioService calendarioService;
    private final EmpleadosRepository empleadosRepository;
    private final PeriodosVacacionesRepository periodosVacacionesRepository;
    private final SolicitudesVacacionesRepository solicitudesVacacionesRepository;
    private final SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository;
    private final VacacionesService vacacionesService;

    public VacacionesCron(EmailService emailService, Environment env, SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository,
                          CalendarioService calendarioService, EmpleadosRepository empleadosRepository,
                          PeriodosVacacionesRepository periodosVacacionesRepository, SolicitudesVacacionesRepository solicitudesVacacionesRepository, VacacionesService vacacionesService) {
        this.emailService = emailService;
        this.env = env;
        this.calendarioService = calendarioService;
        this.empleadosRepository = empleadosRepository;
        this.periodosVacacionesRepository = periodosVacacionesRepository;
        this.solicitudesVacacionesRepository = solicitudesVacacionesRepository;
        this.vacacionesService = vacacionesService;
        this.solicitudesVacacionesProyectoRepository = solicitudesVacacionesProyectoRepository;
    }

    /**
     * Establece el contador de diasVacacionesPasado = 0 a todos aquellos empleados cuyos dias de vacaciones a pasado
     * hayan caducado. (Flag vacacionesPasadoNoCaducan = 0)
     */
    @Scheduled(cron = "${vacaciones.comprobar.caducidad}")
    private void resetPastVacationDaysCounter() {
        log.info(LogConstants.LOG_CRON_RESET_VACACIONES, USER_LOGGED);
        try {
            LocalDate today = LocalDate.now();
            LocalDate expirationDate = calendarioService.getActiveExpirationDate().toLocalDate();

            if (today.isEqual(expirationDate)) {
                log.info(LogConstants.LOG_RESET_VACACIONES_WITH_EXPIRATION, USER_LOGGED);
                empleadosRepository.resetPastVacationDaysCounterAllEmployees(USER_UIDCIA);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
    }

    /**
     * Envia correo de recordatorio de validación de vacaciones a los validadores que esten pendiente de validar la solicitud
     * Las solicitudes que se recuerdan para validar son aquellas cuyos dias de vacaciones comienzan 10 dias después
     * de la fecha actual. En caso de que a la solicitud solo le quede 1 dia LABORAL para comenzar, el corre enviado
     * se marcara con el formato de "urgente"
     */
    @Scheduled(cron = "${vacaciones.recordatorio.validacion}")
    private void sendReminderToVacationValidators() {
        log.info(LogConstants.LOG_CRON_RECORDATORIO_VALIDACION_VACACIONES, USER_LOGGED);

        try {
            List<VcPeriodosVacaciones> pendingVacationPeriodList = periodosVacacionesRepository.findPendingVacationRequestBeforeDate(java.sql.Date.valueOf(LocalDate.now().plusDays(10)));
            if (!pendingVacationPeriodList.isEmpty()) {
                log.info(LogConstants.LOG_RECORDATORIO_VALIDACION_VACACIONES, USER_LOGGED);

                for (VcPeriodosVacaciones pendingVacationPeriod : pendingVacationPeriodList) {
                    VcSolicitudesVacaciones pendingVacationRequest = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(pendingVacationPeriod.getIdSolicitudVacaciones());
                    EmEmpleados empleado = pendingVacationRequest.getEmpleado();
                    boolean urgente = 1 >= calendarioService.getWorkdaysBetweenDates(Date.valueOf(LocalDate.now()), pendingVacationPeriod.getFechaInicio(), empleado.getIdOficina()).size();
                    List<PrProyectos> proyectosEmpleadoList = solicitudesVacacionesProyectoRepository.getProjectsByVacationId(pendingVacationRequest.getIdSolicitudVacaciones());
                    LocalDate fechaInicio = pendingVacationPeriod.getFechaInicio().toLocalDate();
                    LocalDate fechaFin = pendingVacationPeriod.getFechaFin().toLocalDate();
                    String fechaInicioFormated = fechaInicio.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
                    String fechaFinFormated = fechaFin.format(DateTimeFormatter.ofPattern(MAIL_DATE_FORMAT));
                    String periodo = fechaInicio.equals(fechaFin) ? fechaInicioFormated : fechaInicioFormated + " - " + fechaFinFormated;
                    emailService.recordatorioValidacion(USER_LOGGED, empleado, proyectosEmpleadoList, periodo, pendingVacationRequest.getIdEstadoVacaciones(), urgente);
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }

    }

    /**
     * Envia un correo el 24 de noviembre recordando a RRHH que tengan ya establecidas los dias de vacaciones y su
     * caducidad para el año siguiente. Ya que estos valores seran establecidos en todos los empleados el dia 1 de diciembre
     */
    @Scheduled(cron = "${vacaciones.recordatorio.rrhh}")
    private void sendReminderRRHHSetVacationDaysAndExpirationDate() {
        log.info(LogConstants.LOG_CRON_RECORDATORIO_RRHH_VACACIONES, USER_LOGGED);

        try {
            log.info(LogConstants.LOG_RECORDATORIO_RRHH_VACACIONES, USER_LOGGED, LocalDate.now());
            emailService.cronVacacionesReminder(USER_LOGGED);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
    }

    /**
     * Actualiza los contadores de vacaciones de todos los empleados para el año nuevo y notifica con un correo a RRHH
     * con el resultado de la operacion (tanto si falla como si funciona)
     */
    @Scheduled(cron = "${vacaciones.establecer.contadores}")
    private void updateVacationDaysCounterAllEmployee() {
        log.info(LogConstants.LOG_CRON_CONTADORES_VACACIONES, USER_LOGGED);

        try {
            log.info(LogConstants.LOG_ACTUALIZAR_CONTADORES_VACACIONES, USER_LOGGED, LocalDate.now());
            empleadosRepository.updateVacationDaysCountersNewYear(USER_UIDCIA);
            emailService.cronVacacionesSuccess(USER_LOGGED);

        } catch (MessagingException e) {
            log.error(LogConstants.LOG_CONFIRMACION_RRHH_ERROR, USER_LOGGED);
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        } catch (Exception e) {
            log.error(LogConstants.LOG_ACTUALIZAR_CONTADORES_ERROR, USER_LOGGED);
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));

            try {
                emailService.cronVacacionesError(USER_LOGGED);

            } catch (MessagingException messagingException) {
                log.error(LogConstants.LOG_MAIL_RRHH_ERROR, USER_LOGGED);
                log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Cancela las solicitudes de vacaciones de todos empleados con fecha de baja correspondiente al dia actual
     * Se cancelaran todas las solicitudes cuya fecha de inicio sea estrictamente mayor a la fecha actual
     */
    @Scheduled(cron = "${vacaciones.comprobar.empleado}")
    private void cancelVacationRequestOfDischargedEmployees() {
        log.info(LogConstants.LOG_CRON_CANCEL_SOLICITUD_VACACIONES, USER_LOGGED);

        try {
            java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
            List<EmEmpleados> todayDischargedEmployeesList = empleadosRepository.getDischargedEmployeesBetweenDates(today, today);

            if (!todayDischargedEmployeesList.isEmpty()) {

                List<VcPeriodosVacaciones> vacationRequestList;
                for (EmEmpleados dischargedEmployee : todayDischargedEmployeesList) {
                    vacationRequestList = periodosVacacionesRepository.findPendingVacationRequestOfEmployee(dischargedEmployee.getIdCiaEmpleado());

                    if (!vacationRequestList.isEmpty()) {
                        log.info(LogConstants.LOG_CANCEL_SOLICITUD_VACACIONES,
                                USER_LOGGED,
                                vacationRequestList.size(),
                                dischargedEmployee.getIdCiaEmpleado(),
                                dischargedEmployee.getIdEmpleado());

                        for (VcPeriodosVacaciones vacationRequest : vacationRequestList) {
                            vacacionesService.cancelVacationRequest(vacationRequest.getIdSolicitudVacaciones(), USER_UIDCIA);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
    }


    /**
     * Busca todas las solicitudes de vacaciones en estado "Validada" cuya fecha fin es
     * estrictamente menor a la fecha actual y cambia su estado a "Disfrutada"
     */
    @Scheduled(cron = "${vacaciones.comprobar.disfrutadas}")
    private void changeVacationRequestStateToEnjoyed() {
        log.info(LogConstants.LOG_CRON_ESTADO_VACACIONES_DISFRUTADA, USER_LOGGED);

        try {
            List<VcPeriodosVacaciones> validatedVacationRequestList =
                    periodosVacacionesRepository.findValidatedVacationRequestBeforeDate(new java.sql.Date(System.currentTimeMillis()));

            if (!validatedVacationRequestList.isEmpty()) {

                for (VcPeriodosVacaciones validatedVacationRequest : validatedVacationRequestList) {
                    log.info(LogConstants.LOG_CAMBIO_ESTADO_VACACIONES_DISFRUTADA,
                            USER_LOGGED,
                            validatedVacationRequest.getIdSolicitudVacaciones(),
                            EstadoVacacionesEnum.DISFRUTADA);

                    vacacionesService.enjoyVacationPeriod(validatedVacationRequest.getIdSolicitudVacaciones(), USER_UIDCIA);
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
    }
}
