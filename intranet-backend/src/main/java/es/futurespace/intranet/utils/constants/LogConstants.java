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


    //ComunicacionService

    public static final String LOG_VALIDATION_VIDEO = "[{}] Validating video [{}]";
    public static final String LOG_VALIDATION_DOCUMENT = "[{}] Validating document [{}]";
    public static final String LOG_NULL_DESCRIPCION = "[{}] descripcion is null. Throwing {}";
    public static final String LOG_NULL_ID = "[{}] idOficina is null. Throwing {}";
    public static final String LOG_NULL_FECHA = "[{}] fechaPublicacion is null. Throwing {}";
    public static final String LOG_NULL_NOMBRE = "[{}] nombre is null. Throwing {}";
    public static final String LOG_NULL_URL = "[{}] url is null. Throwing {}";
    public static final String LOG_ERROR_GET_LIST = "[{}] Error getting list of documents for {}";

    //
    public static final String LOG_HORAS_TOTAL = "[{}] Inicio cálculo de horas totales";

    public static final String LOG_CONTROL_ACCESS = "[{}] The access control module {} has not completed the operation correctly. Error {}";
    public static final String LOG_EXTERNAL_CARD = "[{}] createExternalCard";
    public static final String LOG_EMPLOYEE_CARD = "[{}] createTemporaryEmployeeCard";
    public static final String LOG_CARD_BAJA = "[{}] Tarjeta con id[{}] dada de baja. Usuario_modificacion=[{}], fechaBaja=[{}]";
    public static final String LOG_CARD_REGISTRADA = "[{}] Tarjeta permanente con id[{}] para el usuario con código [{}] se ha registrado";
    public static final String LOG_CARD_REMOVE = "[{}] Card removed successfully";
    public static final String LOG_CARD_NOT_NULL = "[{}] El campo tarjeta  no puede ser null. Lanzando {}";
    public static final String LOG_EXTERNAL_UDER_EXIST = "[{}] Usuario Externo con tarjeta {} ya existe. Lanzando {}";
    public static final String LOG_SERVER_NOT_DELETE = "[{}] The server could not delete the user's card, status code : {}";
    public static final String LOG_CARD_FAILED_DELETE = "[{}] Failure to connect to the server to delete the card";
    public static final String LOG_COMMUNICATION = "[{}] The status code of the communication has been the : {}";
    public static final String LOG_OBTAINED = "[{}] Logs successfully obtained";
    public static final String LOG_SERVER_NOT_DATA = "[{}] The server could not get log data, status code : {}";
    public static final String LOG_FAILED = "[{}] Failure complete the operation";
    public static final String LOG_EMPLOYEE_DISCHARGED= "[{}] The employee with code {} has been discharged and has an active card.";

    public static final String LOG_CARD_USER =  "[{}] The employee with code {} has been discharged and has an active card.";

    public static final String LOG_NOT_ADMIN_ROLE = "[{}] - User has not admin role";
    public static final String LOG_NOT_RT_ROLE = "[{}] - User has not rt role or admin role";
    public static final String LOG_NOT_ADMIN_MAN_ROLE = "[{}] - User has not manager role or admin role";
    public static final String LOG_NOT_VALIDATOR_ROLE = "[{}] - User has not validator role or admin role";
    public static final String LOG_SET_MESSAGE = "[{}] CRON - setMessageToManagersOfFirstDayValidation";
    public static final String LOG_NOT_RC_ROLE = "[{}] - User has not RC role";
    public static final String LOG_NOT_PL_ROLE ="[{}] - User has not PL role or validator role or admin role";
    public static final String LOG_WITHOUT_MANAGER_OR_ADMIN_ROLE = "[{}] - User has not manager role or admin role ";

    //ImputacionActividadServiceImp
    public static final String LOG_MIGRATION ="[{}] - Started migration of ias from V2";
    public static final String LOG_NOT_MIGRATION ="[{}] - Imputed period can not be migrated. Employee {}, date {} - {}";
    public static final String LOG_NOT_MIGRATION2 ="[{}] - Imputed project can not be migrated. Employee {}, date {} - {}, project {}";
    public static final String LOG_NOT_MIGRATION3 ="[{}] - Imputed hours can not be migrated. Employee {}, date {}, project {}, activity {} ";

    public static final String LOG_PERIODS_MS ="[{}] - Period {} - {} ms";

    public static final String LOG_IA_PERIODS ="[{}] - {} Regiters of ia periods";
    public static final String LOG_START_ID ="[{}] - Started IA {} of {}";
    public static final String LOG_ELAPSED_TIME ="[{}] - Total elapsed time - {} ms";
    public static final String LOG_IMP_PROJECT="[{}] - {} imputed projects";
    public static final String LOG_IMP_HOURS="[{}] - {} imputed hours";

    //AlarmaPeriodicaManager

    public static final String LOG_ALARMA_PERIODICA = "[{}] Lista de alarmas periodicas activas encendidas con size: {}" ;
    public static final String LOG_NOT_ALARMA = "[{}] No hay alarmas activas";

    //AlarmaServiceImp
    public static final String LOG_ALARMA_NULOS = "[{}] Alarma tiene campos nulos, lanzando {}";
    public static final String LOG_ALARMA_FINICIO = "[{}] Alarma tiene la fechaInicio {} que es anterior a la actual, lanzando {}";
    public static final String LOG_ALARMA_NOMBRE = "[{}] Alarma con nombre {} ya existe, lanzando {}";
    public static final String LOG_ALARMA_ID = "[{}] alarma con id {} creada";
    public static final String LOG_ALARMA_NOT_ID = "[{}] Alarma con id {} no existe, lanzando {}";
    public static final String LOG_ALARMA_LIST_TAM = "[{}] Lista de todas las alarmas con tamano {}";
    public static final String LOG_ALARMA_LIST_SIZE = "[{}] Lista de alarmas con size {}";
    public static final String LOG_ALARMA_LIST_UPDATED = "[{}] alarmasListEventosUpdatedProject size {}";
    public static final String LOG_ALARMA_LIST_MODIFIED = "[{}] alarmasListEventosModifiedIA size {}";
    public static final String LOG_ALARMA_SEARCH_HILOS= "[{}] Buscando hilos por la alarma {} ...";
    public static final String LOG_ALARMA_INT_HILOS = "[{}] Interrumpiendo el hilo {} ...";

    //CalendarioServiceImp
    public static final String LOG_CALENDAR_ID_YEAR = "[{}] Getting calendar of the office with id {} for the year {}";
    public static final String LOG_WORKDAY_ID_YEAR = "[{}] Getting workday types of the office with id {} for the year {}";
    public static final String LOG_VACATION_ID_YEAR = "[{}] Getting vacation data of the office with id {} for the year {}";
    public static final String LOG_SAVE_WORKDAY = "[{}] Saving workday type: {}";
    public static final String LOG_WORKDAY_SUCCESS = "[{}] Workday type saved successfully. Returning {}";
    public static final String LOG_WORKDAY_SUCCESS2 = "[{}] Workday type saved successfully";

    public static final String LOG_UPDATE_WORKDAY = "[{}] Updating workday type: {}";
    public static final String LOG_VACATION_NULL = "[{}] Vacation data is null or has non nullable params null. Throwing {}";
    public static final String LOG_SAVE_VACATION = "[{}] Saving vacation data: {}";
    public static final String LOG_UPDATE_VACATION = "[{}] Updating vacation data. Old: {}, New: {}";
    public static final String LOG_VACATION_SUCCESS = "[{}] Vacation data updated successfully";
    public static final String LOG_NO_VACATION = "[{}] No vacation data to update from {}";
    public static final String LOG_SAVE_CALENDAR = "[{}] Saving/Updating {} calendar events: {}";
    public static final String LOG_UPDATE_CALENDAR = "[{}] Updating calendar. Old:{}, New:{}";
    public static final String LOG_DELETE_CALENDAR = "[{}] Deleting calendar event: {}";
    public static final String LOG_CALENDAR_EMPLOYEE = "[{}] Getting calendars of the employee with id {} for the dates {}";
    public static final String LOG_WORKDAYS = "[{}] Getting workdays between {} and {}";
    public static final String LOG_WORKDAYS2 = "[{}] Obtained {} workdays between {} and {}";
    public static final String LOG_FUTURE_DAYS = "[{}] Getting Future days of the office with id {} between {} and {}";
    public static final String LOG_FUTURE_DAYS2 = "[{}] Obtained {} Future days between {} and {}";
    public static final String LOG_FESTIVE_DAY = "[{}] Obtained {} Festive or future days between {} and {}";
    public static final String LOG_CALENDAR_NULL = "[{}] Calendar item is null or has non nullable params null. Throwing {}";
    public static final String LOG_WORKDAY_NOT_EXIST = "[{}] Workday type of the calendar item do not exist. workday type: {}. Throwing {}";
    public static final String LOG_DAY_NOT_EXIST = "[{}] Day type of the calendar item do not exist. day type: {}. Throwing {}";
    public static final String LOG_VACATION_DAYS = "[{}] Number of vacation days must be an integer between [0-99] current is {}. Throwing {}";
    public static final String LOG_NOT_UPDATE_VACATION = "[{}] Cannot update vacation days for the year {} once the date {} has past. Throwing {}";
    public static final String LOG_NOT_SET_EXPIRATION = "[{}] Cannot set expiration date to a past date. New expiration date: {}, Current Date {}. Throwing {}";
    public static final String LOG_NOT_UPDATE_EXPIRATION = "[{}] Cannot update expiration date when current expiration date has past. " +
            "Current expiration date: {}, Current Date {}. Throwing {}";
    public static final String LOG_WORKDAY_NULL = "[{}] Workday type is null. Throwing {}";
    public static final String LOG_WORKDAY_HOURS = "[{}] Workday hours must be between 0 and 24, given is {}. Throwing {}";
    public static final String LOG_WORKDAY_INVALID= "[{}] Invalid workday name \"{}\". Throwing {}";
    public static final String LOG_YEAR_EQUAL= "[{}] Year parameter must be equal or after current year, given is {}. Throwing {}";
    public static final String LOG_YEAR_NULL= "[{}] Year parameter is null. Throwing {}";
    public static final String LOG_YEAR_AFTER= "[{}] Year parameter must be after 2018, given is {}. Throwing {}";
    public static final String LOG_OFFICE_ID_NULL= "[{}] Office id is null. Throwing {}";
    public static final String LOG_OFFICE_ID_NOT_FOUND= "[{}] Office id not found. Throwing {}";
    public static final String LOG_DATE_NOT_AFTER= "[{}] Start date cannot be after end date: startDate {}; endDate {}. Throwing {}";
    //EmpleadosServiceImp
    public static final String LOG_EJECUACION_SIZE= "[{}] unidadEjecucionActiveList.size = {}";
    public static final String LOG_EMPLOYEE_SIZE= "[{}] empleados.size = {}";
    public static final String LOG_VACATION_DAYS_IDCIA= "[{}] Updating vacation days of employee with idCia: {}; consumedPastDays: {}; consumedPresentDays: {};" + " consumedOverexertionDays: {}";
    public static final String LOG_NOT_FOUND_IDCIA= "[{}] Updating vacation days of employee with idCia: {}; consumedPastDays: {}; consumedPresentDays: {};" + " consumedOverexertionDays: {}";
    public static final String LOG_EMPLOYEE_ID_NULL= "[{}] employee id is null. Throwing {}";
    public static final String LOG_EMPLOYEE_NOT_MANAGER= "[{}] Employee can't be his own manager. Throwing {}";
    public static final String LOG_HOURS_PER_WEER_NULL= "[{}] hours per week is null. Throwing {}";
    public static final String LOG_JOIN_DATE_NULL= "[{}] joining date is null. Throwing {}";
    public static final String LOG_LEAVED_BEFORE_JOIND= "[{}] company leaving date is before company joining date. Throwing {}";
    public static final String LOG_NAME_NULL= "[{}] name is null. Throwing {}";
    public static final String LOG_SURNAME_NULL= "[{}] surname is null. Throwing {}";
    public static final String LOG_EMAIL_NULL= "[{}] email is null. Throwing {}";
    public static final String LOG_EMAIL_EXIST= "[{}] email already exists. Throwing {}";
    public static final String LOG_ID_POSITION_NULL= "[{}] position id is null. Throwing {}";
    public static final String LOG_ID_OFFICE_NULL= "[{}] office id is null. Throwing {}";
    public static final String LOG_ID_MANAGER_NULL= "[{}] manager id is null. Throwing {}";
    public static final String LOG_CALCULE_VD= "[{}] Error calculatign vacacation days. Throwing {}";
    public static final String LOG_GET_RT= "[{}] - Getting RTs";
    public static final String LOG_GET_RC= "[{}] - Getting RCs";
    public static final String LOG_NOT_M_OF_M= "[{}] - You can not be the manager of your manager";
    public static final String LOG_MANID_NOT_VALID= "[{}] manager id is not valid. Throwing {}";
    public static final String LOG_NOT_ROLE= "[{}] - User has not PL role or validator role or admin role";
    public static final String LOG_EXT_CORREO_FUTURE = "[{}] Correo debe ser extension @futurespace.com/es. Lanzando{}";

    //ClientesServiceImpl

    public static final String LOG_ADMIN_NOT_PROJECTCLIENTS  = "[{}] - Employee has admin role and can see all projects and clients";
    public static final String LOG_GET_ACTIVE_PROJECTS  = "[{}] - Getting clients from active projects";
    public static final String LOG_GET_ALL_PROJECTS  = "[{}] - Getting clients from all projects";
    public static final String LOG_GET_ACTIVE_PROJECTS2  = "[{}] - Getting clients from active projects for this user";
    public static final String LOG_GET_ALL_PROJECTS2  = "[{}] - Getting clients from all projects for this user";
    public static final String LOG_CLIENTE_NOT_NULL  = "[{}] El campo nombre del cliente no puede ser null. Lanzando {}";
    public static final String LOG_PAIS_NOT_NULL  = "[{}] El campo pais no puede ser null. Lanzando {}";
    public static final String LOG_PROVINCIA_NOT_NULL  = "[{}] El campo provincia no puede ser null. Lanzando {}";
    public static final String LOG_ID_NOT_VALID  = "[{}] El id del cliente no es válido [id={}]. Lanzando {}";
    public static final String LOG_CLIENTE_EXIST  = "[{}] Cliente con nombre {} ya existe. Id [{}] encontrado. Lanzando {}";
    public static final String LOG_CLIENTE_NOT_EXIST  = "[{}] Cliente con nombre {} no existe existe. Id [{}] no encontrado. Lanzando {}";
    public static final String LOG_NOMBRE_LESS  = "[{}] El campo nombre del cliente no puede exceder 100 caracteres. Lanzando {}";
    public static final String LOG_CIF_LESS  = "[{}] El campo cif del cliente no puede exceder 9 caracteres. Lanzando {}";
    public static final String LOG_DIRECCION_LESS  = "[{}] El campo direccion del cliente no puede exceder 100 caracteres. Lanzando {}";
    public static final String LOG_LOCALIDAD_LESS  = "[{}] El campo localidad del cliente no puede exceder 30 caracteres. Lanzando {}";
    public static final String LOG_CODPOST_LESS  = "[{}] El campo codigo postal del cliente no puede exceder 5 caracteres. Lanzando {}";
    public static final String LOG_TEL1_LESS  = "[{}] El campo telefono 1 del cliente no puede exceder 12 caracteres. Lanzando {}";
    public static final String LOG_TEL2_LESS  = "[{}] El campo telefono 2 del cliente no puede exceder 12 caracteres. Lanzando {}";
    public static final String LOG_FAX_LESS  = "[{}] El campo fax del cliente no puede exceder 12 caracteres. Lanzando {}";
    public static final String LOG_WEB_LESS  = "[{}] El campo web del cliente no puede exceder 100 caracteres. Lanzando {}";

    //CompañiaServiceImpl
    public static final String LOG_NOMBRE_COMPANIA_NOTNULL  = "[{}] El campo nombre de la compañia no puede ser null. Lanzando {}";
    public static final String LOG_COMPANIA_EXIST  = "[{}] Compañía con nombre {} ya existe. Id [{}] encontrado. Lanzando {}";

    //CompromisosServiceImpl
    public static final String LOG_COMPROMISOS_SIZE  = "[{}] allCompromisos.size = {}";
    public static final String LOG_COMPROMISOS_ACTIVOS_SIZE  = "[{}] compromisosActivosList.size = {}";
    public static final String LOG_COMPROMISOS_SEARCH  = "[{}] Buscando compromiso con nombre=[{}]";
    public static final String LOG_COMPROMISOS_NOMBRE_EXIST  = "[{}] compromiso con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_CT_COMPROMISOS  = "[{}] CtCompromisos = {}";
    public static final String LOG_UPDATE_ID_COMPROMISOS  = "[{}] Actualizando compromiso con id[{}]";
    public static final String LOG_CTCOMPROMISOS_NOT_EXIST  = "[{}] Trying to update non existent CtCompromisos. Throwing {}";
    public static final String LOG_CTCOMPROMISOS_TRY_BAJA_ID  = "[{}] Intentando dar de baja una CtCompromisos con id[{}] no existente. Lanzando {}";
    public static final String LOG_CTCOMPROMISOS_BAJA_ID  = "[{}] Dando de baja CtCompromisos con id[{}]";
    public static final String LOG_CTCOMPROMISOS_BAJA  = "[{}] CtCompromisos con id[{}] dada de baja. idCiaUsuarioBaja=[{}], fBaja=[{}]";

    public static final String LOG_COMPROMISOS  = "[{}] compromiso = ";
    public static final String LOG_COMPROMISOS_ID_NULL  = "[{}] compromiso con id[{}] = null. Lanzando {}";
    public static final String LOG_NOMBRE_VALID  = "[{}] Validando nombre [{}]";
    public static final String LOG_NOMBRE_NOT_ESPECIFICADO  = "[{}] El campo nombre no esta especificado. Lanzando {}";
    public static final String LOG_NOMBRE_MORE_EXT  = "[{}] El campo nombre supera la longitud maxima establecida. Lanzando {}";
    public static final String LOG_ID_VALID  = "[{}] Validando id [{}]";
    public static final String LOG_ID_LESS  = "[{}] El campo id no puede ser menor que 0. Lanzando {}";

    //ContactosServiceImp
    public static final String LOG_DEFAULT_ERROR_LENGTH = "[{}] El campo excede el tamaño maximo establecido. Lanzando {}";
    public static final String LOG_ALL_CONTACTS = "[{}] getAll Contactos";
    public static final String LOG_CT_CONTACTS = "[{}] get CtContactos";
    public static final String LOG_CT_CONTACTS_ID = "[{}] CtContactos con id[{}] = null. Lanzando {}";
    public static final String LOG_CREATE_CONTACT = "[{}] createContacto";
    public static final String LOG_CT_CONTACTS2 = "[{}] CtContactos. Lanzando {}";
    public static final String LOG_UPDATE_CONTACT = "[{}] updateContacto";
    public static final String LOG_DELETE_ID_CONTACT = "[{}] Se va a eliminar definitivamente el contacto con idContacto {} y idCliente {}";
    public static final String LOG_VALID_CONTACT = "[{}] Validando id de contacto [{}]";
    public static final String LOG_ID_NOT_NULL = "[{}] El campo id no puede ser null o menor que 0. Lanzando {}";
    public static final String LOG_VALID_CLIENTE= "[{}] Validando id de Cliente [{}]";
    public static final String LOG_VALID_CT_CONTACT= "[{}] Validando CtContactos [{}]";
    public static final String LOG_EXIST_CONTACT= "[{}] Ya existe un contacto con el mismo email {}";
    public static final String LOG_CT_CONTACT_NOTNULL= "[{}] El campo id de ctContactos no puede ser null o menor que 0. Lanzando {}";
    public static final String LOG_ID_CLIENTE_NOT_NULL = "[{}] El campo id de cliente no puede ser null o menor que 0. Lanzando {}";
    public static final String LOG_VALID_LENGTH_CLIENTE= "[{}] validate Length Contacto [{}]";

    //CuetaBancariaServiceImpl
    public static final String LOG_VALID_CUENTABAN= "[{}] - validarCuentaBancaria ";

    //EstadoOfertaServiceImpl
    public static final String LOG_ESTADOS_NOMBRE_EXIST  = "[{}] Estado con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_UPDATE_CTESTADO= "[{}] Trying to update non existent CtEstadoOferta. Throwing {}";
    public static final String LOG_CTESTADOOFERTA= "[{}] CtEstadosOferta = {}";
    public static final String LOG_TRY_BAJA_CTESTADOOFERTA= "[{}] Intentando dar de baja un CtEstadosOferta con id[{}] no existente." +
            " Lanzando {}";
    public static final String LOG_BAJA_CTESTADOOFERTA= "[{}] Dando de baja CtEstadosOferta con id[{}]";
    public static final String LOG_BAJA_CTESTADOPROYECTO= "[{}] CtEstadosProyecto con id[{}] dada de baja. idCiaUsuarioBaja=[{}], fBaja=[{}]";
    public static final String LOG_CTESTADOOFERTA_ID_NOTNULL= "[{}] El id del estado de oferta no puede ser null. Lanzando {}";
    public static final String LOG_CTESTADOOFERTA_NOMBRE_NOTNULL= "[{}] El nombre del estado de oferta no puede ser null. Lanzando {}";
    public static final String LOG_CTESTADOOFERTA_NOMBRE_LESS= "[{}] El nombre del estado de oferta no puede exceder 50 caracteres. Lanzando {}";
    public static final String LOG_ESTADOOFERTA_NOT_EXIST= "[{}] Estado de oferta con id[{}] no existe. Lanzando {}";
    public static final String LOG_ESTADOOFERTA_EXIST= "[{}] Estado de oferta con nombre {} ya existe. Lanzando {}";

    //EstadosProyectoServiceImpl
    public static final String LOG_ESTADOPROYECTO_SEARCH= "[{}] Buscando estado proyecto  con nombre=[{}]";
    public static final String LOG_ESTADOPROYECTO_EXIST= "[{}] Estado proyecto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_CTESTADOPROYECTO= "[{}] CtEstadosProyecto = {}";
    public static final String LOG_UPDATE_CTESTADOPROYECTO= "[{}] Trying to update non existent CtEstadosProyecto. Throwing {}";
    public static final String LOG_TRY_BAJA_CTESTADOPROYECTO= "[{}] Intentando dar de baja un CtEstadosProyecto con id[{}] no existente." +
            " Lanzando {}";
    public static final String LOG_BAJA_CTESTADOPROYECTO2= "[{}] Dando de baja CtEstadosProyecto con id[{}]";
    public static final String LOG_CTESTADOPROYECTO_LESS= "[{}] EstadosProyecto con nombre[{}] demasiado largo. Nombre no puede conetener mas de 50 caracteres. Lanzando {}";
    public static final String LOG_CTESTADOPROYECTO_EXIST= "[{}] estadosProyecto con nombre[{}] ya existe. Lanzando {}";

    //ProbabilidadesVentaServiceImpl
    public static final String LOG_PROBVENTA_IDNULL= "[{}] probabilidades venta con id[{}] = null. Lanzando {}";
    public static final String LOG_PROBVENTA_PROBEXIST= "[{}] probabilidad venta con probabilidad[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_TRY_BAJA_TIPOPROYECTO= "[{}] Intentando dar de baja un Tipo Proyecto con id[{}] no existente. Lanzando {}";
    public static final String LOG_PROB_NOT_ESPECIFICADO  = "[{}] El campo probabilidad no esta especificado. Lanzando {}";
    public static final String LOG_PROB_MORE  = "[{}] El campo probabilidad esta por encima de 100. Lanzando {}";

    //PuestosServiceImpl

    public static final String LOG_PUESTO_EXIST  = "[{}] puesto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_PUESTO_SIZE  = "[{}] puestosList.size = {}";
    public static final String LOG_PUESTO  = "[{}] puestos = ";
    public static final String LOG_PUESTO_IDNULL  = "[{}] puestos con id[{}] = null. Lanzando {}";
    public static final String LOG_PUESTO_SEARCH  = "[{}] Buscando puestos con nombre=[{}]";
    public static final String LOG_CTPUESTO  = "[{}] CtPuestos = {}";
    public static final String LOG_UPDATE_PUESTO  = "[{}] Actualizando puestos con id[{}]";
    public static final String LOG_IDCIA_MODIF  = "[{}] idCia Usuario Modificacion[{}]";
    public static final String LOG_ID = "[{}] id[{}]";
    public static final String LOG_TRY_BAJA_CTPUESTO= "[{}] Intentando dar de baja un CtPuestos con id[{}] no existente. Lanzando {}";
    public static final String LOG_BAJA_CTPUESTO= "[{}] Dando de baja CtPuestos con id[{}]";
    public static final String LOG_BAJA_CTPUESTO2= "[{}] CtPuestos con id[{}] dada de baja. Usuario_modificacion=[{}], fBaja=[{}]";

    //RolesServiceImpl
    public static final String LOG_VALID_IDROL= "[{}] Validando idRol [{}]";
    public static final String LOG_IDROL_LESS= "[{}] El campo idRol no puede ser menor que 0. Lanzando {}";
    public static final String LOG_VALID_IDCIA= "[{}] Validando idCiaEmpleado [{}]";
    public static final String LOG_IDCIA_LESS= "[{}] El campo idCiaEmpleado no puede ser menor que 0. Lanzando {}";
    public static final String LOG_VALID_IDROLES= "[{}] Validando idRoles [{}]";
    public static final String LOG_IDROLES_NOTNULL= "[{}] El campo idRoles no puede ser nulo. Lanzando {}";
    public static final String LOG_VALID_IDCIAS= "[{}] Validando idCiasEmpleado [{}]";
    public static final String LOG_IDCIA_NOTNULL= "[{}] El campo idCiasEmpleado no puede ser nulo. Lanzando {}";
    public static final String LOG_IDCIAS_LESS= "[{}] El campo idCiasEmpleado no puede ser menor que 0. Lanzando {}";
    public static final String LOG_VALID_EXIST_IDROLES= "[{}] Validando existencia de idRoles en tablas [{}]";

    //SectoresServiceImpl
    public static final String LOG_CTSECTORES_IDNULL= "[{}] ctSectores con id[{}] = null. Lanzando {}";
    public static final String LOG_TRY_BAJA_SECTORES= "[{}] Intentando dar de baja un Sector con id[{}] no existente. Lanzando {}";
    public static final String LOG_SECTOR_NOMBRE_LESS= "[{}] sector con nombre[{}] demasiado largo. Nombre no puede conetener mas de 50 caracteres. Lanzando {}";
    public static final String LOG_SECTOR_NOMBRE_EXIST= "[{}] sector con nombre[{}] ya existe. Lanzando {}";

    //TipoClienteServiceImpl
    public static final String LOG_TIPOCLIENTE_SIZE= "[{}] tipoClienteList.size = {}";
    public static final String LOG_TIPOCLIENTE= "[{}] tipoCliente = ";
    public static final String LOG_TIPOCLIENTE_IDNULL= "[{}] tipoCliente con id[{}] = null. Lanzando {}";
    public static final String LOG_CT_TIPOCLIENTE= "[{}] CtTiposCliente = {}";
    public static final String LOG_NOMBRE_EX_TAM= "[{}] El campo nombre excede el máximo permitido. Lanzando {}";
    public static final String LOG_TIPOCLIENTE_NOT_EXIST= "[{}] TipoCliente no existe. Lanzando {}";
    public static final String LOG_VALORES_NOT_EXIST= "[{}] valores con nombre[{}] no existe. id[{}] No encontrado. Lanzando {}";
    public static final String LOG_VALORES_EXIST= "[{}] valores con nombre[{}] ya existe. id[{}] Encontrado. Lanzando {}";

    //TipoDesarrolloServiceImpl
    public static final String LOG_TIPODESAROLLO_SIZE= "[{}] tipoDesarrolloList.size = {}";
    public static final String LOG_TIPODESAROLLO= "[{}] tipoDesarrollo = ";
    public static final String LOG_TIPODESAROLLO_IDNULL= "[{}] tipoDesarrollo con id[{}] = null. Lanzando {}";
    public static final String LOG_TIPODESAROLLO_NOMBRENULL= "[{}] tipoDesarrollo con id[{}] = null. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_NOT_EXIST= "[{}] tipo de desarollo con nombre[{}] no existe. nombre no puede ser null. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_LESS= "[{}] tipo de desarrollo con nombre[{}] demasiado largo. nombre no puede conetener mas de 50 caracteres. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_NOT_EXIST2= "[{}] tipo de desarrollo con nombre[{}] no existe. id no puede ser null. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_NOT_EXIST3= "[{}] tipo de desarrollo con nombre[{}] no existe. id[{}] No encontrado. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_EXIST= "[{}] tipo de desarrollo con nombre[{}] ya existe. id[{}] Encontrado. Lanzando {}";

    //TipoGestorDocumentacionServiceImpl
    public static final String LOG_TGESTDOC_SIZE= "[{}] tiposGestorDocumentacionList.size = {}";

    //TiposActividadServiceImpl
    public static final String LOG_TACTIV_SEARCH= "[{}] Buscando ctTiposActividad con nombre=[{}]";
    public static final String LOG_TACTIV_EXIST= "[{}] tipo de actividad con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_CT_TACTIV= "[{}] CtTiposActividad = {}";
    public static final String LOG_UPDATE_TACTIV_ID= "[{}] Actualizando ctTiposActividad con id[{}]";
    public static final String LOG_TRY_BAJA_TACTIV= "[{}] Intentando dar de baja un ctTiposActividad con id[{}] no existente. Lanzando {}";
    public static final String LOG_BAJA_TACTIV= "[{}] Dando de baja ctTiposActividad con id[{}]";
    public static final String LOG_BAJA_TACTIV_MOD= "[{}] ctTiposActividad con id[{}] dada de baja. Usuario_modificacion=[{}], fBaja=[{}]";
    public static final String LOG_CT_TACTIV_SIZE= "[{}] ctTiposActividadList.size = {}";
    public static final String LOG_CT_TACTIV_IDNULL= "[{}] ctTiposActividad con id[{}] = null. Lanzando {}";
    public static final String LOG_CT_TACTIV_EXIST= "[{}] ctTiposActividad con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";

    //TiposProyectoServiceImpl






    ///////////////////////CONTROLADORES////////////////////////////
    //////////////////////Fichajes controller//////////////////////
    public static final String LOG_RESPONSE = "[{}] Response";

    public static final String LOG_ACFICHAJES_TYPE = "[{}] - new AcFichajes register of type: {}";
    public static final String LOG_QUERY_LAST_CHECK = "[{}] - query last check out";
    public static final String LOG_CHECK_DATABASE_TS = "[{}] - check database current timestamp";
    public static final String LOG_CHECK_LAST_PAUSE = "[{}] -  Check last pause";
    public static final String LOG_CHECK_PAUSA_EMPLEADOS_JORNADA = "[{}] -  Consulta los tiempos de pausa del empleado en la jornada";
    public static final String LOG_CONSULTA_FICHAJE_EMPLEADOS = "[{}] {} Consulta de los fichajes de empleado {}";
    public static final String LOG_CONSULTA_FICHAJE_ERRONEO = "[{}] {} Consulta de los fichajes erroneos";
    public static final String LOG_EXCEL_FICHAJE_EMPLEADOS = "[{}] {} Excel con los fichajes de los empleados {}";


    //////////////////////GestionTarjetas controller//////////////////////

    public static final String LOG_CREATE_EXTERNALUSERCARD = "[{}] {} - create ExternalUserCard";
    public static final String LOG_UPDATE_EXTERNALUSERCARD = "[{}] {} - update ExternalUserCard";
    public static final String LOG_GET_ALLACTIVEEMPLOYEECARD = "[{}] {} - get all active employee cards";
    public static final String LOG_GET_ALLCARDSFROMRASPBERRYS = "[{}] {} - get all cards from raspberrys";
    public static final String LOG_GET_ALLACTIVEEXTERNALUSERSCARDS = "[{}] {} - get all active external users cards.";
    public static final String LOG_CREATE_TEMPORARYEMPLOYEECARD = "[{}] {} - create TemporaryEmployeeCard ";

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
    public static final String LOG_GET_V2IAMIGRATION = "[{}] {} -  V2 IA migration called";

    //////////////////////Comunicacion controller//////////////////////
    public static final String LOG_NEW_DOCUMENT = "[{}] {} - new document: {}";
    public static final String LOG_UPDATE_DOCUMENT_ID = "[{}] {} - update document with id:{}";

    public static final String LOG_DELETE_DOCUMENT_ID = "[{}] {} : {} - delete document id:{}";
    public static final String LOG_NEW_VIDEO = "[{}] {} : {}  - new video: {}";
    public static final String LOG_UPDATE_VIDEO_ID = "[{}] {} : {}  - update video with id:{}";
    public static final String LOG_DELETE_VIDEO_ID = "[{}] {} : {}  - delete video id:{}";

    //////////////////////FeedReader controller//////////////////////

    public static final String LOG_ERROR_RETRIEVING_INTERNAL_FEEDS = "[{}] - {}  - Error retrieving internal feeds";
    public static final String LOG_ERROR_RETRIEVING_PUBLIC_FEEDS = "[{}] - {}  - Error retrieving public feeds";

    //////////////////////Alarma controller//////////////////////
    public static final String LOG_CREATE_PROBABILIDADESVENTA = "[{}] {} - create probabilidadesVenta";
    public static final String LOG_ERROR_500 = "Exception - {} Throw returning 500";
    public static final String LOG_GET_ALARMA = "[{}] {} - get alarmas";
    public static final String LOG_ALARMA_ELAPSEDTIME = "[{}] Elapsed time = {}ms";
    public static final String LOG_UPDATE_ALARMA = "[{}] {} - update alarmas";
    public static final String LOG_DELETE_ALARMA = "[{}] {} - delete alarmas";
    //////////////////////Alarma controller//////////////////////
    public static final String LOG_GET_CALENDARBYOFFICEANDYEAR = "[{}] {} - Get calendar by office and year";
    public static final String LOG_GET_WORKDAYBYOFFICEANDYEAR = "[{}] {} - Get workday types by office and year";
    public static final String LOG_GET_EXPIRATIONBYOFFICEANDYEAR = "[{}] {} - Get expiration date and vacation days by office and year";
    public static final String LOG_UPDATE_WORKDAYTYPES = "[{}] {} - Updating workday types hours";
    public static final String LOG_UPDATE_VACATIONDAYSANDEXPIRATIONS = "[{}] {} - Updating vacation days and expiration date";
    public static final String LOG_UPDATE_VACATIONDAYSANDWORKOUTHOURS = "[{}] {} - Updating vacation days and workday hours";
    public static final String LOG_UPDATE_CALENDARDAYS = "[{}] {} - Updating calendar days";
    public static final String LOG_DELETE_CALENDAREVENTS = "[{}] {} - Deleting calendar events";
    public static final String LOG_GET_CALENDARBYEMPLOYEEANDDATE = "[{}] {} - Get calendars by employee and dates";
    public static final String LOG_GET_FESTIVESBYEMPLOYEEANDDATE = "[{}] {} - Get festive days between dates by employee and dates";
    //////////////////////Clientes controller//////////////////////
    public static final String LOG_GET_ALLCLIENTS = "[{}] - Getting all clients list";
    public static final String LOG_CREATE_CLIENT = "[{}] {} - create Cliente";
    public static final String LOG_UPDATE_CLIENT = "[{}] {} - update Cliente";

    //////////////////////Compania controller//////////////////////
    public static final String LOG_UPDATE_COMPANIA = "[{}] {} - update Compania";
    public static final String LOG_CREATE_COMPANIA = "[{}] {} - create Compania";

    //////////////////////Compromisos controller//////////////////////
    public static final String LOG_CREATE_COMPROMISO = "[{}] {} - create compromiso";
    public static final String LOG_GET_CTCOMPROMISOS = "[{}] {} - GET CtCompromisos";
    public static final String LOG_UPDATE_COMPROMISO = "[{}] {} - update compromiso";
    public static final String LOG_GET_COMPROMISOS = "[{}] {} - compromisos [{}]";
    public static final String LOG_DELETE_COMPROMISOSID = "[{}] {} - baja compromiso id[{}]";
    //////////////////////Contacto controller//////////////////////
    public static final String LOG_CREATE_CTCONTACTO = "[{}] {} - create ctContactos";
    public static final String LOG_UPDATE_CTCONTACTO = "[{}] {} - update ctContactos";
    public static final String LOG_GET_TODOSCONTACTOS = "[{}] {} - all Contactos";
    public static final String LOG_GET_CTCONTACTOS = "[{}] {} - get CtContactos [{}]";
    public static final String LOG_DELETE_CONTACTOSID = "[{}] {} - baja Contactos id[{}]";

    //////////////////////DomiciliosEmpleado controller//////////////////////
    public static final String LOG_ERROR_LISTADODOMICILIOS = "[{}] - {}  - Solo puede listar los domicilios el dueño del mismo o un ADMIN, Lanzando {}";
    public static final String LOG_GET_DOMICILIOHABITUAL = "[{}] GET - domicilio habitual de empleado con id=[{}]. Lanzando {}";
    public static final String LOG_GET_DOMICILIOPROVISIONAL = "[{}] GET - domicilio provisional de empleado con id=[{}]. Lanzando {}";
    public static final String LOG_GET_TODOSDOMICILIOS = "[{}] GET - obteniendo domicilios de empleado con id[{}]. Lanzando {}";
    public static final String LOG_UPDATE_DOMICILIO = "UPDATE - domicilio. Lanzando {}";

    //////////////////////Empleados controller//////////////////////
    public static final String LOG_DEBUG_LOGGED = "[{}] {}  REST request to get the logged in employee ";
    public static final String LOG_GET_ALLEMPLOYEES = "[{}] {} - get all employees. Active:{}, Origin View:{}";
    public static final String LOG_ERROR_ACCESOSINPRIVILEGIO = "[{}] - {} -  Un usuario sin privilegios no puede acceder a la informacion de otro empleado, Lanzando {}";
    public static final String LOG_GET_EMPLOYEEWITHPOSITIONIDCIA = "[{}] {} -  get employee with position idCia:{}";
    public static final String LOG_GET_EMPLOYEEIDCIA = "[{}] {} -  get employee with idCia:{}";
    public static final String LOG_GET_ALLACTIVESEMPLOYEESDATERANGE = "[{}] {} - get all active employees on date range: {} - {}";
    public static final String LOG_GET_ALLEMPLOYEESTOSETINFO = "[{}] - Getting all employees to set information into employee selector";

    public static final String LOG_NEW_EMPLOYEE = "[{}] {} - new employee: {}";
    public static final String LOG_UPDATE_EMPLOYEE = "[{}] {} - update employee with idCia:{}";
    public static final String LOG_GET_ALLEMPLOYEESWITHPOSITIONID = "[{}] {} - get all employees with position id:{}";
    public static final String LOG_GET_ALLEMPLOYEESWITHROLID = "[{}] {} - get all employees with rol id:{}";
    public static final String LOG_GET_ALLMANAGERS = "[{}] {} - get all managers";
    public static final String LOG_GET_EMPLOYEESTHATMANAGERCANASSIGN = "[{}] {} - get employees that manager with idCia={} can assign";
    public static final String LOG_GET_NUMEMPLOYEESASIGNEDTOMANAGER = "[{}] {} - get count empleados assigned to managers with idCia={}";
    public static final String LOG_GET_EMPLOYEESBYMANAGER = "[{}] {} -  get employees that manager with idCia={}";
    public static final String LOG_GET_EMPLOYEESBYRT = "[{}] {} -  get employees that manager with idCia's={}";
    public static final String LOG_GET_MANAGER_USER = "[{}] {} - Manager User";
    public static final String LOG_EXPORT_EMPLOYEESTOEXCEL = "[{}] {} -  export employees to excel. Managers list: {}";
    public static final String LOG_GET_EMPLOYEESBYIDCIAVALIDADOR = "[{}] {} -  get employees by idCiaValidador:{}";
    public static final String LOG_GET_EMPLOYEESBYIDCIARC = "[{}] {} -  get employees by idCiaRC:{}";

    //////////////////////EstadosOferta controller//////////////////////
    public static final String LOG_CREATE_COMPROMISOESTADOSOFERTA = "[{}] {} -  create compromiso";
    public static final String LOG_GET_ALLESTADOSOFERTA = "[{}] {} -  getAll estadosOferta";
    public static final String LOG_UPDATE_ESTADOOFERTA = "[{}] {} -  update estadoOferta";
    public static final String LOG_GET_ESTADOOFERTA = "[{}] {} -  get estadoOferta";

    //////////////////////EstadosProyecto controller//////////////////////
    public static final String LOG_DEBUG_RESTREQUESTPROYECTOCONTROLLER = "[{}] {}  REST request to update ctEstadosProyecto : {}";

    //////////////////////ProbabilidadesVenta controller//////////////////////
    public static final String LOG_CREATE_PROBABILIDADESVENTACONTROLLER = "[{}] {} -  create probabilidadesVenta";
    public static final String LOG_GET_PROBABILIDADESVENTACONTROLLER = "[{}] {} -  get probabilidadesVenta";
    public static final String LOG_UPDATE_PROBABILIDADESVENTACONTROLLER = "[{}] {} -  update probabilidadesVenta";
    public static final String LOG_DELETE_PROBABILIDADESVENTACONTROLLER = "[{}] {} -  delete probabilidadesVenta";

    //////////////////////Puestos controller//////////////////////

    public static final String LOG_CREATE_PUESTO = "[{}] {} -  create puestos";
    public static final String LOG_UPDATE_PUESTOS = "[{}] {} -  update puestos";
    public static final String LOG_GET_ALLPUESTOS = "[{}] {} -  all puestos";
    public static final String LOG_GET_PUESTOS = "[{}] {} -  puestos [{}]";
    public static final String LOG_DELETE_PUESTOS = "[{}] {} -  baja puestos id[{}]";
    public static final String LOG_DEBUG_ELAPSEDTIMEPUESTOS = "[{}] Elapsed time = {}ms";

    //////////////////////Roles controller//////////////////////
    public static final String LOG_ASSIGN_ROLETOSEVERALEMPLEADOS = "[{}] {} -  assign a role to several Empleados";
    public static final String LOG_ASSIGN_ROLETOEMPLEADOS = "[{}] {} -  assign roles to an Empleado";
    public static final String LOG_DELETE_ROLEFROMEMPLEADOS = "[{}] {} -  delete roles from an Empleado";

    //////////////////////Sectores controller//////////////////////
    public static final String LOG_CREATE_SECTOR = "[{}] {} -  create sector: {}";
    public static final String LOG_UPDATE_SECTORWITHID = "[{}] {} -  update sector with idSector:{}";
    public static final String LOG_DELETE_SECTORWITHID = "[{}] {} -  delete sector with idSector:{}";
    //////////////////////TipoCliente controller//////////////////////
    public static final String LOG_CREATE_TIPOCLIENTE = "[{}] {} -  create tiposCliente";
    public static final String LOG_GET_ALLTIPOCLIENTE = "[{}] {} -  getAll tipoCliente";
    public static final String LOG_GET_TIPOCLIENTE = "[{}] {} -  get tipoCliente";
    public static final String LOG_DELETE_TIPOCLIENTE = "[{}] {} -  discharge tipoCliente";
    //////////////////////TipoDesarrollo controller//////////////////////
    public static final String LOG_CREATE_TIPODESARROLLO = "[{}] {} -  create tipoDesarrollo";
    public static final String LOG_GET_ALLTIPODESARROLLO = "[{}] {} -  getAll tipoDesarrollo";
    public static final String LOG_UPDATE_TIPODESARROLLO = "[{}] {} -  update tipoDesarrollo";
    public static final String LOG_GET_TIPODESARROLLO = "[{}] {} -  get tipoDesarrollo";
    public static final String LOG_DELETE_TIPODESARROLLO = "[{}] {} -  discharge tipoDesarrollo";
    //////////////////////TipoGestorDocumentacion controller//////////////////////
    public static final String LOG_GET_ALLTIPOGESTORDOCUMENTACION = "[{}] {} -  getAll tipoGestorDocumentacion";

    //////////////////////TiposActividadController controller//////////////////////

    public static final String LOG_CREATE_CTTIPOACTIVIDAD = "[{}] {} -  create ctTiposActividad";
    public static final String LOG_UPDATE_CTTIPOACTIVIDAD = "[{}] {} -  update ctTiposActividad";
    public static final String LOG_DELETE_TIPOACTIVIDADID = "[{}] {} -  baja tipoActividad id[{}]";
    public static final String LOG_DEBUG_ELAPSETIMETIPOSACTIVIDAD = "[{}] {} Elapsed time = {}ms";
    public static final String LOG_GET_ALLTIPOACTIVIDAD = "[{}] {} -  all tipoActividad";
    public static final String LOG_GET_TIPOACTIVIDAD = "[{}] {} -  tipoActividad [{}]";
    public static final String LOG_GET_TIPOACTIVIDAD20_21 = "[{}] {} -  tipoActividad 20, 21";
    public static final String LOG_GET_TIPOACTIVIDAD1_21 = "[{}] {} -  tipoActividad 1, 21";
    public static final String LOG_GET_TIPOACTIVIDAD21 = "[{}] {} -  tipoActividad 21";
    public static final String LOG_GET_ALLACTIVIDADESACTIVASONDATERANGE = "[{}] {} -  get all active activity types on date range: {} - {}";

    //////////////////////TiposProyectoController controller//////////////////////

    public static final String LOG_CREATE_TIPOSPROYECTO = "[{}] {} -  create tiposProyecto";
    public static final String LOG_ERROR_500TIPOSPROYECTO = "Exception - {} Throw returning 500";
    public static final String LOG_GET_TIPOSPROYECTO = "[{}] {} -  get tiposProyecto";
    public static final String LOG_DEBUG_ELAPSETIMETIPOSPROYECTO = "[{}] {} Elapsed time = {}ms";
    public static final String LOG_UPDATE_TIPOSPROYECTO = "[{}] {} -  update tiposProyecto";
    public static final String LOG_DELETE_TIPOSPROYECTO = "[{}] {} -  delete tiposProyecto";

    //////////////////////UbicacionesController controller//////////////////////

    public static final String LOG_GET_ALLUBICACIONES = "[{}] {} -  getAll Ubicaciones";
    public static final String LOG_GET_ALLPAISES = "[{}] {} -  getAll Paises";
    public static final String LOG_GET_ALLPROVINCIAS= "[{}] {} -  getAll Provincias";

    //////////////////////UnidadesEjecucion controller//////////////////////

    public static final String LOG_CREATE_UNIDADEJECUCION = "[{}] {} -  create unidadEjecucion";
    public static final String LOG_UPDATE_UNIDADEJECUCION = "[{}] {} -  update unidadEjecucion";
    public static final String LOG_GET_UNIDADEJECUCION = "[{}] {} -  GET unidadEjecucion";
    public static final String LOG_DELETE_UNIDADEJECUCIONID = "[{}] {} -  baja unidadEjecucion id[{}]";
    public static final String LOG_GET_ALLUNIDADEJECUCIONACTIVESONDATERANGE = "[{}] {} -  get all active execution units on date range: {} - {}";
    public static final String LOG_GET_IDUNIDADEJECUCIONBYIDECIAEMPLEADO = "[{}] {} -  GET getIdsUnidadesEjecucionByIdCiaEmpleado";

    //////////////////////ValoresController controller//////////////////////
    public static final String LOG_CREATE_VALORES = "[{}] {} -  create valores";
    public static final String LOG_GET_ALLVALORES = "[{}] {} -  getAll valores";
    public static final String LOG_DELETE_VALORES = "[{}] {} -  discharge valores";
    public static final String LOG_UPDATE_VALORES = "[{}] {} -  update valores";
    public static final String LOG_GET_VALORES = "[{}] {} -  get valores";

