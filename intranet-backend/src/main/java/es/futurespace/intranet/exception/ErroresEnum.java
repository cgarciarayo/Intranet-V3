package es.futurespace.intranet.exception;


import es.futurespace.intranet.utils.EstadoIAEnum;

/**
 * Esta clase es un enumerado de los tipos de errores del back
 * @author: Intranet
 * @version: 23/06/2020
 */

public enum ErroresEnum {

    //En este enum se van a almacear los errores del back. Se van a utilizar códigos a partir del 600 y se va a agrupar
    //por módulos de funcionalidad

    //Errores generales (1000 - 1099)
    INVALID_DATES("1000", "Fechas incorrectas"),
    UNAUTHORIZED("1001", "Sesión caducada"),
    FORBIDDEN("1002", "Acceso denegado"),
    UNAUTHORIZED_ROL("1003", "Rol no autorizado"),
    NAME_NULL("1004", "null name"),
    MAX_LENGTH_FIELD_EXCEEDED("1005", "Maximum length exceeded"),
    //Errores específicos por módulo
    //Modulo IA (1100- 1199)
    INVALID_PROJECT_CODE("1100", "Código de proyecto no válido"),
    NOT_PROJECT_ASSOCIATED("1101", "No tiene proyectos asociados"),
    NOT_IMPUTATIONS_IN_PERIOD("1102", "No existen imputaciones para la consulta seleccionada"),
    NOT_EXECUTION_UNIT_ASSOCIATED("1103", "No tiene unidad de ejecución asociada"),
    NOT_EMPLOYEE_ASSOCIATED("1104", "No tiene empleados asociados como manager"),
    INVALID_EMPLOYEE_CODE("1105", "Código de empleado no válido"),
    INVALID_EXECUTION_UNIT("1106", "Código de unidad de ejecución no válido"),
    INVALID_ASSOCIATED_PROJECT_CODE("1107", "Código de proyecto asociado no válido"),
    INVALID_ASSOCIATED_EMPLOYEE_CODE("1108","Código de empleado asociado no válido"),
    INVALID_RT_ID("1109","Código de responsable técnico no válido"),
    INVALID_MANAGER_ID("1110","Código de manager no válido"),

    //Modulo Vacaciones (1200 - 1299)


    //Modulo Proyectos (1300 - 1399)
    INVALID_EXECUTION_UNIT_PROYECTO("1300","Código de unidad de ejecución no válido"),
    INVALID_CLIENT_ID("1301","Código de Cliente no válido"),
    INVALID_CLIENT_PM_TAM("1302","Código de Cliente existente pero el usuario no es PM ni TAM de dicho Cliente"),
    NOT_PROJECTS_FOUNDS("1303","No se han encontrado proyectos que cumplan los filtros de busqueda"),
    NOT_OFFER_ASSOCIATED_IN_LOST_STATUD("1304","Un proyecto en estado PERDIDA debe llevar asociada una Oferta."),
    PROJECT_OFERTA_GENERAL_ERROR("1305","Se ha encontrado un error durante el guardado de las ofertas"),
    PROJECT_OFERTA_LOGGED_USER_ERROR("1306","Error durante el guardado de la oferta. No ha sido posible guardar la oferta" +
      " perteneciente al proyecto. Error Empleado logeado"),
    ID_PROJECT_NULL("1307","Id del proyecto no puede ser nulo"),
    N_OFERTA_NOT_NULL("1308","NOferta no puede ser nulo"),
    N_VERSION_NOT_NULL("1309","NVersion no puede ser nulo"),
    N_REVISION_NOT_NULL("1310","NRevision no puede ser nulo"),
    ID_RESPONSABLE_COMERCIAL_NOT_NULL("1311","ID del responsable comercial no puede ser nulo"),
    OFERTA_NOT_FOUND("1312", "Oferta no encontrada"),

