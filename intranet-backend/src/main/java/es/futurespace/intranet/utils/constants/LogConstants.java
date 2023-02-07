package es.futurespace.intranet.utils.constants;

/**
 * Constantes para el formato de los logs
 */
public class LogConstants {

    private LogConstants() {}

    ////////////////////  \\\\\\\\\\\\\\\\\\\\\\\
    // Formato log.info para los log
    public static final String LOG_INFO = "[{}] {} -";
    // Formato log.debug para los log debug
    public static final String LOG_DEBUG_IN = "[{}] {}";
    // Formato log.error para los log error response
    public static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    // Formato log.info para los finally
    public static final String FINALLY_RESPONSE = "[{}] Response {}";
    // Formato para peticiones ([usuario] método ruta respuesta
    public static final String LOG_REQUEST = "[{}] {} {} {} - {}ms";

    // Formato error.log para los error logs
    public static final String ERROR_LOG = "[{}] - {}";
    // Formato error.log para los errores de conexión con la raspberry
    public static final String ERROR_LOG_RASPBERRY_CONNECTION = "[{}] Failed connection to Raspberry access control from {}. Error {}";
    // Formato error.log para los errores de emails
    //public static final String ERROR_LOG_SENDING_EMAIL = "[{}] Unable to send error mail to {}";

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
    public static final String LOG_MAIL_OVEREXERTION_DAYS_SOLICITUD = "[{}] Preparing to send overexertion days email [{}]";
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
    public static final String LOG_ERROR_GET_LIST_DOCS = "[{}] Error getting list of documents for {}";
    public static final String LOG_ERROR_GET_LIST_VIDEOS = "Error getting list of videos for {}";

    public static final String LOG_DOCUMENT_NOT_FOUND = "[{}] Document not found. Send ID:{}";
    public static final String LOG_ERROR_GET_URL = "[{}] Error getting url{}";

    public static final String LOG_ERROR_IDVIDEO_NULL = "[{}] ID Video is null{}";
    public static final String LOG_ERROR_VIDEO_NOT_FOUND = "[{}] Video to delete not found. Send ID:{}";

    //EmDatosServiceImpl
    public static final String LOG_ERROR_INICIO_FALLIDO = "*****  [{}]Numero de inicios de sesion fallidos: {}  *****";
    public static final String LOG_ERROR_BLOQUEO_CUENTA = "***** [{}] Se le ha bloqueado la cuenta al usuario {} hasta el {} " +
            "por superar el numero de inicios de sesion permitidos *****";
    public static final String LOG_ERROR_CONTADOR_FALLOS = "***** [{}] El usuario {} tiene la cuenta bloqueada, numero de inicios de sesion fallidos: {}";
    public static final String LOG_ERROR_USER_NOT_EXIST = "[{}] El usuario {} no existe en la base de datos: {}";
    public static final String LOG_ERROR_CRED_FALLO = "[{}] Credenciales incorrectas {} ****";
    public static final String LOG_INFO_CUENTA = "***** [{}] El usuario {} tiene la cuenta habilitada {} *****";


    //FichajeOnlineServiceImpl
    public static final String LOG_ERROR_UNRECOGNIZED = " [{}] Unrecognized check out type {}";
    public static final String LOG_EMPLOYEE_IDCIA_CONNECT = "[{}] Employee with idCia:{} is already connected";
    public static final String LOG_EMPLOYEE_IDCIA_DISCONNECT = "[{}] Employee with idCia:{} is already disconnected";
    public static final String LOG_EMPLOYEE_IDCIA_PAUSED = "[{}] Employee with idCia:{} is already paused";
    public static final String LOG_IDCIA_LAST_CHECK ="[{}] Getting last check out of employee with idCia: {}";
    public static final String LOG_IDCIA_CHECKOUT ="[{}] Getting check out of employee with idCia: {}";
    public static final String LOG_IDCIA_FIRST_CONNECT ="[{}] - No previous online check out, first connection";
    public static final String LOG_TIME_PAUSED ="[{}] getTimesPause";
    public static final String LOG_FICHAJES_ID ="[{}] Poniendo fichajes de id {}";
    public static final String LOG_PUT_HORAS_TOTALES ="[{}] Poniendo Horas Totales de id {}";
    public static final String LOG_LIST_REPEAT_ITEMS ="[{}]The list has repeated items. Throwing {}";
    public static final String LOG_DATE_NOT_NULL ="[{}]Date can't be null: startDate {}; endDate {}. Throwing {}";
    public static final String LOG_START_DATE ="[{}]Start date cannot be after or equal end date: startDate {}; endDate {}. Throwing {}";
    public static final String LOG_START_DATE2 ="[{}]Start date cannot be after end date: startDate {}; endDate {}. Throwing {}";

    //FichajesCron
    public static final String LOG_HORAS_TOTAL = "[{}] Inicio cálculo de horas totales";
    public static final String LOG_CRON_DELETE = "[{}] Started cron for delete expired temporal cards";
    public static final String LOG_CRON_DELETE2 = "[{}] Started cron for delete discharged employees cards";
    public static final String LOG_CRON_CHECK = "[{}] Started cron for check that the cards are correctly registered in the rapsberrys";
    public static final String LOG_CRON_ACCESS = "[{}] Started cron for get access logs registered in the raspberries";
    public static final String LOG_CRON_CHECK_LOG = "[{}] Started cron to check employee login time";
    public static final String LOG_CRON_FINISH = "[{}] Finished cron to check employee login time";

    //GestionTarjetasServiceImpl
    public static final String LOG_CONTROL_ACCESS = "[{}] The access control module {} has not completed the operation correctly. Error {}";
    public static final String LOG_EXTERNAL_CARD = "[{}] createExternalCard";
    public static final String LOG_EMPLOYEE_CARD = "[{}] createTemporaryEmployeeCard";
    public static final String LOG_CARD_BAJA = "[{}] Tarjeta con id[{}] dada de baja. Usuario_modificacion=[{}], fechaBaja=[{}]";
    public static final String LOG_CARD_REGISTRADA = "[{}] Tarjeta permanente con id[{}] para el usuario con código [{}] se ha registrado";
    public static final String LOG_CARD_REMOVE = "[{}] Card removed successfully";
    public static final String LOG_CARD_NOT_NULL = "[{}] El campo tarjeta no puede ser null. Lanzando {}";
    public static final String LOG_EXTERNAL_UDER_EXIST = "[{}] Usuario Externo con tarjeta {} ya existe. Lanzando {}";
    public static final String LOG_EXTERNAL_UDER_NOT_EXIST = "[{}] Usuario externo con tarjeta {} no existe. Id [{}] no encontrado. Lanzando {}";
    public static final String LOG_SERVER_NOT_DELETE = "[{}] The server could not delete the user's card, status code : {}";
    public static final String LOG_CARD_FAILED_DELETE = "[{}] Failure to connect to the server to delete the card";
    public static final String LOG_COMMUNICATION = "[{}] The status code of the communication has been the : {}";
    public static final String LOG_OBTAINED = "[{}] Logs successfully obtained";
    public static final String LOG_SERVER_NOT_DATA = "[{}] The server could not get log data, status code : {}";
    public static final String LOG_FAILED = "[{}] Failure complete the operation";
    public static final String LOG_EMPLOYEE_DISCHARGED= "[{}] The employee with code {} has been discharged and has an active card.";
    public static final String LOG_CARD_USER =  "[{}] The employee with code {} has been discharged and has an active card.";
    public static final String LOG_INFO_STATUS_CODE =  "[{}] The status code of the communication with the access control in {} was {}";
    public static final String LOG_ERROR_JSON =  "[{}] Error when parsing JSON to AcessCard";
    public static final String LOG_ERROR_GET_LIST_CARD =  "[{}] Error getting list of cards";
    public static final String LOG_ERROR_GET_LIST_CARD2 =  "[{}] Error getting list of cards from Raspberry";
    public static final String LOG_ERROR_LIST_EXTERNAL_USER =  "[{}] Error getting list of external users";
    public static final String LOG_INFO_DELETE_EMPLOYEE =  "[{}] Deleting permanent employee card while the temporary card is active for employee with id: {}";
    public static final String LOG_INFO_DELETE_EXTERNAL_USER =  "[{}] Deleting external user card for employee with id: {}";
    public static final String LOG_INFO_DELETE_EXTERNAL_USER2 =  "[{}] Deleting external user card with user code: {}";
    public static final String LOG_INFO_DELETE_EXTERNAL_USER_ERROR =  "[{}] Error deleting external user card";
    //public static final String LOG_INFO_UPDATE_TARJETAS =  "[{}] - updated acTarjetas ";
    public static final String LOG_INFO_REGISTER_CARD =  "[{}] Registering permanent user card with id: {} for employee with code: {}";
    public static final String LOG_INFO_REMOVE_CARD =  "[{}] Request to remove card from Raspberry: {} with user: {} and card: {}";
    public static final String LOG_INFO_STATUS_CODE2 =  "[{}] The status code of the communication has been the : {}";
    public static final String LOG_CARD_REGISTER = "[{}] Card registered successfully";
    public static final String LOG_CARD_NOT_USER = "[{}] The server could not register the user's card, status code: {}";
    public static final String LOG_FAILURE_CONNECT = "[{}] Failure to connect to the server to register the card";
    public static final String LOG_INFO_CARD_MODIFY = "[{}] Request to modify card from Raspberry: {} with user: {} and card: {}";
    public static final String LOG_CARD_MODIFY = "[{}] Card modified successfully";
    public static final String LOG_FAILURE_CONNECT2 = "[{}] Failure to connect to the server to modify the card";
    public static final String LOG_INFO_GET_ACCESS = "[{}] Request to get access log from: {}";
    public static final String LOG_ERROR_JSON2 =  "[{}] Error when parsing JSON to AcessLog";
    public static final String LOG_INFO_CARD_NOT_EXPIRED =  "[{}] There is not expired card to delete";
    public static final String LOG_ERROR_MOD_TEMPORAL_CARD =  " [{}] ERROR when modifying the temporal card of the user with code: {} in {} access control";
    public static final String LOG_ERROR_DEL_TEMPORAL_CARD =  " [{}] ERROR when deleting the temporal card of the user with code: {} in {} access control";
    public static final String LOG_INFO_CARD_DISABLE =  " [{}] Card with code {} will be disabled";
    public static final String LOG_INFO_DATABASE =  "[{}] There is no information about last signs dump date in database";
    public static final String LOG_FBAJA_ANTERIOR =  "[{}] La fecha de baja no puede ser anterior a la fecha actual. Lanzando {}";
    public static final String LOG_FBAJA_ANTERIOR_FALTA = "[{}] La fecha de baja no puede ser anterior a la fecha de alta. Lanzando {}";
    public static final String LOG_CARD_TEMPORAL =  "[{}] La tarjeta temporal {} ya existe. Lanzando {}";
    public static final String LOG_CARD_INV_LESS =  "[{}] El campo tarjeta de la tarjeta invitado no puede exceder 50 caracteres. Lanzando {}";
    public static final String LOG_CARD_DESC_LESS =  "[{}] El campo descripción de la tarjeta invitado no puede exceder 100 caracteres. Lanzando {}";

    //IaPeriodoImputacionesServiceImpl
    public static final String LOG_NOT_ADMIN_ROLE = "[{}] - User has not admin role";

