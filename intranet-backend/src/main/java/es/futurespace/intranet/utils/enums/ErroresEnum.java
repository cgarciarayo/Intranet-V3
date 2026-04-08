package es.futurespace.intranet.utils.enums;

import es.futurespace.intranet.utils.constants.ErrorConstants;
import lombok.Getter;

/**
 * Esta clase es un enumerado de los tipos de errores del back
 *
 * @author: Intranet
 * @version: 23/06/2020
 */

@Getter
public enum ErroresEnum {

    //En este enum se van a almacear los errores del back. Se van a utilizar códigos a partir del 600 y se va a agrupar
    //por módulos de funcionalidad

    //Errores generales (1000 - 1099)
    INVALID_DATES("1000", "Fechas incorrectas"),
    UNAUTHORIZED("1001", "Sesión caducada"),
    FORBIDDEN("1002", "Acceso denegado"),
    UNAUTHORIZED_ROL("1003", "Unauthorized rol"),
    NAME_NULL("1004", "null name"),
    SURNAME_NULL("1005", "null surname"),
    MAX_LENGTH_FIELD_EXCEEDED("1006", "Maximum length exceeded"),
    INVALID_EMPLOYEE_CODE("1007", "Employee code not valid"),
    EMAIL_NULL("1008", "null email"),
    EMAIL_ALREADY_EXISTS("1009", "email already exists"),
    INVALID_NAME("1010", "invalid name"),
    NULL_ID("1011", "Id is null"),
    ERROR_SENDING_NOTIFICATION_EMAIL("1012", "Error sending a notification email"),
    CIF_NULL("1013", "null cif"),
    SPECIAL_CHARACTERS("1014", "Cannot contain special characters"),
    RESERVED_NAMES("1015", "Cannot have a reserved name"),
    INVALID_FILE_EXTENSION("1016", "Invalid file extension"),
    ID_CIA_EMPLOYEE_NULL("1017", "Id Cia employee null"),
    FILE_JUST_EXISTS("1018","Ya existe un fichero con este nombre"),
    FILE_WRITE_ERROR("1019", "Error al guardar el fichero"),
    FILE_IS_EMPTY("1020", "El archivo recibido está vacío o es nulo"),
    NOT_FOUND_CREDENTIALS("1030", "Configuración inválida: Verifica clientId, clientSecret y tenantId"),

    //Errores específicos por módulo
    //Modulo IA (1100- 1199)
    INVALID_PROJECT_CODE("1100", "Código de proyecto no válido"),
    NOT_PROJECT_ASSOCIATED("1101", "No tiene proyectos asociados"),
    NOT_IMPUTATIONS_IN_PERIOD("1102", "No existen imputaciones para la consulta seleccionada"),
    NOT_EXECUTION_UNIT_ASSOCIATED("1103", "No tiene unidad de ejecución asociada"),
    NOT_EMPLOYEE_ASSOCIATED("1104", "No tiene empleados asociados como manager"),
    INVALID_EXECUTION_UNIT("1105", "Código de unidad de ejecución no válido"),
    INVALID_ASSOCIATED_PROJECT_CODE("1106", "Código de proyecto asociado no válido"),
    INVALID_ASSOCIATED_EMPLOYEE_CODE("1107", "Código de empleado asociado no válido"),
    INVALID_RT_ID("1108", "Código de responsable técnico no válido"),
    INVALID_ID_MANAGER("1110", "Codigo del manager no valido"),
    OUT_OF_TIME_VALIDATION("1111", "Está fuera del periodo de validación"),
    PROJECT_FINISHED_IMPUTATION("1112", "No se puede imputar a un proyecto fuera de su fecha de finalización o de garantía."),
    FILE_READ_ERROR("1113","Error de lectura del fichero"),
    //Modulo Vacaciones (1200 - 1299)
    EXCEEDED_NUMBER_VACATION_DAYS_REQUESTED("1201", "The number of vacation days requested exceed the available vacation days"),
    VACATION_DAYS_DATES_MISMATCH("1203", "The difference between requested vacation dates and used vacation days does not match"),
    NULL_FIELD_VACATION_REQUEST("1204", "There is a null field in the vacation request that cannot be null"),
    INVALID_VACATION_STATE("1205", "The vacation state is invalid or do not exist"),
    NOT_A_WORKDAY("1206", "All the vacation days requested must be workdays"),
    SOLICITUD_NOT_FOUND("1207", "Holiday request not found in database"),
    USER_LOGGED_IS_NOT_MANAGER_OF_EMPLOYEE("1208", "Manager logged is not equals to manager of the employee that does the holiday request"),
    REQUEST_IS_NOT_PENDING_OF_VALIDATION_BY_MANAGER("1209", "Holiday request is not pending of validation by manager"),
    DESCRIPTION_CAN_NOT_BE_NULL_WHEN_REJECT_REQUEST("1210", "Description can not be null when reject request"),
    CAN_NOT_REQUEST_PAST_AND_PRESENT_DAYS_AT_ONCE("1211", "You can't request past and future days at once"),
    REQUEST_IS_NOT_PENDING_OF_VALIDATION_BY_PL("1212", "Holiday request is not pending of validation by PL"),
    ALREADY_REQUESTED_DATE("1213", "Date requested is already in a vacation request"),
    VACATION_CALENDAR_NOT_FOUND("1214", "Vacation calendar associated not found"),
    UNAUTHORIZED_PERIOD_CANCELLATION("1215", "Unauthorized cancellation of vacation period"),
    IMPUTATION_PERIOD_NOT_CREATE("1216", "No se ha podido crear el periodo de imputación del empleado en BBDD"),

