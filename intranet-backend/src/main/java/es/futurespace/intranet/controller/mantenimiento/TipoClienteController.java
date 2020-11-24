package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoClienteOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.TipoClienteService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * REST controller for managing TipoCliente.
 */
@CrossOrigin // para dejar acceder a mi API
@RestController
@RequestMapping("/api")
public class TipoClienteController {

    private static final Logger log = LogManager.getLogger(TipoClienteController.class);

    @Autowired
    private TipoClienteService tipoClienteService;

    /**
     * POST /TipoCliente : Create a new TipoCliente.
     *
     * @param tipoCliente
     *            the tipoCliente to create
     * @return the ResponseEntity with status 201 (Created) and with body the
     *         new tipoCliente, or with status 400 (Bad Request) if the
     *         tipoCliente has already an ID
     * @throws URISyntaxException
     *             if the Location URI syntax is incorrect
     */
    @PostMapping(value = "/tiposCliente",
                produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTipoCliente> createTipoCliente(@RequestBody CtTipoCliente tipoCliente) {
        Integer idEmpleadoCia = SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - create tiposCliente", SecurityUtils.getCurrentUserLogin(), RequestMethod.POST);
        try{
            log.debug("REST request to save tipoCliente : {}", tipoCliente);
            CtTipoCliente tipoClienteNew= new CtTipoCliente();
            if(idEmpleadoCia== null){
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            tipoClienteNew.setNombre(tipoCliente.getNombre());
            tipoClienteNew.setIdCiaUsuarioAlta(idEmpleadoCia);

            tipoClienteService.createTipoCliente(tipoClienteNew);

            CtTipoCliente retrievedTipoCliente = tipoClienteService.findTipoclienteByName(tipoCliente.getNombre());
            return ResponseEntity.created(new URI("/api/tiposCliente/" + retrievedTipoCliente.getIdTiposCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert("TiposCliente", retrievedTipoCliente.getIdTiposCliente().toString()))
                    .body(retrievedTipoCliente);
        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", SecurityUtils.getCurrentUserLogin(), httpStatus);
        }
    }

    /**
     * PUT /tipoCliente : Updates an existing tipoCliente.
     *
     * @param tipoCliente
     *            the tipoCliente to update
     * @return the ResponseEntity with status 200 (OK) and with body the updated
     *         tipoCliente, or with status 400 (Bad Request) if the tipoCliente
     *         is not valid, or with status 500 (Internal Server Error) if the
     *         tipoCliente couldnt be updated
     * @throws URISyntaxException
     *             if the Location URI syntax is incorrect
     */
    @PutMapping(value = "/tiposCliente",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTipoCliente> updateTipoCliente(@RequestBody CtTipoCliente tipoCliente)
            throws URISyntaxException {
        try {
            Integer idEmpleadoCia = SecurityUtils.getCurrentUserUidCia();
            if (idEmpleadoCia == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            log.debug("REST request to update tipoCliente : {}", tipoCliente);
            CtTipoCliente tipoClienteNew = new CtTipoCliente();
            tipoClienteNew.setIdTiposCliente(tipoCliente.getIdTiposCliente());
            tipoClienteNew.setNombre(tipoCliente.getNombre());
            tipoClienteNew.setIdCiaUsuarioModificacion(idEmpleadoCia);
            tipoClienteNew.setFechaModificacion(new Date(System.currentTimeMillis()));

            tipoClienteService.updateTipoCliente(tipoClienteNew);
            CtTipoCliente result = tipoClienteService.findTipoclienteById(tipoCliente.getIdTiposCliente());
            return ResponseEntity.created(new URI("/api/tipoCliente/" + result.getIdTiposCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            "CtTiposCliente",
                            result.getIdTiposCliente().toString()))
                    .body(result);
        }catch (IntranetException e){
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
     * GET /tipoCliente : get all the tipoCliente.
     *
     * @return the ResponseEntity with status 200 (OK) and the list of
     *         tipoCliente in body
     */
    @GetMapping(value = "/tiposCliente",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL+  ","+ AuthoritiesConstants.DIRECTOR+"')")
    public ResponseEntity<List<CtTipoCliente>> getAlltipoCliente( @RequestParam boolean filtroActivo) {
        try{
            log.info("[{}] {} - getAll tipoCliente", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            List<CtTipoCliente> tipoClienteList = (filtroActivo)?
                    tipoClienteService.getTipoClienteFiltereActive():
                    tipoClienteService.getAllTipoCliente();
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            "CtTiposCliente"))
                    .body(tipoClienteList);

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
     * GET  /tipoCliente/id : Devuelve el tipo de desarrollo con el id asociado.
     * @param idTipoCliente Id del tipo desarrollo a obtener
     * @return
     *  - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo obtenido,
     * 	- ResponseEntity con status 400 (Bad Request) si idTipoDesarrollo no existe,
     * 	- ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * 	- ResponseEntity con status 500 (Internal Server Error) no se pudo obtener el tipo de desarrollo
     */
    @GetMapping(value = "/tipoCliente/{idTipoCliente}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTipoCliente> getTipoCliente(@PathVariable Integer idTipoCliente) {
        try {
            log.info("[{}] {} - get tipoCliente", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Getting tipoDesarrolloFind */
            CtTipoCliente tipoClienteFind = tipoClienteService.findTipoclienteById(idTipoCliente);

            return ResponseEntity.created(new URI("/api/tipoDesarrollo/" + tipoClienteFind.getIdTiposCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            "CtTipoCliente",
                            tipoClienteFind.getIdTiposCliente().toString()))
                    .body(tipoClienteFind);

        } catch (IntranetException e) {
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }


        /**
         * DELETE /tipoCliente/:id : delete the "id" tipoCliente.
         *
         * @param idTipoCliente
         *            the id of the tipoCliente to delete
         * @return the ResponseEntity with status 200 (OK)
         */
    @DeleteMapping(value = "/tiposCliente/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTipoCliente> deleteTipoCliente(@PathVariable Integer idTipoCliente){
        try{
            log.info("[{}] {} - discharge tipoCliente", SecurityUtils.getCurrentUserLogin(), RequestMethod.DELETE);

            /* Check current user */
            Integer idCiaUsuarioBaja = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioBaja == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for tipoDesarrolloAux */
            CtTipoCliente tipoClienteAux = tipoClienteService.findTipoclienteById(idTipoCliente);
            tipoClienteAux.setIdCiaUsuarioBaja(idCiaUsuarioBaja);

            /* Updating tipoDesarrollo in the database */
            tipoClienteService.bajaTipoCliente(tipoClienteAux);

            CtTipoCliente tipoClienteDischarged = tipoClienteService.findTipoclienteById(idTipoCliente);

            return ResponseEntity.created(new URI("/api/tiposCliente/" + tipoClienteDischarged.getIdTiposCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            "CtTiposDesarrollo",
                            tipoClienteDischarged.getIdTiposCliente().toString()))
                    .body(tipoClienteDischarged);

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