    public static final String LOG_NOT_MANAGER_ROLE = "[{}] - User has not manager role";
    public static final String LOG_NOT_RT_ROLE = "[{}] - User has not rt role or admin role";
    public static final String LOG_NOT_ADMIN_MAN_ROLE = "[{}] - User has not manager role or admin role";
    public static final String LOG_NOT_VALIDATOR_ROLE = "[{}] - User has not validator role or admin role";
    public static final String LOG_SET_MESSAGE = "[{}] CRON - setMessageToManagersOfFirstDayValidation";
    public static final String LOG_NOT_RC_ROLE = "[{}] - User has not RC role";
    public static final String LOG_NOT_PL_ROLE ="[{}] - User has not PL role or validator role or admin role";
    public static final String LOG_WITHOUT_MANAGER_OR_ADMIN_ROLE = "[{}] - User has not manager role or admin role ";
    public static final String LOG_ERROR_IA_PERIOD_END = "[{}] El periodo de validación de IAs se ha acabado.";
    public static final String LOG_ERROR_IA_VALIDACION = "[{}] La petición se encuentra dentro del periodo de validación.";
    public static final String LOG_ERROR_NOT_EXIST = "[{}] No existe.";
    public static final String LOG_ERROR_NOT_FESTIVE = "[{}] No es día festivo o future.";
    public static final String LOG_INFO_COONTADOR_IMP = "[{}] Número de imputaciones que pasan a pendiente de validación: {} ";
    public static final String LOG_INFO_ACT_REGISTROS = "[{}] Número de registros actualizados: {} ";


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
    public static final String LOG_NOT_IMP_ID="[{}] no puede imputar al usuario con id ";
    public static final String LOG_UPDATE_IMP_PROJECT="[{}] Actualizando el estado de la imputación al proyecto [{}] con id=[{}]. Lanzando {}";
    public static final String LOG_CONTADOR_MESES="[{}] Número de meses de diferencia: {}";
    public static final String LOG_FECHAS_CONSULTA="[{}] fechas de consulta: {}";
    public static final String LOG_INVALID_START="[{}] invalid start week day: {}";

    //AlarmaPeriodicaManager

    public static final String LOG_ALARMA_PERIODICA = "[{}] Lista de alarmas periodicas activas encendidas con size: {}" ;
    public static final String LOG_NOT_ALARMA = "[{}] No hay alarmas activas";
    public static final String LOG_ALARMA_ESTADO= "[{}] Estado de la alarma {}: {}";
    public static final String LOG_ALARMA_ENVIO= "[{}] \t\tEl proximo envio de \"{}\" {} se realizara el {}/{}/{} a las {}:{}";
    public static final String LOG_ERROR_INTERRUMP= "[{}] Interrumpido!";
    public static final String LOG_ALARMA_ACTIVE= "[{}] Activando alarma [{}]";
    public static final String LOG_EJEC_QUERY= "[{}] Query que se ejecutará: [{}]";
    public static final String LOG_INFO_RES_QUERY= "[{}] Resultado de la query: [{}]";
    public static final String LOG_INFO_MAIL= "[{}] El mail recordatorio se enviará a los siguientes destinatarios: ";
    public static final String LOG_INFO_INT_EXCEPCION= "[{}] Intranet Exception";
    public static final String LOG_INFO_EXCEPCION= "[{}] Exception";
    public static final String LOG_ALARMA_FINAL= "[{}] alarma de finalización de proyecto";
    public static final String LOG_FINAL_PROJECT= "[{}] Finalizacion de Proyecto";
    public static final String LOG_ALARMA_VACIA= "[{}] Alarma no contiene oferta y/o pedido";
    public static final String LOG_ALARMA_AVISO= "[{}] Alarma 1er Aviso Valid. - JP/Val";
    public static final String LOG_ALARMA_AVISO2= "[{}] Alarma último Aviso Valid. - JP/Val";
    public static final String LOG_INFO_RECORDATORIO= "[{}] Mandando recordatorio a {}";
    public static final String LOG_INFO_MAIL2= "[{}] Enviado correctamente mail recordatorio rellenar IA a: {}";
    public static final String LOG_INFO_MAIL_CONTADOR= "[{}] numero de mails enviados: {}";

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
    public static final String LOG_ALARMA_DELETE = "[{}] Eliminando alarma con id {}";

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
    public static final String LOG_ERROR_THREAD_NOT_EXIST= "[{}] Thread con nombre {} no existe, lanzando {}";
    public static final String LOG_ALARMA_NOT_FOUND= "[{}] Alarma con id {} no encontrada, lanzando {}";

    //EmpleadosServiceImp
    public static final String LOG_EJECUACION_SIZE= "[{}] unidadEjecucionActiveList.size = {}";
    //public static final String LOG_EMPLOYEE_SIZE= "[{}] empleados.size = {}";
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
    public static final String LOG_ERROR_GET_LIST = "[{}] Error getting list of employees";
    public static final String LOG_ERROR_GET_LIST2 = "[{}] Error getting list of employees with position id:{}";
    public static final String LOG_ERROR_GET_LIST3 = "[{}] Error getting list of employees with role id: [{}]";
    public static final String LOG_INFO_CREATE_EMPLOYEE = "[{}] Employee created";
    public static final String LOG_ERROR_EMPLOYEE_NOT_FOUND = "[{}] employee not found. Send ID:{}";
    public static final String LOG_ERROR_COMPANY_EXIST = "[{}] employee company id:{} already exists";
    public static final String LOG_ERROR_COMPANY_ID_FREE = "[{}] the company id: {} is free";
    public static final String LOG_ERROR_GET_IDCIA = "[{}] Error getting idCiaEmpleado by idCiaManager";
    public static final String LOG_ERROR_USER_NOT_LOQ = "[{}] Usuario no logueado";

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
    //public static final String LOG_FAX_LESS  = "[{}] El campo fax del cliente no puede exceder 12 caracteres. Lanzando {}";
    public static final String LOG_WEB_LESS  = "[{}] El campo web del cliente no puede exceder 100 caracteres. Lanzando {}";
    public static final String LOG_INFO_CREATE_CLIENT  = "[{}] - created cliente with idCliente:{}";
    public static final String LOG_INFO_UPDATE_CLIENT  = "[{}] - updated cliente ";

    //CompañiaServiceImpl
    public static final String LOG_NOMBRE_COMPANIA_NOTNULL  = "[{}] El campo nombre de la compañia no puede ser null. Lanzando {}";
    public static final String LOG_COMPANIA_EXIST  = "[{}] Compañía con nombre {} ya existe. Id [{}] encontrado. Lanzando {}";
    public static final String LOG_INFO_UPDATE_COMPANY  = "[{}] - updated company ";
    public static final String LOG_INFO_CREATE_COMPANY  = "[{}] - created compania with nombreCompania:{}";

    public static final String LOG_COMPANIAS_SIZE  = "[{}] allCompanias.size = {}";

    //CompromisosServiceImpl
    public static final String LOG_COMPROMISOS_SIZE  = "[{}] allCompromisos.size = {}";

    public static final String LOG_COMPROMISOS_ACTIVOS_SIZE  = "[{}] compromisosActivosList.size = {}";
    public static final String LOG_COMPROMISOS_SEARCH  = "[{}] Buscando compromiso con nombre=[{}]";
    public static final String LOG_COMPROMISOS_NOMBRE_EXIST  = "[{}] compromiso con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_CT_COMPROMISOS  = "[{}] CtCompromisos = {}";
    public static final String LOG_UPDATE_ID_COMPROMISOS  = "[{}] Actualizando compromiso con id[{}]";
    public static final String LOG_CTCOMPROMISOS_NOT_EXIST  = "[{}] Trying to update non existent CtCompromisos. Throwing {}";
    public static final String LOG_COCOMPANIAS_NOT_EXIST  = "[{}] Trying to update non existent CoCompanias. Throwing {}";

    public static final String LOG_CTCOMPROMISOS_TRY_BAJA_ID  = "[{}] Intentando dar de baja una CtCompromisos con id[{}] no existente. Lanzando {}";
    public static final String LOG_COCOMPANIA_TRY_BAJA_ID  = "[{}] Intentando dar de baja una CoCompania con id[{}] no existente. Lanzando {}";

    public static final String LOG_CTCOMPROMISOS_BAJA_ID  = "[{}] Dando de baja CtCompromisos con id[{}]";
    public static final String LOG_COCOMPANIA_BAJA_ID  = "[{}] Dando de baja CoCompania con id[{}]";

    public static final String LOG_CTCOMPROMISOS_BAJA  = "[{}] CtCompromisos con id[{}] dada de baja. idCiaUsuarioBaja=[{}], fBaja=[{}]";
    public static final String LOG_COCOMPANIA_BAJA  = "[{}] CoCompania con id[{}] dada de baja. idCiaUsuarioBaja=[{}], fBaja=[{}]";
    public static final String LOG_UPDATE_ID_COMPANIAS  = "[{}] Actualizando companias con id[{}]";

    public static final String LOG_CTCOMPROMISOS_ALTA  = "[{}] CtCompromisos con id[{}] dada de alta. idCiaUsuarioALta=[{}], fAlta=[{}]";
    public static final String LOG_COCOMPANIAS_ALTA  = "[{}] CoCompanias con id[{}] dada de alta. idCiaUsuarioALta=[{}], fAlta=[{}]";

    public static final String LOG_COMPROMISOS  = "[{}] compromiso = ";
    public static final String LOG_COMPROMISOS_ID_NULL  = "[{}] compromiso con id[{}] = null. Lanzando {}";
    public static final String LOG_NOMBRE_VALID  = "[{}] Validando nombre [{}]";
    public static final String LOG_NOMBRE_NOT_ESPECIFICADO  = "[{}] El campo nombre no esta especificado. Lanzando {}";
    public static final String LOG_NOMBRE_MORE_EXT  = "[{}] El campo nombre supera la longitud maxima establecida. Lanzando {}";
    public static final String LOG_ID_VALID  = "[{}] Validando id [{}]";
    public static final String LOG_ID_LESS  = "[{}] El campo id no puede ser menor que 0. Lanzando {}";
    public static final String LOG_INFO_CREATE_COMP  = "[{}] Creando compromiso";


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
    public static final String LOG_INFO_UPDATE_CUENTABAN  = "[{}] CuentaBancariaServiceImpl-updateCuentaBancaria - ";
    public static final String LOG_INFO_UPDATE_EMPLOYEES  = "[{}] REST request to update an employees nCuenta : ";
    public static final String LOG_INFO_ENCRYPT_CUENTABAN  = "[{}] encriptarCuentaBancariaBBDD ";
    public static final String LOG_ERROR_ENCRYPT_CUENTABAN  = "[{}] error al encriptar ";
    public static final String LOG_INFO_DESENCRYPT_CUENTABAN  = "[{}] desencriptarCuentaBancariaBBDD ";
    public static final String LOG_ERROR_DESENCRYPT_CUENTABAN  = "[{}] error al desencriptarCuentaBancariaBBDD";
    public static final String LOG_INFO_CREATE_CLAVE  = "[{}] crearClaveCifradoBBDD ";
    public static final String LOG_ERROR_CREATE_CLAVE  = "[{}] error al crear clave de encriptación ";
    public static final String LOG_INFO_ENCRYPT_CUENTABAN_FRONT  = "[{}] encriptarCuentaBancariaFront ";


    //EstadoOfertaServiceImpl
    public static final String LOG_ESTADOS_NOMBRE_EXIST  = "[{}] Estado con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_UPDATE_CTESTADO= "[{}] Trying to update non existent CtEstadoOferta. Throwing {}";
    public static final String LOG_CTESTADOOFERTA= "[{}] CtEstadosOferta = {}";

    public static final String LOG_UPDATE_ID_ESTADOS_OFERTA  = "[{}] Actualizando estados oferta con id[{}]";
    public static final String LOG_CT_ESTADOS_OFERTA_ALTA  = "[{}] CtEstadosOferta con id[{}] dada de alta. idCiaUsuarioALta=[{}], fAlta=[{}]";
    public static final String LOG_CT_ESTADOS_OFERTA_NOT_EXIST  = "[{}] Trying to update non existent CtEstadosOferta. Throwing {}";

    public static final String LOG_TRY_BAJA_CTESTADOOFERTA= "[{}] Intentando dar de baja un CtEstadosOferta con id[{}] no existente." +
            " Lanzando {}";
    public static final String LOG_BAJA_CTESTADOOFERTA= "[{}] Dando de baja CtEstadosOferta con id[{}]";
    public static final String LOG_BAJA_CTESTADOPROYECTO= "[{}] CtEstadosProyecto con id[{}] dada de baja. idCiaUsuarioBaja=[{}], fBaja=[{}]";
    public static final String LOG_CTESTADOOFERTA_ID_NOTNULL= "[{}] El id del estado de oferta no puede ser null. Lanzando {}";
    public static final String LOG_CTESTADOOFERTA_NOMBRE_NOTNULL= "[{}] El nombre del estado de oferta no puede ser null. Lanzando {}";
    public static final String LOG_CTESTADOOFERTA_NOMBRE_LESS= "[{}] El nombre del estado de oferta no puede exceder 50 caracteres. Lanzando {}";
    public static final String LOG_ESTADOOFERTA_NOT_EXIST= "[{}] Estado de oferta con id[{}] no existe. Lanzando {}";
    public static final String LOG_ESTADOOFERTA_EXIST= "[{}] Estado de oferta con nombre {} ya existe. Lanzando {}";
    public static final String LOG_INFO_CREATE_ESTADOOFERTA= "[{}] - created estado oferta";
    public static final String LOG_BUG_CREATE_ESTADOOFERTA= "[{}] Creando estado oferta...";