    //Modulo Proyectos (1300 - 1399, 1928)
    INVALID_EXECUTION_UNIT_PROYECTO("1300", "Código de unidad de ejecución no válido"),
    INVALID_CLIENT_ID("1301", "Invalid Client"),
    INVALID_CLIENT_PM_TAM("1302", "Código de Cliente existente pero el usuario no es PM ni TAM de dicho Cliente"),
    NOT_PROJECTS_FOUNDS("1303", "No se han encontrado proyectos que cumplan los filtros de busqueda"),
    NOT_OFFER_ASSOCIATED_IN_LOST_STATUD("1304", "Un proyecto en estado PERDIDA debe llevar asociada una Oferta."),
    PROJECT_OFERTA_GENERAL_ERROR("1305", "Se ha encontrado un error durante el guardado de las ofertas"),
    PROJECT_OFERTA_LOGGED_USER_ERROR("1306", """
            Error durante el guardado de la oferta. No ha sido posible guardar la oferta\
             perteneciente al proyecto. Error EmEmpleados logeado\
            """),
    N_OFERTA_NOT_NULL("1308", "NOferta no puede ser nulo"),
    N_VERSION_NOT_NULL("1309", "NVersion no puede ser nulo"),
    N_REVISION_NOT_NULL("1310", "NRevision no puede ser nulo"),
    ID_RESPONSABLE_COMERCIAL_NOT_NULL("1311", "ID del responsable comercial no puede ser nulo"),
    OFERTA_NOT_FOUND("1312", "Oferta no encontrada"),
    INVALID_ID_PROJECT("1313", "invalid id proyect"),
    ID_PROYECT_NULL("1314", "id proyect null"),
    FECHA_INICIO_NULL("1315", "null start date"),
    FECHA_FIN_NULL("1316", "null end date"),
    DEDICACION_NULL("1317", "null percentage of dedication"),
    CNFLICT_ERROR("1318", "There are conflicts between proyects"),
    CLIENT_NULL("1319", "Cliente must not be null"),
    PLACE_NULL("1320", "Place must not be null"),
    DOCUMENTAL_GESTOR_TYPE_NULL("1321", "Documental gestor type null"),
    TAM_EMPLOYEE_NOT_VALID("1322", "TAM Employee not valid"),
    PM_EMPLOYEE_NOT_VALID("1323", "PM Employee not valid"),
    DTO_PROJECT_NULL("1324", "Project Data null"),
    PROJECT_WORK_TEAM_NULL("1325", "There are not employees asociated with the project"),
    PROJECT_RESPONSABLE_CM_NULL("1326", "Null Marketing responsable"),
    PROJECT_RESPONSABLE_PR_NULL("1327", "Null Technical responsable"),
    FINAL_DATE_NULL("1328", "Final date null"),
    INVALID_INITIAL_DATE("1329", "Initial date after final date"),
    INVALID_FINAL_DATE("1330", "Garantee date after final date"),
    ACTUAL_STATE_NULL("1331", "Actual project state null"),
    PROJECT_DELIVERY("1332", "Proyect with 'acuerdo' state can not have delivery"),
    PROJECT_DELIVERY_NULL("1333", "Proyect with 'pedido' state  have delivery"),
    PROJECT_WITH_NO_OFFER("1334", "Proyect with 'acuerdo' state must have offer"),
    PROJECT_WITH_OFFER("1335", "Proyect with 'pedido' state  can not have delivery"),
    PROJECT_FATHER_SON_VALIDATION("1336", "A project with idProyectoPadre is not 0, can not be father and if a sonproject is child of a project different of 0 can not be father of other project."),
    PROJECT_FATHER_INITIAL_DATE_BEFORE("1337", "Initial date of the child project can not be before fathers project initial date"),
    PROJECT_FATHER_GARANTEE_DATE_SMALLER("1338", "Project father garantee date must be before to the project sons garantee dates"),
    PROJECT_FATHER_FINAL_DATE_SMALLER("1339", "Project father final date must be before to the project sons garantee dates"),
    PROJECT_FATHER_INITIAL_DATE_SMALLER("1340", "Project father initial date must be before to the project sons garantee dates"),
    PROJECT_FATHER_CIRCULAR_DEPENDENCE("1928", "No se puede asociar a un proyecto un proyecto padre si ese proyecto depende de éste mismo."),
    PROJECT_ID_IS_NULL("1341", "The project cannot be found if an id is not specified"),
    PROJECT_DTO_IS_NULL("1342", "The project DTO is null"),
    PROJECT_NOT_EXIST_WHEN_SEARCH_FOR_VALIDATORS("1343", "Project not found and can not get its validators"),
    PROJECT_VALIDATOR_IS_DISCHARGED("1344", "One validator assigned to this project has been discharged an can not be assigned as validator"),
    PROJECT_RT_IS_DISCHARGED("1345", "Employee assigned as RT to this project has been discharged an can not be assigned as RT"),
    PROJECT_RC_IS_DISCHARGED("1346", "Employee assigned as RC to this project has been discharged an can not be assigned as RC"),
    PROJECT_VALIDATOR_HAS_NO_ROLE("1347", "One validator assigned to this project has no validator role"),
    PROJECT_RT_HAS_NO_ROLE("1348", "Employee assigned as RT to this project has no project leader role"),
    PROJEC_DELETE_PEDIDO_PERMITS_VALIDATION("1349", ErrorConstants.PROJECT_DELETE_PEDIDO_HEADER +
                                                    " perteneciente al proyecto. Se ha encontrado un error durante el guardado.No tiene los permisos adecuados." +
                                                    " Debe ser administrador, director o el responsable comercial del proyecto"),
    PROJEC_DELETE_PEDIDO_LOGGED_USER_VALIDATION("1350", ErrorConstants.PROJECT_DELETE_PEDIDO_HEADER +
                                                        " perteneciente al proyecto. Se ha encontrado un error durante el guardado. Error Empleado logeado"),
    PROJEC_DELETE_PEDIDO_GENERAL_ERROR("1351", "Error durante el guardado, No ha sido posible dar de baja el pedido asociado"),
    PROJEC_DELETE_PEDIDO_DATES_ERROR("1352", ErrorConstants.PROJECT_DELETE_PEDIDO_HEADER +
                                             " perteneciente al proyecto. Se ha encontrado un error durante el guardado.Revise que las fechas del proyecto no estén excedidas."),
    PROJEC_DELETE_PEDIDO_PERMITS_ERROR("1353", ErrorConstants.PROJECT_DELETE_PEDIDO_HEADER +
                                               " perteneciente al proyecto. Se ha encontrado un error durante el guardado.No tiene los permisos adecuados." +
                                               " Debe ser administrador, director o el responsable comercial del proyecto"),
    PROJEC_PEDIDO_SAVE_GENERAL_ERROR("1354", "Se ha encontrado un error durante el guardado del pedido"),
    PROJECT_WORKTEAM_IS_DISCHARGED("1358", "One workteam assigned to this project has been discharged an can not be assigned as workteam"),
    PROJECT_ALREADY_EXISTS("1359", "Project already exists"),
    INVALID_INITIAL_DATENOW("1360", "Initial date cannot be earlier than the current date"),
    INVALID_END_DATE("1361", "End date cannot be earlier than the start date"),
    INVALID_END_DATENOW("1362", "End date cannot be earlier than the current date"),
    PROJECT_RC_HAS_NO_ROLE("1363", "Employee assigned as RC to this project has no RC role"),
    PROJECT_VALIDATOR_LIST_IS_NULL("1364", "Validators list is null, and can not be null"),
    PROJECT_RT_IS_NULL("1365", "Project RT can not be null"),
    PROJECT_RC_IS_NULL("1366", "RC of project is null"),
    PROJECT_UNEXPECTED_ERROR_GETTING_LIST("1367", "Unexpected error when getting list"),
    ERROR_PARSING_DATES_OF_FILTERS("1368", "Error parsing dates of filters from string to java.sql.Date"),
    ERROR_GETTING_PAGINATION_DATA("1369", "Error getting pagination data from frontend"),
    OFFER_VALUE_IS_NULL("1370", "El estado del proyecto no puede ser acuerdo si el documento de oferta se encuentra vacío."),
    FATHER_PROJECT_NULL("1371", "El proyecto padre no puede ser el mismo proyecto hijo."),

