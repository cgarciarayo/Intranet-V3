package es.futurespace.intranet.service.email;


import es.futurespace.intranet.email.EmailSenderWrapper;
import es.futurespace.intranet.email.templates.MailBean;
import es.futurespace.intranet.email.templates.MailTemplateLoader;
import es.futurespace.intranet.email.templates.tags.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class EmailService {

    private static final Logger log = FsLogManager.getLogger(EmailService.class);
    private static final String LOG_MAIL_BODY_GENERATED = "[{}] Mail body generated";
    private static final String LOG_MAIL_SENT = "[{}] Mail sent";
    
    private final MailSender mailSender;

    @Autowired
    public EmailService(@Qualifier("smtpMailSender") MailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void cancelaVacaciones(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send email to cancel vacation [{}]", trId, email);

        TagCancelacionVacaciones tagCancelacionVacaciones = new TagCancelacionVacaciones(
                body
        );
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagCancelacionVacaciones);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void solicitudVacaciones(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send vacation request email [{}]", trId, email);

        TagSolicitudVacaciones tagSolicitudVacaciones = new TagSolicitudVacaciones(
                body
        );
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagSolicitudVacaciones);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void recordatorioValidacion(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send vacation reminder email [{}]", trId, email);

        TagValidacionVacaciones tagValidacionVacaciones = new TagValidacionVacaciones(body);

        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagValidacionVacaciones);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void solicitudVacacionesValidada(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send validated vacation email [{}]", trId, email);
        TagSolicitudVacacionesValidada tagSolicitudVacacionesValidada = new TagSolicitudVacacionesValidada(body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagSolicitudVacacionesValidada);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void solicitudVacacionesRechazada(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send rejected holidays email [{}]", trId, email);
        TagSolicitudVacacionesRechazada tagSolicitudVacacionesRechazada = new TagSolicitudVacacionesRechazada(body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagSolicitudVacacionesRechazada);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void solicitudCambioCuentaBancaria(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send rejected holidays email [{}]", trId, email);
        TagSolicitudCambioCuentaBancaria solicitudCambioCuentaBancaria = new TagSolicitudCambioCuentaBancaria(body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, solicitudCambioCuentaBancaria);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void alarmaProyecto(String trId, String email, String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send proejct alarm [{}]", trId, email);
        TagAlarmaProyecto alarmaProyecto = new TagAlarmaProyecto(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, alarmaProyecto);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void cronFichajes(String trId, String email, String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send cron notice[{}]", trId, email);
        TagCronFichajes cronFichajes = new TagCronFichajes(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, cronFichajes);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void cronVacaciones(String trId, String email, String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send cron notice[{}]", trId, email);
        TagCronVacaciones tagCronVacaciones = new TagCronVacaciones(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagCronVacaciones);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void avisoTarjetas(String trId, String email, String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send card notice[{}]", trId, email);
        TagAvisoTarjetas tagAvisoTarjetas = new TagAvisoTarjetas(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAvisoTarjetas);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void avisoAsignacion(String trId, String email, String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send assigment notice[{}]", trId, email);
        TagAvisoAsignacionProyecto tagAvisoAsignacionProyecto = new TagAvisoAsignacionProyecto(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAvisoAsignacionProyecto);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void avisoAsignacionValidador(String trId, String email, String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send assigment notice[{}]", trId, email);
        TagAvisoAsignacionValidador tagAvisoAsignacionValidador = new TagAvisoAsignacionValidador(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAvisoAsignacionValidador);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void avisoRT(String trId, String email, String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send notification email, employee asigned as a RT [{}]", trId, email);
        TagAsignacionRT tagAsignacionRT = new TagAsignacionRT(subject, body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAsignacionRT);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void avisoRC(String trId, String email, String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send notification email, employee asigned as a RC [{}]", trId, email);
        TagAsignacionRC tagAsignacionRC = new TagAsignacionRC(subject, body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAsignacionRC);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void solicitudSobreesfuerzoValidada(String trId, EmDiasSobreesfuerzo ss, EmEmpleados emp, EmEmpleados man) throws Exception {
        List<String> to = new ArrayList<>();
//        to.add(man.getEmail());
//        to.add(emp.getEmail());
        to.add("amrubio@futurespace.es");

        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();

        log.debug("[{}] Preparing to send validated overexertion days email [{}]", trId, to);
        TagSolicitudSobreesfuerzoValidada tagSolicitudSobreesfuerzoValidada = new TagSolicitudSobreesfuerzoValidada(manager, empleado, ss.getNumeroDias().toString());
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagSolicitudSobreesfuerzoValidada);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void solicitudSobreesfuerzoRechazada(String trId, List<String> to, List<String> cc, String body) throws Exception {
        log.debug("[{}] Preparing to send validated overexertion days email [{}]", trId, to);
        TagSolicitudSobreesfuerzo tagSolicitudSobreesfuerzo = new TagSolicitudSobreesfuerzo(body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagSolicitudSobreesfuerzo);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, cc, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    /*
    public void sendAltaEmail(String trId, AgrTCredenciales credenciales, String email, String empresaNombre)
            throws Exception {
        log.debug("[{}] Preparing to send alta mail for email [{}] and nombreEmpresa [{}]", trId, email, empresaNombre);
        long expirationDays = Long.parseLong(WebConfigCache.getSingletonConfig().getConfig(WebadmConfig.KEY_SECRET_EXPIRATION_DAYS.value));
        credenciales.setApiSecret(Cypher.decryptDatabaseStr(credenciales.getApiSecret()));
        LocalDateTime ldt = credenciales.getFechaGeneracion().toInstant().atZone(ZoneId.systemDefault())
                .toLocalDateTime().plus(expirationDays, ChronoUnit.DAYS);
        Date expirationDate = java.util.Date.from(ldt.atZone(ZoneId.systemDefault())
                .toInstant());

        String formattedDate = formatSpanishDate(expirationDate, DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        TagEmpresaAlta tagEmpresaAlta = new TagEmpresaAlta(empresaNombre, credenciales.getApiKey(),
                credenciales.getApiSecret(), formattedDate);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagEmpresaAlta);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }*/
    /*
    public void sendAltaEmail(String trId, AgrTUser user, String url)
            throws Exception {
        log.debug("[{}] Preparing to send alta email for user {}", trId, user.getUserName());
        //String formattedExpirationTokenDate = formatSpanishDate(user.getPasswordResetTokenExpirationDateTime(), DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        /*TagUsuarioAlta tagUsuarioAlta = new TagUsuarioAlta(user.getUserName(),
                user.getUserLogin(),url,
                formattedExpirationTokenDate);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagUsuarioAlta);


        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        //EmailSenderWrapper.send(trId, user.getUserEmail(), mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }


    public void sendCredencialesEmail(String trId, AgrTCredenciales credenciales, String email, String empresaNombre)
            throws Exception {
        log.debug("[{}] Preparing to send credenciales mail for email [{}] and nombreEmpresa [{}]", trId, email, empresaNombre);
        /*String formattedDate = formatSpanishDate(credenciales.getFechaGeneracion(), DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        TagEmpresaEnvioCredenciales tagEmpresaEnvioCredenciales = new TagEmpresaEnvioCredenciales(empresaNombre, credenciales.getApiKey(),
                Cypher.decryptDatabaseStr(credenciales.getApiSecret()), formattedDate);
        //MailBean mailBean = MailTemplateLoader.generateBody(trId, tagEmpresaEnvioCredenciales);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        //EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void sendRecoveryPasswordEmail(String trId, AgrTUser user, String url) throws Exception{
        log.debug("[{}] Preparing to send new credenciales mail for username [{}]", trId, user.getUserName());
        String formattedTokenExpiryDate = formatSpanishDate(user.getPasswordResetTokenExpirationDateTime(), DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        TagUsuarioEnvioNuevasCredenciales tagUsuarioEnvioNuevasCredenciales = new TagUsuarioEnvioNuevasCredenciales(user.getUserLogin(),
                user.getUserName(), url, formattedTokenExpiryDate, null);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagUsuarioEnvioNuevasCredenciales);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        EmailSenderWrapper.send(trId, user.getUserEmail(), mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }
    */
}

