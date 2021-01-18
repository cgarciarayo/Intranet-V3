package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.exception.IntranetException;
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
public class UbicacionesServiceImpl implements UbicacionesService {

    private static final Logger log = FsLogManager.getLogger(UbicacionesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private PaisRepository paisRepository;

    @Autowired
    private ProvinciaRepository provinciaRepository;

    /**
     * Metodo que devuelve una DTO las listas de paises y provincias
     * @return UbicacionesDTO objeto con ambas listas
     * @throws IntranetException Si no se pudo obtener el DTO
     */
    @Override
    public UbicacionesDTO getUbicaciones() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getAll Paises y Provincias", userLoggedIn);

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
     * Metodo que devuelve una lista con paises
     * @return List<CtPaises> lista con todos los paises
     * @throws IntranetException IntranetException
     */
    @Override
    public List<CtPaises> getPaises() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getAll Paises", userLoggedIn);

        try {
            List<CtPaises> paisesList = paisRepository.findAll();

            log.debug("[{}] paisesList = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    paisesList);

            return paisesList;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que devuelve una lista con las provincias de España
     *
     * @return List<CtProvincias> Lista con todas las provincias de España
     * @throws IntranetException IntranetException
     */
    @Override
    public List<CtProvincias> getProvincias() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getAll Provincias", userLoggedIn);

        try {
            List<CtProvincias> provinciasList = provinciaRepository.findAll();

            log.debug("[{}] provinciasList = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    provinciasList);

            return provinciasList;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


}
