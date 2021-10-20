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
     * Método que devuelve un DTO inicializado
     * @return un DTO con la información del proyecto necesaria
     * */
    @GetMapping(value = "/proyecto/template",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> getProyectoDTOTemplate() throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            log.info("[{}] {} - Get project", userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getProyectoTemplateDTO(userLoggedIn), HttpStatus.OK);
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
     * API EndPoint para obtener la lista de proyectos completa y con Paginacion.
     *
     * @param pageable                  - Parametro del tipo Pageable para la paginacion. Incluye numero de Pagina, Tamaño, Parametro por el que se ordena y sentido del orden (Ascendente/Descendente)
     * @param activos                   - Boleano que indica si son proyectos activos o no activos
     * @param userTextFilter            - String que se utiliza para filtrar por Código, Nombre, Código Padre, Estado o Cliente. Input de busqueda.
     * @param rol                       - Vista / Role  que se utiliza en el Front (RT,RC,Director, PM o TAM)
     * @param unidadesEjecucionElegidas - Lista de ids de unidades de ejecucion introducidos desde el Front para filtrar.
     */
    @PostMapping(value = "/gestionProyectos/getProyectosPageable",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<GestionProyectosDTO>> getProyectosPageableGestionProyectos( Pageable pageable,
                                                                                          @RequestParam("activos") boolean activos,
                                                                                          @RequestParam(value = "userTextFilter", required = false) String userTextFilter,
                                                                                          @RequestParam("rol") int rol,
                                                                                          @RequestBody List<Integer> unidadesEjecucionElegidas,
                                                                                          @RequestParam(value = "clientesElegidos", required = false) List<Integer> idsCliente) throws IntranetException {
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        String url = "/api/gestionProyectos/getProyectosPageable";
        HttpStatus httpStatus = HttpStatus.OK;
        String trid = SecurityUtils.getCurrentUserLogin();

        try {
            // Obtenemos la lista de Proyectos con Paginacion del servicio
            Page<PrProyectos> proyectos = gestionProyectosService.getProyectosPageableGestionProyectos(pageable,
                    activos, userTextFilter, rol, unidadesEjecucionElegidas, idsCliente);

            if (proyectos.getContent().isEmpty()) {
                throw new IntranetException(ErroresEnum.NOT_PROJECTS_FOUNDS);
            }

            // Creamos el GestionProyectosDTO
            List<GestionProyectosDTO> listaGestionProyectosDTO = gestionProyectosService.createGestionProyectosDTO(
                    proyectos.getContent(), trid);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(proyectos, url); // Generamos las cabeceras necesarias para la paginacion
            return new ResponseEntity<>(listaGestionProyectosDTO, headers, HttpStatus.OK);  // Devolvemos la lista de proyectos (El tamaño maximo de la pagina)

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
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



}