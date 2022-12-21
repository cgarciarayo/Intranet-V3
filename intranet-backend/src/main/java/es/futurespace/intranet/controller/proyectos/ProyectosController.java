package es.futurespace.intranet.controller.proyectos;


import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.proyectos.GestionProyectosService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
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

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Controller
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
public class ProyectosController {

    private final Logger log = FsLogManager.getLogger(ProyectosController.class);


    private final ProyectoService proyectoService;
    private final GestionProyectosService gestionProyectosService;

    @Autowired
    public ProyectosController(ProyectoService proyectoService, GestionProyectosService gestionProyectosService) {

        this.proyectoService = proyectoService;
        this.gestionProyectosService = gestionProyectosService;
    }

    /**
     * Metodo que devuelve los datos de un proyecto, en caso de que el id del proyecto se reciba a null, se devolverá
     * un DTO inicializado
     *
     * @param idProyecto id del proyecto del que se quiere obtener la información
     * @return un DTO con la información del proyecto necesaria
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_USER') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> getProyectoDTO(@PathVariable Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTO, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getProyectoDTO(idProyecto, userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * Metodo que devuelve los datos de un proyecto, en caso de que el id del proyecto se reciba a null, se devolverá
     * un DTO inicializado
     *
     * @param idProyecto id del proyecto del que se quiere obtener la información
     * @return un DTO con la información del proyecto necesaria
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_USER') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERDATOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrProyectos> getProyectoInfoIA(@PathVariable Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTO, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getProyectoInfoIA(idProyecto, userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * PUT /proyecto/{idProyecto} :
     * Metodo que se utiliza para guardar la información del panel de edicion de proyectos de la intranet
     *
     * @param proyectosDTO contiene la información del proyecto indicada en el formulario
     * @return responseEntity
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER')")
    @PutMapping(value = ApiConstants.PROYECTOCONTROLLER_ACTUALIZAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> updateProyectoDTO(@PathVariable Integer idProyecto, @RequestBody ProyectosDTO proyectosDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_UPDATE_PROYECTO, idProyecto, userLoggedIn, RequestMethod.PUT);

        try {
            return new ResponseEntity<>(proyectoService.updateProyectoDTO(idProyecto, proyectosDTO), httpStatus);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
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
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER')")
    @PutMapping(value = ApiConstants.PROYECTOCONTROLLER_ACTUALIZARVARIOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<ProyectosDTO>> updateProyectosDTOs(@RequestBody List<ProyectosDTO> proyectosDTOList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_UPDATE_PROYECTOS, proyectosDTOList.size(), userLoggedIn, RequestMethod.PUT);

        try {
            return new ResponseEntity<>(proyectoService.updateProyectosDTO(proyectosDTOList), httpStatus);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * POST /proyecto :
     * Metodo que se utiliza para guardar la información del panel de alta de proyectos de la intranet
     *
     * @param proyectosDTO contiene la información del proyecto indicada en el formulario
     * @return responseEntity
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER')")
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> createProyectoDTO(@RequestBody ProyectosDTO proyectosDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_CREATE_PROYECTO, userLoggedIn, RequestMethod.POST);

        try {
            return new ResponseEntity<>(proyectoService.createProyectoDTO(proyectosDTO), httpStatus);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * POST /proyecto/creaproyectos
     * Metodo que se utiliza para guardar la información del panel de alta de proyectos de la intranet
     *
     * @param proyectosDTOList contiene la información del proyecto indicada en el formulario
     * @return responseEntity
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER')")
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_CREARPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ProyectosDTO>> createProyectosDTO(@RequestBody List<ProyectosDTO> proyectosDTOList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_CREATE_PROYECTO, userLoggedIn, RequestMethod.POST);

        try {
            return new ResponseEntity<>(proyectoService.createProyectosDTO(proyectosDTOList), httpStatus);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }


    /**
     * Método para obtener una lista de proyectos con la que rellenar una página de la tabla de front. La lista está
     * contenida en un Page con los datos de la pagina y ordenación
     *
     * @param pageable                   un objeto pageable, si la solicitud tiene los parámetros "page", "size" y "sort", los recoge
     *                                   para generar un objeto pageable
     * @param solicitudListaProyectosDTO DTO con la lista de todos los parámetros que llegan en la solicitud,
     *                                   el objeto Pageable es el único que no puede recoger directamente, pero el resto
     *                                   sí, incluidos los List<Integer>
     * @return un objeto page con la lista de proyectos
     * @throws IntranetException si el usuario no tiene autorización o si falla alguna operación
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<GestionProyectosDTO>> getProyectosPageableGestionProyectos(
            Pageable pageable, SolicitudListaProyectosDTO solicitudListaProyectosDTO, String vistaOrigen)
            throws IntranetException {

        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        String url = ApiConstants.API_PATH + ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH;
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            solicitudListaProyectosDTO.setPageable(pageable);

            Page<GestionProyectosDTO> listaGestionProyectosDTO = gestionProyectosService.getGestionProyectosDTO(
                    solicitudListaProyectosDTO, vistaOrigen);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(listaGestionProyectosDTO, url); // Generamos las cabeceras necesarias para la paginacion
            return new ResponseEntity<>(listaGestionProyectosDTO, headers, HttpStatus.OK);  // Devolvemos la lista de proyectos (El tamaño maximo de la pagina)

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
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
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSPADRE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrProyectos>> getParentProjectsOfProjects(
            @Param("fromActiveProjects") boolean fromActiveProjects)
            throws IntranetException {

        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        HttpStatus httpStatus = HttpStatus.OK;

        try {
            List<PrProyectos> proyectosList = gestionProyectosService.getParentProjectsOfProjectsByCurrentUser(
                    fromActiveProjects);
            return new ResponseEntity<>(proyectosList, HttpStatus.OK);  // Devolvemos la lista de proyectos (El tamaño maximo de la pagina)

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }


    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getAllActiveProjects() throws IntranetException {
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
        HttpStatus httpStatus = HttpStatus.OK;

        log.info(LogConstants.LOG_GET_ALLPROYECTOSACTIVOS, userLogged);
        try {
            return new ResponseEntity<>(gestionProyectosService.getAllActiveProjects(), HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error(e);
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * Controlador usado para el selector de proyectos.
     *
     * @param page           objeto page con la paticion de las paginas
     * @param userTextFilter Parámetro que hace referencia o al nombre del proyecto o el código
     * @param activos        Parámetro que indica si el proyecto está activo o no
     * @return Una pagina de la entidad ProyectosDTO
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERSELECTORPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<SelectorProyectosDTO>> getProjectsSelectorPageable(Pageable page,
                                                                                  @RequestParam(value = "userTextFilter", required = false,
                                                                                          defaultValue = "") String userTextFilter,
                                                                                  @RequestParam Boolean activos,
                                                                                  @RequestParam(required = false) String originView)
            throws IntranetException {

        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();

        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_GET_ALLPROYECTOSTOSETINFO, userLogged);

        try {
            if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            Page<SelectorProyectosDTO> selectorProyectosDTOS =
                    gestionProyectosService.getSelectorProjectsPageable(page, userTextFilter, activos, originView);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(selectorProyectosDTOS, Constants.PROYECTOS_ENTITY_NAME);

            return ResponseEntity.ok().headers(headers).body(selectorProyectosDTOS);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }


    /**
     * Método que devuelve una lista de empleados que pueden ser validadores de un proyecto
     *
     * @return un lista de empleados
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERVALIDADORES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosCanBeValidators() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LogConstants.LOG_GET_EMPLEADOSVALIDADORES, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getEmpleadosCanBeValidators(), HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * Método para saber si el usuario tiene el rol de ADMIN
     *
     * @return un empleado
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER') OR hasRole('ROLE_USER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERUSUARIOADMIN_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> getAdminUser() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            log.info(LogConstants.LOG_GET_ADMINUSUARIO, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getAdminUser(), HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * método para obtener los proyectos hijos del proyecto
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSHIJO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrProyectos>> getHijos(@PathVariable Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTOHIJO, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getHijos(idProyecto), HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_EXPORTARPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaExcel(SolicitudListaProyectosDTO solicitudListaProyectosDTO, HttpServletResponse response, String vistaOrigen) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        ModelAndView modelAndView = new ModelAndView();

        try {
            modelAndView = gestionProyectosService.getProyectosExcelView(solicitudListaProyectosDTO, response, vistaOrigen);
            modelAndView.setStatus(httpStatus);
            return modelAndView;
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }


    /**
     * Método que devuelve una lista de ids de los proyectos asociados a un RT
     *
     * @return un lista de ids de proyectos
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSBRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getProjectsIdsByIdRT(@RequestParam Integer idCiaRT) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTOIDCIART, userLoggedIn, RequestMethod.GET, idCiaRT);
            return new ResponseEntity<>(proyectoService.getProjectsIdsByIdRT(idCiaRT), HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos pertenecientes a UE
     *
     * @param idsUE lista con los ids de las UE
     * @return una lista de  proyectos
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSUE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdsUE(@RequestParam List<Integer> idsUE) throws IntranetException {
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
        HttpStatus httpStatus = HttpStatus.OK;

        log.info(LogConstants.LOG_GET_PROYECTOBYIDSUE, userLogged, idsUE);
        try {
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdsUE(idsUE), HttpStatus.OK);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos asociados a un RT
     *
     * @param idCiaRT identificaror del responsable técnico
     * @return un lista de  proyectos
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdRT(@RequestParam Integer idCiaRT) throws IntranetException {
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
        HttpStatus httpStatus = HttpStatus.OK;

        log.info(LogConstants.LOG_GET_PROYECTOBYIDCIART, userLogged, idCiaRT);
        try {
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdRT(idCiaRT), HttpStatus.OK);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos asociados a un RT
     *
     * @param idCiaRC identificaror del responsable técnico
     * @return un lista de  proyectos
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRC_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdRC(@RequestParam Integer idCiaRC) throws IntranetException {
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
        HttpStatus httpStatus = HttpStatus.OK;

        log.info(LogConstants.LOG_GET_PROYECTOBYIDCIARC, userLogged, idCiaRC);
        try {
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdRC(idCiaRC), HttpStatus.OK);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos asociados a un Validador
     *
     * @param idCiaValidador identificador del validador
     * @return un lista de  proyectos
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSVALIDADOR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdValidador(@RequestParam Integer idCiaValidador) throws IntranetException {
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null || !empleadoLogeado.getIdCiaEmpleado().equals(idCiaValidador))
            throw new IntranetException(ErroresEnum.FORBIDDEN);

        HttpStatus httpStatus = HttpStatus.OK;

        log.info(LogConstants.LOG_GET_PROYECTOBYIDCIAVALIDADOR, userLogged, idCiaValidador);
        try {
            List<SelectorProyectosDTO> p = proyectoService.getAllProjectsByIdValidador(idCiaValidador);
            return new ResponseEntity<>(p, HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos
     * de los empleados que se es manager
     *
     * @param idCiaManager identificador del Manager
     * @return un lista de  proyectos
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSMANAGER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdManager(@RequestParam Integer idCiaManager) throws IntranetException {
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();

        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null || !empleadoLogeado.getIdCiaEmpleado().equals(idCiaManager))
            throw new IntranetException(ErroresEnum.FORBIDDEN);

        HttpStatus httpStatus = HttpStatus.OK;

        log.info(LogConstants.LOG_GET_PROYECTOBYIDCIAMANAGER, userLogged, idCiaManager);
        try {
            List<SelectorProyectosDTO> p = proyectoService.getAllProjectsByIdManager(idCiaManager);
            return new ResponseEntity<>(p, HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * GET/AllEmployeesByProjects
     *
     * @param projectsIds Lista con los ids de los proyectos seleccionados para obtener sus empleados
     * @return Lista de ids de los empleados asociados a unos proyectos determinados
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERIDTODOSEMPLEADOSPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getAllEmployeesIdsByProjects(@RequestParam List<Integer> projectsIds) {
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            if (userLogin == null) {
                httpStatus = HttpStatus.UNAUTHORIZED;
                return new ResponseEntity<>(httpStatus);
            }

            List<Integer> empleadosIds = proyectoService.getAllEmployeesIdsByProjectsIds(projectsIds);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(empleadosIds, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET/AllEmployeesByProjects
     *
     * @param projectsIds Lista con los ids de los proyectos seleccionados para obtener sus empleados
     * @return Empleados de los proyectos asociados a unos proyectos determinados
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERIDTODOSEMPLEADOSIDPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllEmployeessByProjects(@RequestParam List<Integer> projectsIds) {
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            if (userLogin == null) {
                httpStatus = HttpStatus.UNAUTHORIZED;
                return new ResponseEntity<>(httpStatus);
            }
            List<EmEmpleados> empleados = proyectoService.getAllEmployeesByProjectsIds(projectsIds);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET/AllEmployeesByProjects
     *
     * @param projectsIds Lista con los ids de los proyectos seleccionados para obtener sus empleados
     * @return Empleados de los proyectos asociados a unos proyectos determinados
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERRTIDPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getRTsByIdProjects(@RequestParam List<Integer> projectsIds) {
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            if (userLogin == null) {
                httpStatus = HttpStatus.UNAUTHORIZED;
                return new ResponseEntity<>(httpStatus);
            }
            List<EmEmpleados> empleados = proyectoService.getRTsByIdProjects(projectsIds);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET/AllEmployeesByProjects
     *
     * @param projectsIds Lista con los ids de los proyectos seleccionados para obtener sus empleados
     * @return Empleados de los proyectos asociados a unos proyectos determinados
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERRCIDPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getRCsByIdProjects(@RequestParam List<Integer> projectsIds) {
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            if (userLogin == null) {
                httpStatus = HttpStatus.UNAUTHORIZED;
                return new ResponseEntity<>(httpStatus);
            }
            List<EmEmpleados> empleados = proyectoService.getRCsByIdProjects(projectsIds);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET/getbyspecs
     *
     * @param search parámetro que contiene las condiciones de búsqueda, page permite devolver la lista por páginas
     * @return Proyectos asociados a los parámetros de búsqueda
     */
    @GetMapping(ApiConstants.PROYECTOCONTROLLER_OBTENERASOCIADOSPARAMETROS_PATH)
    @ResponseBody
    public Page<PrProyectos> getAllBySpecification(@RequestParam(value = "search") String search, Pageable page) {
        return proyectoService.findAllBySpecification(search, page);
    }
}
