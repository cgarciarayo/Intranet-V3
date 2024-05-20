package es.futurespace.intranet.utils.constants;

/**
 * Constantes de la aplicación a nivel de API. Se compone de los diferentes datos indicados en los controladores
 */
public class ApiConstants {

    private ApiConstants() {
    }

    /**
     * The constant PATH.
     */
    public static final String PATH = "/";

    /**
     * The constant API_PATH.
     */
    public static final String API_PATH = PATH + "api";

    /////////////////////// URL COMUNES /////////////////////////////////

    /**
     * The constant EXPORTAR_INFORME.
     */
    public static final String EXPORTAR_INFORME = PATH + "exportarInforme";

    /**
     * The constant EMPLEADO.
     */
    public static final String EMPLEADO = PATH + "empleado";

    /**
     * The constant UPDATE.
     */
    public static final String UPDATE = PATH + "update";

    /**
     * The constant ORIGIN_VIEW.
     */
    public static final String ORIGIN_VIEW = PATH + "{originView}";

    /////////////////////////////COMUNICACION CONTROLLER///////////////////////////////

    /**
     * The constant COMUNICACIONCONTROLLER_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_PATH = API_PATH + PATH + "communication";

    /**
     * The constant COMUNICACIONCONTROLLER_DOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_DOCUMENTOS_PATH = PATH + "documents";

    /**
     * The constant COMUNICACIONCONTROLLER_INCORPORARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_INCORPORARDOCUMENTOS_PATH = COMUNICACIONCONTROLLER_DOCUMENTOS_PATH + PATH + "new";

    /**
     * The constant COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH = COMUNICACIONCONTROLLER_DOCUMENTOS_PATH + UPDATE;

    /**
     * The constant COMUNICACIONCONTROLLER_BORRARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_BORRARDOCUMENTOS_PATH = COMUNICACIONCONTROLLER_DOCUMENTOS_PATH + PATH + "delete";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH = COMUNICACIONCONTROLLER_DOCUMENTOS_PATH + PATH + "getUrl";

    /**
     * The constant COMUNICACIONCONTROLLER_VIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_VIDEOS_PATH = PATH + "videos";

    /**
     * The constant COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH = COMUNICACIONCONTROLLER_VIDEOS_PATH + PATH + "new";

    /**
     * The constant COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH = COMUNICACIONCONTROLLER_VIDEOS_PATH + UPDATE;

    /**
     * The constant COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH = COMUNICACIONCONTROLLER_VIDEOS_PATH + PATH + "delete";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH = COMUNICACIONCONTROLLER_VIDEOS_PATH + PATH + "tiposVideo";


    /////////////////////////////FEED READER///////////////////////////////

    /**
     * The constant FEEDREADERCONTROLLER_PATH.
     */
    public static final String FEEDREADERCONTROLLER_PATH = API_PATH + PATH + "feedreader";

    /**
     * The constant FEEDREADERCONTROLLER_OBTENERPOSTSINTERNOSPATH.
     */
    public static final String FEEDREADERCONTROLLER_OBTENERPOSTSINTERNOS_PATH = PATH + "getInternalBlogPosts2";

    /**
     * The constant FEEDREADERCONTROLLER_OBTENERPOSTSPUBLICOS_PATH.
     */
    public static final String FEEDREADERCONTROLLER_OBTENERPOSTSPUBLICOS_PATH = PATH + "getPublicBlogPosts";

    /////////////////////////////FICHAJES CONTROLLER///////////////////////////////

    /**
     * The constant FICHAJESCONTROLLER_FICHAJEONLINE_PATH.
     */
    public static final String FICHAJESCONTROLLER_FICHAJEONLINE_PATH = PATH + "fichajesOnline";

    /**
     * The constant FICHAJESCONTROLLER_CREARFICHAJEONLINE_PATH.
     */
    public static final String FICHAJESCONTROLLER_CREARFICHAJEONLINE_PATH = FICHAJESCONTROLLER_FICHAJEONLINE_PATH + PATH + "fichaje{tipoFichaje}";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERESTADOCONEXION_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERESTADOCONEXION_PATH = FICHAJESCONTROLLER_FICHAJEONLINE_PATH + PATH + "estadoConexion";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERHORAACTUAL_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERHORAACTUAL_PATH = FICHAJESCONTROLLER_FICHAJEONLINE_PATH + PATH + "horaActualBBDD";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERTIEMPOCONEXION_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERTIEMPOCONEXION_PATH = FICHAJESCONTROLLER_FICHAJEONLINE_PATH + PATH + "tiempoConexion";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERULTIMOFICHAJETIPO_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERULTIMOFICHAJETIPO_PATH = FICHAJESCONTROLLER_FICHAJEONLINE_PATH + PATH + "ultimoFichajePorTipo";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERTIEMPOSPAUSA_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERTIEMPOSPAUSA_PATH = FICHAJESCONTROLLER_FICHAJEONLINE_PATH + PATH + "tiemposPausa";

    /**
     * The constant FICHAJESCONTROLLER_FICHAJE_PATH.
     */
    public static final String FICHAJESCONTROLLER_FICHAJE_PATH = PATH + "fichajes";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERIDSEMPLEADOS_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERIDSEMPLEADOS_PATH = FICHAJESCONTROLLER_FICHAJE_PATH + PATH + "ids" + PATH;

    /**
     * The constant FICHAJESCONTROLLER_OBTENERERRONEOS_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERERRONEOS_PATH = PATH + "fichajesErroneos" + PATH;

    /**
     * The constant FICHAJESCONTROLLER_EXPORTAR_PATH.
     */
    public static final String FICHAJESCONTROLLER_EXPORTAR_PATH = FICHAJESCONTROLLER_FICHAJE_PATH + EXPORTAR_INFORME + PATH;

    /**
     * The constant FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH = FICHAJESCONTROLLER_FICHAJE_PATH + PATH + "horasTotales";

    /**
     * The constant FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH.
     */
    public static final String FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH = FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH + EXPORTAR_INFORME;

