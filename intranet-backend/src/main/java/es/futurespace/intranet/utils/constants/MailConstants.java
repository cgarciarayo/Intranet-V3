package es.futurespace.intranet.utils.constants;

/**
 * Contiene las constantes utilizadas para mandar correos
 */
public class MailConstants {

    private MailConstants() {}

    public static final String CORREO_INTERNO = "mail.interno";

    /* CuentaBancariaServiceImpl */
    public static final String EMPLEADO_SUBJECT = "Solicitud modificación cuenta bancaria - Empleado: %s %s %s ";
    public static final String EMPLEADO_BODY = " %s %s %s ha modificado su número de cuenta bancaria. Puede visualizarlo en la modificación del empleado.";    /*ProyectosEmpleadosResource*/
    /*ProyectosEmpleadosResource*/
    public static final String PROYECTO_IMPUTADO_SUBJECT = "Ha sido asignado al proyecto %s - %s ";
    public static final String PROYECTO_IMPUTADO_BODY = "Se le ha asignado al proyecto <strong> %s </strong> con ID: <strong> %s </strong>";

    /*ProyectoResource*/
    public static final String AMPLIACION_PRESUPUESTO_SUBJECT = "Ampliación del presupuesto del proyecto %s - %s ";
    public static final String AMPLIACION_PRESUPUESTO_BODY = "Como Responsable Técnico del proyecto con ID: <strong> %s </strong>, se " +
            "informa que el presupuesto ha sido ampliado. Por favor, acceda a la Intranet para actualizar los datos correspondientes.";
    public static final String ASOCIACION_HIJO_SUBJECT = "Asociación del proyecto hijo %s al proyecto padre %s";
    public static final String ASOCIACION_HIJO_BODY = "Se informa que se ha asociado el proyecto hijo <strong> %s </strong> - <strong> %s </strong> " +
            "al proyecto padre <strong> %s </strong> - <strong> %s </strong>";
    public static final String DESASOCIACION_HIJO_SUBJECT = "Desasociación del proyecto hijo %s del proyecto padre %s";
    public static final String DESASOCIACION_HIJO_BODY = "Se informa que se ha desasociado el proyecto hijo <strong> %s </strong> - <strong> %s </strong> " +
            "del proyecto padre <strong> %s </strong> - <strong> %s </strong>";
    public static final String CAMBIO_ESTADO_SUBJECT = "Rentabilidad del proyecto %s - %s";
    public static final String CAMBIO_ESTADO_BODY = "El proyecto <strong> %s - %s </strong> ha cambiado su estado a %s. Por favor, " +
            "acceda a la Intranet para actualizar los datos de su competencia correspondientes.";


    public static final String GESTOR_DOCUMENTAL_SUBJECT = "Gestión documental: Creación del proyecto %s - %s ";
    public static final String GESTOR_DOCUMENTAL_BODY = "Buenas tardes, <br>Solicito la creación de la carpeta del siguiente proyecto: \n" +
            "<br> Código: %s " +
            "<br> Nombre: %s " +
            "<br> Responsable comercial: %s %s %s. " +
            "<br> Project Leader: %s. " +
            "<br> Team: %s " +
            "<br><br>Muchas gracias. " +
            "<br>Un saludo. <br><br>";

    public static final String RENTABILIDAD_PADRE_SUBJECT = "Cálculo de la rentabilidad del proyecto %s - %s ";
    public static final String RENTABILIDAD_PADRE_BODY = "Para el cálculo de la rentabilidad del proyecto %s - %s, " +
            "la suma del valor oferta de todos sus proyectos hijos debe ser la totalidad de su valor oferta. <br><br>";


    /////////////////////////////////////////////////Módulo de vacaciones\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    public static final String INFORMATIVE_VACATION_REQUEST_MAIL = "Este correo es informativo, no requiere de ninguna accion.<br>";
    public static final String NOT_INFORMATIVE_VACATION_REQUEST_MAIL = "Esta accion requiere de su validación en la web de la intranet.<br>";
    public static final String URGENT_VACATION_VALIDATION_MAIL_BODY = "Esta solicitud requiere de validacion inmediata ya que comienza el proximo dia laboral.<br>";
    public static final String URGENT_VACATION_VALIDATION_MAIL_SUBJET = "[URGENTE] ";


