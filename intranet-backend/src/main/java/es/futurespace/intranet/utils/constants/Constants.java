package es.futurespace.intranet.utils.constants;

import lombok.NoArgsConstructor;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Constantes de la aplicación.
 */
@NoArgsConstructor
public final class Constants {

    // Spring profile for development and production, see http://jhipster.github.io/profiles/
    public static final String SPRING_PROFILE_DEVELOPMENT = "dev";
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
    public static final String APPEND = "'";
    public static final String APPEND2 = ",'";
    public static final String APPEND3 = "',";
    public static final String P_C = ";";

    public static final String DOCUMENTO_DELETE = "Document deleted";

    public static final String TIPO_DOCUMENTO = "Cheque";
    public static final String TIPO_DOCUMENTO2 = "Solicitud";
    public static final String TIPO_DOCUMENTO3 = "Conciliación";
    public static final String TIPO_DOCUMENTO4 = "Calendario";
    public static final String TIPO_DOCUMENTO5 = "Comunicación";
    public static final String TIPO_DOCUMENTO6 = "Permisos";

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

    public static final String CALENDARIO = "%Calendario%";

    public static final String COMUNICACION = "%Comunicación%";

    public static final String PERMISOS = "%Permisos%";

    public static final String PATRON_FECHA = "LLL-yyyy";

    public static final String FICHAJES_LITERAL = "fichajes";

    public static final String CONTENIDO_LITERAL = "contenido";

    public static final String CONTENT_DISPOSITION = "Content-Disposition";
    public static final String CONSULTA_PL = "consultaPL";
    public static final String CONSULTA_VACACIONES_RT = "consultaVacacionesRT";
    public static final String CONSULTA_VACACIONES_MAN = "consultasVacacionesManager";
    public static final String CONSULTA_MANAGER = "consultaManager";
    public static final String SOLIC_SOBREESFUERZO = "solicitudSobreesfurzo";
    public static final String CONSULTA_VALIDADOR = "consultaValidador";
    public static final String CONSULTA_RC ="consultaRC";
    public static final String EMPLEADOS_MANAGER ="empleadosDeManager";

    public static final String FECHA_INPUT = "fechas";

    public static final String USER_LOGGED = "FUTURE SPACE";

    public static final Integer USER_UIDCIA = 0;

    public static final Integer ESTADO_CONECTADO = 0;
    public static final Integer ESTADO_DESCONECTADO = 1;
    public static final Integer ESTADO_PRIMERO = -1;

    public static final Integer MANTENIMIENTO_FICHAJES_HORAS_TOTALES = 0;

    public static final Integer MANTENIMIENTO_FICHAJES_VOLCADO_FICHAJES = 1;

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
    public static final String CONTROL_PROCEDENCIA4 = "Oficina Madrid";

    public static final String CONTROL_ACCESO = "AccessControll.madrid";
    public static final String CONTROL_ACCESO2 = "AccessControll.CPD";
    public static final String CONTROL_ACCESO3 = "AccessControll.Almacen";
    public static final String FALLO_PROCEDENCIA = "<br/>-Madrid";
    public static final String FALLO_PROCEDENCIA2 = "<br/>-Cuenca";
    public static final String FALLO_PROCEDENCIA3 = "<br/>-CPD";
    public static final String FALLO_PROCEDENCIA4 = "<br/>-Almacén";
    public static final String FALLO_PROCEDENCIA5 = "<br>";
    public static final String SEND_MASS = "sendMass";
    public static final String REPLACE_PROYECTO = "&lt;PROYECTO&gt;";
    public static final String REPLACE_EMPLEADO = "&lt;EMPLEADO&gt;";
    public static final String REPLACE_PERIODO = "&lt;PERIODO&gt;";
    public static final String ESTADO_SUBIDA = "Estado_Subida";
    public static final String API_URL ="/GestorArchivosOfertas";
    public static final String FILE_PATH="filePath";
    public static final String ESTADO_FICHAJE = "Conexion";

