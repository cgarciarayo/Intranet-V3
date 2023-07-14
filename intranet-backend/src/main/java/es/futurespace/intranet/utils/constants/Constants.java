package es.futurespace.intranet.utils.constants;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Constantes de la aplicación.
 */
public final class Constants {

    private Constants() {}

    // Spring profile for development and production, see http://jhipster.github.io/profiles/
    public static final String SPRING_PROFILE_DEVELOPMENT = "dev";
    public static final String SPRING_PROFILE_PREPRODUCTION = "pre";
    public static final String SPRING_PROFILE_PRODUCTION = "pro";
    public static final String SPRING_PROFILE_NO_AUTH = "no-auth";
    public static final String SPRING_PROFILE_NO_LDAP = "no-ldap";

    //Representación del formato para obtener un string de un ZonedDateTime
    public static final String DATE_TIME_FORMAT_EMAIL_FICHAJES = "dd/MM/uu HH:mm";

    public static final String DATE_FORMAT_DDMMYYYY = "dd/MM/yyyy";
    public static final String MONTH_FORMAT_MMMMYYYY = "MMMM-yyyy";
    public static final String YEAR_FORMAT = "yyyy";

    //Fechas
    public static final String ESTADO_FECHA = "fechaInicio";
    public static final String ESTADO_FECHA2 = "fechaFin";
    public static final String ESTADO_FECHA3 = "calendarios";
    public static final String NOMBRE_DIA_FUTURE = "Dia Future";
    public static final String NOMBRE_DIA_FESTIVO = "Dia Festivo";

    //Lenguaje archivos
    public static final Locale LANGUAGE = new Locale("es", "ES");
    public static final ResourceBundle LANGUAGE_FILE = ResourceBundle.getBundle("lang/lang", LANGUAGE);

    //Documentos
    public static final String FORMATO_EXCEL = ".xlsx\"";
    public static final String DOCUMENTS = "cmDocumentos";
    public static final String TIPOGESTORDOCUMENTACION_ENTITY_NAME = "CtTiposGestorDocumentacion";

    //Log
    public static final String USER_LOGGED = "FUTURE SPACE";
    public static final Integer USER_UIDCIA = 0;

    //Contenido
    public static final String CONTENIDO_LITERAL = "contenido";
    public static final String CONTENT_DISPOSITION = "Content-Disposition";

    //Cifrado
    public static final String CIFRADO_BYTES = "AES";
    public static final String CIFRADO_BYTES2 = "SHA-1";

    //Localización
    public static final String CONTROL_LOCALIZACION = "Cuenca";
    public static final String CONTROL_LOCALIZACION2 = "Madrid";
    public static final String CONTROL_LOCALIZACION3 = "Europe/Madrid";
    public static final String CONTROL_PROCEDENCIA = "Fichaje Online";
    public static final String CONTROL_PROCEDENCIA2 = "CPD";
    public static final String CONTROL_PROCEDENCIA3 = "Almacen";
    public static final String FALLO_PROCEDENCIA5 = "<br>";
    public static final int ID_OFICINA_0 = 0;

    //Estados
    public static final String ESTADO = "estado";
    public static final String OK_STRING = "OK";
    public static final String ACTIVIDAD = "conActividad";
    public static final String MANAGER_NAMES = "managerNames";
    public static final String RT_NAMES = "rTNames";
    public static final String LISTA_RTS = "listaRts";
    public static final String LISTA_MANAGERS = "listaManagers";
    public static final String PENDIENTE_STR = "Pendiente";
    public static final String COMPLETADA_STR = "Completada";
    public static final String RECHAZADA_STR = "Rechazada";
    public static final String MODIFICADA_STR = "Modificada";
    public static final String VALIDADA_STR = "Validada";

    //Dias
    public static final String LUNES = "MONDAY";
    public static final String MARTES = "TUESDAY";
    public static final String MIERCOLES = "WEDNESDAY";
    public static final String JUEVES = "THURSDAY";
    public static final String VIERNES = "FRIDAY";
    public static final String SABADO = "SATURDAY";
    public static final String DOMINGO = "SUNDAY";

    //Roles
    public static final String ADMINISTRACION = "administraciónRRHH";
    public static final String DIRECTOR = "director";
    public static final String RC = "responsableComercial";
    public static final String RT = "responsableTécnico";
    public static final String MANAGER = "manager";
    public static final String VALIDADOR = "validador";

    //Empleado
    public static final String EMPLEADOS = "empleados";

    //Compañia
    public static final Integer COMPANIA_DEF = 1;
    public static final String ENTITY_NAME_COMPANIA = "ClClientes";

    //Cuenta bancaria
    public static final String KEY_CIFRADO_BBDD = "cuentabancaria";

    //Correo future
    public static final String CORREO_FUTURE = ".+@futurespace.(com|es)";

    //Ofertas y pedidos
    public static final String OFERTAS = "Ofertas";
    public static final String BARRA1 = "20 Confeccion de la Oferta";
    public static final String BARRA2 = "21 Propuesta Tecnica-Oferta";
    public static final String BARRA3 = "25 Pedido de Cliente";
    public static final String MINE_TYPE_OFFICE_SHEET_OFERTAS = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    public static final String MINE_TYPEMSWORD_OFERTAS = "application/msword";
    public static final String DOWNLOAD_FILE_NAME_OFERTAS = "DownloadFileName";

    //Tarjetas
    public static final String SIMPLEDATEFORMAT = "yyyy-MM-dd";

    ////////////////////CryptographyUtils/////////////////////////
    public static final String CRYPTOGRAPHY_PASSWORD = "intranetVue2021";
    public static final String CRYPTOGRAPHY_SALT = "ca70e17a698096cfb42047926713dd62";
    public static final String CRYPTOGRAPHY_IV = "a145525c53eafb0258999612b13d9d3e";
    public static final String CRYPTOGRAPHY_CIPHER = "AES/CBC/PKCS5Padding";
    public static final String CRYPTOGRAPHY_GENERATE_KEY = "PBKDF2WithHmacSHA1";

    ////////////////////JavaBeanTester/////////////////////////
    public static final String FALLO_TEST_PROPIEDAD = "Failed while testing property %s";
    public static final String EXCEPCION_TEST_PROPIEDAD = "An exception was thrown while testing the property %s: %s";

    ///////////////////Solicitudes/////////////////////////
    public static final String SOLICITUD_SOBREESFUERZO = "solicitudSobreesfuerzo";
    public static final String MOSTRANDOARTICULOS = "Mostrando artículo: \t{}";
    public static final String NOPAGINATION = "Reading posts without pagination";
    public static final String PAGINATION = "Reading posts with pagination";

    /////////////////////////////TOKEN///////////////////////////////
    /**
     * The constant Clave del refresh token.
     */
    public static final String REFRESH_TOKEN = "refreshtoken";

}