    //Modulo Solicitudes (1400 - 1499)
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT("1401","Error al actualizar la cuenta del empleado"),
    ERROR_EMPLOY_SHOW_BANK_ACCOUNT("1402","Error al mostrar la cuenta del empleado"),
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_MAIL("1403","Error al enviar el correo de actualizacion de cuenta bancaria"),
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_ENCRYPT("1404","Error al encriptarCuentaBancariaBBDD la cuenta bancaria"),
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_DENCRYPT("1405","Error al encriptarCuentaBancariaBBDD la cuenta bancaria"),
    ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_CREATE_ENCRYPT_KEY("1406","Error al crear la clave de encriptado y desencriptado"),
    ERROR_BANK_ACCOUNT_VALIDATION_NULL("1407","La cuenta bancaria introducida es nula"),
    ERROR_BANK_ACCOUNT_VALIDATION_EMPTY("1408","La cuenta bancaria introducida esta vacia"),
    ERROR_BANK_ACCOUNT_VALIDATION_GENERAL("1409","La cuenta bancaria no es valida"),
    ERROR_BANK_ACCOUNT_CIPHER("1410","Error al cifrar/descifrar la cuenta bancaria"),

    //Modulo comunicacion (1500 - 1599)
    DESCRIPTION_NULL("1501", "null description"),
    DOCUMENT_NOT_FOUND("1502", "document not found"),
    VIDEO_ID_NULL("1503","null video id"),
    DOCUMENT_ID_NULL("1504","null document id"),
    PUBLICATION_DATE_NULL("1505", "null publication date"),
    URL_NULL("1506", "null url"),
    VIDEO_NOT_FOUND("1507","video not found"),
    OFFICE_ID_NULL("1508","null office id"),




    //Modulo mantenimiento (1600 - 1799)

    //Calendario (1610 - 1619)
    INVALID_DAY("1611", "Invalid day"),

    //Estados CtCompromisos (1630 - 1639)
    COMMITMENT_NOT_FOUND("1630", "Commitment not found"),
    COMMITMENT_ALREADY_EXISTS("1731", "Commitment already exists"),
    COMMITMENT_NOT_FOUND_TO_UPDATE("1732", "Modifying non-existing commitment"),
    INVALID_ID_COMMITMENT("1733", "Invalid commitment id"),

    //Estados Oferta (1670 - 1679)
    ESTADO_OFERTA_NOT_FOUND("1670", "Offer status not found"),
    ESTADO_OFERTA_ALREADY_EXIST("1671", "Offer status already exist"),
    ID_ESTADO_OFERTA_NULL("1622","Id of offer status cannot be null"),

    //Modulo CtEstadosProyecto (1680-1689)
    ESTADOS_PROYECTO_NOT_FOUND("1680", "Proyect state not found"),
    ESTADOS_PROYECTO_ALREADY_EXISTS("1681", "Proyect state already exists"),
    ESTADOS_PROYECTO_NOT_FOUND_TO_UPDATE("1682", "Modifying non-existing Proyect state"),
    ESTADOS_PROYECTO_NAME_NULL("1683", " Proyect states name is null"),
    INVALID_ID_ESTADOS_PROYECTO("1684", "Invalid Proyect state id"),

    //Modulo CtProbabilidadVentas (1690-1699)
    PROBABILIDAD_VENTAS_NOT_FOUND("1690", "Sell Probability not found"),
    PROBABILIDAD_VENTAS_ALREADY_EXISTS("1691", "Sell Probability already exists"),
    PROBABILIDAD_VENTAS_NOT_FOUND_TO_UPDATE("1692", "Mdifying non-existing Sell Probability"),
    PROBABILIDAD_VENTAS_PROBABILITY_NULL("1693", "Sell Probability probability is null"),
    PROBABILIDAD_VENTAS_PROBABILITY_NOT_A_NUMBER("1694", "Sell Probability probability is not a number"),
    INVALID_ID_PROBABILIDAD_VENTAS("1695", "Invalid Sell Probability id"),
    PROBABILIDAD_VENTAS_PROBABILITY_EXCEEDED("1696", "Sell Probability above 100%"),

