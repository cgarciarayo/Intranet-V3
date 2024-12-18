package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.calendario.TiposJornadaDatosVacacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.CalendarioConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.mail.MessagingException;
import java.sql.Date;
import java.util.List;

/**
 * Rest Controller for Calendar
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
@Log4j2
public class CalendarioController {

    private final CalendarioService calendarioService;

    public CalendarioController(CalendarioService calendarioService) {
        this.calendarioService = calendarioService;
    }

    /**
     * GET /calendario
     * Devuelve una lista con los objetos de tipo CaCalendario correspondientes a la oficina y el año especificados
     *
     * @return - ResponseEntity con status 200 (OK) y body con List<CaCalendarios>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaCalendarios>> getCalendarByOfficeAndYear(@RequestParam Integer idOficina,
                                                                          @RequestParam Integer periodo) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_GET_CALENDARBYOFFICEANDYEAR, userLogin, RequestMethod.GET);

            List<CaCalendarios> result = calendarioService.getCalendarByIdOfficeAndYear(idOficina, periodo);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(CalendarioConstants.ENTITY_NAME_CALENDARIO))
                    .body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERLISTACALENDARIOPORTIPOJORNADA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaTiposJornadas>> getWorkdayTypesByIdOfficeAndYear(@RequestParam Integer idOficina,
                                                                                  @RequestParam("periodo") Integer periodoAplicacion) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_GET_WORKDAYBYOFFICEANDYEAR, userLogin, RequestMethod.GET);

            List<CaTiposJornadas> result = calendarioService.getWorkdayTypesByIdOfficeAndYear(idOficina, periodoAplicacion);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(CalendarioConstants.ENTITY_NAME_CALENDARIO))
                    .body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERCALENDARIODATOSVACACIONES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CaCalendariosVacaciones> getVacationsDataByIdOfficeAndYear(@RequestParam Integer idOficina,
                                                                                     @RequestParam Integer periodo) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_GET_EXPIRATIONBYOFFICEANDYEAR, userLogin, RequestMethod.GET);

            CaCalendariosVacaciones result = calendarioService.getVacationDataByIdOfficeAndYear(idOficina, periodo);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(CalendarioConstants.ENTITY_NAME_CALENDARIO))
                    .body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET  /calendario/getPeriodoAplicacion
     * Devuelve un Integer con el año más reciente correspondiente a la oficina
     *
     * @return - ResponseEntity con status 200 (OK) y body con Integer,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el integer
     */
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERPERIODOAPLICACION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> getMaxAplicacionPeriodo(@RequestParam Integer idOficina) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_GET_EXPIRATIONBYOFFICEANDYEAR, userLogin, RequestMethod.GET);
        Integer result = calendarioService.getMaxAplicacionPeriodo(idOficina);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    /**
     * PUT  /calendario/tipoJornada
     * Actualiza los tipos de jornada existentes con los correspondientes a la lista de entrada
     *
     * @return - ResponseEntity con status 201 (CREATED) y body con List<CaTiposJornadas>,
     * - ResponseEntity con status 400 (BAD REQUEST) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (INTERNAL SEVER ERROR) si no se pudo devolver la lista
     */
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_ACTUALIZARTIPOSJORNADA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaTiposJornadas>> updateWorkdayTypes(@RequestBody List<CaTiposJornadas> tiposJornadasList) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_UPDATE_WORKDAYTYPES, userLogin, RequestMethod.PUT);

            List<CaTiposJornadas> resultList = calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
            return new ResponseEntity<>(resultList, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT  /calendario/datosVacaciones
     * Actualiza la fecha de caducidad y los días de vacaciones para la oficina y el año pasados todos en el
     * objeto de entrada
     *
     * @return - ResponseEntity con status 201 (CREATED) y body con CaCalendariosVacaciones,
     * - ResponseEntity con status 400 (BAD REQUEST) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (INTERNAL SEVER ERROR) si no se pudo devolver el objeto
     */
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_ACTUALIZARDATOSVACACIONES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CaCalendariosVacaciones> updateVacationData(@RequestBody CaCalendariosVacaciones datosVacaciones) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_UPDATE_VACATIONDAYSANDEXPIRATIONS, userLogin, RequestMethod.PUT);

            CaCalendariosVacaciones result = calendarioService.saveOrUpdateVacationData(datosVacaciones);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_ACTUALIZARFORMULARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TiposJornadaDatosVacacionesDTO> updateWorkdayTypesAndVacationData(@RequestBody TiposJornadaDatosVacacionesDTO dto) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_UPDATE_VACATIONDAYSANDWORKOUTHOURS, userLogin, RequestMethod.PUT);

            /* Actualizamos los tipos de jornada */
            List<CaTiposJornadas> tiposJornadasActualizadasList = calendarioService.saveOrUpdateWorkdayTypes(dto.getTiposJornadasList());
            /* Actualizamos datos de vacaciones */
            CaCalendariosVacaciones datosVacacionesActualizados = calendarioService.saveOrUpdateVacationData(dto.getDatosVacaciones());

            /* Generamos DTO de respuesta */
            TiposJornadaDatosVacacionesDTO result = new TiposJornadaDatosVacacionesDTO();
            result.setTiposJornadasList(tiposJornadasActualizadasList);
            result.setDatosVacaciones(datosVacacionesActualizados);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT /calendario/activarCalendario
     * Devuelve un Integer con el año más reciente correspondiente a la oficina
     *
     * @return - ResponseEntity con status 200 (OK) y body con Integer,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el integer
     */
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_ACTIVARCALENDARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> activarCalendario(@RequestParam Integer idOficina,@RequestParam Integer periodoAplicacion) throws IntranetException {

        Integer result = calendarioService.activarCalendario(idOficina,periodoAplicacion);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    /**
     * PUT /calendario/desactivarCalendario
     * Devuelve un Integer con el año más reciente correspondiente a la oficina
     *
     * @return - ResponseEntity con status 200 (OK) y body con Integer,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el integer
     */
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_DESACTIVARCALENDARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> desactivarCalendario(@RequestParam Integer idOficina,@RequestParam Integer periodoAplicacion) throws IntranetException {
        Integer result = calendarioService.desactivarCalendario(idOficina,periodoAplicacion);
        return new ResponseEntity<>(result, HttpStatus.OK);

    }

    /**
     * PUT /calendario
     * Actualiza el calendario con los objetos calendarios de la lista
     *
     * @return - ResponseEntity con status 201 (CREATED),
     * - ResponseEntity con status 400 (BAD REQUEST) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (INTERNAL SEVER ERROR) si se produjo algún error
     */
    @PutMapping(value = ApiConstants.CALENDARIOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaCalendarios>> updateCalendar(@RequestBody List<CaCalendarios> calendariosList) throws IntranetException, MessagingException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_UPDATE_CALENDARDAYS,userLogin,RequestMethod.PUT);
            List<CaCalendarios> resultList = calendarioService.saveOrUpdateCalendar(calendariosList);
            return new ResponseEntity<>(resultList, HttpStatus.OK);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @DeleteMapping(value = ApiConstants.CALENDARIOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaCalendarios>> deleteCalendar(@RequestBody List<CaCalendarios> calendariosList) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_DELETE_CALENDAREVENTS, userLogin, RequestMethod.DELETE);

            List<CaCalendarios> resultList = calendarioService.deleteCalendar(calendariosList);
            return new ResponseEntity<>(resultList, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Devuelve una lista de objetos calendario de un empleado y dentro de un rango de fechas especificados
     *
     * @param fechaInicio fecha del inicio del rango de fechas
     * @param fechaFin    fecha del fin del rango de fechas
     * @return - ResponseEntity con status 200 (OK) y body con List<CaCalendarios>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERCALENDARIOEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<CaCalendarios>> getCalendarsByEmployeeAndDates(@RequestParam Date fechaInicio,
                                                                       @RequestParam Date fechaFin) throws Exception {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_GET_CALENDARBYEMPLOYEEANDDATE, userLogin, RequestMethod.GET);

            List<CaCalendarios> result = calendarioService.getCalendarsByEmployeeAndDates(0, fechaInicio, fechaFin);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Devuelve el número de días festivos entre dos fechas
     *
     * @param fechaInicio fecha del inicio del rango de fechas
     * @param fechaFin    fecha del fin del rango de fechas
     * @return - ResponseEntity con status 200 (OK) y body con Integer,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = ApiConstants.CALENDARIOCONTROLLER_OBTENERFESTIVOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Integer> findWorkingDaysBetweenDates(@RequestParam Date fechaInicio,
                                                        @RequestParam Date fechaFin) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_GET_FESTIVESBYEMPLOYEEANDDATE, userLogin, RequestMethod.GET);

            Integer result = calendarioService.findWorkingDaysBetweenDates(fechaInicio, fechaFin, 0);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @DeleteMapping("/{periodoAplicacion}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCalendariosVacacionesPorAnio(@PathVariable Integer periodoAplicacion) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_DELETE_CALENDAREVENTS, userLogin, RequestMethod.DELETE);

            calendarioService.deleteCalendariosVacacionesPorAnio(periodoAplicacion);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());

        }
    }
}
