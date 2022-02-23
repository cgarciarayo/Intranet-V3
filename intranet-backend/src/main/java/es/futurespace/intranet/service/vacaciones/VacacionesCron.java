package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;

import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.time.LocalDate;
import java.util.List;

@Service
@EnableScheduling
class VacacionesCron {

    private static final Logger log = FsLogManager.getLogger(VacacionesCron.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";
    private static final String ENV_MAIL_RRHH = "mail.rrhh";

    private static final String USER_LOGGED = "FUTURE SPACE";
    private static final Integer USER_UIDCIA = 0;

    private final MailSender mailSender;
    private final EmailService emailService;
    private final Environment env;
    private final CalendarioService calendarioService;
    private final EmpleadosRepository empleadosRepository;
    private final PeriodosVacacionesRepository periodosVacacionesRepository;
    private final SolicitudesVacacionesRepository solicitudesVacacionesRepository;
    private final VacacionesService vacacionesService;

    public VacacionesCron(@Qualifier("smtpMailSender") MailSender mailSender, EmailService emailService, Environment env,
                          CalendarioService calendarioService, EmpleadosRepository empleadosRepository,
                          PeriodosVacacionesRepository periodosVacacionesRepository, SolicitudesVacacionesRepository solicitudesVacacionesRepository, VacacionesService vacacionesService){
        this.mailSender = mailSender;
        this.emailService = emailService;
        this.env = env;
        this.calendarioService = calendarioService;
        this.empleadosRepository = empleadosRepository;
        this.periodosVacacionesRepository = periodosVacacionesRepository;
        this.solicitudesVacacionesRepository = solicitudesVacacionesRepository;
        this.vacacionesService = vacacionesService;
    }

    /**
     * Establece el contador de diasVacacionesPasado = 0 a todos aquellos empleados cuyos dias de vacaciones a pasado
     * hayan caducado. (Flag vacacionesPasadoNoCaducan = 0)
     */
    @Scheduled(cron = "${vacaciones.comprobar.caducidad}")
    private void resetPastVacationDaysCounter(){
        log.info("[{}] CRON - ResetPastVacationDaysCounter", USER_LOGGED);

        try{
            LocalDate today = LocalDate.now();
            LocalDate expirationDate = calendarioService.getActiveExpirationDate().toLocalDate();

            if(today.isEqual(expirationDate)){
                log.info("[{}] Resetting vacation past days of all employees with expiration past vacation days", USER_LOGGED);
                empleadosRepository.resetPastVacationDaysCounterAllEmployees(USER_UIDCIA);
            }
        }
        catch (Exception e){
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
    private void sendReminderToVacationValidators(){
        log.info("[{}] CRON - SendReminderToVacationValidators", USER_LOGGED);

        try{
            List<VcPeriodosVacaciones> pendingVacationPeriodList =
                    periodosVacacionesRepository.findPendingVacationRequestBeforeDate(java.sql.Date.valueOf(LocalDate.now().plusDays(10)));

            if(!pendingVacationPeriodList.isEmpty()){
                log.info("[{}] Sending vacation validation reminder mails to corresponding validators (RRHH, Manager or PL)",  USER_LOGGED);

                for (VcPeriodosVacaciones pendingVacationPeriod : pendingVacationPeriodList) {
                    VcSolicitudesVacaciones pendingVacationRequest = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(pendingVacationPeriod.getIdSolicitudVacaciones());
                    vacacionesService.vacationPeriodMailSender(pendingVacationRequest, "reminder", USER_UIDCIA);
                }
            }
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }

    }

    /**
     * Envia un correo el 24 de noviembre recordando a RRHH que tengan ya establecidas los dias de vacaciones y su
     * caducidad para el año siguiente. Ya que estos valores seran establecidos en todos los empleados el dia 1 de diciembre
     */
    @Scheduled(cron = "${vacaciones.recordatorio.rrhh}")
    private void sendReminderRRHHSetVacationDaysAndExpirationDate(){
        log.info("[{}] CRON - sendReminderRRHHSetVacationDaysAndExpirationDate", USER_LOGGED);

        try{
            log.info("[{}] Sending mail to RRHH on {} to remind setting the vacation days and expiration date for the next year",
                    USER_LOGGED, LocalDate.now());
/*
            mailSender.send(
                    env.getProperty(ENV_MAIL_RRHH),
                    "",
                    MailConstants.REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_SUBJECT,
                    MailConstants.REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_BODY);

 */

            emailService.cronVacaciones("VacationCronEmail", env.getProperty(ENV_MAIL_RRHH),
                    MailConstants.REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_SUBJECT,
                    MailConstants.REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_BODY);

        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
    }

    /**
     * Actualiza los contadores de vacaciones de todos los empleados para el año nuevo y notifica con un correo a RRHH
     * con el resultado de la operacion (tanto si falla como si funciona)
     */
    @Scheduled(cron = "${vacaciones.establecer.contadores}")
    private void updateVacationDaysCounterAllEmployee(){
        log.info("[{}] CRON - updateVacationDaysCounterAllEmployee", USER_LOGGED);

        try{
            log.info("[{}] Updating all vacation days counters of all employees on {} ",
                    USER_LOGGED, LocalDate.now());

            empleadosRepository.updateVacationDaysCountersNewYear(USER_UIDCIA);
/*
            mailSender.send(
                    env.getProperty(ENV_MAIL_RRHH),
                    "",
                    MailConstants.UPDATE_SUCCESS_NEW_YEAR_VACATION_DATA_SUBJECT,
                    MailConstants.UPDATE_SUCCESS_NEW_YEAR_VACATION_DATA_BODY);

 */

            emailService.cronVacaciones("VacationCronEmail", env.getProperty(ENV_MAIL_RRHH),
                    MailConstants.REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_SUBJECT,
                    MailConstants.REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_BODY);

        }
        catch (MessagingException e){
            log.error("[{}] Unable to send confirmation mail to RRHH", USER_LOGGED);
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
        catch (Exception e){
            log.error("[{}] Error updating vacation days counters of all employees. Sending mail to RRHH", USER_LOGGED);
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));

            try {
                /*
                mailSender.send(
                        env.getProperty(ENV_MAIL_RRHH),
                        "",
                        MailConstants.UPDATE_ERROR_NEW_YEAR_VACATION_DATA_SUBJECT,
                        MailConstants.UPDATE_ERROR_NEW_YEAR_VACATION_DATA_BODY);
                 */
                emailService.cronVacaciones("VacationCronEmail", env.getProperty(ENV_MAIL_RRHH),
                        MailConstants.REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_SUBJECT,
                        MailConstants.REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_BODY);

            } catch (MessagingException messagingException) {
                log.error("[{}] Unable to send error mail to RRHH", USER_LOGGED);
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
    private void cancelVacationRequestOfDischargedEmployees(){
        log.info("[{}] CRON - cancelVacationRequestOfDischargedEmployees", USER_LOGGED);

        try{
            java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
            List<EmEmpleados> todayDischargedEmployeesList = empleadosRepository.getDischargedEmployeesBetweenDates(today,today);

            if(!todayDischargedEmployeesList.isEmpty()){

                List<VcPeriodosVacaciones> vacationRequestList;
                for(EmEmpleados dischargedEmployee : todayDischargedEmployeesList){
                    vacationRequestList = periodosVacacionesRepository.findPendingVacationRequestOfEmployee(dischargedEmployee.getIdCiaEmpleado());

                    if(!vacationRequestList.isEmpty()){
                        log.info("[{}] Canceling {} vacation request/s of employee with: idCiaEmpleado {}, idEmpleado {} .",
                                USER_LOGGED,
                                vacationRequestList.size(),
                                dischargedEmployee.getIdCiaEmpleado(),
                                dischargedEmployee.getIdEmpleado());

                        for(VcPeriodosVacaciones vacationRequest : vacationRequestList){
                            vacacionesService.cancelVacationRequest(vacationRequest.getIdSolicitudVacaciones(), USER_UIDCIA);
                        }
                    }
                }
            }
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
    }


    /**
     * Busca todas las solicitudes de vacaciones en estado "Validada" cuya fecha fin es
     * estrictamente menor a la fecha actual y cambia su estado a "Disfrutada"
     */
    @Scheduled(cron = "${vacaciones.comprobar.disfrutadas}")
    private void changeVacationRequestStateToEnjoyed(){
        log.info("[{}] CRON - changeVacationRequestStateToEnjoyed", USER_LOGGED);

        try{
            List<VcPeriodosVacaciones> validatedVacationRequestList =
                    periodosVacacionesRepository.findValidatedVacationRequestBeforeDate(new java.sql.Date(System.currentTimeMillis()));

            if(!validatedVacationRequestList.isEmpty()){

                for(VcPeriodosVacaciones validatedVacationRequest : validatedVacationRequestList){
                     log.info("[{}] Changing state of vacation request with id {} to {} .",
                                USER_LOGGED,
                                validatedVacationRequest.getIdSolicitudVacaciones(),
                                EstadoVacacionesEnum.DISFRUTADA);

                        vacacionesService.enjoyVacationPeriod(validatedVacationRequest.getIdSolicitudVacaciones(), USER_UIDCIA);
                }
            }
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
    }
}