//////////////////////OficinasController controller//////////////////////
public static final String LOG_GETALL_OFICINAS = "[{}] {} -  get all offices from {}";
public static final String LOG_GET_OFICINASBYID = "[{}] {} - get office by id {}";

//////////////////////PedidoController controller//////////////////////

public static final String LOG_GET_PEDIDO = "[{}] {} -  get getPedido";
public static final String LOG_GET_ALLPEDIDO = "[{}] {} -  getAll getPedido";
public static final String LOG_DELETE_PEDIDOID = "[{}] {} -  Dar de baja pedidos con id: [{}]";
public static final String LOG_DELETE_PEDIDOSLISTA = "[{}] {} -  Dar de baja pedidos de la lista: [{}]";
public static final String LOG_CREATE_PEDIDO = "[{}] {} -  Dar de alta nuevo pedido";
public static final String LOG_CREATE_NEWPEDIDO = "[{}] {} -  Se da de alta un nuevo pedido: {}";
public static final String LOG_UPDATE_PEDIDOID = "[{}] {} -  Editar pedido con id: [{}]";
public static final String LOG_GET_DEVOLVERPEDIDOVACIO = "[{}] {} -  Devolver Pedido vacío";

//////////////////////ProyectosController controller//////////////////////
public static final String LOG_GET_PROYECTO = "[{}] {} -  Get project";
public static final String LOG_UPDATE_PROYECTO = "[{}] {} -  update Project - {} ";
public static final String LOG_UPDATE_PROYECTOS = "[{}] {} -  update Projects - {} ";
public static final String LOG_CREATE_PROYECTO = "[{}] {} -  Create Project - {} ";
public static final String LOG_GET_ALLPROYECTOSACTIVOS = "[{}] -  Getting all active projects";
public static final String LOG_GET_ALLPROYECTOSTOSETINFO = "[{}] - Getting all projects to set information into project selector";
public static final String LOG_GET_EMPLEADOSVALIDADORES = "[{}] {} - Get employees that can be validators";
public static final String LOG_GET_ADMINUSUARIO = "[{}] {} - Admin User";
public static final String LOG_GET_PROYECTOHIJO = "[{}] {} - Get son`s project";
public static final String LOG_GET_PROYECTOIDCIART = "[{}] {} - Get project ids where idCiaRT is: {}";
public static final String LOG_GET_PROYECTOBYIDSUE = "[{}] - Controller trying to get projects by idsUE: {}";
public static final String LOG_GET_PROYECTOBYIDCIART = "[{}] - Controller trying to get projects by idCiaRT: {}";
public static final String LOG_GET_PROYECTOBYIDCIARC = "[{}] - Controller trying to get projects by idCiaRC: {}";
public static final String LOG_GET_PROYECTOBYIDCIAVALIDADOR = "[{}] - Controller trying to get projects by idCiaValidador: {}";
public static final String LOG_GET_PROYECTOBYIDCIAMANAGER = "[{}] - Controller trying to get projects by idCiaManager: {}";

