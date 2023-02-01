package es.futurespace.intranet.utils.constants;

/**
 * Constantes de la aplicación a nivel de API. Se compone de los diferentes datos indicados en los controladores
 */
public class ApiConstants {

    private ApiConstants() {}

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

    /////////////////////////////APP CONTROLLER///////////////////////////////

    /**
     * The constant APPCONTROLLER_PATH.
     */
    public static final String APPCONTROLLER_PATH = PATH + "app";

    /**
     * The constant APPCONTROLLER_OBTERNERVERSION_PATH.
     */
    public static final String APPCONTROLLER_OBTENERVERSION_PATH = PATH + "getVersion";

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
    public static final String FICHAJESCONTROLLER_FICHAJEONLINE_PATH = PATH + "fichajeOnline";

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
    public static final String GESTIONTARJETASCONTROLLER_BORRARTARJETAINVITADO_PATH = PATH + "tarjetas" + PATH + "usuarioExterno" + PATH + "{idUsuario}";

    /**
     * The constant GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH = PATH + "tarjetas" + EMPLEADO + PATH + "{idCiaEmpleado}";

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
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONESMANAGERS_PATH = PATH + "status" + PATH + "validationsManagers";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSMANAGERS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSMANAGERS_PATH = PATH + "periodos" + PATH + "managers";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONRT_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONRT_PATH = PATH + "status" + PATH + "validationsRT";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPROCESOMIGRACION_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPROCESOMIGRACION_PATH = PATH + "migracion";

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
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVALIDACIONIMPUTACIONES_PATH = PATH + "validacionDeImputaciones";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACION_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACION_PATH = PATH + "validarImputacion";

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
    public static final String OFERTASCONTROLLER_OBTENERTODASOFERTASPROYECTO_PATH = PATH + "ofertaProyecto" + PATH + "{idProyecto}";

    /**
     * The constant OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH = PATH + "getIdsProyectosWithOfertas";

    /**
     * The constant OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH = PATH + "getOfertasByIdProyecto" + PATH + "{idProyecto}";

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
     * The constant OFERTASCONTROLLER_GUARDAR_PATH.
     */
    public static final String OFERTASCONTROLLER_GUARDAR_PATH = PATH + "altaOferta";

    /**
     * The constant OFERTASCONTROLLER_DESCARGAR_PATH.
     */
    public static final String OFERTASCONTROLLER_DESCARGAR_PATH = PATH + "descargarOferta";

    /////////////////////////////JTW TOKEN CONTROLLER///////////////////////////////

    /**
     * The constant JWTTOKENCONTROLLER_PATH.
     */
    public static final String JWTTOKENCONTROLLER_PATH = API_PATH + PATH + "token";

    /**
     * The constant JWTTOKENCONTROLLER_OBTENERREFRESH_PATH.
     */
    public static final String JWTTOKENCONTROLLER_OBTENERREFRESH_PATH = PATH + "refresh";

    /////////////////////////////SOLICITUD CAMBIO  CUENTA BANCARIA CONTROLLER///////////////////////////////

    /**
     * The constant SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH.
     * todo: CAMBIAR A FORMATO CORRECTO
     */
    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH = API_PATH + PATH + "Solicitudes" + PATH + "SolicitudCambioCuentaBancaria";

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
    public static final String SOLICITUDESCONTROLLER_PATH = API_PATH + PATH + "solicitudes" + PATH + "sobreesfuerzo";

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

    /**
     * The constant VACACIONESCONTROLLER_SOLICITUDACTUALIZADA_PATH.
     */
    public static final String VACACIONESCONTROLLER_SOLICITUDACTUALIZADA_PATH = PATH + "{idSolicitudVacaciones}";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTA_PATH = PATH + "consulta" + ORIGIN_VIEW;

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH = PATH + "consultaDiasVacacionesPasadas";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH = VACACIONESCONTROLLER_OBTENERCONSULTA_PATH + EXPORTAR_INFORME;
    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH = VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH + EXPORTAR_INFORME;

