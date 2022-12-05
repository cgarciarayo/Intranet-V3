package es.futurespace.intranet.utils.constants;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Constantes de la aplicación.
 */
public final class Constants {

    // Spring profile for development and production, see http://jhipster.github.io/profiles/
    public static final String SPRING_PROFILE_DEVELOPMENT = "dev";

    //////////////////// Constantes para el formato de los logs \\\\\\\\\\\\\\\\\\\\\\\
    // Formato log.info para los log
    public static final String LOG_INFO = "[{}] {} -";
    public static final String GET_WEEKLY_IA_ON_DATE_RANGE = " get weekly ia on date range: {}/{}. With Status:{} ";
    // Formato log.info para los finally
    public static final String FINALLY_RESPONSE = "[{}] Response {}";
    // Formato log.error para los log error response
    public static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    // Formato error.log para los error logs
    public static final String ERROR_LOG_RESPONSE = "[{}] - {}";
    // Formato error.log para los errores de conexión con la raspberry
    public static final String LOG_ERROR_CONNECTION = "[{}] Failed connection to Raspberry access control from {}. Error {}";
    // Formato error.log para los errores de emails
    public static final String ERROR_SENDING_EMAIL = "[{}] Unable to send error mail to {}";

    // Formato log.debug para los log debug
    public static final String LOG_DEBUG_IN = "[{}] {}";

    // Formato log.debug para registrar las peticiones del usuario a Spring
    public static final String TRACE_LOG_IDROL = "[{}] idRol {}";
    public static final String TRACE_LOG_IDCIA = "[{}] idCia {}";


    public static final String SPRING_PROFILE_PREPRODUCTION = "pre";
    public static final String SPRING_PROFILE_PRODUCTION = "pro";
    // Spring profile used when deploying with Spring Cloud (used when deploying to CloudFoundry)
    public static final String SPRING_PROFILE_CLOUD = "cloud";
    // Spring profile used when deploying to Heroku
    public static final String SPRING_PROFILE_HEROKU = "heroku";
    // Spring profile used to disable swagger
    public static final String SPRING_PROFILE_NO_SWAGGER = "no-swagger";
    // Spring profile used to disable running liquibase
    public static final String SPRING_PROFILE_NO_LIQUIBASE = "no-liquibase";

    public static final String SYSTEM_ACCOUNT = "system";

    //Representación del formato para obtener un string de un ZonedDateTime
    public static final String DATE_TIME_FORMAT_EMAIL_FICHAJES = "dd/MM/uu HH:mm";

    //Formatos para los log.info que se utilizan para registrar que se estan enviando notificaciones a los empleados por
    //tener un fichaje de conexión/entrada durante mucho tiempo (FichajesCron.java)
    public static final String CUT_OF_NOTIFICATION_OFFICE_SIGN = "[{}] - Employee with code {} has an office sign in " +
            "with date and time [{}]. As it has a duration longer than the sign in end threshold, a new register of " +
            "type disconnect is inserted an a notification is send to him and his manager";
    public static final String CUT_OF_NOTIFICATION_ONLINE_SIGN = "[{}] - Employee with code {} has an online sign in " +
            "with date and time [{}]. As it has a duration longer than the sign in end threshold, a new register of " +
            "type disconnect is inserted an a notification is send to him and his manager";
    public static final String OVERTIME_NOTIFICATION_OFFICE_SIGN = "[{}] - Employee with code {} has an office " +
            "sign in with date and time [{}]. As it has a duration longer than the notification threshold, a " +
            "notification is send to him";
    public static final String OVERTIME_NOTIFICATION_ONLINE_SIGN = "[{}] - Employee with code {} has an online " +
            "sign in with date and time [{}]. As it has a duration longer than the notification threshold, a " +
            "notification is send to him";
    public static final String OVERTIME_NOTIFICATION_OFFICE_SIGN_RESEND = "[{}] - Employee with code {} has an office" +
            " sign in with date and time [{}]. As it has a duration longer than the notification threshold and the " +
            "notification period has passed, another notification is sent to him";
    public static final String OVERTIME_NOTIFICATION_ONLINE_SIGN_RESEND = "[{}] - Employee with code {} has an online" +
            " sign in with date and time [{}]. As it has a duration longer than the notification threshold and the " +
            "notification period has passed, another notification is sent to him";

    /////////////////////////////////////////////////Migracion de fichajes////////////////////////////////////////////
    public static final String INSERT_PERIODO_IA = "INSERT INTO `IA_PERIODO_IMPUTACIONES` (`idCiaEmpleado`, `fechaInicio`," +
            " `fechaFin`, `idEstadoImputacion`, `idCiaUsuarioAlta`, `fechaAlta`, `idCiaUsuarioModi`,`fechaModi`) VALUES ('";
    public static final String INSERT_IA_PROYECTO = "INSERT INTO `IA_IMPUTACIONES_PROYECTO` (`idPeriodoImputacion`, " +
            "`idProyecto`, `idTipoActividad`, `idEstadoImputacion`, `observaciones`, `idCiaValidador`, `fechaAlta`, " +
            "`idCiaUsuarioAlta`, `idCiaUsuarioModi`,`fechaModi`) VALUES ";
    public static final String INSERT_HORAS_IA = "INSERT INTO `IA_IMPUTACIONES_HORAS` (`idImputacionProyecto`, " +
            "`fechaImputacion`, `horasImputadas`, `idCiaUsuarioAlta`, `fechaAlta`, `idCiaUsuarioModi`, `fechaModi`) VALUES";
    public static final String SEPARADOR = "','";
    public static final String FIN_SENTENCIA = "');";
    public static final String CURRENT_TIMESTAMP = "', CURRENT_TIMESTAMP )";


    public static final Locale LANGUAGE = new Locale("es", "ES");
    public static final ResourceBundle LANGUAGE_FILE = ResourceBundle.getBundle("lang/lang", LANGUAGE);

    ///////////////////////////////////// FICHAJES /////////////////////////////////////
    //Tipos de fichaje online
    public static final String CONNECT_CHECK_OUT = "fichajeConexion";
    public static final String PAUSE_CHECK_OUT = "fichajePausa";
    public static final String DISCONNECT_CHECK_OUT = "fichajeDesconexion";

    public static final String TEMPORAL = "Temporal";
    public static final String PERMANENT = "Permanente";
    public static final String ZERO_STRING = "0";
    public static final String ONE_STRING = "1";
    public static final String ACCESS_KEY = "Bar12345Bar12345";
    public static final String ACCESS_CONTROL = "AccessControll.";

    private Constants() {
    }
}
