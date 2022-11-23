package es.futurespace.intranet.utils.mail;

import es.futurespace.intranet.utils.constants.Constants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.activation.URLDataSource;
import javax.mail.MessagingException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.validation.constraints.NotNull;
import java.util.List;

public class SmtpMailSender implements MailSender {

    private static final Logger log = LogManager.getLogger(SmtpMailSender.class);
    private JavaMailSender javaMailSender;
    public static final String SPRING_PROFILE_PREPRODUCTIONMAIL = "INTRANET PRE -";
    public static final String SPRING_PROFILE_DES = "INTRANET DES -";
    private static final String CID_LOGO_FUTURE = java.util.UUID.randomUUID().toString();
    private static final String ENV_MAIL_ASESORIA = "mail.asesoria";

    private static final String ENV_MAIL_RRHH = "mail.rrhh";


    @Value("${spring.profiles.active}")
    private String activeProfile;

    @Value("${notification.url}")
    private String urlBody;

    @Autowired
    private Environment env;

    public void setJavaMailSender(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    @Override
    public void send(List<String> to, List<String> cc, List<String> bcc, String subject, String body) throws MessagingException {
        try {
            subject = getSubjectPrefix(subject);
            //body = getBodyConcatUrl(body);
            javaMailSender.send(montarEmail(to, cc, bcc, subject, body));
        } catch (MessagingException me) {
            log.error("Ha ocurrido un error al mandar el mensaje. Excepción: {}", me.getMessage());
            throw me;
        } catch (Exception e) {
            log.error("Error  al mandar el mensaje a {}. Excepción: {}", to, e.getMessage());
            throw e;
        }
    }

    private MimeMessage montarEmail(List<String> to, List<String> cc, List<String> bcc, String subject, String body) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper;

        body = body.replace("cid:", "cid:" + CID_LOGO_FUTURE);

        helper = new MimeMessageHelper(message, true); // true indicates

        if (to != null && !to.isEmpty()) {
            if (cc != null && !cc.isEmpty())
                helper.setCc(cc.toArray(new String[0]));
            if (bcc != null && !bcc.isEmpty())
                helper.setBcc(bcc.toArray(new String[0]));
            // multipart message
            helper.setSubject(subject);
            helper.setTo(to.toArray(new String[0]));
            helper.setText(body, true); // true indicates html
            helper.addInline(CID_LOGO_FUTURE, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("Future_Space_logo.png")));
            if (to.contains(env.getProperty(ENV_MAIL_ASESORIA))) {//En el caso de que el destino sea la asesoria el remitente será rrhh
                helper.setFrom(env.getProperty(ENV_MAIL_ASESORIA));
            } else {
                helper.setFrom(env.getProperty("spring.mail.username"));//Mail de la intranet
            }


        } else {
            throw new MessagingException("No se ha encontrado ningún destinatario a quien mandar el correo.");
        }
        return message;
    }

    @Override
    public void send(String to, String cc, String subject, String body) throws MessagingException {
        try {
            subject = getSubjectPrefix(subject);
            body = getBodyConcatUrl(body);
            javaMailSender.send(montarEmail(to, cc, subject, body));
        } catch (MessagingException me) {
            log.error("Ha ocurrido un error al mandar el mensaje. Excepción: {}", me.getMessage());
            throw me;
        } catch (Exception e) {
            log.error("Error  al mandar el mensaje a {}. Excepción: {}", to, e.getMessage());
            throw e;
        }
    }

    @Override
    public void send(String to, String[] cc, String subject, String body) throws MessagingException {
        try {
            subject = getSubjectPrefix(subject);
            body = getBodyConcatUrl(body);
            javaMailSender.send(montarEmail(to, cc, subject, body));
        } catch (MessagingException me) {
            log.error("Ha ocurrido un error al mandar el mensaje.\t".concat(me.getMessage() + "\n"), me);
            throw me;
        } catch (Exception e) {
            log.error("Error  al mandar el mensaje.\t".concat(e.getMessage() + "\n"), e);
            throw e;
        }
    }

    @Override
    public void sendMassEmail(List<String> listTo, String cc, String subject, String body) throws MessagingException {
        InternetAddress[] bccArrayList = new InternetAddress[listTo.size()];
        MimeMessage mMsgMontado;
        for (int i = 0; i < listTo.size(); i++) {
            bccArrayList[i] = new InternetAddress(listTo.get(i));
        }
        try {
            subject = getSubjectPrefix(subject);
            body = getBodyConcatUrl(body);
            mMsgMontado = montarEmailLote(cc, subject, body, bccArrayList);
            javaMailSender.send(mMsgMontado);
            log.info("email enviado en masa a " + listTo.size() + " direcciones");
        } catch (Exception e) {
            log.error("Error  al mandar el mensaje en masa.\t".concat(e.getMessage() + "\n"), e);
            throw e;
        }
    }

    public void sendCC(String to, String cc, String subject, String body) throws MessagingException {

        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper;

        helper = new MimeMessageHelper(message, true); // true indicates
        // multipart message
        helper.setSubject(subject);
        helper.setTo(to);
        helper.setCc(cc);
        helper.setText(body, true); // true indicates html

        // continue using helper for more functionalities
        // like adding attachments, etc.

        javaMailSender.send(message);
    }

    private MimeMessage montarEmail(@NotNull String to, @NotNull String cc, @NotNull String subject, String body) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper;

        helper = new MimeMessageHelper(message, true); // true indicates

        if (!to.equals("")) {
            if (!cc.equals(""))
                helper.setCc(cc);
            // multipart message
            helper.setSubject(subject);
            helper.setTo(to);
            helper.setText(body, true); // true indicates html
            helper.setFrom(env.getProperty("spring.mail.username"));

        } else {
            throw new MessagingException("No se ha encontrado ningún destinatario a quien mandar el correo.");
        }
        return message;
    }

    private MimeMessage montarEmailLote(@NotNull String cc, @NotNull String subject, String body,
                                        InternetAddress[] bcc) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true); // true indicates

        if (!cc.equals("")) {
            helper.setCc(cc);
        }

        if (bcc != null && bcc.length > 0) {
            helper.setBcc(bcc);
            // multipart message
            helper.setSubject(subject);
            helper.setText(body, true); // true indicates html
            helper.setFrom(env.getProperty("spring.mail.username"));
        } else {
            throw new MessagingException("No se ha encontrado ningún destinatario a quien mandar el correo.");
        }
        return message;
    }

    private MimeMessage montarEmail(@NotNull String to, @NotNull String[] cc, @NotNull String subject, String body) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper;

        helper = new MimeMessageHelper(message, true);

        if (!to.equals("")) {
            if (cc.length != 0) {
                helper.setCc(cc);
            }
            // multipart message
            helper.setSubject(subject);
            helper.setTo(to);
            helper.setText(body, true);
            helper.setFrom(env.getProperty("spring.mail.username"));

        } else {
            throw new MessagingException("No se ha encontrado ningún destinatario a quien mandar el correo.");
        }
        return message;
    }


    /**
     * Sets a prefix to the subject if active profile is "PRE"
     *
     * @param subject Current subject text
     * @return Final subject text
     */
    private String getSubjectPrefix(String subject) {
        String subjectPrefix = "";

        if (Constants.SPRING_PROFILE_PREPRODUCTION.equals(activeProfile)) {
            subjectPrefix = SPRING_PROFILE_PREPRODUCTIONMAIL + " " + subject;
        } else if (Constants.SPRING_PROFILE_DEVELOPMENT.equals(activeProfile)) {
            subjectPrefix = SPRING_PROFILE_DES + " " + subject;
        } else if (Constants.SPRING_PROFILE_PRODUCTION.equals(activeProfile)) {
            subjectPrefix = subject;
        }

        return subjectPrefix;
    }

    /**
     * Sets a URL to the body if active profile is "PRE", "PRO" or "DES"
     *
     * @param body Current body text
     * @return Final bodyURL text
     */
    private String getBodyConcatUrl(String body) {
        String bodyURL = body + "\n\n" + urlBody;

        return bodyURL;
    }
}
