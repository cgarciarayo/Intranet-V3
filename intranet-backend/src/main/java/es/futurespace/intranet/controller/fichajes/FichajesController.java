package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.fichajes.FichajeOnlineService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.sql.Time;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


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
            acFichajesAux.setTipoConexion(tipoConexion);
            acFichajesAux.setIdProcedencia(idProcedencia);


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
            acFichajesAux.setTipoConexion(tipoConexion);
            acFichajesAux.setIdProcedencia(idProcedencia);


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
            acFichajesAux.setTipoConexion(tipoConexion);
            acFichajesAux.setIdProcedencia(idProcedencia);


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
            tipoConexion = ultimoFichaje.getTipoConexion();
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

}