    /////////////////////////////RENTABILIDAD CONTROLLER///////////////////////////////

    /**
     * The constant RENTABILIDADCONTROLLER_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_PATH = PATH + "rentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENER_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENER_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "proyectos" + ORIGIN_VIEW;

    /**
     * The constant RENTABILIDADCONTROLLER_EERPROYECTOSADMIN_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOS_PATH = RENTABILIDADCONTROLLER_OBTENER_PATH + EXPORTAR_INFORME;

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "proyectos" + PATH + "calidad" + EXPORTAR_INFORME;

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "ejecucionesProyecto";

    /**
     * The constant RENTABILIDADCONTROLLER_BORRAREJECUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_BORRAREJECUCION_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "deleteEjecucion";

    /**
     * The constant RENTABILIDADCONTROLLER_GUARDAREJECUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_GUARDAREJECUCION_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "saveEjecucionesProyecto";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCOSTEPUESTOS_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCOSTEPUESTOS_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "costePuestos";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERESTADOSRENTABILIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERESTADOSRENTABILIDAD_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "estadosRentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_GUARDARESTADOSRENTABILIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_GUARDARESTADOSRENTABILIDAD_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "saveEstadosRentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "distribucion";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH = RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH + EXPORTAR_INFORME;

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "calidad";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERINTEGRACIONIA_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERINTEGRACIONIA_PATH = PATH + "batchIntegracionIAsRentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENER_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_BATCHPROYECTOSPADRE_PATH = PATH + "batchRentabilidadProyectosPadre";

    /////////////////////////////PEDIDO CONTROLLER///////////////////////////////

    /**
     * The constant PEDIDOCONTROLLER_PATH.
     */
    public static final String PEDIDOCONTROLLER_PATH = "/api/pedido";

    /**
     * The constant PEDIDOCONTROLLER_OBTENERID_PATH.
     */
    public static final String PEDIDOCONTROLLER_OBTENERID_PATH = "/get/{idPedido}";

    /**
     * The constant PEDIDOCONTROLLER_OBTENERTODOS_PATH.
     */
    public static final String PEDIDOCONTROLLER_OBTENERTODOS_PATH = "/getAll";

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTUALIZARFECHABAJA_PATH = "/bajaPedido";

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZARFECHABAJALIST_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTUALIZARFECHABAJALIST_PATH = "/bajaPedidos";

    /**
     * The constant PEDIDOCONTROLLER_CREAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_CREAR_PATH = "/crearPedido";

    /**
     * The constant PEDIDOCONTROLLER_GUARDAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_GUARDAR_PATH = "/altaPedido";

    /**
     * The constant PEDIDOCONTROLLER_EXPORTAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_EXPORTAR_PATH = "/descargarPedido";

    /**
     * The constant PEDIDOCONTROLLER_CREARLIST_PATH.
     */
    public static final String PEDIDOCONTROLLER_CREARLIST_PATH = "/crearPedidos";

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTUALIZAR_PATH = "/editarPedido";

    /**
     * The constant PEDIDOCONTROLLER_OBTENERVACIO_PATH.
     */
    public static final String PEDIDOCONTROLLER_OBTENERVACIO_PATH = "/getPedidoVacio";
    /////////////////////////////PROYECTOS CONTROLLER///////////////////////////////
    /**
     * The constant PROYECTOCONTROLLER_OBTENER_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENER_PATH = "/proyecto/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERDATOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERDATOS_PATH = "/proyecto/infoIA/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String PROYECTOCONTROLLER_ACTUALIZAR_PATH = "/proyecto/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_ACTUALIZARVARIOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_ACTUALIZARVARIOS_PATH = "/proyecto/updateproyectos";
    /**
     * The constant PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH.
     */
    public static final String PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH = "/proyecto";