    /////////////////////////////GESTIÓN TARJETAS CONTROLLER///////////////////////////////

    /**
     * The constant GESTIONTARJETASCONTROLLER_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_PATH = PATH + "gestionTarjetas";

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASEMPLEADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASEMPLEADOS_PATH = GESTIONTARJETASCONTROLLER_PATH + PATH + "tarjetasEmpleados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASRASPBERRY_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASRASPBERRY_PATH = GESTIONTARJETASCONTROLLER_PATH + PATH + "tarjetasRaspberrys";

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH = GESTIONTARJETASCONTROLLER_PATH + PATH + "tarjetasInvitados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_CREARTARJETASTEMPORALES_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_CREARTARJETASTEMPORALES_PATH = PATH + "tarjetasTemporalesEmpleados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_CREARTARJETASINVITADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_TARJETASINVITADOS_PATH = PATH + "tarjetasInvitados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASEMPLEADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASEMPLEADOS_PATH = PATH + "tarjetasEmpleados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_BORRARTARJETAINVITADO_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_BORRARTARJETAINVITADO_PATH = PATH + "tarjetas/usuarioExterno/{idUsuario}";

    /**
     * The constant GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH = PATH + "tarjetas" + EMPLEADO + PATH + "{idCiaEmpleado}";

    /////////////////////////////IA IMPUTACIONES PROYECTOS CONTROLLER///////////////////////////////
    /**
     * The constant IMPUTACIONESPROYECTOSCONTROLLER_PATH.
     */
    public static final String IMPUTACIONESPROYECTOSCONTROLLER_PATH = API_PATH + PATH + "imputacionesProyectos";


    /////////////////////////////IA IMPUTACIONES HORAS CONTROLLER///////////////////////////////

    /**
     * The constant IMPUTACIONESHORASCONTROLLER_PATH.
     */
    public static final String IACONTROLLER_PATH = API_PATH + PATH + "ia";

    /**
     * The constant IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH.
     */
    public static final String IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH = PATH + "informes" + EMPLEADO;

    /**
     * The constant IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH.
     */
    public static final String IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH = PATH + "informes" + EMPLEADO + EXPORTAR_INFORME;

    /////////////////////////////IMPUTACIONES ACTIVIDAD CONTROLLER///////////////////////////////

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMANAL_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMANAL_PATH = PATH + "ia-por-semana";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVACACIONESIASEMANAL_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVACACIONESIASEMANAL_PATH = PATH + "ia-vacaciones-por-semana";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASRECHAZADAS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASRECHAZADAS_PATH = PATH + "ia-rechazada";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIASEMANAL_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIASEMANAL_PATH = PATH + "save-ia";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIALARGOPLAZO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIALARGOPLAZO_PATH = PATH + "save-iaLargoPlazo";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONES_PATH = PATH + "estadosImputacionesEmpleados";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESMANAGER_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESMANAGER_PATH = PATH + "estadosImputacionesManager";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESRT_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESRT_PATH = PATH + "estadosImputacionesRt";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERINFORMESPRODUCTIVIDAD_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERINFORMESPRODUCTIVIDAD_PATH = PATH + "informes-productividad";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARINFORMESPRODUCTIVIDAD_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARINFORMESPRODUCTIVIDAD_PATH = PATH + "informes-productividad-exportar";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARCONSULTAESTADO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARCONSULTAESTADO_PATH = PATH + "consulta-estado-exportar";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH = PATH + "consultas";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESEMPLEADOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESEMPLEADOS_PATH = IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH + ORIGIN_VIEW;

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARIMPUTACIONESEMPLEADOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARIMPUTACIONESEMPLEADOS_PATH = IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH + ORIGIN_VIEW + EXPORTAR_INFORME;

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARESTADOVALIDACIONES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARESTADOVALIDACIONES_PATH = IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH + PATH + "estadoValidaciones" + EXPORTAR_INFORME;

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOIAS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOIAS_PATH = PATH + "getEstados";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMPLEADOESTADO_PATH.
     * todo: CAMBIAR A FORMATO CORRECTO
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMPLEADOESTADO_PATH = PATH + "IAempleadosEstado";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERTODASIASEMPLEADOESTADO_PATH.
     * todo: CAMBIAR A FORMATO CORRECTO
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERTODASIASEMPLEADOESTADO_PATH = PATH + "AllIAempleadosEstado";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONESMANAGERS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONESMANAGERS_PATH = PATH + "status/validationsManagers";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSMANAGERS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSMANAGERS_PATH = PATH + "periodos/managers";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONRT_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONRT_PATH = PATH + "status/validationsRT";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERCONSULTAIASEMPLEADOSESTADO_PATH.
     * todo: CAMBIAR A FORMATO CORRECTO
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERCONSULTAIASEMPLEADOSESTADO_PATH = PATH + "AllIAsEmployeesStateAdmin";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESPENDIENTES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESPENDIENTES_PATH = PATH + "imputacionesPendientesManager";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESOTROSPROYECTOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESOTROSPROYECTOS_PATH = IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH + PATH + "infoOtherProjects";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVALIDACIONIMPUTACIONES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSCONIMPUTACIONES_PATH = PATH + "periodosConImputaciones";
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVALIDACIONIMPUTACIONES_PATH = PATH + "validacionDeImputaciones";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACION_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACION_PATH = PATH + "validarImputacion";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACIONES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACIONES_PATH = PATH + "validarTodasLasImputaciones";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EMPTY_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EMPTY_PATH = PATH + "emptyIa";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENEREMPLEADOSSINIMPUTACION_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENEREMPLEADOSSINIMPUTACION_PATH = PATH + "empleadosSinImputacion";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_ENVIARRECORDATORIO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_ENVIARRECORDATORIO_PATH = PATH + "enviarEmailRecordatorio";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILRECHAZO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILRECHAZO_PATH = PATH + "enviarEmailAvisoRechazo";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILMANAGERAVISOIARECHAZADAMODIFICADA_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILMANAGERAVISOIARECHAZADAMODIFICADA_PATH = PATH + "enviarEmailAvisoIARechazadaEditada";

