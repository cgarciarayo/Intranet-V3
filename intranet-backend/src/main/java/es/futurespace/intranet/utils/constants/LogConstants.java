package es.futurespace.intranet.utils.constants;

import lombok.NoArgsConstructor;

/**
 * Constantes para el formato de los logs
 */
@NoArgsConstructor
public class LogConstants {

    ////////////////////  \\\\\\\\\\\\\\\\\\\\\\\
    // Formato log.info para los log
    public static final String LOG_INFO = "[{}] {} -";
    // Formato log.debug para los log debug
    public static final String LOG_DEBUG_IN = "[{}] {}";
    // Formato log.error para los log error response
    public static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    // Formato log.info para los finally
    public static final String FINALLY_RESPONSE = "[{}] Response {}";

    // Formato error.log para los error logs
    public static final String ERROR_LOG = "[{}] - {}";
    // Formato error.log para los errores de conexión con la raspberry
    public static final String ERROR_LOG_RASPBERRY_CONNECTION = "[{}] Failed connection to Raspberry access control from {}. Error {}";
    // Formato error.log para los errores de emails
    public static final String ERROR_LOG_SENDING_EMAIL = "[{}] Unable to send error mail to {}";

    // Formato log.debug para registrar las peticiones del usuario a Spring
    public static final String TRACE_LOG_IDROL = "[{}] idRol {}";
    public static final String TRACE_LOG_IDCIA = "[{}] idCia {}";

    public static final String GET_WEEKLY_IA_ON_DATE_RANGE = " get weekly ia on date range: {}/{}. With Status:{} ";

    // EmailService

    public static final String LOG_MAIL_VACATION_REQUEST = "[{}] Preparing to send vacation request email [{}]";
    public static final String LOG_MAIL_VACATION_CANCELED = "[{}] Preparing to send email to cancel vacation [{}]";
    public static final String LOG_MAIL_VACATION_VALIDATED = "[{}] Preparing to send validated vacation email [{}]";
    public static final String LOG_MAIL_VACATION_REJECTED = "[{}] Preparing to send rejected holidays email [{}]";
    public static final String LOG_MAIL_BANK_ACCOUNT_CHANGED = "[{}] Preparing to send bank account changed email [{}]";
    public static final String LOG_MAIL_PROJECT_ALARM = "[{}] Preparing to send project alarm [{}]";
    public static final String LOG_MAIL_CRON_SIGNINGS = "[{}] Preparing to send cron notice[{}]";
    public static final String LOG_MAIL_CRON_HOLIDAYS = "[{}] Preparing to send cron holidays notice[{}]";
    public static final String LOG_MAIL_CARD_NOTIFICATION = "[{}] Preparing to send card notice[{}]";
    public static final String LOG_MAIL_ASSIGMENT_NOTIFICATION = "[{}] Preparing to send assigment notice[{}]";
    public static final String LOG_MAIL_OVEREXERTION_DAYS = "[{}] Preparing to send validated overexertion days email [{}]";
    public static final String LOG_MAIL_ACTIVITY_ALLOCATION_REMINDER = "[{}] Preparing to send activity allocation reminder email [{}]";
    public static final String LOG_MAIL_ACTIVITY_ALLOCATION_REJECT = "[{}] Preparing to send activity allocation reject email [{}]";

    public static final String LOG_MAIL_RESICENSE_UPDATE = "[{}] Preparing to send update residence email [{}]";

    public static final String LOG_MAIL_MANAGER_REMINDER = "[{}] Preparing to send reminder to managers [{}]";

    public static final String LOG_MAIL_BODY_GENERATED = "[{}] Mail body generated";
    public static final String LOG_MAIL_SENT = "[{}] Mail sent";

    public static final String LOG_DEBUG_OUT = "[{}] CtUnidadesEjecucion = {}";

    public static final String LOG_TRACE_RESPONSE = "[{}] {}";


















    ///////////////////////CONTROLADORES////////////////////////////
    //////////////////////Fichajes controller//////////////////////
    public static final String LOG_RESPONSE = "[{}] Response";

    public static final String LOG_ACFICHAJES_TYPE="[{}] - new AcFichajes register of type: {}";
    public static final String LOG_QUERY_LAST_CHECK="[{}] - query last check out";
    public static final String LOG_CHECK_DATABASE_TS="[{}] - check database current timestamp";
    public static final String LOG_CHECK_LAST_PAUSE="[{}] -  Check last pause";
    public static final String LOG_CHECK_PAUSA_EMPLEADOS_JORNADA="[{}] -  Consulta los tiempos de pausa del empleado en la jornada";
    public static final String LOG_CONSULTA_FICHAJE_EMPLEADOS= "[{}] {} Consulta de los fichajes de empleado {}";
    public static final String LOG_CONSULTA_FICHAJE_ERRONEO= "[{}] {} Consulta de los fichajes erroneos";
    public static final String LOG_EXCEL_FICHAJE_EMPLEADOS= "[{}] {} Excel con los fichajes de los empleados {}";


    //////////////////////GestionTarjetas controller//////////////////////

    public static final String LOG_CREATE_EXTERNALUSERCARD = "[{}] {} - create ExternalUserCard";
    public static final String LOG_UPDATE_EXTERNALUSERCARD = "[{}] {} - update ExternalUserCard";

    public static final String LOG_DELETE_TARJETAID = "[{}] {} - baja tarjeta id[{}]";


    //////////////////////IaImputacionesHoras controller//////////////////////

    public static final String LOG_FINALLY_RESPONSE_IAIMPUTACIONESHORAS = "[{}] Response {}";

    //////////////////////IaImputacionesActividad controller//////////////////////

    public static final String LOG_GET_WEEKLYIAONRANGE = "[{}] {} - get weekly ia on date range: {}/{}. With Employee:{} ";
    public static final String LOG_SAVE_IA = "[{}] {} - Save IA";

    public static final String LOG_SAVE_IALARGOPLAZO = "[{}] {} - Save IA Largo Plazo";

    public static final String LOG_GET_WEEKLYIAONRANGE_STATUS = "[{}] {} - get weekly ia on date range: {}/{}. With Status:{} ";

    public static final String LOG_GET_PRODUCTIVITYONRANGE = "[{}] {} - get productivity report on date range: {}/{}. With Activity:{}";

    public static final String LOG_EXPORT_CONSULTAESTADO = "[{}] {} - export Consulta Estado: {}/{}. ";

    public static final String LOG_ACTIVITYALLOCATION_REQ = "[{}] {} - Get activity allocation request query";
    public static final String LOG_ACTIVITYALLOCATION_EXCEL_REQ = "[{}] {} - Get activity allocation excel request query";
    public static final String LOG_ACTIVITYALLOCATION_EXCEL_REQ_ADMIN = "[{}] {} - Get activity allocation excel request query admin";
    public static final String LOG_ERROR_CONSULTAIA = "[{}] {} - Sólo puede consultar su propia IA semanal {}";
    public static final String LOG_ERROR_IMPUTACIONLARGOPLAZO = "[{}] {} - No se ha podido imputar a Largo Plazo";

}