    //Modulo CtPuestos (1710 - 1719)
    PUESTOS_NOT_FOUND("1710", "Position not found"),
    PUESTO_ALREADY_EXISTS("1711", "Position already exists"),
    PUESTO_NOT_FOUND_TO_UPDATE("1712", "Modifying non-existing position"),
    INVALID_ID_PUESTOS("1713", "Invalid position id"),

    //CtSectores (1730 - 1739)
    SECTOR_NOT_FOUND("1730", "Sector not found"),
    SECTOR_ALREADY_EXISTS("1731", "Sector already exists"),
    SECTOR_NOT_FOUND_TO_UPDATE("1732", "Modifying non-existing sector"),
    SECTOR_NAME_NULL("1733", " Sectors name is null"),
    INVALID_ID_SECTOR("1734", "Invalid sector id"),

    //CtTiposActividad (1740 - 1749)
    TIPO_ACTIVIDAD_ALREADY_EXISTS("1740","Activity already exists" ),
    TIPO_ACTIVIDAD_NOT_FOUND_TO_UPDATE("1741", "Activity not found to update"),
    TIPO_ACTIVIDAD_NOT_FOUND("1742", "Activity not found"),
    INVALID_ID_TIPO_ACTIVIDAD("1743", "Invalid Activity id"),

    //TipoCliente(1750-1759)
    TIPOCLIENTE_NOT_FOUND("1750", "TipoCliente no encontrado"),
    TIPOCLIENTE_ALREADY_EXIST("1751", "El tipo Cliente ya existe"),
    TIPOCLIENTE_NOT_FOUND_TO_UPDATE("1752", "Modificando tipo cliente inexistente"),
    TIPOCLIENTE_NAME_NULL("1753", "Nombre del tipo cliente nula"),
    INVALID_ID_TIPOCLIENTE("1754", "Id de tipo cliente inválido"),

    //Mantenimiento tipo desarrollo (1760- 1769)
    TIPO_DESARROLLO_NOT_FOUND("1760", "Development type not found"),
    TIPO_DESARROLLO_ALREADY_EXIST("1761", "Development type already exist"),
    ID_TIPO_DESARROLLO_NULL("1762","Id of development type cannot be null"),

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
    CONTACTOS_NOT_FOUND("1790", "CtContactos not found"),
    CONTACTO_ALREADY_EXISTS("1791", "CtContactos already exists"),
    CONTACTO_NOT_FOUND_TO_UPDATE("1792", "Modifying non-existing CtContactos"),
    INVALID_ID_CONTACTO("1793", "Invalid CtContactos id"),
    INVALID_ID_CLIENTE_ONCONTACTO("1794", "Invalid id Cliente on CtContactos"),

    //Valores(1800-1810)
    VALORES_NOT_FOUND("1800","CtValores not found"),
    VALORES_ALREADY_EXSISTS("1801","CtValores already exists"),
    ID_VALORES_NULL("1802","CtValores id is null"),
    VALORES_TYPE_NULL("1803","CTValores type is null"),
    VALORES_VALUE_NULL("1804","CtValores value is null");


    //Modulo fichajes (1800 - 1899)


    private final String code;
    private final String value;

    ErroresEnum(String code, String value){
        this.code = code;
        this.value=value;
    }

    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }

    /*Check if the value is of any of the enums*/
    public static boolean containsValue(String value) {
        for (EstadoIAEnum status : EstadoIAEnum.values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        throw new IllegalArgumentException("the given parameter doesn't match any value error");
    }

    /*Check if the code is of any of the enums*/
    public static boolean containsCode (String code) {
        for (EstadoIAEnum status : EstadoIAEnum.values()) {
            if (status.getValue().equals(code)) {
                return true;
            }
        }
        throw new IllegalArgumentException("the given parameter doesn't match any code error");
    }
}
