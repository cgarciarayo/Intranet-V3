package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.ClientesService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
@Log4j2
public class ClientesController {

    private final ClientesService clientesService;

    public ClientesController(ClientesService clientesService) {
        this.clientesService = clientesService;
    }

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
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<ClClientes>> getClientsPageable(Pageable pageable,
                                                               @RequestParam(required = false,
                                                                       defaultValue = "") String userTextFilter,@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_ALLCLIENTS,userLogin,RequestMethod.GET);

            /*************************************************************************************************************
             * Modificación: se han diferenciado los dos casos posibles, para ello se comprueba si "userTextFilter" es   *
             * una cadena vacía (recordar que "userTextFilter" recoge lo introducido en la barra de búsqueda), es decir, *
             * si se ha utilizado o no el buscador. En el caso de se una cadena vacía, se está en el caso de mostrar     *
             * todos los clientes.                                                                                       *
             *************************************************************************************************************/

            Page<ClClientes> clientes;

            if(!userTextFilter.isEmpty()){
                clientes = clientesService.getClientsPageable(pageable, userTextFilter);
            } else {
                clientes = clientesService.getAllClientsPageable(pageable);
            }
            return ResponseEntity.ok().body(clientes);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET: obtiene una lista con todos los clientes
     *
     * @return devuelve una lista con todos los clientes pero en un objeto ClienteLimitedDTO
     */
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClienteLimitedDTO>> getAllClientesInClientesLimitedDTO(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_ALLCLIENTS, userLogin,RequestMethod.GET);
            return ResponseEntity.ok().body(clientesService.getAllClientesInClientesLimitedDTO());
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /**
     * GET : obtiene una lista con todos los clientes de los proyectos identificadots por su id
     *
     * @return devuelve una lista con todos los clientes pero en un objeto ClienteLimitedDTO
     */
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClienteLimitedDTO>> getClientesByRTDTO(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_ALLCLIENTS, userLogin,RequestMethod.GET);
            Integer idCiaRT = SecurityUtils.getCurrentUserUidCia();
            return ResponseEntity.ok().body(clientesService.getClientesByRT(idCiaRT));
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET: obtiene una lista con todos los clientes
     *
     * @return devuelve una lista con todos los clientes pero en un objeto ClienteLimitedDTO
     */
    @GetMapping(value = ApiConstants.CLIENTESCONTROLLER_OBTENERLISTATODOSCLIENTESPORUSUARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClienteLimitedDTO>> getClientesLimitedFromProjectsForCurrentUser(
            @Param("fromActiveProjects") boolean fromActiveProjects,@RequestParam Integer userLogged) throws IntranetException {
            Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }
            return ResponseEntity.ok().body(clientesService.getClientesFromProjectsByCurrentUser(fromActiveProjects));
    }

    /**
     * POST  /clientes: Crea un nuevo cliente
     *
     * @return - ResponseEntity con status 201 (Created) y body con cliente creado,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo crear el cliente
     */
    @PostMapping(value = ApiConstants.CLIENTESCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClClientes> createCliente(@RequestBody ClClientes cliente,@RequestParam Integer userLogged)
            throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_CREATE_CLIENT, userLogin, RequestMethod.POST);
            cliente.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            ClClientes clienteCreated = clientesService.createCliente(cliente);
            return new ResponseEntity<>(clienteCreated, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @PutMapping(value = ApiConstants.CLIENTESCONTROLLER_PATH + "/{idCliente}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClClientes> updateCliente(@PathVariable Integer idCliente, @RequestBody ClClientes cliente,@RequestParam Integer userLogged) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_CLIENT, userLogin, RequestMethod.PUT);

            if (!cliente.getIdCliente().equals(idCliente)) {
                return ResponseEntity.badRequest().build();
            }

            cliente.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            ClClientes clienteUpdated = clientesService.updateCliente(cliente);
            return new ResponseEntity<>(clienteUpdated, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