    public static final String SAVE_VACATION_REQUEST_MANAGER_SUBJECT = "Solicitud Vacaciones Manager - Empleado: %s";
    public static final String SAVE_VACATION_REQUEST_MANAGER_BODY = "El empleado %s ha solicitado vacaciones para los periodos %s.<br>";

    public static final String SAVE_VACATION_REQUEST_PL_SUBJECT = "Solicitud Vacaciones - Empleado: %s";
    public static final String SAVE_VACATION_REQUEST_PL_BODY = "El empleado %s asignado al proyecto %s ha solicitado vacaciones para los periodos %s.<br>";

    public static final String SAVE_VACATION_REQUEST_RRHH_SUBJECT = "Solicitud Vacaciones RRHH - Empleado: %s";
    public static final String SAVE_VACATION_REQUEST_RRHH_BODY = "El empleado %s ha solicitado vacaciones para los periodos %s.<br>";

    public static final String SAVE_VACATION_REQUEST_EMPLOYEE_SUBJECT = "Solicitud Vacaciones - Empleado: %s";
    public static final String SAVE_VACATION_REQUEST_EMPLOYEE_BODY = "Has realizado correctamente una solicitud de vacaciones para los periodos %s. " +
            "La solicitud esta pendiente de validación.<br>";

    public static final String CANCEL_VACATION_REQUEST_MANAGER_SUBJECT = "Cancelacion Vacaciones Manager - Empleado: %s";
    public static final String CANCEL_VACATION_REQUEST_MANAGER_BODY = "El empleado %s ha cancelado sus vacaciones para los periodos %s.<br>";

    public static final String CANCEL_VACATION_REQUEST_PL_SUBJECT = "Cancelacion Vacaciones - Empleado: %s";
    public static final String CANCEL_VACATION_REQUEST_PL_BODY = "El empleado %s asignado al proyecto %s ha cancelado sus vacaciones para los periodos %s.<br>";

    public static final String CANCEL_VACATION_REQUEST_RRHH_SUBJECT = "Cancelacion Vacaciones RRHH - Empleado: %s";
    public static final String CANCEL_VACATION_REQUEST_RRHH_BODY = "El empleado %s ha cancelado sus vacaciones para los periodos periodo %s.<br>";

    public static final String CANCEL_VACATION_REQUEST_EMPLOYEE_SUBJECT = "Cancelacion Vacaciones - Empleado: %s";
    public static final String CANCEL_VACATION_REQUEST_EMPLOYEE_BODY = "Has cancelado correctamente la solicitud de vacaciones para los periodos %s.<br>";


    public static final String REMINDER_VACATION_REQUEST_MANAGER_SUBJECT = "Recordatorio Validación Vacaciones Manager - Empleado: %s";
    public static final String REMINDER_VACATION_REQUEST_MANAGER_BODY = "Las solicitud de vacaciones del empleado %s para el periodo %s - %s. Requieren de su validación <br>";

    public static final String REMINDER_VACATION_REQUEST_PL_SUBJECT = "Recordatorio Validación Vacaciones - Empleado: %s";
    public static final String REMINDER_VACATION_REQUEST_PL_BODY = "Las solicitud de vacaciones del empleado %s asignado al proyecto %s para el periodo %s - %s. Requieren de su validación <br>";

    public static final String REMINDER_VACATION_REQUEST_RRHH_SUBJECT = "Recordatorio Validación Vacaciones RRHH - Empleado: %s";
    public static final String REMINDER_VACATION_REQUEST_RRHH_BODY = "Las solicitud de vacaciones del empleado %s para el periodo %s - %s. Requieren de su validación <br>";

    public static final String REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_SUBJECT = "[AVISO] Vacaciones - Recordatorio carga de dias de vacaciones futuras";
    public static final String REMINDER_RRHH_SET_NEXT_YEAR_VACATION_DATA_BODY = "Quedan 7 días para que se incluyan los días de vacaciones futuras a todos los empleados. " +
            "Por favor, actualice el calendario y la fecha de caducidad de las vacaciones pasadas para que no haya problemas a la hora de las solicitudes.<br>";