    //EstadosProyectoServiceImpl
    public static final String LOG_ESTADOPROYECTO_SEARCH= "[{}] Buscando estado proyecto  con nombre=[{}]";
    public static final String LOG_ESTADOPROYECTO_EXIST= "[{}] Estado proyecto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_CTESTADOPROYECTO= "[{}] CtEstadosProyecto = {}";
    public static final String LOG_CT_ESTADOS_PROYECTO_ALTA  = "[{}] CtEstadosProyecto con id[{}] dada de alta. idCiaUsuarioALta=[{}], fAlta=[{}]";
    public static final String LOG_CT_ESTADOS_PROYECTO_NOT_EXIST  = "[{}] Trying to update non existent CtEstadosProyecto. Throwing {}";

    public static final String LOG_UPDATE_ID_ESTADOS_PROYECTO  = "[{}] Actualizando estados proyecto con id[{}]";

    public static final String LOG_UPDATE_CTESTADOPROYECTO= "[{}] Trying to update non existent CtEstadosProyecto. Throwing {}";
    public static final String LOG_TRY_BAJA_CTESTADOPROYECTO= "[{}] Intentando dar de baja un CtEstadosProyecto con id[{}] no existente." +
            " Lanzando {}";
    public static final String LOG_BAJA_CTESTADOPROYECTO2= "[{}] Dando de baja CtEstadosProyecto con id[{}]";
    public static final String LOG_CTESTADOPROYECTO_LESS= "[{}] EstadosProyecto con nombre[{}] demasiado largo. Nombre no puede conetener mas de 50 caracteres. Lanzando {}";
    public static final String LOG_CTESTADOPROYECTO_EXIST= "[{}] estadosProyecto con nombre[{}] ya existe. Lanzando {}";
    public static final String LOG_DEBUG_CREATE_ESTADOPROYECTO= "[{}] Creando estado proyecto...";

    //ProbabilidadesVentaServiceImpl
    public static final String LOG_PROBVENTA_IDNULL= "[{}] probabilidades venta con id[{}] = null. Lanzando {}";
    public static final String LOG_PROBVENTA_PROBEXIST= "[{}] probabilidad venta con probabilidad[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_TRY_BAJA_TIPOPROYECTO= "[{}] Intentando dar de baja un Tipo Proyecto con id[{}] no existente. Lanzando {}";
    public static final String LOG_PROB_NOT_ESPECIFICADO  = "[{}] El campo probabilidad no esta especificado. Lanzando {}";
    public static final String LOG_PROB_MORE  = "[{}] El campo probabilidad esta por encima de 100. Lanzando {}";
    public static final String LOG_INFO_DISCHARGE_PROB= "[{}] - discharged probabilidad";
    public static final String LOG_INFO_UPDATE_PROB= "[{}] - updated probabilidad";
    public static final String LOG_UPDATE_ID_PROB_VENTAS  = "[{}] Actualizando probabildad de ventas con id[{}]";
    public static final String LOG_CT_PROB_VENTAS_ALTA  = "[{}] CtProbabilidadesVenta con id[{}] dada de alta. idCiaUsuarioALta=[{}], fAlta=[{}]";
    public static final String LOG_CT_PROB_VENTAS_NOT_EXIST  = "[{}] Trying to update non existent CtProbabilidadesVenta. Throwing {}";
    public static final String LOG_ACTIVAR_PROBABILIDAD_VENTA = "[{}] {} -  activar de probabilidad de venta";

    public static final String LOG_INFO_CREATE_PROB= "[{}] - created probabilidad";


    //PuestosServiceImpl
    public static final String LOG_UPDATE_ID_PUESTOS  = "[{}] Actualizando puestos con id[{}]";
    public static final String LOG_CT_PUESTOS_ALTA  = "[{}] CtPuestos con id[{}] dada de alta. idCiaUsuarioALta=[{}], fAlta=[{}]";
    public static final String LOG_CT_PUESTOS_NOT_EXIST  = "[{}] Trying to update non existent CtPuestos. Throwing {}";

    public static final String LOG_PUESTO_EXIST  = "[{}] puesto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_PUESTO_SIZE  = "[{}] puestosList.size = {}";
    //public static final String LOG_PUESTO  = "[{}] puestos = ";
    //public static final String LOG_PUESTO_IDNULL  = "[{}] puestos con id[{}] = null. Lanzando {}";
    public static final String LOG_PUESTO_SEARCH  = "[{}] Buscando puestos con nombre=[{}]";
    public static final String LOG_CTPUESTO  = "[{}] CtPuestos = {}";
    public static final String LOG_UPDATE_PUESTO  = "[{}] Actualizando puestos con id[{}]";
    public static final String LOG_IDCIA_MODIF  = "[{}] idCia Usuario Modificacion[{}]";
    public static final String LOG_ID = "[{}] id[{}]";
    public static final String LOG_TRY_BAJA_CTPUESTO= "[{}] Intentando dar de baja un CtPuestos con id[{}] no existente. Lanzando {}";
    public static final String LOG_BAJA_CTPUESTO= "[{}] Dando de baja CtPuestos con id[{}]";
    public static final String LOG_BAJA_CTPUESTO2= "[{}] CtPuestos con id[{}] dada de baja. Usuario_modificacion=[{}], fBaja=[{}]";
    public static final String LOG_EMPLEADO_PUESTO= "[{}] El id del empleado con este puesto asignado es: {}";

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
    public static final String LOG_INFO_DELETE_SECTOR= "[{}] - deleted sector with idSector:{}";
    public static final String LOG_INFO_UPDATE_SECTOR= "[{}] - updated sector with idSector:{}";
    public static final String LOG_UPDATE_ID_SECTOR  = "[{}] Actualizando sectores con id[{}]";
    public static final String LOG_ACTIVAR_SECTOR  = "[{}] CtSectores con id[{}] dada de activar. idCiaUsuarioALta=[{}], fAlta=[{}]";
    public static final String LOG_CT_SECTORES_NOT_EXIST  = "[{}] Trying to update non existent CtSectores. Throwing {}";

    public static final String LOG_INFO_CREATE_SECTOR= "[{}] - created sector with nombre:{}";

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
    public static final String LOG_TIPODESAROLLO_NOMBRENULL= "[{}] tipoDesarrollo con nombre[{}] = null. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_NOT_EXIST= "[{}] tipo de desarrollo con nombre[{}] no existe. nombre no puede ser null. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_LESS= "[{}] tipo de desarrollo con nombre[{}] demasiado largo. nombre no puede conetener mas de 50 caracteres. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_NOT_EXIST2= "[{}] tipo de desarrollo con nombre[{}] no existe. id no puede ser null. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_NOT_EXIST3= "[{}] tipo de desarrollo con nombre[{}] no existe. id[{}] No encontrado. Lanzando {}";
    public static final String LOG_TDESAROLLO_NOMBRE_EXIST= "[{}] tipo de desarrollo con nombre[{}] ya existe. id[{}] Encontrado. Lanzando {}";

    //TipoGestorDocumentacionServiceImpl
    public static final String LOG_TGESTDOC_SIZE= "[{}] tiposGestorDocumentacionList.size = {}";

    //TiposDesarrolloServiceImplm
    public static final String LOG_CTTIPOSDESARROLLO_ALTA  = "[{}] CtTiposDesarrollo con id[{}] dada de alta. idCiaUsuarioAlta=[{}], fAlta=[{}]";
    public static final String LOG_CTTIPOSDESARROLLO_NOT_EXIST  = "[{}] Trying to update non existent CtTiposDesarrollo. Throwing {}";

    //TiposActividadServiceImpl
    public static final String LOG_TACTIV_SEARCH= "[{}] Buscando ctTiposActividad con nombre=[{}]";
    public static final String LOG_TACTIV_EXIST= "[{}] tipo de actividad con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_CT_TACTIV= "[{}] CtTiposActividad = {}";
    //public static final String LOG_TIPOSACTIVIDAD_ALTA  = "[{}] CtTiposActividad con id[{}] dada de alta. idCiaUsuarioAlta=[{}], fAlta=[{}]";
    public static final String LOG_TIPOACTIVIDAD_NOT_EXIST  = "[{}] Trying to update non existent CtTiposActividad. Throwing {}";
    public static final String LOG_UPDATE_TACTIV_ID= "[{}] Actualizando ctTiposActividad con id[{}]";
    public static final String LOG_TRY_BAJA_TACTIV= "[{}] Intentando dar de baja un ctTiposActividad con id[{}] no existente. Lanzando {}";
    public static final String LOG_BAJA_TACTIV= "[{}] Dando de baja ctTiposActividad con id[{}]";
    public static final String LOG_BAJA_TACTIV_MOD= "[{}] ctTiposActividad con id[{}] dada de baja. Usuario_modificacion=[{}], fBaja=[{}]";
    public static final String LOG_CT_TACTIV_SIZE= "[{}] ctTiposActividadList.size = {}";
    public static final String LOG_CT_TACTIV_IDNULL= "[{}] ctTiposActividad con id[{}] = null. Lanzando {}";
    public static final String LOG_CT_TACTIV_EXIST= "[{}] ctTiposActividad con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_DEBUG_GET_IQA= "[{}] REST request to get all IQA";
    public static final String LOG_DEBUG_GET_IQA_FUTURE= "[{}] REST request to get all IQA Future";
    public static final String LOG_DEBUG_GET_IQA_FUTURE2= "[{}] REST request to get all IQA Future Largo Plazo";

    //TiposProyectoServiceImpl
    public static final String LOG_CT_TPROYECTO_SIZE= "[{}] ctTiposProyectoList.size = {}";
    public static final String LOG_TPROYECTO= "[{}] tipo proyectos = ";
    public static final String LOG_TPROYECTO2= "[{}] Tipo Proyecto = {}";
    public static final String LOG_TPROYECTO_IDNULL= "[{}] tipos de proyectos con id[{}] = null. Lanzando {}";
    public static final String LOG_TPROYECTO_SEARCH= "[{}] Buscando tipos de proyectos con nombre=[{}]";
    public static final String LOG_TPROYECTO_EXIST= "[{}] tipo proyecto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}";
    public static final String LOG_TPROYECTO_UPDATE= "[{}] Actualizando Tipo de Proyecto con id[{}]";
    public static final String LOG_TPROYECTO_TRY_BAJA= "[{}] Intentando dar de baja un Tipo Proyecto con id[{}] no existente. Lanzando {}";
    public static final String LOG_TPROYECTO_BAJA= "[{}] Dando de baja Tipo Proyecto con id[{}]";
    public static final String LOG_TPROYECTO_BAJA_MOD= "[{}] tipos de proyectos con id[{}] dada de baja. Usuario_modificacion=[{}]";

    //UbicacionesServiceImpl
    public static final String LOG_GET_UBICACION= "[{}] getAll Paises y Provincias";
    public static final String LOG_UBICACION= "[{}] ubicaciones = {}";
    //public static final String LOG_GET_PAISES= "[{}] getAll Paises";
    //public static final String LOG_PAISES= "[{}] paisesList = {}";
    //public static final String LOG_GET_PROVINCIAS= "[{}] getAll Provincias";
    //public static final String LOG_PROVINCIAS= "[{}] provinciasList = {}";

