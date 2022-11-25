package es.futurespace.intranet.utils.constants;

/**
 * Constantes de la aplicación a nivel de API. Se compone de los diferentes datos indicados en los controladores
 */
public class ApiConstants {

    /**
     * The constant API_PATH.
     */
    public static final String API_PATH = "/api";

    /////////////////////////////APP CONTROLLER///////////////////////////////

    /**
     * The constant APPCONTROLLER_PATH.
     */
    public static final String APPCONTROLLER_PATH = "/app";

    /**
     * The constant APPCONTROLLER_OBTERNERVERSION_PATH.
     */
    public static final String APPCONTROLLER_OBTENERVERSION_PATH = "/getVersion";

    ////////////////////////////////////////////////////////////

    /**
     * The constant NAVEGACIONCONTROLLER_PATH.
     */
    public static final String NAVEGACIONCONTROLLER_PATH = "/navBar";

    /////////////////////////////COMUNICACION CONTROLLER///////////////////////////////

    /**
     * The constant COMUNICACIONCONTROLLER_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_PATH = "/api/communication";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERDOCUMENTOS_PATH = "/documents";

    /**
     * The constant COMUNICACIONCONTROLLER_INCORPORARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_INCORPORARDOCUMENTOS_PATH = "/documents/new";

    /**
     * The constant COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH = "/documents/update";

    /**
     * The constant COMUNICACIONCONTROLLER_BORRARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_BORRARDOCUMENTOS_PATH = "/documents/delete";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH = "/documents/getUrl";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERVIDEOS_PATH = "/videos";

    /**
     * The constant COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH = "/videos/new";

    /**
     * The constant COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH = "/videos/update";

    /**
     * The constant COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH = "/videos/delete";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH = "/videos/tiposVideo";

    /////////////////////////////FEED READER///////////////////////////////

    /**
     * The constant FEEDREADERCONTROLLER_PATH.
     */
    public static final String FEEDREADERCONTROLLER_PATH = "/api/feedreader";

    /**
     * The constant FEEDREADERCONTROLLER_OBTENERPOSTSINTERNOSPATH.
     */
    public static final String FEEDREADERCONTROLLER_OBTENERPOSTSINTERNOS_PATH = "/getInternalBlogPosts2";

    /**
     * The constant FEEDREADERCONTROLLER_OBTENERPOSTSPUBLICOS_PATH.
     */
    public static final String FEEDREADERCONTROLLER_OBTENERPOSTSPUBLICOS_PATH = "/getPublicBlogPosts";

    /////////////////////////////FICHAJES CONTROLLER///////////////////////////////

    /**
     * The constant FICHAJESCONTROLLER_CREARFICHAJEONLINE_PATH.
     */
    public static final String FICHAJESCONTROLLER_CREARFICHAJEONLINE_PATH = "/fichajeOnline/fichaje{tipoFichaje}";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERESTADOCONEXION_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERESTADOCONEXION_PATH = "/fichajesOnline/estadoConexion";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERHORAACTUAL_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERHORAACTUAL_PATH = "/fichajesOnline/horaActualBBDD";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERULTIMOFICHAJETIPO_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERULTIMOFICHAJETIPO_PATH = "/fichajesOnline/ultimoFichajePorTipo";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERTIEMPOSPAUSA_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERTIEMPOSPAUSA_PATH = "/fichajesOnline/tiemposPausa";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERIDSEMPLEADOS_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERIDSEMPLEADOS_PATH = "/fichajes/ids/";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERERRONEOS_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERERRONEOS_PATH = "/fichajesErroneos/";

    /**
     * The constant FICHAJESCONTROLLER_EXPORTAR_PATH.
     */
    public static final String FICHAJESCONTROLLER_EXPORTAR_PATH = "/fichajes/exportarInforme/";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH = "/fichajes/horasTotales";

    /**
     * The constant FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH.
     */
    public static final String FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH = "/fichajes/horasTotales/exportarInforme";

    /////////////////////////////CONSULTA RENTABILIDAD RESOURCE CONTROLLER///////////////////////////////

    /**
     * The constant CONSULTARENTABILIDADRESOURCECONTROLLER_PATH.
     */
    public static final String CONSULTARENTABILIDADRESOURCECONTROLLER_PATH = "/api/consultasRentabilidad";

    /////////////////////////////OFERTAS CONTROLLER///////////////////////////////

    /**
     * The constant OFERTASCONTROLLER_PATH.
     */
    public static final String OFERTASCONTROLLER_PATH = "/api/ofertas";

    /**
     * The constant OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERTODASOFERTASPROYECTO_PATH = "/ofertaProyecto/{idProyecto}";

    /**
     * The constant OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH = "/getIdsProyectosWithOfertas";

    /**
     * The constant OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH = "/getOfertasByIdProyecto/{idProyecto}";

    /**
     * The constant OFERTASCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String OFERTASCONTROLLER_ACTUALIZARFECHABAJA_PATH = "/bajaOferta";

    /**
     * The constant OFERTASCONTROLLER_CREAR_PATH.
     */
    public static final String OFERTASCONTROLLER_CREAR_PATH = "/crearOferta";

    /**
     * The constant OFERTASCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String OFERTASCONTROLLER_ACTUALIZAR_PATH = "/editarOferta";

    /**
     * The constant OFERTASCONTROLLER_OBTENERVACIAS_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERVACIAS_PATH = "/getOfertaVacia";

    /**
     * The constant OFERTASCONTROLLER_GUARDAR_PATH.
     */
    public static final String OFERTASCONTROLLER_GUARDAR_PATH = "/altaOferta";