    /**
     * The constant PROYECTOCONTROLLER_CREARPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_CREARPROYECTOS_PATH = "/proyecto/creaproyectos";
    /**
     * The constant PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH = "/gestionProyectos/getProyectosPageable";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERPROYECTOSPADRE_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERPROYECTOSPADRE_PATH = "/proyecto/parentProjectsLimitedFromProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH = "/proyecto/getAllActiveProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERSELECTORPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERSELECTORPROYECTOS_PATH = "/proyecto/getSelectorProjects";
    /**
     * The constant PROYECTOCONTROLLER_OBTENERVALIDADORES_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERVALIDADORES_PATH = "/proyecto/validadores";



    /**
     * The constant PROYECTOCONTROLLER_OBTENERPROYECTOSHIJO_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERPROYECTOSHIJO_PATH = "/proyecto/hijos/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_EXPORTARPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_EXPORTARPROYECTOS_PATH = "/gestionProyectos/exportProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSBRT_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSBRT_PATH = "/proyecto/getProjectsIdsByRT";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSUE_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSUE_PATH = "/proyecto/getAllProjectsByIdsUE";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRT_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRT_PATH = "/proyecto/getAllProjectsByIdRT";
    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRC_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRC_PATH = "/proyecto/getAllProjectsByIdRC";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSVALIDADOR_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSVALIDADOR_PATH = "/proyecto/getAllProjectsByIdValidador";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSMANAGER_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSMANAGER_PATH = "/proyecto/getAllProjectsByIdManager";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERTODOSEMPLEADOSPROYECTO_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERIDTODOSEMPLEADOSPROYECTO_PATH = "proyectos/getAllEmployeesIdsByProjects";

    /////////////////////////////OFICINAS CONTROLLER///////////////////////////////
    /**
     * The constant OFICINASCONTROLLER_OBTENERTODAS_PATH.
     */
    public static final String OFICINASCONTROLLER_OBTENERTODAS_PATH = "/oficinas";

    /////////////////////////////VALORES CONTROLLER///////////////////////////////
    /**
     * The constant VALORESCONTROLLER_CREARVALORES_PATH.
     */
    public static final String VALORESCONTROLLER_CREARVALORES_PATH = "/valores";
    /**
     * The constant VALORESCONTROLLER_CREARVALORES_PATH.
     */
    public static final String VALORESCONTROLLER_OBTENERVALORES_PATH = "/valores";

    /**
     * The constant VALORESCONTROLLER_BORRARVALORESID_PATH.
     */
    public static final String VALORESCONTROLLER_BORRARVALORESID_PATH = "/valores/{idValores}";

    /**
     * The constant VALORESCONTROLLER_ACTUALIZARVALORES_PATH.
     */
    public static final String VALORESCONTROLLER_ACTUALIZARVALORES_PATH = "/valores";

    /**
     * The constant VALORESCONTROLLER_OBTENERVALORESID_PATH.
     */
    public static final String VALORESCONTROLLER_OBTENERVALORESID_PATH = "/valores/{idValores}";
    /////////////////////////////UNIDADES EJECUCION CONTROLLER///////////////////////////////
    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_CREARUNIDAD_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_CREARUNIDAD_PATH = "/unidadesEjecucion";
    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH = "/lista/unidadesEjecucion";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_ACTUALIZARUNIDAD_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_ACTUALIZARUNIDAD_PATH = "/unidadesEjecucion";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADES_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADES_PATH = "/unidadesEjecucion";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH = "/unidadesEjecucion/{id}";

    public static final String UNIDADESEJECUCIONCONTROLLER_ALTA_COMPROMISO_PATH = "/unidadesEjecucionActivar";

/////////////////////////////UBICACIONES CONTROLLER///////////////////////////////

    /**
     * The constant UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH.
     */
    public static final String UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH = "/ubicaciones";

