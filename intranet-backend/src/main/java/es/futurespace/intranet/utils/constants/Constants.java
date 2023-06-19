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

    public static final Locale LANGUAGE = new Locale("es", "ES");
    public static final ResourceBundle LANGUAGE_FILE = ResourceBundle.getBundle("lang/lang", LANGUAGE);

    ////// SERVICE ////
    public static final String TEMPORAL = "Temporal";
    public static final String PERMANENT = "Permanente";
    public static final String ZERO_STRING = "0";
    public static final String ONE_STRING = "1";
    public static final String ACCESS_KEY = "Bar12345Bar12345";
    public static final String ACCESS_CONTROL = "AccessControll.";

    public static final String DOMINIO_FUTURE = "@futurespace.es";

    public static final String DOCUMENTO_CREADO = "Document Created";
    public static final String DOCUMENTO_UPDATE = "Document updated";
    public static final String DOCUMENTO_ID_NULL = "ID Document is null";
    public static final String NULL = " NULL,";

    public static final String DOCUMENTO_DELETE = "Document deleted";

    public static final String TIPO_CHEQUE = "Cheque";
    public static final String TIPO_SOLICITUD = "Solicitud";
    public static final String TIPO_CONCILIACION = "Conciliación";
    public static final String TIPO_CALENDARIO = "Calendario";
    public static final String TIPO_COMUNICACION = "Comunicación";
    public static final String TIPO_PERMISOS = "Permisos";
    public static final String TIPO_TRAETE = "Traete";
    public static final String TIPO_GIT = "Git";
    public static final String TIPO_JENKINS = "Jenkins";
    public static final String TIPO_MANTIS = "Mantis";
    public static final String TIPO_NEXUS = "Nexus";
    public static final String TIPO_SONAR = "Sonar";
    public static final String TIPO_WEKAN = "Wekan";
    public static final String TIPO_CORPORATE = "Corporate";
    public static final String TIPO_ASESORIA = "Asesoria";
    public static final String TIPO_RECURSOS = "Recursos";
    public static final String TIPO_SMAX = "SMAX";
    public static final String TIPO_RGPD = "RGPD";
    public static final String TIPO_ISO = "ISO";
    public static final String TIPO_LOGOTIPOS = "Logotipos";
    public static final String TIPO_IDENTIDAD = "Identidad";
    public static final String TIPO_OTROSR = "OtrosR";
    public static final String TIPO_PLANTILLASP = "PlantillasP";
    public static final String TIPO_FUTUREBITES = "FutureB";
    public static final String TIPO_CURSOSO = "CursosO";
    public static final String TIPO_SOLICITUDFORMACION = "SolicitudF";
    public static final String TIPO_RRHHBLOG = "RRHHBlog";
    public static final String VIDEO_CREATED = "Video created";
    public static final String VIDEO_UPDATED = "Video updated";
    public static final String VIDEO_ELIMINATED = "Video eliminated";
    public static final long TIEMPO_BLOQUEO = 60;
    public static final int CUENTA_HABILITADA = 1;
    public static final int CUENTA_DESHABILITADA = 0;
    public static final int INICIOS_FALLIDOS_PERMITIDOS = 3;
    public static final Integer PEDIDO = 6;

    public static final String CONFIRMACION = "si";
    public static final String NEGACION = "no";


    public static final String DOCUMENTS = "cmDocumentos";

    public static final String VIDEOS = "cmVideos";

    public static final String HOME = "home";

    public static final String CHEQUE = "%Cheque%";
    public static final String SOLICITUD = "%Solicitud%";
    public static final String CONCILIACION = "%Conciliación%";
    public static final String CORPORATE = "%Corporate%";
    public static final String ASESORIA = "%Asesoria%";
    public static final String RECURSOS = "%Recursos%";
    public static final String CALENDARIO = "%Calendario%";
    public static final String GIT = "%Git%";
    public static final String MANTIS = "%Mantis%";
    public static final String NEXUS = "%Nexus%";
    public static final String JENKINS = "%Jenkins%";
    public static final String SONAR = "%Sonar%";
    public static final String WEKAN = "%Wekan%";

    public static final String SMAX = "%SMAX%";

    public static final String RGPD = "%RGPD%";

    public static final String ISO = "%Normas ISO%";
    public static final String IDENTIDAD = "%Identidad%";
    public static final String LOGOTIPOS = "%Logotipos%";
    public static final String PLANTILLASP = "%Presentaciones%";
    public static final String FUTUREBITES = "%Future Bites%";
    public static final String TRAETE = "%Traete%";
    public static final String OTROSR = "%Otros Recursos%";
    public static final String CURSOSO = "%Cursos Online%";
    public static final String SOLICITUDFORMACION = "%Solicitud Formacion%";
    public static final String RRHHBLOG = "%Blog RRHH%";
    public static final String COMUNICACION = "%Comunicación%";
    public static final String PERMISOS = "%Permisos%";
    public static final String PATRON_FECHA = "LLL-yyyy";
    public static final String FICHAJES_LITERAL = "fichajes";
    public static final String CONTENIDO_LITERAL = "contenido";
    public static final String CONTENT_DISPOSITION = "Content-Disposition";
    public static final String EMPLEADOS_MANAGER ="empleadosDeManager";
    public static final String FECHA_INPUT = "fechas";
    public static final String USER_LOGGED = "FUTURE SPACE";
    public static final Integer USER_UIDCIA = 0;
    public static final Integer ESTADO_CONECTADO = 0;
    public static final Integer ESTADO_DESCONECTADO = 1;
    public static final Integer ESTADO_PRIMERO = -1;

    public static final Integer MANTENIMIENTO_FICHAJES_HORAS_TOTALES = 0;

    public static final String ESTADO_VALIDACION = "Incongruente";

    public static final String ESTADO_VALIDACION2 = "Válido";

    public static final String ESTADO_VALIDACION3 = "No Válido";

    public static final String OBJETO_OBTENIDO = "data";

    public static final String OBJETO_OBTENIDO2 = "id";

    public static final String OBJETO_OBTENIDO3 = "card";

    public static final String OBJETO_OBTENIDO4 = "idEmpleado";

    public static final String OBJETO_OBTENIDO5 = "puerta";

    public static final String CIFRADO_INSTANCE = "MD5";

    public static final String CIFRADO_BYTES = "AES";

    public static final String CIFRADO_BYTES2 = "SHA-1";


    public static final String CONTROL_LOCALIZACION = "Cuenca";

    public static final String CONTROL_LOCALIZACION2 = "Madrid";

    public static final String CONTROL_LOCALIZACION3 = "Europe/Madrid";

    public static final String CONTROL_PROCEDENCIA = "Fichaje Online";

    public static final String CONTROL_PROCEDENCIA2 = "CPD";

    public static final String CONTROL_PROCEDENCIA3 = "Almacen";
    public static final String FALLO_PROCEDENCIA5 = "<br>";
    public static final String SEND_MASS = "sendMass";
    public static final String ESTADO_SUBIDA = "Estado_Subida";
    public static final String API_URL = "/GestorArchivosOfertas";
    public static final String FILE_PATH = "filePath";

    public static final String ESTADO_FICHAJE = "Conexion";
    public static final String ESTADO_FICHAJE2 = "Desconexion";
    public static final String ESTADO_FICHAJE3 = "Pausa";
    public static final String ESTADO_FICHAJE4 = "Desconexión Forzosa";


    public static final String ESTADO_FECHA = "fechaInicio";
    public static final String ESTADO_FECHA2 = "fechaFin";
    public static final String ESTADO_FECHA3 = "calendarios";
    public static final Integer COMPLETADA = 2;
    public static final Integer VALIDADA = 3;
    public static final Integer RECHAZADA = 4;
    public static final Integer IA_PENDIENTE=1;


    public static final Integer SOLICITUD_VACACIONES_VALIDADA = 18;

    public static final String ROLE_MANAGER = "ROLE_MANAGER";

    public static final String ROLE_JEFE_PROYECTO = "ROLE_JEFE_PROYECTO";

    public static final String ROLE_VALIDADOR = "ROLE_VALIDADOR";

    public static final String MANAGER_VIEW = "Manager";

    public static final String RT_VIEW = "responsableTécnico";

    public static final String VALIDADOR_VIEW = "validador";

    public static final String CRON_INICIO_PERIODO_VALIDACION = "Aviso inicio periodo de validación";
    public static final String CRON_FINAL_PERIODO_VALIDACION = "Aviso final periodo de validación";
    public static final String CRON_AVISO_IMPUTACION = "Aviso de imputación";

    public static final String FECHA_INICIO = "fechaInicio";

    public static final String FECHA_FIN = "fechaFin";
    public static final String FORMATO_EXCEL = ".xlsx\"";
    public static final String IDS_CIA_EMPLEADO = "idsCiaEmpleado";
    public static final String NOMBRE_EMPLEADO = "nombreEmpleado";
    public static final String ESTADO = "estado";
    public static final String ERROR_STRING = "Error";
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
    public static final String LUNES = "MONDAY";
    public static final String MARTES = "TUESDAY";
    public static final String MIERCOLES = "WEDNESDAY";
    public static final String JUEVES = "THURSDAY";
    public static final String VIERNES = "FRIDAY";
    public static final String SABADO = "SATURDAY";
    public static final String DOMINGO = "SUNDAY";

    public static final String ADMINISTRACION = "administraciónRRHH";
    public static final String DIRECTOR = "director";
    public static final String RC = "responsableComercial";
    public static final String RT = "responsableTécnico";
    public static final String MANAGER = "manager";
    public static final String VALIDADOR = "validador";

    public static final Integer MODIFICADA = 5;
    public static final Integer PERDIDA = 5;

    public static final int ID_ESTADO_VALIDADO = 3;
    public static final int ID_ESTADO_COMPLETADO = 2;
    public static final Integer FUTURE_SPACE_ID_CIA = 0;
    public static final Integer FUTURE_DAY_ID = 1;
    public static final Integer PUBLIC_HOLIDAY_DAY_ID = 2;
    public static final Integer ACTIVITY_TYPE_FUTURE_DAY_ID = 13;
    public static final Integer ACTIVITY_TYPE_PUBLIC_HOLIDAY_DAY_ID = 2;

    public static final String NOMBRE_UE = "Ninguna";

    public static final int MAX_RECIPIENTS_GMAIL_LIMIT = 100;
    public static final String SENDING_EMAILS = "Enviando emails para: {}";
    public static final String ERROR_IN_ALARM = "Error en alarma: {}";
    public static final String ERROR_IN_MAIL = "Error al enviar email a: <{}>";
    public static final String EMPTY_EMAIL_COLUMN = "Columna del email vacia, posible pérdida de email. row: <{}> columnaEmail: <{}> ";

    public static final String EMPLEADO = "&lt;EMPLEADO&gt;";
    public static final String PROYECTO = "&lt;PROYECTO&gt;";
    public static final String PROYECTOS = "&lt;PROYECTOS&gt;";
    public static final String DIAS = "&lt;DIAS&gt;";
    public static final String PERIODO = "&lt;PERIODO&gt;";
    public static final String DATE_FORMAT = "dd-MM-yyyy";


    public static final String EVENTO_IA = "IA Rechazado";
    public static final String EVENTO_IA2 = "Proyecto Modificado";
    public static final String EVENTO_IA3 = "IA Modificado";

    public static final Integer ID_OFICINA_MADRID = 1;
    public static final Integer ID_OFICINA_CUENCA = 2;
    public static final Integer ID_DIA_FUTURE = 1;
    public static final String NOMBRE_JORNADA_NORMAL = "Jornada Normal";
    public static final String NOMBRE_JORNADA_INTENSIVA = "Jornada Intensiva";
    public static final String NOMBRE_JORNADA_REDUCIDA = "Jornada Reducida";

    public static final String CREATE = "create";
    public static final String UPDATE = "update";
    public static final String CONFIRM = "confirm";

    public static final String EMPLEADOS = "empleados";

    public static final String EMPLEADOS_INFO = "Employee updated";

    public static final String EMPLEADOS_INFO2 = "employee found";

    public static final String SELECTOR_RESPONSABLES_COMERCIALES = "getResponsablesComerciales";

    public static final String SELECTOR_RESPONSABLES_COMERCIALESS_TECNICOS = "getResponsablesTecnicos";

    public static final String SELECTOR_MANAGERS = "getManagers";

    public static final Integer COMPANIA_DEF = 1;

    public static final String KEY_CIFRADO_BBDD = "cuentabancaria";
    public static final int FILTER_OPTION_ALL = 4;
    public static final String CORREO_FUTURE = ".+@futurespace.(com|es)";

    public static final String OFERTAS = "Ofertas";
    public static final Integer FINALIZADA = 351;
    public static final Integer CIERRE = 7;
    public static final String BARRA = "file.separator";
    public static final String URI_OFERTA = "/ofertasProyecto";
    public static final String HEADER_OFERTA = "Crear_ofertas";
    public static final String HEADER_OFERTA2 = "Creando ofertas";
    public static final String OFERTA = "/oferta";
    public static final String BORRAR_OFERTA = "Borrado de ofertas";
    public static final String BORRAR_OFERTA2 = "Borrando ofertas";
    public static final String ACTIVAR_OFERTA = "Activado de ofertas";
    public static final String ACTIVAR_OFERTA2 = "Activando ofertas";
    public static final String BARRA1 = "20 Confeccion de la Oferta";
    public static final String BARRA2 = "21 Propuesta Tecnica-Oferta";
    public static final String BARRA3 = "25 Pedido de Cliente";


    //////////////////////////////CONTROLADORES/////////////////////////

    //////////////////////ImputacionesActividad controller//////////////////////
    public static final String ENTITY_NAME_IMPUTACIONES = "IA_IMPUTACIONES_ACTIVIDAD";

    //////////////////////Calendario controller//////////////////////
    public static final String ENTITY_NAME_CALENDARIO = "CA_CALENDARIOS";

    //////////////////////Compania controller//////////////////////
    public static final String ENTITY_NAME_COMPANIA = "ClClientes";

    //////////////////////TipoGestorDocumentacion controller//////////////////////
    public static final String TIPOGESTORDOCUMENTACION_ENTITY_NAME = "CtTiposGestorDocumentacion";

    //////////////////////Pedido controller//////////////////////
    public static final String FICHERO_GUARDADO_CORRECTAMENTE = "Fichero %s guardado correctamente";
    public static final String MINE_TYPE_OFFICE_SHEET = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    public static final String MINE_TYPEMSWORD = "application/msword";
    public static final String DOWNLOAD_FILE_NAME = "DownloadFileName";

    //////////////////////Ofertas controller//////////////////////
    public static final String FICHERO_GUARDADO_CORRECTAMENTE_OFERTAS = "Fichero %s guardado correctamente";
    public static final String MINE_TYPE_OFFICE_SHEET_OFERTAS = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    public static final String MINE_TYPEMSWORD_OFERTAS = "application/msword";
    public static final String DOWNLOAD_FILE_NAME_OFERTAS = "DownloadFileName";

    ///////////////////////PROYECTOS////////////////////////////
    public static final String DATE_FORMAT_DDMMYYYY = "dd/MM/yyyy";
    public static final String MONTH_FORMAT_MMMMYYYY = "MMMM-yyyy";
    public static final String YEAR_FORMAT = "yyyy";

    public static final String WHERE_STRING = " WHERE";
    public static final String AND_STRING = " AND";
    public static final String FECHA_INICIO_PROYECTOS = "p.fechaInicio";
    public static final String FECHA_FIN_PROYECTOS = "p.fechaFin";
    public static final String FECHA_GARANTIA = "p.fechaGarantia";
    public static final String FECHA_ARRANQUEPROYECTO = "p.fechaArranqueProyecto";

    ///////////////////////UTILS////////////////////////////
    ////////////////////Mail>SmtpMailSender/////////////////////////
    public static final String SPRING_PROFILE_PREPRODUCTIONMAIL = "INTRANET PRE -";
    public static final String SPRING_PROFILE_DES = "INTRANET DES -";
    public static final String ENV_MAIL_ASESORIA = "mail.asesoria";
    public static final String MONTAREMAIL_CID = "cid:";
    public static final String HELPER_MAILSENDER = "spring.mail.username";
    public static final String EXCEPTION_MAILSENDER = "No se ha encontrado ningún destinatario a quien mandar el correo.";
    ////////////////////Tarjetas>TarjetasUtil/////////////////////////
    public static final String SIMPLEDATEFORMAT = "yyyy-MM-dd";
    ////////////////////Vacaciones>PeticionesVacaciones/////////////////////////
    public static final String CREAREXCELVACIO = "No existen peticiones de vacaciones para la consulta seleccionada";
    public static final String TOTAL = "Total";
    public static final String PETICIONESVACACIONES_CODIGOEMPLEADO = "Codigo Empleado";
    public static final String PETICIONESVACACIONES_NOMBRE = "Nombre";
    public static final String PETICIONESVACACIONES_APELLIDOS = "Apellidos";
    public static final String PETICIONESVACACIONES_MANAGER = "Manager";
    public static final String PETICIONESVACACIONES_CODIGOPROYECTO = "Codigo Proyecto";
    public static final String PETICIONESVACACIONES_ACTIVIDAD = "Actividad";
    public static final String PETICIONESVACACIONES_VACACIONES = "Vacaciones";
    public static final String PETICIONESVACACIONES_DIASPENDIENTESPASADO = "Dias de vacaciones pendientes del año pasado";
    public static final String PETICIONESVACACIONES_DIASPENDIENTESPRESENTE = "Dias de vacaciones pendientes del año en curso";
    public static final String PETICIONESVACACIONES_DIASPENDIENTESFUTURO = "Dias de vacaciones pendientes del proximo año";
    public static final String PETICIONESVACACIONES_PETICIONES = "Peticiones ";
    public static final String PETICIONESVACACIONES_VALORES = "valores";

    ////////////////////CryptographyUtils/////////////////////////
    public static final String CRYPTOGRAPHY_PASSWORD = "intranetVue2021";
    public static final String CRYPTOGRAPHY_SALT = "ca70e17a698096cfb42047926713dd62";
    public static final String CRYPTOGRAPHY_IV = "a145525c53eafb0258999612b13d9d3e";
    public static final String CRYPTOGRAPHY_CIPHER = "AES/CBC/PKCS5Padding";
    public static final String CRYPTOGRAPHY_GENERATE_KEY = "PBKDF2WithHmacSHA1";

    ////////////////////JavaBeanTester/////////////////////////
    public static final String FALLO_TEST_PROPIEDAD = "Failed while testing property %s";
    public static final String EXCEPCION_TEST_PROPIEDAD = "An exception was thrown while testing the property %s: %s";

    ////////////////////PathCreator/////////////////////////
    public static final String ERROR_PATHCREATOR_FICHERO = "No se ha podido escribir el fichero";
    public static final String ERROR_PATHCREATOR_ESCRITURA = "\tNo se tienen permisos de escritura.";
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_10 = "10 Inicio Proyecto";
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_20 = "20 Confección de la Oferta";
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_30 = "30 Definición de Producto";
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_40 = "40 Diseño de Alto Nivel";
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_50 = "50 Diseño Detallado y Realización";
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_70 = "70 Pruebas de Sistema";
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_80 = "80 Soporte en Campo";
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_90 = "90 Fin de Proyecto";
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_FUERA = "Fuera de Fases";
    public static final String PATHCREATOR_SUB_DIRECTORY1_10 = "10 Documento no Oficial";
    public static final String PATHCREATOR_SUB_DIRECTORY1_11 = "11 Análisis de Viabilidad";
    public static final String PATHCREATOR_SUB_DIRECTORY2_20 = "20 Documento no Oficial";
    public static final String PATHCREATOR_SUB_DIRECTORY2_21 = "21 Propuesta Tecnica-Oferta";
    public static final String PATHCREATOR_SUB_DIRECTORY2_22 = "22 Informe especificado en MDGP";
    public static final String PATHCREATOR_SUB_DIRECTORY2_23 = "23 Plan de Calidad-Planificación detallada";
    public static final String PATHCREATOR_SUB_DIRECTORY2_24 = "24 Peticion de RRHH";
    public static final String PATHCREATOR_SUB_DIRECTORY2_25 = "25 PrPedidos de Cliente";
    public static final String PATHCREATOR_SUB_DIRECTORY3_30 = "30 Documento no oficial";
    public static final String PATHCREATOR_SUB_DIRECTORY3_31 = "31 Especificación de Requisitos del Producto (Proyecto de Desarrollo)";
    public static final String PATHCREATOR_SUB_DIRECTORY3_32 = "32 Informe o Plan especificado en MDGP";
    public static final String PATHCREATOR_SUB_DIRECTORY3_34 = "34 Documentación del Estudio (Proyecto de Estudio)";
    public static final String PATHCREATOR_SUB_DIRECTORY3_35 = "35 Documentación de Consultoria";
    public static final String PATHCREATOR_SUB_DIRECTORY3_36 = "36 Documentos de Análisis";
    public static final String PATHCREATOR_SUB_DIRECTORY4_40 = "40 Documentaci_n no oficial";
    public static final String PATHCREATOR_SUB_DIRECTORY4_41 = "41 Arquitectura de Sistema";
    public static final String PATHCREATOR_SUB_DIRECTORY4_43 = "43 Arquitectura de Software";
    public static final String PATHCREATOR_SUB_DIRECTORY4_45 = "45 Especifiación de los Componentes";
    public static final String PATHCREATOR_SUB_DIRECTORY4_47 = "47 Plan de Pruebas del Sistema";
    public static final String PATHCREATOR_SUB_DIRECTORY4_49 = "49 Informe o Plan especificado en MDGP";
    public static final String PATHCREATOR_SUB_DIRECTORY5_50 = "50 Documento no oficial";
    public static final String PATHCREATOR_SUB_DIRECTORY5_51 = "51 Diseño Detallado de Componentes";
    public static final String PATHCREATOR_SUB_DIRECTORY5_52 = "52 Informe o Plan especificado en MDGP";
    public static final String PATHCREATOR_SUB_DIRECTORY5_53 = "53 Informe de Pruebas Unitarias";
    public static final String PATHCREATOR_SUB_DIRECTORY5_54 = "54 Especificación de Casos de Prueba";
    public static final String PATHCREATOR_SUB_DIRECTORY5_55 = "55 Diseñoo Detallado de Componentes(continuación)";
    public static final String PATHCREATOR_SUB_DIRECTORY7_70 = "70 Documento no oficial";
    public static final String PATHCREATOR_SUB_DIRECTORY7_71 = "71 Informe de Pruebas de Sistema";
    public static final String PATHCREATOR_SUB_DIRECTORY7_72 = "72 Informe o Plan especificado en MDGP";

    public static final String PATHCREATOR_SUB_DIRECTORY8_80 = "80 Documento no oficial";
    public static final String PATHCREATOR_SUB_DIRECTORY8_82 = "82 Informe o Plan especificado en MDGP";
    public static final String PATHCREATOR_SUB_DIRECTORY8_83 = "83 Documento de Instalación";
    public static final String PATHCREATOR_SUB_DIRECTORY8_84 = "84 Documento de Operación y Mantenimiento";
    public static final String PATHCREATOR_SUB_DIRECTORY8_85 = "85 Manual de Usuario";

    public static final String PATHCREATOR_SUB_DIRECTORY9_90 = "90 Documento no oficial";
    public static final String PATHCREATOR_SUB_DIRECTORY9_91 = "91 Histórico del Proyecto";

    public static final String PATHCREATOR_SUB_DIRECTORY10_95 = "95 Documentos no pertenecientes a fases de proyecto";
    public static final String PATHCREATOR_SUB_DIRECTORY10_96 = "96 Actas de reuniones con cliente (de cualquier fase de proyecto)";

    ////////////////////Rentabilidad/////////////////////////
    public static final String CONTENT_DISPOSITION2 = "CONTENT_DISPOSITION";
    public static final String PRO_NAMES = "proNames";

    ///////////////////Solicitudes/////////////////////////
    public static final String SOLICITUD_SOBREESFUERZO = "solicitudSobreesfuerzo";
    public static final String MOSTRANDOARTICULOS = "Mostrando artículo: \t{}";
    public static final String NOPAGINATION = "Reading posts without pagination";
    public static final String PAGINATION = "Reading posts with pagination";

    ///////////////////VacacionesServiceImpl/////////////////////////
    public static final String PROYECTOS_VACACIONES = "proyectos";
    public static final String MAIL_OPTION_SAVE = "save";
    public static final String MAIL_OPTION_CANCEL = "cancel";
    public static final String MAIL_OPTION_VALIDATED = "validated";
    public static final String MAIL_OPTION_REJECTED = "rejected";
    public static final String DISFRUTADA = "Disfrutada";
    public static final String CANCELADA_POR_FS = "Cancelada por FUTURE SPACE";
    public static final String COMENTARIO_NULL = "null";

    ///////////////////GenericServiceImpl/////////////////////////
    public static final String GET = "get";
    public static final String SET = "set";
    public static final String PROJECT_DELETE_PEDIDO_HEADER = "Error durante el guardado, No ha sido posible guardar el pedido";

    public static final Integer ESTADO_IA_MODIFICADA = 5;

    /////////////////////////////TOKEN///////////////////////////////

    /**
     * The constant Clave del refresh token.
     */
    public static final String REFRESH_TOKEN = "refreshtoken";

    // VACACIONES

    /**
     * The constant NOMBRE_DIA_FUTURE.
     */
    public static final String NOMBRE_DIA_FUTURE = "Dia Future";

    /**
     * The constant NOMBRE_DIA_FESTIVO.
     */
    public static final String NOMBRE_DIA_FESTIVO = "Dia Festivo";

    /**
     * The constant NOMBRE_DIA_CADUCIDAD.
     */
    public static final String NOMBRE_DIA_CADUCIDAD = "Caducidad";

    /**
     * The constant ENTITY_NAME_SOLICITUDES.
     */
    public static final String ENTITY_NAME_SOLICITUDES = "VC_SOLICITUDES_VACACIONES";

    /**
     * The constant ENTITY_NAME_VALIDACIONES.
     */
    public static final String ENTITY_NAME_VALIDACIONES = "VC_VALIDACIONES";

}