    //UnidadesEjecicionServiceImpl
    public static final String LOG_UNEJEC_SEARCH= "[{}] Buscando unidadEjecucion con nombre=[{}]";
    public static final String LOG_UNEJEC_EXIST= "[{}] Unidad de Ejecucion con nombre[{}] ya existe. Lanzando {}";
    public static final String LOG_UNEJEC_DIRECTOR= "[{}] La unidad de ejecucion [{}] debe incluir un director. Lanzando {}";
    public static final String LOG_UNEJEC_TRY_UPDATE= "[{}] Trying to update non existent CtUnidadesEjecucion. Throwing {}";
    public static final String LOG_UNEJEC_UPDATE= "[{}] Actualizando unidadEjecucion con id[{}]";
    public static final String LOG_UNEJEC_SIZE= "[{}] unidadEjecucion.size = {}";
    public static final String LOG_COMPROBAR_ROL= "[{}] Comprobando si el usuario tiene rol ADMIN [{}]";
    public static final String LOG_UNEJEC= "[{}] {} - unidadesEjecucion [{}]";
    public static final String LOG_UNEJEC2= "[{}] unidadEjecucion = ";
    public static final String LOG_UNEJEC_IDNULL= "[{}] unidadEjecucion con id[{}] = null. Lanzando {}";
    public static final String LOG_ID_UNEJEC_SIZE= "[{}] idsUnidadEjecucion.size = {}";
    public static final String LOG_UNDS_EJEC_SIZE= "[{}] unidadesEjecucion.size = {}";
    public static final String LOG_UNDS_EJEC_IDNULL= "[{}] unidadesEjecucion con id[{}] = null. Lanzando {}";
    public static final String LOG_UNDS_EJEC_TRY_BAJA= "[{}] Intentando dar de baja una CtUnidadesEjecucion con id[{}] no existente. Lanzando {}";
    public static final String LOG_UNDS_EJEC_BAJA= "[{}] Dando de baja CtUnidadesEjecucion con id[{}]";
    public static final String LOG_UNDS_EJEC_BAJA_MOD= "[{}] CtUnidadesEjecucion con id[{}] dada de baja. Usuario_modificacion=[{}], fBaja=[{}]";
    public static final String LOG_EMPLOYEE_ADMIN_RCS= "[{}] - Employee has admin role and can see all projects and RCs";
    public static final String LOG_GET_RC_ACTIVE_PROJECT="[{}] - Getting RCs from active projects";
    public static final String LOG_GET_RC_ALL_PROJECT= "[{}] - Getting RCs from all projects";
    public static final String LOG_GET_RC_ACTIVE_PROJECT_USER="[{}] - Getting RCs from active projects for this user";
    public static final String LOG_GET_RC_ALL_PROJECT_USER= "[{}] - Getting RCs from all projects for this user";

    //ValoresServiceImpl
    public static final String LOG_VALORES_SIZE= "[{}] valores.size = {}";
    public static final String LOG_CT_VALORES= "[{}] CtValores = {}";
    public static final String LOG_VALORES= "[{}] valores = ";
    public static final String LOG_VALORES_NULL= "[{}] valores con nombre[{}] = null. Lanzando {}";
    public static final String LOG_VALORES_IDNULL= "[{}] valores con id[{}] = null. Lanzando {}";
    public static final String LOG_VALORES_CLAVE= "[{}] valores con clave:{} y tipo:{} = null. Lanzando {}";
    public static final String LOG_VALORES_TIPO_NOT_EXIST= "[{}] valores con tipo[{}] no existe. tipo no puede ser null. Lanzando {}";
    public static final String LOG_VALORES_CLAVE_NOT_EXIST= "[{}] valores con clave[{}] no existe. clave no puede ser null. Lanzando {}";
    public static final String LOG_VALORES_VALOR_NOT_EXIST= "[{}] valores con valor[{}] no existe. Valor no puede ser null. Lanzando {}";
    public static final String LOG_VALORES_DESC_NOT_EXIST= "[{}] valores con descripcion[{}] no existe. descripcion no puede ser null. Lanzando {}";
    public static final String LOG_VALORES_ID_NOT_EXIST= "[{}] valores con id[{}] no existe. id no puede ser null. Lanzando {}";
    public static final String LOG_VALORES_DESC_EXIST= "[{}] Valor con descripcion[{}] ya existe. id[{}] encontrado. Lanzando {}";

    //OficinasService
    public static final String LOG_OFICINA_GETALL= "[{}] Error getting list of offices {}";
    //public static final String LOG_OFICINA_GETOFFICEID ="[{}] Error getting list of offices {}";

