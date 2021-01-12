package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.ClientesService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Controller
@RequestMapping("/api")
@CrossOrigin
public class ClientesController {

    private static final Logger log = LogManager.getLogger(ClientesController.class);
    private static final String ENTITY_NAME = "CltClientes";
    private static final String URI_BASE = "/api/clientes/";

    @Autowired
    private ClientesService clientesService;

    /**
     * GET  /clientes: Devuelve la lista de clientes.
     * @return
     *  - ResponseEntity con status 201 (Created) y body con lista de clientes,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = "/clientes",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CltClientes>> getAllClientes() {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - getAll Clientes", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            List<CltClientes> clientesList = clientesService.getAllClientes();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
                    .body(clientesList);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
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
        finally{
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    /**
     * GET  /clientes/ubicaciones: Devuelve DTO con listas de paises y provincias.
     * @return
     *  - ResponseEntity con status 201 (Created) y body con DTO de paises y provincias,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el DTO
     */
    @GetMapping(value = "/clientes/ubicaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UbicacionesDTO> getUbicaciones() {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - getAll Ubicaciones", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            UbicacionesDTO ubicaciones = clientesService.getUbicaciones();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
                    .body(ubicaciones);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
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
        finally{
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    /**
     * POST  /clientes: Crea un nuevo cliente
     * @return
     *  - ResponseEntity con status 201 (Created) y body con cliente creado,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo crear el cliente
     */
    @PostMapping(value = "/clientes",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CltClientes> createCliente(@RequestBody CltClientes cliente) {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try{
            log.info("[{}] {} - create Cliente", userLogin, RequestMethod.POST);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            cliente.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            CltClientes clienteCreated = clientesService.createCliente(cliente);

            return ResponseEntity.created(new URI(URI_BASE + clienteCreated.getIdCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            clienteCreated.getIdCliente().toString()))
                    .body(clienteCreated);
        }
        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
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
        finally{
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    /**
     * PUT  /clientes: Actualiza un cliente
     * @return
     *  - ResponseEntity con status 201 (Created) y body con cliente actualizado,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo actualizar el cliente
     */
    @PutMapping(value = "/clientes",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CltClientes> updateCliente(@RequestBody CltClientes cliente) {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try{
            log.info("[{}] {} - update Cliente", userLogin, RequestMethod.PUT);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            cliente.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            CltClientes clienteCreated = clientesService.updateCliente(cliente);

            return ResponseEntity.created(new URI(URI_BASE + clienteCreated.getIdCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            clienteCreated.getIdCliente().toString()))
                    .body(clienteCreated);
        }
        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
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
        finally{
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

}
