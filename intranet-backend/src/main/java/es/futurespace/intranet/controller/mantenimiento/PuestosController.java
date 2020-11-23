package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;


/**
 * REST controller for managing Puestos.
 */
@RestController
@RequestMapping("/api")
public class PuestosController {

	private static final Logger log = FsLogManager.getLogger(PuestosController.class);

	@Autowired
	private PuestosService puestosService;

	/**
	 * POST  /puestos : Create a new puesto de empleados.
	 *
	 * @param puestos the puesto to create
	 * @return the ResponseEntity with status 201 (Created) and with body the new puesto,
	 * or with status 400 (Bad Request) if the puesto has already an ID
	 */
	@RequestMapping(value = "/puestos",
			method= RequestMethod.POST,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
	public ResponseEntity<CtPuestos> createPuestos(@RequestBody CtPuestos puestos){
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.OK;
		log.info("[{}] {} - create puestos", userLoggedIn, RequestMethod.POST);
		try {
			CtPuestos retrievedPuestos = puestosService.createPuestos(puestos, userLoggedIn);

			return ResponseEntity.created(new URI("/api/puestos/" + retrievedPuestos.getIdPuesto()))
					.headers(HeaderUtil.createEntityCreationAlert(CtPuestos.class.getName(), retrievedPuestos.getIdPuesto().toString()))
					.body(retrievedPuestos);

		} catch (IntranetException e){
			httpStatus = HttpStatus.BAD_REQUEST;
			return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
					(e.getEntityName(), e.getErrorKey(),
							e.getDefaultMessage())).body(null);
		} catch (Exception e){
			httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
			return new ResponseEntity<>(httpStatus);
		} finally{
			log.info("[{}] Response {}", userLoggedIn, httpStatus);
		}
	}

	/**
	 * PUT  /puestos : Updates an existing puestos.
	 *
	 * @param puestos the puestos to update
	 * @return the ResponseEntity with status 200 (OK) and with body the updated puestos,
	 * or with status 400 (Bad Request) if the puestos is not valid,
	 * or with status 500 (Internal Server Error) if the puestos couldnt be updated
	 * @throws URISyntaxException if the Location URI syntax is incorrect
	 */
	@RequestMapping(value = "/puestos",
			method = RequestMethod.PUT,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
	public ResponseEntity<CtPuestos> updatePuestos(@RequestBody CtPuestos puestos) throws URISyntaxException {
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.OK;
		log.info("[{}] {} - update puestos", userLoggedIn, RequestMethod.POST);
		try {
			CtPuestos result = puestosService.updatePuestos(puestos, userLoggedIn);
			return ResponseEntity.ok()
					.headers(HeaderUtil.createEntityUpdateAlert(CtPuestos.class.getName(), puestos.getIdPuesto().toString()))
					.body(result);
		} catch (IntranetException e){
			httpStatus = HttpStatus.BAD_REQUEST;
			return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
					(e.getEntityName(), e.getErrorKey(),
							e.getDefaultMessage())).body(null);
		} catch (Exception e){
			httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
			return new ResponseEntity<>(httpStatus);
		} finally {
			log.info("[{}] Response {}", userLoggedIn, httpStatus);
		}
	}

	/**
	 * GET  /puestos : get all the puestos.
	 *
	 * @return the ResponseEntity with status 200 (OK) and the list of puestos in body
	 */
	@RequestMapping(value = "/puestos",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN+"')")
	public ResponseEntity<List<CtPuestos>> getPuestos(boolean filtroActivo) {
		long startTime = System.currentTimeMillis();
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		log.info("[{}] {} - all puestos", userLoggedIn, RequestMethod.GET);
		List<CtPuestos> resultList = new ArrayList<>();
		HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
		try{
			if(filtroActivo){
				resultList = puestosService.getPuestosActivosList(userLoggedIn);
			}else{
				resultList = puestosService.getAllPuestos(userLoggedIn);
			}
			httpStatus = HttpStatus.OK;
			log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis()-startTime);
			return new ResponseEntity<>(resultList,HttpStatus.OK);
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
	 * GET  /puestos/:id : get the "id" puestos.
	 *
	 * @param id the id of the CtPuestos to retrieve
	 * @return ResponseEntity object with status 200 (OK) and with body the CtPuestos,
	 * with status 400 (Bad Request), or with status 500 (Internal Server Error)
	 */
	@RequestMapping(value = "/puestos/{id}",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN+"')")
	public ResponseEntity<CtPuestos> getPuestos(@PathVariable Long id) {
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
		try {
			log.info("[{}] {} - puestos [{}]", userLoggedIn, RequestMethod.GET, id);
			CtPuestos puestos = puestosService.getPuestos(id, userLoggedIn);
			httpStatus = HttpStatus.OK;
			return new ResponseEntity<>(puestos, httpStatus);
		} catch (IntranetException e){
			httpStatus = HttpStatus.BAD_REQUEST;
			return new ResponseEntity<>(httpStatus);
		} catch (Exception e){
			httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
			return new ResponseEntity<>(httpStatus);
		} finally{
			log.info("[{}] Response {}", userLoggedIn, httpStatus);
		}
	}

	/**
	 * DELETE  /puestos/:id : set fBaja in the puestos.
	 *
	 * @param id the id of the puestos to set fBaja
	 * @return the ResponseEntity with status 200 (OK)
	 */
	@RequestMapping(value = "/puestos/{id}",
			method= RequestMethod.DELETE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
	public ResponseEntity<Void> bajaPuestos(@PathVariable Long id){
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.OK;
		log.info("[{}] {} - baja puestos id[{}]", userLoggedIn, RequestMethod.DELETE, id);
		try {
			CtPuestos result = puestosService.bajaPuestos(id, userLoggedIn);
			return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtPuestos.class.getName(), result.toString())).build();
		} catch (IntranetException e){
			httpStatus = HttpStatus.BAD_REQUEST;
			return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
					(e.getEntityName(), e.getErrorKey(),
							e.getDefaultMessage())).body(null);
		} catch (Exception e){
			httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
			return new ResponseEntity<>(httpStatus);
		} finally {
			log.info("[{}] Response {}", userLoggedIn, httpStatus);
		}
	}

}