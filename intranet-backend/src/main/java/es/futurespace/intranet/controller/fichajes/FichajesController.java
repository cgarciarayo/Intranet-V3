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
import java.util.Date;


@Controller
@RequestMapping("/api")
public class FichajesController {

    private static final Logger log = FsLogManager.getLogger(FichajesController.class);

    @Autowired
    private FichajeOnlineService fichajeOnlineService;

    /**
     * GET  /fichajesOnline :Create new registro del tipo Fichaje Online
     * @return ResponseEntity with status 200 (Created)or
     *         ResponseEntity with status 500 (Internal Server Error)  if the acceso tarjetas couldn't be created
     *
     */

    @GetMapping(value = "/fichajeOnline",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> nuevoRegistroFichaje ()throws IntranetException{

        log.info("[{}] - nuevoRegistroFichaje", RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.OK;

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

            int idProcedencia = 0;
            int tipoConexion;

            AcFichajes acFichajes= fichajeOnlineService.getLastConnexion(empleadoLogueado.getIdCiaEmpleado(), idProcedencia);

            if(acFichajes.getIdFichaje()== 0){
                log.info("No existe fichaje anterior, primera conexion");
                tipoConexion = 1;

            }else{
                tipoConexion = acFichajes.getTipoConexion();
            }

            if(tipoConexion == 0){
                tipoConexion = 1;
            }else{
                tipoConexion = 0;
            }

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
     * GET  /fichajesOnline/estadoConexion :Comprueba la conexion actual del empleado
     * @return ResponseEntity with status 200 (Correcto)
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     */


    @GetMapping(value = "/fichajesOnline/estadoConexion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Integer> estadoConexionOnline () {

//        log.info("[{}] - Consulta estado conexion", RequestMethod.GET);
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
     * GET  /fichajesOnline/tiempoConexion :Comprueba el tiempo de conexion del empleado
     * @return ResponseEntity with status 200 (Correcto)
     *         ResponseEntity with status 500 (Internal Server Error) Si la consulta no se puede realizar
     */

    @GetMapping(value = "/fichajesOnline/tiempoConexion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Integer> tiempoConexion () {

        //log.info("[{}] - Consulta estado conexion", RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.OK;

        int registroHora;
        int tiempoConexionAux;
        int tiempoConexion;
        int tiempoAux = (int) new Date().getTime();

        registroHora = (int) fichajeOnlineService.getTimeConnexion(SecurityUtils.getCurrentUserUidCia()).getTime();

        tiempoConexionAux = tiempoAux - registroHora;
        tiempoConexion = tiempoConexionAux/1000;

        return new ResponseEntity<>(tiempoConexion,httpStatus);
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

//        log.info("[{}] - Consulta estado conexion", RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.OK;

        Date registroHora;

        registroHora = fichajeOnlineService.getTimeConnexion(SecurityUtils.getCurrentUserUidCia());

        return new ResponseEntity<>(registroHora,httpStatus);

    }

}
