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
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.*;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.ia.ImputacionesActividadRepository;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEjecucionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosServiceImpl;
import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import es.futurespace.intranet.utils.Mail;
import es.futurespace.intranet.utils.PathCreator;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import java.net.URISyntaxException;
import java.sql.Date;
import java.util.*;

@Service
public class ProyectoServiceImpl implements ProyectoService {

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(EmpleadosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";
    private static final Integer PEDIDO= 6;
    private static final Integer PROPUESTA=3;
    private static final Integer ACUERDO=4;
    private static final Integer PERDIDA=5;
    private static final Integer CIERRE=7;
    private static final Integer FINALIZADA=351;




    @Inject
    private Environment env;

    @Autowired
    private EquiposTrabajoRepository equiposTrabajoRepository;

    @Inject
    EmpleadosRepository empleadosRepository;

    @Inject
    private ProyectoRepository proyectoRepo;

    @Autowired
    private EquiposTrabajoService equiposTrabajoService;

//    @Inject
//    private AlarmaEventoManager alarmaEventoManager;

    @Inject
    private OfertasRepository ofertasRepository;

    @Inject
    private RtEjecucionesRepository rtEjecucionesRepository;

    @Inject
    private ValidadoresService validadoresService;

    @Inject
    private ClienteRepository clienteRepository;

    @Inject
    private ImputacionesActividadRepository imputacionesActividadRepository;

    @Inject
    private PedidoRepository pedidoRepository;

    @Inject
    private UnidadEjecucionRepository unidadEjecucionRepository;

    @Autowired
    private RentabilidadService rentabilidadService;

    @Autowired
    private OfertasService ofertasService;

    @Autowired
    private PedidosProyectoService pedidosProyectoService;

    @Autowired
    private TiposGestorDocumentalService tiposGestorDocumentalService;

    @Inject
    @Qualifier("smtpMailSender")//Como hay dos clases que implementan esta interface, es necesario nombrar
    private MailSender mailSender;



    /**
     * Metodo utilizado para guardar/editar un proyecto
     */
    public String saveAllProyecto(HttpServletRequest request, String usserLoogedIn) throws Exception {
      try {
          //validamos que el proyecto esté completo
          PanelProyectoDTO proyectoDTO=createDTO(request,usserLoogedIn);
         validateDTOProject(proyectoDTO, usserLoogedIn);
            //Para los correos: Tipo del correo, correos
            HashMap<String, List<Mail>> mapaCorreos = new HashMap<>();
            boolean cambioEstado = false;
            boolean cambioEstadoCorreo = false;
            String stringBuilder=null;
            PrProyectos proyecto = proyectoRepo.findProyectoById(proyectoDTO.getProyecto().getIdProyecto());
            if (proyecto != null) {
                Integer proyectoPadre = proyecto.getIdProyectoPadre();
                //////////////////// Control del cambio de estado del proyecto para enviar correos y rentabilidad //////////////
                Integer estadoAnterior = proyecto.getIdEstadoproyecto();
                Integer estadoActual = proyectoDTO.getProyecto().getIdEstadoproyecto();
                EmEmpleados empleadoPersisitido= SecurityUtils.getCurrentUser();
                validateStatusProject(proyecto,proyectoDTO,empleadoPersisitido);
                //Si está en acuerdo o pedido actualmente
                if (estadoAnterior == PROPUESTA && (estadoActual == ACUERDO || estadoActual == PEDIDO)) {
                    cambioEstado = true;
                }
                //Si cambia de estado tenemos que avisar con un correo
                if (estadoActual != estadoAnterior) {
                    cambioEstadoCorreo = true;
                }
                // Correo a sistemas para que creen las carpetas necesarias del gestor documental
                List<Integer> estadosAnterioresProyecto = proyectoRepo.getEstadosAnterioresProyecto(proyectoDTO.getProyecto().getIdProyecto());
                if (estadosAnterioresProyecto.isEmpty()) {
                    if ((proyectoDTO.getProyecto().getIdTipoGestorDocumental() == 1) && cambioEstadoCorreo &&
                            ((estadoActual == ACUERDO && estadoAnterior != PEDIDO) || (estadoAnterior != ACUERDO && estadoActual == PEDIDO))) {
                        mapaCorreos.put("correoGestorDocumental", CrearCorreoGestorDocumental(proyectoDTO,usserLoogedIn));
                    }
                }
                boolean guardar = saveOrUpdateProyecto(proyectoDTO.getProyecto(),usserLoogedIn);
                //se da de alta un nuevo proyecto
                if (guardar) {
                    MultipartHttpServletRequest multiPartRequest = (MultipartHttpServletRequest) request;
                    Map<String, MultipartFile> files = multiPartRequest.getFileMap();
                    Map<String, MultipartFile> filesOfertas = createMapOfertas(files, proyectoDTO.getOfertasNuevas(), proyectoDTO,usserLoogedIn);

                    /////// Validadores ///////
                    saveOrDeleteValidadores(proyectoDTO.getValidadores(), proyectoDTO.getValidadoresAEliminar(), proyectoDTO,usserLoogedIn);

                    /////// Pedidos ///////
                    validateProyectoEstadosAndPedidos(proyectoDTO);
                    pedidosProyectoService.controlPedidos(proyectoDTO.getPedidosNuevos(), proyectoDTO.getPedidosEditados(),
                            proyectoDTO.getPedidosAEliminar(), proyectoDTO.getProyecto().getIdProyecto());

                    /////// Equipo de trabajo ///////
                    Map<String, List<Integer>> equipo = proyectoDTO.getEquipo();
                    if (equipo!=null) {
                        for (Map.Entry<String, List<Integer>> entry : equipo.entrySet()) {
                            List<PrEquiposTrabajo> equipoTrabajo=equiposTrabajoRepository.findById(entry.getValue());
                            List<Mail> nuevosmpleadosEquipoTrabajoResponse = equiposTrabajoService.asignarEquipoTrabajo(equipoTrabajo, proyectoDTO.getProyecto().getIdProyecto(),usserLoogedIn);
                            mapaCorreos.put("equipoTrabajo",nuevosmpleadosEquipoTrabajoResponse);
                        }
                    }

                    /////// Ofertas ///////
                    ofertasService.controlOfertas(proyectoDTO, filesOfertas, SecurityUtils.getCurrentUserLogin());
                    validateProyectoEstadosAndOfertas(proyectoDTO,usserLoogedIn);
                    /////// Tabla Ejecucion Rentabilidad ///////
                   List<RtEjecuciones> tablaEjecucion = proyectoDTO.getEjecuciones();
                    if (tablaEjecucion != null) {
                        rentabilidadService.updateDatosEjecucion(proyectoDTO.getProyecto().getIdProyecto(),tablaEjecucion,usserLoogedIn);
                    }
                    RtEstadosRentabilidad estadosRentabilidad = proyectoDTO.getEstadosRentabilidad();

                    /////// Guardado Estados Rentabilidad ///////
                    if (estadosRentabilidad != null) {
                       List<Mail> correosEstadosRentabilidad = rentabilidadService.saveEstadosRentabilidad(proyectoDTO.getProyecto().getIdProyecto(),estadosRentabilidad, cambioEstado,usserLoogedIn);
                        mapaCorreos.put("EstadosRentabilidad", correosEstadosRentabilidad);
                    }
                    //En el caso de que sea un proyecto hijo, calcular la rentabilidad actual-final del padre como la media de sus hijos */
                    Integer idPadre = proyectoDTO.getProyecto().getIdProyectoPadre();
                    if (idPadre != 0 && estadosRentabilidad != null) {
                        //List<Mail> correoPadre = rentabilidadService.rentabilidadActualFinalPadre(proyectoDTO);
                        //mapaCorreos.put("RentabilidadFinalPadre", correoPadre);
                    }


                    /////// Eliminar datos Tabla Ejecucion Rentabilidad cuando Director reduce fecha fin ///////
                    List<RtEjecuciones> datosEjecucionEliminar = proyectoDTO.getEjecucionesEliminar();
                    if (datosEjecucionEliminar != null) {
                        deleteEjecuciones(proyectoDTO.getProyecto().getIdProyecto(), datosEjecucionEliminar,usserLoogedIn);
                        log.info("Datos Ejecución Eliminados correctamente");
                    }

                    //Envío de mail a Responsable Técnico en caso de haber ampliado el presupuesto
                    if (proyectoDTO.isMasPresupuesto()) {
                        List<Mail> correoAmpliarPresupuesto = new ArrayList<>();

                        String texto_subject = String.format(MailConstants.AMPLIACION_PRESUPUESTO_SUBJECT, proyectoDTO.getProyecto().getIdProyecto(),
                                proyectoDTO.getProyecto().getNombre());
                        String texto_body = String.format(MailConstants.AMPLIACION_PRESUPUESTO_BODY, proyectoDTO.getProyecto().getIdProyecto());

                        correoAmpliarPresupuesto.add(new Mail(empleadosRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getIdResponsablePR()).getEmail(), "", texto_subject, texto_body));
                        correoAmpliarPresupuesto.add(new Mail(empleadosRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getIdResponsableCM()).getEmail(), "", texto_subject, texto_body));
                        mapaCorreos.put("AmpliarPresupuesto", correoAmpliarPresupuesto);
                    }

                    /// Envio de correos de rentabilidad
                    if (proyecto == null) {
                        //Envío mail a Responsable Comercial al crear un proyecto nuevo y asignarle como hijo de uno suyo
                        if (proyectoDTO.getProyecto().getIdProyectoPadre() != 0) {
                            List<Mail> correoNuevoProyectoHijo = new ArrayList<>();
                            String texto_subject = String.format(MailConstants.ASOCIACION_HIJO_SUBJECT, proyectoDTO.getProyecto().getIdProyecto(),
                                    proyectoDTO.getProyecto().getIdProyectoPadre());
                            String texto_body = String.format(MailConstants.ASOCIACION_HIJO_BODY, proyectoDTO.getProyecto().getIdProyecto(),
                                    proyectoDTO.getProyecto().getNombre(),
                                    proyectoDTO.getProyecto().getIdProyectoPadre(),
                                    proyectoRepo.findProyectoById(proyectoDTO.getProyecto().getIdProyectoPadre()).getNombre());
                            correoNuevoProyectoHijo.add(new Mail(
                                    empleadosRepository.findByIdCiaEmpleado(proyectoRepo.findProyectoById(proyectoDTO.getProyecto().getIdProyectoPadre()).getIdResponsableCM()).getEmail(),
                                    "", texto_subject, texto_body));
                            mapaCorreos.put("cambiosProyectoPadreHijo", correoNuevoProyectoHijo);
                        }
                    } else {
                        List<Mail> correoProyectoCambiaPadre = new ArrayList<>();
                        //Envío mail a Responsable Comercial al modificar un proyecto cambiando de padre
                        if (!proyectoPadre.equals(proyectoDTO.getProyecto().getIdProyectoPadre()) &&
                                proyectoDTO.getProyecto().getIdProyectoPadre() != 0) {
                            log.info("[{}] - saveAllProyecto - Creando Mail para el responsable comercial para notificar cambios en proyecto Padre/hijo", usserLoogedIn);

                            String texto_subject = String.format(MailConstants.ASOCIACION_HIJO_SUBJECT, proyectoDTO.getProyecto().getIdProyecto(),
                                    proyectoDTO.getProyecto().getIdProyectoPadre());
                            String texto_body = String.format(MailConstants.ASOCIACION_HIJO_BODY, proyectoDTO.getProyecto().getIdProyecto(),
                                    proyectoDTO.getProyecto().getNombre(),
                                    proyectoDTO.getProyecto().getIdProyectoPadre(),
                                    proyectoDTO.getProyecto().getIdProyectoPadre());

                            correoProyectoCambiaPadre.add(new Mail(
                                    empleadosRepository.findByIdCiaEmpleado(proyectoRepo.findProyectoById(proyectoDTO.getProyecto().getIdProyectoPadre()).getIdResponsableCM()).getEmail(),
                                    "", texto_subject, texto_body));
                        }
                        //Envío mail Responsable Comercial al modificar un proyecto desasignando el padre
                        if (!proyectoPadre.equals(proyectoDTO.getProyecto().getIdProyectoPadre()) && proyectoPadre != 0) {
                            log.info("[{}] - saveAllProyecto - Creando Mail para el responsable comercial para notificar desasignacion del proyecto padre", usserLoogedIn);
                            String texto_subject = String.format(MailConstants.DESASOCIACION_HIJO_SUBJECT, proyectoPadre,
                                    proyectoDTO.getProyecto().getIdProyectoPadre());
                            String texto_body = String.format(MailConstants.DESASOCIACION_HIJO_BODY, proyectoDTO.getProyecto(),
                                    proyectoDTO.getProyecto().getNombre(),
                                    proyectoPadre,
                                    proyectoPadre);

                            correoProyectoCambiaPadre.add(new Mail(
                                    empleadosRepository.findByIdCiaEmpleado(proyectoRepo.findProyectoById(proyectoPadre).getIdResponsableCM()).getEmail(),
                                    "", texto_subject, texto_body));
                        }
                        mapaCorreos.put("cambiosProyectoPadreHijo", correoProyectoCambiaPadre);
                    }
                }
                stringBuilder = "proyecto: " + proyectoDTO.getProyecto().getIdProyecto() + "\n";
                sendMailsSaveAllProyecto(mapaCorreos,usserLoogedIn);
            }
          return stringBuilder;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

        /** Guardar o modificar los datos del contenedor principal de proyecto
             * @param proyecto proyecto a guardar
             * @return boolean que informa si se ha guardado correctamente
             * @throws URISyntaxException Excepción probocada por la creación de la URL de la respuesta
             */
            private boolean saveOrUpdateProyecto(PrProyectos proyecto,String usserLoggedIn) throws Exception {
                try{
                    boolean existe=false;
                    PrProyectos proyectoExiste=proyectoRepo.findProyectoById(proyecto.getIdProyecto());
                    //guardar un proyecto
                    if(proyecto.getFechaAlta() == null){
                        proyectoRepo.save(setContrato(proyecto,usserLoggedIn));
                    }
                    else{
                        updateProyecto(proyecto,usserLoggedIn);
                        existe=true;
                    }
                    return existe;
                } catch (Exception e) {
                    log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
                    errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
                    throw e;
                }
            }


    /**
     * Create a new proyect.
     * @param proyecto the new proyect to create
     * @return the ResponseEntity with status 201 (Created) and with body the new proyect,
     * or with status 400 (Bad Request) if the proyect has already an ID
     */
    public PrProyectos setContrato(PrProyectos proyecto,String usserLoggedIn) throws IntranetException {
        try {
            validateProyecto(proyecto,usserLoggedIn);
            proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            return proyectoRepo.save(proyecto);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }
    /**
     * Updates an existing proyecto.
     * @param proyecto the proyecto types to update
     * @return the ResponseEntity with status 200 (OK) and with body the updated proyecto,
     * or with status 400 (Bad Request) if the proyecto is not valid,
     * or with status 500 (Internal Server Error) if the tiposActividad couldnt be updated
     */
    public PrProyectos updateProyecto(PrProyectos proyecto,String usserLoggedIn) throws Exception {
        validateRolEmployee(proyecto,usserLoggedIn);
        validateProyecto(proyecto,usserLoggedIn);
        validateProyectsConflicts(proyecto,usserLoggedIn);
        PrProyectos proyectoEnBDD = proyectoRepo.findById(proyecto.getIdProyecto()).orElse(null);
        List<Ofertas> tieneOfertaAsociada = ofertasRepository.findByProyecto(proyecto.getIdProyecto());
        PrProyectos result=null;
        boolean enviarCorreoAlManager = false;
        if (null != proyectoEnBDD.getFechaFin()) {
            enviarCorreoAlManager = proyecto.getIdResponsableCM() != null && (proyectoEnBDD.getFechaFin().compareTo(proyecto.getFechaFin()) < 0) && (
                    proyectoEnBDD.getIdEstadoproyecto() == 351 && proyecto.getIdEstadoproyecto() != 351);
        }
        if (!tieneOfertaAsociada.isEmpty() && (!proyectoEnBDD.getNombre().equals(proyecto.getNombre())
                || !clienteRepository.findByIdCliente(proyectoEnBDD.getIdCliente()).equals(clienteRepository.findByIdCliente(proyecto.getIdCliente())))) {
            PathCreator.updatePath(proyecto, proyectoEnBDD, ofertasRepository,clienteRepository);
        }
        if(proyectoEnBDD!=null){
            proyectoEnBDD.setNombre(proyecto.getNombre());
            proyectoEnBDD.setFechaInicio(proyecto.getFechaInicio());
            proyectoEnBDD.setIdCliente(proyecto.getIdCliente());
            proyectoEnBDD.setIdEstadoproyecto(proyecto.getIdEstadoproyecto());
            proyectoEnBDD.setLugar(proyecto.getLugar());
            proyectoEnBDD.setTipoproyecto(proyecto.getIdTipoproyecto());
            proyectoEnBDD.setIdTipoDesarrollo(proyecto.getIdTiposDesarrollo());
            proyectoEnBDD.setIdUnidadEjecucion(proyecto.getIdUnidadEjecucion());
            proyectoEnBDD.setFechaFin(proyecto.getFechaFin());
            proyectoEnBDD.setTipoGestorDocumental(proyecto.getTipoGestorDocumental());
            proyectoEnBDD.setProyectopadre(proyecto.getIdProyectoPadre());
            proyectoEnBDD.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            result=proyectoRepo.saveAndFlush(proyectoEnBDD);
        }
        else{
            proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            result=proyectoRepo.saveAndFlush(proyecto);
        }

            /* Notificacion de actualizacion de proyecto*/

            if (enviarCorreoAlManager) {
                List<String> emails = new ArrayList<>();
                String emailsResponsables = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdResponsableCM()).getEmail();
                emails.add(emailsResponsables);
                // TODO: Cambiar cuando se termine el refactor de alarmas
                //alarmaEventoManager.trigger(TipoEvento.MODIF_PROYECTO, emails, null, proyecto, null, null, SecurityUtils.getCurrentUserLogin());
            }
        return result;
    }

    /** Este metodo actualiza las fechas del proyecto padre con las del hijo (se pide confirmacion en front)
     * y de ser asi la actualiza
     * @param proyecto - el proyecto que se ha modificado o guardado
     * @return responseEntity del estado
     */
    private PrProyectos updateFechasProyectoPadre(PrProyectos proyecto,String userLoggedIn) throws IntranetException {
        int userIdCia = SecurityUtils.getCurrentUserUidCia();
        try {
            validateProyecto(proyecto,userLoggedIn);
            boolean esPadre = proyectoRepo.isProyectFather(proyecto.getIdProyecto());
            PrProyectos proyectoPadre= proyectoRepo.findProyectoById(proyecto.getIdProyectoPadre());
            if (proyecto.getFechaGarantia() != null || proyecto.getFechaInicio() != null || proyecto.getFechaFin() != null) {
                if (!esPadre) {
                    // Si el proyecto no es padre toca actualizar las fechas de  de su padre (si tiene padre)
                    if (proyecto.getIdProyectoPadre() != null && proyecto.getIdProyectoPadre() != 0 ) {
                        if(proyecto.getFechaGarantia()!=null && proyectoPadre.getFechaGarantia() != null && proyectoPadre.getFechaGarantia().before(proyecto.getFechaGarantia())){
                            proyectoPadre.setFechaGarantia(proyecto.getFechaGarantia());
                        }
                        if (proyectoPadre.getFechaFin() != null && proyecto.getFechaFin()!=null && proyectoPadre.getFechaFin().before(proyecto.getFechaFin())) {
                            proyectoPadre.setFechaFin(proyecto.getFechaFin());
                        }
                        proyectoRepo.save(proyectoPadre);
                    }
                }
            }
            return proyectoPadre;
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
    /**
     * Este metodo se utiliza para mandar los correos necesarios despues de terminar el guardado sin fallos
     * */
    public void sendMailsSaveAllProyecto( HashMap<String, List<Mail>> mapacorreos, String userLoggedIn) throws Exception {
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
                    for (Mail aux : equipoTrabajo) {
                        mailSender.send(aux.getTo(), aux.getCc(), aux.getSubject(), aux.getBody());
                    }
                }
            }
            // Mail EstadosRentabilidad
            if(estadosRentabilidad!=null) {
                if(!estadosRentabilidad.isEmpty()){
                    for(Mail aux: estadosRentabilidad){
                        mailSender.send(aux.getTo(),aux.getCc(),aux.getSubject(),aux.getBody());
                    }
                }
            }
            //Mail Rentabilidad Final Padre
            if(correoPadre!=null){
                if(!correoPadre.isEmpty()){
                    for(Mail aux: correoPadre){
                        mailSender.send(aux.getTo(),aux.getCc(),aux.getSubject(),aux.getBody());
                    }
                }
            }
            // Mail EstadosRentabilidad
            if(ampliarPresupuesto!=null) {
                if (!ampliarPresupuesto.isEmpty()) {
                    for (Mail aux : ampliarPresupuesto) {
                        mailSender.send(aux.getTo(), aux.getCc(), aux.getSubject(), aux.getBody());
                    }
                }
            }
            // Mail nuevoProyectoHijo
            if(cambiosProyectoPadreHijo!=null) {
                if (!cambiosProyectoPadreHijo.isEmpty()) {
                    for (Mail aux : cambiosProyectoPadreHijo) {
                        mailSender.send(aux.getTo(), aux.getCc(), aux.getSubject(), aux.getBody());
                    }
                }
            }
            // Mail Gestor documental
            if(correoGestorDocumental!=null) {
                if (!correoGestorDocumental.isEmpty()) {
                    for (Mail aux : correoGestorDocumental) {
                        mailSender.send(aux.getTo(), aux.getCcArray(), aux.getSubject(), aux.getBody());
                    }
                }
            }
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /** Inserta los ficheros de las ofertas en un mapa para su posterior guardado
     * @return Map<String, MultipartFile> con los ficheros añadidos
     */
    private Map<String, MultipartFile> createMapOfertas(Map<String, MultipartFile> fileMap, List<Ofertas> ofertas, PanelProyectoDTO proyectoDTO,String userLoggedIn)
            throws IntranetException{
        try{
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
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /** Añadir o eliminar validadores al proyecto
     * @param newValidadores validadores a añadir
     * @param deleteValidadores validadores a eliminar
     */
    public void saveOrDeleteValidadores(List<PrValidadores> newValidadores, List<PrValidadores> deleteValidadores, PanelProyectoDTO proyectoDTO,String userLoggediN) throws Exception{
        if(!newValidadores.isEmpty()){
            for (int i =0; i<newValidadores.size();i++){
                EquipoTrabajoId empleadosProyectoId = new EquipoTrabajoId();
                empleadosProyectoId.setEmpleado(newValidadores.get(i).getEpid().getEmpleado());
                empleadosProyectoId.setProyecto(proyectoDTO.getProyecto());
                newValidadores.get(i).setEpid(empleadosProyectoId);
            }
            try{
                validadoresService.setValidador(newValidadores,userLoggediN);
            } catch(Exception e){
                throw new IntranetException(ErroresEnum.projecValidadoresGeneralError);
            }
        }

        if(!deleteValidadores.isEmpty()){
            try{
                validadoresService.deleteValidadores(deleteValidadores,userLoggediN);
            } catch(Exception e){
                log.info("error al eliminar validadores");
                throw new IntranetException(ErroresEnum.projecValidadoresGeneralError);
            }
        }
    }


    /** Este metodo se usa para obtener la lista de estados a los que el proyecto puede avanzar dependiendo del estado actual*/
    public List<Integer> getSiguienteEstadoByEstadoActual(Integer estadoActualProyecto,String userLoggedIn) throws IntranetException{
        try{
            validateEstadoActualProyecto(estadoActualProyecto,userLoggedIn);
            TransicionEstadosProyectoOnStartupCache ctTransicionEstadosProyectoCache = TransicionEstadosProyectoOnStartupCache.getInstance();
            return ctTransicionEstadosProyectoCache.getAllCtTransicionEstadosProyectoEstadoSiguienteById(estadoActualProyecto);

        }
        catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /** Metodo que elimina los datos de rentabilidad de la tabla ejecucion de la base de datos*/
    public void deleteEjecuciones(Integer idProyecto, List<RtEjecuciones> datosEjecucionEliminar,String userLoggedIn){
        for(RtEjecuciones r : datosEjecucionEliminar){
            Date mes = r.getMes();
            int idCalculo = r.getIdTipoCalculoRentabilidad();
            try{
                rtEjecucionesRepository.delete(idProyecto,idCalculo,mes);
            } catch (Exception e) {
                log.error(e);
            }
        }
    }


    /** Metodo que comprueba si un proyecto tiene empleados que son analistas en el equipo de trabajo o horas imputadas por analistas a dicho proyecto (sin estar asignado) */
    public boolean projectWithAnalysts(Integer idProyecto, List<Integer> puestosAnalysts,String userLoggedIn) throws IntranetException{
        try{
            validateIdProyecto(idProyecto,userLoggedIn);
            boolean hasAnalysts = false;
            boolean projectWithAnalysts = equiposTrabajoRepository.areAnalystsInProject(puestosAnalysts, idProyecto);
            boolean iaProjectWithAnalysts = imputacionesActividadRepository.areAnalystsInProject(puestosAnalysts, idProyecto);
            if(projectWithAnalysts || iaProjectWithAnalysts){
                hasAnalysts = true;
            }

            return hasAnalysts;
        }  catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /** Crea el bean con los datos de guardado de proyecto extrayendolos de la request que llega del front
     * @param request Petición con los datos a traducir
     * @return DTO con los datos de la petición
     */
    public PanelProyectoDTO createDTO (HttpServletRequest request,String usserLoggedIn){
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
        String usserLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - insertUpdatedPedidos", usserLoggedIn);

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

    public List <Mail> CrearCorreoGestorDocumental(PanelProyectoDTO proyectoDTO,String usserLoggedIn ) throws IntranetException {
        try{
            List <Mail> correosGestorDocumental = new ArrayList<>();
            //Correos del responsable comercial, responsable técnico y director
            String[] correoRCyRTyDirector = new String[3];
            EmEmpleados empleadoRT = empleadosRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getIdResponsablePR());
            EmEmpleados empleadoRC = empleadosRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getIdResponsableCM());
            CtUnidadesEjecucion unidadEjecucion= unidadEjecucionRepository.getOne(proyectoDTO.getProyecto().getIdUnidadEjecucion());
            EmEmpleados empleadoDirectorProyecto =empleadosRepository.findByIdCiaEmpleado(unidadEjecucion.getIdCiaDirector());


            String projectLeader = empleadoRT.getNombre()+" "+ empleadoRT.getPrimerApellido() + " " + empleadoRT.getSegundoApellido();
            String projectLeaderconTAMYPM = getTAMYPM(proyectoDTO, projectLeader,usserLoggedIn);

            correoRCyRTyDirector[0] = empleadoRT.getEmail();
            correoRCyRTyDirector[1] = empleadoRC.getEmail();
            correoRCyRTyDirector[2] = empleadoDirectorProyecto.getEmail();

            String teamCorreo = obtenerStringTeamCorreo(proyectoDTO, empleadoRT);
            String textoSubject = String.format(MailConstants.GESTOR_DOCUMENTAL_SUBJECT,proyectoDTO.getProyecto().getIdProyecto(),
                    proyectoDTO.getProyecto().getNombre());
            String textoBody = String.format(MailConstants.GESTOR_DOCUMENTAL_BODY, proyectoDTO.getProyecto().getIdProyecto(),
                    proyectoDTO.getProyecto().getNombre(), empleadoRC.getNombre(),empleadoRC.getPrimerApellido(),empleadoRC.getSegundoApellido(),
                    projectLeaderconTAMYPM, teamCorreo);

            correosGestorDocumental.add(new Mail(env.getProperty(MailConstants.CORREO_INTERNO), correoRCyRTyDirector, textoSubject, textoBody));
            return  correosGestorDocumental;
        }catch (Exception e) {
        log.error(LOG_ERROR_RESPONSE, usserLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        errorLog.error(ERROR_LOG_RESPONSE, usserLoggedIn, Utilities.printStackTrace(e));
        throw e;
        }
    }

    /**
     * Método que devuelve un string compuesto por los nombres de toso los componentes de un equipo dde un proyecto
     * @param proyectoDTO
     * @return String teamProyecto
     */
    private String obtenerStringTeamCorreo(PanelProyectoDTO proyectoDTO, EmEmpleados empleadoRT)
    {
        String teamProyecto = "";
        Collection<List<Integer>> listaEmpleados = proyectoDTO.getEquipo().values();
        for(List<Integer> equipo: listaEmpleados) {
            for(Integer empleados: equipo) {
                if(!empleados.equals(empleadoRT.getIdCiaEmpleado())) {
                    EmEmpleados empleadoProyecto = empleadosRepository.findByIdCiaEmpleado(empleados);
                    teamProyecto = teamProyecto + empleadoProyecto.getNombre() + " " + empleadoProyecto.getPrimerApellido() + " " + empleadoProyecto.getSegundoApellido() + ".";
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
    private String getTAMYPM(PanelProyectoDTO proyectoDTO, String projectLeader,String userLoggedIn) throws IntranetException {
        try{
            List<EmEmpleados> empleadoPM = empleadosRepository.getPMProyecto(proyectoDTO.getProyecto().getIdProyecto());
            List<EmEmpleados> empleadoTAM = empleadosRepository.getTAMProyecto(proyectoDTO.getProyecto().getIdProyecto());
            validateEmpleadoTAMEmpleadoPM(empleadoTAM,empleadoPM,userLoggedIn);
            if (empleadoTAM != null && empleadoTAM.size() != 0) {
                projectLeader = projectLeader + ", " + empleadoTAM.get(0).getNombre() + " " + empleadoTAM.get(0).getPrimerApellido() + " " + empleadoTAM.get(0).getSegundoApellido();
            }

            if (empleadoPM != null && empleadoPM.size() != 0) {
                projectLeader = projectLeader + ", " + empleadoPM.get(0).getNombre() + " " + empleadoPM.get(0).getPrimerApellido() + " " + empleadoPM.get(0).getSegundoApellido();
            }
            return projectLeader;
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    public JSONObject getProjectFamilyInfo(PrProyectos proyecto,String userLoggedIn) throws IntranetException {
        try{
            validateProyecto(proyecto,userLoggedIn);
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
            if (proyecto.getIdProyecto() != null || proyecto.getIdProyectoPadre() != null) {
                if ( proyectoRepo.isProyectFather(proyecto.getIdProyecto())) {
                    if (proyecto.getIdProyecto() != 0) {
                        objetoRespuesta.put("EsPadre", true);
                        objetoRespuesta.put("EsHijo", false);
                        //Comrpobamos las fechas más altas de los proyectos hijos
                        List<PrProyectos> listaProyectosHijos = proyectoRepo.getProyectosHijosCompletos(proyecto.getIdProyecto());
                        if (!listaProyectosHijos.isEmpty()) {
                            Date greatterDateFechaGarantia = new Date(0); // Mayor fecha de Garantia entre los hijos
                            Date smallerDateFechaInicio = new Date(64060588800000L);    // Menor fecha de Inicio entre los hijos
                            Date greatterDateFechaFin = new Date(0);      // Mayor fecha de Fin entre los hijos
                            String iDgreatterDateFechaGarantia = "";     // Id del proyecto con mayor fecha de garantia entre los hijos
                            String iDsmallerDateFechaInicio = "";        // Id del proyecto con menor fecha de inicio entre los hijos
                            String iDgreatterDateFechaFin = "";          // Id del proyecto con Mayor fecha de Fin entre los hijos

                            for (PrProyectos proyectoAux : listaProyectosHijos) {
                                if (greatterDateFechaGarantia.before(proyectoAux.getFechaGarantia())) {
                                    greatterDateFechaGarantia = proyectoAux.getFechaGarantia();
                                    iDgreatterDateFechaGarantia = String.valueOf(proyectoAux.getIdProyecto());
                                }
                                if (smallerDateFechaInicio.after(proyectoAux.getFechaInicio())) {
                                    smallerDateFechaInicio = proyectoAux.getFechaInicio();
                                    iDsmallerDateFechaInicio = String.valueOf(proyectoAux.getIdProyecto());
                                }
                                if (greatterDateFechaFin.before(proyectoAux.getFechaFin())) {
                                    greatterDateFechaFin = proyectoAux.getFechaFin();
                                    iDgreatterDateFechaFin = String.valueOf(proyectoAux.getIdProyecto());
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
                } else if ((proyectoRepo.isProyectHijo(proyecto.getIdProyecto())) || (proyecto.getIdProyectoPadre() != null)) {
                    if (proyecto.getIdProyectoPadre() != 0) {
                        objetoRespuesta.put("EsPadre", false);
                        objetoRespuesta.put("EsHijo", true);

                        //Como es hijo devolvemos los datos del Padre
                        objetoRespuesta.put("iDpadre", proyecto.getIdProyectoPadre()); // id del Padre
                        PrProyectos proyectoPadre=proyectoRepo.getProyectoById(proyecto.getIdProyectoPadre());

                        // Devolvemos los datos de fechas de bbdd por si el proyecto se ha editado paralelamente
                        PrProyectos proyectoGuardado = proyectoRepo.findProyectoById(proyecto.getIdProyecto());
                        if(proyectoGuardado!=null) {
                            objetoRespuesta.put("fechaGarantiaBBDD", proyectoGuardado.getFechaGarantia()); // Fecha Garantia bbdd
                            objetoRespuesta.put("fechaInicioBBDD", proyectoGuardado.getFechaInicio()); // Fecha Inicio bbdd
                            objetoRespuesta.put("fechaFinBBDD", proyectoGuardado.getFechaFin()); // Fecha Fin bbdd
                        }
                        else{
                            objetoRespuesta.put("fechaGarantiaBDD", proyectoPadre.getFechaGarantia());
                            objetoRespuesta.put("fechaInicioBDD", proyectoPadre.getFechaInicio());
                            objetoRespuesta.put("fechaFinBDD", proyectoPadre.getFechaFin());
                        }
                    }
                } else { // si no es padre ni es hijo
                    objetoRespuesta.put("EsPadre", false);
                    objetoRespuesta.put("EsHijo", false);
                }
            }
            JSONObject json = new JSONObject(objetoRespuesta);
            return json;

        }catch (Exception e) {
        log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
        throw e;
    }
    }// Fin del metodo

    /**
     *  Devuelve el proyecto por id
     * @param id id del proyecto
     * @return devuelve el proyecto
     */
    public PrProyectos findById(Integer id,String userLoggedIn) throws IntranetException{
        try{
            validateIdProyecto(id,userLoggedIn);
            return proyectoRepo.findById(id).orElse(null);

        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     *  Creamos un DTO para devolver todos los datos necesario para la edicion del panel de proyecto
     * @param idProyecto - id del proyecto que se esta editando
     * @return Bean con los datos del contenedor de proyecto para ese proyecto
     * */
    public PanelProyectoDTO createDTOEditPanelProyeto(Integer idProyecto,String usserLoggedIn) throws IntranetException {
        PanelProyectoDTO panelProyectoDTO = new PanelProyectoDTO();
        panelProyectoDTO.setProyecto(proyectoRepo.findById(idProyecto).orElse(null));
        //panelProyectoDTO.setEstadosRentabilidad(rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(idProyecto));
        panelProyectoDTO.setEjecuciones(rtEjecucionesRepository.findAllById(idProyecto));
        panelProyectoDTO.setNumOfertas(ofertasService.findByProyecto(idProyecto, SecurityUtils.getCurrentUserLogin()));
        //panelProyectoDTO.setGetPeriodo(rentabilidadService.getPeriodo(Long.valueOf(idProyecto)));
        //panelProyectoDTO.setPadre(estadosRentabilidadService.getPadre(Long.valueOf(idProyecto)));
        panelProyectoDTO.setTiposGestorDocumental(tiposGestorDocumentalService.getAllTiposGestorDocumental(usserLoggedIn));
        //panelProyectoDTO.setProjectWithAnalysts(rentabilidadService.projectWithAnalysts(idProyecto));
        return panelProyectoDTO;
    }

    //////////////////VALIDACIONES\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    private void validateDTOProject(PanelProyectoDTO proyectoDTO,String usserloggedIn) throws IntranetException{
            EmEmpleados empleado = SecurityUtils.getCurrentUser();
            if(empleado==null){
                log.error("[{}] El usuario es nulo. Lanzando {}", usserloggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            // Validamos los campos principales del proyecto
            if(proyectoDTO.getProyecto() == null){
                log.error("[{}] El campo Proyecto es nulo. Lanzando {}", usserloggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projectDTONull);
            }else{
                validateProyecto(proyectoDTO.getProyecto(),usserloggedIn);
            }

            // Un proyecto como minimo tiene un empleado en el equipo de trabajo, el propio RT
            if(proyectoDTO.getEquipo() == null){
                log.error("[{}] El equipo de trabajo no esta especificado. Lanzando {}", usserloggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projectWorkTeamNull);
            }

            if(!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))) {
                // Validamos las ofertas
                //validateProyectoEstadosAndPedidos(proyectoDTO);

                // Validamos los Pedidos
                //validateProyectoEstadosAndOfertas(proyectoDTO);
            }
        }
    private void validateProyecto(PrProyectos proyecto, String userLoggedIn) throws  IntranetException{
        //Campos obligaotrios básicos de proyectos
        validateProyectName(proyecto,userLoggedIn);
        if(proyecto.getIdProyecto()==null){
            log.error("[{}] idProyect null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_PROYECT_NULL);
        }
        if(proyecto.getIdCliente()==null){
            log.error("[{}] idProyect null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CLIENT_NULL);
        }
        if(clienteRepository.findByIdCliente(proyecto.getIdCliente())==null){
            log.error("[{}] idCliente null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CLIENT_NULL);
        }
        if(proyecto.getIdEstadoproyecto()==null){
            log.error("[{}] StateProyect null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND);
        }
        if(proyecto.getLugar()==null){
            log.error("[{}] Place. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PLACE_NULL);
        }
        if(proyecto.getIdTipoproyecto()==null){
            log.error("[{}] Place. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_PROJECT_TYPE);
        }
        if(proyecto.getIdTiposDesarrollo()==null){
            log.error("[{}] Place. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_TIPO_DESARROLLO_NULL);
        }
        if(proyecto.getIdUnidadEjecucion()==null){
            log.error("[{}] Place. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_EU);
        }
        if(proyecto.getFechaFin()==null){
            log.error("[{}] Place. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }
        if(proyecto.getFechaGarantia().before(proyecto.getFechaInicio())){
            log.error("[{}] Invalid Garantee Date. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }
        if(proyecto.getFechaFin().before(proyecto.getFechaInicio())){
            log.error("[{}] Invalid Final Date. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }
        if(proyecto.getFechaGarantia().before(proyecto.getFechaFin())){
            log.error("[{}] Invalid Final Date. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }
        if(proyecto.getTipoGestorDocumental()==null){
            log.error("[{}] Place. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.DOCUMENTAL_GESTOR_TYPE_NULL);
        }
        
    }

    // Validar  que el usuario tenga permisos
    private void validateRolEmployee (PrProyectos proyecto, String userLoggedIn) throws IntranetException {
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if ((!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN"))) &&
                (!empleado.getAuthorities().contains(new Authority("ROLE_DIRECTOR"))) &&
                (!proyecto.getIdResponsableCM().equals(empleado.getIdCiaEmpleado())) &&
                (!proyecto.getIdResponsablePR().equals(empleado.getIdCiaEmpleado()))) {
            log.error("[{}] Unauthorized rol. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
    }
    private void validateProyectName(PrProyectos proyecto, String userLoggedIn) throws IntranetException{
        if(proyecto.getNombre()==null){
            log.error("[{}] Proyect Name null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if(proyectoRepo.findProyectoByNombre(proyecto.getNombre()) != null){
            log.error("[{}] Proyect Name null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
    }
    private void validateProyectsConflicts(PrProyectos proyectos, String userLoggedIn) throws IntranetException {
        PrProyectos aux = proyectoRepo.findProyectoByNombre(proyectos.getNombre());
        if (aux == null) {
            aux=proyectoRepo.findProyectoById(proyectos.getIdProyecto());
        }
        if(!aux.getIdProyecto().equals(proyectos.getIdProyecto())){
            log.error("[{}] There are conflicts between the name of proyects. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CNFLICT_ERROR);
        }
    }
    private void validateEstadoActualProyecto(Integer estadoactualProyecto,String userLoggedIn) throws IntranetException{
        if(estadoactualProyecto==null) {
            log.error("[{}] There are conflicts between the name of proyects. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CNFLICT_ERROR);
        }
    }
    private void validateIdProyecto(Integer idProyecto,String userLoggedIn) throws IntranetException{
        if(idProyecto==null) {
            log.error("[{}] The idProyect is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_PROYECT_NULL);
        }
    }
    private void validateEmpleadoTAMEmpleadoPM(List<EmEmpleados> empleadoTAM,List<EmEmpleados> empleadoPM, String userLoggedIn) throws IntranetException {
        if(empleadoTAM.size()>1) {
            log.error("[{}] EmpleadoTam is not valid. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TAM_EMPLOYEE_NOT_VALID);
        }
        if(empleadoPM.size()>1) {
            log.error("[{}] EmpleadoPM is not valid. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PM_EMPLOYEE_NOT_VALID);
        }
    }
    private void validateStatusProject(PrProyectos proyectoBDD, PanelProyectoDTO proyectoDTO, EmEmpleados empleadoPersistido) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - validateStatusProject", trid, RequestMethod.GET);

        List<Authority> authorities = empleadoPersistido.getAuthorities();
        boolean esAdmin = false;
        boolean esDirector = false;
        boolean esRC = false;
        boolean rolRC = false;

        for (Authority authority : authorities) {
            if (authority.getNombre().equals("ROLE_ADMIN")) {
                esAdmin = true;
            } else if (authority.getNombre().equals("ROLE_DIRECTOR")) {
                esDirector = true;
            } else if (authority.getNombre().equals("ROLE_RESP_COMERCIAL")) {
                rolRC = true;
            }
        }
        if (((empleadoPersistido.getIdEmpleado().toString()).equals((proyectoBDD.getResponsableCM().getIdEmpleado().toString()))) && rolRC == true) {
            esRC = true;
        }
        if ((!proyectoBDD.getIdEstadoproyecto().equals(proyectoDTO.getProyecto().getIdEstadoproyecto()))) {
            if (esDirector == false && esRC == false && esAdmin == false) {
                throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
            } else {
                if ((proyectoBDD.getIdEstadoproyecto() == PROPUESTA) && ((proyectoDTO.getProyecto().getIdEstadoproyecto() != ACUERDO) &&
                        (proyectoDTO.getProyecto().getIdEstadoproyecto() != PERDIDA) && (proyectoDTO.getProyecto().getIdEstadoproyecto() != PEDIDO) &&
                        (proyectoDTO.getProyecto().getIdEstadoproyecto() != CIERRE))
                        || (proyectoBDD.getIdEstadoproyecto() == ACUERDO && proyectoDTO.getProyecto().getIdEstadoproyecto() != PEDIDO)
                        || (proyectoBDD.getIdEstadoproyecto() == PEDIDO && proyectoDTO.getProyecto().getIdEstadoproyecto() != FINALIZADA)
                        || (proyectoBDD.getIdEstadoproyecto() == CIERRE && proyectoDTO.getProyecto().getIdEstadoproyecto() != null)) {
                    if (esAdmin == false) {
                        throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
                    }
                }
            }
        }

        List<Ofertas> ofertas = ofertasRepository.findByProyecto(proyectoDTO.getProyecto().getIdProyecto());

        if(proyectoDTO.getProyecto().getIdEstadoproyecto() == PERDIDA && (ofertas.size() == 0 && proyectoDTO.getOfertasNuevas().size() == 0
                || proyectoDTO.getOfertasABorrar().size() >= (ofertas.size() + proyectoDTO.getOfertasNuevas().size()))){
            log.error("[{}] Un proyecto en estado PERDIDA debe llevar asociada una Oferta  {}", empleadoPersistido.getIdCiaEmpleado(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NOT_OFFER_ASSOCIATED_IN_LOST_STATUD);
        }
    }
    //Solo tiene que tener pedido ene stado pedido
    public void validateProyectoEstadosAndPedidos(PanelProyectoDTO proyectoDTO) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.debug("[{}] Validando Pedidos del Proyecto [{}]", trid, proyectoDTO);
        List<PedidoDTO> newPedidos= proyectoDTO.getPedidosNuevos();
        List<Integer> deletePedidos = proyectoDTO.getPedidosAEliminar();
        List<PedidoDTO> updatePedidos = proyectoDTO.getPedidosEditados();
        if (updatePedidos == null){
            updatePedidos = new ArrayList<>();
        }
        if (newPedidos == null){
            newPedidos = new ArrayList<>();
        }
        List<PrPedido> prPedidos = pedidoRepository.findActiveByIdPro(proyectoDTO.getProyecto().getIdProyecto());
        if((proyectoDTO.getProyecto().getIdEstadoproyecto()==ACUERDO)){//acuerdo
            if((!prPedidos.isEmpty()) && (deletePedidos.isEmpty())){
                log.error("[{}] Un proyecto en estado acuerdo no puede tener un pedido asociado {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecAcuerdoWithPedido);
            }
            if((!deletePedidos.isEmpty()) && ((!updatePedidos.isEmpty())||(!newPedidos.isEmpty()))){
                log.error("[{}] Un proyecto en estado acuerdo no puede tener un pedido asociado {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecAcuerdoWithPedido);
            }
        }

        if((proyectoDTO.getProyecto().getIdEstadoproyecto()==PEDIDO)){//PrPedido
            if((prPedidos ==null || (prPedidos.isEmpty()))  && (!updatePedidos.isEmpty()) && newPedidos.isEmpty()){
                log.error("[{}] Un proyecto en estado PrPedido no tiene insertada pedido {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecPedidoNoPedido);
            }
            if(prPedidos !=null && (!prPedidos.isEmpty()) && (!deletePedidos.isEmpty()) && updatePedidos.isEmpty() && newPedidos.isEmpty()){
                log.error("[{}] Un proyecto en estado PrPedido tiene pedido pero se le va a borrar y no hay otro insertado para actualizar {}", trid, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecPedidoNoPedido);
            }
        }
    }
    public void validateProyectoEstadosAndOfertas(PanelProyectoDTO proyectoDTO,String userLoggedIn) throws IntranetException {
        List<Ofertas> newOfertas = proyectoDTO.getOfertasNuevas();
        List<Integer> deleteOfertas = proyectoDTO.getOfertasABorrar();
        List<Ofertas> updateOfertas = proyectoDTO.getOfertasEditadas();
        List<Ofertas> ofertas = ofertasRepository.findByProyecto(proyectoDTO.getProyecto().getIdProyecto());

        if((proyectoDTO.getProyecto().getIdEstadoproyecto()==ACUERDO)){//acuerdo
            if((ofertas.isEmpty()) && deleteOfertas.isEmpty() && updateOfertas.isEmpty() && newOfertas.isEmpty()){
                log.error("[{}] Un proyecto en estado acuerdo no tiene insertada oferta {}", userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecAcuerdoNoOffer);
            }
            if((!ofertas.isEmpty()) && (!deleteOfertas.isEmpty())&& updateOfertas.isEmpty() && newOfertas.isEmpty()){
                log.error("[{}] Un proyecto en estado acuerdo tiene oferta pero se le va a borrar y no hay otra insertada para actualizar {}", userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecAcuerdoNoOffer);
            }
        }
        if((proyectoDTO.getProyecto().getIdEstadoproyecto()==PEDIDO)){//PrPedido
            if((ofertas.isEmpty()) && deleteOfertas.isEmpty() && updateOfertas.isEmpty() && newOfertas.isEmpty()){
                log.error("[{}] Un proyecto en estado PrPedido no tiene insertada oferta {}", userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecPedidoNoOffer);
            }
            if((!ofertas.isEmpty()) && (!deleteOfertas.isEmpty())&& updateOfertas.isEmpty() && newOfertas.isEmpty()){
                log.error("[{}] Un proyecto en estado PrPedido tiene oferta pero se le va a borrar y no hay otra insertada para actualizar {}", userLoggedIn, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.projecPedidoNoOffer);
            }
        }

    }
}
