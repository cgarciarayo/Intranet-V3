package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.calendario.TiposJornadaDatosVacacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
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
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
public class CalendarioController {

    private static final Logger log = LogManager.getLogger(CalendarioController.class);
    private static final String ENTITY_NAME_CALENDARIO = "CA_CALENDARIOS";
    private static final String ENTITY_NAME_TIPOS_JORNADAS = "CA_TIPOS_JORNADAS";
    private static final String ENTITY_NAME_CALENDARIO_VACACIONES = "CA_CALENDARIOS_VACACIONES";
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
     *
     * @return - ResponseEntity con status 200 (OK) y body con List<CaCalendarios>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @ResponseBody
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERLISTACALENDARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaCalendarios>> getCalendarByOfficeAndYear(@RequestParam("idOficina") Integer idOficina,
                                                                          @RequestParam("periodo") Integer periodo) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_GET_CALENDARBYOFFICEANDYEAR, userLogin, RequestMethod.GET);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaCalendarios> result = calendarioService.getCalendarByIdOfficeAndYear(idOficina, periodo);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_CALENDARIO))
                    .body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET  /calendario/tipoJornada
     * Devuelve una lista con los objetos de tipo CaTiposJornadas correspondientes a la oficina y el año especificados
     *
     * @return - ResponseEntity con status 200 (OK) y body con List<CaTiposJornadas>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @ResponseBody
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERLISTACALENDARIOPORTIPOJORNADA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaTiposJornadas>> getWorkdayTypesByIdOfficeAndYear(@RequestParam("idOficina") Integer idOficina,
                                                                                  @RequestParam("periodo") Integer periodoAplicacion) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_GET_WORKDAYBYOFFICEANDYEAR, userLogin, RequestMethod.GET);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaTiposJornadas> result = calendarioService.getWorkdayTypesByIdOfficeAndYear(idOficina, periodoAplicacion);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_CALENDARIO))
                    .body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET  /calendario/datosVacaciones
     * Devuelve una lista con los objetos de tipo CaTiposJornadas correspondientes a la oficina y el año especificados
     *
     * @return - ResponseEntity con status 200 (OK) y body con List<CaTiposJornadas>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @ResponseBody
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERCALENDARIODATOSVACACIONES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CaCalendariosVacaciones> getVacationsDataByIdOfficeAndYear(@RequestParam("idOficina") Integer idOficina,
                                                                                     @RequestParam("periodo") Integer periodo) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_GET_EXPIRATIONBYOFFICEANDYEAR, userLogin, RequestMethod.GET);

            /* Check current user */
            validateUserLogin(userLogin);

            CaCalendariosVacaciones result = calendarioService.getVacationDataByIdOfficeAndYear(idOficina, periodo);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_CALENDARIO))
                    .body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT  /calendario/tipoJornada
     * Actualiza los tipos de jornada existentes con los correspondientes a la lista de entrada
     *
     * @return - ResponseEntity con status 201 (CREATED) y body con List<CaTiposJornadas>,
     * - ResponseEntity con status 400 (BAD REQUEST) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (INTERNAL SEVER ERROR) si no se pudo devolver la lista
     */
    @ResponseBody
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_ACTUALIZARTIPOSJORNADA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaTiposJornadas>> updateWorkdayTypes(@RequestBody List<CaTiposJornadas> tiposJornadasList) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_UPDATE_WORKDAYTYPES, userLogin, RequestMethod.PUT);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaTiposJornadas> resultList = calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);

            return ResponseEntity.created(new URI(URI_BASE + resultList.size()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME_TIPOS_JORNADAS,
                            String.valueOf(resultList.size())))
                    .body(resultList);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT  /calendario/datosVacaciones
     * Actualiza la fecha de caducidad y los dias de vacaciones para la oficina y el año pasados todos en el
     * objeto de entrada
     *
     * @return - ResponseEntity con status 201 (CREATED) y body con CaCalendariosVacaciones,
     * - ResponseEntity con status 400 (BAD REQUEST) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (INTERNAL SEVER ERROR) si no se pudo devolver el objeto
     */
    @ResponseBody
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_ACTUALIZARDATOSVACACIONES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CaCalendariosVacaciones> updateVacationData(@RequestBody CaCalendariosVacaciones datosVacaciones) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_UPDATE_VACATIONDAYSANDEXPIRATIONS, userLogin, RequestMethod.PUT);

            /* Check current user */
            validateUserLogin(userLogin);

            CaCalendariosVacaciones result = calendarioService.saveOrUpdateVacationData(datosVacaciones);

            return ResponseEntity.created(new URI(URI_BASE + result.getIdCalendarioVacaciones()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME_CALENDARIO_VACACIONES,
                            String.valueOf(result.getIdCalendarioVacaciones())))
                    .body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }


    @ResponseBody
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_ACTUALIZARFORMULARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TiposJornadaDatosVacacionesDTO> updateWorkdayTypesAndVacationData(@RequestBody TiposJornadaDatosVacacionesDTO dto) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_UPDATE_VACATIONDAYSANDWORKOUTHOURS, userLogin, RequestMethod.PUT);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaTiposJornadas> tiposJornadasList = dto.getTiposJornadasList();
            CaCalendariosVacaciones datosVacaciones = dto.getDatosVacaciones();

            /* Actualizamos los tipos de jornada */
            List<CaTiposJornadas> tiposJornadasActualizadasList = calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);

            /* Actualizamos datos de vacaciones */
            CaCalendariosVacaciones datosVacacionesActualizados = calendarioService.saveOrUpdateVacationData(datosVacaciones);

            /* Generamos DTO de respuesta */
            TiposJornadaDatosVacacionesDTO result = new TiposJornadaDatosVacacionesDTO();
            result.setTiposJornadasList(tiposJornadasActualizadasList);
            result.setDatosVacaciones(datosVacacionesActualizados);

            return ResponseEntity.created(new URI(URI_BASE))
                    .headers(HeaderUtil.createEntityUpdateAlert(
                            ENTITY_NAME_CALENDARIO_VACACIONES + '-' + ENTITY_NAME_TIPOS_JORNADAS,
                            String.valueOf(result.hashCode())))
                    .body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT  /calendario
     * Actualiza el calendario con los objetos calendarios de la lista
     *
     * @return - ResponseEntity con status 201 (CREATED),
     * - ResponseEntity con status 400 (BAD REQUEST) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (INTERNAL SEVER ERROR) si se produjo algún error
     */
    @ResponseBody
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_ACTUALIZARCALENDARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaCalendarios>> updateCalendar(@RequestBody List<CaCalendarios> calendariosList) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_UPDATE_CALENDARDAYS, userLogin, RequestMethod.PUT);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaCalendarios> resultList = calendarioService.saveOrUpdateCalendar(calendariosList);
            return ResponseEntity.created(new URI(URI_BASE))
                    .headers(HeaderUtil.createEntityUpdateAlert(
                            ENTITY_NAME_CALENDARIO, String.valueOf(resultList.size())))
                    .body(resultList);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * DELETE  /calendario
     * Elimina los eventos del calendario contenidos en la lista
     *
     * @return - ResponseEntity con status 200 (OK),
     * - ResponseEntity con status 400 (BAD REQUEST) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (INTERNAL SEVER ERROR) si se produjo algún error
     */
    @ResponseBody
    @DeleteMapping(value = ApiConstants.CALENDARIOCONTROLLER_BORRAREVENTOSCALENDARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaCalendarios>> deleteCalendar(@RequestBody List<CaCalendarios> calendariosList) {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_DELETE_CALENDAREVENTS, userLogin, RequestMethod.DELETE);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaCalendarios> resultList = calendarioService.deleteCalendar(calendariosList);

            return ResponseEntity.created(new URI(URI_BASE))
                    .headers(HeaderUtil.createEntityUpdateAlert(
                            ENTITY_NAME_CALENDARIO, String.valueOf(resultList.size())))
                    .body(resultList);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * Devuelve una lista de objetos calendario de un empleado y dentro de un rango de fechas especificados
     *
     * @param idCiaEmpleado identificador del empleado
     * @param fechaInicio   fecha del inicio del rango de fechas
     * @param fechaFin      fecha del fin del rango de fechas
     * @return - ResponseEntity con status 200 (OK) y body con List<CaCalendarios>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERCALENDARIOEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<CaCalendarios>> getCalendarsByEmployeeAndDates(@RequestParam("idCiaEmpleado") Integer idCiaEmpleado,
                                                                       @RequestParam("fechaInicio") Date fechaInicio,
                                                                       @RequestParam("fechaFin") Date fechaFin) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_GET_CALENDARBYEMPLOYEEANDDATE, userLogin, RequestMethod.GET);

            /* Check current user */
            validateUserLogin(userLogin);

            List<CaCalendarios> result = calendarioService.getCalendarsByEmployeeAndDates(idCiaEmpleado, fechaInicio, fechaFin);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_CALENDARIO))
                    .body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * Devuelve el número de días festivos entre dos dechas
     *
     * @param fechaInicio fecha del inicio del rango de fechas
     * @param fechaFin    fecha del fin del rango de fechas
     * @return - ResponseEntity con status 200 (OK) y body con Integer,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERFESTIVOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Integer> findWorkingDaysBetweenDates(@RequestParam("fechaInicio") Date fechaInicio,
                                                        @RequestParam("fechaFin") Date fechaFin,
                                                        @RequestParam("idOficina") Integer idOficina) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info(LogConstants.LOG_GET_FESTIVESBYEMPLOYEEANDDATE, userLogin, RequestMethod.GET);

            /* Check current user */
            validateUserLogin(userLogin);

            Integer result = calendarioService.findWorkingDaysBetweenDates(fechaInicio, fechaFin, idOficina);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_CALENDARIO))
                    .body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * Valida que el usuario que llame al método sea valido
     *
     * @param userLoggedIn String con el nombre del usuario
     * @throws IntranetException UNAUTHORIZED
     */
    private void validateUserLogin(String userLoggedIn) throws IntranetException {
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }

}
