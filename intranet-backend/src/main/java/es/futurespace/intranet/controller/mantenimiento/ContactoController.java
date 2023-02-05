package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.ContactosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;

/**
 * Controller que recibe las peticiones relacionadas con Mantenimiento > Contactos
 */
@CrossOrigin
@Controller
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class ContactoController {

    private final ContactosService contactosService;

    @Autowired
    public ContactoController(ContactosService contactosService) {
        this.contactosService = contactosService;
    }

    /**
     * POST /api/contactos
     * Metodo para Crear el ctContactos que se le manda en el cuerpo de la peticion
     *
     * @param ctContactos - Contaco a Crear
     * @return Devuelve una respuesta HTTP que contiene el codigo del resultado y
     * si ha sido exitosa el ctContactos Creado
     * @throws IntranetException - Se lanza esta excepcion si se ha producido un error
     *                           o alguna validacion lo lanza
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(value = ApiConstants.CONTACTOCONTROLLER_CREARCONTACTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtContactos> createContacto(@RequestBody CtContactos ctContactos) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_CREATE_CTCONTACTO, userLogin, RequestMethod.POST);

            ctContactos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            CtContactos retrievedContactos = contactosService.createContacto(ctContactos);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtContactos.class.getName(), StringUtils.EMPTY))
                    .body(retrievedContactos);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * PUT /api/contactos
     * Metodo para editar el ctContactos que se le manda en el cuerpo de la peticion
     *
     * @param ctContactos - Contaco a editar con los datos ya modificados
     * @return Devuelve una respuesta HTTP que contiene el codigo del resultado y
     * si ha sido exitosa el ctContactos editado
     * @throws IntranetException - Se lanza esta excepcion si se ha producido un error
     *                           o alguna validacion lo lanza
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping(value = ApiConstants.CONTACTOCONTROLLER_ACTUALIZARCONTACTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtContactos> updateContacto(@RequestBody CtContactos ctContactos) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_UPDATE_CTCONTACTO, userLogin, RequestMethod.POST);

            CtContactos retrievedContactos = contactosService.updateContacto(ctContactos);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityCreationAlert(CtContactos.class.getName(), StringUtils.EMPTY))
                    .body(retrievedContactos);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * GET /api/contactos/
     * Metodo para obtener la lista de contactos almacenada en base de datos
     *
     * @return Devuelve una respuesta HTTP que contiene el codigo del resultado y
     * si ha sido exitosa la lista de contactos
     * @throws IntranetException - Se lanza esta excepcion si se ha producido un error
     *                           o alguna validacion lo lanza
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = ApiConstants.CONTACTOCONTROLLER_OBTENERLISTACONTACTOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CtContactos>> getContactos(Pageable pageable,
                                                          @RequestParam(value = "userTextFilter", required = false, defaultValue = "") String userTextFilter) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);
        Page<CtContactos> contactos;
        try {
            contactos = contactosService.getContactos(pageable, userTextFilter);
            return ResponseEntity.ok().body(contactos);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * GET /api/contactos/{id}
     * Metodo para obtener el contacto con el id indicado en el path de la peticion
     *
     * @param id del contacto a obtener
     * @return Devuelve una respuesta HTTP que contiene el codigo del resultado y
     * si ha sido exitosa el contacto solicitado
     * @throws IntranetException - Se lanza esta excepcion si se ha producido un error
     *                           o alguna validacion lo lanza
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = ApiConstants.CONTACTOCONTROLLER_OBTENERCONTACTOID_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtContactos> getContacto(@PathVariable Integer id) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_GET_CTCONTACTOS, userLogin, RequestMethod.GET, id);
            CtContactos ctContactos = contactosService.getContacto(id);
            return new ResponseEntity<>(ctContactos, HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * Delete /api/contactos
     * Metodo para eliminar el contacto indicado por parametros
     *
     * @param idContacto ID del contacto a elimianr
     * @param idCliente  ID del ciente asociado al contacto a eliminar
     * @return Devuelve una respuesta HTTP que contiene el codigo del resultado
     * @throws IntranetException - Se lanza esta excepcion si se ha producido un error
     *                           * o alguna validacion lo lanza
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping(value = ApiConstants.CONTACTOCONTROLLER_BORRARCONTACTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaContactos(@RequestParam("idContacto") Integer idContacto,
                                              @RequestParam("idCliente") Integer idCliente) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_DELETE_CONTACTOSID, userLogin, RequestMethod.DELETE, idContacto);
            contactosService.deleteContacto(idContacto, idCliente);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtContactos.class.getName(), StringUtils.EMPTY)).build();
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }
}