    USER_HAVE_NOT_PERMISSION("1372", "No tienes permiso para realizar esta acción. Solicita esta acción a Administración."),

    RESPECT_FLOW_STATE_DIAGRAM("1373", "Acción no permitida dentro del ciclo de vida del proyecto. Consulte con administración."),
    OFFER_NOT_FOUND("1374", "Oferta no encontrada en base de datos"),
    ORDER_NOT_FOUND("1375", "Pedido no encontrado en base de datos"),
    OFFER_DISABLE_GENERAL_ERROR("1376", "Error durante el guardado, No ha sido posible dar de baja la oferta asociada"),
    OFFER_STATUS_MUST_BE_ACCEPTED("1377", "El estado de la oferta debe ser '1' (aceptada) para cambiar el estado del proyecto a pedido."),
    OFFER_STATUS_IS_ACCEPTED("1378", "El documento de oferta está aceptado, por lo que el proyecto no puedo pasar a Pérdida."),
    OFFER_VALUE_IS_NULL_CASE_PERDIDA("1379", "El estado del proyecto no puede ser Pérdida si el documento de oferta se encuentra vacío."),
//    SendingMailError("1305","Se ha producido un error al enviar un correo"),
//    RentValidationNoAdminRcRt("1306","La Rentabilidad solo puede ser editada por El RT o RC del proyecto y Administracion"),
//    RentValidationExecutionTable("1307","Los datos de ejecucion de rentabilidad solo pueden ser editados para el mes en curso o meses posteriores pero nunca anteriores al actual"),
//    RentAvanceGrade("1308","Por favor, revise los campos obligatorios para guardar los cambios realizados en el proyecto." +
//            "La suma del Grado de Avance debe ser del 100%."),
//    RentMinimoObjetivoValidation("1310","El valor de la Rentabilidad Mínima Objetivo no es válido"),
//    RentMinimoObjetivoValorOfertaValidation("1311","Por favor, revise los campos obligatorios para guardar los cambios realizados en el proyecto. La rentabilidad mínima objetivo, el valor Oferta y la rentabilidad inicial son campos obligatorios."),
//    RentRInicialMayorRMinimaValidation("1312","Por favor, revise los campos obligatorios para guardar los cambios realizados en el proyecto. La rentabilidad inicial debe ser mayor a la rentabilidad mínima objetivo."),
//    RentRInicialNoNegativeValidation("1313","Por favor, revise los campos obligatorios para guardar los cambios realizados en el proyecto. La rentabilidad inicial no puede ser negativa."),
//    RentValorOfertaNoNegativeValidation("1314","Por favor, revise los campos obligatorios para guardar los cambios realizados en el proyecto. El Valor de la Oferta no puede ser negativo."),
//    RentValorOfertaPadreValidation("1315","Por favor, revise los campos obligatorios para guardar los cambios realizados en el proyecto. El Valor de la Oferta del Proyecto Padre no puede ser nulo"),
//    RentValorOfertaHijoValorOfertaPadreValidation("1316","Por favor, revise los campos obligatorios para guardar los cambios realizados en el proyecto. El Valor de la Oferta del Proyecto hijo no puede superar el Valor oferta del padre"),
//    RenStatusProjectEstadosRentValidation("1317","Los estados de Rentabilidad solo pueden ser editables en estado PROPUESTA "),
//    RenEjecucionDataValidation("1318","Error al guardar los datos de Ejecución."),


