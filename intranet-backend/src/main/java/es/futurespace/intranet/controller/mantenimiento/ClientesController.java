package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.ClientesService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;

@Controller
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
public class ClientesController {

    private static final Logger log = LogManager.getLogger(ClientesController.class);

    private static final String URI_BASE = "/api/clientes/";

    @Autowired
    private ClientesService clientesService;

    /**
     * GET  /clientes: Devuelve la lista de clientes con paginación dependiendo del
     * parametro que se introduzca en el fintro de busqueda.
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF, Tipo Cliente o Sector. Input de busqueda.
     * @return - ResponseEntity con status 201 (Created) y body con lista de clientes dependiendo dependiendo
     * de la paginación y del filtro de busqueda,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista de clientes
     */
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_OBTENERLISTACLIENTESPAGINACION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<ClClientes>> getClientsPageable(Pageable pageable,
                                                               @RequestParam(value = "userTextFilter", required = false,
                                                                       defaultValue = "") String userTextFilter) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            // Obtenemos la lista de Clientes con Paginacion del servicio

            Page<ClClientes> clientes = clientesService.getClientsPageable(pageable, userTextFilter);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(clientes, Constants.ENTITY_NAME_CLIENTES);

            return ResponseEntity.ok().headers(headers).body(clientes);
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }


    /**
     * GET : obtiene una lista con todos los clientes
     *
     * @return devuelve una lista con todos los clientes pero en un objeto ClienteLimitedDTO
     */
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClienteLimitedDTO>> getAllClientesInClientesLimitedDTO() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_GET_ALLCLIENTS, userLogin);
        try {
            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            return ResponseEntity.ok().body(clientesService.getAllClientesInClientesLimitedDTO());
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET : obtiene una lista con todos los clientes de los proyectos identificadots por su id
     *
     * @return devuelve una lista con todos los clientes pero en un objeto ClienteLimitedDTO
     */
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORIDPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClienteLimitedDTO>> getClientesByIdPojectsDTO(@RequestParam List<Integer> idProjects) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_GET_ALLCLIENTS, userLogin);
        try {
            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            return ResponseEntity.ok().body(clientesService.getClientesByIdProjectsDTO(idProjects));
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET : obtiene una lista con todos los clientes de los proyectos identificadots por su id
     *
     * @return devuelve una lista con todos los clientes pero en un objeto ClienteLimitedDTO
     */
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClienteLimitedDTO>> getClientesByRTDTO() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer idCiaRT = SecurityUtils.getCurrentUserUidCia();
        log.info(LogConstants.LOG_GET_ALLCLIENTS, userLogin);
        try {
            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            return ResponseEntity.ok().body(clientesService.getClientesByRT(idCiaRT));
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET : obtiene una lista con todos los clientes de los proyectos identificadots por su id
     *
     * @return devuelve una lista con todos los clientes pero en un objeto ClienteLimitedDTO
     */
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRC_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClienteLimitedDTO>> getClientesByRCDTO() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer idCiaRC = SecurityUtils.getCurrentUserUidCia();
        log.info(LogConstants.LOG_GET_ALLCLIENTS, userLogin);
        try {
            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            return ResponseEntity.ok().body(clientesService.getClientesByRC(idCiaRC));
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET : obtiene una lista con todos los clientes
     *
     * @return devuelve una lista con todos los clientes pero en un objeto ClienteLimitedDTO
     */
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClienteLimitedDTO>> getClientesLimitedFromProjectsForCurrentUser(
            @Param("fromActiveProjects") boolean fromActiveProjects) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            return ResponseEntity.ok().body(clientesService.getClientesFromProjectsByCurrentUser(fromActiveProjects));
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * POST  /clientes: Crea un nuevo cliente
     *
     * @return - ResponseEntity con status 201 (Created) y body con cliente creado,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo crear el cliente
     */
    @PostMapping(value = ApiConstants.CLIENTESCONTROLLER_CREARCLIENTE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClClientes> createCliente(@RequestBody ClClientes cliente) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_CREATE_CLIENT, userLogin, RequestMethod.POST);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            cliente.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            ClClientes clienteCreated = clientesService.createCliente(cliente);

            return ResponseEntity.created(new URI(URI_BASE + clienteCreated.getIdCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_CLIENTES,
                            clienteCreated.getIdCliente().toString()))
                    .body(clienteCreated);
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT  /clientes: Actualiza un cliente
     *
     * @return - ResponseEntity con status 201 (Created) y body con cliente actualizado,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no está logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo actualizar el cliente
     */
    @PutMapping(value = ApiConstants.CLIENTESCONTROLLER_ACTUALIZARCLIENTE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClClientes> updateCliente(@RequestBody ClClientes cliente) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_UPDATE_CLIENT, userLogin, RequestMethod.PUT);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            cliente.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            ClClientes clienteCreated = clientesService.updateCliente(cliente);

            return ResponseEntity.created(new URI(URI_BASE + clienteCreated.getIdCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_CLIENTES,
                            clienteCreated.getIdCliente().toString()))
                    .body(clienteCreated);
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

}
