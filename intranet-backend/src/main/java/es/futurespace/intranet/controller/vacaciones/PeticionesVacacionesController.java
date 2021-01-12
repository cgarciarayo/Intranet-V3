package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.vacaciones.PeticionesVacacionesService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing EM_PETICIONES_VACACIONES.
 */
@RestController
@RequestMapping("/api")
public class PeticionesVacacionesController {

    private static final Logger log = FsLogManager.getLogger(PeticionesVacacionesController.class);

    @Autowired
    private PeticionesVacacionesService peticionesVacacionesService;

    /**
     * GET  /peticionesVacaciones : devuelve todas las peticiones de vacaciones del año en curso
     *
     * @return resultList la lista con las peticiones de vacaciones del año en curso
     */
    @GetMapping(value = "/peticionesVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<EmPeticionesVacaciones> getAllRequestHollidayCurrentYear() {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - all peticionesVacaciones", userLoggedIn, RequestMethod.GET);
        List<EmPeticionesVacaciones> resultList;
        resultList = peticionesVacacionesService.getAllRequestHollidayCurrentYear(userLoggedIn);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }

    /**
     * Metodo para traerse todos los dias del calendario de base de datos
     * @return dto con dos listas, la de jornadas y la de dias especiales
     * @throws IntranetException si el id del usuario loggeado es null
     */
    @ResponseBody
    @GetMapping(value = "/vacaciones/calendario",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public CalendarioDTO getCalendario() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleado = new EmEmpleados();
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - all days of calendar", userLoggedIn, RequestMethod.GET);
        CalendarioDTO resultList = peticionesVacacionesService.getCalendario(userLoggedIn, empleado.getIdOficina());
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] resultList.size = {}", userLoggedIn, resultList.getListaDias().size());
        return resultList;
    }
}
