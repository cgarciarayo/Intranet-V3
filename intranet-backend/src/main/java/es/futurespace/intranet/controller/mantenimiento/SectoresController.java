package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.SectoresService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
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
 * Rest controller for managing CtSectores.
 */
@RestController
@Controller
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
public class SectoresController {

    private static final Logger log = LogManager.getLogger(SectoresController.class);

    @Autowired
    private SectoresService sectoresService;

    /**
     * GET /sectores : método que devuelve todos los sectores
     *
     * @param filterActive parametro booleano que define si se devuelven t0dos
     *                     los sectores o solo los activos
     * @return la lista de todos los sectores
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @GetMapping(value = ApiConstants.SECTORESCONTROLLER_OBTENERSECTORES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //  @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL+  ","+ AuthoritiesConstants.DIRECTOR+"')")
    public List<CtSectores> getAllSectores(boolean filterActive) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        checkCurrentUserIsLogged(userLoggedIn);

        List<CtSectores> resultList = sectoresService.getAllSectores(userLoggedIn, filterActive);
        return resultList;
    }

    /**
     * GET /sectores/:id : método que devuelve el sector con  "idSector"
     *
     * @param idSector id del sector a devolver
     * @return el ResponseEntity con status 200 (OK) y con el cuerpo del sector
     * o status 400 (Bad Request) su el sector no es valido
     * o status 500 (Internal Server Error) si el sector no se ha podido actualizar
     * @throws IntranetException si el usuario loggeado es null
     */
    //  @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL+  ","+ AuthoritiesConstants.DIRECTOR+"')")
    @GetMapping(value = ApiConstants.SECTORESCONTROLLER_OBTENERSECTORID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtSectores> getSector(@PathVariable Integer idSector) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        checkCurrentUserIsLogged(userLoggedIn);

        HttpStatus httpStatus = HttpStatus.OK;

        try {
            CtSectores sector = sectoresService.getSector(idSector, userLoggedIn);
            return new ResponseEntity<>(sector, httpStatus);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtSectores.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }


    /**
     * POST /ctSectores : metodo que crea un nuevo sector
     *
     * @param ctSectores el sector a crear
     * @return el ResponseEntity con statuys 201 (Created) y el cuerpo del sector creado
     * o status 400 (Bad Request) su el sector no es valido
     * o status 500 (Internal Server Error) si el sector no se ha podido actualizar
     * @throws IntranetException si el usuario loggeado es null
     */
    //@ResponseBody
    @PostMapping(value = ApiConstants.SECTORESCONTROLLER_CREARSECTOR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //  @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtSectores> createSector(@RequestBody CtSectores ctSectores) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String nuevoSector = ctSectores.getNombre();
        checkCurrentUserIsLogged(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_CREATE_SECTOR, userLoggedIn, RequestMethod.POST, nuevoSector);

            CtSectores retrievedSector = sectoresService.createSector(ctSectores, userLoggedIn);
            return ResponseEntity.created(new URI("/api/sectores/" + retrievedSector.getIdSector()))
                    .headers(HeaderUtil.createEntityCreationAlert("sectores",
                            retrievedSector.getIdSector().toString())).body(retrievedSector);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtSectores.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * PUT /ctSectores : método que actualiza un sector existente
     *
     * @param ctSectores el sector que va a ser actualizado
     * @return el ResponseEntity con status 200 (OK) y el cuerpo del sector actualizado
     * o status 400 (Bad Request) su el sector no es valido
     * o status 500 (Internal Server Error) si el sector no se ha podido actualizar
     * @throws IntranetException si el susuario loggeado es null
     */
    @ResponseBody
    @PutMapping(value = ApiConstants.SECTORESCONTROLLER_ACTUALIZARSECTOR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //  @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtSectores> updateSector(@RequestBody CtSectores ctSectores) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String idSectorUpdate = ctSectores.getIdSector().toString();
        checkCurrentUserIsLogged(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_UPDATE_SECTORWITHID, userLoggedIn, RequestMethod.POST, idSectorUpdate);

            CtSectores retrievedSector = sectoresService.updateSector(ctSectores, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert("CtSectores",
                    ctSectores.getIdSector().toString())).body(retrievedSector);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtSectores.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @PutMapping(value = ApiConstants.SECTORESCONTROLLER_ACTIVAR_SECTORES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtSectores> activarSector(@RequestBody CtSectores ctSectores) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_ACTIVAR_SECTOR, userLoggedIn, RequestMethod.PUT);
        try {
            checkCurrentUserIsLogged(userLoggedIn);
            CtSectores retrievedSectores = sectoresService.activarSector(ctSectores, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtSectores.class.getName(), ctSectores.getIdSector().toString())).body(retrievedSectores);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtSectores.class, ctSectores);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
    /**
     * DELETE /sectores/:id : metodo que da de baja el sector con "id" sin eliminarlo de la bbdd
     *
     * @param idSector id del sector que se va a dar de baja
     * @return el ResponseEntity con status 200 (OK)
     * o status 400 (Bad Request) si el sector no es valido
     * o status 500 (Internal Server Error) si el sector no se ha podido actualizar
     * @throws IntranetException si el susuario loggeado es null
     */
    @DeleteMapping(value = ApiConstants.SECTORESCONTROLLER_BORRARSECTORID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //  @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<Void> deleteSector(@PathVariable Integer idSector) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        checkCurrentUserIsLogged(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_DELETE_SECTORWITHID, userLoggedIn, RequestMethod.POST, idSector);

            CtSectores ctSectores = sectoresService.bajaSector(idSector, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("sector", ctSectores.toString())).build();

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtSectores.class, idSector);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
    private void checkCurrentUserIsLogged(String userLoggedIn) throws IntranetException {
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }
}