    public static final String ESTADO_FICHAJE2 = "Desconexion";

    public static final String ESTADO_FICHAJE3 = "Pausa";

    public static final String ESTADO_FECHA = "fechaInicio";

    public static final String ESTADO_FECHA2 = "fechaFin";

    public static final String ESTADO_FECHA3 = "calendarios";

    public static final String NOMBRE_DIA_FUTURE = "Dia Future";
    public static final String NOMBRE_DIA_FESTIVO = "Dia Festivo";
    public static final Integer ESTADO_PENDIENTE=1;
    public static final Integer COMPLETADA = 2;
    public static final Integer VALIDADA = 3;
    public static final Integer RECHAZADA = 4;

    public static final Integer SOLICITUD_VACACIONES_VALIDADA = 18;

    public static final String ROLE_EMPLEADO = "ROLE_MANAGER";

    public static final String ROLE_EMPLEADO2 = "ROLE_JEFE_PROYECTO";

    public static final String ROLE_EMPLEADO3 = "ROLE_VALIDADOR";

    public static final String ESTADO_EMPLEADO = "Manager";

    public static final String ESTADO_EMPLEADO2 = "responsableTécnico";

    public static final String ESTADO_EMPLEADO3 = "validador";

    public static final String CRON_INICIO_PERIODO_VALIDACION = "Aviso inicio periodo de validación";

    public static final String FECHA_INICIO = "fechaInicio";

    public static final String FECHA_FIN = "fechaFin";
    public static final String FORMATO_EXCEL = ".xlsx\"";
    public static final String IDS_CIA_EMPLEADO = "idsCiaEmpleado";
    public static final String NOMBRE_EMPLEADO = "nombreEmpleado";
    public static final String ESTADO = "estado";
    public static final String ERROR_STRING= "Error";
    public static final String OK_STRING="OK";
    public static final String OK_RUTA="ruta";
    public static final String ACTIVIDAD = "conActividad";
    public static final String MANAGER_NAMES = "managerNames";
    public static final String RT_NAMES = "rTNames";
    public static final String LISTA_RTS = "listaRts";
    public static final String LISTA_MANAGERS = "listaManagers";
    public static final String PENDIENTE = "Pendiente";
    public static final String VALIDADA2 = "Validada";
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
    public static final String MANAGER = "mánager";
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

    public static final String FICHERO_MIGRACION = "fichero.migracion";

    public static final String ESTADO_IA = "C";
    public static final String ESTADO_IA2 = "V";
    public static final String ESTADO_IA3 = "P";
    public static final String ESTADO_IA4 = "R";
    public static final String ESTADO_IA5 = "M";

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

    public static final String SELECTOR_RESPONSABLE = "getResponsablesComerciales";

    public static final String SELECTOR_RESPONSABLE2 = "getResponsablesTecnicos";

    public static final String SELECTOR_RESPONSABLE3 = "getManagers";

    public static final Integer COMPANIA_DEF = 1;

    public static final String KEY_CIFRADO_BBDD = "cuentabancaria";

    public static final int FILTER_OPTION_RESP_TECNICO = 1;
    public static final int FILTER_OPTION_RESP_COMERCIAL = 2;
    public static final int FILTER_OPTION_EU = 3;
    public static final int FILTER_OPTION_ALL = 4;
    public static final String CORREO_FUTURE = ".+@futurespace.(com|es)";

    public static final String OFERTAS = "Ofertas";
    public static final Integer FINALIZADA= 351;
    public static final Integer CIERRE = 7;
    public  static final String BARRA = "file.separator";
    public  static final String URI_OFERTA = "/ofertasProyecto";
    public  static final String HEADER_OFERTA = "Crear_ofertas";
    public  static final String HEADER_OFERTA2 = "Creando ofertas";
    public  static final String OFERTA="/oferta";
    public  static final String BORRAR_OFERTA="Borrado de ofertas";
    public  static final String BORRAR_OFERTA2="Borrando ofertas";
    public  static final String UPDATE_OFERTA="PrOfertas actualizadas";
    public  static final String BARRA1="20 Confeccion de la Oferta";
    public  static final String BARRA2="21 Propuesta Tecnica-Oferta";
    public  static final String BARRA3="25 Pedido de Cliente";


