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

    /////////////////////////////APP CONTROLLER///////////////////////////////

    /**
     * The constant APPCONTROLLER_PATH.
     */
    public static final String APPCONTROLLER_PATH = PATH + "app";

    /**
     * The constant APPCONTROLLER_OBTERNERVERSION_PATH.
     */
    public static final String APPCONTROLLER_OBTENERVERSION_PATH = PATH + "getVersion";

    ////////////////////////////////////////////////////////////

    /////////////////////////////COMUNICACION CONTROLLER///////////////////////////////

    /**
     * The constant COMUNICACIONCONTROLLER_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_PATH = PATH + "api/communication";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_DOCUMENTOS_PATH = PATH + "documents";

    /**
     * The constant COMUNICACIONCONTROLLER_INCORPORARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_INCORPORARDOCUMENTOS_PATH = PATH + "documents/new";

    /**
     * The constant COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH = PATH + "documents/update";

    /**
     * The constant COMUNICACIONCONTROLLER_BORRARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_BORRARDOCUMENTOS_PATH = PATH + "documents/delete";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH = PATH + "documents/getUrl";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_VIDEOS_PATH = PATH + "videos";

    /**
     * The constant COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH = PATH + "videos/new";

    /**
     * The constant COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH = PATH + "videos/update";

    /**
     * The constant COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH = PATH + "videos/delete";

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH = PATH + "videos/tiposVideo";


    /////////////////////////////FEED READER///////////////////////////////

    /**
     * The constant FEEDREADERCONTROLLER_PATH.
     */
    public static final String FEEDREADERCONTROLLER_PATH = PATH + "api/feedreader";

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
     * The constant FICHAJESCONTROLLER_CREARFICHAJEONLINE_PATH.
     */
    public static final String FICHAJESCONTROLLER_CREARFICHAJEONLINE_PATH = PATH + "fichajeOnline/fichaje{tipoFichaje}";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERESTADOCONEXION_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERESTADOCONEXION_PATH = PATH + "fichajesOnline/estadoConexion";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERHORAACTUAL_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERHORAACTUAL_PATH = PATH + "fichajesOnline/horaActualBBDD";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERULTIMOFICHAJETIPO_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERULTIMOFICHAJETIPO_PATH = PATH + "fichajesOnline/ultimoFichajePorTipo";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERTIEMPOSPAUSA_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERTIEMPOSPAUSA_PATH = PATH + "fichajesOnline/tiemposPausa";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERIDSEMPLEADOS_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERIDSEMPLEADOS_PATH = PATH + "fichajes/ids/";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERERRONEOS_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERERRONEOS_PATH = PATH + "fichajesErroneos/";

    /**
     * The constant FICHAJESCONTROLLER_EXPORTAR_PATH.
     */
    public static final String FICHAJESCONTROLLER_EXPORTAR_PATH = PATH + "fichajes/exportarInforme/";

    /**
     * The constant FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH = PATH + "fichajes/horasTotales";

    public static final String GESTIONTARJETASCONTROLLER_TARJETASINVITADOS_PATH = PATH + "tarjetasInvitados";


    /**
     * The constant FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH.
     */
    public static final String FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH = PATH + "fichajes/horasTotales/exportarInforme";

    /////////////////////////////GESTIÓN TARJETAS CONTROLLER///////////////////////////////



    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASEMPLEADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASEMPLEADOS_PATH = PATH + "gestionTarjetas/tarjetasEmpleados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASRASPBERRY_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASRASPBERRY_PATH = PATH + "gestionTarjetas/tarjetasRaspberrys";

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH = PATH + "gestionTarjetas/tarjetasInvitados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_CREARTARJETASTEMPORALES_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_CREARTARJETASTEMPORALES_PATH = PATH + "tarjetasTemporalesEmpleados";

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
    public static final String GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH = PATH + "tarjetas/empleado/{idCiaEmpleado}";

    /////////////////////////////IA IMPUTACIONES HORAS CONTROLLER///////////////////////////////

    /**
     * The constant IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH.
     */
    public static final String IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH = PATH + "informes/empleado";

    /**
     * The constant IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH.
     */
    public static final String IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH = PATH + "informes/empleado/exportarInforme";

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
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESEMPLEADOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESEMPLEADOS_PATH = PATH + "consultas/{originView}";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARIMPUTACIONESEMPLEADOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARIMPUTACIONESEMPLEADOS_PATH = PATH + "consultas/{originView}/exportarInforme";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARESTADOVALIDACIONES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARESTADOVALIDACIONES_PATH = PATH + "consultas/estadoValidaciones/exportarInforme";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOIAS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOIAS_PATH = PATH + "getEstados";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMPLEADOESTADO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMPLEADOESTADO_PATH = PATH + "IAempleadosEstado";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERTODASIASEMPLEADOESTADO_PATH.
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
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERCONSULTAIASEMPLEADOSESTADO_PATH = PATH + "AllIAsEmployeesStateAdmin";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESPENDIENTES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESPENDIENTES_PATH = PATH + "imputacionesPendientesManager";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESOTROSPROYECTOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESOTROSPROYECTOS_PATH = PATH + "consultas/infoOtherProjects";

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
    public static final String OFERTASCONTROLLER_PATH = PATH + "api/ofertas";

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
     * The constant OFERTASCONTROLLER_GUARDAR_PATH.
     */
    public static final String OFERTASCONTROLLER_GUARDAR_PATH = PATH + "altaOferta";

    /**
     * The constant OFERTASCONTROLLER_DESCARGAR_PATH.
     */
    public static final String OFERTASCONTROLLER_DESCARGAR_PATH = PATH + "descargarOferta";

    /////////////////////////////SOLICITUD CAMBIO  CUENTA BANCARIA CONTROLLER///////////////////////////////

    /**
     * The constant SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH.
     */
    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH = PATH + "api/Solicitudes/SolicitudCambioCuentaBancaria";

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
    public static final String SOLICITUDESCONTROLLER_PATH = PATH + "api/solicitudes/sobreesfuerzo";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH = PATH + "validacion";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH = PATH + "consulta/{originView}";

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
    public static final String VACACIONESCONTROLLER_PATH = PATH + "api/vacaciones";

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
    public static final String VACACIONESCONTROLLER_CANCELARSOLICITUD_PATH = PATH + "solicitud/{idSolicitudVacaciones}";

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
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTA_PATH = PATH + "consulta/{originView}";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH = PATH + "consultaDiasVacacionesPasadas";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH = PATH + "consulta/{originView}/exportarInforme";
    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH = PATH + "consultaDiasVacacionesPasadas/exportarInforme";

    /////////////////////////////RENTABILIDAD CONTROLLER///////////////////////////////
    /**
     * The constant RENTABILIDADCONTROLLER_OBTENER_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENER_PATH = PATH + "rentabilidad/proyectos/{originView}";
    /**
     * The constant RENTABILIDADCONTROLLER_EERPROYECTOSADMIN_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOS_PATH = PATH + "rentabilidad/proyectos/{originView}/exportarInforme";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH = PATH + "rentabilidad/proyectos/calidad/exportarInforme";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH = PATH + "rentabilidad/ejecucionesProyecto";

    /**
     * The constant RENTABILIDADCONTROLLER_BORRAREJECUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_BORRAREJECUCION_PATH = PATH + "rentabilidad/deleteEjecucion";

    /**
     * The constant RENTABILIDADCONTROLLER_GUARDAREJECUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_GUARDAREJECUCION_PATH = PATH + "rentabilidad/saveEjecucionesProyecto";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCOSTEPUESTOS_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCOSTEPUESTOS_PATH = PATH + "rentabilidad/costePuestos";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERESTADOSRENTABILIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERESTADOSRENTABILIDAD_PATH = PATH + "rentabilidad/estadosRentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_GUARDARESTADOSRENTABILIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_GUARDARESTADOSRENTABILIDAD_PATH = PATH + "rentabilidad/saveEstadosRentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH = PATH + "rentabilidad/distribucion";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH = PATH + "rentabilidad/distribucion/exportarInforme";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH = PATH + "rentabilidad/calidad";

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
     * The constant PEDIDOCONTROLLER_ACTUALIZARFECHABAJALIST_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTUALIZARFECHABAJALIST_PATH = PATH + "bajaPedidos";

    /**
     * The constant PEDIDOCONTROLLER_CREAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_CREAR_PATH = PATH + "crearPedido";

    /**
     * The constant PEDIDOCONTROLLER_GUARDAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_GUARDAR_PATH = PATH + "altaPedido";

    /**
     * The constant PEDIDOCONTROLLER_EXPORTAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_EXPORTAR_PATH = PATH + "descargarPedido";
    /**
     * The constant PEDIDOCONTROLLER_CREARLIST_PATH.
     */
    public static final String PEDIDOCONTROLLER_CREARLIST_PATH = PATH + "crearPedidos";

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTUALIZAR_PATH = PATH + "editarPedido";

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
    public static final String PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH = PATH + "proyecto";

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

    /////////////////////////////OFICINAS CONTROLLER///////////////////////////////
    /**
     * The constant OFICINASCONTROLLER_OBTENERTODAS_PATH.
     */
    public static final String OFICINASCONTROLLER_OBTENERTODAS_PATH = PATH + "oficinas";

    /////////////////////////////VALORES CONTROLLER///////////////////////////////
    /**
     * The constant VALORESCONTROLLER_CREARVALORES_PATH.
     */
    public static final String VALORESCONTROLLER_CREARVALORES_PATH = PATH + "valores";
    /**
     * The constant VALORESCONTROLLER_CREARVALORES_PATH.
     */
    public static final String VALORESCONTROLLER_OBTENERVALORES_PATH = PATH + "valores";

    /**
     * The constant VALORESCONTROLLER_BORRARVALORESID_PATH.
     */
    public static final String VALORESCONTROLLER_BORRARVALORESID_PATH = PATH + "valores/{idValores}";

    /**
     * The constant VALORESCONTROLLER_ACTUALIZARVALORES_PATH.
     */
    public static final String VALORESCONTROLLER_ACTUALIZARVALORES_PATH = PATH + "valores";

    /**
     * The constant VALORESCONTROLLER_OBTENERVALORESID_PATH.
     */
    public static final String VALORESCONTROLLER_OBTENERVALORESID_PATH = PATH + "valores/{idValores}";

    /////////////////////////////UNIDADES EJECUCION CONTROLLER///////////////////////////////
    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_CREARUNIDAD_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_CREARUNIDAD_PATH = PATH + "unidadesEjecucion";
    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH = PATH + "lista/unidadesEjecucion";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_ACTUALIZARUNIDAD_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_ACTUALIZARUNIDAD_PATH = PATH + "unidadesEjecucion";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADES_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADES_PATH = PATH + "unidadesEjecucion";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH = PATH + "unidadesEjecucion/{id}";

    public static final String UNIDADESEJECUCIONCONTROLLER_ALTA_COMPROMISO_PATH = PATH + "unidadesEjecucionActivar";

