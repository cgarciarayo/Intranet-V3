package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CalendarioPK;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.CalendarioService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Rest Controller for Calendar
 */
@RestController
@Controller
@RequestMapping("/api")
@CrossOrigin
public class CalendarioController {

    private static final Logger log = LogManager.getLogger(CalendarioController.class);

    @Autowired
    private CalendarioService calendarioService;

    /**
     *
     * @return
     * @throws IntranetException
     */
    @ResponseBody
    @GetMapping(value = "/calendario",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ClCalendario> getDaysCalendario(Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - all days of calendar", userLoggedIn, RequestMethod.GET);
        List<ClCalendario> resultList = calendarioService.getDaysCalendar(userLoggedIn, idOficina);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] resultList.size = {}", userLoggedIn, resultList.size());
        return resultList;
    }

    /**
     *
     * @param clCalendario
     * @return
     * @throws IntranetException
     */
    @ResponseBody
    @PostMapping(value = "/calendario",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClCalendario> createDay(@RequestBody ClCalendario clCalendario) throws IntranetException{
        return null;
    }

    /**
     *
     * @param clCalendario
     * @return
     * @throws IntranetException
     */
    @ResponseBody
    @PutMapping(value = "/calendario",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClCalendario> updateDay(@RequestBody ClCalendario clCalendario) throws IntranetException{
        return null;
    }

    /**
     *
     * @param calendarioPK
     * @return
     * @throws IntranetException
     */
    @ResponseBody
    @DeleteMapping(value = "/calendario",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> dischargeDay(@RequestBody CalendarioPK calendarioPK) throws IntranetException{
        return null;
    }
}