//////////////////////Ofertas controller//////////////////////
public static final String LOG_GET_OFERTASPROYECTO = "[{}] {} - ofertas del proyecto [{}]";
public static final String LOG_GET_PROYECTOSCONOFERTA = "[{}] {} - proyectos con ofertas";
public static final String LOG_GET_OFERTASBYIDPROYECTO = "[{}] {} - getOfertasByIdProyecto del proyecto: [{}]";
public static final String LOG_DELETE_OFERTASBYID = "[{}] {} - Dar de baja ofertas con id: [{}]";
public static final String LOG_CREATE_OFERTAS = "[{}] {} - Dar de alta ofertas: [{}]";
public static final String LOG_UPDATE_OFERTASBYID = "[{}] {} - Editar oferta con id: [{}]";
public static final String LOG_OBTENER_OFERTASVACIAS = "[{}] {} - Devolver Oferta vacía";
public static final String LOG_CREATE_NUEVAOFERTA = "[{}] {} - Se da de alta una nueva oferta: {}";

//////////////////////Rentabilidad controller//////////////////////
public static final String LOG_GET_EXCELRENTABILIDADQUERY = "[{}] {} - Get rent projects excel request query";
public static final String LOG_GET_EXCELRENTABILIDADQUERYQUALITY = "[{}] {} - Get rent projects excel request query Quality";
public static final String LOG_GET_EJECUCIONES = "[{}] {} - Get ejecuciones";
public static final String LOG_DELETE_FECHADEEJECUCION = "[{}] {} : {} - delete execution date:{}";
public static final String LOG_CREATE_EJECUCION = "[{}] {} - Post ejecuciones";
public static final String LOG_GET_COSTEPUESTO = "[{}] {} - Get Coste Puestos";
public static final String LOG_UPDATE_ESTADOSRENTABILIDAD = "[{}] {} - Put estados rentabilidad";
public static final String LOG_GET_RENTMENSUALINCOMESDISTRIBUTIONEXCEL = "[{}] {} - Get rent mensual incomes distribution excel request query";
public static final String LOG_GET_INTEGRARIASRENTABILIDAD = "[{}] {} - integrarIAsRentabilidad";
public static final String LOG_GET_INTEGRARIASRENTABILIDADCRON = "[{}] {} - integrarIAsRentabilidadCron";
public static final String LOG_UPDATE_RENTABILIDADPROYECTOSPADRE = "[{}] {} - actualizarRentabilidadProyectosPadre";
public static final String LOG_UPDATE_RENTABILIDADPROYECTOSPADRECRON = "[{}] {} - actualizarRentabilidadProyectosPadreCron";