    //ProyectosService
    public static final String PROJECTCODE_NOT_EXIST="[{}] - Project with code {} does not exist.";
    public static final String LOG_SAVE_EMPLEADOSEQUIPOTRABAJO =  "[{}] - Saving list of employees assigned as workteam in project {}";
    public static final String LOG_UPDATE_EQUIPOTRABAJO = "[{}] - Updating list of employees assigned as workteam in project {}";
    public static final String LOG_VALIDATEEQUIPOSTRABAJO = "[{}] - Validation of workteam for project {} has been started";
    public static final String LOG_VALIDATEEQUIPOSTRABAJO2 = "[{}] any date is null. Throwing {}";
    public static final String LOG_VALIDATEEQUIPOSTRABAJO3 = "[{}] - Employee with code {} has been discharged an can not be validator for project {}";
    public static final String LOG_VALIDATEEQUIPOSTRABAJO4 = "[{}] - Validation of workteam for project {} has not been passed correctly";
    public static final String LOG_VALIDATEEQUIPOSTRABAJO5 = "[{}] - The RT does not appear in the workteam of the project {}";
    public static final String LOG_VALIDATEIDCIAEMPLEADO = "[{}] idCiaEmpleado is null. Throwing {}";
    public static final String LOG_VALIDATEIDCIAEMPLEADO2 = "[{}] idCiaEmpleado is not valid. Throwing {}";
    public static final String LOG_GETGETSTIONPROYECTOS = "[{}] - Pageable object is null, can not get projects list if null";
    public static final String LOG_QUERYSTRING = "[{}] - Employee has admin role and can see all projects";
    public static final String LOG_QUERYSTRING2 = "[{}] - Employee has RC role, he can see projects where he is RC";
    public static final String LOG_QUERYSTRING3 = "[{}] - Employee has RT role, he can see projects where he is RT";
    public static final String LOG_QUERYSTRING4 = "[{}] - Getting project list";
    public static final String LOG_QUERYSTRING5 ="[{}] - Employee has Director role, he can see all projects";
    public static final String LOG_FILTERACTIVE = "[{}] - Filter by active projects";
    public static final String LOG_EMPTAMORSDM = "[{}] - Employee is TAM or SDM, he can see projects where he is TAM or SDM of client";
    public static final String LOG_NOCODE = "[{}] - No code to apply in filter";
    public static final String LOG_CODE = "[{}] - Filter by code";
    public static final String LOG_FILTER_NAME="[{}] - Filter by name";
    public static final String LOG_NONAME = "[{}] - No name string to apply in filter";
    public static final String LOG_NODATES = "[{}] - No dates selected to filter by {}";
    public static final String LOG_DATES = "[{}] - Filter by {} date";
    public static final String LOG_NOEXECUTION = "[{}] - No execution units selected";
    public static final String LOG_EXECUTION ="[{}] - Filter by execution units";
    public static final String LOG_NOFATHER = "[{}] - No father projects selected";
    public static final String LOG_FATHER = "[{}] - Filter by father projects";
    public static final String LOG_NORTS = "[{}] - No RTs selected";
    public static final String LOG_RTS = "[{}] - Filter by RTs";
    public static final String LOG_NORCS = "[{}] - No RCs selected";
    public static final String LOG_RCS = "[{}] - Filter by RCs";
    public static final String LOG_PARENTPROJECTACTIVE = "[{}] - Getting parent projects from active projects";
    public static final String LOG_PARENTALLPROJECT = "[{}] - Getting parent projects from all projects";
    public static final String LOG_PARENTPROJECTACTIVEUSER = "[{}] - Getting parent projects from active projects for this user";
    public static final String LOG_PARENTPROJECTALLUSER = "[{}] - Getting parent projects from all projects for this user";
    public static final String LOG_EXPORTPROJECTEXCEL = "[{}] - Export project excel";
    public static final String LOG_CONEXION = "[{}] - conexion";
    public static final String LOG_ERRORUSU ="Error al obtener el usuario logado: \t{}";
    public static final String LOG_GUARDARFICHERO="[{}] Tratamos de guardar el fichero";
    public static final String LOG_INTENTARGUARDAR= "[{}] Intentando guardar el fichero:\t{}";
    public static final String LOG_FICHEROCORRECTO="[{}] Fichero creado correctamente";
    public static final String LOG_SFTP="Conexión a SFTP correcta";
    public static final String LOG_SATISFACTORIA="Satisfactoria";
    public static final String LOG_ERRORGUARDAR="[{}] Error al guardar un fichero. \t{}";
    public static final String LOG_SAVEOFERTAPROYECTO="[{}] - saveOfertaFromProyecto";
    public static final String LOG_GETFICHEROOFERTA="[{}] - getFicheroOferta";
    public static final String LOG_FICHERORECUPERADO="[{}]  fichero recuperado tiene {}KB";
    public static final String LOG_FICHERODESCARGADO="[{}] La descarga del fichero {} ha sido correcta";
    public static final String LOG_FICHERONODESCARGADO="No se puede descargar el fichero.\tNo se ha guardado nada aún.";
    public static final String LOG_FICHERONODESCARGADO2="No se puede descargar el fichero.\tNo se ha encontrado el fichero especificado.\n";
    public static final String LOG_FICHERONODESCARGADO3="No se puede descargar el fichero.\tHa ocurrido un error inesperado.\n";
    public static final String LOG_PROYECTOSAVE = " {} - saveAllProyecto - controlOfertas - Iniciando Control de PrOfertas";
    public static final String LOG_PROYECTOSAVE2 =" {} - saveAllProyecto - controlOfertas - Respuesta Control de PrOfertas {}";
    public static final String LOG_PROYECTOSAVE3 =" {} - saveAllProyecto - controlOfertas - Fin Control de PrOfertas";
    public static final String LOG_PROYECTOSAVE4 ="Número de ofertas asociadas al proyecto: {}";
    public static final String LOG_PROYECTOSOFERTAS="Número de proyectos con ofertas: {}";
    public static final String LOG_CRON="[{}] CRON - FechaFin updated";
    public static final String LOG_CRON2="[{}] CRON - setProjectFinalState";
    public static final String LOG_GESTORDOCUMENTAL="[{}] tiposGestorDocumentalList.size = {}";
    public static final String PROJECT_NOT_EXIST = "[{}] - Project with code {} does not exist. Can not get " +
            "its validators";
    public static final String VALIDATION_NOT_PASSED_CORRECTLY = "[{}] - Validation of validators for project {} " +
            "has not been passed correctly";
    public static final String VALIDATIONPROJECT="[{}] - Getting validators for project {}";
    public static final String VALIDATIONPROJECT2="[{}] - Validators gotten correctly for project {}";
    public static final String VALIDATIONPROJECT3="[{}] - List of validators to save for project {} is empty, any validator will be register";
    public static final String VALIDATIONPROJECT4="[{}] - Saving list of employees assigned as validators in project {}";
    public static final String VALIDATIONPROJECT5="[{}] - Register employee with code {} as validator for project with code {}";
    public static final String VALIDATIONPROJECT6="[{}] - List of validators saved for project {}";
    public static final String VALIDATIONPROJECT7="[{}] - List of validators to save for project {} is empty, all validator will be removed";
    public static final String VALIDATIONPROJECT8="[{}] - Discharged employee with code {} from project {}";
    public static final String VALIDATIONPROJECT9="[{}] - Validation of validators for project {} has been started";
    public static final String NOEMPLOYEE="[{}] - Employee with code {} not found";
    public static final String EMPLOYEEWITHCODE= "[{}] - Employee with code {} has no validator role an can not be validator for project {}";
    public static final String EMPLOYEEWITHCODEROLE="[{}] - Setting role validator to employee with code {}";
    public static final String EMPLOYEEWITHCODEROLE2="[{}] - Role validator set correctly to employee with code {}";
    public static final String EMPLOYEEWITHCODEROLE3="[{}] - Validation of validators for project {} has been passed correctly";
    public static final String LOG_RESET_OFERTA="REST request to create Oferta's list: {} by {}";
    public static final String LOG_OFERTA="Oferta a crearse: {}";
    public static final String LOG_NOOFERTA="No se ha podido encontrar la oferta {}: \t{}";
    public static final String LOG_CREAEROFERTA="REST request to create Oferta: {} by {}";
    public static final String LOG_ERROR_OFERTA="Error durante el guardado, No se ha podido crear la oferta. Error Interno";
    public static final String LOG_EDITAR_OFERTA="REST request to edit Offer: {} by {}";
    public static final String LOG_ERROR_EDITAR= "Error al editar la oferta : {}: \t{}";
    public static final String LOG_RESET_USUOFERTA="REST request to ususcribe Oferta with id: {}";
    public static final String LOG_DARBAJA_OFERTA= "[{}] Intentando dar de baja una Oferta con id[{}] no existente. Lanzando {}";
    public static final String LOG_ID_FECHA_OFERTA="\n\tId Oferta: {}\n\tFechaBaja: {}";
    public static final String LOG_BORRAR_OFERTA="\n{} va a borrar la oferta {}";
    public static final String LOG_BORRAR_OFERTA2="\n{} Oferta {} borrada correctamente";
    public static final String LOG_BORRAR_OFERTA3="No se ha podido borrar la oferta {}: \n\t{}";
    public static final String LOG_BORRAR_OFERTA4="Error durante el guardado, No se ha podido borrar la oferta. Error Interno";
    public static final String LOG_BORRAR_OFERTA5="\n{} ha eliminado la oferta correctamente: {}";
    public static final String LOG_BORRAR_OFERTA6="Excepcion al intentar eliminar la ruta del fichero: {}";
    public static final String LOG_BORRAR_OFERTA7="REST request to update Oferta's list: {}";
    public static final String LOG_ACTUALIZAR_OFERTA="Oferta a actualizar: {}";
    public static final String LOG_ACTUALIZAR_OFERTA2="Oferta actualizada en URL {} por el usuario {}";
    public static final String LOG_DIRECTORIO="\nSe crea un nuevo directorio";
    public static final String LOG_NUMEROVERSION="[{}] El campo numeroVersion no puede ser nulo";
    public static final String LOG_NUMEROOFERTA="[{}] El campo numeroOferta no puede ser nulo";
    public static final String LOG_NUMEROREVISION="[{}] El campo numeroRevision no puede ser nulo";
    public static final String LOG_IDRESPONSABLECOMERCIAL="[{}] El campo idResponsableComercial no puede ser nulo";
    public static final String LOG_CARACTER= "[{}] El nombre del archivo no puede contener caracteres especiales. Lanzando {}";
    public static final String LOG_RESERVADO="[{}] El nombre del archivo no puede tener un nombre reservado. Lanzando {}";
    public static final String LOG_CARACTER2="[{}] El nombre del archivo no puede exceder 100 caracteres. Lanzando {}";
    public static final String LOG_EXTENSION="[{}] Extensión de archivo inválida. Lanzando {}";
    public static final String LOG_PROYECTO_CODE="[{}] - Getting proyecto with code {}";
    public static final String LOG_PROYECTO_CREADO="[{}] createProyecto";
    public static final String LOG_VALIDAR_LIST="[{}] - Validators list can not be null for new project";
    public static final String LOG_UPDATEPROYECTO="[{}] updateProyecto";
    public static final String LOG_PROYECTOS_CREADOS="[{}] Crea Proyectos";
    public static final String LOG_VALIDAR_LIST2="[{}] - Validators list can not be null for project with code {}";
    public static final String LOG_VALIDAR_PROYECTO="[{}] - Project state can not be agreement if offer value is null {}";
    public static final String LOG_VALIDAR_PROYECTO2= "[{}] - Project state can not move back if the user logged is not an admin {}";
    public static final String LOG_VALIDAR_PROYECTO3 = "[{}] - Project state can not move without respecting the flow project states diagram {}";
    public static final String LOG_VALIDAR_LIST_EMPLOYEE= "[{}] - Getting list of employees that can be validators";
    public static final String LOG_LIST_PROYECTOS="[{}] - Getting list of projects ids where idCiaRT is: {}";
    public static final String LOG_LIST_PROYECTOS2="[{}] - Getting list of employees ids assigned to projects: {}";
    //public static final String LOG_LIST_PROYECTOS3="[{}] - Getting list of RTs assigned to projects: {}";
    public static final String LOG_LIST_PROYECTOS4="[{}] - Getting list of projects where idCiaRT is: {}";
    public static final String LOG_LIST_PROYECTOS5= "[{}] - Getting list of projects where idCiaRC is: {}";
    public static final String LOG_LIST_PROYECTOS6="[{}] - Getting list of projects where idUEs are: {}";
    public static final String LOG_LIST_PROYECTOS7="[{}] - Getting list of projects where idCiaValidador is: {}";
    public static final String LOG_LIST_PROYECTOS8="[{}] - Getting list of projects where idCiaManager is: {}";
    public static final String LOG_VALIDAR_LISTA="[{}] - Started validation of RT for project with code {}";
    public static final String LOG_EMPLOYEE_CODE="[{}] - Employee with code {} assigned as RT has not project leader role";
    public static final String LOG_EMPLOYEE_CODE2="[{}] - Employee with code {} has been discharged an can not be RT for project {}";
    public static final String LOG_RT_NULL="[{}] - RT can not be null";
    public static final String LOG_VALIDAR_RC= "[{}] - Started validation of RC for project with code {}";
    public static final String LOG_VALIDAR_RC2="[{}] - Employee with code {} assigned as RC has not commercial manager role";
    public static final String LOG_VALIDAR_RC3="[{}] - Employee with code {} has been discharged an can not be RC for project {}";
    public static final String LOG_RC_NULL="[{}] - RC can not be null";
    public static final String LOG_NOMBRE_NULL="[{}] El campo nombre no puede ser null. Lanzando {}";
    public static final String LOG_NOMBRE_PROYECTO="[{}] Proyecto con nombre {} ya existe. Lanzando {}";
    public static final String LOG_IDCLIENTE_NULL="[{}] idClient null. Throwing {}";
    public static final String LOG_FATHER_PROJECT="[{}] Father project cannot be itself. Throwing {}";
    public static final String LOG_IDCLIENTE_NOTVALIDE="[{}] idCliente not valid. Throwing {}";
    public static final String LOG_STATEPROYECTO_NULL="[{}] StateProyect null. Throwing {}";
    public static final String LOG_PLACE_NULL="[{}]  Place null. Throwing {}";
    public static final String LOG_VALID_IDPROJECT="[{}] Id project not valid. Throwing {}";
    public static final String LOG_IDDEVELOP="[{}] Id Develop type null. Throwing {}";
    public static final String LOG_VALID_EJECUTION="[{}] Invalid ejecution unit. Throwing {}";
    public static final String LOG_VALID_DOCUMENTATION="[{}] Documentation null. Throwing {}";
    public static final String LOG_VALID_FECHAFIN="[{}] La fecha fin no puede ser anterior a la fecha actual. Lanzando {}";
    public static final String LOG_VALID_FECHAFIN2="[{}] La fecha fin no puede ser anterior a la fecha de inicio. Lanzando {}";
    public static final String LOG_VALID_FECHAINICIO="[{}] La fecha de inicio no puede ser posterior a la fecha fin. Lanzando {}";
    public static final String LOG_VALID_FECHAGARANTIA="[{}] La fecha de garantía no puede ser anterior a la fecha fin. Lanzando {}";
    public static final String LOG_VALID_NOMBRE="[{}] El campo nombre del proyecto no puede exceder 125 caracteres. Lanzando {}";
    public static final String LOG_VALID_OBSERVACIONES="[{}] El campo observaciones del proyecto no puede exceder 300 caracteres. Lanzando {}";
    public static final String LOG_VALID_NOMBRE2="[{}] El campo nombre del proyecto no puede contener caracteres especiales. Lanzando {}";
    public static final String LOG_VALID_NOMBRE3="[{}] El campo nombre del proyecto no puede tener un nombre reservado. Lanzando {}";
    public static final String LOG_VALID_PROYECTOSHIJOS="[{}] se están obteniendo los proyectos hijos del proyecto ({})";
    public static final String LOG_PEDIDOS="[{}] - controlPedidos";
    public static final String LOG_PEDIDOS2="[{}] - controlPedidos - Fin Control de Pedidos";
    public static final String LOG_PEDIDO="[{}] - savePedido";
    public static final String LOG_PEDIDO2="[{}] - savePedido. Intento de guardado del fichero:\t{}";
    public static final String LOG_FICHERO="Fichero creado correctamente.";
    public static final String LOG_ORDER="REST request to create new order by {}";
    public static final String LOG_NOPEDIDO="No se ha podido crear el pedido {}: \t{}";
    public static final String LOG_NOPEDIDO2="Error durante el guardado, No se ha podido crear el pedido. Error Interno";
    public static final String LOG_EMPLEADO="El empleado {}, o no tiene los roles necesarios\n ";
    public static final String LOG_EMPLEADO2="o está subiendo un pedido fuera de fecha al proyecto {}";
    public static final String LOG_PEDIDO3="[{}] - updatePedido";
    public static final String LOG_PEDIDO4="Intento de guardado del pedido:\t{}";
    public static final String LOG_PEDIDO5= "[{}] - deleteAllPedidos";
    public static final String LOG_PEDIDO6="[{}] - deletePedido {}";
    public static final String LOG_PRPEDIDOS="PrPedidos guardado correctamente.";
    public static final String LOG_PRPEDIDO2="Se ha encontrado un error durante el guardado.\n\t{}";
    public static final String LOG_PEDIDO7="[{}] - getPedido";
    public static final String LOG_PEDIDO8="[{}] - getAllPedidos";

    //////////////////////Rentabilidad service//////////////////////
    public static final String LOG_INFO_INGRESOSMENOSGASTOS = "[ingresosMenosGastos] Ingresos del hijo: [{}] son: [{}]";
    public static final String LOG_INFO_INGRESOSGASTOSFINALES = "[ingresosMenosGastos]" + "Gastos finales del hijo: [{}] son: [{}]";
    public static final String LOG_INFO_INGRESOSGASTOSPARCIALES = "[ingresosMenosGastos]" + "Gastos parciales del hijo: [{}] son: [{}]";
    public static final String LOG_INFO_RENTABILIDADPADRE = "[rentabilidadPadre] Inicio Calculo Rentabilidad Final: [{}]";
    public static final String LOG_INFO_OFERTAPADREHIJO = "[rentabilidadPadre] Oferta del padre: [{}] Oferta hijos: [{}]";
    public static final String LOG_INFO_HIJOIGUALPADRE = "[rentabilidadPadre] Oferta hijos == oferta Padre: [{}]";
    public static final String LOG_INFO_INGRESOSMENOSGASTOSHIJO = "[rentabilidadPadre]" + "Ingresos-gastos del hijo: [{}] es: [{}]";
    public static final String LOG_ERROR_RENTABILIDADPADRE2 = "[rentabilidadPadre] Rentabilidad del padre: [{}]";
    public static final String LOG_INFO_RENTABILIDADFIN = "Fin Calculo Rentabilidad Final: [{}]";
    public static final String LOG_INFO_DELETEEJECUTION = "[{}] - deleteEjectuion";

    //////////////////////VacacionesCron service//////////////////////
    public static final String LOG_CRON_RESET_VACACIONES="[{}] CRON - ResetPastVacationDaysCounter";
    public static final String LOG_RESET_VACACIONES_WITH_EXPIRATION="[{}] Resetting vacation past days of all employees with expiration past vacation days";
    public static final String LOG_CRON_RECORDATORIO_VALIDACION_VACACIONES="[{}] CRON - SendReminderToVacationValidators";
    public static final String LOG_RECORDATORIO_VALIDACION_VACACIONES="[{}] Sending vacation validation reminder mails to corresponding validators (RRHH, Manager or PL)";
    public static final String LOG_CRON_RECORDATORIO_RRHH_VACACIONES="[{}] CRON - sendReminderRRHHSetVacationDaysAndExpirationDate";
    public static final String LOG_RECORDATORIO_RRHH_VACACIONES="[{}] Sending mail to RRHH on {} to remind setting the vacation days and expiration date for the next year";
    public static final String LOG_CRON_CONTADORES_VACACIONES="[{}] CRON - updateVacationDaysCounterAllEmployee";
    public static final String LOG_ACTUALIZAR_CONTADORES_VACACIONES="[{}] Updating all vacation days counters of all employees on {} ";
    public static final String LOG_CONFIRMACION_RRHH_ERROR="[{}] Unable to send confirmation mail to RRHH";
    public static final String LOG_ACTUALIZAR_CONTADORES_ERROR="[{}] Error updating vacation days counters of all employees. Sending mail to RRHH";
    public static final String LOG_MAIL_RRHH_ERROR="[{}] Unable to send error mail to RRHH";
    public static final String LOG_CRON_CANCEL_SOLICITUD_VACACIONES="[{}] CRON - cancelVacationRequestOfDischargedEmployees";
    public static final String LOG_CANCEL_SOLICITUD_VACACIONES="[{}] Canceling {} vacation request/s of employee with: idCiaEmpleado {}, idEmpleado {} .";
    public static final String LOG_CRON_ESTADO_VACACIONES_DISFRUTADA="[{}] CRON - changeVacationRequestStateToEnjoyed";
    public static final String LOG_CAMBIO_ESTADO_VACACIONES_DISFRUTADA="[{}] Changing state of vacation request with id {} to {} .";

