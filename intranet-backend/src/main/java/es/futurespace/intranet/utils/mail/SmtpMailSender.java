package es.futurespace.intranet.utils.mail;

import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.constants.CorreoConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import jakarta.activation.URLDataSource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class SmtpMailSender implements MailSender {

    private static final Logger log = LogManager.getLogger(SmtpMailSender.class);
    private JavaMailSender javaMailSender;
    private static final String CID_LOGO_FUTURE = java.util.UUID.randomUUID().toString();
    private static final String CID_CUERPO = java.util.UUID.randomUUID().toString();
    private static final String CID_CSQ = java.util.UUID.randomUUID().toString();
    private static final String CID_ENS = java.util.UUID.randomUUID().toString();
    private static final String CID_ISO_IEC = java.util.UUID.randomUUID().toString();
    private static final String CID_SELLO_APPLUS = java.util.UUID.randomUUID().toString();
    private static final String CID_SELLO_PYME = java.util.UUID.randomUUID().toString();
    private static final String CID_SGS_ISO = java.util.UUID.randomUUID().toString();
    private static final String CID_YT = java.util.UUID.randomUUID().toString();
    private static final String CID_LINK = java.util.UUID.randomUUID().toString();
    private static final String CID_TW = java.util.UUID.randomUUID().toString();
    private static final String CID_IG = java.util.UUID.randomUUID().toString();
    private static final String CID_BLOG=java.util.UUID.randomUUID().toString();


    @Value("${spring.profiles.active}")
    private String activeProfile;

    @Value("${notification.url}")
    private String urlBody;

    @Autowired
    private Environment env;

    public void setJavaMailSender(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    /**************************************************************************************************************
     * Modificación: en esta clase se han comentado los "throw" que se lanzan al producirse "MessagingException"  *
     * debido a que el funcionamiento de la Intranet se ve afectado al escalar la excepción hacia arriba, porque  *
     * bloquea el resto de funcionalidades. De ahí que simplemente se muestre un mensaje informativo por la       *
     * consola y no se lance la excepción.                                                                        *
     **************************************************************************************************************/

    @Override
    public void send(List<String> to, List<String> cc, List<String> bcc, String subject, String body) throws MessagingException {
        try {
            subject = getSubjectPrefix(subject);
            //body = getBodyConcatUrl(body);
            javaMailSender.send(montarEmail(to, cc, bcc, subject, body));
        } catch (MessagingException me) {
            log.error(LogConstants.LOG_SEND_ERROR1, me.getMessage());
            //throw me;
        } catch (Exception e) {
            log.error(LogConstants.LOG_SEND_ERROR2, to, e.getMessage());
            //throw e;
        }
    }

    private MimeMessage montarEmail(List<String> to, List<String> cc, List<String> bcc, String subject, String body) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper;

        body = body.replace(CorreoConstants.MONTAREMAIL_CID, CorreoConstants.MONTAREMAIL_CID  + CID_LOGO_FUTURE);
        body = body.replace("cid-cuerpo:", CorreoConstants.MONTAREMAIL_CID + CID_CUERPO);
        body = body.replace("cid-csq:", CorreoConstants.MONTAREMAIL_CID + CID_CSQ);
        body = body.replace("cid-ens:", CorreoConstants.MONTAREMAIL_CID + CID_ENS);
        body = body.replace("cid-applus:", CorreoConstants.MONTAREMAIL_CID + CID_SELLO_APPLUS);
        body = body.replace("cid-pyme:", CorreoConstants.MONTAREMAIL_CID + CID_SELLO_PYME);
        body = body.replace("cid-iec:", CorreoConstants.MONTAREMAIL_CID + CID_ISO_IEC);
        body = body.replace("cid-sgs:", CorreoConstants.MONTAREMAIL_CID + CID_SGS_ISO);
        body = body.replace("cid-youtube:", CorreoConstants.MONTAREMAIL_CID + CID_YT);
        body = body.replace("cid-twitter:", CorreoConstants.MONTAREMAIL_CID + CID_TW);
        body = body.replace("cid-linkedin:", CorreoConstants.MONTAREMAIL_CID + CID_LINK);
       // body = body.replace("cid-instagram:",MailConstants.MONTAREMAIL_CID + CID_IG);
        body = body.replace("cid-blog:", CorreoConstants.MONTAREMAIL_CID + CID_BLOG);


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
            helper.addInline(CID_CUERPO, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("mail.jpg")));
            helper.addInline(CID_CSQ, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("CSQ-ITMS.jpg")));
            helper.addInline(CID_ENS, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("ens.png")));
            helper.addInline(CID_SELLO_APPLUS, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("ISO_9001 SN_RGB.png")));
            helper.addInline(CID_SELLO_PYME, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("Sello-Pyme.jpg")));
            helper.addInline(CID_ISO_IEC, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("ISO_IEC_27001_RGB.png")));
            helper.addInline(CID_SGS_ISO, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("SGS-ISO-14001.png")));
            helper.addInline(CID_YT, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("Youtube.png")));
            helper.addInline(CID_TW, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("Twitter.png")));
            helper.addInline(CID_LINK, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("Linkedin.png")));
          //helper.addInline(CID_IG, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("Instagram.png")));
            helper.addInline(CID_BLOG, new URLDataSource(SmtpMailSender.class.getClassLoader().getResource("Blog.png")));
            if (to.contains(env.getProperty(CorreoConstants.ENV_MAIL_ASESORIA))) {//En el caso de que el destino sea la asesoria el remitente será rrhh
                helper.setFrom(env.getProperty(CorreoConstants.ENV_MAIL_ASESORIA));
            } else {
                helper.setFrom(env.getProperty(CorreoConstants.HELPER_MAILSENDER));//Mail de la intranet
            }


        } else {
            log.error(CorreoConstants.EXCEPTION_MAILSENDER);
            //throw new MessagingException(CorreoConstants.EXCEPTION_MAILSENDER);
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
            log.error(LogConstants.LOG_SEND_ERROR1, me.getMessage());
            log.error(me.getCause());
            //throw me;
        } catch (Exception e) {
            log.error(LogConstants.LOG_SEND_ERROR2, to, e.getMessage());
            //throw e;
        }
    }

    @Override
    public void send(String to, String[] cc, String subject, String body) throws MessagingException {
        try {
            subject = getSubjectPrefix(subject);
            body = getBodyConcatUrl(body);
            javaMailSender.send(montarEmail(to, cc, subject, body));
        } catch (MessagingException me) {
            log.error(LogConstants.LOG_MAILSENDER_ERROR1.concat(me.getMessage() + "\n"), me);
            //throw me;
        } catch (Exception e) {
            log.error(LogConstants.LOG_MAILSENDER_ERROR2.concat(e.getMessage() + "\n"), e);
            //throw e;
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
            log.info(LogConstants.LOG_INFO_MAILSENDER1 + listTo.size() + LogConstants.LOG_INFO_MAILSENDER2);
        } catch (Exception e) {
            log.error(LogConstants.LOG_MAILSENDER_ERRORMASA.concat(e.getMessage() + "\n"), e);
            //throw e;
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
            helper.setFrom(env.getProperty(CorreoConstants.HELPER_MAILSENDER));

        } else {
            log.error(CorreoConstants.EXCEPTION_MAILSENDER);
            //throw new MessagingException(CorreoConstants.EXCEPTION_MAILSENDER);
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
            helper.setFrom(env.getProperty(CorreoConstants.HELPER_MAILSENDER));
        } else {
            log.error(CorreoConstants.EXCEPTION_MAILSENDER);
            //throw new MessagingException(CorreoConstants.EXCEPTION_MAILSENDER);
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
            helper.setFrom(env.getProperty((CorreoConstants.HELPER_MAILSENDER)));

        } else {
            log.error(CorreoConstants.EXCEPTION_MAILSENDER);
            //throw new MessagingException(CorreoConstants.EXCEPTION_MAILSENDER);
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
            subjectPrefix = CorreoConstants.SPRING_PROFILE_PREPRODUCTIONMAIL + " " + subject;
        } else if (Constants.SPRING_PROFILE_DEVELOPMENT.equals(activeProfile)) {
            subjectPrefix = CorreoConstants.SPRING_PROFILE_DES + " " + subject;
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
        return body + "\n\n" + urlBody;
    }
}
