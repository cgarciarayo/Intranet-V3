package es.futurespace.intranet.utils.mail;

/**
 * Created by laromera on 13/02/2017.
 */

import es.futurespace.intranet.utils.constants.LogConstants;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import jakarta.mail.MessagingException;
import java.util.List;

public class MockMailSender implements MailSender {

    private static final Log log = LogFactory.getLog(MockMailSender.class);

    @Override
    public void send(List<String> to, List<String> cc, List<String> bcc, String subject, String body) throws MessagingException {

    }

    @Override
    public void send(String to, String cc, String subject, String body) {
        log.info(LogConstants.LOG_MOCKMAILSENDER_MAILTO + to);
        log.info(LogConstants.LOG_MOCKMAILSENDER_SUBJECT + subject);
        log.info(LogConstants.LOG_MOCKMAILSENDER_BODY + body);
    }

    @Override
    public void send(String to, String[] cc, String subject, String body) throws MessagingException {
        log.info(LogConstants.LOG_MOCKMAILSENDER_MAILTO + to);
        log.info(LogConstants.LOG_MOCKMAILSENDER_SUBJECT + subject);
        for (int i = 0; i < cc.length; i++) {
            log.info(LogConstants.LOG_MOCKMAILSENDER_CC + cc[i]);
        }
        log.info(LogConstants.LOG_MOCKMAILSENDER_BODY + body);
    }

    @Override
    public void sendMassEmail(List<String> listTo, String cc, String subject, String body) throws MessagingException {
        log.info(LogConstants.LOG_MOCKMAILSENDER_MAILTO + listTo);
        log.info(LogConstants.LOG_MOCKMAILSENDER_SUBJECT + subject);
        log.info(LogConstants.LOG_MOCKMAILSENDER_CC + cc);
        log.info(LogConstants.LOG_MOCKMAILSENDER_BODY + body);
    }

}