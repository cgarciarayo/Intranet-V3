package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.DomicilioEmpleadoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Rest Controller for Domicilios
 **/
@RestController
@CrossOrigin
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class DomiciliosEmpleadoController {

    private final DomicilioEmpleadoService domicilioEmpleadoService;

    public DomiciliosEmpleadoController(DomicilioEmpleadoService domicilioEmpleadoService) {
        this.domicilioEmpleadoService = domicilioEmpleadoService;
    }

    /**
     * obtiene todos los domicilios
     **/
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDomiciliosEmpleado>> getAll() throws IntranetException {
        List<EmDomiciliosEmpleado> domicilios = domicilioEmpleadoService.getAll();
        return new ResponseEntity<>(domicilios, HttpStatus.OK);
    }

    /**
     * obtiene el domicilio habitual de un empleado
     **/
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DomicilioDTO> getHabitual(@Param("idCiaEmpleado") Integer idCiaEmpleado,@RequestParam Integer userLogged) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_DOMICILIOHABITUAL, userLogin, RequestMethod.GET, idCiaEmpleado, DomiciliosEmpleadoController.class.getSimpleName());
            DomicilioDTO domicilio = domicilioEmpleadoService.getHabitual(idCiaEmpleado);

            return new ResponseEntity<>(domicilio, HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * obtiene el domicilio provisional de un empleado
     **/
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DomicilioDTO> getProvisional(@Param("idCiaEmpleado") Integer idCiaEmpleado,@RequestParam Integer userLogged) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            DomicilioDTO domicilio = domicilioEmpleadoService.getProvisional(idCiaEmpleado);
            log.info(LogConstants.LOG_GET_DOMICILIOPROVISIONAL, userLogin, RequestMethod.GET, idCiaEmpleado, DomiciliosEmpleadoController.class.getSimpleName());
            return new ResponseEntity<>(domicilio, HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * crea un nuevo domicilio
     **/
    @PostMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> newAddress(@RequestBody DomicilioDTO domicilio,@RequestParam Integer userLogged) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LogConstants.LOG_CREATE_DOMICILIO, userLogin, RequestMethod.POST);
            domicilioEmpleadoService.guardarDomicilio(domicilio, userUidCia);
            return new ResponseEntity<>(HttpStatus.OK);

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * actualiza un domicilio
     **/
    @PutMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> updateAddress(@RequestBody DomicilioDTO domicilio,@RequestParam Integer userLogged) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LogConstants.LOG_UPDATE_DOMICILIO, userLogin, RequestMethod.PUT, DomiciliosEmpleadoController.class.getSimpleName());
            domicilioEmpleadoService.update(domicilio, userUidCia);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}