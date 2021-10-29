package es.futurespace.intranet.utils.definitions;

/**
 * Constants and definitions of whole project
 */
public class IntranetGlobalDefinitions {
    public static final String CONTACTORESOURCE_ENTITY_NAME = "contacto";
    public static final String  EMPLEADORESOURCE_ERROR_ERROR_MAIL = "Error al enviar el mail";

    /* OfertasResource */

    /* Entity */
    public static final String OFERTASRESOURCE_ENTITY_NAME = "PrOfertas";

    /* Error Messages */
    public static final String OFERTASRESOURCE_ERROR_MESSAGE_REQUIRED_FIELD_MISSING_DEFAULT = "Rellena todos los campos obligatorios";
    public static final String OFERTASRESOURCE_ERROR_KEY_REQUIRED_FIELD_MISSING_DEFAULT = "id";
    public static final String OFERTASRESOURCE_ERROR_LOGIN_DEFAULT = "No existe usuario logeado";

    /* ProyectoResource */

    /* Entity */
    public static final String PROYECTORESOURCE_ENTITY_NAME = "Proyecto";

    /* Error Messages */
    public static final String PROYECTORESOURCE_ERROR_KEY_DESCRIPCION_NULL = "description Null";
    public static final String PROYECTORESOURCE_ERROR_MESSAGE_DESCRIPCION_EXISTS = "Descripción existente";

    /* ValidadoresServiceImpl */

    /* Entity */
    public static final String VALIDADORESRESOURCE_ENTITY_NAME = "Validadores";

    /* Error Messages */
    public static final String VALIDADORESRESOURCE_ERROR_KEY_RELACION_EXISTS = "relacion exist";
    public static final String  VALIDADORESRESOURCE_ERROR_MESSAGE_ALREADY_EXISTS = "A new validator employ already asigned in a proyect";

    /*Confirmation Messages*/
    public static final String VALIDADORESRESOURCE_CONFIRMATION_BAJA = "baja validadores";

    public IntranetGlobalDefinitions() {
    }

}
