package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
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


/**
 * Contoller para gestionar Puestos
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
public class PuestosController {

    private static final Logger log = FsLogManager.getLogger(PuestosController.class);

    private final PuestosService puestosService;

    @Autowired
    public PuestosController(PuestosService puestosService) {
        this.puestosService = puestosService;
    }

    /**
     * POST  /puestos
     * Metodo que crea un nuevo puesto de empleado
     *
     * @param puestos Parametro con toda la informacion necesaria para crear el puesto
     * @return ResponseEntity con status 201 (Created) y body del nuevo puesto
     * ResponseEntity con status 400 (Bad Request) si el puesto ya existe
     * ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo crear
     */
    @PostMapping(value = ApiConstants.PUESTOSCONTROLLER_CREARPUESTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtPuestos> createPuestos(@RequestBody CtPuestos puestos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_CREATE_PUESTO, userLoggedIn, RequestMethod.POST);
        try {
            CtPuestos retrievedPuestos = puestosService.createPuestos(puestos, userLoggedIn);

            return ResponseEntity.created(new URI("/api/puestos/" + retrievedPuestos.getIdPuesto()))
                    .headers(HeaderUtil.createEntityCreationAlert(CtPuestos.class.getName(), retrievedPuestos.getIdPuesto().toString()))
                    .body(retrievedPuestos);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtPuestos.class, puestos);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * PUT  /puestos
     * Metodo que actualiza el puesto de empleado pasado por parametro
     *
     * @param puestos Parametro con la informacion del puesto a actualizar
     * @return ResponseEntity con status 200 (OK) y body del puesto actualizado
     * ResponseEntity con status 400 (Bad Request) si el puesto no es valido
     * ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo actualizar
     */
    @PutMapping(value = ApiConstants.PUESTOSCONTROLLER_ACTUALIZARPUESTOEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtPuestos> updatePuestos(@RequestBody CtPuestos puestos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_UPDATE_PUESTOS, userLoggedIn, RequestMethod.POST);
        try {
            CtPuestos result = puestosService.updatePuestos(puestos, userLoggedIn);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(CtPuestos.class.getName(), puestos.getIdPuesto().toString()))
                    .body(result);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtPuestos.class, puestos);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @PutMapping(value = ApiConstants.PUESTOSCONTROLLER_ALTA_PUESTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtPuestos> altaPuestos(@RequestBody CtPuestos puestos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_ALTA_PUESTOS, userLoggedIn, RequestMethod.PUT);
        try {
            CtPuestos retrievedPuestos = puestosService.altaPuestos(puestos, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtEstadosProyecto.class.getName(), puestos.getIdPuesto().toString())).body(retrievedPuestos);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtEstadosProyecto.class, puestos);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
    /**
     * GET  /puestos
     * Metodo que devuelve todos los puestos activos o totales en funcion del parametro de entrada
     *
     * @param filtroActivo Boolean indicativo de si se filtra por puestos activos (true) o todos (false)
     * @return ResponseEntity con status 200 (OK) y body con puestos activos/todos
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.PUESTOSCONTROLLER_OBTENERPUESTOSACTIVOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtPuestos>> getPuestos(boolean filtroActivo) throws IntranetException {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_ALLPUESTOS, userLoggedIn, RequestMethod.GET);
        List<CtPuestos> resultList;
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            if (filtroActivo) {
                resultList = puestosService.getPuestosActivosList(userLoggedIn);
            } else {
                resultList = puestosService.getAllPuestos(userLoggedIn);
            }
            httpStatus = HttpStatus.OK;
            log.debug(LogConstants.LOG_DEBUG_ELAPSEDTIMEPUESTOS, userLoggedIn, System.currentTimeMillis() - startTime);
            return new ResponseEntity<>(resultList, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtPuestos.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  /puestos/:id
     * Metodo que devuelve un puesto a partir del id
     *
     * @param id el id del elemento CtPuestos a devolver
     * @return ResponseEntity con status 200 (OK) y body con el puesto
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.PUESTOSCONTROLLER_OBTENERPUESTOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtPuestos> getPuestos(@PathVariable Integer id) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            log.info(LogConstants.LOG_GET_PUESTOS, userLoggedIn, RequestMethod.GET, id);
            CtPuestos puestos = puestosService.getPuestos(id, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(puestos, httpStatus);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtPuestos.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * DELETE  /puestos/:id
     * Metodo que borra de manera logica el puesto a partir de su id
     *
     * @param id id del puesto a borrar de manera logica
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @DeleteMapping(value = ApiConstants.PUESTOSCONTROLLER_BORRARPUESTOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaPuestos(@PathVariable Integer id) throws Exception {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_DELETE_PUESTOS, userLoggedIn, RequestMethod.DELETE, id);
        try {
            CtPuestos result = puestosService.bajaPuestos(id, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtPuestos.class.getName(), result.toString())).build();
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(Void.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

}