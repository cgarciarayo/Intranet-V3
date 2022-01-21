package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.GestionProyectosService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static es.futurespace.intranet.utils.Constants.FINALLY_RESPONSE;


@Controller
@RequestMapping("/api")
@CrossOrigin
public class ProyectosController {

    private final Logger log = FsLogManager.getLogger(ProyectosController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";

    private final ProyectoService proyectoService;

    private final GestionProyectosService gestionProyectosService;

    @Autowired
    public ProyectosController(ProyectoService proyectoService, GestionProyectosService gestionProyectosService){
        this.proyectoService = proyectoService;
        this.gestionProyectosService = gestionProyectosService;
    }

    /**
     * Metodo que devuelve los datos de un proyecto, en caso de que el id del proyecto se reciba a null, se devolverá
     * un DTO inicializado
     * @param idProyecto id del proyecto del que se quiere obtener la información
     * @return un DTO con la información del proyecto necesaria
     * */
    @GetMapping(value = "/proyecto/{idProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> getProyectoDTO(@PathVariable Integer idProyecto) throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            log.info("[{}] {} - Get project", userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getProyectoDTO(idProyecto,userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }
    /**
     * PUT /proyecto/{idProyecto} :
     * Metodo que se utiliza para guardar la información del panel de edicion de proyectos de la intranet
     * @param proyectosDTO contiene la información del proyecto indicada en el formulario
     * @return responseEntity
     */
    @PutMapping(value = "/proyecto/{idProyecto}",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> updateProyectoDTO(@PathVariable Integer idProyecto, @RequestBody ProyectosDTO proyectosDTO) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if(userLoggedIn==null){
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - update Project - {} ", idProyecto, userLoggedIn, RequestMethod.PUT);

        try{
            return new ResponseEntity<>(proyectoService.updateProyectoDTO(idProyecto,proyectosDTO),httpStatus);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }
    /**
     * POST /proyecto/{idProyecto} :
     * Metodo que se utiliza para guardar la información del panel de alta de proyectos de la intranet
     * @param proyectosDTO contiene la información del proyecto indicada en el formulario
     * @return responseEntity
     */
    @PostMapping(value = "/proyecto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> createProyectoDTO(@RequestBody ProyectosDTO proyectosDTO) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if(userLoggedIn==null){
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] - Create Project - {} ", userLoggedIn, RequestMethod.POST);

        try{
            return new ResponseEntity<>(proyectoService.createProyectoDTO(proyectosDTO),httpStatus);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }


    /**
     * Método para obtener una lista de proyectos con la que rellenar una página de la tabla de front. La lista está
     * contenida en un Page con los datos de la pagina y ordenación
     * @param pageable objeto con los datos sobre la configuración de la paginación (nº de pagina, si se ordena por
     *                 código o nombre de mayor a menor...)
     * @param activos booleano que indica si se quieren solo los proyectos activos o todos
     * @param unidadesEjecucionElegidas unidades de ejecucion por las que filtrar
     * @param searchByCode campo de texto para filtrar por código de proyecto
     * @param searchByName campo de texto para filtrar por nombre de proyecto
     * @param filterStartDateDesde string con una fecha para filtrar por fecha de inicio desde esta fecha
     * @param filterStartDateHasta string con una fecha para filtrar por fecha de inicio hasta esta fecha
     * @param filterEndDateDesde string con una fecha para filtrar por fecha fin desde esta fecha
     * @param filterEndDateHasta string con una fecha para filtrar por fecha fin hasta esta fecha
     * @param estados lista de Integers con los ids de estados de proyecto por los que se quiere filtrar
     * @param idsCliente lista de ids de cliente por los que se quiere filtrar
     * @return un objeto page con la lista de proyectos
     * @throws IntranetException si el usuario no tiene autorización o si falla alguna operación
     */
    @GetMapping(value = "/gestionProyectos/getProyectosPageable",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<GestionProyectosDTO>> getProyectosPageableGestionProyectos(
            Pageable pageable,
            @RequestParam("activos") boolean activos,
            @RequestParam(value = "unidadesEjecucion", required = false) List<Integer> unidadesEjecucionElegidas,
            @RequestParam(value = "searchByCode",required = false) String searchByCode,
            @RequestParam(value = "searchByName",required = false) String searchByName,
            @RequestParam(value = "filterStartDateDesde",required = false) String filterStartDateDesde,
            @RequestParam(value = "filterStartDateHasta",required = false) String filterStartDateHasta,
            @RequestParam(value = "filterEndDateDesde",required = false) String filterEndDateDesde,
            @RequestParam(value = "filterEndDateHasta",required = false) String filterEndDateHasta,
            @RequestParam(value = "estados",required = false) List<Integer> estados,
            @RequestParam(value = "clientesSelectedIds", required = false) List<Integer> idsCliente,
            @RequestParam(value = "rtsSelectedIds", required = false) List<Integer> idsRts,
            @RequestParam(value = "rcsSelectedIds", required = false) List<Integer> idsRcs)
            throws IntranetException {

        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        String url = "/api/gestionProyectos/getProyectosPageable";
        HttpStatus httpStatus = HttpStatus.OK;

        try {

            Page<GestionProyectosDTO> listaGestionProyectosDTO = gestionProyectosService.getGestionProyectosDTO(pageable,
                    activos, searchByCode, searchByName, filterStartDateDesde, filterStartDateHasta,
                    filterEndDateDesde, filterEndDateHasta, estados, unidadesEjecucionElegidas, idsCliente,idsRts,idsRcs);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(listaGestionProyectosDTO, url); // Generamos las cabeceras necesarias para la paginacion
            return new ResponseEntity<>(listaGestionProyectosDTO,headers, HttpStatus.OK);  // Devolvemos la lista de proyectos (El tamaño maximo de la pagina)

        }catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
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
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    @GetMapping(value = "/proyecto/getAllActiveProjects",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrProyectos>> getAllActiveProjects() throws IntranetException{
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
        HttpStatus httpStatus = HttpStatus.OK;

        log.info("[{}] - Getting all active projects",userLogged);
        try {
            return new ResponseEntity<>(gestionProyectosService.getAllActiveProjects(), HttpStatus.OK);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * Método que devuelve una lista de empleados que pueden ser validadores de un proyecto
     * @return un lista de empleados
     * */
    @GetMapping(value = "/proyecto/validadores",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosCanBeValidators() throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            log.info("[{}] {} - Get employees that can be validators", userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getEmpleadosCanBeValidators(), HttpStatus.OK);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }
    /**
     * Método para saber si el usuario tiene el rol de ADMIN
     * @return un empleado
     * */
    @GetMapping(value = "/proyecto/adminUser",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> getAdminUser() throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            log.info("[{}] {} - Admin User", userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getAdminUser(), HttpStatus.OK);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * Método que devuelve una lista de ids de los proyectos asociados a un RT
     * @return un lista de ids de proyectos
     * */
    @GetMapping(value = "/proyecto/getProjectsIdsByRT",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getProjectsIdsByIdRT(@RequestParam Integer idCiaRT) throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            log.info("[{}] {} - Get project ids where idCiaRT is: {}", userLoggedIn, RequestMethod.GET, idCiaRT);
//            List<String> listReturn = new ArrayList<>();
//            for(Integer id : proyectoService.getProjectsIdsByIdRT(idCiaRT)){
//                listReturn.add(id.toString());
//            }
            return new ResponseEntity<>(proyectoService.getProjectsIdsByIdRT(idCiaRT), HttpStatus.OK);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * Método que devuelve un ResponseEntity con el resultado de la operación y la lista de proyectos asociados a un RT
     * @param idCiaRT identificaror del responsable técnico
     * @return un lista de  proyectos
     * */
    @GetMapping(value = "/proyecto/getAllProjectsByIdRT",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrProyectos>> getProjectsByIdRT(@RequestParam Integer idCiaRT) throws IntranetException{
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
        HttpStatus httpStatus = HttpStatus.OK;

        log.info("[{}] - Controller trying to get projects by idCiaRT: {}",userLogged, idCiaRT);
        try {
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdRT(idCiaRT), HttpStatus.OK);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * GET/AllEmployeesByProjects
     * @param projectsIds Lista con los ids de los proyectos seleccionados para obtener sus empleados
     * @return Lista de ids de los empleados asociados a unos proyectos determinados
     */
    @GetMapping(value = "proyectos/getAllEmployeesIdsByProjects",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getAllEmployeesIdsByProjects(@RequestParam List<Integer> projectsIds){
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            if (userLogin == null) {
                httpStatus= HttpStatus.UNAUTHORIZED;
                return new ResponseEntity<>(httpStatus);
            }

            List<Integer> empleadosIds = proyectoService.getAllEmployeesIdsByProjectsIds(projectsIds);
            httpStatus= HttpStatus.OK;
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET/AllEmployeesByProjects
     * @param projectsIds Lista con los ids de los proyectos seleccionados para obtener sus empleados
     * @return Empleados de los proyectos asociados a unos proyectos determinados
     */
    @GetMapping(value = "proyectos/getAllEmployeesByProjects",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllEmployeessByProjects(@RequestParam List<Integer> projectsIds){
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            if (userLogin == null) {
                httpStatus= HttpStatus.UNAUTHORIZED;
                return new ResponseEntity<>(httpStatus);
            }
            List<EmEmpleados> empleados = proyectoService.getAllEmployeesByProjectsIds(projectsIds);
            httpStatus= HttpStatus.OK;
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }


}