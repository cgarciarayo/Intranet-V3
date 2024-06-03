package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.clientes.ClientesUtil;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;
import static es.futurespace.intranet.utils.enums.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;


@Service
@Log4j2
public class ClientesServiceImpl implements ClientesService {

    private final AuthenticationFacade principal;

    private final ClienteRepository clienteRepository;

    private final ProyectoRepository proyectoRepository;
    private final EmpleadosRepository empleadosRepository;

    public ClientesServiceImpl(AuthenticationFacade principal, ClienteRepository clienteRepository,
                               ProyectoRepository proyectoRepository,
                               EmpleadosRepository empleadosRepository) {
        this.principal = principal;
        this.clienteRepository = clienteRepository;
        this.proyectoRepository = proyectoRepository;
        this.empleadosRepository = empleadosRepository;
    }

    /**
     * Método que obtiene todos los clientes para poder mostrarlos.
     * @param pageable
     * @return PageImpl
     * @throws IntranetException
     */
    @Override
    public Page<ClClientes> getAllClientsPageable(Pageable pageable) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Page<ClClientes> clientes;
        Pageable pag;

        /*****************************************************************************************************
         * Modificación: el problema de recalcular el número de páginas dependiendo del número de clientes   *
         * seleccionado por página, surgía al estar en las últimas páginas y recalcular a un intervalo       *
         * más pequeño de estas con menos clientes por página. La solución que se ha adoptado es que         *
         * cada vez que ocurra ese caso, se devuelva siempre la primera página.                              *
         *****************************************************************************************************/