    //////////////////////VacacionesServiceImpl service//////////////////////
    public static final String LOG_GET_PENDIENTE_VALIDACION="[{}] Getting pending validators of vacation request with id: {}";
    public static final String LOG_GET_SOLICITUD_VACACIONES="[{}] Getting vacation request of employee with idCia: {}";
    public static final String LOG_SAVE_PERIODO_VACACIONES="[{}] Saving vacation request of employee with idCia: {}; number of days requested: {}";
    public static final String LOG_EMPLEADO_IDCIA_NOT_FOUND="[{}] Employee with idCia {} not found. Throwing {}";
    public static final String LOG_CALENDARIO_VACACIONES_NOT_FOUND="[{}] Vacation calendar for year {} not found. Throwing {}";
    public static final String LOG_PETICION_PASADO_FUTURO_ERROR="[{}] You can't request past and future days at once. Throwing {}";
    public static final String LOG_CANCEL_SOLICITUD_VACACIONES_ID="[{}] Canceling vacation request with id: {}";
    public static final String LOG_SOLICITUD_VACACIONES_NULL_ID="[{}] Id vacation request must not be null. Throwing {}";
    public static final String LOG_SOLICITUD_VACACIONES_ID_NOT_NULL="[{}] Vacation request with id: {} not found. Throwing {}";
    public static final String LOG_ACTUALIZAR_SOLICITUD_VACACIONES_ID="[{}] Updating state of vacation request with id {} to [{}]";
    public static final String LOG_SOLICITUD_VACACIONES_FECHAS="[{}] Generating {} vacation request for dates {}";
    public static final String LOG_DIAS_SOLICITADOS_CONSUMIDOS_MISMATCH="[{}] Consumed days and requested days do not match. Throwing {}";
    public static final String LOG_FECHA_SOLICITUD_VACACIONES="[{}] Dates corresponding to the vacation request {}";
    public static final String LOG_PL_SIN_SOLICITUDES_VALIDACION="[{}] - PL has not vacations pending of validation";
    public static final String LOG_RT_SOLICITUDES_VALIDACION="[{}] - RT vacations pending of validation obtained successfully, {} requests found";
    public static final String LOG_TEAMWORK_SIN_SOLICITUDES_VALIDACION="[{}] - Team work of PL has no pending or validated vacation request available";
    public static final String LOG_TEAMWORK_SOLICITUDES_VALIDACION="[{}] - TeamWork vacations obtained successfully";
    public static final String LOG_BUSCAR_CONFLICTOS_VACACIONES="[{}] - Beginning of the vacation overlap detection process for the request {}";
    public static final String LOG_SOLICITUDES_REVISAR_VACIO="[{}] - There is not holidays request than can has overlap with request {}";
    public static final String LOG_REVISAR_ENTRE_SOLICITUDES="[{}] - Start review between request {} and request {}";
    public static final String LOG_COINCIDENCIA_ENTRE_SOLICITUDES="[{}] - Overlap detected between request {} and request {}";
    public static final String LOG_REVISAR_ENTRE_SOLICITUDES_FINALIZADO="[{}] - Review finished, sending overlaps detected for request {}";
    public static final String LOG_MANAGER_SOLICITUDES_VALIDACION="[{}] - Manager getting vacations pending of validation from him";
    public static final String LOG_MANAGER_SIN_SOLICITUDES_VALIDACION="[{}] - Manager has not vacations pending of validation";
    public static final String LOG_MANAGER_SOLICITUDES_OBTENIDAS="[{}] - Manager vacations pending of validation obtained successfully";
    public static final String LOG_MANAGER_CHECK_VALIDACION="[{}] - Processing response from manager to a holiday validation request";
    public static final String LOG_VACACIONES_ID_NOT_FOUND="[{}] - Holiday request with id {} not found ";
    public static final String LOG_MANAGER_DISTINTO_EMPLEADO="[{}] - Manager logged is not equals to manager of the employee that does the holiday request with id {}";
    public static final String LOG_MANAGER_SOLICITUD_NO_PENDIENTE="[{}] - Holidays request {} state is not pending of validation by manager";
    public static final String LOG_MANAGER_VALIDACION_VACACIONES_ID="[{}] - Manager validates holidays request with id {}";
    public static final String LOG_NULL_SOLICITUD_RECHAZADA="[{}] - Description for request {} is null when reject request";
    public static final String LOG_MANAGER_SOLICITUD_RECHAZADA_ID="[{}] - Manager rejects holidays request with id {}";
    public static final String LOG_NOT_PL_ADMIN_ROLE="[{}] - User has not project leader role or admin role";
    public static final String LOG_ACTUALIZAR_VALIDACION="[{}] updateValidation";
    public static final String LOG_RRHH_VALIDACION_VACACIONES_ID="[{}] - RRHH validate holidays request with id {}";
    public static final String LOG_RRHH_RECHAZADA_VACACIONES_ID="[{}] - RRHH rejects holidays request with id {}";
    public static final String LOG_RRHH_VALIDACION_VACACIONES_PASADO_ID="[{}] - RRHH validate holidays request in the past with id {}";
    public static final String LOG_RESPUESTA_PL_SOLICITUD_VACACIONES="[{}] - Processing response from PL to holiday validation request with id {}";
    public static final String LOG_PL_SOLICITUD_NO_PENDIENTE="[{}] - Holidays request {} state is not pending of validation by PL";
    public static final String LOG_USER_ES_MANAGER_VALIDACION="[{}] - The user is the employee's manager, if the request is validated, the validation of the " + "manager also applies";
    public static final String LOG_PL_MANAGER_VALIDACION_VACACIONES_ID="[{}] - PL and manager validates holidays request with id {}";
    public static final String LOG_PL_VALIDACION_VACACIONES_ID="[{}] - PL validates holidays request with id {}";
    public static final String LOG_PL_MANAGER_VALIDACION_VACACIONES_ID_EMPLEADO="[{}] - Holidays has been validated by all PLs and manager for request with id {}, for" + "employee with code {}";
    public static final String LOG_PL_VALIDACION_VACACIONES_ID_EMPLEADO="[{}] - Holidays has been validated by all PLs for request with id {}, for" + "employee with code {}";
    public static final String LOG_PL_SOLICITUD_RECHAZADA="[{}] - PL rejects holidays request with id {}";
    public static final String LOG_ERROR_CANCEL_SOLICITUD_VACACIONES="[{}] Cancel vacation request is valid only on pending and validated request: Current state [{}]. Throwing {}";
    public static final String LOG_ERROR_SOLO_AUTOR_FS_CANCELAR_VACACIONES="[{}] Only the author of the vacation request or FUTURE SPACE is able to cancel it. Author idCia:{}; User idCia {}. Throwing {}";
    public static final String LOG_ERROR_FECHA_DEBE_SER_DIEZ_DIAS_ANTERIOR="[{}] Date requested must be at most 10 days before current date: dateRequested {}; currentDate {}. Throwing {}";
    public static final String LOG_ERROR_FECHA_SOLO_WORKDAYS="[{}] Date requested must be workdays only: dateRequested {}. Throwing {}";
    public static final String LOG_ERROR_FECHA_SOLICITADA_EXISTENTE="[{}] Date {} is already requested. Throwing {}";
    public static final String LOG_ENVIANDO_MAILS_VACACIONES="[{}] Sending vacation mails for operation: \"{}\"; idVacationRequest: {}";
    public static final String LOG_OPERACION_NO_EXISTE="[{}] The operation [{}] does not exists";
    public static final String LOG_ERROR_ENVIO_MAIL_VACACIONES="[{}] Unexpected error occurred during vacation mail sending";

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
    //public static final String LOG_ERROR_IMPUTACIONLARGOPLAZO = "[{}] {} - No se ha podido imputar a Largo Plazo";
    public static final String LOG_GET_V2IAMIGRATION = "[{}] {} -  V2 IA migration called";

    //////////////////////Comunicacion controller//////////////////////
    public static final String LOG_NEW_DOCUMENT = "[{}] {} - new document: {}";
    public static final String LOG_UPDATE_DOCUMENT_ID = "[{}] {} - update document with id:{}";

    public static final String LOG_DELETE_DOCUMENT_ID = "[{}] {} : {} - delete document id:{}";
    public static final String LOG_NEW_VIDEO = "[{}] {} : {}  - new video: {}";
    public static final String LOG_UPDATE_VIDEO_ID = "[{}] {} : {}  - update video with id:{}";
    public static final String LOG_DELETE_VIDEO_ID = "[{}] {} : {}  - delete video id:{}";

    //////////////////////FeedReader controller//////////////////////

    //public static final String LOG_ERROR_RETRIEVING_INTERNAL_FEEDS = "[{}] - {}  - Error retrieving internal feeds";
    //public static final String LOG_ERROR_RETRIEVING_PUBLIC_FEEDS = "[{}] - {}  - Error retrieving public feeds";

    //////////////////////Alarma controller//////////////////////
    public static final String LOG_CREATE_ALARMA = "[{}] {} - create probabilidadesVenta";
    //public static final String LOG_ERROR_500 = "Exception - {} Throw returning 500";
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
    public static final String LOG_DELETE_COMPANIAID = "[{}] {} - baja compania id[{}]";
    public static final String LOG_GET_COCOMPANIAS = "[{}] {} - GET CoCompanias";

    //////////////////////Compromisos controller//////////////////////
    public static final String LOG_CREATE_COMPROMISO = "[{}] {} - create compromiso";
    public static final String LOG_GET_CTCOMPROMISOS = "[{}] {} - GET CtCompromisos";
    public static final String LOG_UPDATE_COMPROMISO = "[{}] {} - update compromiso";
    public static final String LOG_GET_COMPROMISOS = "[{}] {} - compromisos [{}]";
    public static final String LOG_DELETE_COMPROMISOSID = "[{}] {} - baja compromiso id[{}]";
    public static final String LOG_ACTIVAR_COMPROMISOS = "[{}] {} - activar compromiso id[{}]";

    public static final String LOG_ACTIVAR_COMPANIA= "[{}] {} - activar compania id[{}]";

    //////////////////////Contacto controller//////////////////////
    public static final String LOG_CREATE_CTCONTACTO = "[{}] {} - create ctContactos";
    public static final String LOG_UPDATE_CTCONTACTO = "[{}] {} - update ctContactos";
    public static final String LOG_GET_TODOSCONTACTOS = "[{}] {} - all Contactos";
    public static final String LOG_GET_CTCONTACTOS = "[{}] {} - get CtContactos [{}]";
    public static final String LOG_DELETE_CONTACTOSID = "[{}] {} - baja Contactos id[{}]";

    //////////////////////DomiciliosEmpleado controller//////////////////////
    //public static final String LOG_ERROR_LISTADODOMICILIOS = "[{}] - {}  - Solo puede listar los domicilios el dueño del mismo o un ADMIN, Lanzando {}";
    public static final String LOG_GET_DOMICILIOHABITUAL = "[{}] GET - domicilio habitual de empleado con id=[{}]. Lanzando {}";
    public static final String LOG_GET_DOMICILIOPROVISIONAL = "[{}] GET - domicilio provisional de empleado con id=[{}]. Lanzando {}";
    //public static final String LOG_GET_TODOSDOMICILIOS = "[{}] GET - obteniendo domicilios de empleado con id[{}]. Lanzando {}";
    public static final String LOG_UPDATE_DOMICILIO = "UPDATE - domicilio. Lanzando {}";

