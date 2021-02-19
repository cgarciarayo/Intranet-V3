package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.config.IntranetProperties;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcTipoFichaje;
import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.fichajes.FichajeOnlineService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.http.HttpResponse;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletResponse;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;


@Controller
@RequestMapping("/api")
public class FichajesController {

    private static final Logger log = FsLogManager.getLogger(FichajesController.class);

    @Autowired
    private FichajeOnlineService fichajeOnlineService;

    /**
     * GET  /fichajesOnline :Create new registro del tipo Fichaje Online, tipo Conexion
     * @return ResponseEntity with status 200 (Created)or
     *         ResponseEntity with status 500 (Internal Server Error)  if the acceso tarjetas couldn't be created
     *
     */

    @GetMapping(value = "/fichajeOnline/fichajeConexion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> nuevoRegistroConexion ()throws IntranetException{

        log.info("[{}] - nuevoRegistroConexion", RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.OK;

        try{

            EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
            if(empleadoLogueado == null || empleadoLogueado.getIdCiaEmpleado()== null ){
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            /**
             * NOTA: RECORDAD LA TABLA AC_TIPO_PROCEDENCIA la relacion entre id y nombre es la siguiente:
             * 0 : FICHAJE ONLINE
             * 1 : MADRID
             * 2 : CUENCA
             */

            int idProcedencia = 0;
            int tipoConexion = 0;

            AcFichajes acFichajesAux = new AcFichajes();

            acFichajesAux.setIdCiaUsuario(empleadoLogueado.getIdCiaEmpleado());
            acFichajesAux.setTarjeta(empleadoLogueado.getTarjeta());
            acFichajesAux.setAcTipoFichaje(new AcTipoFichaje(tipoConexion));
            acFichajesAux.setAcTipoProcedencia(new AcTipoProcedencia(idProcedencia));


            fichajeOnlineService.createFichaje(acFichajesAux);
            return  new ResponseEntity<>(HttpStatus.OK);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response", httpStatus);
        }
    }

    /**
     * GET  /fichajesOnline :Create new registro del tipo Fichaje Online, tipo Desconexion
     * @return ResponseEntity with status 200 (Created)or
     *         ResponseEntity with status 500 (Internal Server Error)  if the acceso tarjetas couldn't be created
     *
     */

    @GetMapping(value = "/fichajeOnline/fichajeDesconexion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> nuevoRegistroDesconexion ()throws IntranetException{

        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] - nuevoRegistroDesconexion", RequestMethod.GET);

        try{

            EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
            if(empleadoLogueado == null || empleadoLogueado.getIdCiaEmpleado()== null ){
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            /**
             * NOTA: RECORDAD LA TABLA AC_TIPO_PROCEDENCIA la relacion entre id y nombre es la siguiente:
             * 0 : FICHAJE ONLINE
             * 1 : MADRID
             * 2 : CUENCA
             */


            AcFichajes acFichajesAux = new AcFichajes();

            int idProcedencia = 0;
            int tipoConexion = 1;

            acFichajesAux.setIdCiaUsuario(empleadoLogueado.getIdCiaEmpleado());
            acFichajesAux.setTarjeta(empleadoLogueado.getTarjeta());
            acFichajesAux.setAcTipoFichaje(new AcTipoFichaje(tipoConexion));
            acFichajesAux.setAcTipoProcedencia(new AcTipoProcedencia(idProcedencia));


            fichajeOnlineService.createFichaje(acFichajesAux);
            return  new ResponseEntity<>(HttpStatus.OK);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response", httpStatus);
        }
    }

    /**
     * GET  /fichajesOnline/fichajePausa :Create new registro del tipo Fichaje Online para el estado pausa
     * @return ResponseEntity with status 200 (Created)or
     *         ResponseEntity with status 500 (Internal Server Error)  if the acceso tarjetas couldn't be created
     *
     */

    @GetMapping(value = "/fichajeOnline/fichajePausa",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> nuevoRegistroPausa ()throws IntranetException{

        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] - nuevoRegistroPausa", RequestMethod.GET);

        try{

            EmEmpleados empleadoLogueado = SecurityUtils.getCurrentUser();
            if(empleadoLogueado == null || empleadoLogueado.getIdCiaEmpleado()== null ){
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            //Inicializamos la variable a cero ya que estamos en Fichaje Online

            /**
             * NOTA: RECORDAD LA TABLA AC_TIPO_PROCEDENCIA la relacion entre id y nombre es la siguiente:
             * 0 : FICHAJE ONLINE
             * 1 : MADRID
             * 2 : CUENCA
             */

            /**
             * NOTA: TIPO CONEXION
             * 0 : Conexion
             * 1 : Desconexion
             * 2 : Pausa
             */

            AcFichajes acFichajesAux = new AcFichajes();

            int idProcedencia = 0;
            int tipoConexion = 2;

            acFichajesAux.setIdCiaUsuario(empleadoLogueado.getIdCiaEmpleado());
            acFichajesAux.setTarjeta(empleadoLogueado.getTarjeta());
            acFichajesAux.setAcTipoFichaje(new AcTipoFichaje(tipoConexion));
            acFichajesAux.setAcTipoProcedencia(new AcTipoProcedencia(idProcedencia));


            fichajeOnlineService.createFichaje(acFichajesAux);
            return  new ResponseEntity<>(HttpStatus.OK);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response", httpStatus);
        }
    }

    /**
     * GET  /fichajesOnline/estadoConexion :Comprueba la conexion actual del empleado
     * @return ResponseEntity with status 200 (Correcto)
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     */


    @GetMapping(value = "/fichajesOnline/estadoConexion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Integer> estadoConexionOnline () {

        log.info("[{}] - Consulta estado conexion", RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.OK;

        AcFichajes ultimoFichaje;

        int idProcedencia = 0;
        int tipoConexion;

        ultimoFichaje = fichajeOnlineService.getLastConnexion(SecurityUtils.getCurrentUserUidCia(), idProcedencia);

        if(ultimoFichaje.getIdFichaje()== 0){
            log.info("No existe fichaje anterior, primera conexion");
            tipoConexion = 1;

        }else{
            tipoConexion = ultimoFichaje.getAcTipoFichaje().getTipoFichaje();
        }

        return new ResponseEntity<>(tipoConexion,httpStatus);

    }

    /**
     * GET  /fichajesOnline/horaPausa :Comprueba el tiempo de conexion del empleado
     * @return ResponseEntity with status 200 (Correcto)
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     */

    @GetMapping(value = "/fichajesOnline/horaPausa",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Date> horaPausa () {

        log.info("[{}] - Consulta hora ultima conexion", RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.OK;

        Date registroHora;

        registroHora = fichajeOnlineService.getTimePause(SecurityUtils.getCurrentUserUidCia());

        return new ResponseEntity<>(registroHora,httpStatus);
    }

    /**
     * GET  /fichajesOnline/horaConexion :Obtiene la hora del fichaje de conexion
     * @return ResponseEntity with status 200 (Correcto)
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     */

    @GetMapping(value = "/fichajesOnline/horaConexion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Date> horaConexion () {

        log.info("[{}] - Consulta hora ultima conexion", RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.OK;

        Date registroHora;

        registroHora = fichajeOnlineService.getTimeConnexion(SecurityUtils.getCurrentUserUidCia());

        return new ResponseEntity<>(registroHora,httpStatus);

    }

    /**
     * GET  /fichajesOnline/tiemposPausa :Metodo que obtiene las pausas de la jornada
     * @return ResponseEntity with status 200 (Correcto)
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     */

    @GetMapping(value = "/fichajesOnline/tiemposPausa",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<Date>> tiemposPausa () {

        log.info("[{}] - Consulta los tiempos de pausa del empleado en la jornada", RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.OK;

        List<Date> tiemposPausa;

        tiemposPausa = fichajeOnlineService.getTimesPause(SecurityUtils.getCurrentUserUidCia());

        return new ResponseEntity<>(tiemposPausa,httpStatus);

    }

    /***** FUNCIONES CONSULTA DE FICHAJES *****/

    /**
     * GET (POST para que funcione) /fichajes
     * PARAMS: Fechas de inicio y fin de los fichajes
     * DATA: Lista de idCiaEmpleado de los empleados de los que coger fichajes
     * RETURNS: Metodo que devuelve un mapa cuya clave es el id del empleado, y cuyo valor es la lista de fichajes
     * @param listaIds Lista de los ids de empleados de los que queremos saber el fichaje
     * @param fechaInicio Fecha de inicio en formato de numero de milisegundos
     * @param fechaFin Fecha de fin en formato de milisegundos
     * @return Response con un error o con el mapa de los fichajes por empleado
     */
    @PostMapping(value = "/fichajes",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, List<AcFichajes>>> getAllFichajesByIdCia(@RequestBody List<Integer> listaIds,
                                                                                @RequestParam Long fechaInicio, @RequestParam Long fechaFin){
        try {
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUserLogged == null) {
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            log.info("[{}] {} Consulta de los fichajes de empleado {}", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET, listaIds.toString());
            return new ResponseEntity<>(fichajeOnlineService.getAllFichajesByFechasAndId(new Date(fechaInicio), new Date(fechaFin), listaIds, SecurityUtils.getCurrentUserLogin()), HttpStatus.OK);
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
     * GET (POST para que funcione) /fichajes
     * PARAMS: Fechas de inicio y fin del intervalo
     * DATA: Lista de idCiaEmpleado de los empleados de los que coger horas totales
     * RETURNS: Metodo que devuelve un mapa cuya clave es el id del empleado, y cuyo valor es la lista de fichajes
     * @param listaIds Lista de los ids de empleados de los que queremos saber sus horas totales
     * @param fechaInicio Fecha de inicio en formato de numero de milisegundos
     * @param fechaFin Fecha de fin en formato de milisegundos
     * @return Response con un error o con el mapa de los fichajes por empleado
     */
    @PostMapping(value = "/fichajes/horasTotales",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, List<AcFichajes>>> getAllHorasTotalesByIdCia(@RequestBody List<Integer> listaIds,
                                                                                @RequestParam Long fechaInicio, @RequestParam Long fechaFin){
        try {
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUserLogged == null) {
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            log.info("[{}] {} Consulta de los fichajes de empleado {}", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET, listaIds.toString());
            return new ResponseEntity(fichajeOnlineService.getAllHorasTotalesByFechasAndId(new Date(fechaInicio), new Date(fechaFin), listaIds, SecurityUtils.getCurrentUserLogin()), HttpStatus.OK);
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