    public static final String UPDATE_SUCCESS_NEXT_YEAR_VACATION_DATA_SUBJECT = "[AVISO] Vacaciones - Carga de dias de vacaciones futuras correcta";
    public static final String UPDATE_SUCCESS_NEXT_YEAR_VACATION_DATA_BODY = "Se han cargado correctamente los dias de vacaciones futuras a todos los empleados.";

    public static final String UPDATE_ERROR_NEXT_YEAR_VACATION_DATA_SUBJECT = "[AVISO] Vacaciones - Fallo al cargar dias de vacaciones futuras";
    public static final String UPDATE_ERROR_NEXT_YEAR_VACATION_DATA_BODY = "Ha ocurrido un error durante la carga de los dias de vacaciones futuras a todos los empleados.<br>" +
            "Por favor, póngase en contacto con administración para solucionar el problema.<br>";

    public static final String UPDATE_SUCCESS_NEW_YEAR_VACATION_DATA_SUBJECT = "[AVISO] Vacaciones - Actualización contadores de vacaciones correcta";
    public static final String UPDATE_SUCCESS_NEW_YEAR_VACATION_DATA_BODY = "Se han actualizado correctamente los contadores de dias de vacaciones de todos los empleados para este año.<br>";

    public static final String UPDATE_ERROR_NEW_YEAR_VACATION_DATA_SUBJECT = "[AVISO] Vacaciones - Fallo al actualizar contadores de vacaciones";
    public static final String UPDATE_ERROR_NEW_YEAR_VACATION_DATA_BODY = "Ha ocurrido un error al actualizar los contadores de vacaciones de todos los empleados para este año.<br>" +
            "Por favor, póngase en contacto con administración para solucionar el problema.<br>";

    ///////////////////////////////////////////////Validación de vacaciones\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    public static final String MANAGER_PENDIENTE_SUBJECT = "[AVISO] Solicitud Vacaciones Manager - Empleado %s ";
    public static final String MANAGER_PENDIENTE_BODY = "Ha recibido una solicitud de vacaciones del empleado %s para " +
            "los periodos %s <br><br>";

    public static final String RRHH_PENDIENTE_SUBJECT = "[AVISO] Solicitud Vacaciones RRHH - Empleado %s ";
    public static final String RRHH_PENDIENTE_BODY = "Ha recibido una solicitud de vacaciones del empleado %s para " +
            "los periodos %s <br><br>";

    public static final String VACATION_REQUEST_VALIDATED_BY_PLS_SUBJECT = "[AVISO] VACACIONES - Solicitud %s validada " +
            "por todos los PLs/validadores";
    public static final String VACATION_REQUEST_VALIDATED_BY_PLS_BODY = "Los PLs y/o validadores de los proyectos han " +
            "validado tu solicitud de vacaciones con código %s para los periodos %s. El siguiente paso es recibir la " +
            "validación de tu manager. <br/><br/>";

    public static final String VACATION_REQUEST_VALIDATED_BY_PLS_AND_MANAGER_SUBJECT = "[AVISO] VACACIONES - Solicitud" +
            " %s validada por el manager y todos los PLs/validadores";
    public static final String VACATION_REQUEST_VALIDATED_BY_PLS_AND_MANAGER_BODY = " Tu manager y los PLs y/o " +
            "validadores de los proyectos han validado tu solicitud de vacaciones con código %s para los periodos %s. " +
            "Solo te queda recibir la validación de RRHH. <br/><br/>";

    public static final String VACATION_REQUEST_HEADER = "[AVISO] Vacaciones - Solicitud %s ";

    public static final String VACATION_REQUEST_REJECTED_BY_PL_SUBJECT = VACATION_REQUEST_HEADER +
            "rechazada por el PL/validador";
    public static final String VACATION_REQUEST_REJECTED_BY_PL_BODY = "El PL/validador %s ha rechazado tu solicitud de " +
            "vacaciones con código %s para los periodos %s. Argumenta el siguiente motivo: <br/><br/>  <i>%s</i> <br/><br/>";

    public static final String VACATION_REQUEST_VALIDATED_BY_MANAGER_SUBJECT = VACATION_REQUEST_HEADER +
            "validada por el manager";
    public static final String VACATION_REQUEST_VALIDATED_BY_MANAGER_BODY = "Tu manager %s ha validado tu solicitud de " +
            "vacaciones con código %s para los periodos %s. Solo te queda recibir la validación de RRHH. <br/><br/>";

