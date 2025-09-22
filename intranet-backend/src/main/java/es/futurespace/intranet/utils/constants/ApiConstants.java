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
     * The constant ACTIVAR_PATH.
     */
    public static final String ACTIVAR_PATH = PATH + "activar";

    /**
     * The constant CALENDARIOCONTROLLER_PATH.
     */
    public static final String CALENDARIOCONTROLLER_PATH = PATH + "calendario";

    /**
     * The constant CALIDAD_PATH.
     */
    public static final String CALIDAD_PATH = PATH + "calidad";

    /**
     * The constant COMPANIA_PATH.
     */
    public static final String COMPANIA_PATH = PATH + "compania";

    /**
     * The constant CONSULTA_PATH.
     */
    public static final String CONSULTA_PATH = PATH + "consulta";

    /**
     * The constant COMPROMISO_PATH.
     */
    public static final String COMPROMISO_PATH = PATH + "compromiso";

    /**
     * The constant CREAR_PATH.
     */
    public static final String CREAR_PATH = PATH + "crear";

    /**
     * The constant DELETE_PATH.
     */
    public static final String DELETE_PATH = PATH + "delete";

    /**
     * The constant DESCARGAR_PATH.
     */
    public static final String DESCARGAR_PATH = PATH + "descargar";

    /**
     * The constant EDITAR_PATH.
     */
    public static final String EDITAR_PATH = PATH + "editar";
    

    /**
     * The constant EMPLEADO_PATH.
     */
    public static final String EMPLEADO_PATH = PATH + "empleado";

    /**
     * The constant EMPLEADOS.
     */
    public static final String EMPLEADOS = "Empleados";

    /**
     * The constant EMPLEADOS_PATH.
     */
    public static final String EMPLEADOS_PATH = PATH + "empleados";

    /**
     * The constant ENVIAR_EMAIL_PATH.
     */
    public static final String ENVIAR_EMAIL_PATH = PATH + "enviarEmail";

    /**
     * The constant ESTADO.
     */
    public static final String ESTADO = "Estado";

    /**
     * The constant EXPORTAR_INFORME_PATH.
     */
    public static final String EXPORTAR_INFORME_PATH = PATH + "exportarInforme";

    /**
     * The constant GET_PATH.
     */
    public static final String GET_PATH = PATH + "get";

    /**
     * The constant ID_PATH.
     */
    public static final String ID_PATH = PATH + "{id}";

    /**
     * The constant ID_ALARMA_PATH.
     */
    public static final String ID_ALARMA_PATH = PATH + "{idAlarma}";

    /**
     * The constant ID_CIA_EMPLEADO_PATH.
     */
    public static final String ID_CIA_EMPLEADO_PATH = PATH + "{idCiaEmpleado}";

    /**
     * The constant ID_ESTADO_OFERTA_PATH.
     */
    public static final String ID_ESTADO_OFERTA_PATH = PATH + "{idEstadoOferta}";

    /**
     * The constant ID_SECTOR_PATH.
     */
    public static final String ID_SECTOR_PATH = PATH + "{idSector}";

    /**
     * The constant ID_PROBABILIDADES_VENTA_PATH.
     */
    public static final String ID_PROBABILIDADES_VENTA_PATH = PATH + "{idProbabilidadesVenta}";


    /**
     * The constant ID_PROYECTO_PATH.
     */
    public static final String ID_PROYECTO_PATH = PATH + "{idProyecto}";

    /**
     * The constant ID_TIPO_CLIENTE_PATH.
     */
    public static final String ID_TIPO_CLIENTE_PATH = PATH + "{idTipoCliente}";

    /**
     * The constant ID_TIPO_PROYECTO_PATH.
     */
    public static final String ID_TIPO_PROYECTO_PATH = PATH + "{idTipoProyecto}";

    /**
     * The constant INFORMES_EMPLEADO_PATH.
     */
    public static final String INFORMES_EMPLEADO_PATH =  PATH + "informes" + EMPLEADO_PATH;

    /**
     * The constant INFORMES_PRODUCTIVIDAD_PATH.
     */
    public static final String INFORMES_PRODUCTIVIDAD_PATH = PATH + "informes-productividad";

    /**
     * The constant LISTA_PATH.
     */
    public static final String LISTA_PATH = PATH + "lista";

    /**
     * The constant NEW.
     */
    public static final String NEW = PATH + "new";

    /**
     * The constant PROYECTO_PATH.
     */
    public static final String PROYECTO_PATH = PATH + "proyecto";

    /**
     * The constant PROYECTOS.
     */
    public static final String PROYECTOS = "proyectos";

    /**
     * The constant ROLES_PATH.
     */
    public static final String ROLES_PATH = PATH + "roles";

    /**
     * The constant SAVE_PATH.
     */
    public static final String SAVE_PATH = PATH + "save";

    /**
     * The constant SOLICITUDES_PATH.
     */
    public static final String SOLICITUDES_PATH = PATH + "solicitudes";

    /**
     * The constant STATUS_PATH.
     */
    public static final String STATUS_PATH = PATH + "status";

    /**
     *The constant TARJETAS_PATH.
     */
    public static final String TARJETAS_PATH = PATH + "tarjetas";

    /**
     *The constant TARJETAS_EMPLEADOS.
     */
    public static final String TARJETAS_EMPLEADOS = TARJETAS_PATH + EMPLEADOS;

    /**
     *The constant TARJETAS_INVITADOS.
     */
    public static final String TARJETAS_INVITADOS = TARJETAS_PATH + "Invitados";

    /**
     *The constant TIPO_JORNADA_PATH.
     */
    public static final String TIPO_JORNADA_PATH = PATH + "tipoJornada";

    /**
     * The constant UPDATE_PATH.
     */
    public static final String UPDATE_PATH = PATH + "update";

    /**
     * The constant VACACIONES_MANAGER.
     */
    public static final String VACACIONES_MANAGER = "VacacionesManager";

    /**
     * The constant VALIDACION_PATH.
     */
    public static final String VALIDACION_PATH = PATH + "validacion";

    /**
     * The constant ORIGIN_VIEW_PATH.
     */
    public static final String ORIGIN_VIEW_PATH = PATH + "{originView}";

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
    public static final String COMUNICACIONCONTROLLER_INCORPORARDOCUMENTOS_PATH = COMUNICACIONCONTROLLER_DOCUMENTOS_PATH + NEW; //Probar

    /**
     * The constant COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH = COMUNICACIONCONTROLLER_DOCUMENTOS_PATH + UPDATE_PATH;

    /**
     * The constant COMUNICACIONCONTROLLER_BORRARDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_BORRARDOCUMENTOS_PATH = COMUNICACIONCONTROLLER_DOCUMENTOS_PATH + DELETE_PATH;

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH = COMUNICACIONCONTROLLER_DOCUMENTOS_PATH + GET_PATH + "Url";

    /**
     * The constant COMUNICACIONCONTROLLER_VIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_VIDEOS_PATH = PATH + "videos";

    /**
     * The constant COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH = COMUNICACIONCONTROLLER_VIDEOS_PATH + NEW;

    /**
     * The constant COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH = COMUNICACIONCONTROLLER_VIDEOS_PATH + UPDATE_PATH;

    /**
     * The constant COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH = COMUNICACIONCONTROLLER_VIDEOS_PATH + DELETE_PATH;

    /**
     * The constant COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH.
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH = COMUNICACIONCONTROLLER_VIDEOS_PATH + PATH + "tiposVideo";

    /**
     *  The constant COMUNICACIONCONTROLLER_BANNER_PATH
     */
    public static final String COMUNICACIONCONTROLLER_BANNER_PATH = PATH+"banner";
    /**
     *  The constant COMUNICACIONCONTROLLER_OBTENERMENSAJESBANNER
     */
    public static final String COMUNICACIONCONTROLLER_OBTENERMENSAJESBANNER_PATH= COMUNICACIONCONTROLLER_BANNER_PATH+PATH+"mensajesActivos";
    /**
     *  The constant COMUNICACIONCONTROLLER_TODAYBANNER_PATH
     */
    public static final String COMUNICACIONCONTROLLER_TODAYBANNER_PATH =COMUNICACIONCONTROLLER_BANNER_PATH+PATH+"todayBanner";


    /////////////////////////////FEED READER///////////////////////////////

    /**
     * The constant FEEDREADERCONTROLLER_PATH.
     */
    public static final String FEEDREADERCONTROLLER_PATH = API_PATH + PATH + "feedreader";

    /**
     * The constant FEEDREADERCONTROLLER_OBTENERPOSTSINTERNOSPATH.
     */
    public static final String FEEDREADERCONTROLLER_OBTENERPOSTSINTERNOS_PATH = GET_PATH + "InternalBlogPosts2";

    /**
     * The constant FEEDREADERCONTROLLER_OBTENERPOSTSPUBLICOS_PATH.
     */
    public static final String FEEDREADERCONTROLLER_OBTENERPOSTSPUBLICOS_PATH = GET_PATH + "PublicBlogPosts";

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
     * The constant FICHAJESCONTROLLER_OBTENERTIEMPOCONEXION_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERTIEMPOCONEXION_PATH = FICHAJESCONTROLLER_FICHAJEONLINE_PATH + PATH + "connectionTimestamp";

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
    public static final String FICHAJESCONTROLLER_EXPORTAR_PATH = FICHAJESCONTROLLER_FICHAJE_PATH + EXPORTAR_INFORME_PATH + PATH;

    /**
     * The constant FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH.
     */
    public static final String FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH = FICHAJESCONTROLLER_FICHAJE_PATH + PATH + "horasTotales";

    /**
     * The constant FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH.
     */
    public static final String FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH = FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH + EXPORTAR_INFORME_PATH;

    /////////////////////////////GESTIÓN TARJETAS CONTROLLER///////////////////////////////

    /**
     * The constant GESTIONTARJETASCONTROLLER_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_PATH = PATH + "gestionTarjetas";

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASEMPLEADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASEMPLEADOS_PATH = GESTIONTARJETASCONTROLLER_PATH + TARJETAS_EMPLEADOS; //Probar

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASRASPBERRY_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASRASPBERRY_PATH = GESTIONTARJETASCONTROLLER_PATH + "/tarjetasRaspberrys";

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH = GESTIONTARJETASCONTROLLER_PATH + TARJETAS_INVITADOS; //Probar

    /**
     * The constant GESTIONTARJETASCONTROLLER_CREARTARJETASTEMPORALES_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_CREARTARJETASTEMPORALES_PATH = TARJETAS_PATH + "TemporalesEmpleados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_CREARTARJETASINVITADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_TARJETASINVITADOS_PATH = TARJETAS_INVITADOS; //Probar

    /**
     * The constant GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASEMPLEADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASEMPLEADOS_PATH = TARJETAS_EMPLEADOS; //Probar

    /**
     * The constant GESTIONTARJETASCONTROLLER_BORRARTARJETAINVITADO_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_BORRARTARJETAINVITADO_PATH = TARJETAS_PATH + "/usuarioExterno/{idUsuario}";

    /**
     * The constant GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH = TARJETAS_PATH + EMPLEADO_PATH + ID_CIA_EMPLEADO_PATH;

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
     * The constant IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH = ia/informes/empleado
     */
    public static final String IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH = INFORMES_EMPLEADO_PATH; //Probar

    /**
     * The constant IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH.
     */
    public static final String IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH = INFORMES_EMPLEADO_PATH + EXPORTAR_INFORME_PATH; //Probar

    /////////////////////////////IMPUTACIONES ACTIVIDAD CONTROLLER///////////////////////////////


    /**
     * The constant ESTADOS_IMPUTACIONES = /estadosImputaciones
     */
    public static final String ESTADOS_IMPUTACIONES = "/estadosImputaciones";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMANAL_PATH = /ia-por-semana
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMANAL_PATH = PATH + "ia-por-semana";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVACACIONESIASEMANAL_PATH = /ia-vacaciones-por-semana
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVACACIONESIASEMANAL_PATH = PATH + "ia-vacaciones-por-semana";
    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERMISOSIASEMANAL_PATH
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERMISOSIASEMANAL_PATH = PATH + "ia-permisos-por-semana";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASRECHAZADAS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASRECHAZADAS_PATH = PATH + "ia-rechazada";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIASEMANAL_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIASEMANAL_PATH = SAVE_PATH + "-ia";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIALARGOPLAZO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIALARGOPLAZO_PATH = SAVE_PATH + "-iaLargoPlazo";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONES_PATH = /estadosImputacionesEmpleados
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONES_PATH = ESTADOS_IMPUTACIONES + EMPLEADOS; //Probar

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESMANAGER_PATH = /estadosImputacionesManager
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESMANAGER_PATH = ESTADOS_IMPUTACIONES + "Manager"; //Probar

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESRT_PATH = /estadosImputacionesRt
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESRT_PATH = ESTADOS_IMPUTACIONES + "Rt"; //Probar

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERINFORMESPRODUCTIVIDAD_PATH = /informes-productividad
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERINFORMESPRODUCTIVIDAD_PATH = INFORMES_PRODUCTIVIDAD_PATH; //Probar



    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARINFORMESPRODUCTIVIDAD_PATH = /informes-productividad-exportar
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARINFORMESPRODUCTIVIDAD_PATH = INFORMES_PRODUCTIVIDAD_PATH + "-exportar"; //Probar

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARCONSULTAESTADO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARCONSULTAESTADO_PATH = CONSULTA_PATH + "-estado-exportar";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH = PATH + "consultas";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESEMPLEADOS_PATH = "consultas/ + originView"
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESEMPLEADOS_PATH = IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH + ORIGIN_VIEW_PATH;

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARIMPUTACIONESEMPLEADOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARIMPUTACIONESEMPLEADOS_PATH = IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH + ORIGIN_VIEW_PATH + EXPORTAR_INFORME_PATH;

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARESTADOVALIDACIONES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARESTADOVALIDACIONES_PATH = IMPUTACIONESACTIVIDADCONTROLLER_CONSULTAS_PATH + PATH + "estadoValidaciones" + EXPORTAR_INFORME_PATH;

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOIAS_PATH = /getEstados
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOIAS_PATH = GET_PATH + "Estados";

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
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONESMANAGERS_PATH = STATUS_PATH + "/validationsManagers";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSMANAGERS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSMANAGERS_PATH = PATH + "periodos/managers";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONRT_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONRT_PATH = STATUS_PATH + "/validationsRT";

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
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVALIDACIONIMPUTACIONES_PATH = VALIDACION_PATH + "DeImputaciones";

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
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENEREMPLEADOSSINIMPUTACION_PATH = EMPLEADOS_PATH + "SinImputacion";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_ENVIARRECORDATORIO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_ENVIARRECORDATORIO_PATH = ENVIAR_EMAIL_PATH + "Recordatorio";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILRECHAZO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILRECHAZO_PATH = ENVIAR_EMAIL_PATH + "AvisoRechazo";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILMANAGERAVISOIARECHAZADAMODIFICADA_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILMANAGERAVISOIARECHAZADAMODIFICADA_PATH = ENVIAR_EMAIL_PATH + "AvisoIARechazadaEditada";

    /////////////////////////////OFERTAS CONTROLLER///////////////////////////////

    /**
     * The constant OFERTA.
     */
    public static final String OFERTA = "Oferta";

    /**
     * The constant OFERTASCONTROLLER_PATH.
     */
    public static final String OFERTASCONTROLLER_PATH = API_PATH + PATH + "ofertas";

    /**
     * The constant OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERTODASOFERTASPROYECTO_PATH = PATH + "ofertaProyecto" + ID_PROYECTO_PATH;

    /**
     * The constant OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH = GET_PATH + "IdsProyectosWithOfertas";

    /**
     * The constant OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH = GET_PATH + "OfertasByIdProyecto" + ID_PROYECTO_PATH;

    /**
     * The constant OFERTASCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String OFERTASCONTROLLER_ACTUALIZARFECHABAJA_PATH = "/baja" + OFERTA; //Probar

    /**
     * The constant OFERTASCONTROLLER_CREAR_PATH.
     */
    public static final String OFERTASCONTROLLER_CREAR_PATH = CREAR_PATH + OFERTA; //Probar

    /**
     * The constant OFERTASCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String OFERTASCONTROLLER_ACTUALIZAR_PATH = EDITAR_PATH + OFERTA; //Probar

    /**
     * The constant OFERTASCONTROLLER_OBTENERVACIAS_PATH.
     */
    public static final String OFERTASCONTROLLER_OBTENERVACIAS_PATH = GET_PATH + OFERTA +"Vacia";

    /**
     * The constant OFERTASCONTROLLER_ACTIVAR_PATH.
     */
    public static final String OFERTASCONTROLLER_ACTIVAR_PATH = ACTIVAR_PATH + OFERTA;

    /**
     * The constant OFERTASCONTROLLER_DESCARGAR_PATH.
     */
    public static final String OFERTASCONTROLLER_DESCARGAR_PATH = DESCARGAR_PATH + OFERTA;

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

    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAFROMEMPLEADO_PATH = PATH + "mostrarCuentaBancariaFromEmpleado";

    /**
     * The constant SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH.
     */
    public static final String SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH = PATH + "actualizarCuentaBancariaEmpleado";

    /////////////////////////////SOLICITUDES CONTROLLER///////////////////////////////

    /**
     * The constant SOLICITUDESCONTROLLER_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_PATH = API_PATH + SOLICITUDES_PATH + "/sobreesfuerzo";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH = VALIDACION_PATH;

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERVALIDADAS_PATH
     */
    public  static  final String SOLICITUDESCONTROLLER_OBTENERVALIDADAS_PATH = "/estadoValidadas";
    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH = CONSULTA_PATH + ORIGIN_VIEW_PATH;

    /**
     * The constant SOLICITUDESCONTROLLER_ACTUALIZARVALIDACION_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_ACTUALIZARVALIDACION_PATH = VALIDACION_PATH;

    /**
     * The constant SOLICITUDESCONTROLLER_CREAR_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_CREAR_PATH = SAVE_PATH;
    /////////////////////////////PERMISOS CONTROLLER///////////////////////////////
    /**
     * The constant PERMISOSCONTROLLER_PATH
     */
    public static final String PERMISOSCONTROLLER_PATH = PATH + "permiso";

    /**
     * The constant PERMISOSCONTROLLER_BORRARPERMISOID_PATH
     */
    public static final String PERMISOSCONTROLLER_BAJAPERMISOID_PATH = PERMISOSCONTROLLER_PATH + "/darBajaPermission/{id}";

    public static final String PERMISOSCONTROLLER_BORRARPERMISOID_PATH = PERMISOSCONTROLLER_PATH + DELETE_PATH + "Permission/{id}";

    /**
     * The constant PERMISOSCONTROLLER_NOMBRE_PATH
     */
    public static final String PERMISOSCONTROLLER_SOLICITUDES_PATH = PERMISOSCONTROLLER_PATH + SOLICITUDES_PATH;
    /**
     * The constant PERMISOSCONTROLLER_ACTIVAR_PERMISO_PATH
     */
    public static final String PERMISOSCONTROLLER_ACTIVAR_PERMISO_PATH = PERMISOSCONTROLLER_PATH + ACTIVAR_PATH + ID_PATH;

    public static final String PERMISOSCONTROLLER_OBTENERVALIDACIONPERMISOS_PATH = PERMISOSCONTROLLER_PATH + VALIDACION_PATH + "Permisos"; //Probar
    public static final String PERMISOSCONTROLLER_UPDATEESTADOPERMISORRHH_PATH = PERMISOSCONTROLLER_PATH + UPDATE_PATH + ESTADO + "RRHH";
    public static final String PERMISOSCONTROLLER_UPDATEESTADOPERMISOMANAGER_PATH = PERMISOSCONTROLLER_PATH + UPDATE_PATH + ESTADO + "Manager";

    public static final String PERMISOSCONTROLLER_SOLICITUDESCONSULTA_PATH = PERMISOSCONTROLLER_PATH + SOLICITUDES_PATH + "Consulta";

    public static final String PERMISOSCONTROLLER_SOLICITUDCANCELADA_PATH = PERMISOSCONTROLLER_PATH + "/cancelarSolicitud";

    public static final String PERMISOSCONTROLLER_SOLICITUDFILTRO = PERMISOSCONTROLLER_PATH + SOLICITUDES_PATH + "ConsultaFiltro";
    public static final String PERMISOSCONTROALLER_SOLICITUDES_CALENDARIO = PERMISOSCONTROLLER_PATH + SOLICITUDES_PATH + "Calendario";
    public static final String PERMISOSCONTROLLER_SUBIDAJUSTIFICANTE = PERMISOSCONTROLLER_PATH + "/subirJustificante";
    public static final String PERMISOSCONTROLLER_DESCARGAJUSTIFICANTE = PERMISOSCONTROLLER_PATH + "/descargaJustificante";




    public static final String PERMISOSCONTROLLER_EXPORTAR_PERMISOS = PERMISOSCONTROLLER_PATH + "/exportarPermisos";





    /////////////////////////////VACACIONES CONTROLLER///////////////////////////////

    /**
     * The constant FIND_OVERLAPS_PATH.
     */
    public static final String FIND_OVERLAPS_PATH = PATH + "findOverlaps";

    /**
     * The constant VACACIONESCONTROLLER_PATH.
     */
    public static final String VACACIONESCONTROLLER_PATH = API_PATH + PATH + "vacaciones";

    /**
     * The constant VACACIONESCONTROLLER_OBTERNERCALENDARIO_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCALENDARIO_PATH = CALENDARIOCONTROLLER_PATH;

    /**
     * The constant VACACIONESCONTROLLER_OBTERNERSOLICITUDES_PATH = /solicitud
     */
    public static final String VACACIONESCONTROLLER_SOLICITUD_PATH = PATH + "solicitud";
    /**
     * The constant VACACIONESCONTROLLER_OBTERNERSOLICITUDES_ESTADOS_PATH = /solicitudes
     */
    public static final String VACACIONESCONTROLLER_SOLICITUDES_PATH = SOLICITUDES_PATH;

    /**
     * The constant VACACIONESCONTROLLER_CANCELARSOLICITUD_PATH = /solicitud/{idSolicitudVacaciones}
     */
    public static final String VACACIONESCONTROLLER_CANCELARSOLICITUD_PATH = VACACIONESCONTROLLER_SOLICITUD_PATH + "/{idSolicitudVacaciones}"; //Probar

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACION_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACION_PATH = VALIDACION_PATH + "Vacaciones";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONESTEAMWORK_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLICITUDESTEAMWORK_PATH = SOLICITUDES_PATH + "TeamWork";
    /**
     * The constant VACACIONESCONTROLLER_OBTENERSOLAPES_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLAPES_PATH = FIND_OVERLAPS_PATH;
    /**
     * The constant VACACIONESCONTROLLER_OBTENERSOLAPESPROYECTOS_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLAPESPROYECTOS_PATH = FIND_OVERLAPS_PATH + "Proyectos";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONPLMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACIONPLMANAGER_PATH = VALIDACION_PATH + "VacacionesPLManager"; //Probar

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONRRHH_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACIONRRHH_PATH = VALIDACION_PATH + "VacacionesRRHH"; //Probar

    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERVALIDACIONMANAGER_PATH = VALIDACION_PATH + VACACIONES_MANAGER; //Probar
    /**
     * The constant VACACIONESCONTROLLER_OBTENERVALIDACIONMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERSOLICITUDESVACACIONESMANAGER_PATH = SOLICITUDES_PATH + VACACIONES_MANAGER;
    /**
     * The constant VACACIONESCONTROLLER_ACTUALIZARAVALIDACIONPL_PAT.
     */
    public static final String VACACIONESCONTROLLER_ACTUALIZARAVALIDACIONPL_PATH = VALIDACION_PATH + "VacacionesPL"; //Probar

    /**
     * The constant VACACIONESCONTROLLER_ACTUALIZARVALIDACIONMANAGER_PATH.
     */
    public static final String VACACIONESCONTROLLER_ACTUALIZARVALIDACIONMANAGER_PATH = VALIDACION_PATH + VACACIONES_MANAGER;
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
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTA_PATH = CONSULTA_PATH + ORIGIN_VIEW_PATH;

    public static final String VACACIONESCONTROLLER_OBTENERCONSULTA_VACACIONES_RESTANTES_PATH = CONSULTA_PATH + "VacacionesRestantes" + ORIGIN_VIEW_PATH; //Probar

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_VACACIONES_VALIDADAS_EMPLEADO = PATH + "vacacionesEmpleadoValidadas";

    /**
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH = CONSULTA_PATH + "DiasVacacionesPasadas";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH = VACACIONESCONTROLLER_OBTENERCONSULTA_PATH + EXPORTAR_INFORME_PATH;

    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTA_VACACIONES_RESTANTES_PATH = VACACIONESCONTROLLER_OBTENERCONSULTA_VACACIONES_RESTANTES_PATH + EXPORTAR_INFORME_PATH;

    public static final String VACACIONESCONTROLLER_EMPLEADO_IDCIA_PATH = PATH + "empleadoIdCia";

    /**
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH = VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH + EXPORTAR_INFORME_PATH;

    /////////////////////////////RENTABILIDAD CONTROLLER///////////////////////////////

    /**
     * The constant RENTABILIDADCONTROLLER_GENERAL_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_GENERAL_PATH = PATH + "rentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + ID_PROYECTO_PATH;

    /**
     * The constant VALOR_OFERTA_PATH.
     */
    public static final String VALOR_OFERTA_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + "/proyectos/valorOferta" + ID_PROYECTO_PATH;

    public static final String RENTABILIDADCONTROLLER_PLAN_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "plann" + ID_PROYECTO_PATH;
    public static final String RENTABILIDADCONTROLLER_PLANNING_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "planning" + ID_PROYECTO_PATH;



    /**
     * The constant RENTABILIDADCONTROLLER_OBTENER_PATH = /rentabilidad/proyectos/{originView}
     */
    public static final String RENTABILIDADCONTROLLER_OBTENER_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + PROYECTOS + ORIGIN_VIEW_PATH;

    /**
        * The constant getRentProjectRtRc = /rentabilidad/gestionProyectos
     * */
    public static final String RENTABILIDADCONTROLLER_OBTENERPROYECTOSRENTABILIDAD = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "gestionProyectos";

    /**
     * The constant RENTABILIDADCONTROLLER_EERPROYECTOSADMIN_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOS_PATH = RENTABILIDADCONTROLLER_OBTENER_PATH + EXPORTAR_INFORME_PATH;

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + PROYECTOS + CALIDAD_PATH + EXPORTAR_INFORME_PATH;

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH = RENTABILIDADCONTROLLER_PATH + PATH + "ejecucionesProyecto";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCOSTEHORA_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCOSTEHORA_PATH = PATH + "costehora" + ID_PROYECTO_PATH + PATH + "{idPuesto}";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH =  /rentabilidad/distribucion
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + PATH + "distribucion";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH = /rentabilidad/distribucion/exportarInforme
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH = RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH + EXPORTAR_INFORME_PATH;

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH = /rentabilidad/calidad
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH = RENTABILIDADCONTROLLER_GENERAL_PATH + CALIDAD_PATH;

    /////////////////////////////PEDIDO CONTROLLER///////////////////////////////

    /**
     * The constant PEDIDO.
     */
    public static final String PEDIDO = "Pedido";

    /**
     * The constant PEDIDOCONTROLLER_PATH.
     */
    public static final String PEDIDOCONTROLLER_PATH = API_PATH + "/pedido";

    /**
     * The constant PEDIDOCONTROLLER_OBTENERID_PATH.
     */
    public static final String PEDIDOCONTROLLER_OBTENERID_PATH = GET_PATH + "/{idPedido}";

    /**
     * The constant PEDIDOCONTROLLER_OBTENERTODOS_PATH.
     */
    public static final String PEDIDOCONTROLLER_OBTENERTODOS_PATH = GET_PATH + "All";

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTUALIZARFECHABAJA_PATH = PATH + "baja" + PEDIDO;

    /**
     * The constant PEDIDOCONTROLLER_CREAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_CREAR_PATH = CREAR_PATH + PEDIDO;

    /**
     * The constant PEDIDOCONTROLLER_EXPORTAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_EXPORTAR_PATH = DESCARGAR_PATH + PEDIDO;

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTUALIZAR_PATH = EDITAR_PATH + PEDIDO;

    /**
     * The constant PEDIDOCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String PEDIDOCONTROLLER_ACTIVAR_PATH = ACTIVAR_PATH + PEDIDO;

    /**
     * The constant PEDIDOCONTROLLER_OBTENERVACIO_PATH.
     */
    public static final String PEDIDOCONTROLLER_OBTENERVACIO_PATH = GET_PATH + PEDIDO + "Vacio";
    /////////////////////////////PROYECTOS CONTROLLER///////////////////////////////
    /**
     * The constant PROYECTOCONTROLLER_OBTENER_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENER_PATH = PROYECTO_PATH + ID_PROYECTO_PATH; //Probar

    /**
     * The constant PROYECTOEQUIPOCONTROLLER_OBTENER_PATH.
     */
    public static final String PROYECTOEQUIPOCONTROLLER_OBTENER_PATH = PROYECTO_PATH + "Equipo" + ID_PROYECTO_PATH; //Probar

    /**
     * The constant PROYECTOCONTROLLER_OBTENERDATOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERDATOS_PATH = PROYECTO_PATH + "/infoIA" + ID_PROYECTO_PATH;

    /**
     * The constant PROYECTOCONTROLLER_ACTUALIZAR_PATH.
     */
    public static final String PROYECTOCONTROLLER_ACTUALIZAR_PATH = PROYECTO_PATH + ID_PROYECTO_PATH;

    /**
     * The constant PROYECTOCONTROLLER_ACTUALIZARVARIOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_ACTUALIZARVARIOS_PATH = PROYECTO_PATH + UPDATE_PATH + PROYECTOS;

    /**
     * The constant PROYECTOCONTROLLER_COMPROBARIMPUTACIONES_PATH.
     */
    public static final String PROYECTOCONTROLLER_COMPROBARIMPUTACIONES_PATH = "/comprobarImputacionesProyecto/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_COMPROBARMESESPLANNING_PATH.
     */
    public static final String PROYECTOCONTROLLER_COMPROBARMESESPLANNING_PATH = "/comprobarMesesPlanning/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH.
     */
    public static final String PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH = PROYECTO_PATH + "/create-and-migrate";

    /**
     * The constant PROYECTOCONTROLLER_CREARPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_CREARPROYECTOS_PATH = PROYECTO_PATH + "/creaproyectos";

    /**
     * The constant PROYECTOCONTROLLER_BORRAREMPLEADO_PATH
     */
    public static final String PROYECTOCONTROLLER_BORRAREMPLEADO_PATH = PROYECTO_PATH + "/deleteEmployeeOfWorkteam/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_BORRAR_PROYECTO_BOTONES_VOLVER_CANCELAR
     */
    public static final String PROYECTOCONTROLLER_BORRAR_PROYECTO_BOTONES_VOLVER_CANCELAR_PATH = PROYECTO_PATH + "/deleteProyectoVolverCancelar/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_EDITARREMPLEADO_PATH
     */
    public static final String PROYECTOCONTROLLER_EDITAREMPLEADO_PATH = PROYECTO_PATH + "/editEmployeeOfWorkteam/{idProyecto}";

    /**
     * The constant PROYECTOCONTROLLER_CANCELEMPLEADO_PATH
     */
    public static final String PROYECTOCONTROLLER_CANCELEMPLEADO_PATH = PROYECTO_PATH + "/cancelWorkteam";

    /**
     * The constant PROYECTOCONTROLLER_ADDVALIDADOR_PATH
     */
    public static final String PROYECTOCONTROLLER_ADDVALIDADOR_PATH = PROYECTO_PATH + "/addValidator";

    /**
     * The constant PROYECTOCONTROLLER_DELETEVALIDATOR_PATH
     */
    public static final String PROYECTOCONTROLLER_DELETEVALIDATOR_PATH = PROYECTO_PATH + "/deleteValidator";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH = PATH + "gestionProyectos" + GET_PATH + "ProyectosPageable";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERPROYECTOSPADRE_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERPROYECTOSPADRE_PATH = PROYECTO_PATH + "/parentProjectsLimitedFromProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH = PROYECTO_PATH + GET_PATH + "AllActiveProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_EXPORTAREQUIPOTRABAJO_PATH = PROYECTO_PATH + "/exportarEquipoTrabajo";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERSELECTORPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERSELECTORPROYECTOS_PATH = PROYECTO_PATH + GET_PATH + "SelectorProjects";
    /**
     * The constant PROYECTOCONTROLLER_OBTENERVALIDADORES_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERVALIDADORES_PATH = PROYECTO_PATH + "/validadores";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERPROYECTOSHIJO_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERPROYECTOSHIJO_PATH = PROYECTO_PATH + "/hijos" + ID_PROYECTO_PATH;

    /**
     * The constant PROYECTOCONTROLLER_EXPORTARPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_EXPORTARPROYECTOS_PATH = PATH + "gestionProyectos/exportProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSBRT_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSBRT_PATH = PROYECTO_PATH + GET_PATH + "ProjectsIdsByRT";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSUE_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSUE_PATH = PROYECTO_PATH + GET_PATH + "AllProjectsByIdsUE";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRT_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRT_PATH = PROYECTO_PATH + GET_PATH + "AllProjectsByIdRT";
    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRC_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRC_PATH = PROYECTO_PATH + GET_PATH + "AllProjectsByIdRC";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSVALIDADOR_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSVALIDADOR_PATH = PROYECTO_PATH + GET_PATH + "AllProjectsByIdValidador";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSMANAGER_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSMANAGER_PATH = PROYECTO_PATH + GET_PATH + "AllProjectsByIdManager";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERTODOSEMPLEADOSPROYECTO_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERIDTODOSEMPLEADOSPROYECTO_PATH = PROYECTOS + GET_PATH + "AllEmployeesIdsByProjects";

    public static final String PROYECTOCONTROLLER_OBTENERNUMDAYS_EQUIPOTRABAJO_PATH = PROYECTO_PATH + GET_PATH +"DaysTeamWork";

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
    public static final String VALORESCONTROLLER_OBTENERVALORESID_PATH = VALORESCONTROLLER_PATH + "/{idValores}";

    /////////////////////////////UNIDADES EJECUCION CONTROLLER///////////////////////////////

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_CREARUNIDAD_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_PATH = PATH + "unidadesEjecucion";

    public static final String UNIDADESEJECUCIONCONTROLLER_EMPLEADOS_LISTAUNIDADES_PATH = LISTA_PATH + UNIDADESEJECUCIONCONTROLLER_PATH + EMPLEADOS;

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH = LISTA_PATH + UNIDADESEJECUCIONCONTROLLER_PATH;

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERPAGINAUNIDADES_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERPAGINAUNIDADES_PATH = UNIDADESEJECUCIONCONTROLLER_PATH + "/paginado";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH = UNIDADESEJECUCIONCONTROLLER_PATH + ID_PATH;

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_ALTA_COMPROMISO_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_ALTA_COMPROMISO_PATH = UNIDADESEJECUCIONCONTROLLER_PATH + "Activar";

    /////////////////////////////LINEAS EJECUCION CONTROLLER///////////////////////////////

    public static final String LINEASNEGOCIOCONTROLLER_PATH = PATH + "lineasNegocio";

    public static final String LINEASNEGOCIOCONTROLLER_GETLINEASNEGOCIO_PATH = LINEASNEGOCIOCONTROLLER_PATH + GET_PATH + "LineasNegocio";

    public static final String LINEASNEGOCIOCONTROLLER_GETALLLINEASNEGOCIO_PATH = LINEASNEGOCIOCONTROLLER_PATH + GET_PATH + "AllLineasNegocio";

    public static final String LINEASNEGOCIOCONTROLLER_DELETE_PATH = LINEASNEGOCIOCONTROLLER_PATH + DELETE_PATH;

    public static final String LINEASNEGOCIOCONTROLLER_ACTIVATE_PATH = LINEASNEGOCIOCONTROLLER_PATH + "/activate";

    public static final String LINEASNEGOCIOCONTROLLER_CREATE_PATH = LINEASNEGOCIOCONTROLLER_PATH + SAVE_PATH; //Probar

    public static final String LINEASNEGOCIOCONTROLLER_UPDATE_PATH = LINEASNEGOCIOCONTROLLER_PATH + UPDATE_PATH;

/////////////////////////////UBICACIONES CONTROLLER///////////////////////////////

    /**
     * The constant UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH.
     */
    public static final String UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH = PATH + "ubicaciones";

    /**
     * The constant UBICACIONESCONTROLLER_OBTENERPAISYPROVINCIA_PATH.
     */
    public static final String UBICACIONESCONTROLLER_OBTENERPAISYPROVINCIA_PATH = PATH + "getPaisAndProvincia";
    /////////////////////////////TIPOS PROYECTO CONTROLLER///////////////////////////////
    /**
     * The constant TIPOSPROYECTOCONTROLLER_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_PATH = PATH + "tiposProyecto";

    /**
     * The constant TIPOSPROYECTOCONTROLLER_OBTENERPROYECTOID_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_OBTENERPROYECTOID_PATH = TIPOSPROYECTOCONTROLLER_PATH + ID_TIPO_PROYECTO_PATH;

    /**
     * The constant TIPOSPROYECTOCONTROLLER_BORRARPROYECTOID_PATH.
     */
    public static final String TIPOSPROYECTOCONTROLLER_BORRARPROYECTOID_PATH = TIPOSPROYECTOCONTROLLER_PATH + ID_TIPO_PROYECTO_PATH;

    /**
     * The constant TIPOSPROYECTO_ACTIVAR_PATH.
     */
    public static final String TIPOSPROYECTO_ACTIVAR_PATH = ACTIVAR_PATH + "TiposProyecto";

    /////////////////////////////TIPOS ACTIVIDAD CONTROLLER///////////////////////////////

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_PATH = PATH + "tipoActividad";
    /**
     * The constant TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADPROYECTO0CONTROLLER_PATH = TIPOSACTIVIDADCONTROLLER_PATH + "Proyecto0";
    /**
     * The constant TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADPROYECTOCONTROLLER_PATH = TIPOSACTIVIDADCONTROLLER_PATH + "Proyecto";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH.
     */
    public static final String TIPOSACTIVIDADPROYECTOESTADOCONTROLLER_PATH = TIPOSACTIVIDADCONTROLLER_PATH + "ProyectoEstado";

    /**
     * The constant TIPOSACTIVIDAD_ACTIVAR_PATH.
     */
    public static final String TIPOSACTIVIDAD_ACTIVAR_PATH = ACTIVAR_PATH + "TipoActividad";

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH = TIPOSACTIVIDADCONTROLLER_PATH + "/{idTipoActividad}"; //Probar

    /**
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIA_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIA_PATH = TIPOSACTIVIDADCONTROLLER_PATH + "IA";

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
    public static final String TIPOSDESARROLLOCONTROLLER_ACTIVAR_PATH = ACTIVAR_PATH + "TipoDesarrollo";

    /**
     * The constant TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH = TIPODESARROLLOCONTROLLER_PATH + "/{idTipoDesarrollo}";

    /////////////////////////////TIPO CALCULO RENTABILIDAD CONTROLLER///////////////////////////////

    /**
     * The constant TIPORENTABILIDAD.
     */
    public static final String TIPORENTABILIDAD = PATH + "tipoRentabilidad";

    /**
     * The constant TIPORENTABILIDADCONTROLLER_PATH.
     */
    public static final String TIPORENTABILIDADCONTROLLER_PATH = TIPORENTABILIDAD + ID_PROYECTO_PATH;


    /**
     * The constant TIPORENTABILIDADCONTROLLER_PLANNING_PATH.
     */
    public static final String TIPORENTABILIDADCONTROLLER_PLANNING_PATH = TIPORENTABILIDAD + "/planning" + ID_PROYECTO_PATH;







    /////////////////////////////TIPO CLIENTE CONTROLLER///////////////////////////////
    /**
     * The constant TIPOCLIENTECONTROLLER_CREARTIPOCLIENTE_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_PATH = PATH + "tiposCliente";

    /**
     * The constant TIPOSCLIENTECONTROLLER_ACTIVAR_PATH.
     */
    public static final String TIPOSCLIENTECONTROLLER_ACTIVAR_PATH = ACTIVAR_PATH + "TipoCliente";

    /**
     * The constant TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTEID_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTEID_PATH = TIPOCLIENTECONTROLLER_PATH + ID_TIPO_CLIENTE_PATH; //Probar

    /**
     * The constant TIPOCLIENTECONTROLLER_BORRARTIPOCLIENTEID_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_BORRARTIPOCLIENTEID_PATH = TIPOCLIENTECONTROLLER_PATH + ID_TIPO_CLIENTE_PATH; //Probar

    /////////////////////////////SECTORES CONTROLLER///////////////////////////////

    /**
     * The constant SECTORESCONTROLLER_PATH.
     */
    public static final String SECTORESCONTROLLER_PATH = PATH + "sectores";

    public static final String SECTORESCONTROLLER_ACTIVAR_SECTORES_PATH = ACTIVAR_PATH + "Sectores";

    /**
     * The constant SECTORESCONTROLLER_OBTENERSECTORID_PATH.
     */
    public static final String SECTORESCONTROLLER_OBTENERSECTORID_PATH = SECTORESCONTROLLER_PATH + ID_SECTOR_PATH;

    /**
     * The constant SECTORESCONTROLLER_BORRARSECTORID_PATH.
     */
    public static final String SECTORESCONTROLLER_BORRARSECTORID_PATH = SECTORESCONTROLLER_PATH + ID_SECTOR_PATH;

    /////////////////////////////ROLES CONTROLLER///////////////////////////////

    /**
     * The constant ROLESCONTROLLER_OBTENERLISTARESPONSABLES_PATH.
     */
    public static final String ROLESCONTROLLER_OBTENERLISTARESPONSABLES_PATH = PATH + "compruebaSiResponsable";

    /**
     * The constant ROLESCONTROLLER_OBTENERLISTAEMPLEADOSSINROL_PATH.
     */
    public static final String ROLESCONTROLLER_OBTENERLISTAEMPLEADOSSINROL_PATH = ROLES_PATH + "EmpleadosWithoutIdRol";

    /**
     * The constant ROLESCONTROLLER_ASIGNARROLEMPLEADOS_PATH.
     */
    public static final String ROLESCONTROLLER_ASIGNARROLEMPLEADOS_PATH = ROLES_PATH + "/assignRoleToEmployees/{idRol}";

    /**
     * The constant ROLESCONTROLLER_ASIGNARROLESEMPLEADO_PATH.
     */
    public static final String ROLESCONTROLLER_ASIGNARROLESEMPLEADO_PATH = ROLES_PATH + "/assignRolesToEmployee" + ID_CIA_EMPLEADO_PATH;

    /**
     * The constant ROLESCONTROLLER_BORRARROLESEMPLEADO_PATH.
     */
    public static final String ROLESCONTROLLER_BORRARROLESEMPLEADO_PATH = ROLES_PATH + DELETE_PATH + "RolesFromEmployee" + ID_CIA_EMPLEADO_PATH;

    /////////////////////////////PUESTOS CONTROLLER///////////////////////////////

    /**
     * The constant PUESTOSCONTROLLER_PATH.
     */
    public static final String PUESTOSCONTROLLER_PATH = PATH + "puestos";

    /**
     * The constant PUESTOSCONTROLLER_ACTIVAR_PUESTO_PATH.
     */
    public static final String PUESTOSCONTROLLER_ACTIVAR_PUESTO_PATH = ACTIVAR_PATH + "Puestos";

    /**
     * The constant PUESTOSCONTROLLER_BORRARPUESTOID_PATH.
     */
    public static final String PUESTOSCONTROLLER_BORRARPUESTOID_PATH = PUESTOSCONTROLLER_PATH + ID_PATH;

    /////////////////////////////PROBABILIDADES VENTA CONTROLLER///////////////////////////////

    /**
     * The constant PROBABILIDADVENTACONTROLLER_CREARPROBABILIDADVENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_PATH = PATH + "probabilidadesVenta";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_ACTIVAR_PROBABILIDAD_VENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_ACTIVAR_PROBABILIDAD_VENTA_PATH = ACTIVAR_PATH + "ProbabilidadesVenta";

    /**
     * The constant PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTAID_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTAID_PATH = PROBABILIDADVENTACONTROLLER_PATH + ID_PROBABILIDADES_VENTA_PATH;

    /**
     * The constant PROBABILIDADVENTACONTROLLER_BORRARPROBABILIDADESVENTAID_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_BORRARPROBABILIDADESVENTAID_PATH = PROBABILIDADVENTACONTROLLER_PATH + ID_PROBABILIDADES_VENTA_PATH;

    /////////////////////////////ESTADOS PROYECTO CONTROLLER///////////////////////////////

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTO_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_PATH = PATH + "estadosProyecto";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLIST_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLERLIST_PATH = ESTADOSPROYECTOCONTROLLER_PATH + "List";
    /**
     * The constant ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLISTAACTIVOS_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLISTAACTIVOS_PATH = ESTADOSPROYECTOCONTROLLER_PATH + "ForActiveOrAllProjects";

    /**
     * The constant ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH.
     */
    public static final String ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH = ESTADOSPROYECTOCONTROLLER_PATH + "/{idEstadoProyecto}";

    /**
     * The constant VALORESCONTROLLER_BORRARVALOR_PATH.
     */
    public static final String VALORESCONTROLLER_BORRARVALOR_PATH = VALORESCONTROLLER_PATH + "/{idValor}";

    /**
     * The constant VALORESCONTROLLER_ACTIVARVALOR_PATH.
     */
    public static final String VALORESCONTROLLER_ACTIVARVALOR_PATH = "/activarValores";

    /**
     * The constant ESTADOS_PROYECTO_CONTROLLER_ACTIVAR_ESTADO_PROYECTO_PATH.
     */
    public static final String ESTADOS_PROYECTO_CONTROLLER_ACTIVAR_ESTADO_PROYECTO_PATH = ACTIVAR_PATH + "EstadosProyecto";

    /////////////////////////////ESTADOS OFERTA CONTROLLER///////////////////////////////

    /**
     * The constant ESTADOSOFERTACONTROLLER_CREARESTADOOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_PATH = "/estado" + OFERTA;

    public static final String ESTADOSOFERTAALTACONTROLLER_PATH = ESTADOSOFERTACONTROLLER_PATH + "Alta";

    /**
     * The constant ESTADOSOFERTACONTROLLER_OBTENERESTADOOFERTAID_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_OBTENERESTADOOFERTAID_PATH = ESTADOSOFERTACONTROLLER_PATH + ID_ESTADO_OFERTA_PATH;

    /**
     * The constant ESTADOSOFERTACONTROLLER_OBTENERNOMBREESTADOOFERTA_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_OBTENERNOMBREESTADOOFERTA_PATH = ESTADOSOFERTACONTROLLER_PATH + "/nombre";

    /**
     * The constant ESTADOSOFERTACONTROLLER_ACTUALIZARFECHABAJAESTADOOFERTAID_PATH.
     */
    public static final String ESTADOSOFERTACONTROLLER_ACTUALIZARFECHABAJAESTADOOFERTAID_PATH = ESTADOSOFERTACONTROLLER_PATH + "/baja" + ID_ESTADO_OFERTA_PATH;

    /**
     * The constant ESTADOS_OFERTA_CONTROLLER_ACTIVAR_ESTADO_OFERTA_PATH.
     */
    public static final String ESTADOS_OFERTA_CONTROLLER_ACTIVAR_ESTADO_OFERTA_PATH = ACTIVAR_PATH + ESTADO + OFERTA;

    /////////////////////////////EMPLEADOS CONTROLLER///////////////////////////////

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERCONECTADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERCONECTADO_PATH = EMPLEADOS_PATH + "/loggedIn";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENEREMPLEADOIDCIA_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENEREMPLEADOIDCIA_PATH = EMPLEADOS_PATH + "/idCia";

    /**
     * The constant EMPLEADOSCONTROLLER_INCORPORAREMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_INCORPORAREMPLEADO_PATH = EMPLEADOS_PATH + NEW;

    /**
     * The constant EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH = EMPLEADO_PATH + UPDATE_PATH;

    /**
     * The constant EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH = EMPLEADO_PATH + PATH + "assignManager";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSMISMOPUESTO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSMISMOPUESTO_PATH = EMPLEADOS_PATH + "/puesto";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSPUESTOTAMSDM_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSPUESTOTAMSDM_PATH = EMPLEADOS_PATH + "/puestoTamSdm";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSROL_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSROL_PATH = EMPLEADOS_PATH + "/rol";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAMANAGERS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAMANAGERS_PATH = EMPLEADOS_PATH + "/managers";

    /**
     * The constant EMPLEADOSCONTROLLER_GUARDARNUMEROEMPLEADOSMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_GUARDARNUMEROEMPLEADOSMANAGER_PATH = EMPLEADOS_PATH + "/countEmpleadosAssigned2Manager";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH = EMPLEADOS_PATH + "DeRT/RTList";

    /**
     * The constant EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH = EMPLEADOS_PATH + "DeManager";

    /**
     * The constant EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH = EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH + EXPORTAR_INFORME_PATH;

    /**
     * The constant EMPLEADOSCONTROLLER_BAJAEMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_BAJAEMPLEADO_PATH = EMPLEADOS_PATH + "DeManager/bajaEmpleado/{id}";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTART_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTART_PATH = EMPLEADOS_PATH + GET_PATH + "Rts";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH = EMPLEADOS_PATH + GET_PATH +"Rcs";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH.
     */
    public static final String DIASAPAGAREMPLEADOBAJA_PATH = EMPLEADOS_PATH + GET_PATH + "DiasAPagar";

    /**
     * The constant EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_ACTIVAREMPLEADO_PATH = EMPLEADO_PATH + ACTIVAR_PATH;


    /////////////////////////////DOMICILIOS EMPLEADO CONTROLLER///////////////////////////////
    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOS_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_PATH = PATH + "domicilios";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH = DOMICILIOSEMPLEADOCONTROLLER_PATH + EMPLEADO_PATH + "/habitual";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH = DOMICILIOSEMPLEADOCONTROLLER_PATH + EMPLEADO_PATH + "/provisional";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH = DOMICILIOSEMPLEADOCONTROLLER_PATH + "/nuevo";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH = DOMICILIOSEMPLEADOCONTROLLER_PATH + UPDATE_PATH;

    /////////////////////////////CONTACTO CONTROLLER///////////////////////////////

    /**
     * The constant CONTACTOCONTROLLER_PATH.
     */
    public static final String CONTACTOCONTROLLER_PATH = PATH + "contactos";

    /**
     * The constant CONTACTOCONTROLLER_OBTENERCONTACTOID_PATH.
     */
    public static final String CONTACTOCONTROLLER_OBTENERCONTACTOID_PATH = CONTACTOCONTROLLER_PATH + ID_PATH;

    /////////////////////////////COMPROMISOS CONTROLLER///////////////////////////////

    /**
     * The constant COMPROMISOSCONTROLLER_CREARCOMPROMISO_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_PATH = COMPROMISO_PATH;

    /**
     * The constant COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH = COMPROMISO_PATH + ID_PATH;

    /**
     * The constant COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH = COMPROMISO_PATH + ID_PATH;

    /**
     * The constant COMPROMISOSCONTROLLER_ACTIVAR_COMPROMISO_PATH.
     */
    public static final String COMPROMISOSCONTROLLER_ACTIVAR_COMPROMISO_PATH = ACTIVAR_PATH + "Compromiso";

    /////////////////////////////COMPANIA CONTROLLER///////////////////////////////
    /**
     * The constant COMPANIACONTROLLER_BORRARCOMPANIAID_PATH.
     */
    public static final String COMPANIASCONTROLLER_BORRARCOMPANIAID_PATH = COMPANIA_PATH + ID_PATH;

    /**
     * The constant COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERLISTACOMPANIAS_PATH = COMPANIA_PATH + "All";

    public static final String COMPANIACONTROLLER_OBTENERCOMPANIAS_PATH = PATH + "companias";

    /**
     * The constant COMPANIACONTROLLER_OBTENERLISTACOMPANIASPAGINACION_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERLISTACOMPANIASPAGINACION_PATH = COMPANIA_PATH + "Page";

    /**
     * The constant COMPANIACONTROLLER_OBTENERCOMPANIAPORDEFECTO_PATH.
     */
    public static final String COMPANIACONTROLLER_OBTENERCOMPANIAPORDEFECTO_PATH = COMPANIA_PATH + "PorDefecto";

    /**
     * The constant COMPANIACONTROLLER_ACTUALIZARCOMPANIA_PATH.
     */
    public static final String COMPANIACONTROLLER_ACTUALIZARCOMPANIA_PATH = COMPANIA_PATH;

    /**
     * The constant COMPANIACONTROLLER_CREARCOMPANIA_PATH.
     */
    public static final String COMPANIACONTROLLER_CREARCOMPANIA_PATH = COMPANIA_PATH;

    /**
     * The constant COMPANIASCONTROLLER_ACTIVAR_COMPROMISO_PATH.
     */
    public static final String COMPANIASCONTROLLER_ACTIVAR_COMPROMISO_PATH = ACTIVAR_PATH + "Compania";

    /////////////////////////////CLIENTES CONTROLLER///////////////////////////////

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTACLIENTESPAGINACION_PATH.
     */
    public static final String CLIENTESCONTROLLER_PATH = PATH + "clientes" ;

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH = CLIENTESCONTROLLER_PATH + "Limited";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH = CLIENTESCONTROLLER_PATH + "ByRT";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH = CLIENTESCONTROLLER_PATH + "LimitedFromProjectsByUser";


    /////////////////////////////CLIENTES API ////////////////////////////////////////

    /**
     * Endpoint general de las peticiones para la API de la tabla clientes
     */
    public static final String CLIENTEAPI_PATH = API_PATH + PATH + "clientesAPI";

    public static final String CLIENTEAPI_ALL = PATH + "all";

    public static final String CLIENTEAPI_FECHA = PATH + "fechaAlta";

    public static final String CLIENTEAPI_HOY = PATH + "hoy";

    public static final String CLIENTEAPI_NOMBRE = PATH + "nombreCliente";

    public static final String CLIENTEAPI_ID = PATH + "idCliente";

    public static final String CLIENTEAPI_TELEFONO = PATH + "telefonoCliente";

    public static final String CLIENTEAPI_PAIS = PATH + "paisCliente";

    public static final String CLIENTEAPI_CODIGOPOSTAL = PATH + "codigoPostalCliente";

    public static final String CLIENTEAPI_PROVINCIA = PATH + "provinciaCliente";

    public static final String CLIENTEAPI_LOCALIDAD = PATH + "localidadCliente";

    public static final String CLIENTEAPI_GUARDAR = PATH + "guardarCliente";

    public static final String CLIENTEAPI_MODIFICAR = PATH + "modificarCliente";

    public static final String CLIENTEAPI_ALLPAGE = PATH + "allPage";


    /////////////////////////////CALENDARIO CONTROLLER///////////////////////////////

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERLISTACALENDARIOPORTIPOJORNADA_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERLISTACALENDARIOPORTIPOJORNADA_PATH = CALENDARIOCONTROLLER_PATH + TIPO_JORNADA_PATH;

    /**
     * The constant CALENDARIOCONTROLLER_DATOSVACACIONES_PATH.
     */
    public static final String CALENDARIOCONTROLLER_DATOSVACACIONES_PATH = CALENDARIOCONTROLLER_PATH + "/datosVacaciones";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERPERIODOAPLICACION_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERPERIODOAPLICACION_PATH = CALENDARIOCONTROLLER_PATH + "/getPeriodoAplicacion";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERPERIODOAPLICACION_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTIVARCALENDARIO_PATH = CALENDARIOCONTROLLER_PATH + "/activarCalendario";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERPERIODOAPLICACION_PATH.
     */
    public static final String CALENDARIOCONTROLLER_DESACTIVARCALENDARIO_PATH = CALENDARIOCONTROLLER_PATH + "/desactivarCalendario";
    /**
     * The constant CALENDARIOCONTROLLER_OBTENERCALENDARIODATOSVACACIONES_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERCALENDARIODATOSVACACIONES_PATH = CALENDARIOCONTROLLER_DATOSVACACIONES_PATH;

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARTIPOSJORNADA_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARTIPOSJORNADA_PATH = CALENDARIOCONTROLLER_PATH + TIPO_JORNADA_PATH; //Probar

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARDATOSVACACIONES_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARDATOSVACACIONES_PATH = CALENDARIOCONTROLLER_DATOSVACACIONES_PATH;

    /**
     * The constant CALENDARIOCONTROLLER_ACTUALIZARFORMULARIO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_ACTUALIZARFORMULARIO_PATH = CALENDARIOCONTROLLER_PATH + "/formulario";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERCALENDARIOEMPLEADO_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERCALENDARIOEMPLEADO_PATH = CALENDARIOCONTROLLER_PATH + "/empleadoYPeriodo";

    /**
     * The constant CALENDARIOCONTROLLER_OBTENERFESTIVOS_PATH.
     */
    public static final String CALENDARIOCONTROLLER_OBTENERFESTIVOS_PATH = CALENDARIOCONTROLLER_PATH + "/laborablesEntreFechas";

    /////////////////////////////ALARMA CONTROLLER///////////////////////////////

    /**
     * The constant ALARMACONTROLLER_PATH.
     */
    public static final String ALARMACONTROLLER_PATH = PATH + "alarmas";

    /**
     * The constant ALARMACONTROLLER_OBTENERALARMAID_PATH.
     */
    public static final String ALARMACONTROLLER_OBTENERALARMAID_PATH = ALARMACONTROLLER_PATH + ID_ALARMA_PATH; //Probar

    /**
     * The constant ALARMACONTROLLER_BORRARALARMAID_PATH.
     */
    public static final String ALARMACONTROLLER_BORRARALARMAID_PATH = ALARMACONTROLLER_PATH + ID_ALARMA_PATH; //Probar


    public static final String ALARMACONTROLLER_ACTIVAR_ALARMAS_PATH = ACTIVAR_PATH + "Alarma";

    /////////////////////////////VISTA EQUIPOS DE TRABAJO CONTROLLER///////////////////////////////

    /**
     * The constant VISTAEQUIPOSDETRABAJOCONTROLLER_PATH.
     */
    public static final String VISTAEQUIPOSDETRABAJOCONTROLLER_PATH = PATH + "empleadosEquipo";

    /**
     * The constant VISTAEQUIPOSDETRABAJOCONTROLLER_OBTENEREQUIPOSDETRABAJOEMPLEADO_PATH.
     */
    public static final String VISTAEQUIPOSDETRABAJOCONTROLLER_OBTENEREQUIPOSDETRABAJOEMPLEADO_PATH = VISTAEQUIPOSDETRABAJOCONTROLLER_PATH + "/getAllEquiposDeTrabajoEmpleado";

    /**
     * The constant VISTAEQUIPOSDETRABAJOCONTROLLER_EXPORTAREQUIPOSDETRABAJOEMPLEADO_PATH.
     */
    public static final String VISTAEQUIPOSDETRABAJOCONTROLLER_EXPORTAREQUIPOSDETRABAJOEMPLEADO_PATH = VISTAEQUIPOSDETRABAJOCONTROLLER_PATH + "/exportarEquipo";

    /////////////////////////////VISTA EQUIPOS DE TRABAJO CONTROLLER///////////////////////////////

    /**
     * The constant VISTAPLEQUIPOSDETRABAJOCONTROLLER_PATH.
     */
    public static final String VISTAPLEQUIPOSDETRABAJOCONTROLLER_PATH = PATH + "plEmpleadosEquipo";

    /**
     * The constant VISTAPLEQUIPOSDETRABAJOCONTROLLER_OBTENERPLEQUIPOSDETRABAJOEMPLEADO_PATH.
     */
    public static final String VISTAPLEQUIPOSDETRABAJOCONTROLLER_OBTENERPLEQUIPOSDETRABAJOEMPLEADO_PATH = VISTAPLEQUIPOSDETRABAJOCONTROLLER_PATH + "/getAllPlEquiposDeTrabajoEmpleado";

    /**
     * The constant VISTAPLEQUIPOSDETRABAJOCONTROLLER_EXPORTARPLEQUIPOSDETRABAJOEMPLEADO_PATH.
     */
    public static final String VISTAPLEQUIPOSDETRABAJOCONTROLLER_EXPORTARPLEQUIPOSDETRABAJOEMPLEADO_PATH = VISTAPLEQUIPOSDETRABAJOCONTROLLER_PATH + "/exportarEquipo";

    ///////////////////////////////EJECUCIONES RENT API//////////////////////////////
    public static final String EJECUCIONES_API = API_PATH + PATH + "ejecucionesRentApi";

    //Todas las ejecuciones
    public static final String EJECUCIONES_API_ALL = PATH + "allEjecuciones";

    //Todas las ejeuciones paginación
    public static final String EJECUCIONES_API_ALL_PAGE = EJECUCIONES_API_ALL + "Page";

    public static final String EJECUCIONES_API_ID = PATH + "idEjecuciones";

    public static final String EJECUCIONES_API_IDPROYECTO = PATH + "idProyecto";

    public static final String EJECUCIONES_API_IDRENTABILIDAD = PATH + "idRentabilidad";

    public static final String EJECUCIONES_API_IDCIAALTA = PATH + "idCiaAlta";

    public static final String EJECUCIONES_API_IDCIAMODI = PATH + "idCiaModi";

    public static final String EJECUCIONES_API_FECHAALTA = PATH + "fechaAlta";

    public static final String EJECUCIONES_API_FECHAMODI = PATH + "fechaModi";

    public static final String EJECUCIONES_API_FECHAALTA_POSTERIOR = PATH + "fechaAltaPosterior";

    public static final String EJECUCIONES_API_FECHAALTA_IDALTA = PATH + "fechaIdAlta";

    public static final String EJECUCIONES_API_FECHAMODI_IDMODI = PATH + "fechaIdModi";

    public static final String EJECUCIONES_API_FECHAMODI_POSTERIOR = PATH + "fechaModiPosterior";

    public static final String EJECUCIONES_API_FECHAALTA_PREVIA = PATH + "fechaAltaPrevia";

    public static final String EJECUCIONES_API_FECHAMODI_PREVIA = PATH + "fechaModiPrevia";

    ///////////////////////////////EQUIPOS TRABAJO API//////////////////////////////
    public static final String EQUIPOS_API = API_PATH + PATH + "equipoTrabajoApi";

    //Todas los equipos
    public static final String EQUIPOS_API_ALL = PATH + "allEquipos";

    //Por id equipo
    public static final String EQUIPOS_API_ID = PATH + "idEquipo";

    //Por id cia empleado
    public static final String EQUIPOS_API_IDCIAEMPLEADO = PATH + "idCiaEmpleado";

    //Por id cia proyecto
    public static final String EQUIPOS_API_IDPROYECTO = PATH + "idProyecto";

    //Por id y fecha de alta
    public static final String EQUIPOS_API_FECHAALTA_IDALTA = PATH + "fechaIdAlta";

    //Por id y fecha de modi
    public static final String EQUIPOS_API_FECHAMODI_IDMODI = PATH + "fechaIdModi";

    //Por fecha de modi
    public static final String EQUIPOS_API_FECHAMODI = PATH + "fechaModi";

    //Por fecha de alta
    public static final String EQUIPOS_API_FECHAALTA = PATH + "fechaAlta";

    //Por fecha de alta previa
    public static final String EQUIPOS_API_FECHAALTA_PREVIA = PATH + "fechaAltaPrevia";

    //Por fecha de alta posterior
    public static final String EQUIPOS_API_FECHAALTA_POSTERIOR = PATH + "fechaAltaPosterior";

    //Por fecha de modi previa
    public static final String EQUIPOS_API_FECHAMODI_PREVIA = PATH + "fechaModiPrevia";

    //Por fecha de modi posterior
    public static final String EQUIPOS_API_FECHAMODI_POSTERIOR = PATH + "fechaModiPosterior";

    //Por fecha de fin
    public static final String EQUIPOS_API_FECHAFIN = PATH + "fechaFin";

    //Por fecha de fin previa
    public static final String EQUIPOS_API_FECHAFIN_PREVIA = PATH + "fechaFinPrevia";

    //Por fecha de fin previa
    public static final String EQUIPOS_API_FECHAFIN_POSTERIOR = PATH + "fechaFinPosterior";
}
