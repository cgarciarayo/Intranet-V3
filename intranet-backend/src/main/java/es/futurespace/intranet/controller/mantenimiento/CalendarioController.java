package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.entity.vacaciones.VcVacacionesDatosGenerales;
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
     * @param idOficina id de la oficina que hay que trarse los datos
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
            CalendarioDTO resultList = calendarioService.getCalendario(idOficina, userLoggedIn);
            return new ResponseEntity<>(resultList, httpStatus);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("{} Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * Metodo para crear uno o varios dias en el calendario
     * @param dias lista con los dias que se van a insertar en la bbdd
     * @return el ResponseEntity con status 201 (Created) y el cuerpo del dia creado
     * o status 400 (Bad Request) si los dias no son validos
     * o status 500 (Internal Server Error) si hay un fallo no contermplado
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @PostMapping(value = "/calendarioDia",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClCalendario>> createDia(@RequestBody List<ClCalendario> dias) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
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
            log.info("{} Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * Metodo para crear una jornada en el calendario
     * @param jornada objeto calendario con los datos de la jornada que se va a insertar en bbdd
     * @return ResponseEntity con status 201 (created) y el id de la jornada creada
     * o status 400 (Bad Request) si la jornada no es valida
     * o status 500 (Internal Server Error) si hay un fallo no contermplado
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @PostMapping(value = "/calendarioJornada",
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClCalendario> createJornada(@RequestBody ClCalendario jornada) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        try{
            ClCalendario createdCalendario = calendarioService.createJornada(jornada, userLoggedIn);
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
            log.info("{} Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * Metodo para crear la fecha de caducidad de vacaciones
     * @param fechaCaducidad objeto calendario con los datos de la fecha de caducidad
     * @return ResponseEntity con status 201 (created) y el id de la jornada creada
     * o status 400 (Bad Request) si el parametro no es valido
     * o status 500 (Internal Server Error) si hay un fallo no contermplado
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @PostMapping(value = "/calendarioCaducidad",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<VcVacacionesDatosGenerales> createCaducidad(@RequestBody VcVacacionesDatosGenerales fechaCaducidad) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        try{
            VcVacacionesDatosGenerales createdCaducidad = calendarioService.createCaducidad(fechaCaducidad, userLoggedIn);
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
     * Metodo para actualizar una jornada ya existente
     * @param jornadasPrevias lista con los objetos jornada ya existentes que se van a modificar
     * @return el ResponseEntity con status created (201) y la nueva jornada actualizada
     * o status 400 (Bad Request) si el parametro no es valido
     * o status 500 (Internal Server Error) si hay un fallo no contermplado
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @PutMapping(value = "/calendarioUpdate",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClCalendario> updateJornada(@RequestBody List<ClCalendario> jornadasPrevias) throws IntranetException{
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
     * Metodo para eliminar dias del calendario
     * @param dias lista con los ids de los dias a eliminar
     * @return ResponseEntity con satuts 200 (OK) y los ids
     * o status 400 (Bad Request) si el parametro no es valido
     * o status 500 (Internal Server Error) si hay un fallo no contermplado
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @DeleteMapping(value = "/calendarioDelete",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteDay(@RequestBody List<Integer> dias) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        validateUser(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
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

    /**
     * Metodo para validar que el usuario persistido no es null
     * @param userLoggedIn usuario persistido
     * @throws IntranetException si el usuariopersistido es null
     */
    public void validateUser(String userLoggedIn) throws IntranetException{
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }
}
