package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.UnidadesEjecucionService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

/**
 * REST controller for managing UnidadesEjecucion.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin
public class UnidadesEjecucionController {

    private static final Logger log = FsLogManager.getLogger(UnidadesEjecucionController.class);

    @Autowired
    private UnidadesEjecucionService unidadesEjecucionService;


	/**
	 * POST  /unidadesEjecucion :Create new Unidad de Ejecucion
	 * @param unidadEjecucion --> type of Unidad de Ejecucion to create
     * @return ResponseEntity with status 201 (Created) + body of the new unidad de ejecucion, or
     *         ResponseEntity with status 400 (Bad Request) if the unidad de ejecucion already exists
     *         ResponseEntity with status 500 (Internal Server Error)  if the unidad de ejecucion couldn't be created
     * @throws URISyntaxException if the Location URI syntax is incorrect
	 */
	@RequestMapping(value = "/unidadesEjecucion",
			method= RequestMethod.POST,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
	public ResponseEntity<CtUnidadesEjecucion> createUnidadEjecucion(@RequestBody CtUnidadesEjecucion unidadEjecucion) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idEmpleadoCia = SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - create unidadEjecucion", userLoggedIn, RequestMethod.POST);
        try {
            unidadEjecucion.setIdCiaUsuarioAlta(idEmpleadoCia);
            CtUnidadesEjecucion retrievedUnidadEjecucion = unidadesEjecucionService.createUnidadEjecucion(unidadEjecucion, userLoggedIn);
            return ResponseEntity.created(new URI("/api/unidadesEjecucion/" + retrievedUnidadEjecucion.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(CtUnidadesEjecucion.class.getName(),
                            retrievedUnidadEjecucion.getId().toString())).body(retrievedUnidadEjecucion);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }


    /**
     * PUT  /unidadesEjecucion :Update Unidad de Ejecucion
     * @param unidadEjecucion --> type of Unidad de Ejecucion to be  updated
     * @return ResponseEntity with status 200 (OK) + body of the updated unidad de ejecucion, or
     *         ResponseEntity with status 400 (Bad Request) if the unidad de ejecucion wasn't valid
     *         ResponseEntity with status 500 (Internal Server Error) if the unidad de ejecucion couldn't be updated
     * @throws URISyntaxException if the Location URI syntax is incorrect
     */
    @RequestMapping(value = "/unidadesEjecucion",
            method= RequestMethod.PUT,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtUnidadesEjecucion> updateUnidadEjecucion (@RequestBody CtUnidadesEjecucion unidadEjecucion) {
        String trid = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - update unidadEjecucion", trid, RequestMethod.PUT);
        try{
            CtUnidadesEjecucion retrievedUnidadEjecucion = unidadesEjecucionService.updateUnidadEjecucion(unidadEjecucion, trid);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(CtUnidadesEjecucion.class.getName(), unidadEjecucion.getId()
                            .toString())).body(retrievedUnidadEjecucion);
        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", trid, httpStatus);
        }
    }


    /**
     * GET  api/unidadesEjecucion Get Unidades Ejecucion activas or not
     *
     * @return ResponseEntity object with status 200 (OK) +  body the unidadEjecución activas/inactivas
     *         ResponseEntity with status 400 (Bad Request) or
     *         ResponseEntity with status 500 (Internal Server Error)
     */

    @RequestMapping(value = "/unidadesEjecucion",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<List<UnidadesEjecucionDTO>> searchUnidadesActivas(boolean filtroActivo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - GET unidadesEjecucion", userLoggedIn, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        List<UnidadesEjecucionDTO> unidadesEjecucionDTOList;
        try {
            if (filtroActivo) {
                List<CtUnidadesEjecucion> unidadesEjecucion =
                        unidadesEjecucionService.getUnidadesEjecucionActivasList(userLoggedIn);
                unidadesEjecucionDTOList = unidadesEjecucionService.setEmpleados(unidadesEjecucion,userLoggedIn);
                httpStatus = HttpStatus.OK;

                return new ResponseEntity<>(unidadesEjecucionDTOList, httpStatus);
            } else {
                List<CtUnidadesEjecucion> unidadesEjecucionList =
                        unidadesEjecucionService.getAllUnidadesEjecucionNoPage(userLoggedIn);
                unidadesEjecucionDTOList = unidadesEjecucionService.setEmpleados(unidadesEjecucionList,userLoggedIn);
                httpStatus = HttpStatus.OK;
                return new ResponseEntity<>(unidadesEjecucionDTOList,httpStatus);
            }
        }catch(IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return new ResponseEntity<>(httpStatus);
        } catch(Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * DELETE  /unidadesEjecucion/:id Delete Unidad de Ejecución by Id
     *
     * @param id of the Unidad de Ejecución to be deleted
     * @return  ResponseEntity with status 200 (OK)
     *          ResponseEntity with status 400 (Bad Request) or
     *          ResponseEntity with status 500 (Internal Server Error)
     */
	@RequestMapping(value = "/unidadesEjecucion/{id}",
		method= RequestMethod.DELETE,
		produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
	public ResponseEntity<Void> deleteUnidadEjecucion(@PathVariable Integer id){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info("[{}] {} - baja unidadEjecucion id[{}]", userLoggedIn, RequestMethod.DELETE, id);
	    try{
            CtUnidadesEjecucion unidadEjecucion = unidadesEjecucionService.deleteUnidadEjecucion(id, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtUnidadesEjecucion.class.getName(), unidadEjecucion.toString())).build();
        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }
}