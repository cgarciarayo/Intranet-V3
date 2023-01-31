package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.DomicilioEmpleadoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;

/**
 * Rest Controller for Domicilios
 **/
@RestController
@CrossOrigin
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class DomiciliosEmpleadoController {

    private final DomicilioEmpleadoService domicilioEmpleadoService;

    @Autowired
    public DomiciliosEmpleadoController(DomicilioEmpleadoService domicilioEmpleadoService) {
        this.domicilioEmpleadoService = domicilioEmpleadoService;
    }

    /**
     * obtiene todos los domicilios
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDomiciliosEmpleado>> getAll() throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            List<EmDomiciliosEmpleado> domicilios = domicilioEmpleadoService.getAll();
            return new ResponseEntity<>(domicilios, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(EmDomiciliosEmpleado.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * obtiene el domicilio habitual de un empleado
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_USER')")
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DomicilioDTO> getHabitual(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_GET_DOMICILIOHABITUAL, userLogin, DomiciliosEmpleadoController.class.getSimpleName());

            DomicilioDTO domicilio = domicilioEmpleadoService.getHabitual(idCiaEmpleado);
            return new ResponseEntity<>(domicilio, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(DomicilioDTO.class, idCiaEmpleado);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }


    }

    /**
     * obtiene el domicilio provisional de un empleado
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DomicilioDTO> getProvisional(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            DomicilioDTO domicilio = domicilioEmpleadoService.getProvisional(idCiaEmpleado);
            log.info(LogConstants.LOG_GET_DOMICILIOPROVISIONAL, userLogin, DomiciliosEmpleadoController.class.getSimpleName());
            return new ResponseEntity<>(domicilio, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(DomicilioDTO.class, idCiaEmpleado);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }

    }

    /**
     * crea un nuevo domicilio
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @PostMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Void> newAdress(@RequestBody DomicilioDTO domicilio) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            domicilioEmpleadoService.guardarDomicilio(domicilio, userUidCia);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(DomicilioDTO.class, domicilio);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }

    /**
     * actualiza un domicilio
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @PutMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Void> updateAdress(@RequestBody DomicilioDTO domicilio) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_UPDATE_DOMICILIO, DomiciliosEmpleadoController.class.getSimpleName());

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            domicilioEmpleadoService.update(domicilio, userUidCia);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(DomicilioDTO.class, domicilio);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, HttpStatus.OK);
        }
    }
}
