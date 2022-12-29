package es.futurespace.intranet.utils.constants;

import lombok.NoArgsConstructor;

/**
 * Constantes definidas para los mensajes de error de la aplicacion
 */
@NoArgsConstructor
public class ErrorConstants {

    public static final String MSGERROR_NO_EXISTE_LOGIN = "No existe usuario logeado";

    //////////////////////////////CONTROLADORES/////////////////////////

    //////////////////////ImputacionesActividad controller//////////////////////
    public static final String MSGERROR_NO_PUEDE_CONSULTAR_IA = "No puede consultar la ia semanal de otro empleado";
    //////////////////////DomiciliosEmpleadoController controller//////////////////////
    public static final String MSGERROR_SOLO_PUEDE_LISTAR_DOMICILIOS = "Solo listar los domicilios el dueño del los mismos o un ADMIN";
    public static final String MSGERROR_SOLO_CREAR_PUEDE_CAMBIAR_DOMICILIO = "Solo crear cambiar el domicilio el dueño del mismo o un ADMIN ";
    public static final String MSGERROR_SOLO_PUEDE_CAMBIAR_DOMICILIO = "Solo puede cambiar el domicilio el dueño del mismo o un ADMIN ";
    //////////////////////Empleados controller//////////////////////
    public static final String MSGERROR_USUARIO_SIN_PRIVILEGIOS_NO_PUEDE_ACCEDER = "Un usuario sin privilegios no puede acceder a la informacion de otro empleado ";
    //////////////////////Vacaciones controller//////////////////////
    public static final String MSGERROR_SOLO_PUEDE_SOLICITAR_VACACIONES = "Solo puede solicitar vacaciones el mismo empleado o un ADMIN ";

}

