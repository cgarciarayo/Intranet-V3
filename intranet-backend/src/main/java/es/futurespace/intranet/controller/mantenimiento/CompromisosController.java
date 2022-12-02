package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.CompromisosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import io.swagger.annotations.Api;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_INFO;

/**
 * Controller para gestionar los Compromisos
 */
@Controller
@RequestMapping(ApiConstants.API_PATH)
public class CompromisosController {

    private static final Logger log = LogManager.getLogger(CompromisosController.class);

    private final CompromisosService compromisosService;

    @Autowired
    public CompromisosController(CompromisosService compromisosService) {
        this.compromisosService = compromisosService;
    }

    private static final String URLCOMPROMISO = "/api/compromiso/";

    /**
     * POST  /compromiso
     * Metodo que crea un nuevo compromiso
     *
     * @param compromiso Parametro con toda la informacion necesaria para crear el compromiso
     * @return ResponseEntity con status 201 (Created) y body del nuevo compromiso
     * ResponseEntity con status 400 (Bad Request) si el compromiso ya existe
     * ResponseEntity con status 500 (Internal Server Error) si el compromiso no se pudo crear
     */
    @PostMapping(value = ApiConstants.COMPROMISOSCONTROLLER_CREARCOMPROMISO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> createCompromiso(@RequestBody CtCompromisos compromiso) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idEmpleadoCia = SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LOG_INFO + " create compromiso", userLoggedIn, RequestMethod.POST);
        try {
            compromiso.setIdCiaUsuarioAlta(idEmpleadoCia);
            CtCompromisos retrievedCompromiso = compromisosService.createCompromiso(compromiso, userLoggedIn);
            return ResponseEntity.created(new URI(URLCOMPROMISO + retrievedCompromiso.getIdCompromiso()))
                    .headers(HeaderUtil.createEntityCreationAlert(CtCompromisos.class.getName(),
                            retrievedCompromiso.getIdCompromiso().toString())).body(retrievedCompromiso);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }


    /**
     * GET  /compromiso :
     * Metodo que devuelve los compromisos activos o totales en funcion del parametro de entrada
     *
     * @param filtroActivo Boolean indicativo de si se filtra por compromisos activos (true) o todos (false)
     * @return ResponseEntity con status 200 (OK) y body con compromisos activos/todos
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.COMPROMISOSCONTROLLER_OBTENERLISTACOMPROMISOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<CtCompromisos>> getCompromisos(boolean filtroActivo) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LOG_INFO + "GET CtCompromisos", userLoggedIn, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<CtCompromisos> compromisosList;
            httpStatus = HttpStatus.OK;
            if (filtroActivo) {
                compromisosList = compromisosService.getCompromisosActiveList(userLoggedIn);
            } else {
                compromisosList = compromisosService.getAllCompromisos(userLoggedIn);
            }
            return new ResponseEntity<>(compromisosList, httpStatus);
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
     * PUT  /compromiso
     * Metodo que actualiza el compromiso pasado por parametro
     *
     * @param compromiso el compromiso a actualizar
     * @return ResponseEntity con status 200 (OK) y body del compromiso actualizado
     * ResponseEntity con status 400 (Bad Request) si el compromiso no es valido
     * ResponseEntity con status 500 (Internal Server Error) si el compromiso no se pudo actualizar
     */
    @PutMapping(value = ApiConstants.COMPROMISOSCONTROLLER_ACTUALIZARCOMPROMISO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> updateCompromiso(@RequestBody CtCompromisos compromiso) {
        String trid = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LOG_INFO + " update compromiso", trid, RequestMethod.PUT);
        try {
            CtCompromisos retrievedCompromiso = compromisosService.updateCompromiso(compromiso, trid);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(CtCompromisos.class.getName(), compromiso.getIdCompromiso()
                            .toString())).body(retrievedCompromiso);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, trid, httpStatus);
        }
    }

    /**
     * GET  /compromiso/:id
     * Metodo que devuelve un compromiso a partir del id
     *
     * @param id parametro identificativo del compromiso
     * @return ResponseEntity con status 200 (OK) y body con el compromiso
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> getCompromisoProyecto(@PathVariable Integer id) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            log.info(LOG_INFO + "compromisos [{}]", userLoggedIn, RequestMethod.GET, id);
            CtCompromisos compromiso = compromisosService.getCompromiso(id, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(compromiso, httpStatus);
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
     * DELETE  /compromiso/:id
     * Metodo que borra de manera logica el compromiso a partir de su id
     *
     * @param id id del compromiso a borrar de manera logica
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @DeleteMapping(value = ApiConstants.COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaCompromiso(@PathVariable Integer id) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info(LOG_INFO + " baja compromiso id[{}]", userLoggedIn, RequestMethod.DELETE, id);
        try {
            CtCompromisos compromiso = compromisosService.bajaCompromiso(id, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtCompromisos.class.getName(), compromiso.toString())).build();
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