    //Modulo Solicitudes (1400 - 1499)
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT("1401", "Error al actualizar la cuenta del empleado"),
    ERROR_EMPLOY_SHOW_BANK_ACCOUNT("1402", "Error al mostrar la cuenta del empleado"),
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_MAIL("1403", "Error al enviar el correo de actualizacion de cuenta bancaria"),
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_ENCRYPT("1404", "Error al encriptarCuentaBancariaBBDD la cuenta bancaria"),
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_DENCRYPT("1405", "Error al encriptarCuentaBancariaBBDD la cuenta bancaria"),
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_CREATE_ENCRYPT_KEY("1406", "Error al crear la clave de encriptado y desencriptado"),
    ERROR_BANK_ACCOUNT_VALIDATION_NULL("1407", "La cuenta bancaria introducida es nula"),
    ERROR_BANK_ACCOUNT_VALIDATION_EMPTY("1408", "La cuenta bancaria introducida esta vacia"),
    ERROR_BANK_ACCOUNT_VALIDATION_GENERAL("1409", "La cuenta bancaria no es valida"),
    ERROR_BANK_ACCOUNT_CIPHER("1410", "Error al cifrar/descifrar la cuenta bancaria"),
    ERROR_SOLICITUD_NOT_FOUND("1411", "La solicitud no existe en BBDD"),
    ERROR_SOLICITUD_UPDATE_ESTADO("1412", "Error al actualizar el estado de la solicitud"),


    //Modulo comunicacion (1500 - 1599)
    DESCRIPTION_NULL("1501", "null description"),
    DOCUMENT_NOT_FOUND("1502", "document not found"),
    VIDEO_ID_NULL("1503", "null video id"),
    DOCUMENT_ID_NULL("1504", "null document id"),
    PUBLICATION_DATE_NULL("1505", "null publication date"),
    URL_NULL("1506", "null url"),
    VIDEO_NOT_FOUND("1507", "video not found"),
    OFFICE_ID_NULL("1508", "null office id"),
    VIDEO_NAME_DUPLICATE("1509", "Duplicate name"),
    VIDEO_URL_DUPLICATE("1510", "Duplicate URL"),


    //Modulo mantenimiento (1600 - 1799)
    //Alarmas (1600 - 1609)
    INVALID_ALARM_PARAMETERS("1600", "Parámetros de la alarma no válidos"),

