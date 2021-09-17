package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.fichajes.FichajeOnlineService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosServiceImpl;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;


@Controller
@RequestMapping("/api")
public class FichajesController {

    private static final Logger log = FsLogManager.getLogger(FichajesController.class);
    private static final String RESPONSE = "[{}] Response";

    private final FichajeOnlineService fichajeOnlineService;


    @Autowired
    public FichajesController (FichajeOnlineService fichajeOnlineService){
        this.fichajeOnlineService = fichajeOnlineService;

    }

    /**
     * PUT  /fichajesOnline/{tipoFichaje}  crea un nuevo registro del tipo Fichaje Online. El usuario que hace el fichaje
     *  se obtiene con el SecurityUtils.getCurrentUserLogin() de Java, no hace falta obtener el usuario por parámetro.
     *
     * @param tipoFichaje indica si el fichaje es de conexión, pausa o desconexión. En Constants.java estan definidos
     *                    los 3 valores posibles (son strings): CONNECT_CHECK_OUT, PAUSE_CHECK_OUT y
     *                    DISCONNECT_CHECK_OUT.
     * @return ResponseEntity with status 200 (Ok) si el proceso se completa correctamente,
     *         ResponseEntity with status 400 (Bad Request) si hay un error en el ServiceImpl, como por ejemplo que se
     *                                                      intente poner un usuario en estado conectado cuando ya lo está
     *         ResponseEntity with status 500 (Internal Server Error)  si ocurre un error inesperado
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */

    @PutMapping(value = "/fichajeOnline/fichaje{tipoFichaje}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajes> newAcFichajesRegister (@PathVariable String tipoFichaje)throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] - new AcFichajes register of type: {}", userLoggedIn,tipoFichaje);

        HttpStatus httpStatus = HttpStatus.OK;

