package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.ContactosService;
import es.futurespace.intranet.entity.mantenimiento.Contacto;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.net.URI;
import java.util.List;


@CrossOrigin
@RestController
@RequestMapping("/api")
public class ContactoController {

	private static final Logger log = LogManager.getLogger(ContactoController.class);
	private static final String URI = "/api/contactos/";

	@Autowired
	ContactosService contactosService;

	@RequestMapping(value = "/contactos",
			method = RequestMethod.POST,
			produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
	public ResponseEntity<Contacto> createContacto(@RequestBody Contacto contacto) throws IntranetException {
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.OK;
		log.info("[{}] {} - create contacto", userLoggedIn, RequestMethod.POST);
		try {
			Contacto retrievedContactos = contactosService.createContacto(contacto);

			return ResponseEntity.created(new URI(URI + contacto.getId()))
					.headers(HeaderUtil.createEntityCreationAlert(Contacto.class.getName(),""))
					.body(retrievedContactos);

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
	
	@RequestMapping(value = "/contactos",
			method = RequestMethod.PUT,
			produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
	public ResponseEntity<Contacto> updateContacto(@RequestBody Contacto contacto) throws IntranetException {
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.OK;
		log.info("[{}] {} - update contacto", userLoggedIn, RequestMethod.POST);
		try {
			Contacto retrievedContactos = contactosService.updateContacto(contacto);

			return ResponseEntity.created(new URI(URI + contacto.getId()))
					.headers(HeaderUtil.createEntityCreationAlert(Contacto.class.getName(),""))
					.body(retrievedContactos);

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
	 * GET /contacto : get all the contacto.
	 *
	 * @return the ResponseEntity with status 200 (OK) and the list of
	 *         contacto in body
	 */
	@RequestMapping(value = "/contactos",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
    public ResponseEntity<List<Contacto>> getAllContacto() throws IntranetException{
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		log.info("[{}] {} - all Contactos", userLoggedIn, RequestMethod.GET);
		List<Contacto> resultList;
		HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
		try{
			resultList = contactosService.getAllContactos();

			httpStatus = HttpStatus.OK;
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

	@RequestMapping(value = "/contactos/{id}",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN+"')")
	public ResponseEntity<Contacto> getContacto (@PathVariable Integer id) {
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
		try {
			log.info("[{}] {} - get Contacto [{}]", userLoggedIn, RequestMethod.GET, id);
			Contacto contacto = contactosService.getContacto(id);
			httpStatus = HttpStatus.OK;
			return new ResponseEntity<>(contacto, httpStatus);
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

	@RequestMapping(value = "/contactos/{id}",
			method= RequestMethod.DELETE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
	public ResponseEntity<Void> bajaContactos(@PathVariable Integer id){
		String userLoggedIn = SecurityUtils.getCurrentUserLogin();
		HttpStatus httpStatus = HttpStatus.OK;
		log.info("[{}] {} - baja Contactos id[{}]", userLoggedIn, RequestMethod.DELETE, id);
		try {
			contactosService.borrarContacto(id);
			return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(Contacto.class.getName(), "")).build();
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
