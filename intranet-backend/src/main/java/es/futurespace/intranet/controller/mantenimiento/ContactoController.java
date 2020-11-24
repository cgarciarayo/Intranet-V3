package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.utils.definitions.IntranetGlobalDefinitions;
import es.futurespace.intranet.entity.User;
import es.futurespace.intranet.entity.mantenimiento.Contacto;
import es.futurespace.intranet.repository.UserRepository;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.ContactoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

@CrossOrigin//para dejar acceder a mi API
@RestController
@RequestMapping("/api")
public class ContactoController {

	private static final Logger log = LogManager.getLogger(ContactoController.class);

	@Autowired
	private ContactoRepository contactoRepository;
	
	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private UserRepository userRepository;

	/**
	 * POST /Contacto : Create a new Contacto.
	 *
	 * @param contacto
	 *            the contacto to create
	 * @return the ResponseEntity with status 201 (Created) and with body the
	 *         new Contacto, or with status 400 (Bad Request) if the contacto
	 *         has already an ID
	 * @throws URISyntaxException
	 *             if the Location URI syntax is incorrect
	 */
	
	@RequestMapping(value = "/contactos",
			method = RequestMethod.POST,
			produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
	public ResponseEntity<Contacto> createContacto(@RequestBody Contacto contacto) throws URISyntaxException {
		log.debug("REST request to save contacto : {}", contacto);
		try {
            User user = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
            if (user == null) {
                return null;
            }
			contacto.setUsuAlta(user.getLogin());
		}catch (Exception e){
			log.info(e.getMessage());
		}
			contacto.setFechAlta(new Date(System.currentTimeMillis()));
			
			Contacto result = contactoRepository.save(contacto);

			return ResponseEntity.created(new URI("/api/contactos/" + result.getId()))
					.headers(HeaderUtil.createEntityCreationAlert(IntranetGlobalDefinitions.CONTACTORESOURCE_ENTITY_NAME, result.getId().toString())).body(result);
	}
	
	@RequestMapping(value = "/contactos",
			method = RequestMethod.PUT,
			produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
	public ResponseEntity<Contacto> updateContacto(@RequestBody Contacto contacto)
			throws URISyntaxException {
		log.debug("REST request to update Contacto : {}", contacto);

		Contacto contactoList = contactoRepository.getOne(contacto.getId());
		if ((contactoList == null)) {
            log.debug(" Llamando a create en put");
			return createContacto(contacto);
		}
			contacto.setFechAlta(contactoList.getFechAlta());
			contacto.setUsuAlta(contactoList.getUsuAlta());
			contacto.setFmodi(new Date(System.currentTimeMillis()));
			try {
                User user = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
                if (user == null) {
                    return null;
                }
				contacto.setUsuModi(user.getLogin());
			}catch (Exception e){
				log.info(e.getMessage());
			}
			Contacto result = contactoRepository.save(contacto);
			return ResponseEntity.ok()
					.headers(HeaderUtil.createEntityUpdateAlert(IntranetGlobalDefinitions.CONTACTORESOURCE_ENTITY_NAME, contacto.getId().toString()))
					.body(result);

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
    public List<Contacto> getAllContacto() {
        log.debug("REST: ContactoResource.getAllContacto.");
		return contactoRepository.findAll();
	}

	/**
	 * GET /contacto : get all the contacto.
	 *
	 * @return the ResponseEntity with status 200 (OK) and the list of
	 *         contacto in body
	 */
	@RequestMapping(value = "/contactos/Lazy",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
    public List<Contacto> getAllContactoLazy() {
        return contactoRepository.findAllLazySummarized();
	}
	
	/**
	 * GET /contacto/:id : get the "id" contacto.
	 *
	 * @param id
	 *  EL id de el contacto que se desea obtener
	 * @return the ResponseEntity with status 200 (OK) and with body the
	 *         contacto, or with status 404 (Not Found)
	 */
	@RequestMapping(value = "/contactos/{id}",
			method = RequestMethod.GET,
			produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
	public ResponseEntity<Contacto> getContacto(@PathVariable Long id) {
		log.debug("REST request to get contacto : {}", id);
		Contacto contacto = contactoRepository.getOne(id);
		return Optional.ofNullable(contacto).map(result -> new ResponseEntity<>(result, HttpStatus.OK))
				.orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
	}
	
	/**
	 * DELETE /contacto/:id : delete the "id" contacto.
	 *
     * @param id the id of the contacto to delete
	 * @return the ResponseEntity with status 200 (OK)
	 */
	@RequestMapping(value = "/contactos/{id}",
			method = RequestMethod.DELETE,
			produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
	public ResponseEntity<Void> deleteContacto(@PathVariable Long id) {
		log.debug("REST request to delete contacto : {}", id);
        User user = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
        if (user == null) {
            return null;
        }
		//contacto.setIdCiaUsuarioModi(user.getLogin());
		contactoRepository.deleteById(id);
		return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(IntranetGlobalDefinitions.CONTACTORESOURCE_ENTITY_NAME, id.toString())).build();
	}
}