    INVALID_ALARM_ID("1601", "Id de alarma no válido"),
    ALARM_NOT_FOUND("1602", "Alarma no encontrada"),
    ALARM_NOT_FOUND_TO_UPDATE("1603", "Alarma a actualizar no encontrada"),
    ALARM_NOT_FOUND_TO_DELETE("1604", "Alarma a borrar no encontrada"),
    ALARM_ALREADY_EXISTS("1605", "Alarma ya existente"),
    ALARM_THREAD_NOT_FOUND("1606", "Hilo de alarma no encontrado"),
    INVALID_ALARM_DATE("1607", "La fecha de la alarma no puede ser inferior a la fecha actual"),
    ALARM_INSERT_UPDATE_ERROR("1608", "Tipo de consulta no permitida"),

    //Calendario (1610 - 1619)
    INVALID_OFFICE("1610", "Invalid office"),
    INVALID_YEAR("1611", "Invalid Year"),
    INVALID_WORKDAY_TYPE("1612", "Invalid Workday Type"),
    INVALID_CALENDAR_ITEM("1613", "Invalid Calendar Item"),
    INVALID_EXPIRATION_DATE("1614", "Invalid expiration date"),
    INVALID_VACATION_DAYS("1615", "Invalid vacation days"),
    INVALID_VACATION_DATA("1616", "Invalid vacation data"),
    UPDATING_VACATION_DAYS_OUT_OF_PERIOD("1617", "Period for updating vacation days has past"),
    UPDATING_EXPIRATION_DATE_OUT_OF_PERIOD("1618", "Period for updating expiration date has past"),
    UPDATING_WORKDAY_HOURS_OUT_OF_PERIOD("1619", "Period for updating workday hours has past"),
    INVALID_SELECTED_DAYS("1629", "The days marked do not correspond to the type selected"),

    //Clientes (1620 - 1629)
    // EL 1629 ESTA EN CALENDARIO PORQUE NECESITABA 1 NUMERO MAS
    CLIENT_NOT_FOUND("1620", "Client not found"),
    CLIENT_ALREADY_EXISTS("1621", "Client already exists"),
    INVALID_ID_CLIENT("1623", "Invalid client id"),
    CLIENT_COUNTRY_NULL("1624", "Client country is null"),
    CLIENT_REGION_NULL("1625", "Client region is null"),

    //Estados CtCompromisos (1630 - 1639)
    COMMITMENT_NOT_FOUND("1630", "Commitment not found"),
    COMMITMENT_ALREADY_EXISTS("1631", "Commitment already exists"),
    COMMITMENT_NOT_FOUND_TO_UPDATE("1632", "Modifying non-existing commitment"),
    INVALID_ID_COMMITMENT("1633", "Invalid commitment id"),

    //Empleados (1640-1649)
    ID_CIA_ALREADY_EXISTS("1640", "El ID del empleado ya existe."),
    HOURS_PER_WEEK_NULL("1641", "Horas por semana nulas."),
    EMPLOYEE_JOINING_DATE_NULL("1642", "Fecha de ingreso del empleado nula."),
    ID_CIA_MANAGER_NULL("1643", "ID de compañía del manager del empleado nulo."),
    EMPLOYEE_NOT_FOUND("1644", "Empleado no encontrado."),
    INVALID_COMPANY_LEAVING_DATE("1645", "Fecha de salida de la compañía inválida."),
    MANAGER_WITHOUT_ASSOCIATED_EMPLOYEES("1646", "El manager no tiene empleados asociados."),
    ID_CIA_MANAGER_LIST_NULL("1647", "La lista de ID de los managers de la compañía es nula."),
    MANAGER_NOT_EXIST("1648", "Este ID no corresponde a ningún manager."),
    MANAGER_STACK_OVERFLOW("1649", "Los managers asignados a este empleado están configurados de manera que buscar al manager de cada uno genera un bucle infinito."),
    EMPLOYEE_EQUALS_MANAGER("1650", "Un empleado no puede ser su propio manager."),
    EMPLOYEE_IS_MANAGER_OF_HIS_MANAGER("1651", "Un empleado no puede ser el manager de su propio manager."),
    CARD_SYNC_FAILED("1827", "Fallo en la sincronización de la tarjeta. Verifique los datos."),

    //Estados Oferta (1670 - 1679)
    ESTADO_OFERTA_NOT_FOUND("1670", "Offer status not found"),
    ESTADO_OFERTA_ALREADY_EXIST("1671", "Offer status already exist"),
    ID_ESTADO_OFERTA_NULL("1672", "Id of offer status cannot be null"),

    //Modulo CtEstadosProyecto (1680-1689)
    ESTADOS_PROYECTO_NOT_FOUND("1680", "Project state not found"),
    ESTADOS_PROYECTO_ALREADY_EXISTS("1681", "Project state already exists"),
    ESTADOS_PROYECTO_NOT_FOUND_TO_UPDATE("1682", "Modifying non-existing Project state"),
    ESTADOS_PROYECTO_NAME_NULL("1683", " Project states name is null"),
    INVALID_ID_ESTADOS_PROYECTO("1684", "Invalid Project state id"),

