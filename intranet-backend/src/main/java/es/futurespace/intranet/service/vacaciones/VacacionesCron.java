package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.repository.vacaciones.VcVacacionesDatosGeneralesRepository;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;

import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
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


    @Qualifier("smtpMailSender")
    @Autowired
    private MailSender mailSender;

    @Autowired
    private Environment env;

    @Autowired
    private VcVacacionesDatosGeneralesRepository vacacionesAdminRepository;

    @Autowired
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private SolicitudesVacacionesRepository solicitudesVacacionesRepository;

    @Autowired
    private VacacionesService vacacionesService;

    //TODO v: Incluir crons en el fichero properties una vez finalizada la implementacion de todos los cron de vacaciones
    /**
     * Establece el contador de diasVacacionesPasado = 0 a todos aquellos empleados cuyos dias de vacaciones a pasado
     * hayan caducado. (Flag vacacionesPasadoNoCaducan = 0)
     *
     * Se ejecuta todos los dias a las 23:55
     */
    @Scheduled(cron = "0 55 23 * * *")
    private void resetPastVacationDaysCounter(){
        log.info("[{}] CRON - ResetPastVacationDaysCounter", VacacionesCron.class.getSimpleName());

        try{
            LocalDate today = LocalDate.now();
            LocalDate expirationDate = vacacionesAdminRepository.getActiveExpirationDate().toLocalDate();

            if(today.isEqual(expirationDate)){
                log.info("[{}] Resetting vacation past days of all employees with expiration past vacation days", VacacionesCron.class.getSimpleName());
                empleadosRepository.resetPastVacationDaysCounterAllEmployees(0);
            }
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Envia correo de recordatorio de validacion de vacaciones a los validadores que esten pendiente de validar la solicitud
     * Las solicitudes que se recuerdan para validar son aquellas cuyos dias de vacaciones comienzan 10 dias despues
     * de la fehca actual. En caso de que a la solicitud solo le quede 1 dia LABORAL para comenzar, el corre enviado
     * se marcara con el formato de "urgente"
     *
     * Se ejecuta todos los dias a las 8:00
     */
    @Scheduled(cron = "0 0 8 * * *")
    private void sendReminderToVacationValidators(){
        log.info("[{}] CRON - SendReminderToVacationValidators", VacacionesCron.class.getSimpleName());

        try{
            List<VcSolicitudesVacaciones> pendingVacationRequestList =
                    solicitudesVacacionesRepository.findPendingVacationRequestBeforeDate(java.sql.Date.valueOf(LocalDate.now().plusDays(10)));

            if(!pendingVacationRequestList.isEmpty()){
                log.info("[{}] Sending vacation validation reminder mails to corresponding validators (RRHH, Manager or PL)",  VacacionesCron.class.getSimpleName());

                for (VcSolicitudesVacaciones pendingVacationRequest : pendingVacationRequestList) {
                    vacacionesService.vacationRequestMailSender(pendingVacationRequest, "reminder");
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
     *
     * Se ejecuta cada 24 de noviembre
     */
    @Scheduled(cron = "0 0 8 24 11 *")
    private void sendReminderRRHHSetVacationDaysAndExpirationDate(){
        log.info("[{}] CRON - sendReminderRRHHSetVacationDaysAndExpirationDate", VacacionesCron.class.getSimpleName());

        try{
            log.info("[{}] Sending mail to RRHH on {} to remind setting the vacation days and expiration date for the next year",
                    VacacionesCron.class.getSimpleName(), LocalDate.now());

            mailSender.send(
                    env.getProperty(ENV_MAIL_RRHH),
                    "",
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
     *
     * Se ejecuta cada 1 de enero
     */
    @Scheduled(cron = "0 0 0 1 1 ?")
    private void updateVacationDaysCounterAllEmployee(){
        log.info("[{}] CRON - updateVacationDaysCounterAllEmployee", VacacionesCron.class.getSimpleName());

        try{
            log.info("[{}] Updating all vacation days counters of all employees on {} ",
                    VacacionesCron.class.getSimpleName(), LocalDate.now());

            empleadosRepository.updateVacationDaysCountersNewYear(0);

            mailSender.send(
                    env.getProperty(ENV_MAIL_RRHH),
                    "",
                    MailConstants.UPDATE_SUCCESS_NEW_YEAR_VACATION_DATA_SUBJECT,
                    MailConstants.UPDATE_SUCCESS_NEW_YEAR_VACATION_DATA_BODY);

        }
        catch (MessagingException e){
            log.error("[{}] Unable to send confirmation mail to RRHH", VacacionesCron.class.getSimpleName());
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
        }
        catch (Exception e){
            log.error("[{}] Error updating vacation days counters of all employees. Sending mail to RRHH", VacacionesCron.class.getSimpleName());
            log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));

            try {
                mailSender.send(
                        env.getProperty(ENV_MAIL_RRHH),
                        "",
                        MailConstants.UPDATE_ERROR_NEW_YEAR_VACATION_DATA_SUBJECT,
                        MailConstants.UPDATE_ERROR_NEW_YEAR_VACATION_DATA_BODY);

            } catch (MessagingException messagingException) {
                log.error("[{}] Unable to send error mail to RRHH", VacacionesCron.class.getSimpleName());
                log.error(LOG_ERROR_RESPONSE, VacacionesCron.class.getSimpleName(), e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, VacacionesCron.class.getSimpleName(), Utilities.printStackTrace(e));
            }
        }
    }

}
