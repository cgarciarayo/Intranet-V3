package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.entity.fichajes.EmDatosSesion;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.fichajes.EmDatosSesionService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.Date;

@RestController
@RequestMapping("/api")
public class EmDatosSesionController {

    private static final Logger log = FsLogManager.getLogger(EmDatosSesion.class);
    private static final String RESPONSE = "[{}] Response";
    private static final String ENTITY_NAME = "em_datos_sesion";

    @Autowired
    private EmDatosSesionService emDatosSesionService;
    @Autowired
    private EmpleadosService empleadosService;

    @GetMapping(value = "/ultimoSesion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Date> getIdCiaEmpleadosById(@RequestParam Integer idCiaEmpleado) {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdOffice = SecurityUtils.getCurrentUser().getIdOficina();


        try{
            log.info("[{}] {} - Get last login", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            Date result = emDatosSesionService.getUltimoInicioSesion(idCiaEmpleado);
           if (result==(null)){
                emDatosSesionService.primeraIncorporacion(idCiaEmpleado);
                result = emDatosSesionService.getUltimoInicioSesion(idCiaEmpleado);
            }
            emDatosSesionService.updateUltimaFecha(idCiaEmpleado);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
                    .body(result);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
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
        finally{
            log.info(RESPONSE, userLogin, httpStatus);
        }

    }

    @GetMapping(value = "/updateUltimaFecha",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void actualizarSesion(@RequestParam Integer idCiaEmpleado) {
        emDatosSesionService.updateUltimaFecha(idCiaEmpleado);
    }

    @PostMapping(value = "/iniciosesionfallido",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void inicioSesionFallida(@RequestParam Integer idCiaEmpleado) {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdOffice = SecurityUtils.getCurrentUser().getIdOficina();
        try{
            log.info("[{}] {} - User logged in ", userLogin, RequestMethod.GET);

            // Check current user
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            // Se actualizan el número de inicios de sesión fallidos
            emDatosSesionService.updateInicioSesionFallidos(idCiaEmpleado);
        }
        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
        }
        finally{
            log.info(RESPONSE, userLogin, httpStatus);
        }
    }

    @PostMapping(value = "/desbloqueacuenta",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void desbloqueaCuenta(@RequestParam Integer idCiaEmpleado) {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdOffice = SecurityUtils.getCurrentUser().getIdOficina();
        try{
            log.info("[{}] {} - User logged in ", userLogin, RequestMethod.GET);

            // Check current user
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            // Se comprueba si se puede desbloquear despues de un tiempo de desbloqueo
            emDatosSesionService.desbloqueaCuenta(idCiaEmpleado);
        }
        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
        }
        finally{
            log.info(RESPONSE, userLogin, httpStatus);
        }
    }
}
