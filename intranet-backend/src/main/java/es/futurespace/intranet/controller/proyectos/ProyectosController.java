package es.futurespace.intranet.controller.proyectos;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.service.proyectos.GestionProyectosService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.service.proyectos.ProyectoServiceImpl;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class ProyectosController {

    private final ProyectoService proyectoService;
    private final GestionProyectosService gestionProyectosService;

    private final EquiposTrabajoService equiposTrabajoService;

    @Value("${project.teamWork.days.edition}")
    private String numDaysToEditTeamWork;

    public ProyectosController(ProyectoService proyectoService, GestionProyectosService gestionProyectosService, EquiposTrabajoService equiposTrabajoService) {
        this.proyectoService = proyectoService;
        this.gestionProyectosService = gestionProyectosService;
        this.equiposTrabajoService = equiposTrabajoService;
    }

    /**
     * Método que devuelve los datos de un proyecto, en caso de que el id del proyecto se reciba a null, se devolverá
     * un DTO inicializado
     *
     * @param idProyecto id del proyecto del que se quiere obtener la información
     * @return un DTO con la información del proyecto necesaria
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> getProyectoDTO(@PathVariable Integer idProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_PROYECTO, userLoggedIn, RequestMethod.GET,idProyecto);
            return new ResponseEntity<>(proyectoService.getProyectoDTO(idProyecto, userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOEQUIPOCONTROLLER_OBTENER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrEquiposTrabajo>> getEquipoDeTrabajoProyecto(@PathVariable Integer idProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_PROYECTO, userLoggedIn, RequestMethod.GET,idProyecto);
            return new ResponseEntity<>(proyectoService.getEquipoDeTrabajoProyecto(idProyecto), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
    /**
     * Método que devuelve los datos de un proyecto, en caso de que el id del proyecto se reciba a null, se devolverá
     * un DTO inicializado
     *
     * @param idProyecto id del proyecto del que se quiere obtener la información
     * @return un DTO con la información del proyecto necesaria
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERDATOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrProyectos> getProyectoInfoIA(@PathVariable Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_PROYECTO, userLoggedIn, RequestMethod.GET,idProyecto);
            return new ResponseEntity<>(proyectoService.getProyectoInfoIA(idProyecto, userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT /proyecto/{idProyecto} :
     * Metodo que se utiliza para guardar la información del panel de edicion de proyectos de la intranet
     *
     * @param proyectosDTO contiene la información del proyecto indicada en el formulario
     * @return responseEntity
     */
    @PreAuthorize("""
            hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')\
            OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER')\
            """)
    @PutMapping(value = ApiConstants.PROYECTOCONTROLLER_ACTUALIZAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> updateProyectoDTO(@PathVariable Integer idProyecto, @RequestBody ProyectosDTO proyectosDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_PROYECTO, userLoggedIn, RequestMethod.PUT,idProyecto);
            log.debug(LogConstants.LOG_DEBUG_UPDATE_PROYECTO,userLoggedIn,RequestMethod.PUT,proyectosDTO);

            ProyectosDTO proyectoDTO = proyectoService.updateProyectoDTO(idProyecto, proyectosDTO);

            return new ResponseEntity<>(/*proyectoService.updateProyectoDTO(idProyecto, proyectosDTO)*/proyectoDTO, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT /proyecto/updateproyectos
     * Método que se utiliza para guardar la información de múltiples proyectos actualizados del panel de edición de la intranet
     *
     * @param proyectosDTOList contiene la información de los proyectos modificados en el formulario
     * @return responseEntity
     * @throws IntranetException
     */
    @PreAuthorize("""
            hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')\
            OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER')\
            """)
    @PutMapping(value = ApiConstants.PROYECTOCONTROLLER_ACTUALIZARVARIOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<ProyectosDTO>> updateProyectosDTOs(@RequestBody List<ProyectosDTO> proyectosDTOList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_PROYECTOS, userLoggedIn, RequestMethod.PUT,proyectosDTOList.size());
            return new ResponseEntity<>(proyectoService.updateProyectosDTO(proyectosDTOList), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Endpoint para crear y potencialmente migrar un proyecto a partir de los datos proporcionados en el DTO.
     * Este método está protegido con controles de acceso que requieren que el usuario autenticado tenga uno de los roles
     * específicos para realizar esta operación. Admite la creación de un nuevo proyecto junto con la opción de migrar
     * imputaciones y pasar actividades de desarrollo de producto desde un proyecto padre, según sea necesario.
     *
     * @param proyectosDTO DTO que contiene los datos del proyecto a crear.
     * @param pasarActividad Indica si se deben transferir las actividades de desarrollo de producto del proyecto padre.
     * @param migrarImputaciones Indica si se deben migrar las imputaciones del proyecto padre al nuevo proyecto.
     * @return ResponseEntity<ProyectosDTO> Retorna un ResponseEntity con el ProyectosDTO creado y el estado HTTP apropiado.
     * @throws IntranetException Si ocurre un error relacionado con la lógica interna del negocio.
     * @throws MessagingException Si ocurre un error relacionado con operaciones de mensajería.
     *
     * Seguridad:
     * - El acceso al método está controlado por @PreAuthorize que restringe el uso a los usuarios con roles
     *   ADMIN, DIRECTOR, JEFE_PROYECTO, RESP_COMERCIAL o MANAGER.
     *
     * Detalles de implementación:
     * - Se realiza una comprobación preliminar para asegurarse de que el usuario está correctamente autenticado.
     * - Se registra la operación de creación usando datos del proyecto y el tipo de método HTTP usado.
     * - En caso de éxito, retorna el proyecto creado junto con el status HTTP OK.
     * - En caso de falla por una excepción de tipo IntranetException, se registra el error y se propaga la excepción.
     *
     * Uso de anotaciones:
     * - @PreAuthorize: Garantiza que solo los usuarios con roles adecuados puedan ejecutar este método.
     * - @PostMapping: Configura este método como un endpoint POST, adecuado para la creación de recursos.
     * - @RequestBody: Indica que el parámetro proyectosDTO debe ser vinculado al cuerpo de la solicitud HTTP.
     * - @RequestParam: Usa pasarActividad y migrarImputaciones como parámetros de la solicitud, no incluidos en el cuerpo principal.
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DIRECTOR') or hasRole('ROLE_JEFE_PROYECTO') or hasRole('ROLE_RESP_COMERCIAL') or hasRole('ROLE_MANAGER')")
    @PostMapping(value="/proyecto/create-and-migrate",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> createProjectAndMigrateHours(@RequestBody ProyectosDTO proyectosDTO, @RequestParam Boolean pasarActividad, @RequestParam Boolean migrarImputaciones ) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_CREATE_PROYECTO,userLoggedIn,RequestMethod.POST,proyectosDTO.getProyecto().getNombre());
            return new ResponseEntity<>(proyectoService.createProyectoDTO(proyectosDTO, pasarActividad, migrarImputaciones), HttpStatus.OK);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /proyecto:
     * Método que se utiliza para obtener las imputaciones con actividdd Desarrollo Proyecto/Productp
     *
     * @param idProyectoPadre contiene la información del proyecto indicada en el formulario
     * @return responseEntity
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IaImputacionesProyectos>> getProyectoPadreActividadDesarrollo(Integer idProyectoPadre) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        List<IaImputacionesProyectos> ias= proyectoService.pasarActividadDesarrolloProyectoHijo(idProyectoPadre);
        return new ResponseEntity<>(ias, HttpStatus.OK);
    }
    /**
     * POST /proyecto/creaproyectos
     * Método que se utiliza para guardar la información del panel de alta de proyectos de la intranet
     *
     * @param proyectosDTOList contiene la información del proyecto indicada en el formulario
     * @return responseEntity
     */
     @PreAuthorize("""
            hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')\
            OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER')\
            """)
     @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_CREARPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ProyectosDTO>> createProyectosDTO(@RequestBody List<ProyectosDTO> proyectosDTOList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREATE_PROYECTO, userLoggedIn, RequestMethod.POST,proyectosDTOList.size());
            return new ResponseEntity<>(proyectoService.createProyectosDTO(proyectosDTOList), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener una lista de proyectos con la que rellenar una página de la tabla de front. La lista está
     * contenida en un Page con los datos de la página y ordenación
     *
     * @param pageable                   un objeto pageable, si la solicitud tiene los parámetros "page", "size" y "sort", los recoge
     *                                   para generar un objeto pageable
     * @param solicitudListaProyectosDTO DTO con la lista de todos los parámetros que llegan en la solicitud,
     *                                   el objeto Pageable es el único que no puede recoger directamente, pero el resto
     *                                   sí, incluidos los List<Integer>
     * @return un objeto page con la lista de proyectos
     * @throws IntranetException si el usuario no tiene autorización o si falla alguna operación
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<GestionProyectosDTO>> getProyectosPageableGestionProyectos(
            Pageable pageable, SolicitudListaProyectosDTO solicitudListaProyectosDTO, String vistaOrigen)
            throws IntranetException {


        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            solicitudListaProyectosDTO.setPageable(pageable);
            Page<GestionProyectosDTO> listaGestionProyectosDTO = gestionProyectosService.getGestionProyectosDTO(
                    solicitudListaProyectosDTO, vistaOrigen);

            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(listaGestionProyectosDTO, PrProyectos.class.getName()); // Generamos las cabeceras necesarias para la paginacion
            return new ResponseEntity<>(listaGestionProyectosDTO, headers, HttpStatus.OK);  // Devolvemos la lista de proyectos (El tamaño maximo de la pagina)
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(GestionProyectosDTO.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Método para obtener una lista de proyectos padre de los proyectos activos o de todos
     *
     * @param fromActiveProjects si es true se trae solo los proyectos padre de los proyectos activos, si es false
     *                           se traen los proyectos padre de todos ls proyectos
     * @return una lista de proyectos con los datos justos y necesarios (es decir, código, nombre y poco mas)
     * @throws IntranetException si el usuario no tiene autorización o si falla alguna operación
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSPADRE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrProyectos>> getParentProjectsOfProjects(
            @Param("fromActiveProjects") boolean fromActiveProjects) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_GET_PARENT_PROYECTS_OF_PARENTS,userLogged,RequestMethod.GET,fromActiveProjects);
            List<PrProyectos> proyectosList = gestionProyectosService.getParentProjectsOfProjectsByCurrentUser(
                    fromActiveProjects);
            return new ResponseEntity<>(proyectosList, HttpStatus.OK);  // Devolvemos la lista de proyectos (El tamaño maximo de la pagina)
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getAllActiveProjects() throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        log.info(LogConstants.LOG_GET_ALLPROYECTOSACTIVOS, SecurityUtils.getCurrentUserLogin());
        return new ResponseEntity<>(gestionProyectosService.getAllActiveProjects(), HttpStatus.OK);
    }

    /**
     * Controlador usado para el selector de proyectos.
     *
     * @param page           objeto page con la participation de las paginas
     * @param userTextFilter Parámetro que hace referencia o al nombre del proyecto o el código
     * @param activos        Parámetro que indica si el proyecto está activo o no
     * @return Una página de la entidad ProyectosDTO
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERSELECTORPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<SelectorProyectosDTO>> getProjectsSelectorPageable(Pageable page,
                                                                                  @RequestParam(required = false, defaultValue = "") String userTextFilter,
                                                                                  @RequestParam Boolean activos,
                                                                                  @RequestParam(required = false) String originView,
                                                                                  @RequestParam(required = false) Integer idCiaEmpleado) throws IntranetException {
        return ResponseEntity.ok(gestionProyectosService.getSelectorProjectsPageable(page, userTextFilter, activos, originView, idCiaEmpleado));
    }

    /**
     * Método que devuelve una lista de empleados que pueden ser validadores de un proyecto
     *
     * @return una lista de empleados
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERVALIDADORES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosCanBeValidators() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_EMPLEADOSVALIDADORES, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getEmpleadosCanBeValidators(), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * método para obtener los proyectos hijos del proyecto
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSHIJO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrProyectos>> getHijos(@PathVariable Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_PROYECTOHIJO, userLoggedIn, RequestMethod.GET,idProyecto);
            return new ResponseEntity<>(proyectoService.getHijos(idProyecto), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PreAuthorize("""
            hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')\
            OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')\
            """)
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_EXPORTARPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaExcel(SolicitudListaProyectosDTO solicitudListaProyectosDTO, HttpServletResponse response, String vistaOrigen) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_CONSULTAS_EXCEL,userLoggedIn,RequestMethod.POST,vistaOrigen);
            ModelAndView modelAndView = gestionProyectosService.getProyectosExcelView(solicitudListaProyectosDTO, response, vistaOrigen);
            modelAndView.setStatus(HttpStatus.OK);
            return modelAndView;
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método POST que recibe la información del equipo de trabajo de un proyecto para exportarlo a un archivo Excel.
     * @param equipoTrabajoJson
     * @param response
     * @return
     * @throws IntranetException
     */
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_EXPORTAREQUIPOTRABAJO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getExportarEquipoTrabajoExcel(@RequestBody List<Object> equipoTrabajoJson, HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        List<EmpleadoEquipoDTO> equipoTrabajo = new ArrayList<EmpleadoEquipoDTO>();
        ObjectMapper mapper = new ObjectMapper();

        for (Object empleadoEquipoTrabajo: equipoTrabajoJson)
        {
            equipoTrabajo.add(mapper.convertValue(empleadoEquipoTrabajo, EmpleadoEquipoDTO.class));
        }

        try {
            ModelAndView modelAndView = equiposTrabajoService.getEquipoTrabajoExcel(equipoTrabajo, response);
            modelAndView.setStatus(HttpStatus.OK);

            return modelAndView;

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve una lista de ids de los proyectos asociados a un RT
     *
     * @return un lista de ids de proyectos
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSBRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getProjectsIdsByIdRT(@RequestParam Integer idCiaRT) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_PROYECTOIDCIART, userLoggedIn, RequestMethod.GET, idCiaRT);
            return new ResponseEntity<>(proyectoService.getProjectsIdsByIdRT(idCiaRT), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos pertenecientes a UE
     *
     * @param idsUE lista con los ids de las UE
     * @return una lista de  proyectos
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSUE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdsUE(@RequestParam List<Integer> idsUE) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDSUE, userLogged, idsUE);
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdsUE(idsUE), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos asociados a un RT
     *
     * @param idCiaRT identificaror del responsable técnico
     * @return un lista de  proyectos
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdRT(@RequestParam Integer idCiaRT) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDCIART, userLogged, idCiaRT);
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdRT(idCiaRT), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos asociados a un RT
     *
     * @param idCiaRC identificaror del responsable técnico
     * @return un lista de  proyectos
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRC_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdRC(@RequestParam Integer idCiaRC) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDCIARC, userLogged, idCiaRC);
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdRC(idCiaRC), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos asociados a un Validador
     *
     * @param idCiaValidador identificador del validador
     * @return un lista de  proyectos
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSVALIDADOR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdValidador(@RequestParam Integer idCiaValidador) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDCIAVALIDADOR, userLogged, idCiaValidador);
            List<SelectorProyectosDTO> p = proyectoService.getAllProjectsByIdValidador(idCiaValidador);
            return new ResponseEntity<>(p, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos
     * de los empleados que se es manager
     *
     * @param idCiaManager identificador del Manager
     * @return un lista de  proyectos
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSMANAGER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdManager(@RequestParam Integer idCiaManager) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDCIAMANAGER, userLogged, idCiaManager);
            List<SelectorProyectosDTO> p = proyectoService.getAllProjectsByIdManager(idCiaManager);
            return new ResponseEntity<>(p, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET/AllEmployeesByProjects
     *
     * @param projectsIds Lista con los ids de los proyectos seleccionados para obtener sus empleados
     * @return Lista de ids de los empleados asociados a unos proyectos determinados
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERIDTODOSEMPLEADOSPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getAllEmployeesIdsByProjects(@RequestParam List<Integer> projectsIds) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_GET_EMPLEADOs_BYPROYECT,userLogged,RequestMethod.GET,projectsIds);
            List<Integer> empleadosIds = proyectoService.getAllEmployeesIdsByProjectsIds(projectsIds);
            return new ResponseEntity<>(empleadosIds, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value=ApiConstants.PROYECTOCONTROLLER_OBTENERNUMDAYS_EQUIPOTRABAJO_PATH,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getNumDaysToEditTeamWork() throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        return new ResponseEntity<>(numDaysToEditTeamWork,HttpStatus.OK);
    }
}