    /////////////////////////////TIPOS PROYECTO CONTROLLER///////////////////////////////
    /**
     * The constant TIPOSPROYECTOCONTROLLER_CREARPROYECTO_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_CREARPROYECTO_PATH = "/tiposProyecto";

    /**
     * The constant TIPOSPROYECTOCONTROLLER_OBTENERPROYECTO_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_OBTENERPROYECTO_PATH = "/tiposProyecto";
    /**
     * The constant TIPOSPROYECTOCONTROLLER_ACTUALIZARPROYECTO_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_ACTUALIZARPROYECTO_PATH = "/tiposProyecto";

    /**
     * The constant TIPOSPROYECTOCONTROLLER_OBTENERPROYECTOID_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_OBTENERPROYECTOID_PATH = "/tiposProyecto/{idTipoProyecto}";

    /**
     * The constant TIPOSPROYECTOCONTROLLER_BORRARPROYECTOID_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_BORRARPROYECTOID_PATH = "/tiposProyecto/{idTipoProyecto}";

    /////////////////////////////TIPOS ACTIVIDAD CONTROLLER///////////////////////////////

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH = "/tipoActividad";

        public static final String TIPOSACTIVIDAD_ACTIVAR_PATH = "/altaTipoActividad";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_ACTUALIZARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_ACTUALIZARTIPOACTIVIDAD_PATH = "/tipoActividad";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH = "/tipoActividad/{idTipoActividad}";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDAD_PATH = "/tipoActividad";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIA_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIA_PATH = "/tipoActividadIA";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIQA_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIQA_PATH = "/tipoActividad/iqa";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIQAVACACIONESYDESARROLLO_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIQAVACACIONESYDESARROLLO_PATH = "/tipoActividad/iqa/future";
    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIQALARGOPLAZO_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIQALARGOPLAZO_PATH = "/tipoActividad/iqa/futureLargoPlazo";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADACTIVOSRANGOFECHA_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADACTIVOSRANGOFECHA_PATH = "/tiposActividad/activos/rangoFechas";

    /////////////////////////////TIPO GESTOR DOCUMENTACION CONTROLLER///////////////////////////////
    /**
     * The constant TIPOGESTORDOCUMENTACIONCONTROLLER_OBTENERTIPOGESTORDOCUMENTACION_PATH.
     */
    public static final String TIPOGESTORDOCUMENTACIONCONTROLLER_OBTENERTIPOGESTORDOCUMENTACION_PATH = "/tipoGestorDocumentacion";

    /////////////////////////////TIPO DESARROLLO CONTROLLER///////////////////////////////
    /**
     * The constant TIPODESARROLLOCONTROLLER_CREARTIPODESARROLLO_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_CREARTIPODESARROLLO_PATH = "/tipoDesarrollo";

    /**
     * The constant TIPODESARROLLOCONTROLLER_OBTENERTIPOSDESARROLLO_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_OBTENERTIPOSDESARROLLO_PATH = "/tipoDesarrollo";

    public static final String TIPOSDESARROLLOCONTROLLER_ACTIVAR_PATH = "/altaTipoDesarrollo";

    /**
     * The constant TIPODESARROLLOCONTROLLER_ACTUALIZARTIPODESARROLLO_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_ACTUALIZARTIPODESARROLLO_PATH = "/tipoDesarrollo";

    /**
     * The constant TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH = "/tipoDesarrollo/{idTipoDesarrollo}";

    /////////////////////////////TIPO CLIENTE CONTROLLER///////////////////////////////
    /**
     * The constant TIPOCLIENTECONTROLLER_CREARTIPOCLIENTE_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_CREARTIPOCLIENTE_PATH = "/tiposCliente";
    public static final String TIPOSCLIENTECONTROLLER_ACTIVAR_PATH = "/altaTipoCliente";

    /**
     * The constant TIPOCLIENTECONTROLLER_ACTUALIZARTIPOCLIENTE_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_ACTUALIZARTIPOCLIENTE_PATH = "/tiposCliente";

    /**
     * The constant TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTE_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTE_PATH = "/tiposCliente";

    /**
     * The constant TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTEID_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTEID_PATH = "/tiposCliente/{idTipoCliente}";

    /**
     * The constant TIPOCLIENTECONTROLLER_BORRARTIPOCLIENTEID_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_BORRARTIPOCLIENTEID_PATH = "/tiposCliente/{idTipoCliente}";

    /////////////////////////////SECTORES CONTROLLER///////////////////////////////

    /**
     * The constant SECTORESCONTROLLER_OBTENERSECTORES_PATH.
     */
    public static final String SECTORESCONTROLLER_OBTENERSECTORES_PATH = "/sectores";