        try{

            EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
            if(empleadoLogueado == null || empleadoLogueado.getIdCiaEmpleado()== null ){
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            return new ResponseEntity<>(fichajeOnlineService.setNewFichajeOnline(empleadoLogueado, tipoFichaje),httpStatus);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, httpStatus);
        }
    }

    /**
     * GET  /fichajesOnline/estadoConexion :Comprueba la conexion actual del empleado
     * @return ResponseEntity with status 200 (OK)
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */


    @GetMapping(value = "/fichajesOnline/estadoConexion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajes> checkConnectionState () throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] - query last check out", userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;

        AcFichajes ultimoFichaje;

        int idProcedencia = 0;

        try {
            EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
            if(empleadoLogueado == null || empleadoLogueado.getIdCiaEmpleado()== null ){
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            ultimoFichaje = fichajeOnlineService.getLastConnexion(empleadoLogueado, idProcedencia);
            return new ResponseEntity<>(ultimoFichaje,httpStatus);
        }catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, httpStatus);
        }

    }

    /**
     * GET  /fichajesOnline/horaActualBBDD: obtiene el current_timestap de BBDD como un string
     * @return ResponseEntity with status 200 (OK)
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */
    @GetMapping(value = "/fichajesOnline/horaActualBBDD",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Date> getDatabaseCurrentTimestamp () throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] - check database current timestamp", userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            Date currentTimestamp = fichajeOnlineService.getDatabaseCurrentTimestamp();
            return new ResponseEntity<>(currentTimestamp,httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, httpStatus);
        }
    }

    /**
     * GET  /fichajesOnline/ultimoFichajePorTipo : obtiene la fecha y hora del último registro de fichaje del empleado
     * de un determinado tipo
     * @param connectionType id del tipo de fichaje
     * @return ResponseEntity with status 200 (Correcto)
     *         ResponseEntity with status 400 (Bad Request) si no se encuentra ningún registro
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */

    @GetMapping(value = "/fichajesOnline/ultimoFichajePorTipo",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Date> lastSignInByType(@RequestParam Integer connectionType) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] - Check last pause", userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;

        Date lastFichaje;

        try {
            EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
            if(empleadoLogueado == null || empleadoLogueado.getIdCiaEmpleado()== null ){
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            lastFichaje = fichajeOnlineService.getLastConnectionDateByType(empleadoLogueado, 0, connectionType);

            return new ResponseEntity<>(lastFichaje, httpStatus);
        }catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, httpStatus);
        }
    }

    /**
     * GET  /fichajesOnline/tiemposPausa :Metodo que obtiene las horas de las pausas de la jornada como Strings
     * @return ResponseEntity with status 200 (Correcto)
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     */

    @GetMapping(value = "/fichajesOnline/tiemposPausa",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<Date>> tiemposPausa () throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] - Check last pause", userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;

        log.info("[{}] - Consulta los tiempos de pausa del empleado en la jornada", RequestMethod.GET);

        List<Date> tiemposPausa;

        try {
            EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
            if(empleadoLogueado == null || empleadoLogueado.getIdCiaEmpleado()== null ){
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            tiemposPausa = fichajeOnlineService.getTimesPause(SecurityUtils.getCurrentUserUidCia());
            return new ResponseEntity<>(tiemposPausa,httpStatus);

        }catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, httpStatus);
        }

    }

    /***** FUNCIONES CONSULTA DE FICHAJES *****/

    /**
     * GET /fichajes/ids/
     * PARAMS: Lista con los idCiaEmpleado de los empleados de los que coger fichajes, la cual se pasa por la url, fechas de inicio y fin de los fichajes
     * RETURNS: Método que devuelve un mapa cuya clave es el id del empleado, y cuyo valor es la lista de fichajes
     * @param listaIds String con los ids de empleados de los que queremos saber el fichaje, separados por comas.
     * @param fechaInicio Fecha de inicio en formato de numero de milisegundos
     * @param fechaFin Fecha de fin en formato de milisegundos
     * @return Response con un error o con el mapa de los fichajes por empleado
     */
    @GetMapping(value = "/fichajes/ids/",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, List<AcFichajes>>> getAllFichajesByIdCia(@RequestParam(required = false) List<Integer> listaIds,
                                                                                @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin){
        try {
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            String userLogged = SecurityUtils.getCurrentUserLogin();
            if (idCiaUserLogged == null) {
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }

            log.info("[{}] {} Consulta de los fichajes de empleado {}", userLogged, RequestMethod.GET, listaIds);
            return new ResponseEntity<>(fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicio,fechaFin, listaIds, userLogged), HttpStatus.OK);
        }catch(IntranetException ie){
            return handleException(ie);
        }
    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de los fichajes por empleados
     * @param fichajesPorEmpleado el mapa que exportar a excel
     * @param response El response entity
     * @return The modelAndView of the Excel
     */
    @PostMapping(value = "/fichajes/exportarInforme",
    produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaExcel(@RequestBody Map<Integer, List<AcFichajes>> fichajesPorEmpleado, HttpServletResponse response){
        log.info("[{}] Creando Excelcon los fichajes de los empleados {}", SecurityUtils.getCurrentUserLogin(), fichajesPorEmpleado.keySet());
        return fichajeOnlineService.getConsultaExcel(fichajesPorEmpleado, response);
    }

    /********************FUNCIONES CONSULTAS DE HORAS TOTALES********************************/
    /**
     * GET /fichajes/ids
     * PARAMS: Lista con los idCiaEmpleado de los empleados que va a cosultar las horas totales,fecha de inicio y fecha de fin del intervalo
     * RETURNS: Método que devuelve un mapa cuya clave es el id del empleado, y cuyo valor es la lista de horas totales
     * @param listaIds Lista de los ids de empleados de los que queremos saber sus horas totales
     * @param fechaInicio Fecha de inicio en formato de numero de milisegundos
     * @param fechaFin Fecha de fin en formato de milisegundos
     * @return Response con un error o con el mapa de los fichajes por empleado
     */
    @GetMapping(value = "/fichajes/horasTotales",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, AcFichajesHorasTotalesDTO>> getAllHorasTotalesByIdCia(@RequestParam(required = false) List<Integer> listaIds,
                                                                                             @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin){
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUserLogged == null) {
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            log.info("[{}] {} Consulta de los fichajes de empleado", userLogged, RequestMethod.GET);
            return new ResponseEntity(fichajeOnlineService.getTodasHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin()), HttpStatus.OK);

            //return new ResponseEntity(fichajeOnlineService.getAllHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin(), desglose), HttpStatus.OK);

        }catch(IntranetException ie){
            return handleException(ie);
        }
    }

    @GetMapping(value = "/fichajes/horasTotales/tiempoTotal",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, Integer>> getHorasTotalesByIdCia(@RequestParam(required = false) List<Integer> listaIds,
                                                                                    @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin){
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUserLogged == null) {
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            log.info("[{}] {} Consulta de los fichajes de empleado", userLogged, RequestMethod.GET);
            return new ResponseEntity(fichajeOnlineService.getHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin()), HttpStatus.OK);
            //return new ResponseEntity(fichajeOnlineService.getTodasHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin(), desglose), HttpStatus.OK);

            //return new ResponseEntity(fichajeOnlineService.getAllHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin(), desglose), HttpStatus.OK);

        }catch(IntranetException ie){
            return handleException(ie);
        }
    }

    @GetMapping(value = "/fichajes/horasTotales/tiempoMes",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, List<AcFichajes>>> getHorasMesByIdCia(@RequestParam(required = false) List<Integer> listaIds,
                                                                                    @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin){
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUserLogged == null) {
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            log.info("[{}] {} Consulta de los fichajes de empleado", userLogged, RequestMethod.GET);

            return new ResponseEntity(fichajeOnlineService.getHorasMesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin()), HttpStatus.OK);
            //return new ResponseEntity(fichajeOnlineService.getTodasHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin(), desglose), HttpStatus.OK);

            //return new ResponseEntity(fichajeOnlineService.getAllHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin(), desglose), HttpStatus.OK);

        }catch(IntranetException ie){
            return handleException(ie);
        }
    }

    @GetMapping(value = "/fichajes/horasTotales/tiempoDia",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, List<AcFichajes>>> getHorasDiaByIdCia(@RequestParam(required = false) List<Integer> listaIds,
                                                                                    @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin){
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUserLogged == null) {
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            log.info("[{}] {} Consulta de los fichajes de empleado", userLogged, RequestMethod.GET);

            return new ResponseEntity(fichajeOnlineService.getHorasDiaByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin()), HttpStatus.OK);
            //return new ResponseEntity(fichajeOnlineService.getTodasHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin(), desglose), HttpStatus.OK);

            //return new ResponseEntity(fichajeOnlineService.getAllHorasTotalesByFechasAndId(fechaInicio, fechaFin, listaIds, SecurityUtils.getCurrentUserLogin(), desglose), HttpStatus.OK);

        }catch(IntranetException ie){
            return handleException(ie);
        }
    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de los fichajes por empleados
     * @param fichajesPorEmpleado el mapa que exportar a excel
     * @param response El response entity
     * @return The modelAndView of the Excel
     */
    @PostMapping(value = "/fichajes/horasTotales/exportarInforme",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaHorasTotalesExcel(@RequestBody Map<Integer, List<AcFichajes>> fichajesPorEmpleado, HttpServletResponse response){
        log.info("[{}] Creando Excelcon los fichajes de los empleados {}", SecurityUtils.getCurrentUserLogin(), fichajesPorEmpleado.keySet());
        return fichajeOnlineService.getConsultaExcel(fichajesPorEmpleado, response);
    }


    private ResponseEntity handleException(IntranetException intranetException){
        HttpStatus httpStatus;
        if(intranetException.getErrorKey().equals(ErroresEnum.REPEATED_EMPLOYEES_IDS.getCode()) ||
                intranetException.getErrorKey().equals(ErroresEnum.INIT_DATE_AFTER_ACTUAL.getCode()) ||
            intranetException.getErrorKey().equals(ErroresEnum.INIT_DATE_AFTER_FINAL.getCode())) {
            httpStatus = HttpStatus.BAD_REQUEST;
            // We catch the exception
        }
        else {
            httpStatus = HttpStatus.UNAUTHORIZED;
        }
        return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(intranetException.getEntityName(), intranetException.getErrorKey(),
                intranetException.getDefaultMessage())).body(null);
    }

}
