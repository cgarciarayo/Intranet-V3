package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.SectoresService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Rest controller for managing CtSectores.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class SectoresController {

    private final SectoresService sectoresService;

    @Autowired
    public SectoresController(SectoresService sectoresService) {
        this.sectoresService = sectoresService;
    }

    /**
     * GET /sectores: método que devuelve todos los sectores
     *
     * @param filterActive parámetro booleano que define si se devuelven t0dos
     *                     los sectores o solo los activos
     * @return la lista de todos los sectores
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @GetMapping(value = ApiConstants.SECTORESCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<CtSectores> getAllSectores(boolean filterActive) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        return sectoresService.getAllSectores(userLoggedIn, filterActive);
    }

    /**
     * GET /sectores/:id : método que devuelve el sector con  "idSector"
     *
     * @param idSector id del sector a devolver
     * @return el ResponseEntity con status 200 (OK) y con el cuerpo del sector
     * o status 400 (Bad Request) su el sector no es válido
     * o status 500 (Internal Server Error) si el sector no se ha podido actualizar
     * @throws IntranetException si el usuario loggeado es null
     */
    @GetMapping(value = ApiConstants.SECTORESCONTROLLER_OBTENERSECTORID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtSectores> getSector(@PathVariable Integer idSector) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_SECTOR,userLoggedIn,RequestMethod.GET,idSector);
            CtSectores sector = sectoresService.getSector(idSector, userLoggedIn);
            return new ResponseEntity<>(sector, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * POST /ctSectores : método que crea un nuevo sector
     *
     * @param ctSectores el sector a crear
     * @return el ResponseEntity con status 201 (Created) y el cuerpo del sector creado
     * o status 400 (Bad Request) su el sector no es válido
     * o status 500 (Internal Server Error) si el sector no se ha podido actualizar
     * @throws IntranetException si el usuario loggeado es null
     */
    //@ResponseBody
    @PostMapping(value = ApiConstants.SECTORESCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtSectores> createSector(@RequestBody CtSectores ctSectores) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            String nuevoSector = ctSectores.getNombre();
            log.info(LogConstants.LOG_CREATE_SECTOR, userLoggedIn, RequestMethod.POST, nuevoSector);

            CtSectores retrievedSector = sectoresService.createSector(ctSectores, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtSectores.class.getName(),
                            retrievedSector.getIdSector().toString())).body(retrievedSector);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT /ctSectores : método que actualiza un sector existente
     *
     * @param ctSectores el sector que va a ser actualizado
     * @return el ResponseEntity con status 200 (OK) y el cuerpo del sector actualizado
     * o status 400 (Bad Request) su el sector no es valido
     * o status 500 (Internal Server Error) si el sector no se ha podido actualizar
     * @throws IntranetException si el usuario loggeado es null
     */
    @ResponseBody
    @PutMapping(value = ApiConstants.SECTORESCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtSectores> updateSector(@RequestBody CtSectores ctSectores) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            String idSectorUpdate = ctSectores.getIdSector().toString();
            log.info(LogConstants.LOG_UPDATE_SECTORWITHID, userLoggedIn, RequestMethod.POST, idSectorUpdate);

            CtSectores retrievedSector = sectoresService.updateSector(ctSectores, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtSectores.class.getName(),
                    ctSectores.getIdSector().toString())).body(retrievedSector);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping(value = ApiConstants.SECTORESCONTROLLER_ACTIVAR_SECTORES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtSectores> activarSector(@RequestBody CtSectores ctSectores) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACTIVAR_SECTOR, userLoggedIn, RequestMethod.PUT,ctSectores.getIdSector());

            CtSectores retrievedSectores = sectoresService.activarSector(ctSectores, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtSectores.class.getName(),
                    ctSectores.getIdSector().toString())).body(retrievedSectores);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
    /**
     * DELETE /sectores/:id: método que da de baja el sector con "id" sin eliminarlo de la BBDD
     *
     * @param idSector id del sector que se va a dar de baja
     * @return el ResponseEntity con status 200 (OK)
     * o status 400 (Bad Request) si el sector no es válido
     * o status 500 (Internal Server Error) si el sector no se ha podido actualizar
     * @throws IntranetException si el usuario loggeado es null
     */
    @PutMapping(value = ApiConstants.SECTORESCONTROLLER_BORRARSECTORID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteSector(@PathVariable Integer idSector) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_SECTORWITHID, userLoggedIn, RequestMethod.PUT, idSector);
            CtSectores ctSectores = sectoresService.bajaSector(idSector, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtSectores.class.getName(), ctSectores.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

}