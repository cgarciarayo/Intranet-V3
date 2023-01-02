package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.repository.mantenimiento.cliente.PaisRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.ProvinciaRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class UbicacionesServiceImpl implements UbicacionesService {

    private static final Logger log = FsLogManager.getLogger(UbicacionesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private PaisRepository paisRepository;

    @Autowired
    private ProvinciaRepository provinciaRepository;

    /**
     * Metodo que devuelve una DTO las listas de paises y provincias
     *
     * @return UbicacionesDTO objeto con ambas listas
     */
    @Override
    public UbicacionesDTO getUbicaciones() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_UBICACION, userLoggedIn);

        try {
            UbicacionesDTO ubicaciones = new UbicacionesDTO();

            List<CtPaises> paisesList = paisRepository.getAllPaisesOrderByName();
            List<CtProvincias> provinciasList = provinciaRepository.getAllProvinciasOrderByName();

            ubicaciones.setPaisesList(paisesList);
            ubicaciones.setProvinciasList(provinciasList);

            log.debug(LogConstants.LOG_UBICACION,
                    SecurityUtils.getCurrentUserLogin(),
                    ubicaciones);
            if (log.isTraceEnabled()) {
                paisesList.forEach(e -> log.trace(LogConstants.LOG_DEBUG_IN, userLoggedIn, e));
            }

            return ubicaciones;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(LogConstants.ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que devuelve una lista con paises
     *
     * @return List<CtPaises> lista con todos los paises
     */
    @Override
    public List<CtPaises> getPaises() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_PAISES, userLoggedIn);

        try {
            List<CtPaises> paisesList = paisRepository.findAll();

            log.debug(LogConstants.LOG_PAISES,
                    SecurityUtils.getCurrentUserLogin(),
                    paisesList);

            return paisesList;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(LogConstants.ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que devuelve una lista con las provincias de España
     *
     * @return List<CtProvincias> Lista con todas las provincias de España
     */
    @Override
    public List<CtProvincias> getProvincias() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_PROVINCIAS, userLoggedIn);

        try {
            List<CtProvincias> provinciasList = provinciaRepository.findAll();

            log.debug(LogConstants.LOG_PROVINCIAS,
                    SecurityUtils.getCurrentUserLogin(),
                    provinciasList);

            return provinciasList;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(LogConstants.ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


}