    //Modulo CtProbabilidadesVenta (1690-1699)
    PROBABILIDAD_VENTAS_NOT_FOUND("1690", "Sell Probability not found"),
    PROBABILIDAD_VENTAS_ALREADY_EXISTS("1691", "Sell Probability already exists"),
    PROBABILIDAD_VENTAS_NOT_FOUND_TO_UPDATE("1692", "Mdifying non-existing Sell Probability"),
    PROBABILIDAD_VENTAS_PROBABILITY_NULL("1693", "Sell Probability probability is null"),
    PROBABILIDAD_VENTAS_PROBABILITY_NOT_A_NUMBER("1694", "Sell Probability probability is not a number"),
    INVALID_ID_PROBABILIDAD_VENTAS("1695", "Invalid Sell Probability id"),
    PROBABILIDAD_VENTAS_PROBABILITY_EXCEEDED("1696", "Sell Probability above 100%"),

    //Selector de empleados (1700-1709)
    PL_DOES_NOT_EXIST_EMPLOYEES("1700", """
            No se han encontrado empleados en su equipo de trabajo o puede que no\
            esté asignado a un proyecto como responsable técnico\
            """),

    MANAGER_DOES_NOT_EXIST_EMPLOYEES("1701", "No eres mánager de ningún empleado"),
    THERE_ARE_NOT_EMPLOYEES("1702", "No hay empleados para esta consulta"),

    //Modulo CtPuestos (1710 - 1719)
    PUESTOS_NOT_FOUND("1710", "Position not found"),
    PUESTO_ALREADY_EXISTS("1711", "Position already exists"),
    PUESTO_NOT_FOUND_TO_UPDATE("1712", "Modifying non-existing position"),
    INVALID_ID_PUESTOS("1713", "Invalid position id"),
    POSITION_ID_NULL("1714", "null position id"),
    POSITION_ID_FOUND("1715", "Position found"),

    //Modulo EmRolesEmpleado (1720 - 1729)
    INVALID_ROLE_ID("1720", "Invalid role id"),
    INVALID_ROLE_ID_LIST("1721", "Invalid role id list"),
    INVALID_EMPLOYEE_CODE_LIST("1722", "Invalid employee code list"),
    EM_ROLES_EMPLEADO_ALREADY_EXISTS("1723", "Rol-Empleado relation already exits"),
    EM_ROLES_EMPLEADO_NOT_FOUND("1724", "Rol-Empleado relation not found"),
    INVALID_ID_EMPLOYEE("1725", "invalid idCia employee"),
    EMPLOYEE_IS_RESPONSIBLE("1726", "Employee asigned as a Responsabile"),

    //CtSectores (1730 - 1739)
    SECTOR_NOT_FOUND("1730", "Sector not found"),
    SECTOR_ALREADY_EXISTS("1731", "Sector already exists"),
    SECTOR_NOT_FOUND_TO_UPDATE("1732", "Modifying non-existing sector"),
    SECTOR_NAME_NULL("1733", " Sectors name is null"),
    INVALID_ID_SECTOR("1734", "Invalid sector id"),

    //CtTiposActividad (1740 - 1749)
    TIPO_ACTIVIDAD_ALREADY_EXISTS("1740", "Activity already exists"),
    TIPO_ACTIVIDAD_NOT_FOUND_TO_UPDATE("1741", "Activity not found to update"),
    TIPO_ACTIVIDAD_NOT_FOUND("1742", "Activity not found"),
    INVALID_ID_TIPO_ACTIVIDAD("1743", "Invalid Activity id"),

    //TipoCliente(1750-1759)
    TIPO_CLIENTE_NOT_FOUND("1750", "TipoCliente no encontrado"),
    TIPO_CLIENTE_ALREADY_EXIST("1751", "El tipo Cliente ya existe"),
    TIPO_CLIENTE_NOT_FOUND_TO_UPDATE("1752", "Modificando tipo cliente inexistente"),
    TIPO_CLIENTE_NAME_NULL("1753", "Nombre del tipo cliente nula"),
    INVALID_ID_TIPO_CLIENTE("1754", "Id de tipo cliente inválido"),

    //Mantenimiento tipo desarrollo (1760- 1769)
    TIPO_DESARROLLO_NOT_FOUND("1760", "Development type not found"),
    TIPO_DESARROLLO_ALREADY_EXIST("1761", "Development type already exist"),
    ID_TIPO_DESARROLLO_NULL("1762", "Id of development type cannot be null"),

    //Tipos de Proyecto (1770 - 1779)
    PROJECT_TYPE_ALREADY_EXISTS("1770", "The Project Type already exists"),
    PROJECT_TYPE_NOT_FOUND("1771", "The Project Type is not found"),
    PROJECT_NOT_FOUND_TO_UPDATE("1772", "Modifying non existing Project Type"),
    PROJECT_TYPE_NOMBRE_NULL("1773", "Null Project Type Name"),
    INVALID_ID_PROJECT_TYPE("1775", "Inavlid Project Type ID"),