        try {

            int totalClientesBBDD = clienteRepository.numberClients(); //Numero total de clientes en BBDD.
            int clientesPorPagina = pageable.getPageSize(); //Cuantos clientes se han seleccionado por página en la web.
            int pagTotales = totalClientesBBDD/clientesPorPagina; //Cuantas páginas hay que mostrar para el nº de clientes.

            if(pageable.getPageNumber() > pagTotales) //Si la página en la que se estaba, es mayor que el total de páginas al recalcular...
            {
                pag = pageable.first(); //...se muestra la primera página.
                clientes = clienteRepository.findAllClientesPageable(pag);
                return new PageImpl<>(clientes.getContent().stream().map(ClientesUtil::generarCliente).collect(Collectors.toList()), pag, clientes.getTotalElements());
            }
            else
            {
                clientes = clienteRepository.findAllClientesPageable(pageable);
                return new PageImpl<>(clientes.getContent().stream().map(ClientesUtil::generarCliente).collect(Collectors.toList()), pageable, clientes.getTotalElements());
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve una lista de los cientes con paginación y
     * filtra la lista según la palabra introducida en el filtro de busqueda
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF, Tipo Cliente o Sector. Input de busqueda.
     * @return Devuelve la lista de clientes con paginación dependiendo del filtro de busqueda
     * @throws IntranetException IntranetException
     */
    @Override
    public Page<ClClientes> getClientsPageable(Pageable pageable, String userTextFilter) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Page<ClClientes> clientes = clienteRepository.findClientesPageable(pageable, userTextFilter);
            return new PageImpl<>(clientes.getContent().stream().map(ClientesUtil::generarCliente).collect(Collectors.toList()), pageable, clientes.getTotalElements());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que recupera una lista con todos los clientes en base de datos pero en objetos ClienteLimitedDTO
     *
     * @return una lista de objetos tipo ClienteLimitedDTO
     */
    public List<ClienteLimitedDTO> getAllClientesInClientesLimitedDTO() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            return clienteRepository.getAllClientesLimited();

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que recupera una lista con los clientes de los proyectos de los que se es RT.
     *
     * @return una lista de objetos tipo ClienteLimitedDTO
     */
    public List<ClienteLimitedDTO> getClientesByRT(Integer idCiaRT) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        this.checkRTPermissions();
        try {
            List<Integer> idProyectos = proyectoRepository.findIdsProyectoByRT(idCiaRT);
            List<ClClientes> clientes = clienteRepository.getClientesByIdProjects(idProyectos);
            return clientes.stream().map(cl -> new ClienteLimitedDTO(cl.getIdCliente(), cl.getNombre(), cl.getCif(), cl.getPais().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Busca todos los proyectos en los que el empleado participa o participó como RT, RC, Director o TAM/SDM y
     * obtiene los clientes de esos proyectos
     *
     * @param fromActiveProjects si esta a true solo busca entre los proyectos activos y si está a false busca entre todos
     * @return una lista con los clientes encontrados
     * @throws IntranetException si el usuario no tiene los roles necesarios
     */
    public List<ClienteLimitedDTO> getClientesFromProjectsByCurrentUser(boolean fromActiveProjects) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(principal.getLoggedIdCia())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null
                && empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null
                && empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && (empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto() || empleado.getIdPuesto() == PuestosEnum.SDM.getIdPuesto())) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        try {
            if (empleado.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null
            || empleado.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) != null
                    )
            {
                log.info(LogConstants.LOG_ADMIN_NOT_PROJECTCLIENTS, userLoggedIn);
                if (fromActiveProjects) {
                    log.info(LogConstants.LOG_GET_ACTIVE_PROJECTS, userLoggedIn);
                    return clienteRepository.getAllClientesLimitedFromActiveProjects();
                } else {
                    log.info(LogConstants.LOG_GET_ALL_PROJECTS, userLoggedIn);
                    return clienteRepository.getAllClientesLimitedFromAllProjects();
                }
            }

            if (fromActiveProjects) {
                log.info(LogConstants.LOG_GET_ACTIVE_PROJECTS2, userLoggedIn);
                return clienteRepository.getAllClientsFromActiveProjectsByUser(empleado.getIdCiaEmpleado());
            } else {
                log.info(LogConstants.LOG_GET_ALL_PROJECTS2, userLoggedIn);
                return clienteRepository.getAllClientsFromAllProjectsByUser(empleado.getIdCiaEmpleado());
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Método para dar de alta un nuevo cliente
     *
     * @param cliente Objeto cliente a ser almacenado
     * @return ClClientes Objeto cliente que se ha dado de alta
     * @throws IntranetException Si el cliente no se pudo crear
     */
    @Override
    public ClClientes createCliente(ClClientes cliente) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        // Realiza la operación de guardado
        try {
            // Valida los campos de cliente
            validateCliente(cliente);
            return clienteRepository.save(cliente);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para actualizar un cliente
     *
     * @param cliente Objeto cliente modificado para actualizar al anterior
     * @return ClClientes objeto cliente actualizddo
     * @throws IntranetException Si el cliente no se pudo actualizar
     */
    @Override
    public ClClientes updateCliente(ClClientes cliente) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            // Valida los campos del cliente
            validateCliente(cliente);

            // Actualiza los campos del cliente
            clienteRepository.updateCliente(cliente.getIdCliente(), cliente.getNombre(),cliente.getEmail(), cliente.getCif(),
                    cliente.getDireccion(), cliente.getLocalidad(), cliente.getCodigoPostal(),
                    cliente.getProvincia(), cliente.getPais(),
                    cliente.getTelefono1(), cliente.getTelefono2(),
                    cliente.getWeb(), cliente.getTipoCliente(), cliente.getSector(), cliente.getEmpleadoTAM(),
                    cliente.getExCliente(), cliente.getIdCiaUsuarioModi());

            log.info(LOG_INFO + LogConstants.LOG_INFO_UPDATE_CLIENT,
                    userLoggedIn,
                    RequestMethod.POST,userLoggedIn,cliente.getNombre());
            ClClientes cl = clienteRepository.getOne(cliente.getIdCliente());
            return ClientesUtil.generarCliente(cl);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    ////////////////////Validaciones//////////////////////

    /**
     * Comprueba que los campos del cliente son válidos
     *
     * @param cliente Objeto cliente a validar
     * @throws IntranetException INVALID_ID_CLIENT, NAME_NULL, CLIENT_ALREADY_EXISTS, CLIENT_NOT_FOUND
     */
    private void validateCliente(ClClientes cliente) throws IntranetException {
        String nombre = cliente.getNombre();
        ClClientes clienteAux;
        CtProvincias provincia = cliente.getProvincia();
        CtPaises pais = cliente.getPais();

        //Validación Pais
        if (pais == null) {
            log.error(LogConstants.LOG_PAIS_NOT_NULL,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CLIENT_COUNTRY_NULL);
        } else {
            //Validación Provincia, el numero 79 es la valor asignado a spain
            if (pais.getIdPais() == 79 && provincia == null) {
                log.error(LogConstants.LOG_PROVINCIA_NOT_NULL,
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CLIENT_REGION_NULL);
            }
        }

        // Validación nombre
        if (nombre == null) {
            log.error(LogConstants.LOG_CLIENTE_NOT_NULL,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        } else {   // Check nombre not exist already
            clienteAux = clienteRepository.findByNombreLike(nombre);
            if (clienteAux != null && !cliente.getIdCliente().equals(clienteAux.getIdCliente())) {
                log.error(LogConstants.LOG_CLIENTE_EXIST,
                        SecurityUtils.getCurrentUserLogin(),
                        clienteAux.getNombre(),
                        clienteAux.getIdCliente(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CLIENT_ALREADY_EXISTS);
            }

        }

        if (cliente.getCif() != null) {
            clienteAux = clienteRepository.findByCif(cliente.getCif());
            if (clienteAux != null && !cliente.getIdCliente().equals(clienteAux.getIdCliente())) {
                log.error(LogConstants.LOG_CLIENTE_EXIST,
                        SecurityUtils.getCurrentUserLogin(),
                        clienteAux.getNombre(),
                        clienteAux.getIdCliente(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CLIENT_ALREADY_EXISTS);
            }

        }

        /* Common validations */
        validateClientes2(cliente);
    }

    /**
     * Comprueba que la longitud de parametos de cliente son validos
     *
     * @param cliente Objeto cliente a validar
     * @throws IntranetException MAX_LENGTH_FIELD_EXCEEDED
     */
    private void validateClientes2(ClClientes cliente) throws IntranetException {
        Integer idCliente = cliente.getIdCliente();
        /* Update validations */
        if (idCliente > 0) {
            // Check that client exist
            ClClientes clienteAux = clienteRepository.findByIdCliente(idCliente);
            if (clienteAux == null) {
                log.error(LogConstants.LOG_CLIENTE_NOT_EXIST,
                        SecurityUtils.getCurrentUserLogin(),
                        cliente.getNombre(),
                        idCliente,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CLIENT_NOT_FOUND);
            }
        }

        if (cliente.getNombre() != null && cliente.getNombre().length() > 100) {
            log.error(LogConstants.LOG_NOMBRE_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getCif() != null && cliente.getCif().length() > 9) {
            log.error(LogConstants.LOG_CIF_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getDireccion() != null && cliente.getDireccion().length() > 100) {
            log.error(LogConstants.LOG_DIRECCION_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getLocalidad() != null && cliente.getLocalidad().length() > 30) {
            log.error(LogConstants.LOG_LOCALIDAD_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getCodigoPostal() != null && cliente.getCodigoPostal().length() > 5) {
            log.error(LogConstants.LOG_CODPOST_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }

        validateClientes3(cliente);
    }

    private void validateClientes3(ClClientes cliente) throws IntranetException {
        if (cliente.getTelefono1() != null && cliente.getTelefono1().length() > 12) {
            log.error(LogConstants.LOG_TEL1_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getTelefono2() != null && cliente.getTelefono2().length() > 12) {
            log.error(LogConstants.LOG_TEL2_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }

        if (cliente.getWeb() != null && cliente.getWeb().length() > 100) {
            log.error(LogConstants.LOG_WEB_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }


    /**
     * Método para comprobar si el empleado tiene rol de RT o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de RT ni de administrador
     */
    private void checkRTPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = empleadosRepository.findByIdCiaEmpleado(principal.getLoggedIdCia())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error(LogConstants.LOG_NOT_RT_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

}