    public static final String SECTORESCONTROLLER_ACTIVAR_SECTORES_PATH = "/altaSectores";

    /**
     * The constant SECTORESCONTROLLER_OBTENERSECTORID_PATH.
     */
    public static final String SECTORESCONTROLLER_OBTENERSECTORID_PATH = "/sectores/{idSector}";

    /**
     * The constant SECTORESCONTROLLER_CREARSECTOR_PATH.
     */
    public static final String SECTORESCONTROLLER_CREARSECTOR_PATH = "/sectores";

    /**
     * The constant SECTORESCONTROLLER_ACTUALIZARSECTOR_PATH.
     */
    public static final String SECTORESCONTROLLER_ACTUALIZARSECTOR_PATH = "/sectores";

    /**
     * The constant SECTORESCONTROLLER_BORRARSECTORID_PATH.
     */
    public static final String SECTORESCONTROLLER_BORRARSECTORID_PATH = "/sectores/{idSector}";

    /////////////////////////////ROLES CONTROLLER///////////////////////////////

    /**
     * The constant ROLESCONTROLLER_OBTENERLISTARESPONSABLES_PATH.
     */
    public static final String ROLESCONTROLLER_OBTENERLISTARESPONSABLES_PATH = "/compruebaSiResponsable";

    /**
     * The constant ROLESCONTROLLER_OBTENERLISTAEMPLEADOSSINROL_PATH.
     */
    public static final String ROLESCONTROLLER_OBTENERLISTAEMPLEADOSSINROL_PATH = "/rolesEmpleadosWithoutIdRol";

    /**
     * The constant ROLESCONTROLLER_ASIGNARROLEMPLEADOS_PATH.
     */
    public static final String ROLESCONTROLLER_ASIGNARROLEMPLEADOS_PATH = "/roles/assignRoleToEmployees/{idRol}";

    /**
     * The constant ROLESCONTROLLER_ASIGNARROLESEMPLEADO_PATH.
     */
    public static final String ROLESCONTROLLER_ASIGNARROLESEMPLEADO_PATH = "/roles/assignRolesToEmployee/{idCiaEmpleado}";

    /**
     * The constant ROLESCONTROLLER_BORRARROLESEMPLEADO_PATH.
     */
    public static final String ROLESCONTROLLER_BORRARROLESEMPLEADO_PATH = "/roles/deleteRolesFromEmployee/{idCiaEmpleado}";

    /////////////////////////////PUESTOS CONTROLLER///////////////////////////////

    /**
     * The constant PUESTOSCONTROLLER_CREARPUESTO_PATH.
     */
    public static final String PUESTOSCONTROLLER_CREARPUESTO_PATH = "/puestos";

    public static final String PUESTOSCONTROLLER_ACTIVAR_PUESTO_PATH = "/activarPuestos";


    /**
     * The constant PUESTOSCONTROLLER_ACTUALIZARPUESTOEMPLEADO_PATH.
     */
    public static final String PUESTOSCONTROLLER_ACTUALIZARPUESTOEMPLEADO_PATH = "/puestos";

    /**
     * The constant PUESTOSCONTROLLER_OBTENERPUESTOSACTIVOS_PATH.
     */
    public static final String PUESTOSCONTROLLER_OBTENERPUESTOSACTIVOS_PATH = "/puestos";

    /**
     * The constant PUESTOSCONTROLLER_BORRARPUESTOID_PATH.
     */
    public static final String PUESTOSCONTROLLER_BORRARPUESTOID_PATH = "/puestos/{id}";

