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

}