    /////////////////////////////OFERTAS CONTROLLER///////////////////////////////

    /**
     * The constant OFERTASCONTROLLER_PATH.
     */
    public static final String OFERTASCONTROLLER_PATH = API_PATH + PATH + "ofertas";

    /**
     * The constant OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERTODASOFERTASPROYECTO_PATH = PATH + "ofertaProyecto/{idProyecto}";

    /**
     * The constant OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH = PATH + "getIdsProyectosWithOfertas";

    /**
     * The constant OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH = PATH + "getOfertasByIdProyecto/{idProyecto}";

    /**
     * The constant OFERTASCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String OFERTASCONTROLLER_ACTUALIZARFECHABAJA_PATH = PATH + "bajaOferta";

    /**
     * The constant OFERTASCONTROLLER_CREAR_PATH.
     */
    public static final String OFERTASCONTROLLER_CREAR_PATH = PATH + "crearOferta";

    /**
     * The constant OFERTASCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String OFERTASCONTROLLER_ACTUALIZAR_PATH = PATH + "editarOferta";

    /**
     * The constant OFERTASCONTROLLER_OBTENERVACIAS_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERVACIAS_PATH = PATH + "getOfertaVacia";

    /**
     * The constant OFERTASCONTROLLER_ACTIVAR_PATH.
     */
    public static final String OFERTASCONTROLLER_ACTIVAR_PATH = PATH + "activarOferta";

    /**
     * The constant OFERTASCONTROLLER_DESCARGAR_PATH.
     */
    public static final String OFERTASCONTROLLER_DESCARGAR_PATH = PATH + "descargarOferta";

    /////////////////////////////SOLICITUD CAMBIO  CUENTA BANCARIA CONTROLLER///////////////////////////////

    /**
     * The constant SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH.
     * todo: CAMBIAR A FORMATO CORRECTO
     */
    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH = API_PATH + PATH + "Solicitudes/SolicitudCambioCuentaBancaria";

    /**
     * The constant SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAEMPLEADO_PATH.
     */
    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAEMPLEADO_PATH = PATH + "mostrarCuentaBancariaEmpleado";

    /**
     * The constant SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH.
     */
    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH = PATH + "actualizarCuentaBancariaEmpleado";

    /////////////////////////////SOLICITUDES CONTROLLER///////////////////////////////

    /**
     * The constant SOLICITUDESCONTROLLER_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_PATH = API_PATH + PATH + "solicitudes/sobreesfuerzo";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH = PATH + "validacion";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH = PATH + "consulta" + ORIGIN_VIEW;

    /**
     * The constant SOLICITUDESCONTROLLER_ACTUALIZARVALIDACION_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_ACTUALIZARVALIDACION_PATH = PATH + "validacion";

    /**
     * The constant SOLICITUDESCONTROLLER_CREAR_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_CREAR_PATH = PATH + "save";
    /////////////////////////////PERMISOS CONTROLLER///////////////////////////////
    /**
     * The constant PERMISOSCONTROLLER_PATH
     */
    public static final String PERMISOSCONTROLLER_PATH = PATH + "permiso";

    /**
     * The constant PERMISOSCONTROLLER_BORRARPERMISOID_PATH
     */
    public static final String PERMISOSCONTROLLER_BAJAPERMISOID_PATH = PERMISOSCONTROLLER_PATH + "/darBajaPermission/{id}";

    public static final String PERMISOSCONTROLLER_BORRARPERMISOID_PATH = PERMISOSCONTROLLER_PATH + "/deletePermission/{id}";

    /**
     * The constant PERMISOSCONTROLLER_NOMBRE_PATH
     */
    public static final String PERMISOSCONTROLLER_SOLICITUDES_PATH = PERMISOSCONTROLLER_PATH + "/solicitudes";
    /**
     * The constant PERMISOSCONTROLLER_ACTIVAR_PERMISO_PATH
     */
    public static final String PERMISOSCONTROLLER_ACTIVAR_PERMISO_PATH = PERMISOSCONTROLLER_PATH + "/activar/{id}";

    public static final String PERMISOSCONTROLLER_OBTENERVALIDACIONPERMISOS_PATH = PERMISOSCONTROLLER_PATH + "/validacionPermisos";
    public static final String PERMISOSCONTROLLER_UPDATEESTADOPERMISORRHH_PATH = PERMISOSCONTROLLER_PATH + "/updateEstadoRRHH";
    public static final String PERMISOSCONTROLLER_UPDATEESTADOPERMISOMANAGER_PATH = PERMISOSCONTROLLER_PATH + "/updateEstadoManager";

    public static final String PERMISOSCONTROLLER_SOLICITUDESCONSULTA_PATH = PERMISOSCONTROLLER_PATH + "/solicitudesConsulta";

    public static final String PERMISOSCONTROLLER_SOLICITUDCANCELADA_PATH = PERMISOSCONTROLLER_PATH + "/cancelarSolicitud";

    public static final String PERMISOSCONTROLLER_SOLICITUDFILTRO = PERMISOSCONTROLLER_PATH + "/solicitudesConsultaFiltro";
    public static final String PERMISOSCONTROALLER_SOLICITUDES_CALENDARIO = PERMISOSCONTROLLER_PATH + "/solicitudesCalendario";
    public static final String PERMISOSCONTROLLER_SUBIDAJUSTIFICANTE = PERMISOSCONTROLLER_PATH + "/subirJustificante";
    public static final String PERMISOSCONTROLLER_DESCARGAJUSTIFICANTE = PERMISOSCONTROLLER_PATH + "/descargaJustificante";




