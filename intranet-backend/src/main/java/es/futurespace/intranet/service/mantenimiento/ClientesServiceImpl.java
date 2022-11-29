package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.PaisRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.ProvinciaRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;
import java.util.stream.Collectors;

import static es.futurespace.intranet.exception.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.constants.Constants.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;


@Service
public class ClientesServiceImpl implements ClientesService {

    private static final Logger log = FsLogManager.getLogger(ClientesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final ClienteRepository clienteRepository;

    private final PaisRepository paisRepository;

    private final ProvinciaRepository provinciaRepository;

    private final ProyectoRepository proyectoRepository;

    @Autowired
    public ClientesServiceImpl(ClienteRepository clienteRepository,
                               PaisRepository paisRepository,
                               ProvinciaRepository provinciaRepository,
                               ProyectoRepository proyectoRepository) {
        this.clienteRepository = clienteRepository;
        this.paisRepository = paisRepository;
        this.provinciaRepository = provinciaRepository;
        this.proyectoRepository = proyectoRepository;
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
            Page<ClClientes> clientes = clienteRepository.findClientesPageable(pageable.previousOrFirst(), userTextFilter);
            return new PageImpl<>(clientes.getContent().stream().map(cl -> new ClClientes(cl.getIdCliente(), cl.getNombre(), cl.getCif(), cl.getDireccion(), cl.getLocalidad(), cl.getCodigoPostal(), cl.getProvincia(), cl.getPais(), cl.getTelefono1(), cl.getTelefono2(), cl.getFax(), cl.getWeb(), cl.getTipoCliente(), cl.getSector(), cl.getIdCiaEmpleadoTamSdm(), cl.getEmpleadoTAM(), cl.getExCliente())).collect(Collectors.toList()), pageable, clientes.getTotalElements());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que recupera una lista con todos los clientes en base de datos pero en objetos ClienteLimitedDTO
     *
     * @return una lista de objetos tipo ClienteLimitedDTO
     */
    public List<ClienteLimitedDTO> getAllClientesInClientesLimitedDTO() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return clienteRepository.getAllClientesLimited();

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que recupera una lista con los clientes de los proyectos identificados por su id en un DTO.
     *
     * @return una lista de objetos tipo ClienteLimitedDTO
     */
    public List<ClienteLimitedDTO> getClientesByIdProjectsDTO(List<Integer> idProyectos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        this.checkDirectorOrAdminPermissions();
        try {
            List<ClClientes> clientes = clienteRepository.getClientesByIdProjects(idProyectos);
            return clientes.stream().map(cl -> new ClienteLimitedDTO(cl.getIdCliente(), cl.getNombre(), cl.getCif(), cl.getPais().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que recupera una lista con los clientes de los proyectos de los que se es RC.
     *
     * @return una lista de objetos tipo ClienteLimitedDTO
     */
    public List<ClienteLimitedDTO> getClientesByRC(Integer idCiaRC) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        this.checkRCPermissions();
        try {
            List<Integer> idProyectos = proyectoRepository.findIdsProyectoByRC(idCiaRC);
            List<ClClientes> clientes = clienteRepository.getClientesByIdProjects(idProyectos);
            return clientes.stream().map(cl -> new ClienteLimitedDTO(cl.getIdCliente(), cl.getNombre(), cl.getCif(), cl.getPais().getNombre())).collect(Collectors.toList());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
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
                    rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null) {
                log.info("[{}] - Employee has admin role and can see all projects and clients", userLoggedIn);
                if (fromActiveProjects) {
                    log.info("[{}] - Getting clients from active projects", userLoggedIn);
                    return clienteRepository.getAllClientesLimitedFromActiveProjects();
                } else {
                    log.info("[{}] - Getting clients from all projects", userLoggedIn);
                    return clienteRepository.getAllClientesLimitedFromAllProjects();
                }
            }

            if (fromActiveProjects) {
                log.info("[{}] - Getting clients from active projects for this user", userLoggedIn);
                return clienteRepository.getAllClientsFromActiveProjectsByUser(empleado.getIdCiaEmpleado());
            } else {
                log.info("[{}] - Getting clients from all projects for this user", userLoggedIn);
                return clienteRepository.getAllClientsFromAllProjectsByUser(empleado.getIdCiaEmpleado());
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        String idCliente = cliente.getIdCliente().toString();

        // Realiza la operación de guardado
        try {
            // Valida los campos de cliente
            validateCliente(cliente);

            clienteRepository.save(cliente);

            log.info(LOG_INFO + " - created cliente with idCliente:{}",
                    userLoggedIn,
                    RequestMethod.POST,
                    idCliente);
            ClClientes cl = clienteRepository.findByNombreLike(cliente.getNombre());
            return new ClClientes(cl.getIdCliente(), cl.getNombre(), cl.getCif(), cl.getDireccion(), cl.getLocalidad(), cl.getCodigoPostal(), cl.getProvincia(), cl.getPais(), cl.getTelefono1(), cl.getTelefono2(), cl.getFax(), cl.getWeb(), cl.getTipoCliente(), cl.getSector(), cl.getIdCiaEmpleadoTamSdm(), cl.getEmpleadoTAM(), cl.getExCliente());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
            clienteRepository.updateCliente(cliente.getIdCliente(), cliente.getNombre(), cliente.getCif(),
                    cliente.getDireccion(), cliente.getLocalidad(), cliente.getCodigoPostal(),
                    cliente.getProvincia(), cliente.getPais(),
                    cliente.getTelefono1(), cliente.getTelefono2(), cliente.getFax(),
                    cliente.getWeb(), cliente.getTipoCliente(), cliente.getSector(), cliente.getEmpleadoTAM(),
                    cliente.getExCliente(), cliente.getIdCiaUsuarioModi());

            log.info(LOG_INFO + " - updated cliente ",
                    userLoggedIn,
                    RequestMethod.POST);
            ClClientes cl = clienteRepository.getOne(cliente.getIdCliente());
            return new ClClientes(cl.getIdCliente(), cl.getNombre(), cl.getCif(), cl.getDireccion(), cl.getLocalidad(), cl.getCodigoPostal(), cl.getProvincia(), cl.getPais(), cl.getTelefono1(), cl.getTelefono2(), cl.getFax(), cl.getWeb(), cl.getTipoCliente(), cl.getSector(), cl.getIdCiaEmpleadoTamSdm(), cl.getEmpleadoTAM(), cl.getExCliente());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
        Integer idCliente = cliente.getIdCliente();
        String nombre = cliente.getNombre();
        ClClientes clienteAux;
        CtProvincias provincia = cliente.getProvincia();
        CtPaises pais = cliente.getPais();

        //Validación Pais
        if (pais==null){
            log.error("[{}] El campo pais no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CLIENT_COUNTRY_NULL);
        }
        else{
            //Validación Provincia, el numero 79 es la valor asignado a spain
            if(pais.getIdPais() == 79 && provincia == null){
                log.error("[{}] El campo provincia no puede ser null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CLIENT_REGION_NULL);
            }
        }

        // Validación idCliente
        if (idCliente == null || idCliente < -1) {
            log.error("[{}] El id del cliente no es válido [id={}]. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    idCliente,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CLIENT);
        }

        // Validación nombre
        if (nombre == null) {
            log.error("[{}] El campo nombre del cliente no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        } else {   // Check nombre not exist already
            clienteAux = clienteRepository.findByNombreLike(nombre);
            if (clienteAux != null && !cliente.getIdCliente().equals(clienteAux.getIdCliente())) {
                log.error("[{}] Cliente con nombre {} ya existe. Id [{}] encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        clienteAux.getNombre(),
                        clienteAux.getIdCliente(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CLIENT_ALREADY_EXISTS);
            }

        }
        //Validación CIF

        /*if (cliente.getCif() == null) {
            log.error("[{}] El campo nombre del cliente no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CIF_NULL);
        }
        else{*/
        //En el caso de que se quiera establecer la obligatoriedad de introducir el CIF solo habría que descomentar
        //el código de arriba y borrar el if de abajo.
        if (cliente.getCif() != null) {
            clienteAux = clienteRepository.findByCif(cliente.getCif());
            if (clienteAux != null && !cliente.getIdCliente().equals(clienteAux.getIdCliente())) {
                log.error("[{}] Cliente con nombre {} ya existe. Id [{}] encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        clienteAux.getNombre(),
                        clienteAux.getIdCliente(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CLIENT_ALREADY_EXISTS);
            }

        }


        /* Update validations */
        if (idCliente > 0) {
            // Check that client exist
            clienteAux = clienteRepository.findByIdCliente(idCliente);
            if (clienteAux == null) {
                log.error("[{}] Cliente con nombre {} no existe existe. Id [{}] no encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        nombre,
                        idCliente,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CLIENT_NOT_FOUND);
            }
        }

        /* Common validations */
        validateParamsLength(cliente);
    }

    /**
     * Comprueba que la longitud de parametos de cliente son validos
     *
     * @param cliente Objeto cliente a validar
     * @throws IntranetException MAX_LENGTH_FIELD_EXCEEDED
     */
    private void validateParamsLength(ClClientes cliente) throws IntranetException {
        if (cliente.getNombre() != null && cliente.getNombre().length() > 100) {
            log.error("[{}] El campo nombre del cliente no puede exceder 100 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getCif() != null && cliente.getCif().length() > 9) {
            log.error("[{}] El campo cif del cliente no puede exceder 9 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getDireccion() != null && cliente.getDireccion().length() > 100) {
            log.error("[{}] El campo direccion del cliente no puede exceder 100 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getLocalidad() != null && cliente.getLocalidad().length() > 30) {
            log.error("[{}] El campo localidad del cliente no puede exceder 30 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getCodigoPostal() != null && cliente.getCodigoPostal().length() > 5) {
            log.error("[{}] El campo codigo postal del cliente no puede exceder 5 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }

        if (cliente.getTelefono1() != null && cliente.getTelefono1().length() > 12) {
            log.error("[{}] El campo telefono 1 del cliente no puede exceder 12 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getTelefono2() != null && cliente.getTelefono2().length() > 12) {
            log.error("[{}] El campo telefono 2 del cliente no puede exceder 12 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getFax() != null && cliente.getFax().length() > 12) {
            log.error("[{}] El campo fax del cliente no puede exceder 12 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if (cliente.getWeb() != null && cliente.getWeb().length() > 100) {
            log.error("[{}] El campo web del cliente no puede exceder 100 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
    }

    /**
     * Método para comprobar si el usuario tiene rol de administrador o de director
     **/
    private void checkDirectorOrAdminPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not manager role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de RT o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de RT ni de administrador
     */
    private void checkRTPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not RT role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el usuario tiene rol de responsable comercial
     **/
    private void checkRCPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not RC role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

}
