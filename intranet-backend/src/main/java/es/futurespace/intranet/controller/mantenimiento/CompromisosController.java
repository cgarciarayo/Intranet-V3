package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.CompromisosService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

/**
 * Controller para gestionar los Compromisos
 */
@Controller
@RequestMapping("/api")
@CrossOrigin
public class CompromisosController {

	private static final Logger log = LogManager.getLogger(CompromisosController.class);

	@Autowired
	private CompromisosService compromisosService;

	private static final String URLCOMPROMISO = "/api/compromiso/";

	/**
	 * POST  /compromiso
	 * Metodo que crea un nuevo compromiso
	 * @param compromiso Parametro con toda la informacion necesaria para crear el compromiso
	 * @return ResponseEntity con status 201 (Created) y body del nuevo compromiso
	 *         ResponseEntity con status 400 (Bad Request) si el compromiso ya existe
	 *         ResponseEntity con status 500 (Internal Server Error) si el compromiso no se pudo crear
	 */
	@RequestMapping(value = "/compromiso",
			method = RequestMethod.POST,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public ResponseEntity<CtCompromisos> createCompromiso(@RequestBody CtCompromisos compromiso) {

		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		Integer idEmpleadoCia = SecurityUtils.getCurrentUserUidCia();
		HttpStatus httpStatus = HttpStatus.OK;
		log.info("[{}] {} - create compromiso", userLoggedIn, RequestMethod.POST);
		try {
			compromiso.setIdCiaUsuarioAlta(idEmpleadoCia);
			CtCompromisos retrievedCompromiso = compromisosService.createCompromiso(compromiso, userLoggedIn);
			return ResponseEntity.created(new URI(URLCOMPROMISO + retrievedCompromiso.getIdCompromiso()))
					.headers(HeaderUtil.createEntityCreationAlert(CtCompromisos.class.getName(),
							retrievedCompromiso.getIdCompromiso().toString())).body(retrievedCompromiso);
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
	 * GET  /compromiso : Devuelve todos los estados
	 */
	/**
	 * GET  api/unidadesEjecucion
	 * Metodo que devuelve las unidades de ejecucion activas o totales en funcion del parametro de entrada
	 * @param filtroActivo Boolean indicativo de si se filtra por unidades activas (true) o todas (false)
	 * @return ResponseEntity con status 200 (OK) y body con unidadEjecucion activas/todas
	 *         ResponseEntity con status 400 (Bad Request)
	 *         ResponseEntity con status 500 (Internal Server Error)
	 */
	@RequestMapping(value = "/compromiso",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	// @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public ResponseEntity<List<CtCompromisos>> getCompromisos(boolean filtroActivo) throws IntranetException {
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		log.info("[{}] {} - GET CtCompromisos", userLoggedIn, RequestMethod.GET);
		HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
		try {
			List<CtCompromisos> compromisosList;
			httpStatus = HttpStatus.OK;
			if (filtroActivo) {
				compromisosList = compromisosService.getCompromisosActiveList(userLoggedIn);
			} else {
				compromisosList = compromisosService.getAllCompromisos(userLoggedIn);
			}
			return new ResponseEntity<>(compromisosList, httpStatus);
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
	 * PUT  /compromiso
	 * Metodo que actualiza el compromiso pasado por parametro
	 * @param compromiso el compromiso a actualizar
	 * @return ResponseEntity con status 200 (OK) y body del compromiso actualizado
	 *         ResponseEntity con status 400 (Bad Request) si el compromiso no es valido
	 *         ResponseEntity con status 500 (Internal Server Error) si el compromiso no se pudo actualizar
	 */
	@RequestMapping(value = "/compromiso",
			method = RequestMethod.PUT,
			produces = MediaType.APPLICATION_JSON_VALUE)
//	@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public ResponseEntity<CtCompromisos> updateCompromiso(@RequestBody CtCompromisos compromiso) {
		String trid = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.OK;
		log.info("[{}] {} - update compromiso", trid, RequestMethod.PUT);
		try{
			CtCompromisos retrievedCompromiso = compromisosService.updateCompromiso(compromiso, trid);

			return ResponseEntity.ok()
					.headers(HeaderUtil.createEntityUpdateAlert(CtCompromisos.class.getName(), compromiso.getIdCompromiso()
							.toString())).body(retrievedCompromiso);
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
	 * GET  /compromiso/:id
	 * Metodo que devuelve un compromiso a partir del id
	 * @param id  parametro identificativo del compromiso
	 * @return ResponseEntity con status 200 (OK) y body con el compromiso
	 *         ResponseEntity con status 400 (Bad Request)
	 *         ResponseEntity con status 500 (Internal Server Error)
	 */
	@RequestMapping(value = "/compromiso/{id}",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
//	@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public ResponseEntity<CtCompromisos> getCompromisoProyecto(@PathVariable Integer id) {
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
		try {
			log.info("[{}] {} - compromisos [{}]", userLoggedIn, RequestMethod.GET, id);
			CtCompromisos compromiso = compromisosService.getCompromiso(id, userLoggedIn);
			httpStatus = HttpStatus.OK;
			return new ResponseEntity<>(compromiso, httpStatus);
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
	 * DELETE  /compromiso/:id
	 * Metodo que borra de manera logica el compromiso a partir de su id
	 * @param id id del compromiso a borrar de manera logica
	 * @return  ResponseEntity con status 200 (OK)
	 *          ResponseEntity con status 400 (Bad Request)
	 *          ResponseEntity con status 500 (Internal Server Error)
	 */
	@RequestMapping(value = "/compromiso/{id}",
			method = RequestMethod.DELETE,
			produces = MediaType.APPLICATION_JSON_VALUE)
//	@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public ResponseEntity<Void> bajaCompromiso(@PathVariable Integer id) {
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
		log.info("[{}] {} - baja compromiso id[{}]", userLoggedIn, RequestMethod.DELETE, id);
		try{
			CtCompromisos compromiso = compromisosService.bajaCompromiso(id, userLoggedIn);
			httpStatus = HttpStatus.OK;
			return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtCompromisos.class.getName(), compromiso.toString())).build();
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