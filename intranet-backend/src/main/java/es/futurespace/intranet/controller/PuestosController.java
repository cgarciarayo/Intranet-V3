package es.futurespace.intranet.controller;

import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.repository.query.Param;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/**
 * REST controller for managing Puestos.
 */
@RestController
@RequestMapping("/api")
public class PuestosController {

	private static final Logger log = FsLogManager.getLogger(PuestosController.class);

	/**
	 * POST  /puestos : Create a new puesto de empleados.
	 *
	 * @param puestos the puesto to create
	 * @return the ResponseEntity with status 201 (Created) and with body the new puesto,
	 * or with status 400 (Bad Request) if the puesto has already an ID
	 */
	@CrossOrigin(origins = "localhost:8081")
	@PostMapping(value = "/authentication")
	// @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
	public void createPuestos(@Param("username") String user, @Param("password") String pass){

		System.out.println(user);
	}

}