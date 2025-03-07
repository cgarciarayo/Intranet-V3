package es.futurespace.intranet.email;


import es.futurespace.intranet.exception.IntranetException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;

import jakarta.mail.MessagingException;
import javax.naming.NamingException;
import java.io.IOException;

import static es.futurespace.intranet.utils.enums.ErroresEnum.ERROR_SENDING_NOTIFICATION_EMAIL;

public class EmailSenderWrapper {

    @Value("${notification.url}")
    private static String urlBody;

    private static final Logger log = LogManager.getLogger();

    public static void send(String trId, String to, String subject, String body) throws Exception {
        /*
        String from = (WebConfigCache.getSingletonConfig().getConfig(WebadmConfig.MAIL_FROM_ADDRESS.value));
        String personal = (WebConfigCache.getSingletonConfig().getConfig(WebadmConfig.MAIL_FROM_PERSONAL.value));
        String localHostName = (WebConfigCache.getSingletonConfig().getConfig(WebadmConfig.MAIL_LOCALHOST.value));
         */

        String localHostName = "futurespace-es.mail.protection.outlook.com";
        String personal = "intranet";
        String from = "Intranet@futurespace.com";

        /*from es el alias de "from", es decir, el nombre que aparece de la persona que te
         * ha mandado el correo. En este caso habrá que asignarle bien el nombre del correo
         * si es un grupo como interno, intranet o RRHH. Mientras que si es un empleado
         * habrá que asignarle el nombre completo del empleado*/

        try {
            EmailSender.send(trId, localHostName, from, personal, to, subject, body);
        } catch (NamingException | MessagingException | IOException e) {
            log.error("[{}] Failure trying to send email. Exception: {} - Cause: {}", trId, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ERROR_SENDING_NOTIFICATION_EMAIL);
        }
    }
}