    //////////////////////////////CONTROLADORES/////////////////////////

    //////////////////////Comunicacion controller//////////////////////
    public static final String DOCUMENTS_COM = "CmDocumentos";
    public static final String VIDEOS_COM = "CmVideos";
    //////////////////////ImputacionesActividad controller//////////////////////
    public static final String ENTITY_NAME_IMPUTACIONES = "IA_IMPUTACIONES_ACTIVIDAD";
    //////////////////////Alarma controller//////////////////////
    public static final String ALARMA_CONTROLLER_ENTITY_NAME = "Alarma Controller";
    //////////////////////Calendario controller//////////////////////
    public static final String ENTITY_NAME_CALENDARIO = "CA_CALENDARIOS";
    public static final String ENTITY_NAME_TIPOS_JORNADAS = "CA_TIPOS_JORNADAS";
    public static final String ENTITY_NAME_CALENDARIO_VACACIONES = "CA_CALENDARIOS_VACACIONES";
    //////////////////////Clientes controller//////////////////////
    public static final String ENTITY_NAME_CLIENTES = "ClClientes";
    //////////////////////Compania controller//////////////////////
    public static final String ENTITY_NAME_COMPANIA = "ClClientes";
    //////////////////////Empleados controller//////////////////////
    public static final String EMPLOYEES = "EmEmpleados";
    //////////////////////EstadosOferta controller//////////////////////
    public static final String ENTITY_NAME_ESTADOSOFERTA = "CtEstadosOferta";
    //////////////////////ProbabilidadesVenta controller//////////////////////
    public static final String PROBABILIDAD_VENTAS_CONTROLLER_ENTITY_NAME = "Probabilidades Venta Controller";
    //////////////////////Sectores controller//////////////////////
    public static final String SECTORES_CONTROLLER_ENTITY = "sectores";
    public static final String CTSECTORES_CONTROLLER_ENTITY = "CtSectores";
    //////////////////////TipoCliente controller//////////////////////
    public static final String TIPOCLIENTE_ENTITY_NAME = "CtTiposCliente";

    //////////////////////TipoDesarrollo controller//////////////////////
    public static final String TIPODESARROLLO_ENTITY_NAME = "CtTiposDesarrollo";
    //////////////////////TipoGestorDocumentacion controller//////////////////////
    public static final String TIPOGESTORDOCUMENTACION_ENTITY_NAME = "CtTiposGestorDocumentacion";
    public static final String STRING_DEFAULT_DEBUG = "";
    //////////////////////TiposActividad controller//////////////////////
    public static final String CTTIPOSACTIVIDAD_ENTITY_NAME = "CtTiposActividad";
    public static final String TIPOSACTIVIDAD_ENTITY_NAME = "tipoActividad";
    //////////////////////TiposProyecto controller//////////////////////
    public static final String TIPOPROYECTOCONTROLLER_ENTITY_NAME = "Tipo Proyecto Controller";
    //////////////////////Ubicaciones controller//////////////////////
    public static final String ENTITY_NAME_COUNTRY = "CtPaises";
    public static final String ENTITY_NAME_PROVINCE = "CtPaises";