    public static final String PERMISOSCONTROLLER_EXPORTAR_PERMISOS = PERMISOSCONTROLLER_PATH + "/exportarPermisos";





    /////////////////////////////VACACIONES CONTROLLER///////////////////////////////

    /**
     * The constant VACACIONESCONTROLLER_PATH.
     */
    public static final String VACACIONESCONTROLLER_PATH = API_PATH + PATH + "vacaciones";

    /**
     * The constant VACACIONESCONTROLLER_OBTERNERCALENDARIO_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCALENDARIO_PATH = PATH + "calendario";

    /**
     * The constant VACACIONESCONTROLLER_OBTERNERSOLICITUDES_PATH.
     */
    public static final String VACACIONESCONTROLLER_SOLICITUD_PATH = PATH + "solicitud";
    /**
     * The constant VACACIONESCONTROLLER_OBTERNERSOLICITUDES_ESTADOS_PATH.
     */
    public static final String VACACIONESCONTROLLER_SOLICITUDES_PATH = PATH + "solicitudes";

    /**
     * The constant VACACIONESCONTROLLER_CANCELARSOLICITUD_PATH.
     */
    public static final String VACACIONESCONTROLLER_CANCELARSOLICITUD_PATH = VACACIONESCONTROLLER_SOLICITUD_PATH + PATH + "{idSolicitudVacaciones}";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACION_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACION_PATH = PATH + "validacionVacaciones";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONESTEAMWORK_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLICITUDESTEAMWORK_PATH = PATH + "solicitudesTeamWork";
    /**
     * The constant VACACIONESCONTROLLER_OBTENERSOLAPES_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLAPES_PATH = PATH + "findOverlaps";
    /**
     * The constant VACACIONESCONTROLLER_OBTENERSOLAPESPROYECTOS_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLAPESPROYECTOS_PATH = PATH + "findOverlapsProyectos";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONPLMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACIONPLMANAGER_PATH = PATH + "validacionVacacionesPLManager";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONRRHH_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACIONRRHH_PATH = PATH + "validacionVacacionesRRHH";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACIONMANAGER_PATH = PATH + "validacionVacacionesManager";
    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLICITUDESVACACIONESMANAGER_PATH = PATH + "solicitudesVacacionesManager";
    /**
     * The constant VACACIONESCONTROLLER_ACTUALIZARAVALIDACIONPL_PAT.
     */
    public static final String VACACIONESCONTROLLER_ACTUALIZARAVALIDACIONPL_PATH = PATH + "validacionVacacionesPL";

    /**
     * The constant VACACIONESCONTROLLER_ACTUALIZARVALIDACIONMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_ACTUALIZARVALIDACIONMANAGER_PATH = PATH + "validacionVacacionesManager";
    /**
     * The constant VACACIONESCONTROLLER_OBTENERSEGUNESTADO_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSEGUNESTADO_PATH = PATH + "idEstadoVacaciones";

    public static final String VACACIONESCONTROLLER_OBTENERSEGUNESTADO_PAGEABLE_PATH = PATH + "byEstadoPageable";

    /**
     * The constant VACACIONESCONTROLLER_SOLICITUDACTUALIZADA_PATH.
     */
    public static final String VACACIONESCONTROLLER_SOLICITUDACTUALIZADA_PATH = PATH + "{idSolicitudVacaciones}";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTA_PATH = PATH + "consulta" + ORIGIN_VIEW;

    public static final String VACACIONESCONTROLLER_OBTENERCONSULTA_VACACIONES_RESTANTES_PATH = PATH + "consultaVacacionesRestantes" + ORIGIN_VIEW;

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_VACACIONES_VALIDADAS_EMPLEADO = PATH + "vacacionesEmpleadoValidadas";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH = PATH + "consultaDiasVacacionesPasadas";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH = VACACIONESCONTROLLER_OBTENERCONSULTA_PATH + EXPORTAR_INFORME;

    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTA_VACACIONES_RESTANTES_PATH = VACACIONESCONTROLLER_OBTENERCONSULTA_VACACIONES_RESTANTES_PATH + EXPORTAR_INFORME;

    public static final String VACACIONESCONTROLLER_EMPLEADO_IDCIA_PATH = PATH + "empleadoIdCia";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH = VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH + EXPORTAR_INFORME;

    /////////////////////////////RENTABILIDAD CONTROLLER///////////////////////////////

    /**
     * The constant RENTABILIDADCONTROLLER_GENERAL_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_GENERAL_PATH = PATH + "rentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "{idProyecto}";




    public static final String RENTABILIDADCONTROLLER_PLAN_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "plann/" + "{idProyecto}";
    public static final String RENTABILIDADCONTROLLER_PLANNING_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "planning" + PATH + "{idProyecto}";



    /**
     * The constant RENTABILIDADCONTROLLER_OBTENER_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENER_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "proyectos" + ORIGIN_VIEW;

    /**
        * The constant getRentProjectRtRc.
     * */
    public static final String RENTABILIDADCONTROLLER_OBTENERPROYECTOSRENTABILIDAD = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "gestionProyectos";

    /**
     * The constant RENTABILIDADCONTROLLER_EERPROYECTOSADMIN_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOS_PATH = RENTABILIDADCONTROLLER_OBTENER_PATH + EXPORTAR_INFORME;

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "proyectos/calidad" + EXPORTAR_INFORME;

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "ejecucionesProyecto";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCOSTEHORA_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCOSTEHORA_PATH = PATH + "costehora" + PATH + "{idProyecto}" + PATH + "{idPuesto}";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "distribucion";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH = RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH + EXPORTAR_INFORME;

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "calidad";

    /////////////////////////////PEDIDO CONTROLLER///////////////////////////////

    /**
     * The constant PEDIDOCONTROLLER_PATH.
     */
    public static final String PEDIDOCONTROLLER_PATH = PATH + "api/pedido";

