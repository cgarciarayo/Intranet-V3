package es.futurespace.intranet.utils.constants;

import lombok.NoArgsConstructor;

/**
 * Constantes de la aplicación a nivel de API. Se compone de los diferentes datos indicados en los controladores
 */
@NoArgsConstructor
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

    /////////////////////////////GESTIÓN TARJETAS CONTROLLER///////////////////////////////

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASEMPLEADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASEMPLEADOS_PATH = "/gestionTarjetas/tarjetasEmpleados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASRASPBERRY_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASRASPBERRY_PATH = "/gestionTarjetas/tarjetasRaspberrys";

    /**
     * The constant GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH = "/gestionTarjetas/tarjetasInvitados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_CREARTARJETASTEMPORALES_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_CREARTARJETASTEMPORALES_PATH = "/tarjetasTemporalesEmpleados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_CREARTARJETASINVITADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_CREARTARJETASINVITADOS_PATH = "/tarjetasInvitados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASINVITADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASINVITADOS_PATH = "/tarjetasInvitados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASEMPLEADOS_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASEMPLEADOS_PATH = "/tarjetasEmpleados";

    /**
     * The constant GESTIONTARJETASCONTROLLER_BORRARTARJETAINVITADO_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_BORRARTARJETAINVITADO_PATH = "/tarjetas/usuarioExterno/{idUsuario}";

    /**
     * The constant GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH.
     */
    public static final String GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH = "/tarjetas/empleado/{idCiaEmpleado}";

    /////////////////////////////IA IMPUTACIONES HORAS CONTROLLER///////////////////////////////

    /**
     * The constant IMPUTACIONESHORASCONTROLLER_PATH.
     */
    public static final String IMPUTACIONESHORASCONTROLLER_PATH = "/api/ia";

    /**
     * The constant IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH.
     */
    public static final String IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH = "/informes/empleado";

    /**
     * The constant IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH.
     */
    public static final String IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH = "/informes/empleado/exportarInforme\"";

    /////////////////////////////IMPUTACIONES ACTIVIDAD CONTROLLER///////////////////////////////

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_PATH = "/api/ia";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMANAL_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMANAL_PATH = "/ia-por-semana";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASRECHAZADAS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASRECHAZADAS_PATH = "/ia-rechazada";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIASEMANAL_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIASEMANAL_PATH = "/save-ia";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIALARGOPLAZO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIALARGOPLAZO_PATH = "/save-iaLargoPlazo";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONES_PATH = "/estadosImputacionesEmpleados";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESMANAGER_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESMANAGER_PATH = "/estadosImputacionesManager";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESRT_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESRT_PATH = "/estadosImputacionesRt";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERINFORMESPRODUCTIVIDAD_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERINFORMESPRODUCTIVIDAD_PATH = "/informes-productividad";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARINFORMESPRODUCTIVIDAD_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARINFORMESPRODUCTIVIDAD_PATH = "/informes-productividad-exportar";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARCONSULTAESTADO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARCONSULTAESTADO_PATH = "/consulta-estado-exportar";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESEMPLEADOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESEMPLEADOS_PATH = "/consultas/{originView}";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARIMPUTACIONESEMPLEADOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARIMPUTACIONESEMPLEADOS_PATH = "/consultas/{originView}/exportarInforme";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARESTADOVALIDACIONES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARESTADOVALIDACIONES_PATH = "/consultas/estadoValidaciones/exportarInforme";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOIAS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOIAS_PATH = "/getEstados";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMPLEADOESTADO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMPLEADOESTADO_PATH = "/IAempleadosEstado";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERTODASIASEMPLEADOESTADO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERTODASIASEMPLEADOESTADO_PATH = "/AllIAempleadosEstado";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONESMANAGER_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONESMANAGER_PATH = "/status/validationsManagers";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONESMANAGERS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONESMANAGERS_PATH = "/status/validationsManagers";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSMANAGERS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSMANAGERS_PATH = "/periodos/managers";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONRT_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONRT_PATH = "/status/validationsRT";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPROCESOMIGRACION_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPROCESOMIGRACION_PATH = "/migracion";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERCONSULTAIASEMPLEADOSESTADO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERCONSULTAIASEMPLEADOSESTADO_PATH = "/AllIAsEmployeesStateAdmin";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESPENDIENTES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESPENDIENTES_PATH = "/imputacionesPendientesManager";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESOTROSPROYECTOS_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESOTROSPROYECTOS_PATH = "/consultas/infoOtherProjects";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVALIDACIONIMPUTACIONES_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVALIDACIONIMPUTACIONES_PATH = "/validacionDeImputaciones";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACION_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACION_PATH = "/validarImputacion";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_OBTENEREMPLEADOSSINIMPUTACION_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_OBTENEREMPLEADOSSINIMPUTACION_PATH = "/empleadosSinImputacion";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_ENVIARRECORDATORIO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_ENVIARRECORDATORIO_PATH = "/enviarEmailRecordatorio";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILRECHAZO_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILRECHAZO_PATH = "/enviarEmailAvisoRechazo";

    /**
     * The constant IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILMANAGERAVISOIARECHAZADAMODIFICADA_PATH.
     */
    public static final String IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILMANAGERAVISOIARECHAZADAMODIFICADA_PATH = "/enviarEmailAvisoIARechazadaEditada";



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
    public static final String SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH = "/validacion";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERCONSULTAMANAGER_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTENERCONSULTAMANAGER_PATH = "/consultaManager";

    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERCONSULTAADMIN_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTENERCONSULTAADMIN_PATH = "/consultaAdmin";
    /**
     * The constant SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH.
     */
    public static final String SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH = "/consulta/{originView}";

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
     * The constant VACACIONESCONTROLLER_OBTENERCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_OBTENERCONSULTA_PATH="/consulta/{originView}";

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
     * The constant VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH.
     */
    public static final String VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH="/consulta/{originView}/exportarInforme";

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

    /////////////////////////////RENTABILIDAD CONTROLLER///////////////////////////////
    /**
     * The constant RENTABILIDADCONTROLLER_EERPROYECTOSADMIN_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERPROYECTOSADMIN_PATH = "/rentabilidad/proyectos/admin";
    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERDIRECTOR_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERDIRECTOR_PATH = "/rentabilidad/proyectos/director";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERRC_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERRC_PATH = "/rentabilidad/proyectos/rc";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERRT_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERRT_PATH = "/rentabilidad/proyectos/rt";
    /**
     * The constant RENTABILIDADCONTROLLER_OBTENER_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENER_PATH = "/rentabilidad/proyectos/{originView}";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARPROYECTOSADMIN_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOSADMIN_PATH = "/rentabilidad/proyectos/adminYDirector/exportarInforme";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARPROYECTOSRT_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOSRT_PATH = "/rentabilidad/proyectos/Rt/exportarInforme";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARPROYECTOSRC_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOSRC_PATH = "/rentabilidad/proyectos/Rc/exportarInforme";
    /**
     * The constant RENTABILIDADCONTROLLER_EERPROYECTOSADMIN_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOS_PATH = "/rentabilidad/proyectos/{originView}/exportarInforme";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH = "/rentabilidad/proyectos/calidad/exportarInforme";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH = "/rentabilidad/ejecucionesProyecto";

    /**
     * The constant RENTABILIDADCONTROLLER_BORRAREJECUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_BORRAREJECUCION_PATH = "/rentabilidad/deleteEjecucion";

    /**
     * The constant RENTABILIDADCONTROLLER_GUARDAREJECUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_GUARDAREJECUCION_PATH = "/rentabilidad/saveEjecucionesProyecto";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCOSTEPUESTOS_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCOSTEPUESTOS_PATH = "/rentabilidad/costePuestos";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERESTADOSRENTABILIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERESTADOSRENTABILIDAD_PATH = "/rentabilidad/estadosRentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_GUARDARESTADOSRENTABILIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_GUARDARESTADOSRENTABILIDAD_PATH = "/rentabilidad/saveEstadosRentabilidad";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH = "/rentabilidad/distribucion";

    /**
     * The constant RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH = "/rentabilidad/distribucion/exportarInforme";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH = "/rentabilidad/calidad";

    /**
     * The constant RENTABILIDADCONTROLLER_OBTENERINTEGRACIONIA_PATH.
     */
    public static final String RENTABILIDADCONTROLLER_OBTENERINTEGRACIONIA_PATH = "/batchIntegracionIAsRentabilidad";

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
     * The constant PROYECTOCONTROLLER_OBTENERUSUARIOADMIN_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERUSUARIOADMIN_PATH = "/proyecto/adminUser";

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

    /**
     * The constant PROYECTOCONTROLLER_OBTENERTODOSEMPLEADOSIDPROYECTO_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERIDTODOSEMPLEADOSIDPROYECTO_PATH = "proyectos/getAllEmployeesByProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERRTIDPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERRTIDPROYECTOS_PATH = "proyectos/getRTsByIdProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERRCIDPROYECTOS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERRCIDPROYECTOS_PATH = "proyectos/getRCsByIdProjects";

    /**
     * The constant PROYECTOCONTROLLER_OBTENERASOCIADOSPARAMETROS_PATH.
     */
    public static final String PROYECTOCONTROLLER_OBTENERASOCIADOSPARAMETROS_PATH = "proyectos/getRCsByIdProjects";

    /////////////////////////////OFICINAS CONTROLLER///////////////////////////////
    /**
     * The constant OFICINASCONTROLLER_OBTENERTODAS_PATH.
     */
    public static final String OFICINASCONTROLLER_OBTENERTODAS_PATH = "/oficinas";
    /**
     * The constant OFICINASCONTROLLER_OBTENERTODAS_PATH.
     */
    public static final String OFICINASCONTROLLER_OBTENERID_PATH = "/oficinas/getOficina";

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

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDAESRANGOFECHA_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADESRANGOFECHA_PATH = "/unidadesEjecucion/activas/rangoFechas";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADESEMPLEADO_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADESEMPLEADO_PATH = "/unidadesEjecucionPorEmpleado";

    /**
     * The constant UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADESPROYECTOUSUARIO_PATH.
     */
    public static final String UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADESPROYECTOUSUARIO_PATH = "/unidadesEjecucionFromProjectsByCurrentUser";