    public static final String VACATION_REQUEST_REJECTED_BY_MANAGER_SUBJECT = VACATION_REQUEST_HEADER +
            "rechazada por el manager";
    public static final String VACATION_REQUEST_REJECTED_BY_MANAGER_BODY = "Tu manager %s ha rechazado tu solicitud de " +
            "vacaciones con código %s para los periodos %s. Argumenta el siguiente motivo: <br/><br/>  <i>%s</i> <br/><br/>";

    public static final String VACATION_REQUEST_VALIDATED_BY_RRHH_SUBJECT = VACATION_REQUEST_HEADER +
            "validada por RRHH";
    public static final String VACATION_REQUEST_VALIDATED_BY_RRHH_BODY = "Vacaciones validadas por RRHH correspondientes a los periodos %s, " +
            "disfrute de sus vacaciones. <br>";

    public static final String VACATION_REQUEST_REJECTED_BY_RRHH_SUBJECT = VACATION_REQUEST_HEADER +
            "rechazadas por RRHH";
    public static final String VACATION_REQUEST_REJECTED_BY_RRHH_BODY = "Vacaciones rechazadas por RRHH correspondientes a los periodos %s. Argumenta el siguiente motivo:  <br/><br/>  <i>%s</i> <br/><br/>";

    public static final String VACATION_REQUEST_REJECTED_BY_RRHH_PL_SUBJECT = "[AVISO] Rechazo Vacaciones - Empleado %s ";
    public static final String VACATION_REQUEST_REJECTED_BY_RRHH_PL_BODY = "Las vacaciones solicitadas por el empleado <strong> %s </strong> asignado al proyecto %s, " +
            "correspondientes a los periodos %s, han sido rechazadas por RRHH. Argumenta el siguiente motivo:  <br/><br/>  <i>%s</i> <br/><br/>";

    public static final String VACATION_REQUEST_REJECTED_BY_RRHH_MANAGER_SUBJECT = "Rechazo Vacaciones Manager - Empleado %s ";
    public static final String VACATION_REQUEST_REJECTED_BY_RRHH_MANAGER_BODY = "Las vacaciones solicitadas por el empleado <strong> %s </strong>" +
            "correspondientes a los periodos %s, han sido rechazadas por RRHH. Argumenta el siguiente motivo:  <br/><br/>  <i>%s</i> <br/><br/>";

    /////////////////////////////////////////////////Módulo de fichajes///////////////////////////////////////////////
    public static final String OVERTIME_OFFICE_NOTIFICATION_SUBJECT = "[AVISO] Fichajes - Periodo de fichaje prolongado";
    public static final String OVERTIME_OFFICE_NOTIFICATION_BODY = "El tiempo que ha pasado desde el último " +
            "fichaje de entrada a la oficina se ha prolongado mas de %s horas. Si no se detecta un fichaje de salida " +
            "antes de la fecha y hora %s, se cerrará su fichaje automáticamente.<br/><br/>";
    public static final String OVERTIME_ONLINE_NOTIFICATION_SUBJECT = "[AVISO] Fichajes - Tiempo de conexión prolongado";
    public static final String OVERTIME_ONLINE_NOTIFICATION_BODY = "El tiempo que ha pasado desde el último " +
            "fichaje de conexión online se ha prolongado mas de %s horas. Si no se detecta un fichaje de desconexión " +
            "antes de la fecha y hora %s, se cerrará su fichaje automáticamente.<br/><br/>";

    public static final String OVERTIME_OFFICE_NOTIFICATION_RESEND_SUBJECT = "[AVISO] Fichajes - Periodo de fichaje prolongado";
    public static final String OVERTIME_OFFICE_NOTIFICATION_RESEND_BODY = "El tiempo que ha pasado desde el último " +
            "fichaje de entrada a la oficina se ha prolongado mas de %s horas. Si no se detecta un fichaje de salida " +
            "antes de la fecha y hora %s, se cerrará su fichaje automáticamente.<br/><br/>";
    public static final String OVERTIME_ONLINE_NOTIFICATION_RESEND_SUBJECT = "[AVISO] Fichajes - Recordatorio tiempo de conexión prolongado";
    public static final String OVERTIME_ONLINE_NOTIFICATION_RESEND_BODY = "El tiempo que ha pasado desde el último " +
            "fichaje de conexión online se ha prolongado mas de %s horas. Si no se detecta un fichaje de desconexión " +
            "antes de la fecha y hora %s, se cerrará su fichaje automáticamente.<br/><br/>";

