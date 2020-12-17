package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtClientes;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class ClientesServiceImpl implements ClientesService {

    private static final Logger log = FsLogManager.getLogger(ClientesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private ClienteRepository clienteRepository;

    /**
     * Metodo que devuelve una lista con todos los clientes
     * @return Lista de todos los clientes
     * @throws IntranetException Si no se pudo obtener la lista de clientes
     */
    @Override
    public List<CtClientes> getAllClientes() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getAll Clientes", userLoggedIn);

        try {
            List<CtClientes> clientesList = clienteRepository.findAll();

            log.debug("[{}] clientesList.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    clientesList.size());
            if (log.isTraceEnabled()) {
                clientesList.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
            }

            return clientesList;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para dar de alta un nuevo cliente
     * @param cliente Objeto cliente a ser almacenado
     * @retur CtClientes Objeto cliente que se ha dado de alta
     * @throws IntranetException Si el cliente
     */
    @Override
    public CtClientes createCliente(CtClientes cliente) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] create Cliente", userLoggedIn);

        try {
            /* Check cliente is valid */
            //TODO:
            validateNombreCliente(cliente);
            validateProvinciaCliente(cliente);
            validatePaisCliente(cliente);
            validateParamsLengthCliente(cliente);

            /* Saving cliente */
            clienteRepository.save(cliente);

            return clienteRepository.getOne(cliente.getIdCliente());

        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para actualizar un cliente
     * @param cliente Objeto cliente modificado para actualizar al anterior
     * @return CtClientes objeto cliente actualizddo
     * @throws IntranetException
     */
    @Override
    public CtClientes updateCliente(CtClientes cliente) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] update Cliente", userLoggedIn);

        try {
            /* Check cliente is valid */
            validateIdCliente(cliente);
            validateExistClient(cliente);
            validateNombreCliente(cliente);
            validatePaisCliente(cliente);
            validateProvinciaCliente(cliente);
            validateParamsLengthCliente(cliente);

            /* Updating cliente */

//            clienteRepository.updateCliente(cliente.getIdCliente(), cliente.getNombre(), cliente.getCif(),
//                    cliente.getDireccion(), cliente.getLocalidad(), cliente.getCodigoPostal(), cliente.getProvincia(), cliente.getPais(),
//                    cliente.getTelefono1(), cliente.getTelefono2(), cliente.getFax(),
//                    cliente.getArea(), cliente.getWeb(), cliente.getIdTipoCliente(), cliente.getIdSector(), cliente.getIdCiaEmpleadoTAM(),
//                    cliente.getExCliente(), cliente.getIdCiaUsuarioModi());

            return clienteRepository.getOne(cliente.getIdCliente());
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    ////////////////////Validaciones//////////////////////

    /**
     * Comprueba que el id de cliente es valido
     * @param cliente Objeto cliente a validar
     * @throws IntranetException INVALID_ID_CLIENT
     */
    private void validateIdCliente (CtClientes cliente) throws IntranetException {
        if (cliente.getIdCliente() == null) {
            log.error("[{}] El id del cliente no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CLIENT);
        }
        if (cliente.getIdCliente() < 0) {
            log.error("[{}] El id del cliente no puede ser menor a 0. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CLIENT);
        }

    }

    /**
     * Comprueba que el cliente existe
     * @param cliente Objeto cliente a validar
     * @throws IntranetException CLIENT_NOT_FOUND
     */
    private void validateExistClient(CtClientes cliente) throws IntranetException {

        CtClientes clienteAux;
        clienteAux = clienteRepository.findByIdCliente(cliente.getIdCliente());
        if(clienteAux == null){
            log.error("[{}] Cliente con nombre {} no existe existe. Id [{}] no encontrado. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    cliente.getNombre(),
                    cliente.getIdCliente(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CLIENT_NOT_FOUND);
        }
    }

    /**
     * Comprueba que el nombre del cliente no es null y no esta repetido
     * @param cliente Objeto cliente a validar
     * @throws IntranetException NAME_NULL, CLIENT_ALREADY_EXISTS
     */
    private void validateNombreCliente(CtClientes cliente) throws IntranetException {
        CtClientes clienteAux;

        if (cliente.getNombre() == null) {
            log.error("[{}] El campo nombre del cliente no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }

        clienteAux = clienteRepository.findByNombreLike(cliente.getNombre());

        if(clienteAux != null && !cliente.getIdCliente().equals(clienteAux.getIdCliente())){
            log.error("[{}] Cliente con nombre {} ya existe. Id [{}] encontrado. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    cliente.getNombre(),
                    clienteAux.getIdCliente(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CLIENT_ALREADY_EXISTS);
        }
    }

    /**
     * Comprueba que el campo pais del cliente no es null
     * @param cliente Objeto cliente a validar
     * @throws IntranetException CLIENT_COUNTRY_NULL
     */
    private void validatePaisCliente(CtClientes cliente) throws IntranetException {
        if (cliente.getPais() == null) {
            log.error("[{}] El campo pais del cliente no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CLIENT_COUNTRY_NULL);
        }
    }

    /**
     * Comprueba que el campo provincia del cliente no es null
     * @param cliente Objeto cliente a validar
     * @throws IntranetException CLIENT_REGION_NULL
     */
    private void validateProvinciaCliente(CtClientes cliente) throws IntranetException {
        if (cliente.getProvincia() == null) {
            log.error("[{}] El campo provincia del cliente no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CLIENT_REGION_NULL);
        }
    }

    /**
     * Comprueba que el resto de parametor de cliente son validos
     * @param cliente Objeto cliente a validar
     * @throws IntranetException NAME_NULL
     */
    private void validateParamsLengthCliente (CtClientes cliente) throws IntranetException{
        if(cliente.getNombre()!=null) {
            if (cliente.getNombre().length() > 50) {
                log.error("[{}] El campo nombre del cliente no puede exceder 50 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getCif()!=null) {
            if (cliente.getCif().length() > 9) {
                log.error("[{}] El campo cif del cliente no puede exceder 9 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getDireccion()!=null) {
            if (cliente.getDireccion().length() > 100) {
                log.error("[{}] El campo direccion del cliente no puede exceder 100 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getLocalidad()!=null) {
            if (cliente.getLocalidad().length() > 30) {
                log.error("[{}] El campo localidad del cliente no puede exceder 30 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getCodigoPostal()!=null) {
            if (cliente.getCodigoPostal().length() > 5) {
                log.error("[{}] El campo codigo postal del cliente no puede exceder 5 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getProvincia()!=null) {
            if (cliente.getProvincia().length() > 30) {
                log.error("[{}] El campo provincia del cliente no puede exceder 30 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getPais()!=null) {
            if (cliente.getPais().length() > 30) {
                log.error("[{}] El campo pais del cliente no puede exceder 30 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getTelefono1()!=null) {
            if (cliente.getTelefono1().length() > 12) {
                log.error("[{}] El campo telefono 1 del cliente no puede exceder 12 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getTelefono2()!=null) {
            if (cliente.getTelefono2().length() > 12) {
                log.error("[{}] El campo telefono 2 del cliente no puede exceder 12 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getFax()!=null) {
            if (cliente.getFax().length() > 12) {
                log.error("[{}] El campo fax del cliente no puede exceder 12 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getArea()!=null) {
            if (cliente.getArea().length() > 20) {
                log.error("[{}] El campo fax del cliente no puede exceder 20 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if(cliente.getWeb()!=null) {
            if (cliente.getWeb().length() > 100) {
                log.error("[{}] El campo web del cliente no puede exceder 100 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
    }

}