    //Unidades Ejecución (1780 - 1789)
    EU_ALREADY_EXISTS("1780", "Execution Unit already exists"),
    EU_NOT_FOUND("1781", "Execution Unit not found"),
    EU_NOT_FOUND_BY_NAME("1782", "Execution Unit not found by name"),
    ID_CIA_DIRECTOR_NULL("1783", "Null director idCia code"),
    ID_CIA_DIRECTOR_NOT_FOUND("1784", "Director not found"),
    INVALID_ID_EU("1785", "Invalid Execution Unit id"),
    EU_NOT_FOUND_TO_UPDATE("1786", "Modifying non existing Project Type"),

    //Contactos (1790 - 1799)
    CONTACTOS_NOT_FOUND("1790", "Contacto no encontrado"),
    CONTACTO_ALREADY_EXISTS("1791", "CtContactos already exists"),
    CONTACTO_NOT_FOUND_TO_UPDATE("1792", "Modifying non-existing CtContactos"),
    INVALID_ID_CONTACTO("1793", "Invalid CtContactos id"),
    INVALID_ID_CLIENTE_ONCONTACTO("1794", "Invalid id Cliente on CtContactos"),

    //Valores(1800-1809)
    VALORES_NOT_FOUND("1800", "CtValores not found"),
    VALORES_ALREADY_EXSISTS("1801", "CtValores already exists"),
    ID_VALORES_NULL("1802", "CtValores id is null"),
    VALORES_TYPE_NULL("1803", "CTValores type is null"),
    VALORES_VALUE_NULL("1804", "CtValores value is null"),
    VALORES_KEY_ALREADY_EXSISTS("1805", "CtValores key already exists"),

    // Módulo fichajes (1810 - 1899)
    CARD_NULL("1810", "Tarjeta nula"),
    REPEATED_EMPLOYEES_IDS("1811", "IDs de empleados repetidos en la lista proporcionada"),
    INIT_DATE_AFTER_ACTUAL("1812", "La fecha inicial es posterior a la fecha actual"),
    INVALID_SERCH_PARAMETERS("1813", "Algunos de los parámetros de búsqueda son nulos"),
    INIT_DATE_AFTER_FINAL("1814", "La fecha inicial es posterior a la fecha final"),
    ALREADY_CONNECTED_ERROR("1815", "El usuario está intentando fichar para cambiar su estado a conectado, pero ya está conectado"),
    ALREADY_DISCONNECTED_ERROR("1816", "El usuario está intentando fichar para cambiar su estado a desconectado, pero ya está desconectado"),
    ALREADY_PAUSED_ERROR("1817", "El usuario está intentando fichar para cambiar su estado a pausado, pero ya está pausado"),
    CHECK_OUT_UNRECOGNIZED("1818", "Tipo de fichaje de salida no reconocido"),
    NO_CHECK_OUT_REGISTER_FOUND("1819", "No se han encontrado registros en la base de datos que cumplan con los parámetros de búsqueda"),
    ACCESS_CONTROL_CONNECTION_ERROR("1820", "Fallo de conexión con el control de acceso"),
    USER_NOT_FOUND("1821", "Usuario no encontrado"),
    ACCESS_CONTROL_FAILED_REQUEST("1822", "El módulo de control de acceso no ha completado la operación correctamente"),
    CARD_ALREADY_REGISTER_FOR_EMPLOYEE("1823", "Este empleado ya tiene asignada una tarjeta. Elimina la tarjeta antes de asignarle una nueva"),
    EXTERNAL_USER_CARD_NOT_FOUND("1824", "Tarjeta de usuario externo no encontrada"),
    INVALID_ID_EXTERNAL_USER_CARD("1825", "ID de tarjeta de usuario externo no válida"),
    EXTERNAL_USER_CARD_ALREADY_EXISTS("1826", "La tarjeta de usuario externo ya existe"),
    LAST_SIGNS_DUMP_DATE_NOT_FOUND("1827", "Fecha de volcado de los últimos fichajes no encontrada en AC_MANTENIMIENTO_FICHAJES"),
    CARD_NOT_FOUND("1828", "Tarjeta del empleado no encontrada"),
    TEMPORARY_EMPLOYEE_CARD_ALREADY_EXISTS("1829", "La tarjeta temporal del empleado ya existe"),
    DATABASE_ACCESS_UPDATE_CARD_ERROR("1830", "Error de acceso a la base de datos al actualizar la tarjeta"),
    CARD_UPDATE_NOT_FOUND("1831", "No se encontró la tarjeta actualizada con ID de usuario: %s"),
    CARD_ALREADY_IN_USE("1823", "La tarjeta ya está en uso."),
    EMPLOYEE_PREPARATION_FAILED("1828", "Error al preparar el empleado para su registro."),
    INVALID_CARD_DATA("1832", "Datos de tarjeta inválidos"),
    MISSING_JUSTIFICATION("1833", "Es obligatorio introducir una justificación cuando se modifican fichajes ya existentes."),
    INVALID_REST_TIME("1834", "El tiempo de descanso no puede ser negativo ni superior a la duración total del fichaje."),