    public static final String CUT_OF_OFFICE_NOTIFICATION_SUBJECT = "[AVISO] Fichajes - Periodo de fichaje superado";
    public static final String CUT_OF_OFFICE_NOTIFICATION_BODY = "Ha superado el límite de %s horas que puede " +
            "permanecer con un fichaje de entrada en la oficina y no se ha detectado ningún fichaje de salida antes de" +
            " la fecha y hora limite %s. Debido a esto se ha cerrado su fichaje automáticamente.<br/><br/>";
    public static final String CUT_OF_ONLINE_NOTIFICATION_SUBJECT = "[AVISO] Fichajes - Tiempo de conexión superado";
    public static final String CUT_OF_ONLINE_NOTIFICATION_BODY = "Ha superado el límite de %s horas que puede " +
            "permanecer con un fichaje online y no se ha detectado ningún fichaje de salida antes de" +
            " la fecha y hora limite %s. Debido a esto se ha cerrado su fichaje automáticamente.<br/><br/>";

    public static final String CUT_OF_ONLINE_NOTIFICATION_TO_MANAGER_SUBJECT = "[AVISO] Fichajes - El empleado %s ha " +
            "superado el tiempo de conexión";
    public static final String CUT_OF_ONLINE_NOTIFICATION_TO_MANAGER_BODY = "El empleado %s con código %s ha superado" +
            " el límite de %s horas que puede permanecer con un fichaje online y no se ha detectado" +
            " ningún fichaje de salida antes de la fecha y hora limite %s. Debido a esto se le ha cerrado su fichaje" +
            " automáticamente.<br/><br/>";

    ////////////////////////////////////////////////Módulo de validadores///////////////////////////////////////////////
    public static final String EMPLOYEE_ASSIGNED_AS_VALIDATOR_OF_PROJECT_SUBJECT = "Has sido asignado como validador " +
            "del proyecto %s";
    public static final String EMPLOYEE_ASSIGNED_AS_VALIDATOR_OF_PROJECT_BODY = "Has sido asignado como validador del " +
            "proyecto con código %s y nombre '%s'.<br/><br/>";

    ////////////////////////////////////////////////Módulo de responsables//////////////////////////////////////////////
    public static final String EMPLOYEE_ASSIGNED_AS_RT_OF_PROJECT_SUBJECT = "Has sido asignado como RT " +
            "del proyecto %s";
    public static final String EMPLOYEE_ASSIGNED_AS_RT_OF_PROJECT_BODY = "Has sido asignado como RT del " +
            "proyecto con código %s y nombre '%s'.<br/><br/>";

    public static final String EMPLOYEE_ASSIGNED_AS_RC_OF_PROJECT_SUBJECT = "Has sido asignado como RC " +
            "del proyecto %s";
    public static final String EMPLOYEE_ASSIGNED_AS_RC_OF_PROJECT_BODY = "Has sido asignado como RC del " +
            "proyecto con código %s y nombre '%s'.<br/><br/>";

    /////////////////////////////////////Módulo de Proyectos - Equipo de trabajo////////////////////////////////////////
    public static final String EMPLOYEE_ASSIGNED_AS_WORKTEAM_OF_PROJECT_SUBJECT = "Has sido asignado como miembro del " +
            "equipo de trabajo del proyecto %s";
    public static final String EMPLOYEE_ASSIGNED_AS_WORKTEAM_OF_PROJECT_BODY = "Has sido asignado como miembro del equipo" +
            "de trabajo del proyecto con código %s y nombre '%s'. Ya puedes validar imputaciones a este proyecto.<br/><br/>";

    //EmailService

    public static final String ENV_MAIL_RRHH = "mail.rrhh";
    //Cambiar en producción
    public static final String ENV_MAIL_ASESORIA = "mail.asesoria";

    //AlarmaEventoManager
    public static final String MAIL_NOT_SENT = "Mail no enviado: {}";

}