//////////////////////SolicitudCambioCuentaBancaria controller//////////////////////
public static final String LOG_GET_CUENTABANCARIA = "[{}] {} - showCuentaBancaria";
public static final String LOG_UPDATE_CUENTABANCARIA = "[{}] {} - updateCuentaBancaria";

//////////////////////Solicitudes controller//////////////////////
public static final String LOG_GET_OVEREXERTIONREQUESTFORVALIDATION = "[{}] {} -  Get overexertion request for validation";
public static final String LOG_CREATE_OVEREXERTIONREQUESTVALIDATION = "[{}] {} -  Set overexertion request validation";

//////////////////////Vacaciones controller//////////////////////
public static final String LOG_GET_CALENDARIOVACACIONES = "[{}] {} -  Get vacation calendar";
public static final String LOG_ERROR_SOLICITUDVACACIONES = "[{}] {} : {} -  Solo puede solicitar vacaciones el mismo empleado o un ADMIN, Lanzando {}";
public static final String LOG_GET_VACACIONESREQUEST = "[{}] {} -  Get vacation Requests";
public static final String LOG_CREATE_VACACIONESREQUEST = "[{}] {} -  Create vacation requests";
public static final String LOG_CANCEL_VACACIONESREQUESTID = "[{}] {} - Canceling vacation request with id: {}";
public static final String LOG_GET_PLVACATIONSPENDINGOFVALIDATION = "[{}] {} - Get PL vacations pending of validation";
public static final String LOG_GET_TEAMWORKVACATIONS = "[{}] {} - Get team work vacations";
public static final String LOG_GET_OVERLAPS = "[{}] {} - Get overlaps";
public static final String LOG_GET_VACATIONVALIDATION = "[{}] {} - Get vacation validation";
public static final String LOG_GET_MANAGERVACATIONSPENDINGOFVALIDATION = "[{}] {} - Get manager vacations pending of validation";
public static final String LOG_PUT_PLRESPONSETOVALIDATION = "[{}] {} - Put PL response to validation";
public static final String LOG_PUT_MANAGERRESPONSETOVALIDATION = "[{}] {} - Put manager response to validation";
public static final String LOG_GET_VACATIONREQUESTWITHVACATIONSTATUSID = "[{}] {} - vacation request with vacation status id:{}";
public static final String LOG_UPDATE_VALIDATIONVACATION = "[{}] {} - update Validation Vacation - {}";
public static final String LOG_GET_VACATIONREQUESTQUERY = "[{}] {} - Get vacation request query";
public static final String LOG_GET_PASTVACATIONSDAYSQUERYADMIN = "[{}] {} - Get past vacations days query admin";



    ///////////////////////UTILS////////////////////////////
    ////////////////////Logging/////////////////////////
