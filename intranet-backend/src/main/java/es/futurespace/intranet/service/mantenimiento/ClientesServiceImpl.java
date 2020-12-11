package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.EstadosOfertaOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtClientes;
import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.ContactosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


@Service
public class ClientesServiceImpl implements ClientesService {

    private static final Logger log = FsLogManager.getLogger(ClientesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private ClienteRepository clienteRepository;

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
