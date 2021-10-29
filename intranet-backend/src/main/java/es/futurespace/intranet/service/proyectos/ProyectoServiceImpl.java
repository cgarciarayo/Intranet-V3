package es.futurespace.intranet.service.proyectos;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import es.futurespace.intranet.cache.onstartup.TransicionEstadosProyectoOnStartupCache;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.proyectos.adapters.DateTimeAdapter;
import es.futurespace.intranet.dto.proyectos.adapters.DateTimeAdapterSQL;
import es.futurespace.intranet.dto.proyectos.adapters.RentabilidadEjecucionAdapter;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.mantenimiento.*;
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
import es.futurespace.intranet.service.mantenimiento.alarma.AlarmaEventoManager;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.validation.constraints.NotNull;

import static es.futurespace.intranet.exception.ErroresEnum.*;
import static es.futurespace.intranet.utils.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@Service
public class ProyectoServiceImpl implements ProyectoService {

    // Constant class
    private static final EmEmpleados empleado = SecurityUtils.getCurrentUser();
    private static final Logger log = LogManager.getLogger(ProyectoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";
    private static final Integer PEDIDO= 6;
    private static final Integer PROPUESTA=3;
    private static final Integer ACUERDO=4;
    private static final Integer PERDIDA=5;
    private static final Integer CIERRE=7;
    private static final Integer FINALIZADA=351;
    private static final String  CAMBIOS_PROYECTO_PADRE_HIJO="cambiosProyectoPadreHijo";
    private static final String PADRE="Padre";
    private static final String HIJO="Hijo";


    private final Environment env;

    private final EquiposTrabajoRepository equiposTrabajoRepository;

    private final EmpleadosRepository empleadosRepository;

    private final ProyectoRepository proyectoRepository;

    private final EquiposTrabajoService equiposTrabajoService;

    private final AlarmaEventoManager alarmaEventoManager;

    private final OfertasRepository ofertasRepository;

    private final RtEjecucionesRepository rtEjecucionesRepository;

    private final ValidadoresService validadoresService;

    private final ClienteRepository clienteRepository;

    private final ImputacionesActividadRepository imputacionesActividadRepository;

    private final PedidoRepository pedidoRepository;

    private final UnidadEjecucionRepository unidadEjecucionRepository;

    private final RentabilidadService rentabilidadService;

    private final OfertasService ofertasService;

    private final PedidosProyectoService pedidosProyectoService;

    private final TiposGestorDocumentalService tiposGestorDocumentalService;

    private final MailSender mailSender;

    @Autowired
    public ProyectoServiceImpl (Environment env, EquiposTrabajoRepository equiposTrabajoRepository,
                                EmpleadosRepository empleadosRepository, ProyectoRepository proyectoRepository,
                                EquiposTrabajoService equiposTrabajoService,AlarmaEventoManager alarmaEventoManager,
                                OfertasRepository ofertasRepository, RtEjecucionesRepository rtEjecucionesRepository,
                                ValidadoresService validadoresService, ClienteRepository clienteRepository,
                                ImputacionesActividadRepository imputacionesActividadRepository,
                                PedidoRepository pedidoRepository,
                                UnidadEjecucionRepository unidadEjecucionRepository,
                                RentabilidadService rentabilidadService, OfertasService ofertasService,
                                PedidosProyectoService pedidosProyectoService,
                                TiposGestorDocumentalService tiposGestorDocumentalService,
                                @Qualifier("smtpMailSender") MailSender mailSender){
        this.env = env;
        this.equiposTrabajoRepository = equiposTrabajoRepository;
        this.equiposTrabajoService = equiposTrabajoService;
        this.empleadosRepository = empleadosRepository;
        this.proyectoRepository = proyectoRepository;
        this.alarmaEventoManager = alarmaEventoManager;
        this.ofertasRepository = ofertasRepository;
        this.rtEjecucionesRepository = rtEjecucionesRepository;
        this.validadoresService = validadoresService;
        this.clienteRepository = clienteRepository;
        this.imputacionesActividadRepository = imputacionesActividadRepository;
        this.pedidoRepository = pedidoRepository;
        this.unidadEjecucionRepository = unidadEjecucionRepository;
        this.rentabilidadService = rentabilidadService;
        this.ofertasService = ofertasService;
        this.pedidosProyectoService = pedidosProyectoService;
        this.tiposGestorDocumentalService = tiposGestorDocumentalService;
        this.mailSender = mailSender;

    }


    /**
     * Método para inicializar y obtener un ProyectosDTO, si se indica un idProyecto se incluye la información del
     * proyecto y si el campo se indica a null, se devuelve un objeto inicializado pero sin información para ser
     * utilizado en el formulario de alta de proyecto
     * @param idProyecto id del proyecto
     * @param usserLogged usuario que esta realizando la operación
     * @return el objeto ProyectosDTO generado
     * @throws IntranetException
     */
    public ProyectosDTO getProyectoDTO(Integer idProyecto, String usserLogged) throws IntranetException{
        if (idProyecto==null){
            throw new IntranetException(PROJECT_ID_IS_NULL);
        }
        log.info("[{}] - Getting proyecto with code {}",usserLogged,
                idProyecto);

        ProyectosDTO proyectosDTO = new ProyectosDTO();

        //Datos del proyecto
        PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
        proyectosDTO.setProyecto(proyecto);

        //Responsables y validadores
        List<PrValidadores> validadoresList = validadoresService.getValidadoresByIdProyecto(idProyecto,usserLogged);
        proyectosDTO.setValidadores(new ArrayList<>());
        if (!validadoresList.isEmpty()){
            for (PrValidadores validador : validadoresList){
                proyectosDTO.getValidadores().add(empleadosRepository.findByIdCiaEmpleadoLimited(
                        validador.getIdCiaEmpleado()));
            }
        }

        //Equipo de trabajo
        proyectosDTO.setEquiposTrabajo(equiposTrabajoRepository.getEmpleadosDelProyectoById(proyecto.getIdProyecto()));

        //Rentabilidad

        //Documentación

        return proyectosDTO;
    }

    public ProyectosDTO createProyectoDTO (ProyectosDTO proyectosDTO) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] createProyecto", userLoggedIn);

        try {
            validateProject(proyectosDTO);
            if (proyectosDTO == null) {
                throw new IntranetException(PROJECT_DTO_IS_NULL);
            }
            //Datos del proyecto

            if(proyectosDTO.getProyecto().getTipoGestorDocumental().getDescripcion().equals("Drive")){
                proyectosDTO.getProyecto().setIdTipoGestorDocumental(1);
                proyectosDTO.getProyecto().getTipoGestorDocumental().setId(1);
            }
            else{
                proyectosDTO.getProyecto().setIdTipoGestorDocumental(2);
                proyectosDTO.getProyecto().getTipoGestorDocumental().setId(2);
            }

            proyectosDTO.getProyecto().setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());


            //Validar responsables y validadores
            if (proyectosDTO.getValidadores()!=null){
                validadoresService.validateValidadores(proyectosDTO.getValidadores(),proyectosDTO.getProyecto().getIdProyecto());

            }else {
                log.error("[{}] - Validators list can not be null for new project", userLoggedIn);
                throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
            }

            // Guardar proyecto
            PrProyectos proyectoCreado = proyectoRepository.saveAndFlush(proyectosDTO.getProyecto());


            //Guardar Responsables y validadores
            validadoresService.saveValidadoresForNewProject(proyectosDTO.getValidadores(),
                    proyectoCreado.getIdProyecto());

            //Guardad equipo de trabajo
            if (proyectosDTO.getEquiposTrabajo()!=null){
                equiposTrabajoService.saveEquipoTrabajo(proyectosDTO.getEquiposTrabajo(), proyectoCreado.getIdProyecto());
            }else {
                log.info("[{}] - Employees list is null for new project with code {}", userLoggedIn,
                        proyectoCreado.getIdProyecto());
            }

