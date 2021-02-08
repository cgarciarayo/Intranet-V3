package es.futurespace.intranet.service.proyectos;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import es.futurespace.intranet.cache.onstartup.TransicionEstadosProyectoOnStartupCache;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.dto.proyectos.adapters.DateTimeAdapter;
import es.futurespace.intranet.dto.proyectos.adapters.DateTimeAdapterSQL;
import es.futurespace.intranet.dto.proyectos.adapters.RentabilidadEjecucionAdapter;
import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.EquipoTrabajoId;
import es.futurespace.intranet.entity.proyectos.Ofertas;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.ia.ImputacionHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepositoryNOVALE;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEjecucionesRepository;
//import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosServiceImpl;
import es.futurespace.intranet.service.rentabilidad.EjecucionesService;
import es.futurespace.intranet.service.rentabilidad.EstadosRentabilidadService;
//import es.futurespace.intranet.service.rentabilidad.RentabilidadProyectoValidationsService;
//import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.Mail;
import es.futurespace.intranet.utils.PathCreator;
import es.futurespace.intranet.utils.definitions.IntranetGlobalDefinitions;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Date;
import java.util.*;

/** Clase que implementa los metodos de la interfaz ProyectoService (metodos relacionados con la interfaz de proyecto) */
@Service
public class ProyectoServiceImpl implements ProyectoService {

