package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.CompromisosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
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

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;

/**
 * Controller para gestionar los Compromisos
 */
@Controller
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class CompromisosController {

    private final CompromisosService compromisosService;

    @Autowired
    public CompromisosController(CompromisosService compromisosService) {
        this.compromisosService = compromisosService;
    }

    /**
     * POST  /compromiso
     * Metodo que crea un nuevo compromiso
     *
     * @param compromiso Parametro con toda la informacion necesaria para crear el compromiso
     * @return ResponseEntity con status 201 (Created) y body del nuevo compromiso
     * ResponseEntity con status 400 (Bad Request) si el compromiso ya existe
     * ResponseEntity con status 500 (Internal Server Error) si el compromiso no se pudo crear
     */
    @PostMapping(value = ApiConstants.COMPROMISOSCONTROLLER_CREARCOMPROMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> createCompromiso(@RequestBody CtCompromisos compromiso) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_CREATE_COMPROMISO, userLogin, RequestMethod.POST);
            CtCompromisos retrievedCompromiso = compromisosService.createCompromiso(compromiso, userLogin);
            return ResponseEntity.ok().body(retrievedCompromiso);
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtCompromisos.class, compromiso);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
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
    @GetMapping(value = ApiConstants.COMPROMISOSCONTROLLER_OBTENERLISTACOMPROMISOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<CtCompromisos>> getCompromisos(boolean filtroActivo) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_GET_CTCOMPROMISOS, userLogin, RequestMethod.GET);

            List<CtCompromisos> compromisosList;
            if (filtroActivo) {
                compromisosList = compromisosService.getCompromisosActiveList(userLogin);
            } else {
                compromisosList = compromisosService.getAllCompromisos(userLogin);
            }

            return new ResponseEntity<>(compromisosList, HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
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
    @PutMapping(value = ApiConstants.COMPROMISOSCONTROLLER_ACTUALIZARCOMPROMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> updateCompromiso(@RequestBody CtCompromisos compromiso) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_UPDATE_COMPROMISO, userLogin, RequestMethod.PUT);
            CtCompromisos retrievedCompromiso = compromisosService.updateCompromiso(compromiso, userLogin);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtCompromisos.class.getName(),
                    compromiso.getIdCompromiso().toString())).body(retrievedCompromiso);
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtCompromisos.class, compromiso);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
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
    @GetMapping(value = ApiConstants.COMPROMISOSCONTROLLER_OBTENERCOMPROMISOID_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> getCompromisoProyecto(@PathVariable Integer id) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_GET_COMPROMISOS, userLogin, RequestMethod.GET, id);
            CtCompromisos compromiso = compromisosService.getCompromiso(id, userLogin);
            return new ResponseEntity<>(compromiso, HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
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
    @DeleteMapping(value = ApiConstants.COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaCompromiso(@PathVariable Integer id) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_DELETE_COMPROMISOSID, userLogin, RequestMethod.DELETE, id);
            CtCompromisos compromiso = compromisosService.bajaCompromiso(id, userLogin);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtCompromisos.class.getName(),
                    compromiso.toString())).build();
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtCompromisos.class, id);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }
    @PutMapping(value = ApiConstants.COMPROMISOSCONTROLLER_ALTA_COMPROMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> altaCompromiso(@RequestBody CtCompromisos compromiso) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_ALTA_COMPROMISOS, userLogin, RequestMethod.PUT);
            CtCompromisos retrievedCompromiso = compromisosService.altaCompromiso(compromiso, userLogin);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtCompromisos.class.getName(),
                    compromiso.getIdCompromiso().toString())).body(retrievedCompromiso);
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtCompromisos.class, compromiso);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }
}