/////////////////////////////UBICACIONES CONTROLLER///////////////////////////////

    /**
     * The constant UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH.
     */
    public static final String UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH = "/ubicaciones";

    /**
     * The constant UBICACIONESCONTROLLER_OBTENERPAISES_PATH.
     */
    public static final String UBICACIONESCONTROLLER_OBTENERPAISES_PATH = "/ubicaciones/paises";

    /**
     * The constant UBICACIONESCONTROLLER_OBTENERPROVINCIAS_PATH.
     */
    public static final String UBICACIONESCONTROLLER_OBTENERPROVINCIAS_PATH = "/ubicaciones/provincias";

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
     * The constant TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADID_PATH.
     */
    public static final String TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADID_PATH = "/tipoActividad/{idTipoActividad}";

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

    /**
     * The constant TIPODESARROLLOCONTROLLER_ACTUALIZARTIPODESARROLLO_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_ACTUALIZARTIPODESARROLLO_PATH = "/tipoDesarrollo";

    /**
     * The constant TIPODESARROLLOCONTROLLER_OBTENERTIPODESARROLLOID_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_OBTENERTIPODESARROLLOID_PATH = "/tipoDesarrollo/{idTipoDesarrollo}";
    /**
     * The constant TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH.
     */
    public static final String TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH = "/tipoDesarrollo/{idTipoDesarrollo}";

    /////////////////////////////TIPO CLIENTE CONTROLLER///////////////////////////////
    /**
     * The constant TIPOCLIENTECONTROLLER_CREARTIPOCLIENTE_PATH.
     */
    public static final String TIPOCLIENTECONTROLLER_CREARTIPOCLIENTE_PATH = "/tiposCliente";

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
     * The constant ROLESCONTROLLER_OBTENERROLEMPLEADO_PATH.
     */
    public static final String ROLESCONTROLLER_OBTENERROLEMPLEADO_PATH = "/rolesEmpleadosWithIdRol";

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

    /**
     * The constant ROLESCONTROLLER_OBTENERFILTROPORROLES_PATH.
     */
    public static final String ROLESCONTROLLER_OBTENERFILTROPORROLES_PATH = "/filterOptionsForRoles";

    /////////////////////////////PUESTOS CONTROLLER///////////////////////////////

    /**
     * The constant PUESTOSCONTROLLER_CREARPUESTO_PATH.
     */
    public static final String PUESTOSCONTROLLER_CREARPUESTO_PATH = "/puestos";

    /**
     * The constant PUESTOSCONTROLLER_ACTUALIZARPUESTOEMPLEADO_PATH.
     */
    public static final String PUESTOSCONTROLLER_ACTUALIZARPUESTOEMPLEADO_PATH = "/puestos";

    /**
     * The constant PUESTOSCONTROLLER_OBTENERPUESTOSACTIVOS_PATH.
     */
    public static final String PUESTOSCONTROLLER_OBTENERPUESTOSACTIVOS_PATH = "/puestos";

    /**
     * The constant PUESTOSCONTROLLER_OBTENERPUESTOID_PATH.
     */
    public static final String PUESTOSCONTROLLER_OBTENERPUESTOID_PATH = "/puestos/{id}";

    /**
     * The constant PUESTOSCONTROLLER_BORRARPUESTOID_PATH.
     */
    public static final String PUESTOSCONTROLLER_BORRARPUESTOID_PATH = "/puestos/{id}";

    /////////////////////////////PROBABILIDADES VENTA CONTROLLER///////////////////////////////

    /**
     * The constant PROBABILIDADVENTACONTROLLER_CREARPROBABILIDADVENTA_PATH.
     */
    public static final String PROBABILIDADVENTACONTROLLER_CREARPROBABILIDADVENTA_PATH = "/probabilidadesVenta";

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
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSBYIDCIA_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSBYIDCIA_PATH = "/empleados/getEmpleadosByIdsCia";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENEREMPLEADOSACTIVOSRANGOFECHA_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENEREMPLEADOSACTIVOSRANGOFECHA_PATH = "/empleados/activos/rangoFechas";

    /**
     * The constant EMPLEADOSCONTROLLER_INCORPORAREMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_INCORPORAREMPLEADO_PATH = "/empleados/new";

    /**
     * The constant EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH = "/empleado/update";

    /**
     * The constant EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH = "/empleado/assignManager";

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
     * The constant EMPLEADOSCONTROLLER_OBTENEREMPLEADOSASIGNABLESMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENEREMPLEADOSASIGNABLESMANAGER_PATH = "/empleados/empleadosManagerCanAssign";

    /**
     * The constant EMPLEADOSCONTROLLER_GUARDARNUMEROEMPLEADOSMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_GUARDARNUMEROEMPLEADOSMANAGER_PATH = "/empleados/countEmpleadosAssigned2Managern";

    /**
     * The constant EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH = "/empleadosDeManager";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSIDCIAMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSIDCIAMANAGER_PATH = "/empleadosDeManager/employeeByManager";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENEREMPLEADOSLISTAMANAGERS_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENEREMPLEADOSLISTAMANAGERS_PATH = "/empleadosDeManager/managersList";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH = "/empleadosDeRT/RTList";

    /**
     * The constant EMPLEADOSCONTROLLER_COMPROBAREMPLEADOESMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_COMPROBAREMPLEADOESMANAGER_PATH = "/empleadosDeManager/managerUser";

    /**
     * The constant EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH = "/empleadosDeManager/exportarInforme";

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
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAVALIDADORES_PATH = "/empleados/getEmpleadosByIdCiaValidador";

    /**
     * The constant EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH.
     */
    public static final String EMPLEADOSCONTROLLER_OBTENERLISTAASIGNADOSRC_PATH = "/empleados/getEmpleadosByIdCiaRC";

    /////////////////////////////DOMICILIOS EMPLEADO CONTROLLER///////////////////////////////
    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOS_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOS_PATH = "/domicilios";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH = "/domicilios/empleado/habitual";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH = "/domicilios/empleado/provisional";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOSDOMICILIOSEMPLEADO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOSDOMICILIOSEMPLEADO_PATH = "/domicilios/empleado";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH = "/domicilios/nuevo";

    /**
     * The constant DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH.
     */
    public static final String DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH = "/domicilios/update";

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

    /////////////////////////////COMPANIA CONTROLLER///////////////////////////////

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
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORIDPROYECTO_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORIDPROYECTO_PATH = "/clientesByIdProjects";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH = "/clientesByRT";

    /**
     * The constant CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRC_PATH.
     */
    public static final String CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRC_PATH = "/clientesByRC";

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


    /////////////////////////////TOKEN///////////////////////////////
    /**
     * The constant EXPIRATION_TIME_ACCESS_TOKEN, tiempo de expiración del access token
     */
    public static final long EXPIRATION_TIME_ACCESS_TOKEN = 60;
    /**
     * The constant EXPIRATION_TIME_REFRESH_TOKEN, Tiempo de expiración del token de refresco.
     */
    public static final long EXPIRATION_TIME_REFRESH_TOKEN = 70;
    /**
     * The constant SECRET, clave para codificar el token.
     */
    public static final String SECRET = "secretBackTemplate";
    /**
     * The constant TOKEN_PREFIX, Prefijo del token.
     */
    public static final String TOKEN_PREFIX = "Bearer";
    /**
     * The constant Prefijo del access token.
     */
    public static final String HEADER_STRING = "Authorization";
    /**
     * The constant Clave del refresh token.
     */
    public static final String REFRESH_TOKEN = "refreshtoken";


}