public static final String ERRORLOG = "error";
public static final String ACCESSLOG = "access";
public static final String LOG_GENERATETRID = "[{}] {} - Get past vacations days query admin";
    ////////////////////Mail/////////////////////////
public static final String LOG_SENDEMAIL = "Send e-mail[multipart '{}' and html '{}'] to '{}' with subject '{}' and content={}";
public static final String LOG_SENDEMAILTOUSER = "Sent e-mail to User '{}'";
public static final String LOG_SENDEMAILWARN = "E-mail could not be sent to user '{}', exception is: {}";
public static final String LOG_MOCKMAILSENDER_BODY = "Body: ";
public static final String LOG_MOCKMAILSENDER_MAILTO = "Sending mail to ";
public static final String LOG_MOCKMAILSENDER_SUBJECT = "Subject: ";
public static final String LOG_MOCKMAILSENDER_CC = "CC ";
public static final String LOG_SEND_ERROR1 = "Ha ocurrido un error al mandar el mensaje. Excepción: {}";
public static final String LOG_SEND_ERROR2 = "Error  al mandar el mensaje a {}. Excepción: {}";
public static final String LOG_MAILSENDER_ERROR1 = "Ha ocurrido un error al mandar el mensaje.\t";
public static final String LOG_MAILSENDER_ERROR2 = "Error  al mandar el mensaje.\t";
public static final String LOG_INFO_MAILSENDER1 = "email enviado en masa a ";
public static final String LOG_INFO_MAILSENDER2 = " direcciones";
public static final String LOG_MAILSENDER_ERRORMASA = "Error  al mandar el mensaje en masa.\t";
////////////////////Vacaciones/////////////////////////
public static final String LOG_PETICIONESVACACIONES_BUILDEXCELINICIO = "Iniciada generación de la hoja excel.";
public static final String LOG_PETICIONESVACACIONES_BUILDEXCELFINALIZADA = "Finalizada generación de la hoja excel.";
public static final String LOG_PETICIONESVACACIONESVACIO = "Generación vacia.";





}