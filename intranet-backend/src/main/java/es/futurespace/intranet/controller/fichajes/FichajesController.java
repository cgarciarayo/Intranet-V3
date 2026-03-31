package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.FichajeOnlineService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.util.Pair;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class FichajesController {

    private final FichajeOnlineService fichajeOnlineService;

    public FichajesController(FichajeOnlineService fichajeOnlineService) {
        this.fichajeOnlineService = fichajeOnlineService;
    }

    /**
     * PUT  /fichajeOnline/fichaje{tipoFichaje} crea un nuevo registro del tipo Fichaje Online. El usuario que hace el fichaje
     * se obtiene con el SecurityUtils.getCurrentUserLogin() de Java, no hace falta obtener el usuario por parámetro.
     *
     * @param tipoFichaje Indica si el fichaje es de conexión, pausa o desconexión. En Constants.java están definidos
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

        try {
            log.info(LogConstants.LOG_ACFICHAJES_TYPE, userLoggedIn, RequestMethod.PUT, tipoFichaje);
            AcFichajes fichaje = fichajeOnlineService.setNewFichajeOnline(SecurityUtils.getCurrentUser().getUid(), tipoFichaje);
            return new ResponseEntity<>(fichaje, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET  /fichajesOnline/estadoConexion: Comprueba la conexión actual del empleado
     *
     * @return ResponseEntity with status 200 (OK)
     * ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERESTADOCONEXION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajes> checkConnectionState() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        AcFichajes ultimoFichaje = fichajeOnlineService.getLastConnexion(SecurityUtils.getCurrentUser().getUid(), 0);
        /*if (ultimoFichaje == null) {
            ultimoFichaje = new AcFichajes();
        }*/

        log.info("UltimoFichaje: {}", ultimoFichaje);
        return new ResponseEntity<>(ultimoFichaje, HttpStatus.OK);
    }

    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERTIEMPOCONEXION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Long> getConnectionTimestamp() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Long tiempoTotal = fichajeOnlineService.getConnectionTimestamp(SecurityUtils.getCurrentUser().getUid());

            // Conversión a horas, minutos y segundos
            /*long hours = (tiempoTotal / (1000 * 60 * 60)) % 24;
            long minutes = (tiempoTotal / (1000 * 60)) % 60;
            long seconds = (tiempoTotal / 1000) % 60;

            log.info("Tiempo total de conexión para el usuario {}: {}h {}m {}s ({} ms)",
                    userLoggedIn, hours, minutes, seconds, tiempoTotal);*/

            return ResponseEntity.ok(tiempoTotal);
        } catch (IntranetException e) {
            log.error("Error al obtener el tiempo de conexión para el usuario {}: {}", userLoggedIn, e.getMessage(), e);
            throw e;
        }
    }


    /**
     * GET  /fichajesOnline/ultimoFichajePorTipo: obtiene la fecha y hora del último registro de fichaje del empleado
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
    public ResponseEntity<AcFichajes> lastSignInByType(@RequestParam Integer connectionType) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idCiaEmpleado = SecurityUtils.getCurrentUser().getUid();

        try {
            AcFichajes ultimoFichaje =
                    fichajeOnlineService.getLastConnectionByType(idCiaEmpleado, connectionType);

            if (ultimoFichaje == null) {
                return ResponseEntity.noContent().build(); // 204
            }
            return ResponseEntity.ok(ultimoFichaje);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /* FUNCIONES CONSULTA DE FICHAJES */
    /**
     * GET /fichajes/ids/
     * PARAMS: Lista con los idCiaEmpleado de los empleados de los que coger fichajes, la cual se pasa por la url, fechas de inicio y fin de los fichajes
     * RETURNS: Método que devuelve un mapa cuya clave es el id del empleado, y cuyo valor es la lista de fichajes
     *
     * @param listaIds    String con los ids de empleados de los que queremos saber el fichaje, separados por comas.
     * @param fechaInicio Fecha de inicio para la búsqueda
     * @param fechaFin    Fecha de fin para la búsqueda
     * @return Response con un error o con el mapa de los fichajes por empleado
     */
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERIDSEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Pair<Pair<Integer, String>, List<AcFichajes>>>> getAllFichajesByIdCia(@RequestParam(required = false) List<Integer> listaIds,
                                                                                                     @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_CONSULTA_FICHAJE_EMPLEADOS, userLogged, RequestMethod.GET, listaIds);
            return new ResponseEntity<>(fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicio, fechaFin,
                    listaIds, userLogged), HttpStatus.OK);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /fichajesErroneos/
     * PARAMS:fechas de inicio y fin de los fichajes
     * RETURNS: Método que devuelve una lista cuyo valor es la lista de fichajes
     *
     * @param fechaInicio Fecha de inicio para la búsqueda
     * @param fechaFin    Fecha de fin para la búsqueda
     * @return Response con un error o con la lista de los fichajes por usuario
     */
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERERRONEOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AcFichajesErroneos>> getAllFichajesErroneos(@RequestParam java.sql.Date fechaInicio,
                                                                           @RequestParam java.sql.Date fechaFin) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_CONSULTA_FICHAJE_ERRONEO, userLogged, RequestMethod.GET);
            return new ResponseEntity<>(fichajeOnlineService.getAllFichajesErroneosByFechas(fechaInicio, fechaFin,
                    userLogged), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * POST /fichajes/exportarInforme/
     * Método que devuelve el ModelAndView del Excel de los fichajes por empleados
     *
     * @param listaIds    lista con los ids de los empleados que se desean exportar, estará vacía si se desean exportar todos los empleados
     * @param fechaInicio Fecha de inicio para la búsqueda
     * @param fechaFin    Fecha de fin para la búsqueda
     * @param response    Él response entity
     * @return The modelAndView of the Excel
     */
    @PostMapping(value = ApiConstants.FICHAJESCONTROLLER_EXPORTAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaExcel(@RequestBody(required = false) List<Integer> listaIds,
                                         @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin,
                                         HttpServletResponse response) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            List<Pair<Pair<Integer, String>, List<AcFichajes>>> fichajesPorEmpleado = fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicio, fechaFin, listaIds, userLogged);
            log.info(LogConstants.LOG_EXCEL_FICHAJE_EMPLEADOS, userLogged,RequestMethod.POST,
                    fichajesPorEmpleado.stream().map(f -> f.getFirst().getFirst()).toList());
            return fichajeOnlineService.getConsultaExcel(fichajesPorEmpleado, fechaInicio, fechaFin, response);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /********************FUNCIONES CONSULTAS DE HORAS TOTALES********************************/
    /**
     * GET /fichajes/horasTotales/
     *
     * @param listaIds    Lista de los ids de empleados de los que queremos saber sus horas totales
     * @param fechaInicio Fecha de inicio en formato de numero de milisegundos
     * @param fechaFin    Fecha de fin en formato de milisegundos
     * @param desglose    Boolean que determina si se envía la información por días o no
     * @return Response con un error o con la lista de los fichajes por empleado
     */
    @GetMapping(value = ApiConstants.FICHAJESCONTROLLER_OBTENERHORASTOTALES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AcFichajesHorasTotalesDTO>> getAllHorasTotalesByIdCia(@RequestParam(required = false) List<Integer> listaIds,
                                                                                     @RequestParam java.sql.Date fechaInicio, @RequestParam java.sql.Date fechaFin,
                                                                                     @RequestParam Boolean desglose) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_CONSULTA_FICHAJE_EMPLEADOS, userLogged, RequestMethod.GET,listaIds);
            return new ResponseEntity<>(fichajeOnlineService.getAllHorasTotalesByFechasAndId(fechaInicio, fechaFin,
                    listaIds, desglose, SecurityUtils.getCurrentUserLogin()), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve el ModelAndView del Excel de los fichajes por empleados
     *
     * @param listaIds    listado de ids Empleado de los que se quiere hacer la consulta
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin    fecha de fin de la consulta
     * @param response    Él response entity
     * @return The modelAndView of the Excel
     */
    @PostMapping(value = ApiConstants.FICHAJESCONTROLLER_EXPORTARHORASTOTALES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaHorasTotalesExcel(@RequestParam(required = false) List<Integer> listaIds,
                                                     @RequestParam java.sql.Date fechaInicio,
                                                     @RequestParam java.sql.Date fechaFin,
                                                     @RequestParam Boolean desglose,
                                                     HttpServletResponse response) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        return fichajeOnlineService.getHorasTotalesExcel(listaIds, fechaInicio, fechaFin, desglose, response, userLogged);
    }

    @PostMapping(value = "/fichajes/horasTotales/exportarInformeMesCompleto/")
    public ModelAndView getInformeHorasMesCompleto(@RequestParam java.sql.Date fechaInicio,
                                                   @RequestParam(defaultValue = "TODOS") String ambito,
                                                   HttpServletResponse response) throws IntranetException{

        String userLogged = SecurityUtils.getCurrentUserLogin();
        return fichajeOnlineService.getHorasMesCompleto(fechaInicio, ambito, response, userLogged);
    }


    @GetMapping(value = "/fichajes/fichajesSemana/",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Object[]>> getEntradasSalidasSemana(
            @RequestParam("idCiaEmpleado") Integer idCiaEmpleado,
            @RequestParam("fechaInicio") java.sql.Date fechaInicio,
            @RequestParam("fechaFin") java.sql.Date fechaFin) throws IntranetException {

        List<Object[]> fichajes =
                fichajeOnlineService.getEntradasSalidasSemana(fechaInicio, fechaFin, idCiaEmpleado);

        return ResponseEntity.ok(fichajes);
    }


    @GetMapping(value = "/fichajes/horasTotalesSemana/",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Object[]>> getHorasTotalesSemana(
            @RequestParam("idCiaEmpleado") Integer idCiaEmpleado,
            @RequestParam("fechaInicio") java.sql.Date fechaInicio,
            @RequestParam("fechaFin") java.sql.Date fechaFin) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        log.info("CONSULTA HORAS TOTALES SEMANA - user: {}, idCiaEmpleado: {}, fechaInicio: {}, fechaFin: {}",
                userLogged, idCiaEmpleado, fechaInicio, fechaFin);

        List<Object[]> horasTotales =
                fichajeOnlineService.getHorasTotalesSemana(fechaInicio, fechaFin, idCiaEmpleado);

        return ResponseEntity.ok(horasTotales);
    }

    @PostMapping(value = "/fichajes/misFichajes/guardarSemana/",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> guardarSemanaMisFichajes(
            @RequestBody List<AcFichajesDTO> diasSemana) throws IntranetException {

        Integer idCiaEmpleado = SecurityUtils.getCurrentUser().getUid();
        String userLogged = SecurityUtils.getCurrentUserLogin();

        log.info("MIS_FICHAJES - guardarSemana - user {}, idCiaEmpleado {}, dias {}",
                userLogged, idCiaEmpleado, diasSemana.size());

        for (AcFichajesDTO d : diasSemana) {
            log.info("MIS_FICHAJES - entrada={} salida={} descansoManual={} obs={}",
                    d.getHoraEntrada(), d.getHoraSalida(), d.getDescansoManual(), d.getObservaciones());
        }

        fichajeOnlineService.guardarFichajesSemanaMisFichajes(idCiaEmpleado, diasSemana);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/fichajes/descansosManualesSemana/")
    public ResponseEntity<List<Object[]>> getDescansosManualesSemana(
            @RequestParam Integer idCiaEmpleado,
            @RequestParam java.sql.Date fechaInicio,
            @RequestParam java.sql.Date fechaFin
    ) throws IntranetException {

        return ResponseEntity.ok(
                fichajeOnlineService.getDescansosManualesSemana(fechaInicio, fechaFin, idCiaEmpleado)
        );
    }

}