    //Modulo rentabilidad (1900- 1999)
    EXECUTION_DATA_SAVE_ERROR("1900", "Error when try to save or update an execution data register"),
    EMPLOYEE_NOT_ALLOWED_TO_SEE_EXECUTION_DATA("1901", "Employee has no permission to see execution data for the project"),
    EXECUTION_PAST_DATA_MODIFICATION_DENIED("1902", "Execution data modification denied because register is blocked"),
    STATE_OF_PROJECT_NOT_ALLOW_EXECUTION_MODIFICATION("1903", "RTs only can modify execution when state is 'agreement' or 'order'"),
    EMPLOYEE_NOT_ALLOWED_TO_EDIT_EXECUTION_DATA("1904", "Employee has no permission to edit execution data for the project"),
    TOTAL_PERCENTAGE_OF_PROGRESS_NOT_100("1905", "The total sum of the percentage of progress is not equal to 100"),
    EXECUTION_VALUE_FOR_HOURS_CAN_NOT_BE_NEGATIVE("1906", "Execution value for a hour field can not be negative"),
    EXECUTION_VALUE_FOR_COSTS_CAN_NOT_BE_NEGATIVE("1907", "Execution value for a cost field can not be negative"),
    EMPLOYEE_NOT_ALLOWED_TO_EDIT_OFFER_STATE("1908", "Employee has no permission to edit offer state for the project"),
    EMPLOYEE_NOT_ALLOWED_TO_EDIT_OFFER_STATE_IF_STATE_IS_NOT_PROPUESTA("1909", "Employee has no permission to edit offer state for the project"),
    OFFER_VALUE_NOT_FOUND("1910", "Offer value not found, can not calculate rentability"),
    EMPLOYEE_NOT_ALLOWED_TO_SEE_RENTABILITY_STATE("1911", "Employee has no permission to see rentability state for the project"),
    DUPLICATED_TOTAL_COST_REGISTERS("1912", "The project has duplicated total cost registers in database"),
    RENTABILITY_TOO_LOW("1913", "The current-final rentability is too low"),
    INICIAL_RENTABILITY_CANNOT_BE_NULL("1914", "Inicial Rentability value cannot be null"),

    //Compañia (1915 - 1925)

    COMPANY_NOT_FOUND("1915", "Company not found"),
    COMPANY_ALREADY_EXISTS("1916", "Company already exists"),
    INVALID_ID_COMPANY("1917", "Invalid company id"),
    COMPANY_COUNTRY_NULL("1918", "Company country is null"),
    COMPANY_REGION_NULL("1919", "Company region is null"),
    COMPANY_NAME_ALREADY_EXISTS("1920", "Company name already exists"),
    COMPANY_CIF_ALREADY_EXISTS("1921", "Company CIF already exists"),

    //Rentabilidad 2 (1926 - 1999)
    RENTABILITY_CALCULATION_TYPE_NOT_FOUND("1926", "Rentability calculation type not found"),
    RENTABILITY_CALCULATION_TYPE_ALREADY_EXISTS("1926", "Rentability calculation type already exists"),

    RENTABILITY_OFFER_VALUE_DOESNOT_EXIST("1927", "Rentability offer value does not exist"),

    OFFER_VALUE_PEDIDO_IS_NULL("1928", "    e1928: 'El estado del proyecto no puede ser pedido si el documento de pedido y/o oferta está vacío."),
    EMPLOYEE_NOT_ALLOWED_TO_SEE_RENTABILITY_STATE_ES("1929", "No dispone de permisos para ver la rentabilidad de este proyecto"),

    //Módulo Permisos(2000-2099)
    PERMISSION_ALREADY_EXIST("2000","Permission already exists"),
    PERMISSION_NOT_FOUND("2001","Permission not found"),
    PERMISSION_NAME_SAME("2002","Permission duplicated"),
    PERMISSION_ALREADY_CANCELED("2003","Permission already canceled"),
    PERMISSION_REQUEST_NOT_FOUND("2004","Permission request not found"),
    PERMISSION_REQUEST_ALREADY_EXIST("2005","Permission request already exists"),
    PERMISSION_ALREADY_USED("2006", "Permission type already in use"),
    PERMISSION_TYPE_NOT_FOUND("2007", "El tipo de permiso asociado no existe en la base de datos"),
    PERMISSION_TYPE_INACTIVE("2008", "El tipo de permiso asociado está inactivo"),

    FILE_NOT_FOUND("8000", "Fichero no encontrado"),
    FILE_SIZE_PROBLEM("8001", "Ha habido un problema con el tamaño del fichero."),
    UNKNOWN_INTERNAL_ERROR("9999", "Ha ocurrido un error no controlado. Revisar log de la aplicación."),

    // Lineas de negocio (2100 - 2199)
    LN_ALREADY_EXISTS("2100", "La línea de negocio ya existe"),
    LN_DOESNT_EXIST("2101", "La línea de negocio no existe");

    private final String code;
    private final String value;

    ErroresEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }
}