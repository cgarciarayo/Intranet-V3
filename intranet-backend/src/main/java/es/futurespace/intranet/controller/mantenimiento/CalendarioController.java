package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.entity.vacaciones.CaCalendariosVacaciones;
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
import java.util.ArrayList;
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
    private static final String ENTITY_NAME_CALENDAR = "CA_CALENDARIOS";
    private static final String ENTITY_NAME_TIPOS_JORNADAS = "CA_TIPOS_JORNADAS";
    private static final String FINALLY_RESPONSE = "[{}] Response {}";
    private static final String URI_BASE = "/api/calendario/";
    private final CalendarioService calendarioService;

    @Autowired
    public CalendarioController(CalendarioService calendarioService) {
        this.calendarioService = calendarioService;
    }

    /**
     * GET  /calendario
     * Devuelve una lista con los objetos de tipo CaCalendario correspondientes a la oficina y el año especificados
     * @return
     *  - ResponseEntity con status 200 (OK) y body con List<CaCalendarios>,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @ResponseBody
    @GetMapping(value = "/calendario",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaCalendarios>> getCalendarByOfficeAndYear(@RequestParam("idOficina") Integer idOficina,
                                                                          @RequestParam("periodo") Integer periodo) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus= HttpStatus.OK;

        try {
            log.info("[{}] {} - Get calendar by office and year", userLogin, RequestMethod.GET);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaCalendarios> result = calendarioService.getCalendarByIdOfficeAndYear(idOficina, periodo);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_CALENDAR))
                    .body(result);
        }
        catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET  /calendario/tipoJornada
     * Devuelve una lista con los objetos de tipo CaTiposJornadas correspondientes a la oficina y el año especificados
     * @return
     *  - ResponseEntity con status 200 (OK) y body con List<CaTiposJornadas>,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @ResponseBody
    @GetMapping(value = "/calendario/tipoJornada",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaTiposJornadas>> getWorkdayTypesByIdOfficeAndYear(@RequestParam("idOficina") Integer idOficina,
                                                                                 @RequestParam("periodo") Integer periodoAplicacion) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus= HttpStatus.OK;

        try {
            log.info("[{}] {} - Get workday types by office and year", userLogin, RequestMethod.GET);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaTiposJornadas> result = calendarioService.getWorkdayTypesByIdOfficeAndYear(idOficina, periodoAplicacion);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_CALENDAR))
                    .body(result);
        }
        catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET  /calendario/datosVacaciones/{idOficina}/{periodo}
     * Devuelve una lista con los objetos de tipo CaTiposJornadas correspondientes a la oficina y el año especificados
     * @return
     *  - ResponseEntity con status 200 (OK) y body con List<CaTiposJornadas>,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @ResponseBody
    @GetMapping(value = "/calendario/datosVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CaCalendariosVacaciones> getVacationsDataByIdOfficeAndYear(@RequestParam("idOficina") Integer idOficina,
                                                                                     @RequestParam("periodo") Integer periodo) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus= HttpStatus.OK;

        try {
            log.info("[{}] {} - Get expiration date and vacation days by office and year", userLogin, RequestMethod.GET);

            /* Check current user */
            validateUserLogin(userLogin);

            CaCalendariosVacaciones result = calendarioService.getVacationDataByIdOfficeAndYear(idOficina, periodo);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_CALENDAR))
                    .body(result);
        }
        catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT  /calendario/tipoJornada
     * Actualiza los tipos de jornada existentes con los correspondientes a la lista de entrada
     * @return
     *  - ResponseEntity con status 201 (CREATED) y body con List<CaTiposJornadas>,
     * 	- ResponseEntity con status 400 (BAD REQUEST) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (INTERNAL SEVER ERROR) si no se pudo devolver la lista
     */
    @ResponseBody
    @PutMapping(value = "/calendario/tipoJornada",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaTiposJornadas>> updateWorkdayTypes(@RequestBody List<CaTiposJornadas> tiposJornadasList) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus= HttpStatus.OK;

        try {
            log.info("[{}] {} - Updating workday types hours", userLogin, RequestMethod.PUT);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaTiposJornadas> result = new ArrayList<>();

            for(CaTiposJornadas tipoJornada : tiposJornadasList){
                result.add(calendarioService.saveOrUpdateWorkdayType(tipoJornada));
            }

            return ResponseEntity.created(new URI(URI_BASE + result.size()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME_TIPOS_JORNADAS,
                            String.valueOf(result.size())))
                    .body(result);
        }
        catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT  /calendario/datosVacaciones
     * Actualiza la fecha de caducidad y los dias de vacaciones para la oficina y el año pasados todos en el
     * objeto de entrada
     * @return
     *  - ResponseEntity con status 201 (CREATED) y body con CaCalendariosVacaciones,
     * 	- ResponseEntity con status 400 (BAD REQUEST) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (INTERNAL SEVER ERROR) si no se pudo devolver el objeto
     */
    @ResponseBody
    @PutMapping(value = "/calendario/datosVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CaCalendariosVacaciones> updateVacationData(@RequestBody CaCalendariosVacaciones datosVacacaiones){
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus= HttpStatus.OK;

        try {
            log.info("[{}] {} - Updating vacation days and expiration date types hours", userLogin, RequestMethod.PUT);

            /* Check current user */
            validateUserLogin(userLogin);

            CaCalendariosVacaciones result = calendarioService.saveOrUpdateVacationData(datosVacacaiones);

            return ResponseEntity.created(new URI(URI_BASE + result))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME_TIPOS_JORNADAS,
                            String.valueOf(result)))
                    .body(result);
        }
        catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * Valida que el usuario que llame al método sea valido
     * @param userLoggedIn String con el nombre del usuario
     * @throws IntranetException UNAUTHORIZED
     */
    public void validateUserLogin(String userLoggedIn) throws IntranetException{
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }

}