    /**
     * The constant PEDIDOCONTROLLER_OBTENERID_PATH.
     */
    public static final String PEDIDOCONTROLLER_OBTENERID_PATH = PATH + "get/{idPedido}";

    /**
     * The constant PEDIDOCONTROLLER_OBTENERTODOS_PATH.
     */
    public static final String PEDIDOCONTROLLER_OBTENERTODOS_PATH = PATH + "getAll";

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTUALIZARFECHABAJA_PATH = PATH + "bajaPedido";

    /**
     * The constant PEDIDOCONTROLLER_CREAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_CREAR_PATH = PATH + "crearPedido";

    /**
     * The constant PEDIDOCONTROLLER_EXPORTAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_EXPORTAR_PATH = PATH + "descargarPedido";

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTUALIZAR_PATH = PATH + "editarPedido";

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTIVAR_PATH = PATH + "activarPedido";

    /**
     * The constant PEDIDOCONTROLLER_OBTENERVACIO_PATH.
     */
    public static final String PEDIDOCONTROLLER_OBTENERVACIO_PATH = PATH + "getPedidoVacio";
    /////////////////////////////PROYECTOS CONTROLLER///////////////////////////////
    /**
     * The constant PROYECTOCONTROLLER_OBTENER_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENER_PATH = PATH + "proyecto/{idProyecto}";

    /**
     * The constant PROYECTOEQUIPOCONTROLLER_OBTENER_PATH.
     */
    public static final String PROYECTOEQUIPOCONTROLLER_OBTENER_PATH = PATH + "proyectoEquipo/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERDATOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERDATOS_PATH = PATH + "proyecto/infoIA/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String PROYECTOCONTROLLER_ACTUALIZAR_PATH = PATH + "proyecto/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_ACTUALIZARVARIOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_ACTUALIZARVARIOS_PATH = PATH + "proyecto/updateproyectos";
    /**
     * The constant PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH.
     */
    public static final String PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH = PATH + "proyecto/create-and-migrate";

    /**
     * The constant PROYECTOCONTROLLER_CREARPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_CREARPROYECTOS_PATH = PATH + "proyecto/creaproyectos";
    /**
     * The constant PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH = PATH + "gestionProyectos/getProyectosPageable";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERPROYECTOSPADRE_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERPROYECTOSPADRE_PATH = PATH + "proyecto/parentProjectsLimitedFromProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH = PATH + "proyecto/getAllActiveProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_EXPORTAREQUIPOTRABAJO_PATH = PATH + "proyecto/exportarEquipoTrabajo";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERSELECTORPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERSELECTORPROYECTOS_PATH = PATH + "proyecto/getSelectorProjects";
    /**
     * The constant PROYECTOCONTROLLER_OBTENERVALIDADORES_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERVALIDADORES_PATH = PATH + "proyecto/validadores";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERPROYECTOSHIJO_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERPROYECTOSHIJO_PATH = PATH + "proyecto/hijos/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_EXPORTARPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_EXPORTARPROYECTOS_PATH = PATH + "gestionProyectos/exportProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSBRT_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSBRT_PATH = PATH + "proyecto/getProjectsIdsByRT";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSUE_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSUE_PATH = PATH + "proyecto/getAllProjectsByIdsUE";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRT_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRT_PATH = PATH + "proyecto/getAllProjectsByIdRT";
    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRC_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRC_PATH = PATH + "proyecto/getAllProjectsByIdRC";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSVALIDADOR_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSVALIDADOR_PATH = PATH + "proyecto/getAllProjectsByIdValidador";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSMANAGER_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSMANAGER_PATH = PATH + "proyecto/getAllProjectsByIdManager";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERTODOSEMPLEADOSPROYECTO_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERIDTODOSEMPLEADOSPROYECTO_PATH = "proyectos/getAllEmployeesIdsByProjects";

    public static final String PROYECTOCONTROLLER_OBTENERNUMDAYS_EQUIPOTRABAJO_PATH = PATH + "proyecto/getDaysTeamWork";

    /////////////////////////////OFICINAS CONTROLLER///////////////////////////////
    /**
     * The constant OFICINASCONTROLLER_OBTENERTODAS_PATH.
     */
    public static final String OFICINASCONTROLLER_OBTENERTODAS_PATH = PATH + "oficinas";

    /////////////////////////////VALORES CONTROLLER///////////////////////////////
    /**
     * The constant VALORESCONTROLLER_PATH.
     */
    public static final String VALORESCONTROLLER_PATH = PATH + "valores";

    /**
     * The constant VALORESCONTROLLER_OBTENERVALORESID_PATH.
     */
    public static final String VALORESCONTROLLER_OBTENERVALORESID_PATH = PATH + "valores/{idValores}";

    /////////////////////////////UNIDADES EJECUCION CONTROLLER///////////////////////////////

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_CREARUNIDAD_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_PATH = PATH + "unidadesEjecucion";

    public static final String UNIDADESEJECUCIONCONTROLLER_EMPLEADOS_LISTAUNIDADES_PATH = PATH + "lista/unidadesEjecucionEmpleados";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH = PATH + "lista/unidadesEjecucion";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERPAGINAUNIDADES_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERPAGINAUNIDADES_PATH = PATH + "unidadesEjecucion/paginado";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH = PATH + "unidadesEjecucion/{id}";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_ALTA_COMPROMISO_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_ALTA_COMPROMISO_PATH = PATH + "unidadesEjecucionActivar";

    /////////////////////////////LINEAS EJECUCION CONTROLLER///////////////////////////////

    public static final String LINEASNEGOCIOCONTROLLER_PATH = PATH + "lineasNegocio";

    public static final String LINEASNEGOCIOCONTROLLER_GETLINEASNEGOCIO_PATH = PATH + "lineasNegocio/getLineasNegocio";

    public static final String LINEASNEGOCIOCONTROLLER_GETALLLINEASNEGOCIO_PATH = PATH + "lineasNegocio/getAllLineasNegocio";

