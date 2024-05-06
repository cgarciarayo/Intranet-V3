package es.futurespace.intranet.utils.constants;

public class FichajesConstants {

    private FichajesConstants(){}

    //Formatos para los log.info que se utilizan para registrar que se estan enviando notificaciones a los empleados por
    //tener un fichaje de conexión/entrada durante mucho tiempo (FichajesCron.java)
    public static final String CUT_OF_NOTIFICATION_OFFICE_SIGN = """
            [{}] - Employee with code {} has an office sign in \
            with date and time [{}]. As it has a duration longer than the sign in end threshold, a new register of \
            type disconnect is inserted an a notification is send to him and his manager\
            """;
    public static final String CUT_OF_NOTIFICATION_ONLINE_SIGN = """
            [{}] - Employee with code {} has an online sign in \
            with date and time [{}]. As it has a duration longer than the sign in end threshold, a new register of \
            type disconnect is inserted an a notification is send to him and his manager\
            """;
    public static final String OVERTIME_NOTIFICATION_OFFICE_SIGN = """
            [{}] - Employee with code {} has an office \
            sign in with date and time [{}]. As it has a duration longer than the notification threshold, a \
            notification is send to him\
            """;
    public static final String OVERTIME_NOTIFICATION_ONLINE_SIGN = """
            [{}] - Employee with code {} has an online \
            sign in with date and time [{}]. As it has a duration longer than the notification threshold, a \
            notification is send to him\
            """;
    public static final String OVERTIME_NOTIFICATION_OFFICE_SIGN_RESEND = """
            [{}] - Employee with code {} has an office\
             sign in with date and time [{}]. As it has a duration longer than the notification threshold and the \
            notification period has passed, another notification is sent to him\
            """;
    public static final String OVERTIME_NOTIFICATION_ONLINE_SIGN_RESEND = """
            [{}] - Employee with code {} has an online\
             sign in with date and time [{}]. As it has a duration longer than the notification threshold and the \
            notification period has passed, another notification is sent to him\
            """;

    public static final String ESTADO_FICHAJE_CONEXION = "Conexion";
    public static final String ESTADO_FICHAJE_DESCONEXION = "Desconexion";
    public static final String ESTADO_FICHAJE_PAUSA = "Pausa";
    public static final String ESTADO_FICHAJE_DESCONEXION_FORZADA = "Desconexión Forzosa";
    public static final Integer ESTADO_CONECTADO = 0;
    public static final Integer ESTADO_DESCONECTADO = 1;
    public static final Integer ESTADO_PRIMERO = -1;
    public static final Integer MANTENIMIENTO_FICHAJES_CALCULO_HORAS_TOTALES = 0;
    public static final Integer MANTENIMIENTO_FICHAJES_ULTIMO_VOLCADO = 1;
    public static final Integer MANTENIMIENTO_FICHAJES_ULTIMA_COMPROBACION_FICHAJES = 2;

    //Estados fichajes Horas Totales
    public static final Integer ESTADO_FICHAJE_INCONGRUENTE = 3;
    public static final Integer ESTADO_FICHAJE_VALIDO = 1;
    public static final Integer ESTADO_FICHAJE_NOVALIDO = 2;


    public static final String FICHAJES_LITERAL = "fichajes";
    public static final String FECHA_INPUT = "fechas";
    public static final String PATRON_FECHA = "LLL-yyyy";
    public static final int DESCONECTADO = 1;
    public static final int DESC_FORZOSA = 3;
    public static final int FICHAJE_ONLINE = 0;

}

