package es.futurespace.intranet.service.email;



import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.email.EmailSenderWrapper;
import es.futurespace.intranet.email.templates.MailBean;
import es.futurespace.intranet.email.templates.MailTemplateLoader;
import es.futurespace.intranet.email.templates.tags.*;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;


@Service
public class EmailService {

    private static final Logger log = FsLogManager.getLogger(PuestosOnStartupCache.class);

    public void cancelaVacaciones(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send email to cancel vacation [{}]", trId, email);

        TagCancelacionVacaciones tagCancelacionVacaciones = new TagCancelacionVacaciones(
                body
        );
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagCancelacionVacaciones);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void solicitudVacaciones(String trId, String email, String body)
          throws Exception {
            log.debug("[{}] Preparing to send vacation request email [{}]", trId, email);

            TagSolicitudVacaciones tagSolicitudVacaciones  = new TagSolicitudVacaciones(
                    body
            );
            MailBean mailBean = MailTemplateLoader.generateBody(trId, tagSolicitudVacaciones);
            log.debug("[{}] Mail body generated", trId);
            EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
            log.debug("[{}] Mail sent", trId);
    }

    public void recordatorioValidacion(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send vacation reminder email [{}]", trId, email);

        TagValidacionVacaciones tagValidacionVacaciones = new TagValidacionVacaciones(body);

        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagValidacionVacaciones);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void solicitudVacacionesValidada(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send validated vacation email [{}]", trId, email);
        TagSolicitudVacacionesValidada tagSolicitudVacacionesValidada = new TagSolicitudVacacionesValidada(body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagSolicitudVacacionesValidada);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void solicitudVacacionesRechazada(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send rejected holidays email [{}]", trId, email);
        TagSolicitudVacacionesRechazada tagSolicitudVacacionesRechazada = new TagSolicitudVacacionesRechazada(body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagSolicitudVacacionesRechazada);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void solicitudCambioCuentaBancaria(String trId, String email, String body)
            throws Exception {
        log.debug("[{}] Preparing to send rejected holidays email [{}]", trId, email);
        TagSolicitudCambioCuentaBancaria solicitudCambioCuentaBancaria = new TagSolicitudCambioCuentaBancaria(body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, solicitudCambioCuentaBancaria);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void alarmaProyecto(String trId, String email,String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send proejct alarm [{}]", trId, email);
        TagAlarmaProyecto alarmaProyecto = new TagAlarmaProyecto(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, alarmaProyecto);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void cronFichajes(String trId, String email,String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send cron notice[{}]", trId, email);
        TagCronFichajes cronFichajes = new TagCronFichajes(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, cronFichajes);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void cronVacaciones(String trId, String email,String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send cron notice[{}]", trId, email);
        TagCronVacaciones tagCronVacaciones = new TagCronVacaciones(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagCronVacaciones);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void avisoTarjetas(String trId, String email,String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send card notice[{}]", trId, email);
        TagAvisoTarjetas tagAvisoTarjetas = new TagAvisoTarjetas(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAvisoTarjetas);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void avisoAsignacion(String trId, String email,String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send assigment notice[{}]", trId, email);
        TagAvisoAsignacionProyecto tagAvisoAsignacionProyecto = new TagAvisoAsignacionProyecto(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAvisoAsignacionProyecto);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void avisoAsignacionValidador(String trId, String email,String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send assigment notice[{}]", trId, email);
        TagAvisoAsignacionValidador tagAvisoAsignacionValidador = new TagAvisoAsignacionValidador(body,subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAvisoAsignacionValidador);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void avisoRT(String trId, String email,String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send notification email, employee asigned as a RT [{}]", trId, email);
        TagAsignacionRT tagAsignacionRT = new TagAsignacionRT(subject, body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAsignacionRT);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void avisoRC(String trId, String email,String subject, String body)
            throws Exception {
        log.debug("[{}] Preparing to send notification email, employee asigned as a RC [{}]", trId, email);
        TagAsignacionRC tagAsignacionRC = new TagAsignacionRC(subject, body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAsignacionRC);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send( trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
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
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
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


        log.debug("[{}] Mail body generated", trId);
        //EmailSenderWrapper.send(trId, user.getUserEmail(), mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }


    public void sendCredencialesEmail(String trId, AgrTCredenciales credenciales, String email, String empresaNombre)
            throws Exception {
        log.debug("[{}] Preparing to send credenciales mail for email [{}] and nombreEmpresa [{}]", trId, email, empresaNombre);
        /*String formattedDate = formatSpanishDate(credenciales.getFechaGeneracion(), DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        TagEmpresaEnvioCredenciales tagEmpresaEnvioCredenciales = new TagEmpresaEnvioCredenciales(empresaNombre, credenciales.getApiKey(),
                Cypher.decryptDatabaseStr(credenciales.getApiSecret()), formattedDate);
        //MailBean mailBean = MailTemplateLoader.generateBody(trId, tagEmpresaEnvioCredenciales);
        log.debug("[{}] Mail body generated", trId);
        //EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }

    public void sendRecoveryPasswordEmail(String trId, AgrTUser user, String url) throws Exception{
        log.debug("[{}] Preparing to send new credenciales mail for username [{}]", trId, user.getUserName());
        String formattedTokenExpiryDate = formatSpanishDate(user.getPasswordResetTokenExpirationDateTime(), DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        TagUsuarioEnvioNuevasCredenciales tagUsuarioEnvioNuevasCredenciales = new TagUsuarioEnvioNuevasCredenciales(user.getUserLogin(),
                user.getUserName(), url, formattedTokenExpiryDate, null);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagUsuarioEnvioNuevasCredenciales);
        log.debug("[{}] Mail body generated", trId);
        EmailSenderWrapper.send(trId, user.getUserEmail(), mailBean.getSubject(), mailBean.getBody());
        log.debug("[{}] Mail sent", trId);
    }
    */
}

