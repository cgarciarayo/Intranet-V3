package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CompromisosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.repository.mantenimiento.CompromisoRepository;
import es.futurespace.intranet.security.SecurityUtils;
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
import java.sql.Date;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/api")
@CrossOrigin
public class CompromisosController {

	private static final Logger log = LogManager.getLogger(CompromisosController.class);


	public static final String COMPROMISORESOURCE_ENTITY_NAME = "";
	public static final String COMPROMISORESOURCE_ERROR_KEY_DESCRIPCION_MISSING = "";
	public static final String COMPROMISORESOURCE_ERROR_MESSAGE_DESCRIPCION_MISSING = "";
	public static final String COMPROMISORESOURCE_ERROR_KEY_DESCRIPCION_EXISTS = "";
	public static final String COMPROMISORESOURCE_ERROR_KEY_MISSING_ID_AND_DESCRIPCION_FIELD = "";
	public static final String COMPROMISORESOURCE_ERROR_MESSAGE_DESCRIPCION_EXISTS = "";
	public static final String COMPROMISORESOURCE_ERROR_MESSAGE_MISSING_ID_AND_DESCRIPCION_FIELD = "";

	@Autowired
	private CompromisoRepository compromisoRepository;

	/*Constantes de clase: Aqui van espacios, guiones, expresiones regulares, logs que se repitan etc*/
	private static final String URLCOMPROMISO = "/api/compromiso/";

	/**
	 * POST  /compromiso :Crear un nuevo compromiso
	 *
	 * @param compromiso
	 */
	@RequestMapping(value = "/compromiso",
			method = RequestMethod.POST,
			produces = MediaType.APPLICATION_JSON_VALUE)
	// @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public ResponseEntity<CtCompromisos> createCompromiso(@RequestBody CtCompromisos compromiso) throws URISyntaxException {

		try {
			CompromisosOnStartupCache compromisoCache = CompromisosOnStartupCache.getInstance();

			if (compromiso.getNombre() == null)
				return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(COMPROMISORESOURCE_ENTITY_NAME, COMPROMISORESOURCE_ERROR_KEY_DESCRIPCION_MISSING, COMPROMISORESOURCE_ERROR_MESSAGE_DESCRIPCION_MISSING)).body(null);

			CtCompromisos compromisoAuxDos = compromisoCache.getCompromisoByDesc(compromiso.getNombre());

			if ((compromisoAuxDos == null) || (compromisoAuxDos.getFechaBaja() != null)) {

				compromiso.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
				CtCompromisos result = compromisoRepository.save(compromiso);

				compromisoCache.reconfigure();

				return ResponseEntity.created(new URI(URLCOMPROMISO + result.getIdCompromiso()))
						.headers(HeaderUtil.createEntityCreationAlert(COMPROMISORESOURCE_ENTITY_NAME, result.getIdCompromiso().toString()))
						.body(result);
			} else {
				return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
						(COMPROMISORESOURCE_ENTITY_NAME, COMPROMISORESOURCE_ERROR_KEY_DESCRIPCION_EXISTS, COMPROMISORESOURCE_ERROR_MESSAGE_DESCRIPCION_EXISTS)).body(null);
			}
		} catch (Exception e) {
			log.error("Exception - {} Throw returning 500", e.getMessage());
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}

	}

	/**
	 * GET  /compromiso : Devuelve todos los estados
	 */
	@RequestMapping(value = "/compromiso",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	// @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public List<CtCompromisos> getAllCompromisos() {
		CompromisosOnStartupCache compromisoCache = CompromisosOnStartupCache.getInstance();

		return compromisoCache.getAllCompromiso();
	}

	/**
	 * PUT  /compromiso : Actualizar estados
	 */
	@RequestMapping(value = "/compromiso",
			method = RequestMethod.PUT,
			produces = MediaType.APPLICATION_JSON_VALUE)
//	@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public ResponseEntity<CtCompromisos> updateCompromiso(@RequestBody CtCompromisos compromiso) throws URISyntaxException {

		try {
			CompromisosOnStartupCache compromisoCache = CompromisosOnStartupCache.getInstance();
			if (compromiso.getNombre() == null)
				return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(COMPROMISORESOURCE_ENTITY_NAME, COMPROMISORESOURCE_ERROR_KEY_MISSING_ID_AND_DESCRIPCION_FIELD, COMPROMISORESOURCE_ERROR_MESSAGE_MISSING_ID_AND_DESCRIPCION_FIELD)).body(null);

			CtCompromisos compromisoAuxDos = compromisoCache.getCompromisoByDesc(compromiso.getNombre());

			if (compromisoAuxDos == null) {
				compromiso.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

				CtCompromisos result = compromisoRepository.save(compromiso);
				compromisoCache.reconfigure();

				return ResponseEntity.created(new URI(URLCOMPROMISO + result.getIdCompromiso()))
						.headers(HeaderUtil.createEntityCreationAlert(COMPROMISORESOURCE_ENTITY_NAME, result.getIdCompromiso().toString()))
						.body(result);
			} else {
				return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
						(COMPROMISORESOURCE_ENTITY_NAME, COMPROMISORESOURCE_ERROR_KEY_DESCRIPCION_EXISTS, COMPROMISORESOURCE_ERROR_MESSAGE_DESCRIPCION_EXISTS)).body(null);
			}
		} catch (Exception e) {
			log.error("Exception - {} Throw returning 500", e.getMessage());
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}

	}

	/**
	 * GET  /compromiso/:id :Devuelve un estado
	 */
	@RequestMapping(value = "/compromiso/{id}",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
//	@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public ResponseEntity<CtCompromisos> getCompromisoProyecto(@PathVariable Integer id) {
		CompromisosOnStartupCache compromisoCache = CompromisosOnStartupCache.getInstance();
		CtCompromisos compromisoAux = compromisoCache.getCompromisoById(id);
		return Optional.ofNullable(compromisoAux)
				.map(result -> new ResponseEntity<>(
						result,
						HttpStatus.OK))
				.orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
	}

	/**
	 * DELETE  /compromiso/:id : actualizar la fecha de baja
	 */
	@RequestMapping(value = "/compromiso/{id}",
			method = RequestMethod.DELETE,
			produces = MediaType.APPLICATION_JSON_VALUE)
//	@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
	public ResponseEntity<Void> bajaCompromiso(@PathVariable Integer id) {

		try {
			CompromisosOnStartupCache compromisoCache = CompromisosOnStartupCache.getInstance();
			CtCompromisos compromisoAux = compromisoCache.getCompromisoById(id);
			compromisoAux.setFechaBaja(new Date(System.currentTimeMillis()));

			compromisoAux.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

			compromisoRepository.save(compromisoAux);
			compromisoCache.reconfigure();

			return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(COMPROMISORESOURCE_ENTITY_NAME, id.toString())).build();
		} catch (Exception e) {
			log.error("Exception - {} Throw returning 500", e.getMessage());
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
}