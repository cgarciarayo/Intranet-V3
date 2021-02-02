package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.entity.vacaciones.EmVacacionesAdmin;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.CalendarioService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.sql.Date;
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
     * Metodo para traerse todos los dias del calendario de base de datos
     * @return dto con dos listas, la de jornadas y la de dias especiales
     * @throws IntranetException si el id del usuario loggeado es null
     */
    @ResponseBody
    @GetMapping(value = "/calendario",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CalendarioDTO> getCalendario(Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            CalendarioDTO resultList = calendarioService.getCalendario(userLoggedIn, idOficina);
            return new ResponseEntity<>(resultList, httpStatus);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     *
     * @param dias
     * @return
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @PostMapping(value = "/calendarioDia",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClCalendario>> createDia(@RequestBody List<ClCalendario> dias) throws IntranetException{
        log.info("{}", dias);
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {}", userLoggedIn, RequestMethod.POST);
        try{
            List<ClCalendario> createdCalendario = calendarioService.createDia(dias, userLoggedIn);
            return new ResponseEntity<>(createdCalendario, httpStatus);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     *
     * @param calendario
     * @return la jornada que ha sido creada
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @PostMapping(value = "/calendarioJornada",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClCalendario> createJornada(@RequestBody ClCalendario calendario) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {}", userLoggedIn, RequestMethod.POST);
        try{
            ClCalendario createdCalendario = calendarioService.createJornada(calendario, userLoggedIn);
            return ResponseEntity.created(new URI("/api/clCalendario/" + createdCalendario.getIdCalendario()))
                    .headers(HeaderUtil.createEntityCreationAlert("clCalendario",
                            createdCalendario.getIdCalendario().toString())).body(createdCalendario);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    @ResponseBody
    @PostMapping(value = "/calendarioCaducidad",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmVacacionesAdmin> createCaducidad(@RequestBody EmVacacionesAdmin fechaCaducidad) throws IntranetException{
        log.info("{}", fechaCaducidad);
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {}", userLoggedIn, RequestMethod.POST);
        try{
            EmVacacionesAdmin createdCaducidad = calendarioService.createCaducidad(fechaCaducidad, userLoggedIn);
            return new ResponseEntity<>(createdCaducidad, httpStatus);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     *
     * @param jornadasPrevias
     * @return
     * @throws IntranetException
     */
    @ResponseBody
    @PutMapping(value = "/calendarioUpdate",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClCalendario> updateJornada(@RequestBody List<ClCalendario> jornadasPrevias) throws IntranetException{
        log.info("{}", jornadasPrevias);
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        try{
            ClCalendario updatedJornada = calendarioService.updateJornada(jornadasPrevias, userLoggedIn);
            return new ResponseEntity<>(updatedJornada, httpStatus);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     *
     * @param dias dias que se van a eliminar
     * @return
     * @throws IntranetException
     */
    @ResponseBody
    @DeleteMapping(value = "/calendarioDelete",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteDay(@RequestBody List<Integer> dias) throws IntranetException{
        log.info("{}", dias);
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} dias a eliminar: {}", userLoggedIn, RequestMethod.DELETE, dias);
        try{
            List<Integer> clCalendario = calendarioService.eliminarDias(dias, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("dia especial", clCalendario.toString())).build();
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    public void validateUser(String userLoggedIn) throws IntranetException{
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }
}
