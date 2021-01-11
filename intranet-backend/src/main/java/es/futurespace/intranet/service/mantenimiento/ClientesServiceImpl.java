package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.PaisRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.ProvinciaRepository;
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

    @Autowired
    private PaisRepository paisRepository;

    @Autowired
    private ProvinciaRepository provinciaRepository;

    /**
     * Metodo que devuelve una lista con todos los clientes
     * @return Lista de todos los clientes
     * @throws IntranetException Si no se pudo obtener la lista de clientes
     */
    @Override
    public List<CltClientes> getAllClientes() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getAll Clientes", userLoggedIn);

        try {
            List<CltClientes> clientesList = clienteRepository.findAll();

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
     * Metodo que devuelve una lista con todos los paises
     * @return List<CtPaises> Lista de todos los paises
     * @throws IntranetException Si no se pudo obtener la lista de paises
     */
    @Override
    public UbicacionesDTO getUbicaciones() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getAll Paises", userLoggedIn);

        try {
            UbicacionesDTO ubicaciones = new UbicacionesDTO();

            List<CtPaises> paisesList = paisRepository.findAll();
            List<CtProvincias> provinciasList = provinciaRepository.findAll();

            ubicaciones.setPaisesList(paisesList);
            ubicaciones.setProvinciasList(provinciasList);

            log.debug("[{}] ubicaciones = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    ubicaciones);
            if (log.isTraceEnabled()) {
                paisesList.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
            }

            return ubicaciones;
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
     * @return CltClientes Objeto cliente que se ha dado de alta
     * @throws IntranetException Si el cliente no se pudo crear
     */
    @Override
    public CltClientes createCliente(CltClientes cliente) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] create Cliente", userLoggedIn);

        try {
            /* Check cliente is valid */
            validateNombreCliente(cliente);
            validateParamsLength(cliente);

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
     * @return CltClientes objeto cliente actualizddo
     * @throws IntranetException Si el cliente no se pudo actualizar
     */
    @Override
    public CltClientes updateCliente(CltClientes cliente) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] update Cliente", userLoggedIn);

        try {
            /* Check cliente is valid */
            validateIdCliente(cliente);
            validateExistClient(cliente);
            validateNombreCliente(cliente);
            validateParamsLength(cliente);

            /* Updating cliente */
            clienteRepository.updateCliente(cliente.getIdCliente(), cliente.getNombre(), cliente.getCif(),
                    cliente.getDireccion(), cliente.getLocalidad(), cliente.getCodigoPostal(),
                    cliente.getProvincia(), cliente.getPais(),
                    cliente.getTelefono1(), cliente.getTelefono2(), cliente.getFax(),
                    cliente.getWeb(), cliente.getTipoCliente(), cliente.getSector(), cliente.getEmpleadoTAM(),
                    cliente.getExCliente(), cliente.getIdCiaUsuarioModi());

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
    private void validateIdCliente (CltClientes cliente) throws IntranetException {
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
    private void validateExistClient(CltClientes cliente) throws IntranetException {

        CltClientes clienteAux;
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
    private void validateNombreCliente(CltClientes cliente) throws IntranetException {
        CltClientes clienteAux;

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
     * Comprueba que el resto de parametor de cliente son validos
     * @param cliente Objeto cliente a validar
     * @throws IntranetException NAME_NULL
     */
    private void validateParamsLength(CltClientes cliente) throws IntranetException{
        if(cliente.getNombre()!=null && cliente.getNombre().length() > 100) {
                log.error("[{}] El campo nombre del cliente no puede exceder 50 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if(cliente.getCif()!=null && cliente.getCif().length() > 9) {
                log.error("[{}] El campo cif del cliente no puede exceder 9 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if(cliente.getDireccion()!=null && cliente.getDireccion().length() > 100) {
                log.error("[{}] El campo direccion del cliente no puede exceder 100 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if(cliente.getLocalidad()!=null && cliente.getLocalidad().length() > 30) {
                log.error("[{}] El campo localidad del cliente no puede exceder 30 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if(cliente.getCodigoPostal()!=null && cliente.getCodigoPostal().length() > 5) {
                log.error("[{}] El campo codigo postal del cliente no puede exceder 5 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }

        if(cliente.getTelefono1()!=null && cliente.getTelefono1().length() > 12) {
                log.error("[{}] El campo telefono 1 del cliente no puede exceder 12 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if(cliente.getTelefono2()!=null && cliente.getTelefono2().length() > 12) {
                log.error("[{}] El campo telefono 2 del cliente no puede exceder 12 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if(cliente.getFax()!=null && cliente.getFax().length() > 12) {
                log.error("[{}] El campo fax del cliente no puede exceder 12 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if(cliente.getWeb()!=null && cliente.getWeb().length() > 100) {
                log.error("[{}] El campo web del cliente no puede exceder 100 caracteres. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
    }

}