    public static final String LINEASNEGOCIOCONTROLLER_DELETE_PATH = PATH + "lineasNegocio/delete";

    public static final String LINEASNEGOCIOCONTROLLER_ACTIVATE_PATH = PATH + "lineasNegocio/activate";

    public static final String LINEASNEGOCIOCONTROLLER_CREATE_PATH = PATH + "lineasNegocio/save";

    public static final String LINEASNEGOCIOCONTROLLER_UPDATE_PATH = PATH + "lineasNegocio/update";

/////////////////////////////UBICACIONES CONTROLLER///////////////////////////////

    /**
     * The constant UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH.
     */
    public static final String UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH = PATH + "ubicaciones";

    /////////////////////////////TIPOS PROYECTO CONTROLLER///////////////////////////////
    /**
     * The constant TIPOSPROYECTOCONTROLLER_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_PATH = PATH + "tiposProyecto";

    /**
     * The constant TIPOSPROYECTOCONTROLLER_OBTENERPROYECTOID_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_OBTENERPROYECTOID_PATH = PATH + "tiposProyecto/{idTipoProyecto}";

    /**
     * The constant TIPOSPROYECTOCONTROLLER_BORRARPROYECTOID_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_BORRARPROYECTOID_PATH = PATH + "tiposProyecto/{idTipoProyecto}";

    /////////////////////////////TIPOS ACTIVIDAD CONTROLLER///////////////////////////////

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_PATH = PATH + "tipoActividad";
    /**
     * The constant TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADPROYECTO0CONTROLLER_PATH = PATH + "tipoActividadProyecto0";
    /**
     * The constant TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADPROYECTOCONTROLLER_PATH = PATH + "tipoActividadProyecto";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADPROYECTOESTADOCONTROLLER_PATH = PATH + "tipoActividadProyectoEstado";

    /**
     * The constant TIPOSACTIVIDAD_ACTIVAR_PATH.
     */
    public static final String TIPOSACTIVIDAD_ACTIVAR_PATH = PATH + "activarTipoActividad";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH = PATH + "tipoActividad/{idTipoActividad}";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIA_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIA_PATH = PATH + "tipoActividadIA";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADACTIVOSRANGOFECHA_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADACTIVOSRANGOFECHA_PATH = PATH + "tiposActividad/activos/rangoFechas";

    public static final String TIPOSACTIVIDADCONTROLLER_PERMISOS = PATH + "actividadesPermisos";

    /////////////////////////////TIPO GESTOR DOCUMENTACION CONTROLLER///////////////////////////////
    /**
     * The constant TIPOGESTORDOCUMENTACIONCONTROLLER_OBTENERTIPOGESTORDOCUMENTACION_PATH.
     */
    public static final String TIPOGESTORDOCUMENTACIONCONTROLLER_OBTENERTIPOGESTORDOCUMENTACION_PATH = PATH + "tipoGestorDocumentacion";

    /////////////////////////////TIPO DESARROLLO CONTROLLER///////////////////////////////
    /**
     * The constant TIPODESARROLLOCONTROLLER_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_PATH = PATH + "tipoDesarrollo";

    /**
     * The constant TIPOSDESARROLLOCONTROLLER_ACTIVAR_PATH.
     */
    public static final String TIPOSDESARROLLOCONTROLLER_ACTIVAR_PATH = PATH + "activarTipoDesarrollo";

    /**
     * The constant TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH = PATH + "tipoDesarrollo/{idTipoDesarrollo}";

    /////////////////////////////TIPO CALCULO RENTABILIDAD CONTROLLER///////////////////////////////
    /**
     * The constant TIPORENTABILIDADCONTROLLER_PATH.
     */
    public static final String TIPORENTABILIDADCONTROLLER_PATH = PATH + "tipoRentabilidad/{idProyecto}";







    public static final String TIPORENTABILIDADCONTROLLER_PLANNING_PATH = PATH + "tipoRentabilidad/planning/{idProyecto}";







    /////////////////////////////TIPO CLIENTE CONTROLLER///////////////////////////////
    /**
     * The constant TIPOCLIENTECONTROLLER_CREARTIPOCLIENTE_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_PATH = PATH + "tiposCliente";

    /**
     * The constant TIPOSCLIENTECONTROLLER_ACTIVAR_PATH.
     */
    public static final String TIPOSCLIENTECONTROLLER_ACTIVAR_PATH = PATH + "activarTipoCliente";

    /**
     * The constant TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTEID_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTEID_PATH = PATH + "tiposCliente/{idTipoCliente}";

    /**
     * The constant TIPOCLIENTECONTROLLER_BORRARTIPOCLIENTEID_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_BORRARTIPOCLIENTEID_PATH = PATH + "tiposCliente/{idTipoCliente}";

    /////////////////////////////SECTORES CONTROLLER///////////////////////////////

    /**
     * The constant SECTORESCONTROLLER_PATH.
     */
    public static final String SECTORESCONTROLLER_PATH = PATH + "sectores";

    public static final String SECTORESCONTROLLER_ACTIVAR_SECTORES_PATH = PATH + "activarSectores";

    /**
     * The constant SECTORESCONTROLLER_OBTENERSECTORID_PATH.
     */
    public static final String SECTORESCONTROLLER_OBTENERSECTORID_PATH = PATH + "sectores/{idSector}";

    /**
     * The constant SECTORESCONTROLLER_BORRARSECTORID_PATH.
     */
    public static final String SECTORESCONTROLLER_BORRARSECTORID_PATH = PATH + "sectores/{idSector}";

    /////////////////////////////ROLES CONTROLLER///////////////////////////////

    /**
     * The constant ROLESCONTROLLER_OBTENERLISTARESPONSABLES_PATH.
     */
    public static final String ROLESCONTROLLER_OBTENERLISTARESPONSABLES_PATH = PATH + "compruebaSiResponsable";