    /////////////////////////////PROBABILIDADES VENTA CONTROLLER///////////////////////////////

    /**
     * The constant PROBABILIDADVENTACONTROLLER_CREARPROBABILIDADVENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_CREARPROBABILIDADVENTA_PATH = "/probabilidadesVenta";

    public static final String PROBABILIDADVENTACONTROLLER_ACTIVAR_PROBABILIDAD_VENTA_PATH = "/activarProbabilidadesVenta";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTA_PATH = "/probabilidadesVenta";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_ACTUALIZARPROBABILIDADESVENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_ACTUALIZARPROBABILIDADESVENTA_PATH = "/probabilidadesVenta";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTAID_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTAID_PATH = "/probabilidadesVenta/{idProbabilidadesVenta}";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_BORRARPROBABILIDADESVENTAID_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_BORRARPROBABILIDADESVENTAID_PATH = "/probabilidadesVenta/{idProbabilidadesVenta}";

    /////////////////////////////ESTADOS PROYECTO CONTROLLER///////////////////////////////

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTO_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTO_PATH = "/estadosProyecto";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLISTAACTIVOS_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLISTAACTIVOS_PATH = "/estadosProyectoForActiveOrAllProjects";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_CREARESTADOPROYECTO_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_CREARESTADOPROYECTO_PATH = "/estadosProyecto";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_ACTUALIZARESTADOPROYECTO_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_ACTUALIZARESTADOPROYECTO_PATH = "/estadosProyecto";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH = "/estadosProyecto/{idEstadoProyecto}";

    public static final String ESTADOS_PROYECTO_CONTROLLER_ACTIVAR_ESTADO_PROYECTO_PATH = "/activarEstadosProyecto";

    /////////////////////////////ESTADOS OFERTA CONTROLLER///////////////////////////////

    /**
     * The constant ESTADOSOFERTACONTROLLER_CREARESTADOOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_CREARESTADOOFERTA_PATH = "/estadoOferta";

    /**
     * The constant ESTADOSOFERTACONTROLLER_OBTENERTODOSESTADOSOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_OBTENERTODOSESTADOSOFERTA_PATH = "/estadoOferta";

    /**
     * The constant ESTADOSOFERTACONTROLLER_ACTUALIZARESTADOOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_ACTUALIZARESTADOOFERTA_PATH = "/estadoOferta";

    /**
     * The constant ESTADOSOFERTACONTROLLER_OBTENERESTADOOFERTAID_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_OBTENERESTADOOFERTAID_PATH = "/estadoOferta/{idEstadoOferta}";

    /**
     * The constant ESTADOSOFERTACONTROLLER_OBTENERNOMBREESTADOOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_OBTENERNOMBREESTADOOFERTA_PATH = "/estadoOferta/nombre";

    /**
     * The constant ESTADOSOFERTACONTROLLER_ACTUALIZARFECHABAJAESTADOOFERTAID_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_ACTUALIZARFECHABAJAESTADOOFERTAID_PATH = "/estadoOferta/{idEstadoOferta}";

    public static final String ESTADOS_OFERTA_CONTROLLER_ACTIVAR_ESTADO_OFERTA_PATH = "/activarEstadoOferta";

    /////////////////////////////EMPLEADOS CONTROLLER///////////////////////////////

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERCONECTADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERCONECTADO_PATH = "/empleados/loggedIn";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERTODOS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERTODOS_PATH = "/empleados";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENEREMPLEADOIDCIA_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENEREMPLEADOIDCIA_PATH = "/empleados/idCia";

    /**
     * The constant EMPLEADOSCONTROLLER_INCORPORAREMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_INCORPORAREMPLEADO_PATH = "/empleados/new";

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
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSMISMOPUESTO_PATH = "/empleados/puesto";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSPUESTOTAMSDM_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSPUESTOTAMSDM_PATH = "/empleados/puestoTamSdm";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSROL_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSROL_PATH = "/empleados/rol";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAMANAGERS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAMANAGERS_PATH = "/empleados/managers";

    /**
     * The constant EMPLEADOSCONTROLLER_GUARDARNUMEROEMPLEADOSMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_GUARDARNUMEROEMPLEADOSMANAGER_PATH = "/empleados/countEmpleadosAssigned2Manager";



    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSIDCIAMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSIDCIAMANAGER_PATH = "/empleadosDeManager/employeeByManager";


    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH = "/empleadosDeRT/RTList";

    /**
     * The constant EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH = "/empleadosDeManager";

    /**
     * The constant EMPLEADOSCONTROLLER_COMPROBAREMPLEADOESMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_COMPROBAREMPLEADOESMANAGER_PATH = "/empleadosDeManager/managerUser";

    /**
     * The constant EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH = EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH + EXPORTAR_INFORME;

    /**
     * The constant EMPLEADOSCONTROLLER_BAJAEMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_BAJAEMPLEADO_PATH = "/empleadosDeManager/bajaEmpleado/{id}";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTART_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTART_PATH = "/empleados/getRts";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH = "/empleados/getRcs";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH.
     */
    public static final String DIASAPAGAREMPLEADOBAJA_PATH = "/empleados/getDiasAPagar";

