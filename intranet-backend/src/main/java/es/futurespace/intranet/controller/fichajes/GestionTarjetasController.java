package es.futurespace.intranet.controller.fichajes;

import java.util.List;

import es.futurespace.intranet.utils.constants.TarjetasConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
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

        try {
            log.info(LogConstants.LOG_GET_ALLCARDSFROMRASPBERRYS, userLoggedIn, RequestMethod.GET);
            List<TarjetasControlAccesoDTO> tarjetasRaspberrys = gestionTarjetasService.getAllCardsFromRaspberrys();
            return new ResponseEntity<>(tarjetasRaspberrys, HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(TarjetasControlAccesoDTO.class);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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

        try {
            log.info(LogConstants.LOG_GET_ALLACTIVEEXTERNALUSERSCARDS, userLoggedIn, RequestMethod.GET);
            List<AcTarjetasDTO> acTarjetas = gestionTarjetasService.getAllActiveExternalUserCards();
            return new ResponseEntity<>(acTarjetas, HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(AcTarjetasDTO.class);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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


        try {
            log.info(LogConstants.LOG_CREATE_TEMPORARYEMPLOYEECARD, userLogin, RequestMethod.POST);
            AcTarjetas temporaryEmployeeCard = gestionTarjetasService.createTemporaryEmployeeCard(acTarjetas);
            return new ResponseEntity<>(temporaryEmployeeCard, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, HttpStatus.OK);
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


        try {
            log.info(LogConstants.LOG_CREATE_EXTERNALUSERCARD, userLogin, RequestMethod.POST);
            AcTarjetas externalUserCard = gestionTarjetasService.createExternalUserCard(acTarjetas);
            return new ResponseEntity<>(externalUserCard, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, HttpStatus.OK);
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


        try {
            log.info(LogConstants.LOG_UPDATE_EXTERNALUSERCARD, userLogin, RequestMethod.PUT);
            acTarjetas.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            AcTarjetas updateExternalUserCard = gestionTarjetasService.updateExternalUserCard(acTarjetas);
            return new ResponseEntity<>(updateExternalUserCard, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * Método para actualizar la información de una tarjeta de empleado.
     *
     * Este método recibe un objeto AcTarjetas que contiene los datos de la tarjeta 
     * que se desea actualizar. Realiza las siguientes validaciones y operaciones:
     * 
     * - Verifica que el tipo de tarjeta (tipoTarjeta) sea válido (0 o 1).
     * - Actualiza el campo idCiaUsuarioModi con el ID de la compañía del usuario 
     *   que realiza la modificación.
     * - Llama al servicio gestionTarjetasService para procesar la actualización 
     *   de la tarjeta.
     *
     * Si ocurre una excepción de tipo IntranetException, se registra en los logs 
     * y se relanza para que sea manejada por el controlador global de excepciones.
     *
     * @param acTarjetas Objeto con los datos de la tarjeta a actualizar.
     * @return ResponseEntity con el objeto AcTarjetas actualizado y un estado HTTP 200 (OK).
     * @throws IntranetException Si ocurre un error durante el proceso de actualización.
     */
    @PutMapping(value = ApiConstants.GESTIONTARJETASCONTROLLER_ACTUALIZARTARJETASEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcTarjetas> updateEmployeeCard(@RequestBody AcTarjetas acTarjetas) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();


        try {
            log.info(LogConstants.LOG_UPDATE_EXTERNALUSERCARD, userLogin, RequestMethod.PUT);

            if (acTarjetas.getTipoTarjeta() == null ||
                    (!acTarjetas.getTipoTarjeta().equals(TarjetasConstants.TIPO_TARJETA_0) && !acTarjetas.getTipoTarjeta().equals(TarjetasConstants.TIPO_TARJETA_1))) {
                throw new IntranetException("El tipo de tarjeta es inválido: " + acTarjetas.getTipoTarjeta());
            }

            acTarjetas.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            AcTarjetas updatedCard = gestionTarjetasService.updateEmployeeCard(acTarjetas);
            return ResponseEntity.ok(updatedCard);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException("Error al actualizar tarjeta");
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


        try {
            log.info(LogConstants.LOG_DELETE_TARJETAID, userLoggedIn, RequestMethod.DELETE, idUsuario);
            AcTarjetas tarjeta = gestionTarjetasService.deleteCardForExternalUser(idUsuario, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(AcTarjetas.class.getName(),
                    tarjeta.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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


        try {
            log.info(LogConstants.LOG_DELETE_TARJETAID, userLoggedIn, RequestMethod.DELETE, idCiaEmpleado);
            gestionTarjetasService.deleteCardForEmployee(idCiaEmpleado, SecurityUtils.getCurrentUserLogin());
            return ResponseEntity.ok().build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
