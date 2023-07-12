package es.futurespace.intranet.utils.constants;

/**
 * Contiene las constantes utilizadas para mandar correos
 */
public class MailConstants {

    private MailConstants() {}

    //EmailService
    public static final String ENV_MAIL_RRHH = "mail.rrhh";
    //Cambiar en producción
    public static final String ENV_MAIL_ASESORIA = "mail.asesoria";

    ///////////////////////UTILS////////////////////////////
    ////////////////////Mail>SmtpMailSender/////////////////////////
    public static final String SPRING_PROFILE_PREPRODUCTIONMAIL = "INTRANET PRE -";
    public static final String SPRING_PROFILE_DES = "INTRANET DES -";
    public static final String ENV_MAIL_ASESORIA = "mail.asesoria";
    public static final String MONTAREMAIL_CID = "cid:";
    public static final String HELPER_MAILSENDER = "spring.mail.username";
    public static final String EXCEPTION_MAILSENDER = "No se ha encontrado ningún destinatario a quien mandar el correo.";



}