    /////////////////////////////DOMICILIOS EMPLEADO CONTROLLER///////////////////////////////
    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOS_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_PATH = "/domicilios";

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
     * The constant CONTACTOCONTROLLER_CREARCONTACTO_PATH.
     */
    public static final String CONTACTOCONTROLLER_CREARCONTACTO_PATH = "/contactos";


    /**
     * The constant CONTACTOCONTROLLER_ACTUALIZARCONTACTO_PATH.
     */
    public static final String CONTACTOCONTROLLER_ACTUALIZARCONTACTO_PATH = "/contactos";

    /**
     * The constant CONTACTOCONTROLLER_OBTENERLISTACONTACTOS_PATH.
     */
    public static final String CONTACTOCONTROLLER_OBTENERLISTACONTACTOS_PATH = "/contactos";

    /**
     * The constant CONTACTOCONTROLLER_OBTENERCONTACTOID_PATH.
     */
    public static final String CONTACTOCONTROLLER_OBTENERCONTACTOID_PATH = "/contactos/{id}";

    /**
     * The constant CONTACTOCONTROLLER_BORRARCONTACTO_PATH.
     */
    public static final String CONTACTOCONTROLLER_BORRARCONTACTO_PATH = "/contactos";

    /////////////////////////////COMPROMISOS CONTROLLER///////////////////////////////

    /**
     * The constant COMPROMISOSCONTROLLER_CREARCOMPROMISO_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_CREARCOMPROMISO_PATH = "/compromiso";

    /**
     * The constant COMPROMISOSCONTROLLER_OBTENERLISTACOMPROMISOS_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_OBTENERLISTACOMPROMISOS_PATH = "/compromiso";

    /**
     * The constant COMPROMISOSCONTROLLER_ACTUALIZARCOMPROMISO_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_ACTUALIZARCOMPROMISO_PATH = "/compromiso";

    /**
     * The constant COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH = "/compromiso/{id}";

    /**
     * The constant COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH = "/compromiso/{id}";
    public static final String COMPROMISOSCONTROLLER_ACTIVAR_COMPROMISO_PATH = "/activarCompromiso";


    /////////////////////////////COMPANIA CONTROLLER///////////////////////////////
    /**
     * The constant COMPANIACONTROLLER_BORRARCOMPANIAID_PATH.
     */
    public static final String COMPANIASCONTROLLER_BORRARCOMPANIAID_PATH = "/compania/{id}";
    /**
     * The constant COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH = "/companiaAll";

    /**
     * The constant COMPANIACONTROLLER_OBTENERLISTACOMPANIASPAGINACION_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERLISTACOMPANIASPAGINACION_PATH = "/companiaPage";

    /**
     * The constant COMPANIACONTROLLER_OBTENERCOMPANIAPORDEFECTO_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERCOMPANIAPORDEFECTO_PATH = "/companiaPorDefecto";

    /**
     * The constant COMPANIACONTROLLER_ACTUALIZARCOMPANIA_PATH.
     */
    public static final String COMPANIACONTROLLER_ACTUALIZARCOMPANIA_PATH = "/compania";

