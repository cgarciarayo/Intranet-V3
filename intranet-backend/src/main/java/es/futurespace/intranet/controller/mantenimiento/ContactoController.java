package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.ContactosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;

/**
 * Controller que recibe las peticiones relacionadas con Mantenimiento > Contactos
 */
@CrossOrigin
@RestController
@RequestMapping(ApiConstants.API_PATH)
public class ContactoController {

    private static final Logger log = LogManager.getLogger(ContactoController.class);
    private static final String URI = "/api/contactos/";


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
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_CREATE_CTCONTACTO, userLogged, RequestMethod.POST);
        try {
            ctContactos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            CtContactos retrievedContactos = contactosService.createContacto(ctContactos);

            return ResponseEntity.created(new URI(URI + ctContactos.getIdContacto()))
                    .headers(HeaderUtil.createEntityCreationAlert(CtContactos.class.getName(), ""))
                    .body(retrievedContactos);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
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
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_UPDATE_CTCONTACTO, userLogged, RequestMethod.POST);
        try {

            CtContactos retrievedContactos = contactosService.updateContacto(ctContactos);

            return ResponseEntity.created(new URI(URI + ctContactos.getIdContacto()))
                    .headers(HeaderUtil.createEntityCreationAlert(CtContactos.class.getName(), ""))
                    .body(retrievedContactos);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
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
    public ResponseEntity<List<CtContactos>> getAllContacto() throws IntranetException {
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_TODOSCONTACTOS, userLoggedIn, RequestMethod.GET);
        List<CtContactos> resultList;
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            resultList = contactosService.getAllContactos();

            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(resultList, HttpStatus.OK);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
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
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            log.info(LogConstants.LOG_GET_CTCONTACTOS, userLogged, RequestMethod.GET, id);
            CtContactos ctContactos = contactosService.getContacto(id);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(ctContactos, httpStatus);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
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
        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_DELETE_CONTACTOSID, userLogged, RequestMethod.DELETE, idContacto);
        try {
            contactosService.deleteContacto(idContacto, idCliente);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtContactos.class.getName(), "")).build();
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }
}
