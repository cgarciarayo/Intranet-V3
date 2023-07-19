package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.CompromisosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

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
     * @param compromiso Parámetro con toda la información necesaria para crear el compromiso
     * @return ResponseEntity con status 201 (Created) y body del nuevo compromiso
     * ResponseEntity con status 400 (Bad Request) si el compromiso ya existe
     * ResponseEntity con status 500 (Internal Server Error) si el compromiso no se pudo crear
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.COMPROMISOSCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> createCompromiso(@RequestBody CtCompromisos compromiso) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREATE_COMPROMISO, userLoggedIn, RequestMethod.POST);
            CtCompromisos retrievedCompromiso = compromisosService.createCompromiso(compromiso, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtCompromisos.class.getName(), retrievedCompromiso.getIdCompromiso().toString())).body(retrievedCompromiso);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @GetMapping(value = ApiConstants.COMPROMISOSCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Page<CtCompromisos>> getCompromisos(boolean filtroActivo, @RequestParam(value = "userTextFilter", required = false,
            defaultValue = "") String userTextFilter, Pageable pageable) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_CTCOMPROMISOS, userLoggedIn, RequestMethod.GET);
            Page<CtCompromisos> compromisosPage;
            if (filtroActivo) {
                compromisosPage = compromisosService.getCompromisosActivos(userTextFilter, pageable);
            } else {
                compromisosPage = compromisosService.getTodosLosCompromisos(userTextFilter, pageable);
            }
            return new ResponseEntity<>(compromisosPage, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.COMPROMISOSCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> updateCompromiso(@RequestBody CtCompromisos compromiso) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_COMPROMISO, userLoggedIn, RequestMethod.PUT);

            CtCompromisos retrievedCompromiso = compromisosService.updateCompromiso(compromiso, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtCompromisos.class.getName(),
                    compromiso.getIdCompromiso().toString())).body(retrievedCompromiso);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_COMPROMISOS, userLoggedIn, RequestMethod.GET, id);

            CtCompromisos compromiso = compromisosService.getCompromiso(id, userLoggedIn);
            return new ResponseEntity<>(compromiso, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.COMPROMISOSCONTROLLER_BORRARCOMPROMISOID_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaCompromiso(@PathVariable Integer id) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_COMPROMISOSID, userLoggedIn, RequestMethod.DELETE, id);

            CtCompromisos compromiso = compromisosService.bajaCompromiso(id, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtCompromisos.class.getName(),
                    compromiso.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.COMPROMISOSCONTROLLER_ACTIVAR_COMPROMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtCompromisos> activarCompromiso(@RequestBody CtCompromisos compromiso) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACTIVAR_COMPROMISOS, userLoggedIn, RequestMethod.PUT,compromiso.getIdCompromiso());

            CtCompromisos retrievedCompromiso = compromisosService.activarCompromiso(compromiso, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtCompromisos.class.getName(),
                    compromiso.getIdCompromiso().toString())).body(retrievedCompromiso);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}