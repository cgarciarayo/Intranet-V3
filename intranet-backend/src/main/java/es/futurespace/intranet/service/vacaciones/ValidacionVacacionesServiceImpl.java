package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.repository.vacaciones.PeticionesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de la Interfaz ValidaVacacionesService
 */
@Service
public class ValidacionVacacionesServiceImpl implements ValidacionVacacionesService{

    private static final Logger log = FsLogManager.getLogger(ValidacionVacacionesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private PeticionesVacacionesRepository peticionesVacacionesRepository;

    @Override
    public List<EmPeticionesVacaciones> getHollidaysToValidate(Integer idCiaManager) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getUserHollidayRequests", userLoggedIn);

        try {
            return peticionesVacacionesRepository.findByIdCiaEmpleado(idCiaManager);
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public void setHollidaysToAcept(Integer idEstadoVacaciones, String descripcion, Integer idCiaUsuarioModi, Integer idPeticionesVacaciones) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getUserHollidayRequests", userLoggedIn);

        try {
            //return peticionesVacacionesRepository.updateEstadoVacaciones(idEstadoVacaciones, descripcion, idCiaUsuarioModi, idPeticionesVacaciones);
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

}
