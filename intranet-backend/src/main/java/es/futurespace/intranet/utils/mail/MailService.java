package es.futurespace.intranet.utils.mail;

import es.futurespace.intranet.config.IntranetProperties;
import es.futurespace.intranet.utils.constants.LogConstants;
import org.apache.commons.lang3.CharEncoding;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring4.SpringTemplateEngine;

import javax.mail.internet.MimeMessage;

/**
 * Service for sending e-mails.
 * <p>
 * We use the @Async annotation to send e-mails asynchronously.
 * </p>
 */
@Service
public class MailService {

    private static final Logger log = LogManager.getLogger(MailService.class);


    @Autowired
    private IntranetProperties jHipsterProperties;

    private JavaMailSenderImpl javaMailSender;

    @Autowired
    private MessageSource messageSource;

    private SpringTemplateEngine templateEngine;

    @Async
    public void sendEmail(String to, String subject, String content, boolean isMultipart, boolean isHtml) {
        log.debug(LogConstants.LOG_SENDEMAIL,isMultipart, isHtml, to, subject, content);

        // Prepare message using a Spring helper
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper message = new MimeMessageHelper(mimeMessage, isMultipart, CharEncoding.UTF_8);
            message.setTo(to);
            message.setFrom(jHipsterProperties.getMail().getFrom());
            message.setSubject(subject);
            message.setText(content, isHtml);
            javaMailSender.send(mimeMessage);
            log.debug(LogConstants.LOG_SENDEMAILTOUSER, to);
        } catch (Exception e) {
            log.warn(LogConstants.LOG_SENDEMAILWARN, to, e.getMessage());
        }
    }

}
