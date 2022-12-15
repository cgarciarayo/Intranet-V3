package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;

@RestController
@RequestMapping(ApiConstants.API_PATH)
public class GestionTarjetasController {

    private static final Logger log = FsLogManager.getLogger(GestionTarjetasController.class);
    private final GestionTarjetasService gestionTarjetasService;
    private static final String URI = "/api/tarjetas/";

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
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + " get all active employee cards", userLoggedIn, RequestMethod.GET);

        try {
            List<AcTarjetas> tarjetasEmpleados = gestionTarjetasService.getAllActiveEmployeeCards();
            return new ResponseEntity<>(tarjetasEmpleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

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
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + " get all cards from raspberrys", userLoggedIn, RequestMethod.GET);

        try {
            List<TarjetasControlAccesoDTO> tarjetasRaspberrys = gestionTarjetasService.getAllCardsFromRaspberrys();
            return new ResponseEntity<>(tarjetasRaspberrys, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * GET  /gestionTarjetas/tarjetasInvitados: Devuelve la lista de tarjetas de usuarios externos de la compañía.
     *
     * @return - ResponseEntity con status 201 (Created) y body con la lista de tarejetas
     * *  - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * *  - ResponseEntity con status 401 (Forbidden) si el usuario no esta logeado,
     * *  - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista de tarjetas
     */
    @GetMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_OBTENERTARJETASINVITADOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AcTarjetasDTO>> getAllActiveExternalUserCards() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + " get all active external users cards.", userLoggedIn, RequestMethod.GET);

        try {
            List<AcTarjetasDTO> acTarjetas = gestionTarjetasService.getAllActiveExternalUserCards();
            return new ResponseEntity<>(acTarjetas, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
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
    public ResponseEntity<AcTarjetas> createTemporaryEmployeeCard(@RequestBody AcTarjetas acTarjetas) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LOG_INFO + " create TemporaryEmployeeCard ", userLogin, RequestMethod.POST);

            //* Check current user *//*
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            AcTarjetas temporaryEmployeeCard = gestionTarjetasService.createTemporaryEmployeeCard(acTarjetas);

            return ResponseEntity.created(new URI(URI + temporaryEmployeeCard.getIdCiaEmpleado()))
                    .body(temporaryEmployeeCard);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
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
    @PostMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_CREARTARJETASINVITADOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcTarjetas> createExternalUserCard(@RequestBody AcTarjetas acTarjetas) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_CREATE_EXTERNALUSERCARD, userLogin, RequestMethod.POST);

            //* Check current user *//*
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            AcTarjetas externalUserCard = gestionTarjetasService.createExternalUserCard(acTarjetas);

            return ResponseEntity.created(new URI(URI + externalUserCard.getIdUsuario()))
                    .body(externalUserCard);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT  /tarjetasInvitados: Modifica una tarjeta para usuarios externos
     *
     * @return - ResponseEntity con status 201 (Created) y body con tarjeta invitado para usuarios externos modificada,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo modificar la tarjeta para usuarios externos
     */
    @PutMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASINVITADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcTarjetas> updateExternalUserCard(@RequestBody AcTarjetas acTarjetas) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_UPDATE_EXTERNALUSERCARD, userLogin, RequestMethod.PUT);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            acTarjetas.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            AcTarjetas updateExternalUserCard = gestionTarjetasService.updateExternalUserCard(acTarjetas);

            return ResponseEntity.created(new URI(URI + updateExternalUserCard.getIdUsuario()))
                    .body(updateExternalUserCard);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT  /tarjetasEmpleados: Modifica una tarjeta de empelado
     *
     * @return - ResponseEntity con status 201 (Created) y body con la tarjeta de empleado,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo modificar la tarjeta para usuarios externos
     */
    @PutMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcTarjetas> updateEmployeeCard(@RequestBody AcTarjetas acTarjetas) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_UPDATE_EXTERNALUSERCARD, userLogin, RequestMethod.PUT);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            acTarjetas.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            AcTarjetas updateEmployeeCard = gestionTarjetasService.updateEmployeeCard(acTarjetas);

            return ResponseEntity.created(new URI(URI + updateEmployeeCard.getIdUsuario()))
                    .body(updateEmployeeCard);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * DELETE  /tarjetas/usuarioExterno/{idUsuario}: borra de la tabla de base de datos la tarjeta
     * de usuario externo con el idUsuario que le pasemos
     *
     * @return - ResponseEntity con status 201 (Created) y body con la lista de tarejetas
     * *  - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * *  - ResponseEntity con status 401 (Forbidden) si el usuario no esta logeado,
     * *  - ResponseEntity con status 500 (Internal Server Error) si no se pudo borrar la lista tarjeta
     */
    @DeleteMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_BORRARTARJETAINVITADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteTarjetasUsuarioExterno(@PathVariable Integer idUsuario) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info(LogConstants.LOG_DELETE_TARJETAID, userLoggedIn, RequestMethod.DELETE, idUsuario);
        try {
            AcTarjetas tarjeta = gestionTarjetasService.deleteCardForExternalUser(idUsuario, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(AcTarjetas.class.getName(), tarjeta.toString())).build();
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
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
    public ResponseEntity<Void> deleteTarjetasEmpleados(@PathVariable Integer idCiaEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info(LogConstants.LOG_DELETE_TARJETAID, userLoggedIn, RequestMethod.DELETE, idCiaEmpleado);
        try {
            AcTarjetas tarjeta = gestionTarjetasService.deleteCardForEmployee(idCiaEmpleado, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(AcTarjetas.class.getName(), tarjeta.toString())).build();
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
}