    //////////////////////Empleados controller//////////////////////
    public static final String LOG_DEBUG_LOGGED = "[{}] {}  REST request to get the logged in employee ";
    public static final String LOG_GET_ALLEMPLOYEES = "[{}] {} - get all employees. Active:{}, Origin View:{}";
    public static final String LOG_ERROR_ACCESOSINPRIVILEGIO = "[{}] - {} -  Un usuario sin privilegios no puede acceder a la informacion de otro empleado, Lanzando {}";
    public static final String LOG_GET_EMPLOYEEWITHPOSITIONIDCIA = "[{}] {} -  get employee with position idCia:{}";
    //public static final String LOG_GET_EMPLOYEEIDCIA = "[{}] {} -  get employee with idCia:{}";
    //public static final String LOG_GET_ALLACTIVESEMPLOYEESDATERANGE = "[{}] {} - get all active employees on date range: {} - {}";
    //public static final String LOG_GET_ALLEMPLOYEESTOSETINFO = "[{}] - Getting all employees to set information into employee selector";

    public static final String LOG_NEW_EMPLOYEE = "[{}] {} - new employee: {}";
    public static final String LOG_UPDATE_EMPLOYEE = "[{}] {} - update employee with idCia:{}";
    public static final String LOG_GET_ALLEMPLOYEESWITHPOSITIONID = "[{}] {} - get all employees with position id:{}";
    public static final String LOG_GET_ALLEMPLOYEESWITHROLID = "[{}] {} - get all employees with rol id:{}";
    public static final String LOG_GET_ALLMANAGERS = "[{}] {} - get all managers";
    //public static final String LOG_GET_EMPLOYEESTHATMANAGERCANASSIGN = "[{}] {} - get employees that manager with idCia={} can assign";
    public static final String LOG_GET_NUMEMPLOYEESASIGNEDTOMANAGER = "[{}] {} - get count empleados assigned to managers with idCia={}";
    public static final String LOG_GET_EMPLOYEESBYMANAGER = "[{}] {} -  get employees that manager with idCia={}";
    public static final String LOG_GET_EMPLOYEESBYRT = "[{}] {} -  get employees that manager with idCia's={}";
    public static final String LOG_GET_MANAGER_USER = "[{}] {} - Manager User";
    public static final String LOG_EXPORT_EMPLOYEESTOEXCEL = "[{}] {} -  export employees to excel. Managers list: {}";
    //public static final String LOG_GET_EMPLOYEESBYIDCIAVALIDADOR = "[{}] {} -  get employees by idCiaValidador:{}";
    //public static final String LOG_GET_EMPLOYEESBYIDCIARC = "[{}] {} -  get employees by idCiaRC:{}";

    //////////////////////EstadosOferta controller//////////////////////
    public static final String LOG_CREATE_COMPROMISOESTADOSOFERTA = "[{}] {} -  create compromiso";
    public static final String LOG_GET_ALLESTADOSOFERTA = "[{}] {} -  getAll estadosOferta";
    public static final String LOG_UPDATE_ESTADOOFERTA = "[{}] {} -  update estadoOferta";
    public static final String LOG_ACTIVAR_ESTADOOFERTA = "[{}] {} -  activar estadoOferta";

    public static final String LOG_GET_ESTADOOFERTA = "[{}] {} -  get estadoOferta";

    public static final String LOG_DEBUG_RESTREQUESTOFERTACONTROLLER = "[{}] {}  REST request to update ctEstadosOferta : {}";


    //////////////////////EstadosProyecto controller//////////////////////
    public static final String LOG_DEBUG_RESTREQUESTPROYECTOCONTROLLER = "[{}] {}  REST request to update ctEstadosProyecto : {}";

    public static final String LOG_ACTIVAR_ESTADOPROYECTO = "[{}] {} -  activar estadoProyecto";

    //////////////////////ProbabilidadesVenta controller//////////////////////
    public static final String LOG_CREATE_PROBABILIDADESVENTACONTROLLER = "[{}] {} -  create probabilidadesVenta";
    public static final String LOG_GET_PROBABILIDADESVENTACONTROLLER = "[{}] {} -  get probabilidadesVenta";
    public static final String LOG_UPDATE_PROBABILIDADESVENTACONTROLLER = "[{}] {} -  update probabilidadesVenta";
    public static final String LOG_DELETE_PROBABILIDADESVENTACONTROLLER = "[{}] {} -  delete probabilidadesVenta";


    //////////////////////Puestos controller//////////////////////

    public static final String LOG_ACTIVAR_PUESTOS = "[{}] {} -  activar puestos";
    public static final String LOG_CREATE_PUESTO = "[{}] {} -  create puestos";
    public static final String LOG_UPDATE_PUESTOS = "[{}] {} -  update puestos";
    public static final String LOG_GET_ALLPUESTOS = "[{}] {} -  all puestos";
    //public static final String LOG_GET_PUESTOS = "[{}] {} -  puestos [{}]";
    public static final String LOG_DELETE_PUESTOS = "[{}] {} -  baja puestos id[{}]";
    public static final String LOG_DEBUG_ELAPSEDTIMEPUESTOS = "[{}] Elapsed time = {}ms";

    //////////////////////Roles controller//////////////////////
    public static final String LOG_ASSIGN_ROLETOSEVERALEMPLEADOS = "[{}] {} -  assign a role to several Empleados";
    public static final String LOG_ASSIGN_ROLETOEMPLEADOS = "[{}] {} -  assign roles to an Empleado";
    public static final String LOG_DELETE_ROLEFROMEMPLEADOS = "[{}] {} -  delete roles from an Empleado";

    //////////////////////Sectores controller//////////////////////
    public static final String LOG_CREATE_SECTOR = "[{}] {} -  create sector: {}";

    public static final String LOG_ALTA_SECTOR = "[{}] {} -  alta sectores";

    public static final String LOG_UPDATE_SECTORWITHID = "[{}] {} -  update sector with idSector:{}";
    public static final String LOG_DELETE_SECTORWITHID = "[{}] {} -  delete sector with idSector:{}";
    //////////////////////TipoCliente controller//////////////////////
    public static final String LOG_CREATE_TIPOCLIENTE = "[{}] {} -  create tiposCliente";
    public static final String LOG_GET_ALLTIPOCLIENTE = "[{}] {} -  getAll tipoCliente";
    public static final String LOG_GET_TIPOCLIENTE = "[{}] {} -  get tipoCliente";
    public static final String LOG_ALTA_TIPOCLIENTE = "[{}] {} - alta cliente id[{}]";
    public static final String LOG_DELETE_TIPOCLIENTE = "[{}] {} -  discharge tipoCliente";
    //////////////////////TipoDesarrollo controller//////////////////////
    public static final String LOG_CREATE_TIPODESARROLLO = "[{}] {} -  create tipoDesarrollo";
    public static final String LOG_GET_ALLTIPODESARROLLO = "[{}] {} -  getAll tipoDesarrollo";
    public static final String LOG_ACTIVAR_TIPODESARROLLO = "[{}] {} - activar tipo desarrollo id[{}]";
    public static final String LOG_UPDATE_TIPODESARROLLO = "[{}] {} -  update tipoDesarrollo";
    public static final String LOG_GET_TIPODESARROLLO = "[{}] {} -  get tipoDesarrollo";
    public static final String LOG_DELETE_TIPODESARROLLO = "[{}] {} -  discharge tipoDesarrollo";
    //////////////////////TipoGestorDocumentacion controller//////////////////////
    public static final String LOG_GET_ALLTIPOGESTORDOCUMENTACION = "[{}] {} -  getAll tipoGestorDocumentacion";

    //////////////////////TiposActividadController controller//////////////////////

    public static final String LOG_CREATE_CTTIPOACTIVIDAD = "[{}] {} -  create ctTiposActividad";
    public static final String LOG_UPDATE_CTTIPOACTIVIDAD = "[{}] {} -  update ctTiposActividad";
    public static final String LOG_DELETE_TIPOACTIVIDADID = "[{}] {} -  baja tipoActividad id[{}]";
    public static final String LOG_ALTA_TIPOACTIVIDAD = "[{}] {} - alta tipo actividad id[{}]";
    public static final String LOG_DEBUG_ELAPSETIMETIPOSACTIVIDAD = "[{}] {} Elapsed time = {}ms";
    public static final String LOG_GET_ALLTIPOACTIVIDAD = "[{}] {} -  all tipoActividad";
    public static final String LOG_GET_TIPOACTIVIDAD = "[{}] {} -  tipoActividad [{}]";
    public static final String LOG_GET_TIPOACTIVIDAD20_21 = "[{}] {} -  tipoActividad 20, 21";
    public static final String LOG_GET_TIPOACTIVIDAD1_21 = "[{}] {} -  tipoActividad 1, 21";
    public static final String LOG_GET_TIPOACTIVIDAD21 = "[{}] {} -  tipoActividad 21";
    public static final String LOG_GET_ALLACTIVIDADESACTIVASONDATERANGE = "[{}] {} -  get all active activity types on date range: {} - {}";

    //////////////////////TiposProyectoController controller//////////////////////

    public static final String LOG_CREATE_TIPOSPROYECTO = "[{}] {} -  create tiposProyecto";
    //public static final String LOG_ERROR_500TIPOSPROYECTO = "Exception - {} Throw returning 500";
    public static final String LOG_GET_TIPOSPROYECTO = "[{}] {} -  get tiposProyecto";
    public static final String LOG_DEBUG_ELAPSETIMETIPOSPROYECTO = "[{}] {} Elapsed time = {}ms";
    public static final String LOG_UPDATE_TIPOSPROYECTO = "[{}] {} -  update tiposProyecto";
    public static final String LOG_DELETE_TIPOSPROYECTO = "[{}] {} -  delete tiposProyecto";

    //////////////////////UbicacionesController controller//////////////////////

    public static final String LOG_GET_ALLUBICACIONES = "[{}] {} -  getAll Ubicaciones";
    //public static final String LOG_GET_ALLPAISES = "[{}] {} -  getAll Paises";
    //public static final String LOG_GET_ALLPROVINCIAS= "[{}] {} -  getAll Provincias";

    //////////////////////UnidadesEjecucion controller//////////////////////

    public static final String LOG_CREATE_UNIDADEJECUCION = "[{}] {} -  create unidadEjecucion";
    public static final String LOG_UPDATE_UNIDADEJECUCION = "[{}] {} -  update unidadEjecucion";
    public static final String LOG_GET_UNIDADEJECUCION = "[{}] {} -  GET unidadEjecucion";
    public static final String LOG_DELETE_UNIDADEJECUCIONID = "[{}] {} -  baja unidadEjecucion id[{}]";
    public static final String LOG_ALTA_UNIDADEJECUCION = "[{}] {} - alta unidad ejecucion id[{}]";
    //public static final String LOG_GET_ALLUNIDADEJECUCIONACTIVESONDATERANGE = "[{}] {} -  get all active execution units on date range: {} - {}";
    //public static final String LOG_GET_IDUNIDADEJECUCIONBYIDECIAEMPLEADO = "[{}] {} -  GET getIdsUnidadesEjecucionByIdCiaEmpleado";