    private static final Logger log = LogManager.getLogger(EmpleadosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

    @Inject
    private Environment env;

    @Autowired
    private EquiposTrabajoRepository equiposTrabajoRepository;

    @Autowired
    private ImputacionHorasRepository imputacionHorasRepository;

    @Inject
    private EmpleadoRepositoryNOVALE empleadoRepository;

    @Inject
    private ProyectoRepository proyectoRepository;

    @Inject
    private ValidadoresRepository validadoresRepository;


//    @Inject
//    private AlarmaEventoManager alarmaEventoManager;

//    @Inject
//    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    @Inject
    private OfertasRepository ofertasRepository;

    @Inject
    private RtEjecucionesRepository rtEjecucionesRepository;

    @Inject
    private ValidadoresService ValidadoresService;

//    @Autowired
//    private RentabilidadProyectoValidationsService rentabilidadProyectoValidationsService;

    @Autowired
    private ProyectoValidationsService proyectoValidationsService;

//    @Autowired
//    private RentabilidadService rentabilidadService;

//    @Autowired
//    private EstadosRentabilidadService estadosRentabilidadService;

    @Autowired
    private EjecucionesService ejecucionesService;

    @Autowired
    private OfertasService ofertasService;

    @Autowired
    private PedidosProyectoService pedidosProyectoService;

    @Autowired
    private TiposGestorDocumentalService tiposGestorDocumentalService;

    @Inject
    @Qualifier("smtpMailSender")//Como hay dos clases que implementan esta interface, es necesario nombrar
    private MailSender mailSender;

    /** Metodo utilizado para guardar/editar un proyecto */
    public ResponseEntity<String> saveAllProyecto(HttpServletRequest request) throws Exception{

        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - saveAllProyecto - Iniciando Guardado de Proyecto", trid, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.OK;
        EmEmpleados empleadoPersistido = SecurityUtils.getCurrentUser();

        // Para los correos: Tipo del correo, correos
        HashMap<String, List<Mail>> mapaCorreos = new HashMap<>();

        PanelProyectoDTO proyectoDTO = createDTO(request); // Este objeto contendra los datos de Proyecto, Validadaores, Ofertas, Pedidos, Etc.
        if (proyectoDTO.getProyecto() == null){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        PrProyectos proyectoBDD=null;
        if(proyectoDTO.getProyecto().getIdProyecto()!=null){
            proyectoBDD = proyectoRepository.findById(proyectoDTO.getProyecto().getIdProyecto()).orElse(null);
        }
        PrProyectos proyectoPadreBDD = null;
        if(proyectoBDD != null){
            proyectoPadreBDD = proyectoBDD.getIdProyectoPadre();
        }

        //////////////////////  VALIDACIONES /////////////////////

        log.info("[{}] {} - saveAllProyecto - Iniciando Validaciones", trid, RequestMethod.POST);
        // Validamos los estados del proyecto
        if(proyectoBDD!= null){
            proyectoValidationsService.validateStatusProject(proyectoBDD, proyectoDTO, empleadoPersistido);
        }

        // Validamos los roles del empleado
        validarPermisosEmpleado(proyectoDTO.getProyecto());

        // Validamos los campos del proyecto, Pedidos y Ofertas
        proyectoValidationsService.validateProjectDTO(proyectoDTO);

        //Validamos el tipo de proyecto cuando se modifica
        if(proyectoBDD!= null) {
            proyectoValidationsService.validateTipoProyecto(proyectoDTO, proyectoBDD);
        }

        if(proyectoBDD != null) {
            //Validamos que el RT no tenga vacaciones pendientes de validar del proyecto que se está guardando
            proyectoValidationsService.validateVacacionesProyecto(proyectoDTO);
        }

        // Validamos la rentabilidad del proyecto
        if(proyectoDTO.getEstadosRentabilidad()!=null) {
//            rentabilidadProyectoValidationsService.validarEstadosRentabilidad(proyectoDTO.getEstadosRentabilidad(), proyectoDTO.getProyecto(), trid);
        }

        // Descomentar cuando este disponible la tabla oferta de rentabilidad en pro:
        // rentabilidadProyectoValidationsService.validarOfertaRentabilidad(proyectoDTO.getOfertas(),proyectoDTO.getEstadosRentabilidad(),proyectoDTO.getProyecto(),trid);

        if(proyectoDTO.getEjecuciones()!=null) {
//            rentabilidadProyectoValidationsService.validarEjecuacioRentabilidad(proyectoDTO.getEjecuciones(), proyectoDTO.getProyecto(), trid);
        }

        log.info("[{}] {} - saveAllProyecto - Fin Validaciones", trid, RequestMethod.POST);
        ///////////////////////////// Fin validaciones ////////////////////////////////////////


        //////////////////// Control del cambio de estado del proyecto para enviar correos y rentabilidad //////////////
        // Se obtiene el cambio de estado del proyecto
        boolean cambioEstado = false;
        boolean cambioEstadoCorreo = false;
        if(proyectoBDD != null){
            long estadoAnterior = proyectoBDD.getEstadoproyecto().getIdEstadosProyecto();
            long estadoActual = proyectoDTO.getProyecto().getEstadoproyecto().getIdEstadosProyecto();
            cambioEstado = false;
            if(estadoAnterior == 3 && (estadoActual == 4 || estadoActual == 6)) {
                cambioEstado = true;
            }

            if(estadoAnterior != estadoActual)
            {
                cambioEstadoCorreo = true;
            }

            // Correo a sistemas para que creen las carpetas necesarias del gestor documental
            List<Integer> estadosAnterioresProyecto = proyectoRepository.getEstadosAnterioresProyecto((int) proyectoDTO.getProyecto().getIdProyecto().longValue());
            if(estadosAnterioresProyecto.isEmpty()) {
                if((proyectoDTO.getProyecto().getTipoGestorDocumental().getId()==1) && cambioEstadoCorreo && ((estadoActual == 4 && estadoAnterior != 6) || (estadoAnterior != 4 && estadoActual == 6)))
                {
                    mapaCorreos.put("correoGestorDocumental", CrearCorreoGestorDocumental(proyectoDTO));
                }
            }
        }
        ////////////////////////////////////////////////////////////////////////////////////////////////////////////////


        /////// Proyecto ///////
        boolean avanzar = false;
        avanzar = saveOrUpdateProyecto(proyectoDTO.getProyecto());
        if(avanzar){
            MultipartHttpServletRequest multiPartRequest = (MultipartHttpServletRequest) request;
            Map<String, MultipartFile> files = multiPartRequest.getFileMap();
            Map<String, MultipartFile> filesOfertas = createMapOfertas(files, proyectoDTO.getOfertasNuevas(),proyectoDTO);

            /////// Validadores ///////
            saveOrDeleteValidadores(proyectoDTO.getValidadores(), proyectoDTO.getValidadoresAEliminar(),proyectoDTO);
            log.info("Validadores modificados correctamente");

                /////// Pedidos ///////
                pedidosProyectoService.controlPedidos(proyectoDTO.getPedidosNuevos(),proyectoDTO.getPedidosEditados(),
                  proyectoDTO.getPedidosAEliminar(), proyectoDTO.getProyecto().getIdProyecto());

                /////// Equipo de trabajo ///////
                log.info("pedidos modificados correctamente");
                Map<String, List<String>> equipo = proyectoDTO.getEquipo();
                if(equipo.containsKey("0")){
                    for ( Map.Entry<String, List<String>> entry : equipo.entrySet()) {
                       //List<Mail> nuevosmpleadosEquipoTrabajoResponse = equiposTrabajoService.asignarEquipoTrabajo(entry.getValue(), proyectoDTO.getProyecto().getId());
                       //mapaCorreos.put("equipoTrabajo",nuevosmpleadosEquipoTrabajoResponse);
                    }
                } else {
                    for ( Map.Entry<String, List<String>> entry : equipo.entrySet()) {
                        //List<Mail> nuevosmpleadosEquipoTrabajoResponse = equiposTrabajoService.asignarEquipoTrabajo(entry.getValue(), parseInt(entry.getKey()));
                        //mapaCorreos.put("equipoTrabajo",nuevosmpleadosEquipoTrabajoResponse);
                    }
                }

                /////// Ofertas ///////
                ofertasService.controlOfertas(proyectoDTO, filesOfertas, SecurityUtils.getCurrentUserLogin());
                log.info("Oferta modificados correctamente");

                /////// Tabla Ejecucion Rentabilidad ///////
                List<RtEjecuciones> tablaEjecucion = proyectoDTO.getEjecuciones();
                if(tablaEjecucion != null){
                    ejecucionesService.saveRtEjecuciones(tablaEjecucion,proyectoDTO.getProyecto().getIdProyecto());
                }
                log.info("Tabla Ejecucion modificada correctamente");

            RtEstadosRentabilidad estadosRentabilidad = proyectoDTO.getEstadosRentabilidad();

            /////// Guardado Estados Rentabilidad ///////
            if(estadosRentabilidad != null){
//                List<Mail> correosEstadosRentabilidad = estadosRentabilidadService.saveEstadosRentabilidad(estadosRentabilidad,cambioEstado,proyectoDTO.getProyecto().getEstadoproyecto().getNombre());
//                mapaCorreos.put("EstadosRentabilidad",correosEstadosRentabilidad);
            }
            log.info("Estados de Rentabilidad modificados correctamente");

            //En el caso de que sea un proyecto hijo, calcular la rentabilidad actual-final del padre como la media de sus hijos */
            long idPadre = proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto();
            if(idPadre!=0 && estadosRentabilidad != null){
//                List<Mail> correoPadre = estadosRentabilidadService.rentabilidadActualFinalPadre(proyectoDTO);
//                mapaCorreos.put("RentabilidadFinalPadre",correoPadre);
            }
            log.info("Rentabilidad Final del proyecto padre modificada correctamente");


            /////// Eliminar datos Tabla Ejecucion Rentabilidad cuando Director reduce fecha fin ///////
            List<RtEjecuciones> datosEjecucionEliminar = proyectoDTO.getEjecucionesEliminar();
            if(datosEjecucionEliminar != null){
                deleteEjecuciones(proyectoDTO.getProyecto().getIdProyecto(),datosEjecucionEliminar);
                log.info("Datos Ejecución Eliminados correctamente");
            }

            //Envío de mail a Responsable Técnico en caso de haber ampliado el presupuesto
            if(proyectoDTO.isMasPresupuesto()){
                List <Mail> correoAmpliarPresupuesto= new ArrayList<>();

                String texto_subject = String.format(MailConstants.AMPLIACION_PRESUPUESTO_SUBJECT,proyectoDTO.getProyecto().getIdProyecto(),
                        proyectoDTO.getProyecto().getNombre());
                String texto_body = String.format(MailConstants.AMPLIACION_PRESUPUESTO_BODY,proyectoDTO.getProyecto().getIdProyecto());

                correoAmpliarPresupuesto.add(new Mail(proyectoDTO.getProyecto().getResponsablePR().getEmail(), "", texto_subject, texto_body));
                correoAmpliarPresupuesto.add(new Mail(proyectoDTO.getProyecto().getResponsableCM().getEmail(), "", texto_subject, texto_body));
                mapaCorreos.put("AmpliarPresupuesto",correoAmpliarPresupuesto);
            }

            /// Envio de correos de rentabilidad
            if(proyectoBDD == null){
                    //Envío mail a Responsable Comercial al crear un proyecto nuevo y asignarle como hijo de uno suyo
                    if(proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto() != 0){
                        List <Mail> correoNuevoProyectoHijo= new ArrayList<>();
                        String texto_subject = String.format(MailConstants.ASOCIACION_HIJO_SUBJECT,proyectoDTO.getProyecto().getIdProyecto(),
                                proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto());
                        String texto_body = String.format(MailConstants.ASOCIACION_HIJO_BODY,proyectoDTO.getProyecto().getIdProyecto(),
                                proyectoDTO.getProyecto().getNombre(),
                                proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto(),
                                proyectoDTO.getProyecto().getIdProyectoPadre().getNombre());
                        correoNuevoProyectoHijo.add(new Mail(proyectoDTO.getProyecto().getIdProyectoPadre().getResponsableCM().getEmail(), "", texto_subject, texto_body));
                        mapaCorreos.put("cambiosProyectoPadreHijo",correoNuevoProyectoHijo);
                    }
             }
             else {
                    List <Mail> correoProyectoCambiaPadre= new ArrayList<>();
                    //Envío mail a Responsable Comercial al modificar un proyecto cambiando de padre
                    if(!proyectoPadreBDD.getIdProyecto().equals(proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto()) &&
                            proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto() != 0){
                        log.info("[{}] - saveAllProyecto - Creando Mail para el responsable comercial para notificar cambios en proyecto Padre/hijo", trid);

                        String texto_subject = String.format(MailConstants.ASOCIACION_HIJO_SUBJECT,proyectoDTO.getProyecto().getIdProyecto(),
                                proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto());
                        String texto_body = String.format(MailConstants.ASOCIACION_HIJO_BODY,proyectoDTO.getProyecto().getIdProyecto(),
                                proyectoDTO.getProyecto().getNombre(),
                                proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto(),
                                proyectoDTO.getProyecto().getIdProyectoPadre().getNombre());

                        correoProyectoCambiaPadre.add(new Mail(proyectoDTO.getProyecto().getIdProyectoPadre().getResponsableCM().getEmail(), "", texto_subject, texto_body));
                    }
                    //Envío mail Responsable Comercial al modificar un proyecto desasignando el padre
                    if(!proyectoPadreBDD.getIdProyecto().equals(proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto()) && proyectoPadreBDD.getIdProyecto() != 0){
                        log.info("[{}] - saveAllProyecto - Creando Mail para el responsable comercial para notificar desasignacion del proyecto padre", trid);
                        String texto_subject = String.format(MailConstants.DESASOCIACION_HIJO_SUBJECT,proyectoPadreBDD.getIdProyecto(),
                                proyectoDTO.getProyecto().getIdProyectoPadre().getIdProyecto());
                        String texto_body = String.format(MailConstants.DESASOCIACION_HIJO_BODY,proyectoDTO.getProyecto().getIdProyecto(),
                                proyectoDTO.getProyecto().getNombre(),
                                proyectoPadreBDD.getIdProyecto(),
                                proyectoPadreBDD.getNombre());

                        correoProyectoCambiaPadre.add(new Mail(proyectoPadreBDD.getResponsableCM().getEmail(), "", texto_subject, texto_body));
                    }
                    mapaCorreos.put("cambiosProyectoPadreHijo",correoProyectoCambiaPadre);
                }
            }
            String stringBuilder = "proyecto: " + proyectoDTO.getProyecto().getIdProyecto() + "\n";
            log.info(stringBuilder);
            sendMailsSaveAllProyecto(mapaCorreos);

            log.info("[{}] {} - saveAllProyecto - OK", trid, RequestMethod.POST);
            log.info("[{}] {} - saveAllProyecto - Fin del guardado de proyecto", trid, RequestMethod.POST);
            return new ResponseEntity<>(HttpStatus.OK);
    }

    // Validar  que el usuario tenga permisos
    private void validarPermisosEmpleado (PrProyectos proyecto) throws IntranetException {
        log.info("[{}]  - validarPermisosEmpleado");
        EmEmpleados empleado = SecurityUtils.getCurrentUser();


        if ((!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))) && (!empleado.getAuthorities().contains(new Authority("ROLE_DIRECTOR"))) && (!proyecto.getResponsableCM().getIdEmpleado().equals(empleado.getIdEmpleado())) && (!proyecto.getResponsablePR().getIdEmpleado().equals(empleado.getIdEmpleado()))) {
            log.error("[{}] Los estados de Rentabilidad solo pueden ser editados por el responsable comercial del  proyecto o Administracion {}", IntranetException.class.getSimpleName());
            throw new IntranetInvalidParamException("No tiene los permisos requeridos para cambiar el RT un proyecto en curso");
        }
    }