    /**
     * The constant ROLESCONTROLLER_OBTENERLISTAEMPLEADOSSINROL_PATH.
     */
    public static final String ROLESCONTROLLER_OBTENERLISTAEMPLEADOSSINROL_PATH = PATH + "rolesEmpleadosWithoutIdRol";

    /**
     * The constant ROLESCONTROLLER_ASIGNARROLEMPLEADOS_PATH.
     */
    public static final String ROLESCONTROLLER_ASIGNARROLEMPLEADOS_PATH = PATH + "roles/assignRoleToEmployees/{idRol}";

    /**
     * The constant ROLESCONTROLLER_ASIGNARROLESEMPLEADO_PATH.
     */
    public static final String ROLESCONTROLLER_ASIGNARROLESEMPLEADO_PATH = PATH + "roles/assignRolesToEmployee/{idCiaEmpleado}";

    /**
     * The constant ROLESCONTROLLER_BORRARROLESEMPLEADO_PATH.
     */
    public static final String ROLESCONTROLLER_BORRARROLESEMPLEADO_PATH = PATH + "roles/deleteRolesFromEmployee/{idCiaEmpleado}";

    /////////////////////////////PUESTOS CONTROLLER///////////////////////////////

    /**
     * The constant PUESTOSCONTROLLER_PATH.
     */
    public static final String PUESTOSCONTROLLER_PATH = PATH + "puestos";

    /**
     * The constant PUESTOSCONTROLLER_ACTIVAR_PUESTO_PATH.
     */
    public static final String PUESTOSCONTROLLER_ACTIVAR_PUESTO_PATH = PATH + "activarPuestos";

    /**
     * The constant PUESTOSCONTROLLER_BORRARPUESTOID_PATH.
     */
    public static final String PUESTOSCONTROLLER_BORRARPUESTOID_PATH = PATH + "puestos/{id}";

    /////////////////////////////PROBABILIDADES VENTA CONTROLLER///////////////////////////////

    /**
     * The constant PROBABILIDADVENTACONTROLLER_CREARPROBABILIDADVENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_PATH = PATH + "probabilidadesVenta";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_ACTIVAR_PROBABILIDAD_VENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_ACTIVAR_PROBABILIDAD_VENTA_PATH = PATH + "activarProbabilidadesVenta";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTAID_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTAID_PATH = PATH + "probabilidadesVenta/{idProbabilidadesVenta}";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_BORRARPROBABILIDADESVENTAID_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_BORRARPROBABILIDADESVENTAID_PATH = PATH + "probabilidadesVenta/{idProbabilidadesVenta}";

    /////////////////////////////ESTADOS PROYECTO CONTROLLER///////////////////////////////

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTO_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_PATH = PATH + "estadosProyecto";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLIST_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLERLIST_PATH = PATH + "estadosProyectoList";
    /**
     * The constant ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLISTAACTIVOS_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLISTAACTIVOS_PATH = PATH + "estadosProyectoForActiveOrAllProjects";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH = PATH + "estadosProyecto/{idEstadoProyecto}";

    /**
     * The constant ESTADOS_PROYECTO_CONTROLLER_ACTIVAR_ESTADO_PROYECTO_PATH.
     */
    public static final String ESTADOS_PROYECTO_CONTROLLER_ACTIVAR_ESTADO_PROYECTO_PATH = PATH + "activarEstadosProyecto";

    /////////////////////////////ESTADOS OFERTA CONTROLLER///////////////////////////////

    /**
     * The constant ESTADOSOFERTACONTROLLER_CREARESTADOOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_PATH = PATH + "estadoOferta";

    /**
     * The constant ESTADOSOFERTACONTROLLER_OBTENERESTADOOFERTAID_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_OBTENERESTADOOFERTAID_PATH = PATH + "estadoOferta/{idEstadoOferta}";

    /**
     * The constant ESTADOSOFERTACONTROLLER_OBTENERNOMBREESTADOOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_OBTENERNOMBREESTADOOFERTA_PATH = PATH + "estadoOferta/nombre";

    /**
     * The constant ESTADOSOFERTACONTROLLER_ACTUALIZARFECHABAJAESTADOOFERTAID_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_ACTUALIZARFECHABAJAESTADOOFERTAID_PATH = PATH + "estadoOferta/{idEstadoOferta}";

    /**
     * The constant ESTADOS_OFERTA_CONTROLLER_ACTIVAR_ESTADO_OFERTA_PATH.
     */
    public static final String ESTADOS_OFERTA_CONTROLLER_ACTIVAR_ESTADO_OFERTA_PATH = PATH + "activarEstadoOferta";

    /////////////////////////////EMPLEADOS CONTROLLER///////////////////////////////

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERCONECTADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERCONECTADO_PATH = PATH + "empleados/loggedIn";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERTODOS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERTODOS_PATH = PATH + "empleados";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENEREMPLEADOIDCIA_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENEREMPLEADOIDCIA_PATH = PATH + "empleados/idCia";

    /**
     * The constant EMPLEADOSCONTROLLER_INCORPORAREMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_INCORPORAREMPLEADO_PATH = PATH + "empleados/new";

    /**
     * The constant EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH = EMPLEADO + UPDATE;

    /**
     * The constant EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH = EMPLEADO + PATH + "assignManager";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSMISMOPUESTO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSMISMOPUESTO_PATH = PATH + "empleados/puesto";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSPUESTOTAMSDM_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSPUESTOTAMSDM_PATH = PATH + "empleados/puestoTamSdm";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSROL_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSROL_PATH = PATH + "empleados/rol";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAMANAGERS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAMANAGERS_PATH = PATH + "empleados/managers";

    /**
     * The constant EMPLEADOSCONTROLLER_GUARDARNUMEROEMPLEADOSMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_GUARDARNUMEROEMPLEADOSMANAGER_PATH = PATH + "empleados/countEmpleadosAssigned2Manager";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH = PATH + "empleadosDeRT/RTList";

    /**
     * The constant EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH = PATH + "empleadosDeManager";

    /**
     * The constant EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH = EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH + EXPORTAR_INFORME;

    /**
     * The constant EMPLEADOSCONTROLLER_BAJAEMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_BAJAEMPLEADO_PATH = PATH + "empleadosDeManager/bajaEmpleado/{id}";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTART_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTART_PATH = PATH + "empleados/getRts";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH = PATH + "empleados/getRcs";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH.
     */
    public static final String DIASAPAGAREMPLEADOBAJA_PATH = PATH + "empleados/getDiasAPagar";

