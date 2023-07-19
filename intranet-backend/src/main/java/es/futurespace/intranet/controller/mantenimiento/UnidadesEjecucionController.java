package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.UnidadesEjecucionService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller para gestionar las unidades de ejecución
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class UnidadesEjecucionController {

    private final UnidadesEjecucionService unidadesEjecucionService;

    @Autowired
    public UnidadesEjecucionController(UnidadesEjecucionService unidadesEjecucionService) {
        this.unidadesEjecucionService = unidadesEjecucionService;
    }

    /**
     * POST  /unidadesEjecucion
     * Método que crea una nueva unidad de ejecucion
     *
     * @param unidadEjecucion Unidad de ejecución a crear
     * @return ResponseEntity con status 201 (Created) y body de la nueva unidad de ejecucion
     * ResponseEntity con status 400 (Bad Request) si la unidad de ejecución ya existe
     * ResponseEntity con status 500 (Internal Server Error) si la unidad de ejecución no se pudo crear
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtUnidadesEjecucion> createUnidadEjecucion(@RequestBody CtUnidadesEjecucion unidadEjecucion)
            throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);
        try {
            log.info(LogConstants.LOG_CREATE_UNIDADESEJECUCION,userLogin,RequestMethod.POST,unidadEjecucion.getNombre());
            CtUnidadesEjecucion retrievedUnidadEjecucion = unidadesEjecucionService.createUnidadEjecucion(unidadEjecucion);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtUnidadesEjecucion.class.getName(),
                    retrievedUnidadEjecucion.getIdUnidadEjecucion().toString())).body(retrievedUnidadEjecucion);
        }catch (IntranetException e){
            log.error(e.getMessage());
            throw e;
        }
    }

    /**
     * método que devuelve la lista con todas las unidades de ejecucion
     **/
    @GetMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtUnidadesEjecucion>> getAll() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        return new ResponseEntity<>(unidadesEjecucionService.getAllUnits(), HttpStatus.OK);
    }

    /**
     * método que devuelve la lista con todas las unidades de ejecucion
     **/
    @GetMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_OBTENERPAGINAUNIDADES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<UnidadesEjecucionDTO>> getUnidadesEjecucion(
            Pageable pageable,
            Boolean activos,
            @RequestParam(value = "userTextFilter", required = false,
                    defaultValue = "") String userTextFilter)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        return new ResponseEntity<>(unidadesEjecucionService.getUnidadesEjecicion(activos, pageable, userTextFilter), HttpStatus.OK);
    }

    @GetMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_EMPLEADOS_LISTAUNIDADES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtUnidadesEjecucion>> getAllUnidadesEjecucion(String vistaOrigen)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        log.info(LogConstants.LOG_GET_UNIDADEJECUCION, userLoggedIn, RequestMethod.GET, vistaOrigen);

        List<CtUnidadesEjecucion> unidadesEjecucion = unidadesEjecucionService.getAllUnidadesEjecucion(vistaOrigen);
        return new ResponseEntity<>(unidadesEjecucion, HttpStatus.OK);
    }


    /**
     * PUT  /unidadesEjecucion
     * Método que actualiza la unidad de ejecucion que se pasa por parametro
     *
     * @param unidadEjecucion Unidad de Ejecucion a actualizar
     * @return ResponseEntity con status 200 (OK) y body de la unidad de ejecucion actualizada
     * ResponseEntity con status 400 (Bad Request) si la unidad de ejecucion no era valida
     * ResponseEntity con status 500 (Internal Server Error) si la unidad de ejecucion no se pudo actualizar
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtUnidadesEjecucion> updateUnidadEjecucion(@RequestBody CtUnidadesEjecucion unidadEjecucion) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_UPDATE_UNIDADEJECUCIONID,userLoggedIn,RequestMethod.PUT,unidadEjecucion.getIdUnidadEjecucion());
            return ResponseEntity.ok().body(unidadesEjecucionService.updateUnidadEjecucion(unidadEjecucion));
        }catch (IntranetException e){
            log.error(e.getMessage());
            throw e;
        }
    }

    /**
     * GET /unidadesEjecucion
     * Método que devuelve las unidades de ejecucion activas o totales en funcion del parametro de entrada
     *
     * @param filtroActivo Boolean indicativo de si se filtra por unidades activas (true) o todas (false)
     * @return ResponseEntity con status 200 (OK) y body con unidadEjecucion activas/todas
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<UnidadesEjecucionDTO>> searchUnidadesActivas(boolean filtroActivo) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_UNIDADEJECUCION, userLoggedIn, RequestMethod.GET,filtroActivo);

            List<UnidadesEjecucionDTO> unidadesEjecucionDTOList;
            if (filtroActivo) {
                List<CtUnidadesEjecucion> unidadesEjecucion = unidadesEjecucionService.getUnidadesEjecucionActivasList();
                unidadesEjecucionDTOList = unidadesEjecucionService.setEmpleados(unidadesEjecucion);
            } else {
                List<CtUnidadesEjecucion> unidadesEjecucion = unidadesEjecucionService.getAllUnidadesEjecucionNoPage();
                unidadesEjecucionDTOList = unidadesEjecucionService.setEmpleados(unidadesEjecucion);
            }
            return new ResponseEntity<>(unidadesEjecucionDTOList, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT /unidadesEjecucion/:id
     * Metodo que borra de manera logica la unidad de ejecucion a partir de su id
     *
     * @param id de la unidad de ejecucion a borrar
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteUnidadEjecucion(@PathVariable Integer id) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_UNIDADEJECUCIONID, userLoggedIn, RequestMethod.PUT, id);
            CtUnidadesEjecucion unidadEjecucion = unidadesEjecucionService.deleteUnidadEjecucion(id);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtUnidadesEjecucion.class.getName(),
                    unidadEjecucion.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT  /unidadesEjecucion/activas/rangoFechas
     * Método que vuelve a dar de alta una unidad de ejecucion
     *
     * @return ResponseEntity con status 200 (OK) y body con unidades de ejecución del período
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_ALTA_COMPROMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtUnidadesEjecucion> activarUnidadEjecucion(@RequestBody CtUnidadesEjecucion unidadEjecucion) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACTIVATE_UNIDADEJECUCION, userLoggedIn, RequestMethod.PUT,unidadEjecucion.getIdUnidadEjecucion());
            CtUnidadesEjecucion retrievedUnidadEjecucion = unidadesEjecucionService.activarUnidadEjecucion(unidadEjecucion);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtUnidadesEjecucion.class.getName(), unidadEjecucion.getIdUnidadEjecucion().toString())).body(retrievedUnidadEjecucion);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

}