/////////////////////////////UBICACIONES CONTROLLER///////////////////////////////

    /**
     * The constant UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH.
     */
    public static final String UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH = PATH + "ubicaciones";

    /////////////////////////////TIPOS PROYECTO CONTROLLER///////////////////////////////
    /**
     * The constant TIPOSPROYECTOCONTROLLER_CREARPROYECTO_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_CREARPROYECTO_PATH = PATH + "tiposProyecto";

    /**
     * The constant TIPOSPROYECTOCONTROLLER_OBTENERPROYECTO_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_OBTENERPROYECTO_PATH = PATH + "tiposProyecto";
    /**
     * The constant TIPOSPROYECTOCONTROLLER_ACTUALIZARPROYECTO_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_ACTUALIZARPROYECTO_PATH = PATH + "tiposProyecto";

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
    public static final String TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH = PATH + "tipoActividad";

        public static final String TIPOSACTIVIDAD_ACTIVAR_PATH = PATH + "activarTipoActividad";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_ACTUALIZARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_ACTUALIZARTIPOACTIVIDAD_PATH = PATH + "tipoActividad";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH = PATH + "tipoActividad/{idTipoActividad}";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDAD_PATH = PATH + "tipoActividad";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIA_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIA_PATH = PATH + "tipoActividadIA";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADACTIVOSRANGOFECHA_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADACTIVOSRANGOFECHA_PATH = PATH + "tiposActividad/activos/rangoFechas";

    /////////////////////////////TIPO GESTOR DOCUMENTACION CONTROLLER///////////////////////////////
    /**
     * The constant TIPOGESTORDOCUMENTACIONCONTROLLER_OBTENERTIPOGESTORDOCUMENTACION_PATH.
     */
    public static final String TIPOGESTORDOCUMENTACIONCONTROLLER_OBTENERTIPOGESTORDOCUMENTACION_PATH = PATH + "tipoGestorDocumentacion";

    /////////////////////////////TIPO DESARROLLO CONTROLLER///////////////////////////////
    /**
     * The constant TIPODESARROLLOCONTROLLER_CREARTIPODESARROLLO_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_CREARTIPODESARROLLO_PATH = PATH + "tipoDesarrollo";

    /**
     * The constant TIPODESARROLLOCONTROLLER_OBTENERTIPOSDESARROLLO_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_OBTENERTIPOSDESARROLLO_PATH = PATH + "tipoDesarrollo";

    public static final String TIPOSDESARROLLOCONTROLLER_ACTIVAR_PATH = PATH + "activarTipoDesarrollo";

    /**
     * The constant TIPODESARROLLOCONTROLLER_ACTUALIZARTIPODESARROLLO_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_ACTUALIZARTIPODESARROLLO_PATH = PATH + "tipoDesarrollo";

    /**
     * The constant TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH = PATH + "tipoDesarrollo/{idTipoDesarrollo}";

    /////////////////////////////TIPO CLIENTE CONTROLLER///////////////////////////////
    /**
     * The constant TIPOCLIENTECONTROLLER_CREARTIPOCLIENTE_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_CREARTIPOCLIENTE_PATH = PATH + "tiposCliente";

    /**
     * The constant TIPOSCLIENTECONTROLLER_ACTIVAR_PATH.
     */
    public static final String TIPOSCLIENTECONTROLLER_ACTIVAR_PATH = PATH + "activarTipoCliente";

    /**
     * The constant TIPOCLIENTECONTROLLER_ACTUALIZARTIPOCLIENTE_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_ACTUALIZARTIPOCLIENTE_PATH = PATH + "tiposCliente";

    /**
     * The constant TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTE_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTE_PATH = PATH + "tiposCliente";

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
     * The constant SECTORESCONTROLLER_OBTENERSECTORES_PATH.
     */
    public static final String SECTORESCONTROLLER_OBTENERSECTORES_PATH = PATH + "sectores";

    public static final String SECTORESCONTROLLER_ACTIVAR_SECTORES_PATH = PATH + "activarSectores";

    /**
     * The constant SECTORESCONTROLLER_OBTENERSECTORID_PATH.
     */
    public static final String SECTORESCONTROLLER_OBTENERSECTORID_PATH = PATH + "sectores/{idSector}";

    /**
     * The constant SECTORESCONTROLLER_CREARSECTOR_PATH.
     */
    public static final String SECTORESCONTROLLER_CREARSECTOR_PATH = PATH + "sectores";

    /**
     * The constant SECTORESCONTROLLER_ACTUALIZARSECTOR_PATH.
     */
    public static final String SECTORESCONTROLLER_ACTUALIZARSECTOR_PATH = PATH + "sectores";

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
     * The constant PUESTOSCONTROLLER_CREARPUESTO_PATH.
     */
    public static final String PUESTOSCONTROLLER_CREARPUESTO_PATH = PATH + "puestos";

    public static final String PUESTOSCONTROLLER_ACTIVAR_PUESTO_PATH = PATH + "activarPuestos";


    /**
     * The constant PUESTOSCONTROLLER_ACTUALIZARPUESTOEMPLEADO_PATH.
     */
    public static final String PUESTOSCONTROLLER_ACTUALIZARPUESTOEMPLEADO_PATH = PATH + "puestos";

    /**
     * The constant PUESTOSCONTROLLER_OBTENERPUESTOSACTIVOS_PATH.
     */
    public static final String PUESTOSCONTROLLER_OBTENERPUESTOSACTIVOS_PATH = PATH + "puestos";

    /**
     * The constant PUESTOSCONTROLLER_BORRARPUESTOID_PATH.
     */
    public static final String PUESTOSCONTROLLER_BORRARPUESTOID_PATH = PATH + "puestos/{id}";

    /////////////////////////////PROBABILIDADES VENTA CONTROLLER///////////////////////////////

    /**
     * The constant PROBABILIDADVENTACONTROLLER_CREARPROBABILIDADVENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_CREARPROBABILIDADVENTA_PATH = PATH + "probabilidadesVenta";

    public static final String PROBABILIDADVENTACONTROLLER_ACTIVAR_PROBABILIDAD_VENTA_PATH = PATH + "activarProbabilidadesVenta";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTA_PATH = PATH + "probabilidadesVenta";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_ACTUALIZARPROBABILIDADESVENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_ACTUALIZARPROBABILIDADESVENTA_PATH = PATH + "probabilidadesVenta";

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
    public static final String ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTO_PATH = PATH + "estadosProyecto";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLISTAACTIVOS_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLISTAACTIVOS_PATH = PATH + "estadosProyectoForActiveOrAllProjects";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_CREARESTADOPROYECTO_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_CREARESTADOPROYECTO_PATH = PATH + "estadosProyecto";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_ACTUALIZARESTADOPROYECTO_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_ACTUALIZARESTADOPROYECTO_PATH = PATH + "estadosProyecto";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH = PATH + "estadosProyecto/{idEstadoProyecto}";

    public static final String ESTADOS_PROYECTO_CONTROLLER_ACTIVAR_ESTADO_PROYECTO_PATH = PATH + "altaEstadosProyecto";

    /////////////////////////////ESTADOS OFERTA CONTROLLER///////////////////////////////

    /**
     * The constant ESTADOSOFERTACONTROLLER_CREARESTADOOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_CREARESTADOOFERTA_PATH = PATH + "estadoOferta";

    /**
     * The constant ESTADOSOFERTACONTROLLER_OBTENERTODOSESTADOSOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_OBTENERTODOSESTADOSOFERTA_PATH = PATH + "estadoOferta";

    /**
     * The constant ESTADOSOFERTACONTROLLER_ACTUALIZARESTADOOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_ACTUALIZARESTADOOFERTA_PATH = PATH + "estadoOferta";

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

    public static final String ESTADOS_OFERTA_CONTROLLER_ACTIVAR_ESTADO_OFERTA_PATH = PATH + "altaEstadoOferta";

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
    public static final String EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH = PATH + "empleado/update";

    /**
     * The constant EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH = PATH + "empleado/assignManager";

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
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSIDCIAMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSIDCIAMANAGER_PATH = PATH + "empleadosDeManager/employeeByManager";


    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH = PATH + "empleadosDeRT/RTList";

    /**
     * The constant EMPLEADOSCONTROLLER_COMPROBAREMPLEADOESMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_COMPROBAREMPLEADOESMANAGER_PATH = PATH + "empleadosDeManager/managerUser";

    /**
     * The constant EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH = PATH + "empleadosDeManager/exportarInforme";

    public static final String EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH = PATH + "empleadosDeManager";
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
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH = PATH + "domicilios/empleado/habitual";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH = PATH + "domicilios/empleado/provisional";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH = PATH + "domicilios/nuevo";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH = PATH + "domicilios/update";

    /////////////////////////////CONTACTO CONTROLLER///////////////////////////////

    /**
     * The constant CONTACTOCONTROLLER_CREARCONTACTO_PATH.
     */
    public static final String CONTACTOCONTROLLER_CREARCONTACTO_PATH = PATH + "contactos";


    /**
     * The constant CONTACTOCONTROLLER_ACTUALIZARCONTACTO_PATH.
     */
    public static final String CONTACTOCONTROLLER_ACTUALIZARCONTACTO_PATH = PATH + "contactos";

    /**
     * The constant CONTACTOCONTROLLER_OBTENERLISTACONTACTOS_PATH.
     */
    public static final String CONTACTOCONTROLLER_OBTENERLISTACONTACTOS_PATH = PATH + "contactos";

    /**
     * The constant CONTACTOCONTROLLER_OBTENERCONTACTOID_PATH.
     */
    public static final String CONTACTOCONTROLLER_OBTENERCONTACTOID_PATH = PATH + "contactos/{id}";

    /**
     * The constant CONTACTOCONTROLLER_BORRARCONTACTO_PATH.
     */
    public static final String CONTACTOCONTROLLER_BORRARCONTACTO_PATH = PATH + "contactos";

    /////////////////////////////COMPROMISOS CONTROLLER///////////////////////////////

    /**
     * The constant COMPROMISOSCONTROLLER_CREARCOMPROMISO_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_CREARCOMPROMISO_PATH = PATH + "compromiso";

    /**
     * The constant COMPROMISOSCONTROLLER_OBTENERLISTACOMPROMISOS_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_OBTENERLISTACOMPROMISOS_PATH = PATH + "compromiso";

    /**
     * The constant COMPROMISOSCONTROLLER_ACTUALIZARCOMPROMISO_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_ACTUALIZARCOMPROMISO_PATH = PATH + "compromiso";

    /**
     * The constant COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH = PATH + "compromiso/{id}";

    /**
     * The constant COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH = PATH + "compromiso/{id}";
    public static final String COMPROMISOSCONTROLLER_ACTIVAR_COMPROMISO_PATH = PATH + "activarCompromiso";
    public static final String COMPANIASCONTROLLER_ACTIVAR_COMPROMISO_PATH = PATH + "activarCompania";


    /////////////////////////////COMPANIA CONTROLLER///////////////////////////////
    public static final String API_PATH = "api";
    public static final String IACONTROLLER_PATH = API_PATH + PATH + "ia";


    /**
     * The constant COMPANIACONTROLLER_BORRARCOMPANIAID_PATH.
     */
    public static final String COMPANIASCONTROLLER_BORRARCOMPANIAID_PATH = PATH + "compania/{id}";
    /**
     * The constant COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH = PATH + "companiaAll";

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

    /////////////////////////////CLIENTES CONTROLLER///////////////////////////////

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH = PATH + "clientesLimited";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTACLIENTESPAGINACION_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTACLIENTESPAGINACION_PATH = PATH + "clientes";


    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH = PATH + "clientesByRT";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH = PATH + "clientesLimitedFromProjectsByUser";

    /**
     * The constant CLIENTESCONTROLLER_CREARCLIENTE_PATH.
     */
    public static final String CLIENTESCONTROLLER_CREARCLIENTE_PATH = PATH + "clientes";

    /**
     * The constant CLIENTESCONTROLLER_ACTUALIZARCLIENTE_PATH.
     */
    public static final String CLIENTESCONTROLLER_ACTUALIZARCLIENTE_PATH = PATH + "clientes";

    /////////////////////////////CALENDARIO CONTROLLER///////////////////////////////
    /**
     * The constant CALENDARIOCONTROLLER_OBTENERLISTACALENDARIO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERLISTACALENDARIO_PATH = PATH + "calendario";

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
     * The constant CALENDARIOCONTROLLER_ACTUALIZARCALENDARIO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARCALENDARIO_PATH = PATH + "calendario";

    /**
     * The constant CALENDARIOCONTROLLER_BORRAREVENTOSCALENDARIO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_BORRAREVENTOSCALENDARIO_PATH = PATH + "calendario";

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
     * The constant ALARMACONTROLLER_CREARALARMA_PATH.
     */
    public static final String ALARMACONTROLLER_CREARALARMA_PATH = PATH + "alarmas";

    /**
     * The constant ALARMACONTROLLER_OBTENERTODASALARMAS_PATH.
     */
    public static final String ALARMACONTROLLER_OBTENERTODASALARMAS_PATH = PATH + "alarmas";

    /**
     * The constant ALARMACONTROLLER_ACTUALIZARALARMAS_PATH.
     */
    public static final String ALARMACONTROLLER_ACTUALIZARALARMAS_PATH = PATH + "alarmas";

    /**
     * The constant ALARMACONTROLLER_OBTENERALARMAID_PATH.
     */
    public static final String ALARMACONTROLLER_OBTENERALARMAID_PATH = PATH + "alarmas/{idAlarma}";

    /**
     * The constant ALARMACONTROLLER_BORRARALARMAID_PATH.
     */
    public static final String ALARMACONTROLLER_BORRARALARMAID_PATH = PATH + "alarmas/{idAlarma}";

    /////////////////////////////TOKEN///////////////////////////////

    /**
     * The constant Clave del refresh token.
     */
    public static final String REFRESH_TOKEN = "refreshtoken";


}