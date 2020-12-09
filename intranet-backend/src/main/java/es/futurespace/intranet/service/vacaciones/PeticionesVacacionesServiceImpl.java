package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.Empleado;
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
 * Servicio de la Interfaz PeticionesVacacionesService
 */
@Service
public class PeticionesVacacionesServiceImpl implements PeticionesVacacionesService{

    private static final Logger log = FsLogManager.getLogger(PeticionesVacacionesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private PeticionesVacacionesRepository peticionesVacacionesRepository;

    private Empleado empleado;

    /**
     * Metodo que devuelve todas las peticiones de vacaciones del año en curso
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return peticionesVacacionesList lista de las peticiones de vacaciones
     */
    @Override
    public List<EmPeticionesVacaciones> getAllPeticionesVacacionesAñoEnCurso(String userLoggedIn) {
        try{
            Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();
            List<EmPeticionesVacaciones> peticionesVacacionesList = peticionesVacacionesRepository.findPeticionesVacacionesAñoEnCurso(idCiaEmpleado);
            log.debug("[{}] peticionesVacacionesList.size = {}", userLoggedIn, peticionesVacacionesList.size());
            if(log.isTraceEnabled()){
                peticionesVacacionesList.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
            }
            return peticionesVacacionesList;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
}