            proyectosDTO.setValidadores(new ArrayList<>());
            proyectosDTO.setPedidos(new ArrayList<>());
            proyectosDTO.setOfertas(new ArrayList<>());
            proyectosDTO.setEquiposTrabajo(new ArrayList<>());
            return proyectosDTO;
        }
         catch (Exception e) {
             log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
             errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
             throw e;
    }

    }

    @Override
    public ProyectosDTO updateProyectoDTO (Integer idProyecto, ProyectosDTO proyectosDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] updateProyecto", userLoggedIn);
        try {
            validateProject(proyectosDTO);
            if (proyectosDTO == null) {
                throw new IntranetException(PROJECT_DTO_IS_NULL);
            }
            if (idProyecto == null) {
                throw new IntranetException(PROJECT_ID_IS_NULL);
            }

            //Datos del proyecto
           if(proyectosDTO.getProyecto().getTipoGestorDocumental().getDescripcion().equals("Drive")){
                proyectosDTO.getProyecto().setIdTipoGestorDocumental(1);
                proyectosDTO.getProyecto().getTipoGestorDocumental().setId(1);
           }
           else{
               proyectosDTO.getProyecto().setIdTipoGestorDocumental(2);
               proyectosDTO.getProyecto().getTipoGestorDocumental().setId(2);
           }


           //Validar responsables y validadores
           this.validateResponsableComercial(proyectosDTO.getProyecto());
           if (proyectosDTO.getValidadores()!=null){
               this.validateResponsableTecnico(proyectosDTO.getProyecto(),proyectosDTO.getValidadores());
               validadoresService.validateValidadores(proyectosDTO.getValidadores(),idProyecto);
           }else {
               log.error("[{}] - Validators list can not be null for project with code {}", userLoggedIn, idProyecto);
               throw new IntranetException(PROJECT_VALIDATOR_LIST_IS_NULL);
           }

           //Guardar Proyecto
           proyectoRepository.updateProject(proyectosDTO.getProyecto().getIdProyecto(), proyectosDTO.getProyecto().getNombre(),
                   proyectosDTO.getProyecto().getIdCliente(), proyectosDTO.getProyecto().getIdEstadoProyecto(), proyectosDTO.getProyecto().getLugar(),
                   proyectosDTO.getProyecto().getIdTipoProyecto(), proyectosDTO.getProyecto().getIdTipoDesarrollo(), proyectosDTO.getProyecto().getIdUnidadEjecucion(),
                   proyectosDTO.getProyecto().getIdProyectoPadre(), proyectosDTO.getProyecto().getFechaInicio(), proyectosDTO.getProyecto().getFechaFin(),
                   proyectosDTO.getProyecto().getFechaGarantia(), proyectosDTO.getProyecto().getIdTipoGestorDocumental(), proyectosDTO.getProyecto().getObservaciones(),
                   proyectosDTO.getProyecto().getIdCiaRT(),
                   proyectosDTO.getProyecto().getIdCiaRC());

           //Guardar Responsables y validadores
           validadoresService.updateValidadoresProyecto(proyectosDTO.getValidadores(), idProyecto);

           //Equipos de trabajo
           equiposTrabajoService.updateEquipoTrabajo(proyectosDTO.getEquiposTrabajo(), proyectosDTO.getProyecto().getIdProyecto());


           return proyectosDTO;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    /**
     * Método para obtener la lista de empleados que pueden ser validadores en un proyecto
     * @return lista con los empleados
     */
    public List<EmEmpleados> getEmpleadosCanBeValidators(){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Getting list of employees that can be validators",userLoggedIn);
        try{
            return empleadosRepository.findEmpleadosCanBeValidators();
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /////////////////////////////////////////////////////VALIDACIONES//////////////////////////////////////////////////

    private void validateResponsableTecnico(@NotNull PrProyectos proyecto, @NotNull List<EmEmpleados> validadores)
            throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Started validation of RT for project with code {}",userLoggedIn, proyecto.getIdProyecto());
        EmEmpleados responsableTecnico = null;
        java.sql.Date currentDate = Date.valueOf(LocalDate.now());
        if (proyecto.getResponsableTecnico()!=null){
            responsableTecnico = empleadosRepository.findByIdCiaEmpleado(
                    proyecto.getIdCiaRT());
            if (responsableTecnico.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null){
                log.error("[{}] - Employee with code {} assigned as RT has not project leader role",userLoggedIn,
                        responsableTecnico.getIdCiaEmpleado());
                throw new IntranetException(PROJECT_RT_HAS_NO_ROLE);
            }else if (responsableTecnico.getFechaBajaCia()!=null && responsableTecnico.getFechaBajaCia().getTime()
                    < currentDate.getTime()){
                log.error("[{}] - Employee with code {} has been discharged an can not be RT for project {}",
                        userLoggedIn, responsableTecnico.getIdCiaEmpleado(), proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_RT_IS_DISCHARGED);
            }
        }


        if (responsableTecnico == null && validadores.isEmpty()){
            log.error("[{}] - Project with code {} has not RT and no validators are assigned. A project must " +
                    "have at least one of the 2", userLoggedIn, proyecto.getIdProyecto());
            throw new IntranetException(PROJECT_RT_IS_NULL_AND_NOT_HAS_VALIDATORS);
        }

    }

    private void validateResponsableComercial(@NotNull PrProyectos proyecto) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] - Started validation of RC for project with code {}",userLoggedIn, proyecto.getIdProyecto());
        EmEmpleados responsableComercial;
        java.sql.Date currentDate = Date.valueOf(LocalDate.now());

        if (proyecto.getResponsableComercial()!=null){
            responsableComercial = empleadosRepository.findByIdCiaEmpleado(
                    proyecto.getIdCiaRC());
            if (responsableComercial.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null){
                log.error("[{}] - Employee with code {} assigned as RC has not commercial manager role",userLoggedIn,
                        responsableComercial.getIdCiaEmpleado());
                throw new IntranetException(PROJECT_RC_HAS_NO_ROLE);
            }else if (responsableComercial.getFechaBajaCia()!=null && responsableComercial.getFechaBajaCia().getTime()
                    < currentDate.getTime()){
                log.error("[{}] - Employee with code {} has been discharged an can not be RC for project {}",
                        userLoggedIn, responsableComercial.getIdCiaEmpleado(), proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_RC_IS_DISCHARGED);
            }
        }else {
            log.error("[{}] - RC can not be null",userLoggedIn);
            throw new IntranetException(PROJECT_RC_IS_NULL);
        }
    }
    private void validateProject (ProyectosDTO proyectosDTO) throws IntranetException{

        Integer idProyecto = proyectosDTO.getProyecto().getIdProyecto();
        Integer idCiaRT = proyectosDTO.getProyecto().getIdCiaRT();
        Integer idCiaRC = proyectosDTO.getProyecto().getIdCiaRC();
        String nombre = proyectosDTO.getProyecto().getNombre();
        Date fechaInicio = proyectosDTO.getProyecto().getFechaInicio();
        Date fechaFin = proyectosDTO.getProyecto().getFechaFin();
        Date fechaGarantia = proyectosDTO.getProyecto().getFechaGarantia();
        Calendar date = Calendar.getInstance();
        Calendar dateAux = Calendar.getInstance();
        dateAux.set(date.get(Calendar.YEAR),date.get(Calendar.MONTH),date.get(Calendar.DATE) ,0, 0, 0);
        java.util.Date now = dateAux.getTime();
        PrProyectos proyectoAux;

        if(idProyecto == null) {
            if (nombre == null) {
                log.error("[{}] El campo nombre no puede ser null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NAME_NULL);
            } else {   // Check project not exist already
                proyectoAux = proyectoRepository.findProyectoByNombre(nombre);
                if (proyectoAux != null) {
                    log.error("[{}] Proyecto con nombre {} ya existe. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), proyectoAux.getNombre(), IntranetException.class.getSimpleName());
                 throw new IntranetException(ErroresEnum.PROJECT_ALREADY_EXISTS);
                }
            }
        }
        if (idCiaRC == null) {
            log.error("[{}] El  RC no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROJECT_RC_IS_NULL);
        }
        if (null == idCiaRT) {
            log.error("[{}] El RT no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROJECT_RT_IS_NULL);
        }
        if(proyectosDTO.getProyecto().getIdCliente()==null){
            log.error("[{}] idClient null. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CLIENT_NULL);
        }
        if(clienteRepository.findByIdCliente(proyectosDTO.getProyecto().getIdCliente())==null){
           log.error("[{}] idCliente not valid. Throwing {}",
                   SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
           throw new IntranetException(ErroresEnum.INVALID_ID_CLIENT);
       }
        if(proyectosDTO.getProyecto().getIdEstadoProyecto()==null){
           log.error("[{}] StateProyect null. Throwing {}",
                   SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND);
        }
        if(proyectosDTO.getProyecto().getLugar()==null){
            log.error("[{}]  Place null. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PLACE_NULL);
        }
        if(proyectosDTO.getProyecto().getIdTipoProyecto()==null){
            log.error("[{}] Id project not valid. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_PROJECT_TYPE);
        }
        if(proyectosDTO.getProyecto().getIdTipoDesarrollo()==null){
            log.error("[{}] Id Develop type null. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_TIPO_DESARROLLO_NULL);
        }
        if(proyectosDTO.getProyecto().getIdUnidadEjecucion()==null){
            log.error("[{}] Invalid ejecution unit. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_EXECUTION_UNIT);
        }
            if(proyectosDTO.getProyecto().getTipoGestorDocumental()==null){
            log.error("[{}] Documentation null. Throwing {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.DOCUMENTAL_GESTOR_TYPE_NULL);
        }

        //Validación fechas
        if(fechaFin != null) {
            if ((fechaFin.before(now)) && (fechaInicio.getTime()>=now.getTime())) {
                log.error("[{}] La fecha fin no puede ser anterior a la fecha actual. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_END_DATENOW);
            }
            if (fechaFin.before(fechaInicio)) {
                log.error("[{}] La fecha fin no puede ser anterior a la fecha de inicio. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_END_DATE);
            }
        }
        if(fechaInicio != null && idProyecto == null && fechaFin != null){
           /* if (fechaInicio.getTime() < now.getTime()) {
                log.error("[{}] La fecha de inicio no puede ser anterior a la fecha actual. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_INITIAL_DATENOW);
            }*/
            if (fechaInicio.after(fechaFin)) {
                log.error("[{}] La fecha de inicio no puede ser posterior a la fecha fin. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_INITIAL_DATE);
            }

        }
        if(fechaGarantia != null && fechaFin != null && fechaGarantia.before(fechaFin)){
            log.error("[{}] La fecha de garantía no puede ser anterior a la fecha fin. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_FINAL_DATE);
        }


        validateParamLength(proyectosDTO);
    }

    private void validateParamLength(ProyectosDTO proyectosDTO) throws IntranetException{

        if(proyectosDTO.getProyecto().getNombre() != null && proyectosDTO.getProyecto().getNombre().length() > 125 ){
            log.error("[{}] El campo nombre del proyecto no puede exceder 125 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
        if(proyectosDTO.getProyecto().getObservaciones() != null && proyectosDTO.getProyecto().getObservaciones().length() > 300 ){
            log.error("[{}] El campo observaciones del proyecto no puede exceder 300 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

//
//
//    /**
//     * Metodo utilizado para guardar/editar un proyecto
//     */
//
//    public String saveAllProyecto(HttpServletRequest request, String usserLoogedIn) throws Exception {
//      try {
//          //validamos que el proyecto esté completo
//          PanelProyectoDTO proyectoDTO=createDTO(request,usserLoogedIn);
//          validateDTOProject(proyectoDTO, usserLoogedIn,empleado);
//            //Para los correos: Tipo del correo, correos
//            HashMap<String, List<Mail>> mapaCorreos = new HashMap<>();
//            boolean cambioEstado = false;
//            boolean cambioEstadoCorreo = false;
//            String stringBuilder=null;
//            PrProyectos proyecto = proyectoRepo.findProyectoById(proyectoDTO.getProyecto().getIdProyecto());
//          validateStatusProject(proyecto,proyectoDTO,empleado);
//          if (proyecto != null) {
//                Integer proyectoPadre = proyecto.getIdProyectoPadre();
//                //////////////////// Control del cambio de estado del proyecto para enviar correos y rentabilidad //////////////
//                Integer estadoAnterior = proyecto.getIdEstadoproyecto();
//                Integer estadoActual = proyectoDTO.getProyecto().getIdEstadoproyecto();
//                EmEmpleados empleadoPersisitido= SecurityUtils.getCurrentUser();
//                validateStatusProject(proyecto,proyectoDTO,empleadoPersisitido);
//                //Si está en acuerdo o pedido actualmente
//                if (estadoAnterior.equals(PROPUESTA) && (estadoActual.equals(ACUERDO) || estadoActual.equals(PEDIDO))) {
//                    cambioEstado = true;
//                }
//                //Si cambia de estado tenemos que avisar con un correo
//                if (!estadoActual.equals(estadoAnterior)) {
//                    cambioEstadoCorreo = true;
//                }
//                // Correo a sistemas para que creen las carpetas necesarias del gestor documental
//                List<Integer> estadosAnterioresProyecto = proyectoRepo.getEstadosAnterioresProyecto(proyectoDTO.getProyecto().getIdProyecto());
//                if (estadosAnterioresProyecto.isEmpty()) {
//                    if ((proyectoDTO.getProyecto().getIdTipoGestorDocumental() == 1) && cambioEstadoCorreo &&
//                            ((estadoActual.equals(ACUERDO) && !estadoAnterior.equals(PEDIDO)) || (!estadoAnterior.equals(ACUERDO) && estadoActual.equals(PEDIDO)))) {
//                        mapaCorreos.put("correoGestorDocumental", CrearCorreoGestorDocumental(proyectoDTO,usserLoogedIn));
//                    }
//                }
//                boolean guardar = saveOrUpdateProyecto(proyectoDTO.getProyecto(),usserLoogedIn);
//                //se da de alta un nuevo proyecto
//                if (guardar) {
//                    MultipartHttpServletRequest multiPartRequest = (MultipartHttpServletRequest) request;
//                    Map<String, MultipartFile> files = multiPartRequest.getFileMap();
//                    Map<String, MultipartFile> filesOfertas = createMapOfertas(files, proyectoDTO.getOfertasNuevas(), proyectoDTO,usserLoogedIn);
//
//                    /////// Validadores ///////
////                    saveOrDeleteValidadores(proyectoDTO.getValidadores(), proyectoDTO.getValidadoresAEliminar(), proyectoDTO,usserLoogedIn);
//
//                    /////// Pedidos ///////
//                    pedidosProyectoService.controlPedidos(proyectoDTO.getPedidosNuevos(), proyectoDTO.getPedidosEditados(),
//                            proyectoDTO.getPedidosAEliminar(), proyectoDTO.getProyecto().getIdProyecto());
//
//                    /////// Equipo de trabajo ///////
//                    List<PrEquiposTrabajo> equipo = proyectoDTO.getEquipo();
//                    if (equipo!=null) {
//                        for(PrEquiposTrabajo integranteEquipo: equipo){
//                            List<PrEquiposTrabajo> equipoTrabajo=equiposTrabajoRepository.findById(integranteEquipo.getEmpleado().getIdCiaEmpleado());
//                            List<Mail> nuevosmpleadosEquipoTrabajoResponse = equiposTrabajoService.asignarEquipoTrabajo(equipoTrabajo, proyectoDTO.getProyecto().getIdProyecto(),usserLoogedIn);
//                            mapaCorreos.put("equipoTrabajo",nuevosmpleadosEquipoTrabajoResponse);
//                        }
//                    }
//
//                    /////// PrOfertas ///////
//                    ofertasService.controlOfertas(proyectoDTO, filesOfertas, SecurityUtils.getCurrentUserLogin());
//                    validateProyectoEstadosAndOfertas(proyectoDTO,usserLoogedIn);
//                    /////// Tabla Ejecucion Rentabilidad ///////
//                   List<RtEjecuciones> tablaEjecucion = proyectoDTO.getEjecuciones();
//                    if (tablaEjecucion != null) {
//                        rentabilidadService.updateDatosEjecucion(proyectoDTO.getProyecto().getIdProyecto(),tablaEjecucion,usserLoogedIn);
//                    }
//                    RtEstadosRentabilidad estadosRentabilidad = proyectoDTO.getEstadosRentabilidad();
//
//                    /////// Guardado Estados Rentabilidad ///////
//                    if (estadosRentabilidad != null) {
//                       List<Mail> correosEstadosRentabilidad = rentabilidadService.saveEstadosRentabilidad(proyectoDTO.getProyecto().getIdProyecto(),estadosRentabilidad, cambioEstado,usserLoogedIn);
//                        mapaCorreos.put("EstadosRentabilidad", correosEstadosRentabilidad);
//                    }
//                    //En el caso de que sea un proyecto hijo, calcular la rentabilidad actual-final del padre como la media de sus hijos */
//                    Integer idPadre = proyectoDTO.getProyecto().getIdProyectoPadre();
//                    if (idPadre != 0 && estadosRentabilidad != null) {
//                        //List<Mail> correoPadre = rentabilidadService.rentabilidadActualFinalPadre(proyectoDTO);
//                        //mapaCorreos.put("RentabilidadFinalPadre", correoPadre);
//                    }
//
//
//                    /////// Eliminar datos Tabla Ejecucion Rentabilidad cuando Director reduce fecha fin ///////
//                    List<RtEjecuciones> datosEjecucionEliminar = proyectoDTO.getEjecucionesEliminar();
//                    if (datosEjecucionEliminar != null) {
//                        deleteEjecuciones(proyectoDTO.getProyecto().getIdProyecto(), datosEjecucionEliminar);
//                        log.info("Datos Ejecución Eliminados correctamente");
//                    }
//
//                    //Envío de mail a Responsable Técnico en caso de haber ampliado el presupuesto
//                    if (proyectoDTO.isMasPresupuesto()) {
//                        List<Mail> correoAmpliarPresupuesto = new ArrayList<>();
//
//                        String textoSubject = String.format(MailConstants.AMPLIACION_PRESUPUESTO_SUBJECT, proyectoDTO.getProyecto().getIdProyecto(),
//                                proyectoDTO.getProyecto().getNombre());
//                        String textoBody = String.format(MailConstants.AMPLIACION_PRESUPUESTO_BODY, proyectoDTO.getProyecto().getIdProyecto());
//
//                        correoAmpliarPresupuesto.add(new Mail(empleadosRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getIdCiaRT()).getEmail(), "", textoSubject, textoBody));
//                        correoAmpliarPresupuesto.add(new Mail(empleadosRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getIdCiaRC()).getEmail(), "", textoSubject, textoBody));
//                        mapaCorreos.put("AmpliarPresupuesto", correoAmpliarPresupuesto);
//                    }
//
//                    /// Envio de correos de rentabilidad
//                    if (proyecto == null) {
//                        //Envío mail a Responsable Comercial al crear un proyecto nuevo y asignarle como hijo de uno suyo
//                        if (proyectoDTO.getProyecto().getIdProyectoPadre() != 0) {
//                            List<Mail> correoNuevoProyectoHijo = new ArrayList<>();
//                            String textoSubject = String.format(MailConstants.ASOCIACION_HIJO_SUBJECT, proyectoDTO.getProyecto().getIdProyecto(),
//                                    proyectoDTO.getProyecto().getIdProyectoPadre());
//                            String textoBody = String.format(MailConstants.ASOCIACION_HIJO_BODY, proyectoDTO.getProyecto().getIdProyecto(),
//                                    proyectoDTO.getProyecto().getNombre(),
//                                    proyectoDTO.getProyecto().getIdProyectoPadre(),
//                                    proyectoRepo.findProyectoById(proyectoDTO.getProyecto().getIdProyectoPadre()).getNombre());
//                            correoNuevoProyectoHijo.add(new Mail(
//                                    empleadosRepository.findByIdCiaEmpleado(proyectoRepo.findProyectoById(proyectoDTO.getProyecto().getIdProyectoPadre()).getIdCiaRC()).getEmail(),
//                                    "", textoSubject, textoBody));
//                            mapaCorreos.put(CAMBIOS_PROYECTO_PADRE_HIJO, correoNuevoProyectoHijo);
//                        }
//                    } else {
//                        List<Mail> correoProyectoCambiaPadre = new ArrayList<>();
//                        //Envío mail a Responsable Comercial al modificar un proyecto cambiando de padre
//                        if (!proyectoPadre.equals(proyectoDTO.getProyecto().getIdProyectoPadre()) &&
//                                proyectoDTO.getProyecto().getIdProyectoPadre() != 0) {
//                            log.info("[{}] - saveAllProyecto - Creando Mail para el responsable comercial para notificar cambios en proyecto Padre/hijo", usserLoogedIn);
//
//                            String textoSubject = String.format(MailConstants.ASOCIACION_HIJO_SUBJECT, proyectoDTO.getProyecto().getIdProyecto(),
//                                    proyectoDTO.getProyecto().getIdProyectoPadre());
//                            String textoBody = String.format(MailConstants.ASOCIACION_HIJO_BODY, proyectoDTO.getProyecto().getIdProyecto(),
//                                    proyectoDTO.getProyecto().getNombre(),
//                                    proyectoDTO.getProyecto().getIdProyectoPadre(),
//                                    proyectoDTO.getProyecto().getIdProyectoPadre());
//
//                            correoProyectoCambiaPadre.add(new Mail(
//                                    empleadosRepository.findByIdCiaEmpleado(proyectoRepo.findProyectoById(proyectoDTO.getProyecto().getIdProyectoPadre()).getIdCiaRC()).getEmail(),
//                                    "", textoSubject, textoBody));
//                        }
//                        //Envío mail Responsable Comercial al modificar un proyecto desasignando el padre
//                        if (!proyectoPadre.equals(proyectoDTO.getProyecto().getIdProyectoPadre()) && proyectoPadre != 0) {
//                            log.info("[{}] - saveAllProyecto - Creando Mail para el responsable comercial para notificar desasignacion del proyecto padre", usserLoogedIn);
//                            String textoSubject = String.format(MailConstants.DESASOCIACION_HIJO_SUBJECT, proyectoPadre,
//                                    proyectoDTO.getProyecto().getIdProyectoPadre());
//                            String textoBody = String.format(MailConstants.DESASOCIACION_HIJO_BODY, proyectoDTO.getProyecto(),
//                                    proyectoDTO.getProyecto().getNombre(),
//                                    proyectoPadre,
//                                    proyectoPadre);
//
//                            correoProyectoCambiaPadre.add(new Mail(
//                                    empleadosRepository.findByIdCiaEmpleado(proyectoRepo.findProyectoById(proyectoPadre).getIdCiaRC()).getEmail(),
//                                    "", textoSubject, textoBody));
//                        }
//                        mapaCorreos.put(CAMBIOS_PROYECTO_PADRE_HIJO, correoProyectoCambiaPadre);
//                    }
//                }
//                stringBuilder = "proyecto: " + proyectoDTO.getProyecto().getIdProyecto() + "\n";
//                sendMailsSaveAllProyecto(mapaCorreos,usserLoogedIn);
//            }
//          return stringBuilder;
//        } catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//
//
//    /**
//     *Método para saber si se guarda o se edita un proyecto , en función de si su fecha de alta es nula o no
//     * @param proyecto proyecto que se está modificando o guardando
//     * @param usserLoggedIn información del usuario que realiza la acción
//     * @return true si el proyecto existe y se están modificando su campos o false si el proyecto no existía con anterioridad
//     * @throws Exception
//     */
//        private boolean saveOrUpdateProyecto(PrProyectos proyecto,String usserLoggedIn) throws Exception {
//            try{
//                    boolean existe=false;
//                    //guardar un proyecto, como la fecha de alta se modifica con un trigger, si es nulo es que aún no ha pasado por la BDD
//                    if(proyecto.getFechaAlta() == null){
//                        proyectoRepo.save(setContrato(proyecto,usserLoggedIn));
//                    }
//                    else{
//                        updateProyecto(proyecto,usserLoggedIn);
//                        existe=true;
//                    }
//                    return existe;
//                } catch (Exception e) {
//                    log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
//                    errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
//                    throw e;
//                }
//            }
//
//    /**
//     * Crea un nuevo proyecto
//     * @param proyecto nuevo proyecto a crear
//     * @param usserLoggedIn información del usuario que realiza la acción
//     * @return el proyecto nuevo que se ha creado
//     * @throws IntranetException
//     */
//    public PrProyectos setContrato(PrProyectos proyecto,String usserLoggedIn) throws IntranetException {
//        try {
//            validateProyecto(proyecto,usserLoggedIn);
//            proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
//            return proyectoRepo.save(proyecto);
//
//        } catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//    /**
//     * Modifica un proyecto que ya está en la BDD
//     * @param proyecto el proyecto que se edita
//     * @param usserLoggedIn información del usuario que realiza la accion
//     * @return el proyecto editado
//     * @throws Exception
//     */
//    public PrProyectos updateProyecto(PrProyectos proyecto,String usserLoggedIn) throws Exception {
//        try{
//            validateProyecto(proyecto, usserLoggedIn);
//            validateProyectsConflicts(proyecto, usserLoggedIn);
//            PrProyectos proyectoEnBDD = proyectoRepo.findById(proyecto.getIdProyecto()).orElse(null);
//            List<PrOfertas> tieneOfertaAsociada = ofertasRepository.findByProyecto(proyecto.getIdProyecto());
//            PrProyectos result;
//            boolean enviarCorreoAlManager = false;
//            if (proyectoEnBDD != null) {
//                proyectoEnBDD.setNombre(proyecto.getNombre());
//                proyectoEnBDD.setFechaInicio(proyecto.getFechaInicio());
//                proyectoEnBDD.setIdCliente(proyecto.getIdCliente());
//                proyectoEnBDD.setIdEstadoproyecto(proyecto.getIdEstadoproyecto());
//                proyectoEnBDD.setLugar(proyecto.getLugar());
//                proyectoEnBDD.setTipoProyecto(proyecto.getIdTipoproyecto());
//                proyectoEnBDD.setIdTipoDesarrollo(proyecto.getIdTiposDesarrollo());
//                proyectoEnBDD.setIdUnidadEjecucion(proyecto.getIdUnidadEjecucion());
//                proyectoEnBDD.setFechaFin(proyecto.getFechaFin());
//                proyectoEnBDD.setTipoGestorDocumental(proyecto.getTipoGestorDocumental());
//                proyectoEnBDD.setProyectopadre(proyecto.getIdProyectoPadre());
//                proyectoEnBDD.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
//                result = proyectoRepo.save(proyectoEnBDD);
//                if (null != proyectoEnBDD.getFechaFin()) {
//                    enviarCorreoAlManager = proyecto.getIdCiaRC() != null && (proyectoEnBDD.getFechaFin().compareTo(proyecto.getFechaFin()) < 0) && (
//                            proyectoEnBDD.getIdEstadoproyecto().equals(FINALIZADA) && proyecto.getIdEstadoproyecto().equals(FINALIZADA));
//                }
//            }
//            else{
//                proyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
//                result=proyectoRepo.save(proyecto);
//            }
//            if (!tieneOfertaAsociada.isEmpty() && (!proyectoEnBDD.getNombre().equals(proyecto.getNombre())
//                    || !clienteRepository.findByIdCliente(proyectoEnBDD.getIdCliente()).equals(clienteRepository.findByIdCliente(proyecto.getIdCliente())))) {
//                PathCreator.updatePath(proyecto, proyectoEnBDD, ofertasRepository,clienteRepository);
//            }
//
//            /* Notificacion de actualizacion de proyecto*/
//
//            if (enviarCorreoAlManager) {
//                List<String> emails = new ArrayList<>();
//                String emailsResponsables = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRC()).getEmail();
//                emails.add(emailsResponsables);
//                alarmaEventoManager.triggerUpdatedProject(emails,proyecto,usserLoggedIn,usserLoggedIn);
//            }
//            return result;
//        }catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, usserLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, usserLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//
//    /** Este metodo actualiza las fechas del proyecto padre con las del hijo (se pide confirmacion en front)
//     * y de ser asi la actualiza
//     * @param proyecto - el proyecto que se ha modificado o guardado
//     * @return responseEntity del estado
//     */
//    private PrProyectos updateFechasProyectoPadre(PrProyectos proyecto,String userLoggedIn) throws IntranetException {
//        try {
//            validateProyecto(proyecto,userLoggedIn);
//            boolean padre = proyectoRepo.isProyectFather(proyecto.getIdProyecto());
//            PrProyectos proyectoPadre=null;
//            if ((proyecto.getFechaGarantia() != null || proyecto.getFechaInicio() != null || proyecto.getFechaFin() != null)&& !padre) {
//                    // Si el proyecto no es padre toca actualizar las fechas de  de su padre (si tiene padre)
//                if (proyecto.getIdProyectoPadre() != null && proyecto.getIdProyectoPadre() != 0 ) {
//                    proyectoPadre= proyectoRepo.findProyectoById(proyecto.getIdProyectoPadre());
//                    if(proyecto.getFechaGarantia()!=null && proyectoPadre.getFechaGarantia() != null && proyectoPadre.getFechaGarantia().before(proyecto.getFechaGarantia())){
//                            proyectoPadre.setFechaGarantia(proyecto.getFechaGarantia());
//                        }
//                        if (proyectoPadre.getFechaFin() != null && proyecto.getFechaFin()!=null && proyectoPadre.getFechaFin().before(proyecto.getFechaFin())) {
//                            proyectoPadre.setFechaFin(proyecto.getFechaFin());
//                        }
//                    }
//            }
//            return  proyectoRepo.save(proyectoPadre);
//        }catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//    /**
//     * Manda correos despues de temrinar un guardado de proyecto
//     * @param mapacorreos los correos que se quieren mandar divididos por el rol al que se manda
//     * @param userLoggedIn información del usuario que realiza la acción
//     * @throws MessagingException
//     */
//    public void sendMailsSaveAllProyecto(Map<String, List<Mail>> mapacorreos, String userLoggedIn) throws MessagingException {
//        try{
//            List<Mail> equipoTrabajo = mapacorreos.get("equipoTrabajo");
//            List<Mail> estadosRentabilidad = mapacorreos.get("EstadosRentabilidad");
//            List<Mail> ampliarPresupuesto = mapacorreos.get("AmpliarPresupuesto");
//            List<Mail> cambiosProyectoPadreHijo = mapacorreos.get(CAMBIOS_PROYECTO_PADRE_HIJO);
//            List<Mail> correoGestorDocumental = mapacorreos.get("correoGestorDocumental");
//            List<Mail> correoPadre = mapacorreos.get("RentabilidadFinalPadre");
//
//            // Mail equipo de trabajo
//            if(!equipoTrabajo.isEmpty()) {
//                    for (Mail aux : equipoTrabajo) {
//                        mailSender.send(aux.getTo(), aux.getCc(), aux.getSubject(), aux.getBody());
//                    }
//            }
//            // Mail EstadosRentabilidad
//            if(!estadosRentabilidad.isEmpty()) {
//                    for(Mail aux: estadosRentabilidad){
//                        mailSender.send(aux.getTo(),aux.getCc(),aux.getSubject(),aux.getBody());
//                    }
//            }
//            //Mail Rentabilidad Final Padre
//            if(correoPadre!=null){
//                if(!correoPadre.isEmpty()){
//                    for(Mail aux: correoPadre){
//                        mailSender.send(aux.getTo(),aux.getCc(),aux.getSubject(),aux.getBody());
//                    }
//                }
//            }
//            // Mail EstadosRentabilidad
//            if(!ampliarPresupuesto.isEmpty()) {
//                    for (Mail aux : ampliarPresupuesto) {
//                        mailSender.send(aux.getTo(), aux.getCc(), aux.getSubject(), aux.getBody());
//                    }
//            }
//            // Mail nuevoProyectoHijo
//            if(cambiosProyectoPadreHijo!=null && !cambiosProyectoPadreHijo.isEmpty()) {
//                    for (Mail aux : cambiosProyectoPadreHijo) {
//                        mailSender.send(aux.getTo(), aux.getCc(), aux.getSubject(), aux.getBody());
//                    }
//            }
//            // Mail Gestor documental
//            if(correoGestorDocumental!=null) {
//                if (!correoGestorDocumental.isEmpty()) {
//                    for (Mail aux : correoGestorDocumental) {
//                        mailSender.send(aux.getTo(), aux.getCcArray(), aux.getSubject(), aux.getBody());
//                    }
//                }
//            }
//        }catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//
//    }
//
//    /** Inserta los ficheros de las ofertas en un mapa para su posterior guardado
//     * @return Map<String, MultipartFile> con los ficheros añadidos
//     */
//    /**
//     * Inserta los ficheros de ofertas en un mapa
//     * @param fileMap mapa de ofertas
//     * @param ofertas ofertas que se guardan en el proyecto
//     * @param proyectoDTO proyecto con ofertas
//     * @param userLoggedIn información del usuario que realiza la acción
//     * @return mapa con los ficheros de las ofertas y su url
//     */
//    private Map<String, MultipartFile> createMapOfertas(Map<String, MultipartFile> fileMap, List<PrOfertas> ofertas, PanelProyectoDTO proyectoDTO, String userLoggedIn) {
//        try{
//            Map<String, MultipartFile> result = new HashMap<>();
//            if(!ofertas.isEmpty()){
//                for (PrOfertas oferta : ofertas){
//                    for (String key : fileMap.keySet()){
//                        MultipartFile file = fileMap.get(key);
//                        String[] pathsURL = oferta.getURL().split("@@@");
//                        pathsURL[0]=proyectoDTO.getProyecto().getIdProyecto().toString();
//                        String fileName = pathsURL[3];
//                        if(file.getOriginalFilename().equals(fileName)){
//                            result.put(oferta.getURL(), file);
//                        }
//                    }
//                }
//            }
//            return result;
//        }catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//
//    }
//
//    /**
//     * Modifica la lista de validadores
//     * @param newValidadores nuevos validadores
//     * @param deleteValidadores validadores eliminados
//     * @param proyectoDTO proyecto al ques e desea modificar validadores
//     * @param userLoggediN información del usuario que realiza la acción
//     * @throws Exception
//     */
//    public void saveOrDeleteValidadores(List<PrValidadores> newValidadores, List<PrValidadores> deleteValidadores, PanelProyectoDTO proyectoDTO,String userLoggediN) throws Exception{
//        if(!newValidadores.isEmpty()){
//            for (int i =0; i<newValidadores.size();i++){
//                EquipoTrabajoId empleadosProyectoId = new EquipoTrabajoId();
//                empleadosProyectoId.setEmpleado(newValidadores.get(i).getEpid().getEmpleado());
//                empleadosProyectoId.setProyecto(proyectoDTO.getProyecto());
//                newValidadores.get(i).setEpid(empleadosProyectoId);
//            }
//            try{
//                validadoresService.setValidador(newValidadores,userLoggediN);
//            } catch(Exception e){
//                throw new IntranetException(ErroresEnum.projecValidadoresGeneralError);
//            }
//        }
//
//        if(!deleteValidadores.isEmpty()){
//            try{
//                validadoresService.deleteValidadores(deleteValidadores,userLoggediN);
//            } catch(Exception e){
//                log.info("error al eliminar validadores");
//                throw new IntranetException(ErroresEnum.projecValidadoresGeneralError);
//            }
//        }
//    }
//
//
//    /**
//     * Obtiene los siguientes estados en los que puede estar el proyecto
//     * @param estadoActualProyecto - entero que contiene el id del estado
//     * @param userLoggedIn  información del usuario que realiza la acción
//     * @return Lista de los siguientes posibles estados del validador
//     * @throws IntranetException
//     */
//    public List<Integer> getSiguienteEstadoByEstadoActual(Integer estadoActualProyecto,String userLoggedIn) throws IntranetException{
//        try{
//            validateEstadoActualProyecto(estadoActualProyecto,userLoggedIn);
//            TransicionEstadosProyectoOnStartupCache ctTransicionEstadosProyectoCache = TransicionEstadosProyectoOnStartupCache.getInstance();
//            return ctTransicionEstadosProyectoCache.getAllCtTransicionEstadosProyectoEstadoSiguienteById(estadoActualProyecto);
//
//        }
//        catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//
//    /** Metodo que elimina los datos de rentabilidad de la tabla ejecucion de la base de datos*/
//
//    public void deleteEjecuciones(Integer idProyecto, List<RtEjecuciones> datosEjecucionEliminar){
//        for(RtEjecuciones r : datosEjecucionEliminar){
//            Date mes = r.getMes();
//            int idCalculo = r.getIdTipoCalculoRentabilidad();
//            try{
//                rtEjecucionesRepository.delete(idProyecto,idCalculo,mes);
//            } catch (Exception e) {
//                log.error(e);
//            }
//        }
//    }
//
//
//    /**
//     * Comprueba si tiene analistas en el equipo de trabajo y sus horas imputadas en el proyecto
//     * @param idProyecto id del proyecto
//     * @param puestosAnalysts puestos de analistas
//     * @param userLoggedIn información del usuario que realiza la acción
//     * @return si hay analistas en el proyecto
//     * @throws IntranetException
//     */
//    public boolean projectWithAnalysts(Integer idProyecto, List<Integer> puestosAnalysts,String userLoggedIn) throws IntranetException{
//        try{
//            validateIdProyecto(idProyecto,userLoggedIn);
//            boolean hasAnalysts = false;
//            boolean projectWithAnalysts = equiposTrabajoRepository.areAnalystsInProject(puestosAnalysts, idProyecto);
//            boolean iaProjectWithAnalysts = imputacionesActividadRepository.areAnalystsInProject(puestosAnalysts, idProyecto);
//            if(projectWithAnalysts || iaProjectWithAnalysts){
//                hasAnalysts = true;
//            }
//
//            return hasAnalysts;
//        }  catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//
//    }
//
//    /** Crea el bean con los datos de guardado de proyecto extrayendolos de la request que llega del front
//     * @param request Petición con los datos a traducir
//     * @param usserLoggedIn información del usuario que realiza la acción
//     * @return DTO con los datos de la petición
//     */
//    public PanelProyectoDTO createDTO (HttpServletRequest request,String usserLoggedIn){
//        Gson gson = new GsonBuilder()
//                .registerTypeAdapter(RtEjecuciones.class, new RentabilidadEjecucionAdapter())
//                .registerTypeAdapter(java.util.Date.class, new DateTimeAdapter())
//                .registerTypeAdapter(Date.class, new DateTimeAdapterSQL())
//                .create();
//        MultipartHttpServletRequest multiPartRequest = (MultipartHttpServletRequest) request;
//        PanelProyectoDTO panelProyectoDTO;
//        panelProyectoDTO = gson.fromJson(multiPartRequest.getParameter("data"), PanelProyectoDTO.class);
//        panelProyectoDTO.setEquipo(gson.fromJson(panelProyectoDTO.getEquipoJson(), List.class));
//        Map<String, MultipartFile> files = multiPartRequest.getFileMap();
//        panelProyectoDTO.setPedidosNuevos(insertnewPedidos(files, panelProyectoDTO).getPedidosNuevos());
//        panelProyectoDTO.setPedidosEditados(insertUpdatedPedidos(files, panelProyectoDTO).getPedidosEditados());
//        return panelProyectoDTO;
//    }
//
//    /** Inserta los nuevos pedidos en el DTO
//     * @param fileMap mapa con los ficheros a añadir
//     * @param proyectoDTO DTO al que añadir los ficheros
//     * @return PanelProyectoDTO con los ficheros añadidos
//     */
//    private PanelProyectoDTO insertnewPedidos(Map<String, MultipartFile> fileMap, PanelProyectoDTO proyectoDTO){
//        if(!proyectoDTO.getPedidosNuevos().isEmpty()){
//            for (PedidoDTO pedido : proyectoDTO.getPedidosNuevos()){
//                for (Long i = 0L; fileMap.containsKey("newPedidos" + i); i++){
//                    MultipartFile file = fileMap.get("newPedidos" + i);
//                    if(file.getOriginalFilename().equals(pedido.getNombreFichero())){
//                        pedido.setFile(file);
//                    }
//                }
//            }
//        }
//
//        return proyectoDTO;
//    }
//
//    /** Inserta los pedidos modificados en el DTO
//     * @param fileMap mapa con los ficheros a añadir
//     * @param proyectoDTO DTO al que añadir los ficheros
//     * @return PanelProyectoDTO con los ficheros añadidos
//     */
//    private PanelProyectoDTO insertUpdatedPedidos(Map<String, MultipartFile> fileMap, PanelProyectoDTO proyectoDTO){
//        String usserLoggedIn = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - insertUpdatedPedidos", usserLoggedIn);
//
//        if(!proyectoDTO.getPedidosEditados().isEmpty()){
//            for (PedidoDTO pedido : proyectoDTO.getPedidosEditados()){
//                for (int i = 0; fileMap.containsKey("updatePedidos" + i); i++){
//                    MultipartFile file = fileMap.get("updatePedidos" + i);
//                    if(file.getOriginalFilename().equals(pedido.getNombreFichero())){
//                        pedido.setFile(file);
//                    }
//                }
//            }
//        }
//
//        return proyectoDTO;
//    }
//
//    /**
//     * Método que genera los correos para crear un gestor documental
//     * @param proyectoDTO DTO con los datos del proyecto
//     * @param usserLoggedIn información del usuario que realiza la acción
//     * @return lista con os emails para generar el gestor documental
//     * @throws IntranetException
//     */
//    public List <Mail> CrearCorreoGestorDocumental(PanelProyectoDTO proyectoDTO,String usserLoggedIn ) throws IntranetException {
//        try{
//            List <Mail> correosGestorDocumental = new ArrayList<>();
//            //Correos del responsable comercial, responsable técnico y director
//            String[] correoRCyRTyDirector = new String[3];
//            EmEmpleados empleadoRT = empleadosRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getIdCiaRT());
//            EmEmpleados empleadoRC = empleadosRepository.findByIdCiaEmpleado(proyectoDTO.getProyecto().getIdCiaRC());
//            CtUnidadesEjecucion unidadEjecucion= unidadEjecucionRepository.getOne(proyectoDTO.getProyecto().getIdUnidadEjecucion());
//            EmEmpleados empleadoDirectorProyecto =empleadosRepository.findByIdCiaEmpleado(unidadEjecucion.getIdCiaDirector());
//
//
//            String projectLeader = empleadoRT.getNombre()+" "+ empleadoRT.getPrimerApellido() + " " + empleadoRT.getSegundoApellido();
//            String projectLeaderconTAMYPM = getTAMYPM(proyectoDTO, projectLeader,usserLoggedIn);
//
//            correoRCyRTyDirector[0] = empleadoRT.getEmail();
//            correoRCyRTyDirector[1] = empleadoRC.getEmail();
//            correoRCyRTyDirector[2] = empleadoDirectorProyecto.getEmail();
//
//            String teamCorreo = obtenerStringTeamCorreo(proyectoDTO, empleadoRT);
//            String textoSubject = String.format(MailConstants.GESTOR_DOCUMENTAL_SUBJECT,proyectoDTO.getProyecto().getIdProyecto(),
//                    proyectoDTO.getProyecto().getNombre());
//            String textoBody = String.format(MailConstants.GESTOR_DOCUMENTAL_BODY, proyectoDTO.getProyecto().getIdProyecto(),
//                    proyectoDTO.getProyecto().getNombre(), empleadoRC.getNombre(),empleadoRC.getPrimerApellido(),empleadoRC.getSegundoApellido(),
//                    projectLeaderconTAMYPM, teamCorreo);
//
//            correosGestorDocumental.add(new Mail(env.getProperty(MailConstants.CORREO_INTERNO), correoRCyRTyDirector, textoSubject, textoBody));
//            return  correosGestorDocumental;
//        }catch (Exception e) {
//        log.error(LOG_ERROR_RESPONSE, usserLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//        errorLog.error(ERROR_LOG_RESPONSE, usserLoggedIn, Utilities.printStackTrace(e));
//        throw e;
//        }
//    }
//
//    /**
//     * Método que devuelve un string compuesto por los nombres de toso los componentes de un equipo dde un proyecto
//     * @param proyectoDTO
//     * @return String teamProyecto
//     */
//    private String obtenerStringTeamCorreo(PanelProyectoDTO proyectoDTO, EmEmpleados empleadoRT)
//    {
//        String teamProyecto = "";
//        List<PrEquiposTrabajo> listaEmpleados = proyectoDTO.getEquipo();
//        for(PrEquiposTrabajo integranteEquipo: listaEmpleados) {
//            if(!integranteEquipo.getEmpleado().getIdCiaEmpleado().equals(empleadoRT.getIdCiaEmpleado())) {
//                EmEmpleados empleadoProyecto = empleadosRepository.findByIdCiaEmpleado(integranteEquipo.getEmpleado().getIdCiaEmpleado());
//                teamProyecto += empleadoProyecto.getNombre() + " " + empleadoProyecto.getPrimerApellido() + " " + empleadoProyecto.getSegundoApellido() + ".";
//            }
//        }
//        return teamProyecto;
//    }
//    /**
//     * Método que devuelve el String formado por el PL, TAM y PM de un proyecto para enviarlo en el correo de solicitud de carpeta en Drive
//     * @param proyectoDTO proyecto del que se quieren obtener los responsables técnicos y comerciales
//     * @param projectLeader string con el leader del proyecto
//     * @return String con los nosmbres de los responsables dle proyecto
//     * @throws IntranetException
//     */
//    public String getTAMYPM(PanelProyectoDTO proyectoDTO, String projectLeader,String userLoggedIn) throws IntranetException {
//        try{
//            Integer idProyecto=proyectoDTO.getProyecto().getIdProyecto();
//            List<EmEmpleados> empleadoPM = empleadosRepository.getPMProyecto(idProyecto);
//            List<EmEmpleados> empleadoTAM = empleadosRepository.getTAMProyecto(proyectoDTO.getProyecto().getIdProyecto());
//            validateDTOProject(proyectoDTO,userLoggedIn,empleado);
//            validateEmpleadoTAMEmpleadoPM(empleadoTAM,empleadoPM,userLoggedIn);
//            if (empleadoTAM != null && !empleadoTAM.isEmpty()) {
//                projectLeader = projectLeader + ", " + empleadoTAM.get(0).getNombre() + " " + empleadoTAM.get(0).getPrimerApellido() + " " + empleadoTAM.get(0).getSegundoApellido();
//            }
//
//            if (empleadoPM != null && !empleadoPM.isEmpty()) {
//                projectLeader = projectLeader + ", " + empleadoPM.get(0).getNombre() + " " + empleadoPM.get(0).getPrimerApellido() + " " + empleadoPM.get(0).getSegundoApellido();
//            }
//            return projectLeader;
//        }catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//
//    }
//
//    /**
//     * Obtiene la información de la familia de proyectos, en caso de que sea padre o tenga un padre
//     * @param proyecto proyecto del que se desea obtener la información
//     * @param userLoggedIn usuario que realiza la acción
//     * @return información de la familai del proyecto
//     * @throws IntranetException
//     */
//    public JSONObject getProjectFamilyInfo(PrProyectos proyecto,String userLoggedIn) throws IntranetException {
//        try{
//            validateProyecto(proyecto,userLoggedIn);
//            HashMap<String, Object> objetoRespuesta = new HashMap<>();
//            if (proyecto.getIdProyecto() != null || proyecto.getIdProyectoPadre() != null) {
//                if ( proyectoRepo.isProyectFather(proyecto.getIdProyecto())) {
//                    if (proyecto.getIdProyecto() != 0) {
//                        objetoRespuesta.put(PADRE, true);
//                        objetoRespuesta.put(HIJO, false);
//                        //Comrpobamos las fechas más altas de los proyectos hijos
//                        List<PrProyectos> listaProyectosHijos = proyectoRepo.getProyectosHijosCompletos(proyecto.getIdProyecto());
//                        if (!listaProyectosHijos.isEmpty()) {
//                            Date greatterDateFechaGarantia = new Date(0); // Mayor fecha de Garantia entre los hijos
//                            Date smallerDateFechaInicio = new Date(64060588800000L);    // Menor fecha de Inicio entre los hijos
//                            Date greatterDateFechaFin = new Date(0);      // Mayor fecha de Fin entre los hijos
//                            String iDgreatterDateFechaGarantia = "";     // Id del proyecto con mayor fecha de garantia entre los hijos
//                            String iDsmallerDateFechaInicio = "";        // Id del proyecto con menor fecha de inicio entre los hijos
//                            String iDgreatterDateFechaFin = "";          // Id del proyecto con Mayor fecha de Fin entre los hijos
//
//                            for (PrProyectos proyectoAux : listaProyectosHijos) {
//                                if (greatterDateFechaGarantia.before(proyectoAux.getFechaGarantia())) {
//                                    greatterDateFechaGarantia = proyectoAux.getFechaGarantia();
//                                    iDgreatterDateFechaGarantia = String.valueOf(proyectoAux.getIdProyecto());
//                                }
//                                if (smallerDateFechaInicio.after(proyectoAux.getFechaInicio())) {
//                                    smallerDateFechaInicio = proyectoAux.getFechaInicio();
//                                    iDsmallerDateFechaInicio = String.valueOf(proyectoAux.getIdProyecto());
//                                }
//                                if (greatterDateFechaFin.before(proyectoAux.getFechaFin())) {
//                                    greatterDateFechaFin = proyectoAux.getFechaFin();
//                                    iDgreatterDateFechaFin = String.valueOf(proyectoAux.getIdProyecto());
//                                }
//                            }
//                            // Añadimos los campos al json
//                            if (!(greatterDateFechaGarantia.equals(new Date((0))))) {
//                                objetoRespuesta.put("fechaGarantiaMaxHijos", greatterDateFechaGarantia);     // Mayor fecha de garantia de sus hijos
//                                objetoRespuesta.put("fechaGarantiaIDMaxHijo", iDgreatterDateFechaGarantia);   // ID hijo con Mayor fecha de garantia
//                            }
//                            if (!(smallerDateFechaInicio.equals(new Date((0))))) {
//                                objetoRespuesta.put("fechaInicioMinHijos", smallerDateFechaInicio);         // Mayor fecha de Inicio de sus hijos
//                                objetoRespuesta.put("fechaInicioMinIDHijos", iDsmallerDateFechaInicio);      //  ID hijo con menor fecha de Inicio
//                            }
//                            if (!(greatterDateFechaFin.equals(new Date((0))))) {
//                                objetoRespuesta.put("fechaFinMaxHijos", greatterDateFechaFin);              // Mayor fecha de Fin de sus hijos
//                                objetoRespuesta.put("fechaFinMaxIDHijos", iDgreatterDateFechaFin);          // ID hijo con Mayor fecha de Fin
//                            }
//                        }
//                    }
//                } else if ((proyectoRepo.isProyectHijo(proyecto.getIdProyecto())) || (proyecto.getIdProyectoPadre() != null)) {
//                    if (proyecto.getIdProyectoPadre() != 0) {
//                        objetoRespuesta.put("PADRE", false);
//                        objetoRespuesta.put("EsHijo", true);
//
//                        //Como es hijo devolvemos los datos del Padre
//                        objetoRespuesta.put("iDpadre", proyecto.getIdProyectoPadre()); // id del Padre
//                        PrProyectos proyectoPadre=proyectoRepo.getProyectoById(proyecto.getIdProyectoPadre());
//
//                        // Devolvemos los datos de fechas de bbdd por si el proyecto se ha editado paralelamente
//                        PrProyectos proyectoGuardado = proyectoRepo.findProyectoById(proyecto.getIdProyecto());
//                        if(proyectoGuardado!=null) {
//                            objetoRespuesta.put("fechaGarantiaBBDD", proyectoGuardado.getFechaGarantia()); // Fecha Garantia bbdd
//                            objetoRespuesta.put("fechaInicioBBDD", proyectoGuardado.getFechaInicio()); // Fecha Inicio bbdd
//                            objetoRespuesta.put("fechaFinBBDD", proyectoGuardado.getFechaFin()); // Fecha Fin bbdd
//                        }
//                        else{
//                            objetoRespuesta.put("fechaGarantiaBDD", proyectoPadre.getFechaGarantia());
//                            objetoRespuesta.put("fechaInicioBDD", proyectoPadre.getFechaInicio());
//                            objetoRespuesta.put("fechaFinBDD", proyectoPadre.getFechaFin());
//                        }
//                    }
//                } else { // si no es padre ni es hijo
//                    objetoRespuesta.put("PADRE", false);
//                    objetoRespuesta.put("EsHijo", false);
//                }
//            }
//            JSONObject json = new JSONObject(objetoRespuesta);
//            return json;
//
//        }catch (Exception e) {
//        log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//        errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
//        throw e;
//    }
//    }// Fin del metodo
//
//    /**
//     *  Devuelve el proyecto por id
//     * @param id id del proyecto
//     * @return devuelve el proyecto
//     */
//    public PrProyectos findById(Integer id,String userLoggedIn) throws IntranetException{
//        try{
//            validateIdProyecto(id,userLoggedIn);
//            return proyectoRepo.findById(id).orElse(null);
//
//        }catch (Exception e) {
//            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
//            throw e;
//        }
//    }
//
//    /**
//     *  Creamos un DTO para devolver todos los datos necesario para la edicion del panel de proyecto
//     * @param idProyecto - id del proyecto que se esta editando
//     * @return Bean con los datos del contenedor de proyecto para ese proyecto
//     * */
//    public PanelProyectoDTO createDTOEditPanelProyeto(Integer idProyecto,String usserLoggedIn) throws IntranetException {
//        PanelProyectoDTO panelProyectoDTO = new PanelProyectoDTO();
//        panelProyectoDTO.setProyecto(proyectoRepo.findById(idProyecto).orElse(null));
//        //panelProyectoDTO.setEstadosRentabilidad(rtEstadosRentabilidadRepository.proyectosEstadosRentabilidadByID(idProyecto));
//        panelProyectoDTO.setEquipo(equiposTrabajoRepository.findActiveEquipoTrabajoByIdProyecto(idProyecto));
//        panelProyectoDTO.setEjecuciones(rtEjecucionesRepository.findAllById(idProyecto));
//        panelProyectoDTO.setNumOfertas(ofertasService.findByProyecto(idProyecto, SecurityUtils.getCurrentUserLogin()));
//        panelProyectoDTO.setPedidos(pedidosProyectoService.getAllPedidos(idProyecto, usserLoggedIn));
//        //panelProyectoDTO.setGetPeriodo(rentabilidadService.getPeriodo(Long.valueOf(idProyecto)));
//        //panelProyectoDTO.setPadre(estadosRentabilidadService.getPadre(Long.valueOf(idProyecto)));
//        panelProyectoDTO.setTiposGestorDocumental(tiposGestorDocumentalService.getAllTiposGestorDocumental(usserLoggedIn));
//        //panelProyectoDTO.setProjectWithAnalysts(rentabilidadService.projectWithAnalysts(idProyecto));
//        return panelProyectoDTO;
//    }
//
//
//
//    //////////////////VALIDACIONES\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
//
//    /**
//     * Valida los campos de un DTO de proyectos
//     * @param proyectoDTO peoyecto que se dea validar
//     * @param usserloggedIn usuario que relaiza la acción
//     * @param empleado empleado que realiza la acción
//     * @throws IntranetException
//     */
//    private void validateDTOProject(PanelProyectoDTO proyectoDTO,String usserloggedIn,EmEmpleados empleado) throws IntranetException{
//            if(empleado==null){
//                log.error("[{}] El usuario es nulo. Lanzando {}", usserloggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.FORBIDDEN);
//            }
//            // Validamos los campos principales del proyecto
//            if(proyectoDTO.getProyecto() == null){
//                log.error("[{}] El campo Proyecto es nulo. Lanzando {}", usserloggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.DTO_PROJECT_NULL);
//            }else{
//                validateProyecto(proyectoDTO.getProyecto(),usserloggedIn);
//            }
//
//            // Un proyecto como minimo tiene un empleado en el equipo de trabajo, el propio RT
//            if(proyectoDTO.getEquipo() == null){
//                log.error("[{}] There are not employees asociated. Lanzando {}", usserloggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_WORK_TEAM_NULL);
//            }
//
//            if(!empleado.getRoles().contains(new CtRoles("ROLE_ADMIN"))) {
//                // Validamos las ofertas
//                validateProyectoEstadosAndPedidos(proyectoDTO);
//
//                // Validamos los Pedidos
//                validateProyectoEstadosAndOfertas(proyectoDTO,usserloggedIn);
//            }
//        }
//
//    /**
//     * Valida los campos de un proyectos
//     * @param proyecto peoyecto que se dea validar
//     * @param userLoggedIn usuario que relaiza la acción
//     * @throws IntranetException
//     */
//    private void validateProyecto(PrProyectos proyecto, String userLoggedIn) throws  IntranetException{
//        //Campos obligaotrios básicos de proyectos
//        validateProyectName(proyecto,userLoggedIn);
//        if(proyecto.getIdProyecto()==null){
//            log.error("[{}] idProyect null. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.ID_PROYECT_NULL);
//        }
//        if(proyecto.getIdCliente()==null){
//            log.error("[{}] idClient null. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.CLIENT_NULL);
//        }
//        if(clienteRepository.findByIdCliente(proyecto.getIdCliente())==null){
//            log.error("[{}] idCliente not valid. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.INVALID_ID_CLIENT);
//        }
//        if(proyecto.getIdEstadoproyecto()==null){
//            log.error("[{}] StateProyect null. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND);
//        }
//        if(proyecto.getLugar()==null){
//            log.error(LOG_ERROR_RESPONSE+" Place. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.PLACE_NULL);
//        }
//        if(proyecto.getIdTipoproyecto()==null){
//            log.error(LOG_ERROR_RESPONSE+"Id project not valid. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.INVALID_ID_PROJECT_TYPE);
//        }
//        if(proyecto.getIdTiposDesarrollo()==null){
//            log.error(LOG_ERROR_RESPONSE+"id Develop type null. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.ID_TIPO_DESARROLLO_NULL);
//        }
//        if (proyecto.getIdCiaRC() == null) {
//            log.error(LOG_ERROR_RESPONSE+" Null marcketing responsable. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.PROJECT_RESPONSABLE_CM_NULL);
//
//        }
//        if (proyecto.getIdCiaRT() == null) {
//            log.error(LOG_ERROR_RESPONSE+" Null Technical responsable. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.PROJECT_RESPONSABLE_PR_NULL);
//
//        }
//        if(proyecto.getIdUnidadEjecucion()==null){
//            log.error(LOG_ERROR_RESPONSE+"Invalid ejecution unit. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.INVALID_EXECUTION_UNIT);
//        }
//        if(proyecto.getFechaFin()==null){
//            log.error(LOG_ERROR_RESPONSE+" Final date null. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.FINAL_DATE_NULL);
//        }
//        if(proyecto.getFechaGarantia().before(proyecto.getFechaInicio())){
//            log.error(LOG_ERROR_RESPONSE+" Invalid Garantee Date. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.INVALID_GARANTEE_DATE);
//        }
//        if(proyecto.getFechaFin().before(proyecto.getFechaInicio())){
//            log.error(LOG_ERROR_RESPONSE+" Invalid Final Date. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.INVALID_INITIAL_DATE);
//        }
//        if(proyecto.getFechaGarantia().before(proyecto.getFechaFin())){
//            log.error(LOG_ERROR_RESPONSE+" Invalid Final Date. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.INVALID_FINAL_DATE);
//        }
//        if(proyecto.getIdTipoGestorDocumental()==null){
//            log.error("[{}] Place. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.DOCUMENTAL_GESTOR_TYPE_NULL);
//        }
//        boolean esHijo=proyectoRepo.isProyectHijo(proyecto.getIdProyecto());
//        boolean padre=proyectoRepo.isProyectFather(proyecto.getIdProyecto());
//        if (proyecto.getIdProyecto() != null && proyecto.getIdProyectoPadre() != null && proyecto.getIdProyecto() != 0 && proyecto.getIdProyectoPadre() != 0) {
//            validateProyectoFechasHijoPadre(proyecto, esHijo, padre,userLoggedIn);
//        }
//
//    }
//
//    /**
//     * Valida el nombre del proyecto
//     * @param proyecto proyecto a validar
//     * @param userLoggedIn usuario que realiza la acción
//     * @throws IntranetException
//     */
//    private void validateProyectName(PrProyectos proyecto, String userLoggedIn) throws IntranetException{
//        if(proyecto.getNombre()==null){
//            log.error("[{}] Proyect Name null. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.NAME_NULL);
//        }
//        if(!proyectoRepo.findProyectoByNombre(proyecto.getNombre()).getIdProyecto().equals(proyecto.getIdProyecto())){
//            log.error(LOG_ERROR_RESPONSE+" There are conflicts between the name of proyects. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.CNFLICT_ERROR);
//        }
//    }
//
//    /**
//     * Valida que no existan dos proyectos con el mismo nombre
//     * @param proyectos proyecto a comprobar
//     * @param userLoggedIn usuario que realiza la accion
//     * @throws IntranetException
//     */
//    private void validateProyectsConflicts(PrProyectos proyectos, String userLoggedIn) throws IntranetException {
//        PrProyectos aux = proyectoRepo.findProyectoByNombre(proyectos.getNombre());
//        if (aux == null) {
//            aux=proyectoRepo.findProyectoById(proyectos.getIdProyecto());
//        }
//        if(!aux.getIdProyecto().equals(proyectos.getIdProyecto())){
//            log.error("[{}] There are conflicts between the name of proyects. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.CNFLICT_ERROR);
//        }
//    }
//
//    /**
//     * Valida que el estado actual del proyecto no sea nulo
//     * @param estadoactualProyecto estado actual del proyecto
//     * @param userLoggedIn usuario que realiza la accion
//     * @throws IntranetException
//     */
//    private void validateEstadoActualProyecto(Integer estadoactualProyecto,String userLoggedIn) throws IntranetException{
//        if(estadoactualProyecto==null) {
//            log.error("[{}] Estado Actual is null. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.ACTUAL_STATE_NULL);
//        }
//    }
//
//    /**
//     * Valida el id del proyecto
//     * @param idProyecto
//     * @param userLoggedIn
//     * @throws IntranetException
//     */
//    private void validateIdProyecto(Integer idProyecto,String userLoggedIn) throws IntranetException{
//        if(idProyecto==null) {
//            log.error("[{}] The idProyect is null. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.ID_PROYECT_NULL);
//        }
//    }
//
//    /**
//     * Valida los empleados resmponsables
//     * @param empleadoTAM lista de empleados TAM
//     * @param empleadoPM lista de empleados PM
//     * @param userLoggedIn usuario que realiza la accion
//     * @throws IntranetException
//     */
//    private void validateEmpleadoTAMEmpleadoPM(List<EmEmpleados> empleadoTAM,List<EmEmpleados> empleadoPM, String userLoggedIn) throws IntranetException {
//        if(empleadoTAM.size()>1) {
//            log.error("[{}] EmpleadoTam is not valid. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.TAM_EMPLOYEE_NOT_VALID);
//        }
//        if(empleadoPM.size()>1) {
//            log.error("[{}] EmpleadoPM is not valid. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.PM_EMPLOYEE_NOT_VALID);
//        }
//    }
//
//    /**
//     * Valida el estado del proyecto
//     * @param proyectoBDD proyecto que esta en la bdd
//     * @param proyectoDTO proyecto que se esta editando
//     * @param empleadoPersistido empleado que realiza la accion
//     * @throws IntranetException
//     */
//    private void validateStatusProject(PrProyectos proyectoBDD, PanelProyectoDTO proyectoDTO, EmEmpleados empleadoPersistido) throws IntranetException {
//
//        List<CtRoles> roles = empleadoPersistido.getRoles();
//        boolean esAdmin = false;
//        boolean esDirector = false;
//        boolean esRC = false;
//        boolean rolRC = false;
//
//        for (CtRoles ctRoles : roles) {
//            if (ctRoles.getNombre().equals("ROLE_ADMIN")) {
//                esAdmin = true;
//            } else if (ctRoles.getNombre().equals("ROLE_DIRECTOR")) {
//                esDirector = true;
//            } else if (ctRoles.getNombre().equals("ROLE_RESP_COMERCIAL")) {
//                rolRC = true;
//            }
//        }
//        if (((empleadoPersistido.getIdEmpleado().toString()).equals((proyectoBDD.getResponsableComercial().getIdEmpleado().toString()))) && rolRC) {
//            esRC = true;
//        }
//        if ((!proyectoBDD.getIdEstadoproyecto().equals(proyectoDTO.getProyecto().getIdEstadoproyecto()))) {
//            if (!esDirector && !esRC  && !esAdmin) {
//                throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
//            } else {
//                if ((proyectoBDD.getIdEstadoproyecto().equals(PROPUESTA)) && ((!proyectoDTO.getProyecto().getIdEstadoproyecto().equals(ACUERDO)) &&
//                        (!proyectoDTO.getProyecto().getIdEstadoproyecto().equals(PERDIDA)) && (!proyectoDTO.getProyecto().getIdEstadoproyecto().equals(PEDIDO)) &&
//                        (!proyectoDTO.getProyecto().getIdEstadoproyecto().equals( CIERRE)))
//                        || (proyectoBDD.getIdEstadoproyecto().equals(ACUERDO) && !proyectoDTO.getProyecto().getIdEstadoproyecto().equals(PEDIDO))
//                        || (proyectoBDD.getIdEstadoproyecto().equals(PEDIDO) && !proyectoDTO.getProyecto().getIdEstadoproyecto().equals(FINALIZADA))
//                        || (proyectoBDD.getIdEstadoproyecto().equals(CIERRE) && proyectoDTO.getProyecto().getIdEstadoproyecto()!=null)) {
//                    if (!esAdmin) {
//                        throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
//                    }
//                }
//            }
//        }
//
//        List<PrOfertas> ofertas = ofertasRepository.findByProyecto(proyectoDTO.getProyecto().getIdProyecto());
//
//        if(proyectoDTO.getProyecto().getIdEstadoproyecto() == PERDIDA && (ofertas.isEmpty() && proyectoDTO.getOfertasNuevas().isEmpty()
//                || proyectoDTO.getOfertasABorrar().size() >= (ofertas.size() + proyectoDTO.getOfertasNuevas().size()))){
//            log.error("[{}] Un proyecto en estado PERDIDA debe llevar asociada una Oferta  {}", empleadoPersistido.getIdCiaEmpleado(), IntranetException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.NOT_OFFER_ASSOCIATED_IN_LOST_STATUD);
//        }
//    }
//
//    /**
//     * Valida que solo tiene pedido en estado pedido
//     * @param proyectoDTO proyecto que se quiere vlaidad si tiene oferta
//     * @throws IntranetException
//     */
//    private void validateProyectoEstadosAndPedidos(PanelProyectoDTO proyectoDTO) throws IntranetException {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.debug("[{}] Validando Pedidos del Proyecto [{}]", trid, proyectoDTO);
//        List<PedidoDTO> newPedidos= proyectoDTO.getPedidosNuevos();
//        List<Integer> deletePedidos = proyectoDTO.getPedidosAEliminar();
//        List<PedidoDTO> updatePedidos = proyectoDTO.getPedidosEditados();
//        if (updatePedidos == null){
//            updatePedidos = new ArrayList<>();
//        }
//        if (newPedidos == null){
//            newPedidos = new ArrayList<>();
//        }
//        List<PrPedidos> prPedidos = pedidoRepository.findActiveByIdPro(proyectoDTO.getProyecto().getIdProyecto());
//        if((proyectoDTO.getProyecto().getIdEstadoproyecto()==ACUERDO)){//acuerdo
//            if((!prPedidos.isEmpty()) && (deletePedidos.isEmpty())){
//                log.error("[{}] Un proyecto en estado acuerdo no puede tener un pedido asociado {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_DELIVERY);
//            }
//            if((!deletePedidos.isEmpty()) && ((!updatePedidos.isEmpty())||(!newPedidos.isEmpty()))){
//                log.error("[{}] Un proyecto en estado acuerdo no puede tener un pedido asociado {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_DELIVERY);
//            }
//        }
//
//        if((proyectoDTO.getProyecto().getIdEstadoproyecto()==PEDIDO)){//PrPedidos
//            if((prPedidos ==null || (prPedidos.isEmpty()))  && (!updatePedidos.isEmpty()) && newPedidos.isEmpty()){
//                log.error("[{}] Un proyecto en estado PrPedidos no tiene insertada pedido {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_DELIVERY_NULL);
//            }
//            if(prPedidos !=null && (!prPedidos.isEmpty()) && (!deletePedidos.isEmpty()) && updatePedidos.isEmpty() && newPedidos.isEmpty()){
//                log.error("[{}] Un proyecto en estado PrPedidos tiene pedido pero se le va a borrar y no hay otro insertado para actualizar {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_DELIVERY_NULL);
//            }
//        }
//    }
//
//    /**
//     * Valida los estados del proyecto y las ofertas
//     * @param proyectoDTO  proyecto a validar
//     * @param userLoggedIn usuario que realiza la accion
//     * @throws IntranetException
//     */
//    private void validateProyectoEstadosAndOfertas(PanelProyectoDTO proyectoDTO,String userLoggedIn) throws IntranetException {
//        List<PrOfertas> newOfertas = proyectoDTO.getOfertasNuevas();
//        List<Integer> deleteOfertas = proyectoDTO.getOfertasABorrar();
//        List<PrOfertas> updateOfertas = proyectoDTO.getOfertasEditadas();
//        List<PrOfertas> ofertas = ofertasRepository.findByProyecto(proyectoDTO.getProyecto().getIdProyecto());
//
//        if((proyectoDTO.getProyecto().getIdEstadoproyecto()==ACUERDO)){//acuerdo
//            if((ofertas.isEmpty()) && deleteOfertas.isEmpty() && updateOfertas.isEmpty() && newOfertas.isEmpty()){
//                log.error("[{}] Un proyecto en estado acuerdo no tiene insertada oferta {}", userLoggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_WITH_NO_OFFER);
//            }
//            if((!ofertas.isEmpty()) && (!deleteOfertas.isEmpty())&& updateOfertas.isEmpty() && newOfertas.isEmpty()){
//                log.error("[{}] Un proyecto en estado acuerdo tiene oferta pero se le va a borrar y no hay otra insertada para actualizar {}", userLoggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_WITH_NO_OFFER);
//            }
//        }
//        if((proyectoDTO.getProyecto().getIdEstadoproyecto()==PEDIDO)){//PrPedidos
//            if((ofertas.isEmpty()) && deleteOfertas.isEmpty() && updateOfertas.isEmpty() && newOfertas.isEmpty()){
//                log.error("[{}] Un proyecto en estado PrPedidos no tiene insertada oferta {}", userLoggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_WITH_OFFER);
//            }
//            if((!ofertas.isEmpty()) && (!deleteOfertas.isEmpty())&& updateOfertas.isEmpty() && newOfertas.isEmpty()){
//                log.error("[{}] Un proyecto en estado PrPedidos tiene oferta pero se le va a borrar y no hay otra insertada para actualizar {}", userLoggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_WITH_OFFER);
//            }
//        }
//
//    }
//
//    /**
//     * valida que las fechas de los proyectos hijo y padre concuerden
//     * @param proyecto proyecto a vlaidar
//     * @param esHijo si es hijo
//     * @param padre si es padre
//     * @param userLoggedIn usuario que realiza la acción
//     * @throws IntranetException
//     */
//    private void validateProyectoFechasHijoPadre(PrProyectos proyecto, boolean esHijo, boolean padre,String userLoggedIn) throws IntranetException {
//        if (padre && esHijo && proyecto.getIdProyecto() != 0 && proyecto.getIdProyectoPadre() != 0) {
//            log.error("[{}] Hay un problema con el proyecto Padre - Hijo. Lanzando {}", userLoggedIn, IntranetException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.PROJECT_FATHER_SON_VALIDATION);
//        }
//        if (esHijo) {
//            // La fecha de inicio de un proyecto hijo (Cuyo padre no sea el 0) debe ser mayor a la  fecha inicio de su padre
//            if (proyecto.getFechaInicio().before(proyectoRepo.findProyectoById(proyecto.getIdProyectoPadre()).getFechaInicio())) {
//                log.error("[{}] La fecha de inicio del  proyecto hijo es menor que la del padre. Lanzando {}", userLoggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_FATHER_INITIAL_DATE_BEFORE);
//            }
//        }
//        if (padre) {
//            List<PrProyectos> listaProyectosHijos = proyectoRepo.getProyectosHijosCompletos(proyecto.getIdProyecto());
//            Date greatterDateFechaGarantia = new Date(0);               // Mayor fecha de Garantia entre los hijos
//            Date smallerDateFechaInicio = new Date(64060588800000L);    // Menor fecha de Inicio entre los hijos
//            Date greatterDateFechaFin = new Date(0);// Mayor fecha de Fin entre los hijos
//            for (PrProyectos proyectoAux : listaProyectosHijos) {
//                if (proyectoAux.getFechaGarantia() != null && greatterDateFechaGarantia.before(proyectoAux.getFechaGarantia())) {
//                        greatterDateFechaGarantia = proyectoAux.getFechaGarantia();
//                }
//                if (proyectoAux.getFechaInicio() != null && smallerDateFechaInicio.after(proyectoAux.getFechaInicio())) {
//                        smallerDateFechaInicio = proyectoAux.getFechaInicio();
//                }
//                if (proyectoAux.getFechaFin() != null && greatterDateFechaFin.before(proyectoAux.getFechaFin())) {
//                        greatterDateFechaFin = proyectoAux.getFechaFin();
//                }
//            }
//            if (proyecto.getFechaGarantia().before(greatterDateFechaGarantia)) {
//                log.error("[{}] La fecha de garantía del  proyecto padre es menor a la mayor fecha de garantía de sus hijos. Lanzando {}", userLoggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_FATHER_GARANTEE_DATE_SMALLER);
//            }
//            if (proyecto.getFechaFin().before(greatterDateFechaFin)) {
//                log.error("[{}] La fecha de fin del  proyecto padre es menor a la mayor fecha fin de sus hijos. Lanzando {}", userLoggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_FATHER_FINAL_DATE_SMALLER);
//            }
//            if (proyecto.getFechaInicio().after(smallerDateFechaInicio)) {
//                log.error("[{}] La fecha de inicio del  proyecto padre es mayor o igual  que la del hijo. Lanzando {}", userLoggedIn, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.PROJECT_FATHER_FINAL_DATE_SMALLER);
//            }
//        }
//    }
//    /** Se valida el tipo de proyectos para la rentabilidad */
//    /*public void validateTipoProyecto(PanelProyectoDTO proyectoDTO, PrProyectos proyectoBDD) throws  IntranetException{
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}]  - validarTipoProyecto", trid);
//        EmEmpleados empleado = SecurityUtils.getCurrentUser();
//        //Obtenemos si hay datos de rentabilidad para tal proyecto
//        RtEstadosRentabilidad rtEstadosRentabilidad = rtEstadosRentabilidadRepository.getOne(proyectoDTO.getProyecto().getIdProyecto().longValue());
//        if(proyectoBDD != null){
//            if (!empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")) && rtEstadosRentabilidad != null &&
//                    proyectoDTO.getProyecto().getTipoproyecto().getIdTipoProyecto() != 1 && proyectoBDD.getTipoproyecto().getIdTipoProyecto() == 1) {
//                log.error("[{}] Cuando el tipo de proyecto es cliente y hay datos de rentabilidad," +
//                        " exclusivamente puede cambiar el tipo de proyecto a otro Administración {}", trid, IntranetException.class.getSimpleName());
//                throw new IntranetException(ErroresEnum.projecTypeClientWithRentData);
//            }
//            //En el caso de que Admin camnbie de Cliente a Interno o Inversión se deben eliminar los datos de rentabilidad
//            if(empleado.getAuthorities().contains(new Authority("ROLE_ADMIN")) && rtEstadosRentabilidad != null &&
//                    proyectoDTO.getProyecto().getTipoproyecto().getIdTipoProyecto() != 1 && proyectoBDD.getTipoproyecto().getIdTipoProyecto() == 1){
////                rentabilidadService.deleteRentabilidad(proyectoDTO.getProyecto().getIdProyecto());
//            }
//        }
//    }*/
//
//    /** Metodo para validar que el RT del proyecto no tenga vacaciones para validar del proyecto en el caso de que
//     * modifique fecha fin o RT del propio proyecto*/
//    // public void validateVacacionesProyecto(PanelProyectoDTO proyectoDTO) throws Exception{
////        String trid = SecurityUtils.getCurrentUserLogin();
////        log.debug("[{}] Validando vacaciones para el proyecto [{}]",trid, proyectoDTO);
////
////        Proyecto proyectoEnBDD = proyectoRepo.findById(proyectoDTO.getProyecto().getId()).orElse(null);
////
////        //Se obtienen la vacaiones que tiene pendiente de validar el Responsable Técnico del proyecto
////        ResponseEntity<List<Auxiliar>> vacacionesPorValidar =  peticionesVacacionesController.getEmpleadoVac(proyectoEnBDD.getEmpresponsable().getId());
////
////        //Variable auxiliar que será true en el caso de que haya validaciones de vacaciones pendientes para el proyecto que
////        // se estaá guardando
////        boolean vacacionesPendientesDeProyecto = false;
////
////        //Se localizan las validaciones pendientes para el proyecto actual
////        for(Auxiliar aux : vacacionesPorValidar.getBody()){
////            long idProyectoVacaciones = Long.parseLong(aux.getCampo2());
////            if(idProyectoVacaciones == proyectoDTO.getProyecto().getId()){
////                vacacionesPendientesDeProyecto = true;
////            }
////        }
////        // No se permite guardar el proyecto en el caso de que existan validaciones pendientes, y se haya modificado
////        // el Responsable Técnico y/o la fecha fin
////        if(vacacionesPendientesDeProyecto && ( (!proyectoEnBDD.getEmpresponsable().getId().equals(proyectoDTO.getProyecto().getEmpresponsable().getId())) ||
////                (! DateUtils.isSameDay(proyectoEnBDD.getFfin(),proyectoDTO.getProyecto().getFfin())) )){
////            log.error("[{}] Vacaciones pendientes de validar. Lanzando {}", trid, IntranetException.class.getSimpleName());
////            throw new IntranetException(ErroresEnum.projecChangeRTValidation);
////        }
//    //   }
//
//
//
//
//
//    */

}
