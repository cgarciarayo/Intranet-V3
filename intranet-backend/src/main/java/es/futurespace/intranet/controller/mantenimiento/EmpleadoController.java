package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.*;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.repository.UserRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * REST controller for managing Empleado.
 */
@RestController
@RequestMapping("/api")
public class EmpleadoController {

    private static final Logger log = FsLogManager.getLogger(EmpleadoController.class);

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * GET  /empleados/email/:email : get the "idEmpleadoCia" empleado.
     *
     * @return the ResponseEntity with status 200 (OK) and with body the empleado, or with status 404 (Not Found)
     */
    @RequestMapping(value = "/empleados/logeado",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')")
    public ResponseEntity<Empleado> getEmpleadoLogeado() {
        User user = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
        // si el login que le llega no es el mismo que es usuario logeuado no te permite el acceso
        if (user == null) {
            return null;
        }
        log.debug("REST request to Empleado get Logeado");
        Empleado empleado = empleadoRepository.findByEmailAndActive(user.getEmail());
        return Optional.ofNullable(empleado)
                .map(result -> new ResponseEntity<>(
                        result,
                        HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

}