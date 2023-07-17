package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class GestionTarjetasController {

    private final GestionTarjetasService gestionTarjetasService;

    @Autowired
    public GestionTarjetasController(GestionTarjetasService gestionTarjetasService) {
        this.gestionTarjetasService = gestionTarjetasService;
    }

    /**
     * GET  /gestionTarjetas/tarjetasEmpleados: Devuelve la lista de tarjetas de empleados internos activos
     *
     * @return - ResponseEntity con status 201 (Created) y body con la lista de tarjetas
     * *  - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * *  - ResponseEntity con status 401 (Forbidden) si el usuario no está logeado,
     * *  - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista de tarjetas
     */
    @GetMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_OBTENERTARJETASEMPLEADOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AcTarjetas>> getAllActiveEmployeeCards() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        log.info(LogConstants.LOG_GET_ALLACTIVEEMPLOYEECARD, userLoggedIn, RequestMethod.GET);
        List<AcTarjetas> tarjetasEmpleados = gestionTarjetasService.getAllActiveEmployeeCards();
        return new ResponseEntity<>(tarjetasEmpleados, HttpStatus.OK);
    }

    /**
     * GET  /gestionTarjetas/tarjetasRaspberrys: Devuelve la lista de tarjetas de las raspberrys
     *
     * @return - ResponseEntity con status 201 (Created) y body con la lista de tarjetas
     * *  - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * *  - ResponseEntity con status 401 (Forbidden) si el usuario no está logeado,
     * *  - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista de tarjetas
     */
    @GetMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_OBTENERTARJETASRASPBERRY_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<TarjetasControlAccesoDTO>> getAllCardsFromRaspberrys() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_ALLCARDSFROMRASPBERRYS, userLoggedIn, RequestMethod.GET);
            List<TarjetasControlAccesoDTO> tarjetasRaspberrys = gestionTarjetasService.getAllCardsFromRaspberrys();
            return new ResponseEntity<>(tarjetasRaspberrys, HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(TarjetasControlAccesoDTO.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }

    /**
     * GET  /gestionTarjetas/tarjetasInvitados: Devuelve la lista de tarjetas de usuarios externos de la compañía.
     *
     * @return - ResponseEntity con status 201 (Created) y body con la lista de tarejetas
     * * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * * - ResponseEntity con status 401 (Forbidden) si el usuario no esta logeado,
     * * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista de tarjetas
     */
    @GetMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AcTarjetasDTO>> getAllActiveExternalUserCards() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_ALLACTIVEEXTERNALUSERSCARDS, userLoggedIn, RequestMethod.GET);
            List<AcTarjetasDTO> acTarjetas = gestionTarjetasService.getAllActiveExternalUserCards();
            return new ResponseEntity<>(acTarjetas, HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(AcTarjetasDTO.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }

    /**
     * POST  /tarjetasTemporalesEmpleados: Crea una nueva tarjeta temporal para empleados
     *
     * @return - ResponseEntity con status 201 (Created) y body con tarjeta temporal para empleado creada,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo crear la tarjeta temporal para empleado
     */
    @PostMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_CREARTARJETASTEMPORALES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcTarjetas> createTemporaryEmployeeCard(@RequestBody AcTarjetas acTarjetas) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_CREATE_TEMPORARYEMPLOYEECARD, userLogin, RequestMethod.POST);
            AcTarjetas temporaryEmployeeCard = gestionTarjetasService.createTemporaryEmployeeCard(acTarjetas);
            return new ResponseEntity<>(temporaryEmployeeCard, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * POST  /tarjetasInvitados: Crea una nueva tarjeta para usuarios externos
     *
     * @return - ResponseEntity con status 201 (Created) y body con tarjeta invitado para usuarios externos creada,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo crear la tarjeta para usuarios externos
     */
    @PostMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_TARJETASINVITADOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcTarjetas> createExternalUserCard(@RequestBody AcTarjetas acTarjetas) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_CREATE_EXTERNALUSERCARD, userLogin, RequestMethod.POST);
            AcTarjetas externalUserCard = gestionTarjetasService.createExternalUserCard(acTarjetas);
            return new ResponseEntity<>(externalUserCard, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * PUT  /tarjetasInvitados: Modifica una tarjeta para usuarios externos
     *
     * @return - ResponseEntity con status 201 (Created) y body con tarjeta invitado para usuarios externos modificada,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no está loggeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo modificar la tarjeta para usuarios externos
     */
    @PutMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_TARJETASINVITADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcTarjetas> updateExternalUserCard(@RequestBody AcTarjetas acTarjetas) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_UPDATE_EXTERNALUSERCARD, userLogin, RequestMethod.PUT);
            acTarjetas.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            AcTarjetas updateExternalUserCard = gestionTarjetasService.updateExternalUserCard(acTarjetas);
            return new ResponseEntity<>(updateExternalUserCard, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * PUT  /tarjetasEmpleados: Modifica una tarjeta de empleado
     *
     * @return - ResponseEntity con status 201 (Created) y body con la tarjeta de empleado,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo modificar la tarjeta para usuarios externos
     */
    @PutMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcTarjetas> updateEmployeeCard(@RequestBody AcTarjetas acTarjetas) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_UPDATE_EXTERNALUSERCARD, userLogin, RequestMethod.PUT);
            acTarjetas.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            AcTarjetas updateEmployeeCard = gestionTarjetasService.updateEmployeeCard(acTarjetas);
            return new ResponseEntity<>(updateEmployeeCard, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * DELETE  /tarjetas/usuarioExterno/{idUsuario}: borra de la tabla de base de datos la tarjeta
     * de usuario externo con el idUsuario que le pasemos
     *
     * @return - ResponseEntity con status 201 (Created) y body con la lista de tarjetas
     * *  - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * *  - ResponseEntity con status 401 (Forbidden) si el usuario no está loggeado,
     * *  - ResponseEntity con status 500 (Internal Server Error) si no se pudo borrar la lista tarjeta
     */
    @DeleteMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_BORRARTARJETAINVITADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteTarjetasUsuarioExterno(@PathVariable Integer idUsuario) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_TARJETAID, userLoggedIn, RequestMethod.DELETE, idUsuario);
            AcTarjetas tarjeta = gestionTarjetasService.deleteCardForExternalUser(idUsuario, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(AcTarjetas.class.getName(),
                    tarjeta.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }

    /**
     * DELETE  /tarjetas/empleado/{idCiaEmpleado}: borra de la tabla de base de datos la tarjeta
     * de empleado interno con el idCiaEmpleado que le pasemos
     *
     * @return - ResponseEntity con status 201 (Created) y body con la lista de tarejetas
     * *  - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * *  - ResponseEntity con status 401 (Forbidden) si el usuario no esta logeado,
     * *  - ResponseEntity con status 500 (Internal Server Error) si no se pudo borrar la tarjeta
     */
    @DeleteMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_BORRARTARJETAEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteTarjetasEmpleados(@PathVariable Integer idCiaEmpleado) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_TARJETAID, userLoggedIn, RequestMethod.DELETE, idCiaEmpleado);
            AcTarjetas tarjeta = gestionTarjetasService.deleteCardForEmployee(idCiaEmpleado, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(AcTarjetas.class.getName(), tarjeta.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(Void.class, idCiaEmpleado);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }
}
