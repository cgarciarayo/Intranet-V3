package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.FichajeOnlineService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@Controller
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class FichajesController {

    private final FichajeOnlineService fichajeOnlineService;

    @Autowired
    public FichajesController(FichajeOnlineService fichajeOnlineService) {
        this.fichajeOnlineService = fichajeOnlineService;
    }

    /**
     * PUT  /fichajeOnline/fichaje{tipoFichaje} crea un nuevo registro del tipo Fichaje Online. El usuario que hace el fichaje
     * se obtiene con el SecurityUtils.getCurrentUserLogin() de Java, no hace falta obtener el usuario por parámetro.
     *
     * @param tipoFichaje indica si el fichaje es de conexión, pausa o desconexión. En Constants.java estan definidos
     *                    los 3 valores posibles (son strings): CONNECT_CHECK_OUT, PAUSE_CHECK_OUT y
     *                    DISCONNECT_CHECK_OUT.
     * @return ResponseEntity with status 200 (Ok) si el proceso se completa correctamente,
     * ResponseEntity with status 400 (Bad Request) si hay un error en el ServiceImpl, como por ejemplo que se
     * intente poner un usuario en estado conectado cuando ya lo está
     * ResponseEntity with status 500 (Internal Server Error)  si ocurre un error inesperado
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */

    @PutMapping(value = ApiConstants.FICHAJESCONTROLLER_CREARFICHAJEONLINE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajes> newAcFichajesRegister(@PathVariable String tipoFichaje) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACFICHAJES_TYPE, userLoggedIn, tipoFichaje);
            EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
            return new ResponseEntity<>(fichajeOnlineService.setNewFichajeOnline(empleadoLogueado, tipoFichaje), HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(AcFichajes.class, tipoFichaje);
        } finally {
            log.info(LogConstants.LOG_RESPONSE, HttpStatus.OK);
        }
    }

    /**
     * GET  /fichajesOnline/estadoConexion: Comprueba la conexion actual del empleado
     *
     * @return ResponseEntity with status 200 (OK)
     * ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERESTADOCONEXION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajes> checkConnectionState() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        log.info(LogConstants.LOG_QUERY_LAST_CHECK, userLoggedIn);
        EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
        int idProcedencia = 0; //TODO: POR QUE ESTO ESTÁ HARDCODEADO
        AcFichajes ultimoFichaje = fichajeOnlineService.getLastConnexion(empleadoLogueado, idProcedencia);
        return new ResponseEntity<>(ultimoFichaje, HttpStatus.OK);
    }

    /**
     * GET  /fichajesOnline/horaActualBBDD: obtiene el current_timestap de BBDD como un string
     *
     * @return ResponseEntity with status 200 (OK)
     * ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERHORAACTUAL_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Date> getDatabaseCurrentTimestamp() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CHECK_DATABASE_TS, userLoggedIn);
            Date currentTimestamp = fichajeOnlineService.getDatabaseCurrentTimestamp();
            return new ResponseEntity<>(currentTimestamp, HttpStatus.OK);
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(Date.class);
        } finally {
            log.info(LogConstants.LOG_RESPONSE, HttpStatus.OK);
        }
    }

    /**
     * GET  /fichajesOnline/ultimoFichajePorTipo : obtiene la fecha y hora del último registro de fichaje del empleado
     * de un determinado tipo
     *
     * @param connectionType id del tipo de fichaje
     * @return ResponseEntity with status 200 (Correcto)
     * ResponseEntity with status 400 (Bad Request) si no se encuentra ningún registro
     * ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERULTIMOFICHAJETIPO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Date> lastSignInByType(@RequestParam Integer connectionType) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CHECK_LAST_PAUSE, userLoggedIn);
            EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
            Date lastFichaje = fichajeOnlineService.getLastConnectionDateByType(empleadoLogueado, 0, connectionType);
            return new ResponseEntity<>(lastFichaje, HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(LogConstants.LOG_RESPONSE, HttpStatus.OK);
        }
    }

    /**
     * GET  /fichajesOnline/tiemposPausa: Método que obtiene las horas de las pausas de la jornada como Strings
     *
     * @return ResponseEntity with status 200 (Correcto)
     * ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     */

    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERTIEMPOSPAUSA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<Date>> tiemposPausa() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CHECK_PAUSA_EMPLEADOS_JORNADA, RequestMethod.GET);
            List<Date> tiemposPausa = fichajeOnlineService.getTimesPause(SecurityUtils.getCurrentUserUidCia());
            return new ResponseEntity<>(tiemposPausa, HttpStatus.OK);
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(Date.class);
        } finally {
            log.info(LogConstants.LOG_RESPONSE, HttpStatus.OK);
        }
    }

    /***** FUNCIONES CONSULTA DE FICHAJES *****/

    /**
     * GET /fichajes/ids/
     * PARAMS: Lista con los idCiaEmpleado de los empleados de los que coger fichajes, la cual se pasa por la url, fechas de inicio y fin de los fichajes
     * RETURNS: Método que devuelve un mapa cuya clave es el id del empleado, y cuyo valor es la lista de fichajes
     *
     * @param listaIds    String con los ids de empleados de los que queremos saber el fichaje, separados por comas.
     * @param fechaInicio Fecha de inicio para la busqueda
     * @param fechaFin    Fecha de fin para la busqueda
     * @return Response con un error o con el mapa de los fichajes por empleado
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERIDSEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Pair<Pair<Integer, String>, List<AcFichajes>>>> getAllFichajesByIdCia(@RequestParam(required = false) List<Integer> listaIds,
                                                                                                     @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_CONSULTA_FICHAJE_EMPLEADOS, userLogged, RequestMethod.GET, listaIds);
            return new ResponseEntity<>(fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicio, fechaFin,
                    listaIds, userLogged), HttpStatus.OK);

        } catch (IntranetException e) {
            log.info(e);
            throw e;
        }
    }

    /**
     * GET /fichajesErroneos/
     * PARAMS:fechas de inicio y fin de los fichajes
     * RETURNS: Método que devuelve una lista cuyo valor es la lista de fichajes
     *
     * @param fechaInicio Fecha de inicio para la busqueda
     * @param fechaFin    Fecha de fin para la busqueda
     * @return Response con un error o con la lista de los fichajes por usuario
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERERRONEOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AcFichajesErroneos>> getAllFichajesErroneos(@RequestParam java.sql.Date fechaInicio,
                                                                           @RequestParam java.sql.Date fechaFin) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_CONSULTA_FICHAJE_ERRONEO, userLogged, RequestMethod.GET);
            return new ResponseEntity<>(fichajeOnlineService.getAllFichajesErroneosByFechas(fechaInicio, fechaFin,
                    userLogged), HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        }
    }

    /**
     * POST /fichajes/exportarInforme/
     * Metodo que devuelve el ModelAndView del Excel de los fichajes por empleados
     *
     * @param listaIds    lista con los ids de los empleados que se desean exportar, estará vacía si se desean exportar todos los empleados
     * @param fechaInicio Fecha de inicio para la busqueda
     * @param fechaFin    Fecha de fin para la busqueda
     * @param response    El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @PostMapping(value = ApiConstants.FICHAJESCONTROLLER_EXPORTAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaExcel(@RequestBody(required = false) List<Integer> listaIds,
                                         @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin,
                                         HttpServletResponse response) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            List<Pair<Pair<Integer, String>, List<AcFichajes>>> fichajesPorEmpleado = fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicio, fechaFin, listaIds, userLogged);
            log.info(LogConstants.LOG_EXCEL_FICHAJE_EMPLEADOS, SecurityUtils.getCurrentUserLogin(),
                    fichajesPorEmpleado.stream().map(f -> f.getFirst().getFirst()).collect(Collectors.toList()));
            return fichajeOnlineService.getConsultaExcel(fichajesPorEmpleado, fechaInicio, fechaFin, response);

        } catch (IntranetException e) {
            log.info(e);
            throw e;
        }
    }

    /********************FUNCIONES CONSULTAS DE HORAS TOTALES********************************/
    /**
     * GET /fichajes/ids
     *
     * @param listaIds    Lista de los ids de empleados de los que queremos saber sus horas totales
     * @param fechaInicio Fecha de inicio en formato de numero de milisegundos
     * @param fechaFin    Fecha de fin en formato de milisegundos
     * @param desglose    Boolean que determina si se envía la información por días o no
     * @return Response con un error o con la lista de los fichajes por empleado
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AcFichajesHorasTotalesDTO>> getAllHorasTotalesByIdCia(@RequestParam(required = false) List<Integer> listaIds,
                                                                                     @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin,
                                                                                     @RequestParam Boolean desglose) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);

        try {
            log.info(LogConstants.LOG_CONSULTA_FICHAJE_EMPLEADOS, userLogged, RequestMethod.GET);
            return new ResponseEntity<>(fichajeOnlineService.getAllHorasTotalesByFechasAndId(fechaInicio, fechaFin,
                    listaIds, desglose, SecurityUtils.getCurrentUserLogin()), HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        }
    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de los fichajes por empleados
     *
     * @param listaIds    listado de ids Empleado de los que se quiere hacer la consulta
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin    fecha de fin de la consulta
     * @param response    El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @PostMapping(value = ApiConstants.FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaHorasTotalesExcel(@RequestParam(required = false) List<Integer> listaIds,
                                                     @RequestParam java.sql.Date fechaInicio,
                                                     @RequestParam java.sql.Date fechaFin,
                                                     @RequestParam Boolean desglose,
                                                     HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        return fichajeOnlineService.getHorasTotalesExcel(listaIds, fechaInicio, fechaFin, desglose, response, userLogged);
    }
}
