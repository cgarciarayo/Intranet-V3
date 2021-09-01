package es.futurespace.intranet.controller.fichajes;
import es.futurespace.intranet.entity.fichajes.AcUsuariosExternos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.Constants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_INFO;


@RestController
@RequestMapping("/api")
public class GestionTarjetasController {

    private static final Logger log = FsLogManager.getLogger(GestionTarjetasController.class);
    private static final String URI = "/api/gestionTarjetas/";
    private final GestionTarjetasService gestionTarjetasService;


    @Autowired
    public GestionTarjetasController(GestionTarjetasService gestionTarjetasService) {
        this.gestionTarjetasService = gestionTarjetasService;
    }


    /**
     * GET  /gestionTarjetas/tarjetas: Devuelve la lista de tarjetas tanto de empleados internos como externos de
     * la compañía.
     * @return
     * - ResponseEntity con status 201 (Created) y body con la lista de tarejetas
     *      *  - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     *      *  - ResponseEntity con status 401 (Forbidden) si el usuario no esta logeado,
     *      *  - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista de clientes
     */
    @GetMapping(value = "/gestionTarjetas/tarjetas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllEmployeesCards () throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + " get all employee cards. Active:{}, Origin View:{}",
                userLoggedIn, RequestMethod.GET);

        try{
            List<EmEmpleados> tarjetasEmpleados = gestionTarjetasService.getEmployeeCards();
            return new ResponseEntity<>(tarjetasEmpleados, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    @GetMapping(value = "/gestionTarjetas/usuariosExternos", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AcUsuariosExternos>> getAllExternalUsersCards () throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + " get all external users cards. Active:{}, Origin View:{}",
                userLoggedIn, RequestMethod.GET);

        try{
            List<AcUsuariosExternos> tarjetasUsuariosExternos = gestionTarjetasService.getExternalUsersCards();
            return new ResponseEntity<>(tarjetasUsuariosExternos, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    @PostMapping(value = "/tarjetas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcUsuariosExternos> createCard(@RequestBody AcUsuariosExternos acUsuariosExternos){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try{
            log.info(LOG_INFO+" create ExternalCard", userLogin, RequestMethod.POST);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            AcUsuariosExternos externalCard = gestionTarjetasService.createExternalCard(acUsuariosExternos);

            return ResponseEntity.created(new URI(URI + externalCard.getIdUsuario()))
                    .body(externalCard);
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }
}
