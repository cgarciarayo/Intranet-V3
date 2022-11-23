package es.futurespace.intranet.utils.mail;

/**
 * Created by laromera on 13/02/2017.
 */

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import javax.mail.MessagingException;
import java.util.List;

public class MockMailSender implements MailSender {

    private static final Log log = LogFactory.getLog(MockMailSender.class);

    @Override
    public void send(List<String> to, List<String> cc, List<String> bcc, String subject, String body) throws MessagingException {

    }

    @Override
    public void send(String to, String cc, String subject, String body) {
        log.info("Sending mail to " + to);
        log.info("Subject: " + subject);
        log.info("Body: " + body);
    }

    @Override
    public void send(String to, String[] cc, String subject, String body) throws MessagingException {
        log.info("Sending mail to " + to);
        log.info("Subject: " + subject);
        for (int i = 0; i < cc.length; i++) {
            log.info("CC " + cc[i]);
        }
        log.info("Body: " + body);
    }

    @Override
    public void sendMassEmail(List<String> listTo, String cc, String subject, String body) throws MessagingException {
        log.info("Sending mail to " + listTo);
        log.info("Subject: " + subject);
        log.info("CC " + cc);
        log.info("Body: " + body);
    }

}