    /**
     * The constant COMPANIACONTROLLER_CREARCOMPANIA_PATH.
     */
    public static final String COMPANIACONTROLLER_CREARCOMPANIA_PATH = "/compania";

    /////////////////////////////CLIENTES CONTROLLER///////////////////////////////

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH = "/clientesLimited";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTACLIENTESPAGINACION_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTACLIENTESPAGINACION_PATH = "/clientes";


    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH = "/clientesByRT";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH = "/clientesLimitedFromProjectsByUser";

    /**
     * The constant CLIENTESCONTROLLER_CREARCLIENTE_PATH.
     */
    public static final String CLIENTESCONTROLLER_CREARCLIENTE_PATH = "/clientes";

    /**
     * The constant CLIENTESCONTROLLER_ACTUALIZARCLIENTE_PATH.
     */
    public static final String CLIENTESCONTROLLER_ACTUALIZARCLIENTE_PATH = "/clientes";

    /////////////////////////////CALENDARIO CONTROLLER///////////////////////////////
    /**
     * The constant CALENDARIOCONTROLLER_OBTENERLISTACALENDARIO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERLISTACALENDARIO_PATH = "/calendario";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERLISTACALENDARIOPORTIPOJORNADA_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERLISTACALENDARIOPORTIPOJORNADA_PATH = "/calendario/tipoJornada";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERCALENDARIODATOSVACACIONES_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERCALENDARIODATOSVACACIONES_PATH = "/calendario/datosVacaciones";

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARTIPOSJORNADA_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARTIPOSJORNADA_PATH = "/calendario/tipoJornada";

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARDATOSVACACIONES_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARDATOSVACACIONES_PATH = "/calendario/datosVacaciones";

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARFORMULARIO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARFORMULARIO_PATH = "/calendario/formulario";

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARCALENDARIO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARCALENDARIO_PATH = "/calendario";

    /**
     * The constant CALENDARIOCONTROLLER_BORRAREVENTOSCALENDARIO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_BORRAREVENTOSCALENDARIO_PATH = "/calendario";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERCALENDARIOEMPLEADO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERCALENDARIOEMPLEADO_PATH = "/calendario/empleadoYPeriodo";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERFESTIVOS_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERFESTIVOS_PATH = "/calendario/laborablesEntreFechas";

    /////////////////////////////ALARMA CONTROLLER///////////////////////////////

    /**
     * The constant ALARMACONTROLLER_CREARALARMA_PATH.
     */
    public static final String ALARMACONTROLLER_CREARALARMA_PATH = "/alarmas";

    /**
     * The constant ALARMACONTROLLER_OBTENERTODASALARMAS_PATH.
     */
    public static final String ALARMACONTROLLER_OBTENERTODASALARMAS_PATH = "/alarmas";

    /**
     * The constant ALARMACONTROLLER_ACTUALIZARALARMAS_PATH.
     */
    public static final String ALARMACONTROLLER_ACTUALIZARALARMAS_PATH = "/alarmas";

    /**
     * The constant ALARMACONTROLLER_OBTENERALARMAID_PATH.
     */
    public static final String ALARMACONTROLLER_OBTENERALARMAID_PATH = "/alarmas/{idAlarma}";

    /**
     * The constant ALARMACONTROLLER_BORRARALARMAID_PATH.
     */
    public static final String ALARMACONTROLLER_BORRARALARMAID_PATH = "/alarmas/{idAlarma}";
}