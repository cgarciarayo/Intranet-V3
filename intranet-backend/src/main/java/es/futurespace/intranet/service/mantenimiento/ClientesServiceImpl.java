package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtClientes;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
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
            //TODO:

            /* Updating cliente */
            clienteRepository.save(cliente);

            return clienteRepository.getOne(cliente.getIdCliente());
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


}
