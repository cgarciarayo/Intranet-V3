package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.ProbabilidadesVentaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
@Log4j2
public class ProbabilidadesVentaController {

    private final ProbabilidadesVentaService probabilidadesVentaService;

    @Autowired
    public ProbabilidadesVentaController(ProbabilidadesVentaService probabilidadesVentaService) {
        this.probabilidadesVentaService = probabilidadesVentaService;
    }

    /**
     * POST  /probabilidadesVenta :Crear una nueva probabilidad de ventas
     * Devuelve UNAUTHORIZED si no hay un usuario loggeado <br>
     * Devuelve BAD_REQUEST si la probabilidad de ventas que intenta crear tiene la probabilidad null
     *
     * @param ctProbabilidadesVenta probabilidad de ventas a crear
     * @return ResponseEntity con la probabilidad de ventas creado
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtProbabilidadesVenta> createProbabilidadesVenta(@RequestBody CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREATE_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.POST);
            CtProbabilidadesVenta result = probabilidadesVentaService.createProbabilidadesVenta(userLoggedIn, ctProbabilidadesVenta);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtProbabilidadesVenta.class.getName(),
                            result.getIdProbabilidadesVenta().toString())).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET  /probabilidadesVenta : Devuelve todas las probabilidades de ventas de la caché <br>
     *
     * @param filterActive indica si se cogen todas las probabilidades o solo las activas
     * @return ResponseEntity con la lista de todas los probabilidades
     */
    @GetMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<CtProbabilidadesVenta> getAllProbabilidadesVenta(@RequestParam boolean filterActive) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        log.info(LogConstants.LOG_GET_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.GET);
        return probabilidadesVentaService.getAllProbabilidadesVenta(userLoggedIn, filterActive);
    }


    /**
     * PUT  /probabilidadesVenta : Actualizar probabilidades de ventas <br>
     * Devuelve OK si la actualizacion ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id de la probabilidad no existe en la BBDD
     *
     * @param ctProbabilidadesVenta probabilidad de ventas existente con datos nuevos
     * @return ResponseEntity con el probabilidad de ventas creado y/o la respuesta pertinente
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtProbabilidadesVenta> updateProbabilidadesVenta(@RequestBody CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.PUT,ctProbabilidadesVenta.getIdProbabilidadesVenta());
            CtProbabilidadesVenta result = probabilidadesVentaService.updateProbabilidadesVenta(userLoggedIn, ctProbabilidadesVenta);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtProbabilidadesVenta.class.getName(),
                            result.getIdProbabilidadesVenta().toString())).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET  /probabilidadesVenta/:id :Devuelve un probabilidad de ventas <br>
     * Devuelve un OK con el proyecto si este existe <br>
     * Devuelve un NOT_FOUND en caso de no encontrar un proyecto con ese id <br>
     *
     * @param idProbabilidadesVenta id del probabilidad de ventas a encontrar
     * @return ResponseEntity con el probabilidad de ventas y/o la respuesta pertinente
     */
    @GetMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtProbabilidadesVenta> getProbabilidadesVenta(@PathVariable Integer idProbabilidadesVenta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.GET);

            CtProbabilidadesVenta ctProbabilidadesVenta = probabilidadesVentaService.getProbabilidadesVenta(userLoggedIn, idProbabilidadesVenta);
            return new ResponseEntity<>(ctProbabilidadesVenta, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT  /probabilidadesVenta : Activar probabilidades de ventas <br>
     * Devuelve OK si la activación ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id de la probabilidad no existe en la BBDD
     *
     * @param ctProbabilidadesVenta probabilidad de ventas existente con datos nuevos
     * @return ResponseEntity con el probabilidad de ventas creado y/o la respuesta pertinente
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_ACTIVAR_PROBABILIDAD_VENTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtProbabilidadesVenta> activarProbabilidadesVenta(@RequestBody CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACTIVAR_PROBABILIDAD_VENTA, userLoggedIn, RequestMethod.PUT,ctProbabilidadesVenta.getIdProbabilidadesVenta());
            CtProbabilidadesVenta retrievedProbabilidadesVenta = probabilidadesVentaService.activarProbabilidadesVenta(ctProbabilidadesVenta, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtProbabilidadesVenta.class.getName(),
                    ctProbabilidadesVenta.getIdProbabilidadesVenta().toString())).body(retrievedProbabilidadesVenta);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT  /probabilidadesVenta/:id : actualizar la fecha de baja
     * Devuelve NOT_FOUND si el proyecto que se intentó dar de baja no existe
     *
     * @param idProbabilidadesVenta id del probabilidad de ventas a dar de baja
     * @return ResponseEntity con el probabilidad de ventas dado de baja y/o la respuesta pertinente
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_BORRARPROBABILIDADESVENTAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtProbabilidadesVenta> bajaProbabilidadesVenta(@PathVariable Integer idProbabilidadesVenta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.PUT,idProbabilidadesVenta);

            CtProbabilidadesVenta result = probabilidadesVentaService.bajaProbabilidadesVenta(userLoggedIn, idProbabilidadesVenta);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtProbabilidadesVenta.class.getName(),
                    result.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
