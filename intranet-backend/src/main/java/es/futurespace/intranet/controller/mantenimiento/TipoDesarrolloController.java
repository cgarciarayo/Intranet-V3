package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.TipoDesarrolloService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TipoDesarrolloController {
    private static final Logger log = LogManager.getLogger(TipoDesarrolloController.class);
    private static final String ENTITY_NAME = "CtTiposDesarrollo";
    private static final String URI_BASE = "/api/tiposDesarrollo/";

    @Autowired
    TipoDesarrolloService tipoDesarrolloService;

    /**
     * POST  /tipoDesarrollo : Crea un nuevo tiepo de desarrollo.
     * @param tipoDesarrollo Objeto tipo de desarrollo a crear
     * @return
     *  - ResponseEntity con status 201 (Created) y body con tipoDesarrollo creado,
     * 	- ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es valido,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @PostMapping(value = "/tipoDesarrollo",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> createTipoDesarrollo(@RequestBody CtTiposDesarrollo tipoDesarrollo) {
        HttpStatus httpStatus= HttpStatus.OK;
        try{
            log.info("[{}] {} - create tipoDesarrollo", SecurityUtils.getCurrentUserLogin(), RequestMethod.POST);

            CtTiposDesarrollo tipoDesarrolloNew = new CtTiposDesarrollo();

            /* Check current user */
            Integer idCiaUsuarioAlta = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioAlta == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for tipoDesarrollo new */
            tipoDesarrolloNew.setNombre(tipoDesarrollo.getNombre());
            tipoDesarrolloNew.setIdCiaUsuarioAlta(idCiaUsuarioAlta);

            /* Creating new tipoDesarrollo */
            tipoDesarrolloService.createTipoDesarrollo(tipoDesarrolloNew);

            /* Getting tipoDesarrolloCreated */
            CtTiposDesarrollo tipoDesarrolloCreated = tipoDesarrolloService.getTipoDesarrolloByName(tipoDesarrollo.getNombre());

            return ResponseEntity.created(new URI(URI_BASE + tipoDesarrolloCreated.getIdTipoDesarrollo()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            tipoDesarrolloCreated.getIdTipoDesarrollo().toString()))
                    .body(tipoDesarrolloCreated);

        }
        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    httpStatus);
        }
    }


    /**
     * GET  /tipoDesarrollo : Devuelve todos los tipos de desarrollo segun el filtro de entrada.
     * @param filtroActivos Valor booleano que indicia si debemos devolver la lista filtrada por activos o no
     * @return
     *  - ResponseEntity con status 200 (OK) y body con una lista de tipos de desarrollo,
     * 	- ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es valido,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @GetMapping(value = "/tipoDesarrollo",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposDesarrollo>> getAllTiposDesarrollo(@RequestParam boolean filtroActivos) {
        try{
            log.info("[{}] {} - getAll tipoDesarrollo", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<CtTiposDesarrollo> tipoDesarrolloList = (filtroActivos)?
                    tipoDesarrolloService.getAllTipoDesarrolloFiltereActive():
                    tipoDesarrolloService.getAllTipoDesarrollo();



            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            ENTITY_NAME))
                    .body(tipoDesarrolloList);

        }
        catch (IntranetException e){
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        finally{
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }

    /**
     * PUT  /tipoDesarrollo : Actuliza un tipo de desarrollo.
     * @param tipoDesarrollo Objeto tipo de desarrollo a actualizar
     * @return
     *  - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo actualizado,
     * 	- ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es valido,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo actualizarse
     */
    @PutMapping(value = "/tipoDesarrollo",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> updateTipoDesarrollo(@RequestBody CtTiposDesarrollo tipoDesarrollo){
        try{
            log.info("[{}] {} - update tipoDesarrollo", SecurityUtils.getCurrentUserLogin(), RequestMethod.PUT);

            /* Check current user */
            Integer idCiaUsuarioModi = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioModi == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for tipoDesarrolloNew */
            CtTiposDesarrollo tipoDesarrolloNew = new CtTiposDesarrollo();
            tipoDesarrolloNew.setIdTipoDesarrollo(tipoDesarrollo.getIdTipoDesarrollo());
            tipoDesarrolloNew.setNombre(tipoDesarrollo.getNombre());
            tipoDesarrolloNew.setIdCiaUsuarioModi(idCiaUsuarioModi);

            tipoDesarrolloNew.setFechaModi(new Date(System.currentTimeMillis()));

            /* Updating tipoDesarrollo in the database */
            tipoDesarrolloService.updateTipoDesarrollo(tipoDesarrolloNew);

            /* Getting tipoDesarrolloUpdated */
            CtTiposDesarrollo tipoDesarrolloUpdated = tipoDesarrolloService.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo());

            return ResponseEntity.created(new URI(URI_BASE + tipoDesarrolloUpdated.getIdTipoDesarrollo()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            tipoDesarrolloUpdated.getIdTipoDesarrollo().toString()))
                    .body(tipoDesarrolloUpdated);

        }
        catch (IntranetException e){
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        finally{
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }

    /**
     * GET  /tipoDesarrollo/id : Devuelve el tipo de desarrollo con el id asociado.
     * @param idTipoDesarrollo Id del tipo desarrollo a obtener
     * @return
     *  - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo obtenido,
     * 	- ResponseEntity con status 400 (Bad Request) si idTipoDesarrollo no existe,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) no se pudo obtener el tipo de desarrollo
     */
    @GetMapping(value = "/tipoDesarrollo/{idTipoDesarrollo}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> getTipoDesarrollo(@PathVariable Integer idTipoDesarrollo) {
        try{
            log.info("[{}] {} - get tipoDesarrollo", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Getting tipoDesarrolloFind */
            CtTiposDesarrollo tipoDesarrolloFind = tipoDesarrolloService.getTipoDesarrolloById(idTipoDesarrollo);

            return ResponseEntity.created(new URI(URI_BASE + tipoDesarrolloFind.getIdTipoDesarrollo()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            tipoDesarrolloFind.getIdTipoDesarrollo().toString()))
                    .body(tipoDesarrolloFind);

        }
        catch (IntranetException e){
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        finally{
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }

    }

    /**
     * DELETE  /tiposDesarrollo/:id : Actualiza la fecha de baja de un tipo de desarrollo
     * @param idTipoDesarrollo Id del tipo desarrollo a borrar
     * @return
     *  - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo dado de baja,
     * 	- ResponseEntity con status 400 (Bad Request) si idTipoDesarrollo no existe,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo dar de baja el tipo de desarrollo
     */
    @DeleteMapping(value = "/tipoDesarrollo/{idTipoDesarrollo}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> dischargeTipoDesarrollo(@PathVariable Integer idTipoDesarrollo) {
        try{
            log.info("[{}] {} - discharge tipoDesarrollo", SecurityUtils.getCurrentUserLogin(), RequestMethod.DELETE);

            /* Check current user */
            Integer idCiaUsuarioBaja = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioBaja == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for tipoDesarrolloAux */
            CtTiposDesarrollo tipoDesarrolloAux = tipoDesarrolloService.getTipoDesarrolloById(idTipoDesarrollo);
            tipoDesarrolloAux.setIdCiaUsuarioBaja(idCiaUsuarioBaja);

            /* Updating tipoDesarrollo in the database */
            tipoDesarrolloService.dischargeTipodesarrollo(tipoDesarrolloAux);

            CtTiposDesarrollo tipoDesarrolloDischarged = tipoDesarrolloService.getTipoDesarrolloById(idTipoDesarrollo);

            return ResponseEntity.created(new URI(URI_BASE + tipoDesarrolloDischarged.getIdTipoDesarrollo()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            tipoDesarrolloDischarged.getIdTipoDesarrollo().toString()))
                    .body(tipoDesarrolloDischarged);

        }
        catch (IntranetException e){
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        finally{
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }


}