    /** Guardar o modificar los datos del contenedor principal de proyecto
     * @param proyecto proyecto a guardar
     * @return boolean que einforma si se ha guardado correctamente
     * @throws URISyntaxException Excepción probocada por la creación de la URL de la respuesta
     */
    private boolean saveOrUpdateProyecto(PrProyectos proyecto) throws Exception {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}]- saveOrUpdateProyecto - Iniciando Guardado de Proyecto", trid);

        Long idProyecto= null;
        ResponseEntity responseProyecto;
        if(proyecto.getFechaAlta() == null){
            try {
                responseProyecto = setContrato(proyecto);
                PrProyectos pr2 = (PrProyectos) responseProyecto.getBody();
                idProyecto = pr2.getIdProyecto().longValue();
                proyecto.setId((pr2.getIdProyecto()));
            } catch (Exception e) {
                log.error("error al crear el proyecto {}", proyecto.getIdProyecto());
                log.error(e.getMessage());
                throw e;
            }
        } else {
            try {
                responseProyecto = updateProyecto(proyecto);
            } catch (Exception e) {
                log.error("error al modificar el proyecto {}", proyecto.getIdProyecto());
                log.error(e.getMessage());
                throw e;
            }
        }

        if (responseProyecto.getStatusCode().equals(HttpStatus.OK) || responseProyecto.getStatusCode().equals(HttpStatus.CREATED)){
            log.info("proyecto {} guardado correctamente", proyecto.getIdProyecto());

            // Si el guardado del proyecto es correcto actualizamos las fechas del proyecto padre
            ResponseEntity responseGarantia = updateFechasProyectoPadre(proyecto);
            if(responseGarantia.getStatusCode().equals(HttpStatus.OK)) {
                log.info("Se ha comprobado y/o actualizado la fecha de garantia del proyecto padre correctamente");
            }
            else{
                log.info("Algo fallo al actualizar las fechas del proyecto padre ");
            }
            return true;
        } else {
            return false;
        }
    }


    /**
     * Create a new proyect.
     * @param proyecto the new proyect to create
     * @return the ResponseEntity with status 201 (Created) and with body the new proyect,
     * or with status 400 (Bad Request) if the proyect has already an ID
     */
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.JEFE_PROYECTO+ "," + AuthoritiesConstants.DIRECTOR+ "," + AuthoritiesConstants.ADMINIQA+ "')")
    public ResponseEntity<PrProyectos> setContrato(@RequestBody PrProyectos proyecto) throws URISyntaxException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}]- setContrato", trid);


        try {
            EmEmpleados empleado = SecurityUtils.getCurrentUser();
            if (empleado == null) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
        } catch (Exception e) {
            log.error(e);
        }

        PrProyectos aux = null;
        if (proyecto.getNombre() != null) {
//            aux = proyectoRepository.findByDescripcionLike(proyecto.getNombre());
        }

        if (proyecto.getNombre() == null || aux != null) {
            return ResponseEntity.status(409)
                    .headers(HeaderUtil.createFailureAlert(IntranetGlobalDefinitions.PROYECTORESOURCE_ENTITY_NAME, IntranetGlobalDefinitions.PROYECTORESOURCE_ERROR_KEY_DESCRIPCION_NULL, IntranetGlobalDefinitions.PROYECTORESOURCE_ERROR_MESSAGE_DESCRIPCION_EXISTS))
                    .body(null);
        }
        PrProyectos result = proyectoRepository.save(proyecto);
        try {
            if (result.getNombre().equals(proyecto.getNombre()))
                log.info("Se ha guardado el proyecto {} por {} correctamente.", proyecto.getNombre(), proyecto.getIdCiaUsuarioAlta());
        } catch (NullPointerException npe) {
            log.error("Error");
        } catch (Exception e) {
            log.error("Error al guardar el proyecto {}.", proyecto.getNombre());
        }


        return ResponseEntity.created(new URI("/api/proyecto/" + result.getIdProyecto()))
                .headers(HeaderUtil.createEntityCreationAlert(IntranetGlobalDefinitions.PROYECTORESOURCE_ENTITY_NAME, result.getIdProyecto().toString()))
                .body(result);
    }

    /**
     * Updates an existing proyecto.
     * @param proyecto the proyecto types to update
     * @return the ResponseEntity with status 200 (OK) and with body the updated proyecto,
     * or with status 400 (Bad Request) if the proyecto is not valid,
     * or with status 500 (Internal Server Error) if the tiposActividad couldnt be updated
     */
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.JEFE_PROYECTO+ "," + AuthoritiesConstants.DIRECTOR+ "," + AuthoritiesConstants.ADMINIQA+ "')")
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<PrProyectos> updateProyecto(@RequestBody PrProyectos proyecto) throws Exception {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}]- updateProyecto", trid);

        String uri = "/proyecto";
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.setLocation(new URI(uri));
        responseHeaders.add("Estado_Subida", "");

        PrProyectos aux = null;
        //Busca si hay un proyecto ya creado con la misma descripcion y lo guarda en el caso de encontrarlo en aux
        if (proyecto.getNombre() != null) {
//            aux = proyectoRepository.findByDescripcionLike(proyecto.getNombre());

        }
        //Si coincide el id de aux y el del proyecto que viene por parametro es ok ya que debe coincidir la descriocion
        //y por lo tanto no se esta intentando modificar a un nombre de proyecto ya existente
        if (aux != null && (!aux.getIdProyecto().equals(proyecto.getIdProyecto()))) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        if(aux==null){
            aux=proyectoRepository.findById(proyecto.getIdProyecto()).orElse(null);
        }

        log.debug("[{}] - REST request to update Proyecto : {}", trid, proyecto.getNombre());

        PrProyectos proyectoEnBDD = proyectoRepository.findById(proyecto.getIdProyecto()).orElse(null);
        List<Ofertas> tieneOfertaAsociada = ofertasRepository.findByProyecto(proyecto.getIdProyecto());

        boolean enviarCorreoAlManager = false;
        if (null != proyectoEnBDD.getFechaFin()) {
            //enviarCorreoAlManager = proyecto.getResponsableCM() != null && (proyectoEnBDD.getFechaFin().compareTo(proyecto.getFechaFin()) < 0) && (proyectoEnBDD.getEstadoproyecto() = 351 && proyecto.getEstadoproyecto().getIdEstadosProyecto() != 351);
        }

        if ((!tieneOfertaAsociada.isEmpty() && null != proyectoEnBDD.getNombre()
                && null != proyecto.getNombre() && null != proyectoEnBDD.getCliente().getNombre()
                && null != proyecto.getCliente().getNombre()) && (
                !proyectoEnBDD.getNombre().equals(proyecto.getNombre())
                        || !proyectoEnBDD.getCliente().getNombre().equals(proyecto.getCliente().getNombre()))) {

            try {
                log.debug("[{}] - está intentando modificar la oferta del proyecto {}", trid, proyecto.getNombre());
                PathCreator.updatePath(proyecto, proyectoEnBDD, ofertasRepository);
            } catch (Exception e) {
                responseHeaders.clear();
                responseHeaders.add("Estado_Subida", HttpHeaders.WARNING);
                responseHeaders.set(HttpHeaders.WARNING, "No se ha podido actualizar la oferta");
                return new ResponseEntity<>(proyecto, responseHeaders, HttpStatus.CONFLICT);
            }
        }

        if (proyecto.getUnidadEjecucion() != null && proyecto.getUnidadEjecucion().getIdUnidadEjecucion() == null) {
            proyecto.setUnidadEjecucion(null);
        }

        if (proyecto.getLugar() == null) {
            proyecto.setLugar(null);
        }

        if (proyecto.getTipoproyecto() != null && proyecto.getTipoproyecto().getIdTipoProyecto() == null) {
            proyecto.setTipoproyecto(null);
        }

        if (proyecto.getIdProyectoPadre() != null && proyecto.getIdProyectoPadre().getIdProyecto() == null) {
            proyecto.setProyectopadre(null);
        }

        proyecto.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
        if(aux!=null){
            if(aux.getIdCiaUsuarioAlta()!=null){
                proyecto.setIdCiaUsuarioAlta(aux.getIdCiaUsuarioAlta());
            }
        }
        //       proyecto.setFmodi(new Date(Calendar.getInstance().getTimeInMillis()));
        PrProyectos result = new PrProyectos();

        try {
            result = proyectoRepository.saveAndFlush(proyecto);

            /* Notificacion de actualizacion de proyecto*/

            if (enviarCorreoAlManager) {
                List<String> emails = new ArrayList<>();
                emails.add(proyecto.getResponsableCM().getEmail());
                // TODO: Cambiar cuando se termine el refactor de alarmas
                //alarmaEventoManager.trigger(TipoEvento.MODIF_PROYECTO, emails, null, proyecto, null, null, SecurityUtils.getCurrentUserLogin());
            }

            log.info("[{}] - El proyecto {} - {}, se ha guardado correctamente.",trid, result.getIdProyecto(), result.getNombre());
        } catch (Exception e) {
            log.info("[{}] - El proyecto NO se ha guardado correctamente.\n{}",trid, e.getMessage());
        }
        return ResponseEntity.ok()
                .headers(HeaderUtil.createEntityUpdateAlert(IntranetGlobalDefinitions.PROYECTORESOURCE_ENTITY_NAME, result.getIdProyecto().toString()))
                .body(result);
    }

    /** Este metodo actualiza las fechas del proyecto padre con las del hijo (se pide confirmacion en front)
     * y de ser asi la actualiza
     * @param proyecto - el proyecto que se ha modificado o guardado
     * @return responseEntity del estado
     */
    private ResponseEntity updateFechasProyectoPadre(PrProyectos proyecto) throws Exception {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}]- updateFechasProyectoPadre", trid);

        int userIdCia = SecurityUtils.getCurrentUserUidCia();
        try {
            boolean esPadre = proyectoRepository.isProyectFather(proyecto.getIdProyecto());
            if (proyecto.getFechaGarantia() != null || proyecto.getFechaInicio() != null || proyecto.getFechaFin() != null) {
                if (!esPadre) {
                    // Si el proyecto no es padre toca actualizar las fechas de  de su padre (si tiene padre)
                    if (proyecto.getIdProyectoPadre() != null) {
                        if (proyecto.getIdProyectoPadre().getIdProyecto() != 0) {
                            PrProyectos proyectoPadre = proyecto.getIdProyectoPadre();

                            // Fecha de garantia
                            if(proyecto.getFechaFin()!=null){
                                if (proyectoPadre.getFechaGarantia() != null) {
                                    if (proyectoPadre.getFechaGarantia().before(proyecto.getFechaGarantia())) {
                                        proyectoPadre.setFechaGarantia(proyecto.getFechaGarantia());
                                    }
                                }
                                else {
                                    proyectoPadre.setFechaGarantia(proyecto.getFechaGarantia());
                                }
                            }

                            // Fecha Fin
                            if (proyectoPadre.getFechaFin() != null && proyecto.getFechaFin()!=null) {
                                if (proyectoPadre.getFechaFin().before(proyecto.getFechaFin())) {
                                    proyectoPadre.setFechaFin(proyecto.getFechaFin());
                                }
                            }
                            proyectoRepository.save(proyectoPadre);
                        }
                    }
                }
            }
        }catch (Exception e){
            log.error("[{}] - Error al intentar actualizar las fechas del proyecto padre. (ID Usuario:"+userIdCia+", Proyecto:"+proyecto.getIdProyecto()+" )",trid);
            e.printStackTrace();
            return new ResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity(HttpStatus.OK);
    }
    /**
     * Este metodo se utiliza para mandar los correos necesarios despues de terminar el guardado sin fallos
     * */
    public void sendMailsSaveAllProyecto( HashMap<String, List<Mail>> mapacorreos) throws Exception {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - sendMailsSaveAllProyecto", trid);
        try{
            List<Mail> equipoTrabajo = mapacorreos.get("equipoTrabajo");
            List<Mail> estadosRentabilidad = mapacorreos.get("EstadosRentabilidad");
            List<Mail> ampliarPresupuesto = mapacorreos.get("AmpliarPresupuesto");
            List<Mail> cambiosProyectoPadreHijo = mapacorreos.get("cambiosProyectoPadreHijo");
            List<Mail> correoGestorDocumental = mapacorreos.get("correoGestorDocumental");
            List<Mail> correoPadre = mapacorreos.get("RentabilidadFinalPadre");

            // Mail equipo de trabajo
            if(equipoTrabajo!=null) {
                if (!equipoTrabajo.isEmpty()) {
                    log.debug("[{}] - sendMailsSaveAllProyecto - Enviando correo al equipo de trabajo del proyecto", trid);
                    for (Mail aux : equipoTrabajo) {
                        mailSender.send(aux.getTo(), aux.getCc(), aux.getSubject(), aux.getBody());
                    }
                }
            }

            // Mail EstadosRentabilidad
            if(estadosRentabilidad!=null) {
                if(!estadosRentabilidad.isEmpty()){
                    log.debug("[{}] - sendMailsSaveAllProyecto - Enviando correo sobre estados rentabilidad del proyecto", trid);
                    for(Mail aux: estadosRentabilidad){
                        mailSender.send(aux.getTo(),aux.getCc(),aux.getSubject(),aux.getBody());
                    }
                }
            }

            //Mail Rentabilidad Final Padre
            if(correoPadre!=null){
                if(!correoPadre.isEmpty()){
                    log.debug("[{}] - sendMailsSaveAllProyecto - Enviando correo sobre rentabilidad del proyecto padre", trid);
                    for(Mail aux: correoPadre){
                        mailSender.send(aux.getTo(),aux.getCc(),aux.getSubject(),aux.getBody());
                    }
                }
            }

            // Mail EstadosRentabilidad
            if(ampliarPresupuesto!=null) {
                if (!ampliarPresupuesto.isEmpty()) {
                    log.debug("[{}] - sendMailsSaveAllProyecto - Enviando correo sobre ampliacion del presupuesto", trid);
                    for (Mail aux : ampliarPresupuesto) {
                        mailSender.send(aux.getTo(), aux.getCc(), aux.getSubject(), aux.getBody());
                    }
                }
            }

            // Mail nuevoProyectoHijo
            if(cambiosProyectoPadreHijo!=null) {
                if (!cambiosProyectoPadreHijo.isEmpty()) {
                    log.debug("[{}] - sendMailsSaveAllProyecto - Enviando correo sobre cambios Proyecto Padre/hijo", trid);
                    for (Mail aux : cambiosProyectoPadreHijo) {
                        mailSender.send(aux.getTo(), aux.getCc(), aux.getSubject(), aux.getBody());
                    }
                }
            }

            // Mail Gestor documental
            if(correoGestorDocumental!=null) {
                if (!correoGestorDocumental.isEmpty()) {
                    log.debug("[{}] - sendMailsSaveAllProyecto - Enviando correo a interno sobre el gestor documental del proyecto", trid);
                    for (Mail aux : correoGestorDocumental) {
                        mailSender.send(aux.getTo(), aux.getCcArray(), aux.getSubject(), aux.getBody());
                    }
                }
            }


        } catch (Exception e) {
            errorLog.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
            log.info("[{}] - sendMailsSaveAllProyecto - Error al enviar Correos", trid);
            log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException("Error al enviar los correos al finalizar el guardado del  proyecto. El Proyecto no se ha guardado. Reporte la Incidencia");
        }

    }

    /** Inserta los ficheros de las ofertas en un mapa para su posterior guardado
     * @return Map<String, MultipartFile> con los ficheros añadidos
     */
    private Map<String, MultipartFile> createMapOfertas(Map<String, MultipartFile> fileMap, List<Ofertas> ofertas, PanelProyectoDTO proyectoDTO){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - createMapOfertas", trid);

        Map<String, MultipartFile> result = new HashMap<>();
        if(!ofertas.isEmpty()){
            for (Ofertas oferta : ofertas){
                for (String key : fileMap.keySet()){
                    MultipartFile file = fileMap.get(key);
                    String[] pathsURL = oferta.getURL().split("@@@");
                    pathsURL[0]=proyectoDTO.getProyecto().getIdProyecto().toString();
                    String fileName = pathsURL[3];
                    if(file.getOriginalFilename().equals(fileName)){
                        result.put(oferta.getURL(), file);
                    }
                }
            }
        }
        return result;
    }

    /** Añadir o eliminar validadores al proyecto
     * @param newValidadores validadores a añadir
     * @param deleteValidadores validadores a eliminar
     */
    public void saveOrDeleteValidadores(List<PrValidadores> newValidadores, List<PrValidadores> deleteValidadores, PanelProyectoDTO proyectoDTO) throws Exception{
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - saveOrDeleteValidadores", trid);

        ResponseEntity responseProyecto = new ResponseEntity(HttpStatus.OK);
        if(!newValidadores.isEmpty()){
            for (int i =0; i<newValidadores.size();i++){
                EquipoTrabajoId empleadosProyectoId = new EquipoTrabajoId();
                empleadosProyectoId.setEmpleado(newValidadores.get(i).getEpid().getEmpleado());
                empleadosProyectoId.setProyecto(proyectoDTO.getProyecto());
                newValidadores.get(i).setEpid(empleadosProyectoId);
            }
            try{
                ValidadoresService.setValidador(newValidadores,trid);
            } catch(Exception e){
                throw new IntranetException(ErroresEnum.projecValidadoresGeneralError);
            }
        }

        if(!deleteValidadores.isEmpty()){
            try{
                ValidadoresService.deleteValidadores(deleteValidadores,trid);
            } catch(Exception e){
                log.info("error al eliminar validadores");
                throw new IntranetException(ErroresEnum.projecValidadoresGeneralError);
            }
        }
    }


    /** Este metodo se usa para obtener la lista de estados a los que el proyecto puede avanzar dependiendo del estado actual*/
    public List<Integer> getSiguienteEstadoByEstadoActual(int estadoActualProyecto)
    {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getSiguienteEstadoByEstadoActual", trid);

        TransicionEstadosProyectoOnStartupCache ctTransicionEstadosProyectoCache = TransicionEstadosProyectoOnStartupCache.getInstance();

        return ctTransicionEstadosProyectoCache.getAllCtTransicionEstadosProyectoEstadoSiguienteById(estadoActualProyecto);
    }

    /** Metodo que elimina los datos de rentabilidad de la tabla ejecucion de la base de datos*/
    public ResponseEntity<?> deleteEjecuciones(long idP, List<RtEjecuciones> datosEjecucionEliminar){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - deleteEjecuciones", trid);

        int idProyecto = (int)idP;
        for(RtEjecuciones r : datosEjecucionEliminar){
            Date mes = r.getMes();
            int idCalculo = r.getIdTipoCalculoRentabilidad();
            try{
                rtEjecucionesRepository.delete(idProyecto,idCalculo,mes);
            } catch (Exception e) {
                log.error(e);
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }
    /** Metodo que comprueba si un proyecto tiene empleados que son analistas en el equipo de trabajo o horas imputadas por analistas a dicho proyecto (sin estar asignado) */
    public boolean projectWithAnalysts(Integer idP, List<Integer> puestosAnalysts){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - projectWithAnalysts", trid);

        boolean hasAnalysts = false;
        boolean projectWithAnalysts = equiposTrabajoRepository.areAnalystsInProject(puestosAnalysts, idP);

        //boolean iaProjectWithAnalysts = imputacionHorasRepository.areAnalystsInProject(puestosAnalysts, idP);

        //if(projectWithAnalysts || iaProjectWithAnalysts){
          //  hasAnalysts = true;
        //}

        return hasAnalysts;
    }

    /** Crea el bean con los datos de guardado de proyecto extrayendolos de la request que llega del front
     * @param request Petición con los datos a traducir
     * @return DTO con los datos de la petición
     */
    public PanelProyectoDTO createDTO (HttpServletRequest request){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - createDTO", trid);
        log.debug("Traduciendo petición");
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(RtEjecuciones.class, new RentabilidadEjecucionAdapter())
                .registerTypeAdapter(java.util.Date.class, new DateTimeAdapter())
                .registerTypeAdapter(Date.class, new DateTimeAdapterSQL())
                .create();
        MultipartHttpServletRequest multiPartRequest = (MultipartHttpServletRequest) request;
        PanelProyectoDTO panelProyectoDTO;
        panelProyectoDTO = gson.fromJson(multiPartRequest.getParameter("data"), PanelProyectoDTO.class);
        panelProyectoDTO.setEquipo(gson.fromJson(panelProyectoDTO.getEquipoJson(), Map.class));
        Map<String, MultipartFile> files = multiPartRequest.getFileMap();
        panelProyectoDTO.setPedidosNuevos(insertnewPedidos(files, panelProyectoDTO).getPedidosNuevos());
        panelProyectoDTO.setPedidosEditados(insertUpdatedPedidos(files, panelProyectoDTO).getPedidosEditados());
        return panelProyectoDTO;
    }

    /** Inserta los nuevos pedidos en el DTO
     * @param fileMap mapa con los ficheros a añadir
     * @param proyectoDTO DTO al que añadir los ficheros
     * @return PanelProyectoDTO con los ficheros añadidos
     */
    private PanelProyectoDTO insertnewPedidos(Map<String, MultipartFile> fileMap, PanelProyectoDTO proyectoDTO){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - insertnewPedidos", trid);

        if(!proyectoDTO.getPedidosNuevos().isEmpty()){
            for (PedidoDTO pedido : proyectoDTO.getPedidosNuevos()){
                for (Long i = 0L; fileMap.containsKey("newPedidos" + i); i++){
                    MultipartFile file = fileMap.get("newPedidos" + i);
                    if(file.getOriginalFilename().equals(pedido.getNombreFichero())){
                        pedido.setFile(file);
                    }
                }
            }
        }

        return proyectoDTO;
    }

    /** Inserta los pedidos modificados en el DTO
     * @param fileMap mapa con los ficheros a añadir
     * @param proyectoDTO DTO al que añadir los ficheros
     * @return PanelProyectoDTO con los ficheros añadidos
     */
    private PanelProyectoDTO insertUpdatedPedidos(Map<String, MultipartFile> fileMap, PanelProyectoDTO proyectoDTO){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - insertUpdatedPedidos", trid);

        if(!proyectoDTO.getPedidosEditados().isEmpty()){
            for (PedidoDTO pedido : proyectoDTO.getPedidosEditados()){
                for (int i = 0; fileMap.containsKey("updatePedidos" + i); i++){
                    MultipartFile file = fileMap.get("updatePedidos" + i);
                    if(file.getOriginalFilename().equals(pedido.getNombreFichero())){
                        pedido.setFile(file);
                    }
                }
            }
        }

        return proyectoDTO;
    }

    public List <Mail> CrearCorreoGestorDocumental(PanelProyectoDTO proyectoDTO ) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - CrearCorreoGestorDocumental", trid);
        log.info("[{}] {} - saveAllProyecto - Creando correo del tipo de Gestor Documental", trid, RequestMethod.POST);
        List <Mail> correosGestorDocumental = new ArrayList<>();

        String[] correoRCyRTyDirector = new String[3];
        EmEmpleados empleadoRT = empleadoRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getResponsablePR().getIdCiaEmpleado());
        EmEmpleados empleadoRC = empleadoRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getResponsableCM().getIdCiaEmpleado());
        EmEmpleados empleadoDirectorProyecto =empleadoRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getUnidadEjecucion().getIdCiaDirector().intValue());


        String projectLeader = proyectoDTO.getProyecto().getResponsablePR().getNombre() + " " +
                proyectoDTO.getProyecto().getResponsablePR().getPrimerApellido() + " " +
                proyectoDTO.getProyecto().getResponsablePR().getSegundoApellido();

        String projectLeaderconTAMYPM = getTAMYPM(proyectoDTO, projectLeader);

        correoRCyRTyDirector[0] = empleadoRT.getEmail();
        correoRCyRTyDirector[1] = empleadoRC.getEmail();
        correoRCyRTyDirector[2] = empleadoDirectorProyecto.getEmail();

        String teamCorreo = obtenerStringTeamCorreo(proyectoDTO, empleadoRT);
        String textoSubject = String.format(MailConstants.GESTOR_DOCUMENTAL_SUBJECT,proyectoDTO.getProyecto().getIdProyecto(),
                proyectoDTO.getProyecto().getNombre());
        String textoBody = String.format(MailConstants.GESTOR_DOCUMENTAL_BODY, proyectoDTO.getProyecto().getIdProyecto(),
                proyectoDTO.getProyecto().getNombre(), proyectoDTO.getProyecto().getResponsableCM().getNombre(),
                proyectoDTO.getProyecto().getResponsableCM().getPrimerApellido(), proyectoDTO.getProyecto().getResponsableCM().getSegundoApellido(),
                projectLeaderconTAMYPM, teamCorreo);

        correosGestorDocumental.add(new Mail(env.getProperty(MailConstants.CORREO_INTERNO), correoRCyRTyDirector, textoSubject, textoBody));
        return  correosGestorDocumental;
    }

    /**
     * Método que devuelve un string compuesto por los nombres de toso los componentes de un equipo dde un proyecto
     * @param proyectoDTO
     * @return String teamProyecto
     */
    private String obtenerStringTeamCorreo(PanelProyectoDTO proyectoDTO, EmEmpleados empleadoRT)
    {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - obtenerStringTeamCorreo", trid);

        String teamProyecto = "";
        Collection<List<String>> listaEmpleados = proyectoDTO.getEquipo().values();
        for(List<String> empleado: listaEmpleados) {
            for(String empleado2: empleado) {
                if(!empleado2.equals(empleadoRT.getIdEmpleado().toString()))
                {
                    if(empleado.get((empleado.size()-1)).equals(empleado2)) {
                        EmEmpleados empleadoProyecto = empleadoRepository.findByIdCiaEmpleado(Integer.parseInt(empleado2));
                        teamProyecto = teamProyecto + empleadoProyecto.getNombre() + " " + empleadoProyecto.getPrimerApellido() + " " + empleadoProyecto.getSegundoApellido() + ".";
                    }else{
                        EmEmpleados empleadoProyecto = empleadoRepository.findByIdCiaEmpleado(Integer.parseInt(empleado2));
                        teamProyecto = teamProyecto + empleadoProyecto.getNombre() + " " + empleadoProyecto.getPrimerApellido() + " " + empleadoProyecto.getSegundoApellido() + ", ";
                    }
                }
            }
        }
        return teamProyecto;
    }
    /**
     * Método que devuelve el String formado por el PL, TAM y PM de un proyecto para enviarlo en el correo de solicitud de carpeta en Drive
     * @param proyectoDTO
     * @param projectLeader
     * @return
     * @throws IntranetException
     */
    private String getTAMYPM(PanelProyectoDTO proyectoDTO, String projectLeader) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getTAMYPM", trid);

        List<EmEmpleados> empleadoPM = empleadoRepository.getPMProyecto(proyectoDTO.getProyecto().getIdProyecto());
        List<EmEmpleados> empleadoTAM = empleadoRepository.getTAMProyecto(proyectoDTO.getProyecto().getIdProyecto());

        if(empleadoPM.size() <=1 || empleadoTAM.size() <=1) {
            if (empleadoTAM != null && empleadoTAM.size() != 0) {
                projectLeader = projectLeader + ", " + empleadoTAM.get(0).getNombre() + " " + empleadoTAM.get(0).getPrimerApellido() + " " + empleadoTAM.get(0).getSegundoApellido();
            }

            if (empleadoPM != null && empleadoPM.size() != 0) {
                projectLeader = projectLeader + ", " + empleadoPM.get(0).getNombre() + " " + empleadoPM.get(0).getPrimerApellido() + " " + empleadoPM.get(0).getSegundoApellido();
            }

            return projectLeader;
        }else{
            log.error("Devuelve más de un TAM o PM por proyecto");
            throw new IntranetException("Error al enviar correo de solicitud de carpeta en Drive. El proyecto no se ha guardado. Reporte la Incidencia");
        }

    }

    public JSONObject getProjectFamilyInfo(PrProyectos proyecto) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - getProjectFamilyInfo", trid);

        // Fecha de Garantia

        // Proyecto Padre:
        // Si se modifica la fecha de garantía del padre (Que no sea el 0) se debe validar que sea mayor o igual a la mayor fecha
        // de garantía de sus hijos. En caso contrario mostrar un mensaje al usuario de error.

        // Proyecto hijo:
        // Cuando se introduzca una fecha de garantía en proyecto hijo que sea mayor a la informada en el padre,
        // se pedirá confirmación al guardar los datos del hijo para avisar que se va actualizar la fecha de garantía del padre.

        // Fecha Inicio
        // Proyecto hijo
        // La fecha de inicio de un hijo no puede ser menor a la fecha de inicio de un proyecto padre
        // Proyecto padre
        // la fecha de inicio =< a la fecha de inicio menor de todos sus hijos.**

        // Fecha Fin

        // Proyecto Hijo
        // Si la fecha fin de un proyecto padre es mayor que la fecha fin de un hijo pedir confirmacion para actualizar tambien la del padre
        // Proyecto Padre
        // fecha fin padre >= a la fecha fin mayor de todos sus hijos

        HashMap<String, Object> objetoRespuesta = new HashMap<>();
        boolean esPadre = proyectoRepository.isProyectFather(proyecto.getIdProyecto());
        boolean esHijo = proyectoRepository.isProyectHijo(proyecto.getIdProyecto());
        if (proyecto.getIdProyecto() != null || proyecto.getIdProyectoPadre() != null) {
            if (esPadre) {
                if (proyecto.getIdProyecto() != 0) {
                    objetoRespuesta.put("EsPadre", true);
                    objetoRespuesta.put("EsHijo", false);

                    // Como es un proyecto padre tendra una lista de proyectos hijos, miramos cual tiene mayor fecha garantia,
                    // fecha inicio y fecha fin
                    List<PrProyectos> listaProyectosHijos = proyectoRepository.getProyectosHijosCompletos(proyecto.getIdProyecto());
                    if (!listaProyectosHijos.isEmpty()) {

                        Date greatterDateFechaGarantia = new Date(0); // Mayor fecha de Garantia entre los hijos
                        Date smallerDateFechaInicio = new Date(64060588800000L);    // Menor fecha de Inicio entre los hijos
                        Date greatterDateFechaFin = new Date(0);      // Mayor fecha de Fin entre los hijos
                        String iDgreatterDateFechaGarantia = "";     // Id del proyecto con mayor fecha de garantia entre los hijos
                        String iDsmallerDateFechaInicio = "";        // Id del proyecto con menor fecha de inicio entre los hijos
                        String iDgreatterDateFechaFin = "";          // Id del proyecto con Mayor fecha de Fin entre los hijos

                        for (PrProyectos proyectoAux : listaProyectosHijos) {
                            if (proyectoAux.getFechaGarantia() != null) {
                                if (greatterDateFechaGarantia.before(proyectoAux.getFechaGarantia())) {
                                    greatterDateFechaGarantia = proyectoAux.getFechaGarantia();
                                    iDgreatterDateFechaGarantia = String.valueOf(proyectoAux.getIdProyecto());
                                }
                            }
                            if (proyectoAux.getFechaInicio() != null) {
                                if (smallerDateFechaInicio.after(proyectoAux.getFechaInicio())) {
                                    smallerDateFechaInicio = proyectoAux.getFechaInicio();
                                    iDsmallerDateFechaInicio = String.valueOf(proyectoAux.getIdProyecto());
                                }
                            }
                            if (proyectoAux.getFechaFin() != null) {
                                if (greatterDateFechaFin.before(proyectoAux.getFechaFin())) {
                                    greatterDateFechaFin = proyectoAux.getFechaFin();
                                    iDgreatterDateFechaFin = String.valueOf(proyectoAux.getIdProyecto());
                                }
                            }
                        }
                        // Añadimos los campos al json
                        if (!(greatterDateFechaGarantia.equals(new Date((0))))) {
                            objetoRespuesta.put("fechaGarantiaMaxHijos", greatterDateFechaGarantia);     // Mayor fecha de garantia de sus hijos
                            objetoRespuesta.put("fechaGarantiaIDMaxHijo", iDgreatterDateFechaGarantia);   // ID hijo con Mayor fecha de garantia
                        }
                        if (!(smallerDateFechaInicio.equals(new Date((0))))) {
                            objetoRespuesta.put("fechaInicioMinHijos", smallerDateFechaInicio);         // Mayor fecha de Inicio de sus hijos
                            objetoRespuesta.put("fechaInicioMinIDHijos", iDsmallerDateFechaInicio);      //  ID hijo con menor fecha de Inicio
                        }
                        if (!(greatterDateFechaFin.equals(new Date((0))))) {
                            objetoRespuesta.put("fechaFinMaxHijos", greatterDateFechaFin);              // Mayor fecha de Fin de sus hijos
                            objetoRespuesta.put("fechaFinMaxIDHijos", iDgreatterDateFechaFin);          // ID hijo con Mayor fecha de Fin
                        }
                    }
                }
            } else if ((esHijo) || (proyecto.getIdProyectoPadre() != null)) {
                if (proyecto.getIdProyectoPadre().getIdProyecto() != 0) {
                    objetoRespuesta.put("EsPadre", false);
                    objetoRespuesta.put("EsHijo", true);

                    //Como es hijo devolvemos los datos del Padre
                    objetoRespuesta.put("iDpadre", proyecto.getIdProyectoPadre().getIdProyecto()); // id del Padre
                    objetoRespuesta.put("fechaGarantiaPadre", proyecto.getIdProyectoPadre().getFechaGarantia()); // Fecha Garantia del Padre
                    objetoRespuesta.put("fechaInicioPadre", proyecto.getIdProyectoPadre().getFechaInicio()); // Fecha Inicio del Padre
                    objetoRespuesta.put("fechaFinPadre", proyecto.getIdProyectoPadre().getFechaFin()); // Fecha Fin del Padre

                    // Devolvemos los datos de fechas de bbdd por si el proyecto se ha editado paralelamente
                    PrProyectos proyectoGuardado = proyectoRepository.findProyectoById(proyecto.getIdProyecto());
                    if(proyectoGuardado!=null) {
                        if (proyectoGuardado.getFechaGarantia() != null) {
                            objetoRespuesta.put("fechaGarantiaBBDD", proyectoGuardado.getFechaGarantia()); // Fecha Garantia bbdd
                        }
                        if (proyectoGuardado.getFechaInicio() != null) {
                            objetoRespuesta.put("fechaInicioBBDD", proyectoGuardado.getFechaInicio()); // Fecha Inicio bbdd
                        }
                        if (proyectoGuardado.getFechaFin() != null) {
                            objetoRespuesta.put("fechaFinBBDD", proyectoGuardado.getFechaFin()); // Fecha Fin bbdd
                        }
                    }
                    else{
                        objetoRespuesta.put("fechaFinBBDD", proyecto.getIdProyectoPadre().getFechaFin());
                        objetoRespuesta.put("fechaInicioBBDD",  proyecto.getIdProyectoPadre().getFechaInicio());
                        objetoRespuesta.put("fechaGarantiaBBDD", proyecto.getIdProyectoPadre().getFechaGarantia());
                    }
                }
            } else { // si no es padre ni es hijo
                objetoRespuesta.put("EsPadre", false);
                objetoRespuesta.put("EsHijo", false);
            }
        }
        JSONObject json = new JSONObject(objetoRespuesta);
        return json;
    }// Fin del metodo

    /**
     *  Devuelve el proyecto por id
     * @param id id del proyecto
     * @return devuelve el proyecto
     */
    public PrProyectos findById(Integer id){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - findById", trid);
        return proyectoRepository.findById(id).orElse(null);
    }

    /**
     *  Creamos un DTO para devolver todos los datos necesario para la edicion del panel de proyecto
     * @param idProyecto - id del proyecto que se esta editando
     * @return Bean con los datos del contenedor de proyecto para ese proyecto
     * */
    public PanelProyectoDTO createDTOEditPanelProyeto(Integer idProyecto) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - createDTOEditPanelProyeto", trid);
        PanelProyectoDTO panelProyectoDTO = new PanelProyectoDTO();
        panelProyectoDTO.setProyecto(proyectoRepository.findById(idProyecto).orElse(null));
//        panelProyectoDTO.setEstadosRentabilidad(rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(idProyecto));
        panelProyectoDTO.setEjecuciones(rtEjecucionesRepository.findAllById(idProyecto));
//        panelProyectoDTO.setCosteHora(rentabilidadService.getCosteHora(idProyecto));
        panelProyectoDTO.setNumOfertas(ofertasService.findByProyecto(idProyecto, SecurityUtils.getCurrentUserLogin()));
//        panelProyectoDTO.setGetPeriodo(rentabilidadService.getPeriodo(idProyecto));
//        panelProyectoDTO.setPadre(estadosRentabilidadService.getPadre(idProyecto));
        panelProyectoDTO.setTiposGestorDocumental(tiposGestorDocumentalService.getAllTiposGestorDocumental(trid));
//        panelProyectoDTO.setProjectWithAnalysts(rentabilidadService.projectWithAnalysts(idProyecto));
        return panelProyectoDTO;
    }


}