    //////////////////////ValoresController controller//////////////////////
    public static final String LOG_CREATE_VALORES = "[{}] {} -  create valores";
    public static final String LOG_GET_ALLVALORES = "[{}] {} -  getAll valores";
    public static final String LOG_DELETE_VALORES = "[{}] {} -  discharge valores";
    public static final String LOG_UPDATE_VALORES = "[{}] {} -  update valores";
    public static final String LOG_GET_VALORES = "[{}] {} -  get valores";

//////////////////////OficinasController controller//////////////////////
public static final String LOG_GETALL_OFICINAS = "[{}] {} -  get all offices from {}";
//public static final String LOG_GET_OFICINASBYID = "[{}] {} - get office by id {}";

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
//public static final String LOG_GET_ADMINUSUARIO = "[{}] {} - Admin User";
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
//public static final String ACCESSLOG = "access";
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
public static final String LOG_PETICIONESVACACIONES_BUILDEXCELINICIO = "[{}] Iniciada generación de la hoja excel.";
public static final String LOG_PETICIONESVACACIONES_BUILDEXCELFINALIZADA = "[{}] Finalizada generación de la hoja excel.";
public static final String LOG_PETICIONESVACACIONESVACIO = "[{}] Generación vacia.";


////////////////////Rentabilidad/////////////////////////
public static final String LOG_EMPLOYEE_NOT_ALLOWED = "[{}] - Employee is not allowed to see execution data for project {}";
public static final String LOG_STARTED_UPDATE = "[{}] - Started update of executions for project {}";
public static final String LOG_EXECUTION_DATA_NEGATIVE = "[{}] - An execution data for hours is negative. Type {}, date {}, value {}";
public static final String LOG_UPDATED_EXECUTION = "[{}] - Updated execution data for project {}, type {}, month {} and new value {}";
public static final String LOG_NOT_ALLOWED = "[{}] - Not allowed to modify past execution data. Project {}, type {} and date {}";
public static final String LOG_EXECUTION_EXISTS= "[{}] - Just exits execution data for project {}, type {}, month {} and value {}, " + "register not updated";
public static final String LOG_EXECUTION_SAVED= "[{}] - New execution data saved for project {}, type {}, month {} and value {}";
public static final String LOG_NULL_EXCEPTION= "[{}] - Null execution data for project {}, type {} and month {} will be deleted";
public static final String LOG_NOT_ALLOWED_SAVE= "[{}] - Not allowed to save past execution data. Project {}, type {} and ";
public static final String LOG_ERROR_SAVE= "[{}] - Error when try to save execution data for project {}, type {}, month {} and value {}";
public static final String LOG_POSITION_NOT_FOUND= "[{}] - Position can not be found or its cost is null";
public static final String LOG_DELETED_EXECUTION= "[{}] - Deleted execution data for project {}, type {}, month {} and value {}";
public static final String LOG_DELETED_EXECUTION2= "[{}] - Not allowed to delete past execution data. Project {}, type {} and " + "date {}";
public static final String LOG_ERROR_DELETE= "[{}] - Error when try to delete execution data for project {}, type {}, month {} and value {}";
public static final String LOG_SUM_PERCENTAGE= "[{}] - The total sum of the percentage of progress is not equal to 100, total progress = {}";
public static final String LOG_COST_NEGATIVE= "[{}] - An execution data for costs is negative. Type {}, date {}, value {}";
public static final String LOG_START_DATE_NULL= "[{}] - Start date for project {} is null";
public static final String LOG_END_DATE_NULL= "[{}] - End date for project {} is null";
public static final String LOG_OFFER_VALUE= "[{}] - Offer value for project {} is null";
public static final String LOG_NEW_DISTRIBUTION= "[{}] - New distribution data saved for project {}, month {} and value {}";
public static final String LOG_UPDATED_DISTRIBUTION= "[{}] - Updated distribution data for project {}, month {} and value {}";
public static final String LOG_DELETED_DISTRIBUTION= "[{}] - Deleted distribution data for project {}, month {} and value {}";
public static final String LOG_DELETED_COST= "[{}] - Deleted total cost data for project {}, month {} and new value {}";
public static final String LOG_UPDATED_COST= "[{}] - Updated total cost data for project {}, month {} and new value {}";
public static final String LOG_NEW_COST= "[{}] - New total cost data saved for project {}, month {} and value {}";
public static final String LOG_DUPLICATED_COST= "[{}] - There is duplicated total cost register in one month for the project {}, it must be revised";
public static final String LOG_CTPUESTO_NULL= "[{}] - CtPuesto for rentability type {} can not be found or its cost is null";
public static final String LOG_EMPLOYEE_BAJA= "[{}] - Terminating the employee";
public static final String LOG_EMPLOYEE_ADMIN= "[{}] - Employee has admin role and can see all execution data";
public static final String LOG_EMPLOYEE_RT= "[{}] - Employee is RT of the project and can see all execution data";
public static final String LOG_EMPLOYEE_DIRECTOR= "[{}] - Employee is director of execution unit of the project and can see all execution data";
public static final String LOG_EMPLOYEE_RC= "[{}] - Employee is RC of the project and can see all execution data";
public static final String LOG_EMPLOYEE_ADMIN_UPDATE= "[{}] - Employee has admin role and can update all execution data";
public static final String LOG_EMPLOYEE_RT_UPDATE= "[{}] - Employee is RT of the project and can update all execution data";
public static final String LOG_PRIMER_VIERNES= "[{}] - primerViernesMes";
public static final String LOG_CALCULAR_RENTABILIDAD= "[{}] - Calcular rentabilidad actual-final para el proyecto {}";
public static final String LOG_COSTES_HORAS= "[{}] - Proyecto {}, costes de horas otros total = {} €";
public static final String LOG_COSTES_HORAS_PL= "[{}] - Proyecto {}, costes de project leader total = {} €";
public static final String LOG_COSTES_HORAS_DESIGNER= "[{}] - Proyecto {}, costes de designer total = {} €";
public static final String LOG_COSTES_HORAS_DEVELOPER= "[{}] - Proyecto {}, costes de developer total = {} €";
public static final String LOG_COSTES_HORAS_BECARIOS= "[{}] - Proyecto {}, costes de becarios total = {} €";
public static final String LOG_COSTES_HORAS_ANALISTAS= "[{}] - Proyecto {}, costes de analistas de inteligencia total = {} €";
public static final String LOG_COSTES_HORAS_ANALISTAS_JUNIOR= "[{}] - Proyecto {}, costes de analistas junior de inteligencia total = {} €";
public static final String LOG_COSTES_HORAS_ANALISTAS_DATOS= "[{}] - Proyecto {}, costes de analistas de datos total = {} €";
public static final String LOG_COSTES_HORAS_ANALISTAS_DATOS_JUNIOR= "[{}] - Proyecto {}, costes de analistas junior de datos total = {} €";
public static final String LOG_DISTRIBUCION_INGRESOS= "[{}] - Proyecto {}, distribución de ingresos total = {} €";
public static final String LOG_DISTRIBUCION_INGRESOS_CERO= "[{}] - Distribución de ingresos es igual a 0 en el proyecto {}, no se puede calcular " + "la rentabilidad actual-final";
public static final String LOG_RENTABILIDAD_PROYECTO= "[{}] - Proyecto {}, rentabilidad Actual-Final = {} %";
public static final String LOG_RENTABILIDAD_NO_GUARDAR= "[{}] - Rentabilidad es igual a {} en el proyecto {}, no se puede guardar";
public static final String LOG_RENTABILIDAD_CORRECTA= "[{}] - Rentabilidad actual-final calculada correctamente para el proyecto {}";
public static final String LOG_VOLCADO= "[{}] - [CRON] RENTABILIDAD - Inicio del volcado de IAs en Rentabilidad";
public static final String LOG_REINICIAR_CAMPOS= "[{}] - [CRON] RENTABILIDAD - Hoy es primer viernes de mes, se procede a reiniciar campos de horas de la tabla ejecución";
public static final String LOG_HORAS_TABLA= "[{}] - [CRON] RENTABILIDAD - Horas de la tabla de ejecución del proyecto {} para el mes de {} reiniciadas";
public static final String LOG_ERROR_VOLCADO= "[{}] - [CRON] RENTABILIDAD - Error durante el volcado de IAs en rentabilidad {}";
public static final String LOG_ERROR_RENTABILIDAD= "[{}] - [CRON] RENTABILIDAD - Error: {}";
public static final String LOG_INICIO_CRON= "[{}] HA COMENZADO EL CRON DE LA INTEGRACION DE IA'S CON RENTABILIDAD";
public static final String LOG_INICIO_RANGO= "[{}] Fecha Inicio Rango: {}, Fecha Fin Rango: {}";
public static final String LOG_CRON_FIN= "[{}] - [CRON VOLCADO DE DATOS IAS] FIN OBTENCION IAS";
public static final String LOG_CRON_ANALIZAR= "[{}] - [CRON VOLCADO DE DATOS IAS] NUMERO IAS A ANALIZAR: [{}]";
public static final String LOG_ERROR_IAS= "[{}] Error al obtener las IA's a analizar [{}]";
public static final String LOG_NUMERO_IA= "[{}] IA numero: [{}] idCiaEmpleado: [{}] idProyecto: [{}] Fecha Imputacion: [{}]";
public static final String LOG_ERROR_INSERTAR_IA= "[{}] Error al insertar la IA [{}]";
public static final String LOG_ERROR_DEBUG_UPDATE= "[{}] Error al hacer update de la IA [{}]";
public static final String LOG_ERROR_DATOS_IA= "[{}] Error al obtener los datos de la IA [{}]";
public static final String LOG_ERROR_CRON= "[{}] Error en cron Integración IA's con Rentabilidad {}";
public static final String LOG_CRON_FIN2= "[{}] HA FINALIZADO EL CRON DE LA INTEGRACION DE IA'S CON RENTABILIDAD";
public static final String LOG_TRY_EXECUTION= "[{}] - Trying to modify execution data but state is not 'agreement' or 'order' and user is not admin." + " Project {}, state {}";
public static final String LOG_CRON_VOLCADO= "[{}] - [CRON VOLCADO DE DATOS IAS] [{}]";
public static final String LOG_EMPLOYEE_NOT_ALLOWED_RENTABILITY= "[{}] - Employee is not allowed to see rentability state for project {}";
public static final String LOG_EMPLOYEE_EDIT_OFFER= "[{}] - Employee is not allowed to edit offer state for project {}";
public static final String LOG_INICIAL_RENTABILITY= "[{}] - Inicial rentability value for project {} is null";
public static final String LOG_STATE_IS_NOT= "[{}] - Employee is not allowed to edit offer state for project {} because state is not " + "'Propuesta', state is {}";
public static final String LOG_UPDATED_OFFER= "[{}] - Project {}, updated offer value to {}, minimum rentability to {} and initial rentability to {}";
public static final String LOG_SAVED_OFFER= "[{}] - Project {}, saved offer value {}, minimum rentability {} and initial rentability {}";
public static final String LOG_ERROR_SAVE_OFFER= "[{}] - Error when try to save offer state for project {}";
public static final String LOG_CALCULATING= "[{}] - Calculating current/final rentability for project {}";
public static final String LOG_TOTAL_COST= "[{}] - Total cost {} and total distribution {} for project {}";
public static final String LOG_NOT_CALCULATED= "[{}] - Current/final rentability for project {} can not be calculated because total distribution = 0";
public static final String LOG_CURRENT_RENTABILITY= "[{}] - Current/final rentability = {} for project {}";
public static final String LOG_EMPLOYEE_OFFER_STATE= "[{}] - Employee has admin role and can update offer state";
public static final String LOG_EMPLOYEE_RC_OFFER_STATE= "[{}] - Employee is RC of the project and can update offer state";
public static final String LOG_TO_UPDATE= "[{}] - getProyectosHijosToUpdateProyectoPadre";
public static final String LOG_MENOS_RENTABILIDAD_PADRE= "[{}] {} - rentabilidadPadre";
public static final String LOG_RENTABILIDAD_PADRE= "[{}] {} - [rentabilidadPadre] {}";
public static final String LOG_READING_POST_ERROR= "[{}] {} - feedreader reading posts error";
public static final String LOG_EXTRACTING_ERROR= "[{}] {} - feedreader images extracting error";
public static final String LOG_GETTING_ERROR= "[{}] {} - feedreader getting posts error";
public static final String LOG_ERROR_PETICION= "[{}] {} - Error al hacer peticion en feedreader";
public static final String LOG_PAGEABLE_NULL= "[{}] {} - Pageable object is null, can not get List of objects if null";

    ////////////////////PathCreator/////////////////////////
    public static final String LOG_ERROR_NULL_POINTER = "[{}] NullPointerException - Error al crear el fichero: \t";
    public static final String LOG_ERROR_ILLEGAL_ARGUMENT="[{}] IllegalArgumentException - Error al crear el fichero: \t";
    public static final String LOG_ERROR_NO_PERMISOS_ESCRITURA = "[{}] No se tienen permisos de escritura.\t{}";
    public static final String LOG_ERROR_CREAR_DIRECTORIO = "[{}] No se ha podido crear el directorio del fichero.";
    public static final String LOG_ERROR_SUBIR_OFERTA_NOT_FOUND = "[{}] Error al tratar de subir una oferta.\nArchivo no encontrado: \t{}";
    public static final String LOG_ERROR_SUBIR_OFERTA_IO_PIPE = "[{}] Error al tratar de subir una oferta.\nError en IO Pipe: \t{}";
    public static final String LOG_FICHERO_SUBIDO_NOMBRE = "[{}] Fichero subido {} con nombre {}";

    ////////////////////SecurityUtils/////////////////////////
    public static final String LOG_ERROR_ENCRIPTADO_STRING = "[{}] Error encrypting string. Reason: ";



}