    /////////////////////////////DOMICILIOS EMPLEADO CONTROLLER///////////////////////////////
    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOS_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_PATH = PATH + "domicilios";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH = DOMICILIOSEMPLEADOCONTROLLER_PATH + EMPLEADO + PATH + "habitual";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH = DOMICILIOSEMPLEADOCONTROLLER_PATH + EMPLEADO + PATH + "provisional";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH = DOMICILIOSEMPLEADOCONTROLLER_PATH + PATH + "nuevo";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH = DOMICILIOSEMPLEADOCONTROLLER_PATH + UPDATE;

    /////////////////////////////CONTACTO CONTROLLER///////////////////////////////

    /**
     * The constant CONTACTOCONTROLLER_PATH.
     */
    public static final String CONTACTOCONTROLLER_PATH = PATH + "contactos";

    /**
     * The constant CONTACTOCONTROLLER_OBTENERCONTACTOID_PATH.
     */
    public static final String CONTACTOCONTROLLER_OBTENERCONTACTOID_PATH = PATH + "contactos/{id}";

    /////////////////////////////COMPROMISOS CONTROLLER///////////////////////////////

    /**
     * The constant COMPROMISOSCONTROLLER_CREARCOMPROMISO_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_PATH = PATH + "compromiso";

    /**
     * The constant COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH = PATH + "compromiso/{id}";

    /**
     * The constant COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH = PATH + "compromiso/{id}";

    /**
     * The constant COMPROMISOSCONTROLLER_ACTIVAR_COMPROMISO_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_ACTIVAR_COMPROMISO_PATH = PATH + "activarCompromiso";

    /////////////////////////////COMPANIA CONTROLLER///////////////////////////////
    /**
     * The constant COMPANIACONTROLLER_BORRARCOMPANIAID_PATH.
     */
    public static final String COMPANIASCONTROLLER_BORRARCOMPANIAID_PATH = PATH + "compania/{id}";

    /**
     * The constant COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH = PATH + "companiaAll";




    public static final String COMPANIACONTROLLER_OBTENERCOMPANIAS_PATH = PATH + "companias";




    /**
     * The constant COMPANIACONTROLLER_OBTENERLISTACOMPANIASPAGINACION_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERLISTACOMPANIASPAGINACION_PATH = PATH + "companiaPage";

    /**
     * The constant COMPANIACONTROLLER_OBTENERCOMPANIAPORDEFECTO_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERCOMPANIAPORDEFECTO_PATH = PATH + "companiaPorDefecto";

    /**
     * The constant COMPANIACONTROLLER_ACTUALIZARCOMPANIA_PATH.
     */
    public static final String COMPANIACONTROLLER_ACTUALIZARCOMPANIA_PATH = PATH + "compania";

    /**
     * The constant COMPANIACONTROLLER_CREARCOMPANIA_PATH.
     */
    public static final String COMPANIACONTROLLER_CREARCOMPANIA_PATH = PATH + "compania";

    /**
     * The constant COMPANIASCONTROLLER_ACTIVAR_COMPROMISO_PATH.
     */
    public static final String COMPANIASCONTROLLER_ACTIVAR_COMPROMISO_PATH = PATH + "activarCompania";

    /////////////////////////////CLIENTES CONTROLLER///////////////////////////////

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH = PATH + "clientesLimited";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTACLIENTESPAGINACION_PATH.
     */
    public static final String CLIENTESCONTROLLER_PATH = PATH + "clientes";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH = PATH + "clientesByRT";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH = PATH + "clientesLimitedFromProjectsByUser";

    /////////////////////////////CALENDARIO CONTROLLER///////////////////////////////
    /**
     * The constant CALENDARIOCONTROLLER_PATH.
     */
    public static final String CALENDARIOCONTROLLER_PATH = PATH + "calendario";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERLISTACALENDARIOPORTIPOJORNADA_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERLISTACALENDARIOPORTIPOJORNADA_PATH = PATH + "calendario/tipoJornada";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERCALENDARIODATOSVACACIONES_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERCALENDARIODATOSVACACIONES_PATH = PATH + "calendario/datosVacaciones";

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARTIPOSJORNADA_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARTIPOSJORNADA_PATH = PATH + "calendario/tipoJornada";

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARDATOSVACACIONES_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARDATOSVACACIONES_PATH = PATH + "calendario/datosVacaciones";

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARFORMULARIO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARFORMULARIO_PATH = PATH + "calendario/formulario";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERCALENDARIOEMPLEADO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERCALENDARIOEMPLEADO_PATH = PATH + "calendario/empleadoYPeriodo";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERFESTIVOS_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERFESTIVOS_PATH = PATH + "calendario/laborablesEntreFechas";

    /////////////////////////////ALARMA CONTROLLER///////////////////////////////

    /**
     * The constant ALARMACONTROLLER_PATH.
     */
    public static final String ALARMACONTROLLER_PATH = PATH + "alarmas";

    /**
     * The constant ALARMACONTROLLER_OBTENERALARMAID_PATH.
     */
    public static final String ALARMACONTROLLER_OBTENERALARMAID_PATH = PATH + "alarmas/{idAlarma}";

    /**
     * The constant ALARMACONTROLLER_BORRARALARMAID_PATH.
     */
    public static final String ALARMACONTROLLER_BORRARALARMAID_PATH = PATH + "alarmas/{idAlarma}";
}