    //////////////////////Valores controller//////////////////////
    public static final String VALORES_ENTITY_NAME = "CtValores";
    //////////////////////Pedido controller//////////////////////
    public static final String FICHERO_GUARDADO_CORRECTAMENTE = "Fichero %s guardado correctamente";
    public static final String MINE_TYPE_OFFICE_SHEET = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    public static final String MINE_TYPEMSWORD = "application/msword";
    public static final String DOWNLOAD_FILE_NAME = "DownloadFileName";
    //////////////////////Proyectos controller//////////////////////
    public static final String PROYECTOS_ENTITY_NAME = "PrProyectos";
    //////////////////////Ofertas controller//////////////////////
    public static final String FICHERO_GUARDADO_CORRECTAMENTE_OFERTAS = "Fichero %s guardado correctamente";
    public static final String MINE_TYPE_OFFICE_SHEET_OFERTAS = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    public static final String MINE_TYPEMSWORD_OFERTAS = "application/msword";
    public static final String DOWNLOAD_FILE_NAME_OFERTAS = "DownloadFileName";
    //////////////////////Solicitudes controller//////////////////////
    public static final String ADMINISTRACION_CONTROLLER = "administraciónRRHH";
    public static final String MANAGER_CONTROLLER = "mánager";
    //////////////////////Vacaciones controller//////////////////////
    public static final String ENTITY_NAME_SOLICITUDES_VACACIONES = "VC_SOLICITUDES_VACACIONES";
    public static final String ENTITY_NAME_VALIDACIONES_VACACIONES = "VC_VALIDACIONES";
    public static final String NOMBRE_DIA_FUTURE_VACACIONES = "Dia Future";
    public static final String NOMBRE_DIA_FESTIVO_VACACIONES = "Dia Festivo";
    public static final String NOMBRE_DIA_CADUCIDAD_VACACIONES = "Caducidad";

    ///////////////////////PROYECTOS////////////////////////////
    public static final String FORMAT_STRING = "dd/MM/yyyy";
    public static final String WHERE_STRING = " WHERE";
    public static final String AND_STRING = " AND";
    public static final String FECHA_INICIO_PROYECTOS = "p.fechaInicio";
    public static final String FECHA_FIN_PROYECTOS = "p.fechaFin";
    public static final String FECHA_GARANTIA = "p.fechaGarantia";
    public static final String FECHA_KICKOFF = "p.fechaKickOff";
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
    public static final String PETICIONESVACACIONES_PETICIONES ="Peticiones ";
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
    public static final String PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_90 =  "90 Fin de Proyecto";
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

    ////////////////////SecurityUtils/////////////////////////
    public static final String SECURITYUTILS_SECRET = "secretBackTemplate";
    public static final String SECURITYUTILS_TOKEN_PREFIX = "Bearer";
    public static final String SECURITYUTILS_HEADER_STRING = "Authorization";

    ////////////////////Rentabilidad/////////////////////////
    public static final String CONTENT_DISPOSITION2 = "CONTENT_DISPOSITION";
    public static final String PRO_NAMES = "proNames";

    public static final String INGRESOSMENOSGASTOS = "[ingresosMenosGastos] Ingresos del hijo: [{}] son: [{}]";
    public static final String INGRESOSGASTOSFINALES = "[ingresosMenosGastos]" + "Gastos finales del hijo: [{}] son: [{}]";
    public static final String RENTABILIDADPADRE = "[rentabilidadPadre] Inicio Calculo Rentabilidad Final: [{}]";
    public static final String OFERTAPADREHIJO = "[rentabilidadPadre] Oferta del padre: [{}] Oferta hijos: [{}]";
    public static final String HIJOIGUALPADRE = "[rentabilidadPadre] Oferta hijos == oferta Padre: [{}]";
    public static final String INGRESOSMENOSGASTOSHIJO = "[rentabilidadPadre]" + "Ingresos-gastos del hijo: [{}] es: [{}]";
    public static final String RENTABILIDADPADRE2 = "[rentabilidadPadre] Rentabilidad del padre: [{}]";
    public static final String RENTABILIDADFIN = "Fin Calculo Rentabilidad Final: [{}]";
    public static final String DELETEEJECUTION = "[{}] - deleteEjectuion";

    ///////////////////Solicitudes/////////////////////////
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
    public static final String FECHA_BAJA = "fechaBaja";
    public static final String GET = "get";
    public static final String SET = "set";
}

