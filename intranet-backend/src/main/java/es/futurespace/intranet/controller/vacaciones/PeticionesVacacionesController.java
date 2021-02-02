package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.controller.mantenimiento.ClientesController;
import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoDTO;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.vacaciones.PeticionesVacacionesService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sun.rmi.runtime.Log;

import javax.print.attribute.standard.Media;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * REST controller for managing EM_PETICIONES_VACACIONES.
 */
@RestController
@RequestMapping("/api")
public class PeticionesVacacionesController {

    private static final Logger log = LogManager.getLogger(PeticionesVacacionesController.class);
    private static final String ENTITY_NAME = "EmPeticionesVacaciones";
    private static final String URI_BASE = "/api/peticionesVacaciones/";

    @Autowired
    private PeticionesVacacionesService peticionesVacacionesService;

    /**
     * GET  /peticionesVacaciones : devuelve todas las peticiones de vacaciones del año en curso
     *
     * @return resultList la lista con las peticiones de vacaciones del año en curso
     */
    @GetMapping(value = "/peticionesVacacionesAux",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<EmPeticionesVacaciones> getAllRequestHollidayCurrentYear() {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - all peticionesVacaciones", userLoggedIn, RequestMethod.GET);
        List<EmPeticionesVacaciones> resultList;
        resultList = peticionesVacacionesService.getAllRequestHollidayCurrentYear(userLoggedIn);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }

    /**
     * GET  /vacaciones/calendario: Devuelve lista de peticiones vacaciones del usuario logeado.
     * @return
     *  - ResponseEntity con status 201 (Created) y body con lista de peticiones de vacaciones,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = "/vacaciones/calendario",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CalendarioDTO> getVacationCalendar(){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        Integer userIdOffice = SecurityUtils.getCurrentUser().getIdOficina();

        try{
            log.info("[{}] {} - Vacation Calendar", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            CalendarioDTO result = peticionesVacacionesService.getUserVacationCalendar(userUidCia, userIdOffice);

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
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    /**
     * GET  /peticionesVacaciones: Devuelve lista de peticiones vacaciones del usuario logeado.
     * @return
     *  - ResponseEntity con status 201 (Created) y body con lista de peticiones de vacaciones,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = "/peticionesVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmPeticionesVacaciones>> getHollidayRequests() {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - all HollydayRequests", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            List<EmPeticionesVacaciones> result = peticionesVacacionesService.getUserHollidayRequests(SecurityUtils.getCurrentUserUidCia());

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
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    /**
     * POST  /peticionesVacaciones:
     * @return
     *  - ResponseEntity con status 201 (Created) ,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error)
     */
    @PostMapping(value = "/peticionesVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmPeticionesVacaciones>> createHollydayRequests(@RequestBody List<EmPeticionesVacaciones> peticionesVacaciones) {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try{
            log.info("[{}] {} - create {} HollidayRequests", userLogin, peticionesVacaciones.size(), RequestMethod.POST);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            List<EmPeticionesVacaciones> result = peticionesVacacionesService.saveHollidayRequests(peticionesVacaciones);

            return ResponseEntity.created(new URI(URI_BASE + result.size()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            String.valueOf(result.size())))
                    .body(null);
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
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    /**
     * DELETE  /vacaciones/solicitudes/{idSolicitudVacaciones}:
     * @return
     *  - ResponseEntity con status 201 (Created) ,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error)
     */
    @DeleteMapping(value = "/vacaciones/solicitudes/{idSolicitudVacaciones}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmPeticionesVacaciones> deleteHollidayRequest(@PathVariable Integer idSolicitudVacaciones){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try{
            log.info("[{}] {} - delete HollidayRequests with id:{}",
                    userLogin,
                    RequestMethod.DELETE,
                    idSolicitudVacaciones);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            EmPeticionesVacaciones deletedHollidayRequest = peticionesVacacionesService.deleteHollidayRequest(idSolicitudVacaciones);

            return ResponseEntity.created(new URI(URI_BASE + deletedHollidayRequest.getIdPeticionesVacaciones()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            String.valueOf(deletedHollidayRequest.getIdPeticionesVacaciones())))
                    .body(null);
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
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }
}