    /**
     * The constant OFERTASCONTROLLER_DESCARGAR_PATH.
     */
    public static final String OFERTASCONTROLLER_DESCARGAR_PATH = "/descargarOferta";

    /////////////////////////////JTW TOKEN CONTROLLER///////////////////////////////

    /**
     * The constant JWTTOKENCONTROLLER_PATH.
     */
    public static final String JWTTOKENCONTROLLER_PATH = "/api/token";

    /**
     * The constant JWTTOKENCONTROLLER_OBTENERREFRESH_PATH.
     */
    public static final String JWTTOKENCONTROLLER_OBTENERREFRESH_PATH = "/refresh";

    /////////////////////////////SOLICITUD CAMBIO  CUENTA BANCARIA CONTROLLER///////////////////////////////

    /**
     * The constant SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH.
     */
    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH = "/api/Solicitudes/SolicitudCambioCuentaBancaria";

    /**
     * The constant SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAEMPLEADO_PATH.
     */
    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAEMPLEADO_PATH = "/mostrarCuentaBancariaEmpleado";

    /**
     * The constant SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH.
     */
    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH = "/actualizarCuentaBancariaEmpleado";

    /////////////////////////////SOLICITUDES CONTROLLER///////////////////////////////

    /**
     * The constant SOLICITUDESCONTROLLER_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_PATH = "/api/solicitudes/sobreesfuerzo";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTNERVALIDACION_PATH = "/validacion";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERCONSULTAMANAGER_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTNERCONSULTAMANAGER_PATH = "/consultaManager";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERCONSULTAADMIN_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTNERCONSULTAADMIN_PATH = "/consultaAdmin";

    /**
     * The constant SOLICITUDESCONTROLLER_ACTUALIZARVALIDACION_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_ACTUALIZARVALIDACION_PATH = "/validacion";

    /**
     * The constant SOLICITUDESCONTROLLER_CREAR_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_CREAR_PATH = "/save";

    /////////////////////////////VACACIONES CONTROLLER///////////////////////////////

    /**
     * The constant VACACIONESCONTROLLER_PATH.
     */
    public static final String VACACIONESCONTROLLER_PATH = "/api/vacaciones";

    /**
     * The constant VACACIONESCONTROLLER_OBTERNERCALENDARIO_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCALENDARIO_PATH = "/calendario";

    /**
     * The constant VACACIONESCONTROLLER_OBTERNERSOLICITUDES_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLICITUDES_PATH = "/solicitud";

    /**
     * The constant VACACIONESCONTROLLER_CREARSOLICITUD_PATH.
     */
    public static final String VACACIONESCONTROLLER_CREARSOLICITUD_PATH = "/solicitud";
    /**
     * The constant VACACIONESCONTROLLER_CANCELARSOLICITUD_PATH.
     */
    public static final String VACACIONESCONTROLLER_CANCELARSOLICITUD_PATH = "/solicitud/{idSolicitudVacaciones}";
    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACION_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACION_PATH = "/validacionVacaciones";
    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONESTEAMWORK_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLICITUDESTEAMWORK_PATH = "/solicitudesTeamWork";
    /**
     * The constant VACACIONESCONTROLLER_OBTENERSOLAPES_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLAPES_PATH = "/findOverlaps";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONPLMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACIONPLMANAGER_PATH = "/validacionVacacionesPLManager";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONRRHH_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACIONRRHH_PATH = "/validacionVacacionesRRHH";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACIONMANAGER_PATH = "/validacionVacacionesManager";
    /**
     * The constant VACACIONESCONTROLLER_ACTUALIZARAVALIDACIONPL_PAT.
     */
    public static final String VACACIONESCONTROLLER_ACTUALIZARAVALIDACIONPL_PATH = "/validacionVacacionesPL";

    /**
     * The constant VACACIONESCONTROLLER_ACTUALIZARVALIDACIONMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_ACTUALIZARVALIDACIONMANAGER_PATH = "/validacionVacacionesManager";
    /**
     * The constant VACACIONESCONTROLLER_OBTENERSEGUNESTADO_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSEGUNESTADO_PATH = "/idEstadoVacaciones";

    /**
     * The constant VACACIONESCONTROLLER_SOLICITUDACTUALIZADA_PATH.
     */
    public static final String VACACIONESCONTROLLER_SOLICITUDACTUALIZADA_PATH = "/{idSolicitudVacaciones}";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTAADMIN_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTAADMIN_PATH = "/consultaVacacionesAdmin";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH = "/consultaDiasVacacionesPasadas";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTADIRECTOR_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTADIRECTOR_PATH = "/consultaVacacionesDirector";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTAMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTAMANAGER_PATH = "/consultaVacacionesManager";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTART_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTART_PATH = "/consultaVacacionesRT";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTAADMIN_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTAADMIN_PATH = "/consultaVacacionesAdmin/exportarInforme";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTADIRECTOR_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTADIRECTOR_PATH = "/consultaVacacionesDirector/exportarInforme";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTAMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTAMANAGER_PATH = "/consultaVacacionesManager/exportarInforme";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTART_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTART_PATH = "/consultaVacacionesRT/exportarInforme";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH = "/consultaDiasVacacionesPasadas/exportarInforme";
}