package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import es.futurespace.intranet.service.mantenimiento.DomicilioEmpleadoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.ErrorConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;

/**
 * Rest Controller for Domicilios
 **/
@RestController
@CrossOrigin
@RequestMapping("/api")
public class DomiciliosEmpleadoController {

    private static final Logger log = LogManager.getLogger(DomiciliosEmpleadoController.class);
    private final DomicilioEmpleadoService domicilioEmpleadoService;
    private final DomiciliosEmpleadoRepository domiciliosEmpleadoRepository;


    @Autowired
    public DomiciliosEmpleadoController(DomicilioEmpleadoService domicilioEmpleadoService,
                                        DomiciliosEmpleadoRepository domiciliosEmpleadoRepository) {
        this.domicilioEmpleadoService = domicilioEmpleadoService;
        this.domiciliosEmpleadoRepository = domiciliosEmpleadoRepository;

    }

    /**
     * obtiene todos los domicilios
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDomiciliosEmpleado>> getAll() throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null || !SecurityUtils.isCurrentUserInRole("ROLE_ADMIN")) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<EmDomiciliosEmpleado> domicilios = domicilioEmpleadoService.getAll();
            return new ResponseEntity<>(domicilios, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * obtiene el domicilio habitual de un empleado
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_USER')")
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_OBTENERHABITUALEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DomicilioDTO> getHabitual(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        List<String> listRoles = SecurityUtils.getCurrentUser().getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toList());

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        } else if (!listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error(LogConstants.LOG_ERROR_LISTADODOMICILIOS, DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException(ErrorConstants.MSGERROR_SOLO_PUEDE_LISTAR_DOMICILIOS + ErroresEnum.UNAUTHORIZED);
        }

        try {
            DomicilioDTO domicilio = domicilioEmpleadoService.getHabitual(idCiaEmpleado);
            log.info(LogConstants.LOG_GET_DOMICILIOHABITUAL, userLoggedIn, userUidCia, DomiciliosEmpleadoController.class.getSimpleName());
            return new ResponseEntity<>(domicilio, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }


    }

    /**
     * obtiene el domicilio provisional de un empleado
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_OBTENERPROVISIONALEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DomicilioDTO> getProvisional(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        List<String> listRoles = SecurityUtils.getCurrentUser().getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toList());

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        } else if (!listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error(LogConstants.LOG_ERROR_LISTADODOMICILIOS, DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException(ErrorConstants.MSGERROR_SOLO_PUEDE_LISTAR_DOMICILIOS + ErroresEnum.UNAUTHORIZED);
        }

        try {
            DomicilioDTO domicilio = domicilioEmpleadoService.getProvisional(idCiaEmpleado);
            log.info(LogConstants.LOG_GET_DOMICILIOPROVISIONAL, userLoggedIn, userUidCia, DomiciliosEmpleadoController.class.getSimpleName());
            return new ResponseEntity<>(domicilio, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * obtiene todos los domicilios de un empleado
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @GetMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_OBTENERTODOSDOMICILIOSEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDomiciliosEmpleado>> getAllAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        List<String> listRoles = SecurityUtils.getCurrentUser().getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toList());

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        } else if (!listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error(LogConstants.LOG_ERROR_LISTADODOMICILIOS, DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException(ErrorConstants.MSGERROR_SOLO_PUEDE_LISTAR_DOMICILIOS + ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<EmDomiciliosEmpleado> domicilios = domiciliosEmpleadoRepository.getAllAdress(idCiaEmpleado);
            log.info(LogConstants.LOG_GET_TODOSDOMICILIOS, userLoggedIn, idCiaEmpleado, DomiciliosEmpleadoController.class.getSimpleName());
            return new ResponseEntity<>(domicilios, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }


    }

    /**
     * crea un nuevo domicilio
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @PostMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_CREARNUEVODOMICILIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<DomicilioDTO> newAdress(@RequestBody DomicilioDTO domicilio) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<String> listRoles = SecurityUtils.getCurrentUser().getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toList());

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        } else if (!listRoles.contains("ROLE_ADMIN") && userUidCia != domicilio.getIdCiaEmpleado().intValue()) {
            log.error(LogConstants.LOG_ERROR_LISTADODOMICILIOS, DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException(ErrorConstants.MSGERROR_SOLO_CREAR_PUEDE_CAMBIAR_DOMICILIO + ErroresEnum.UNAUTHORIZED);
        }

        try {
            domicilioEmpleadoService.newAdress(domicilio, userUidCia);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }


    }

    /**
     * actualiza un domicilio
     **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @PutMapping(value = ApiConstants.DOMICILIOSEMPLEADOCONTROLLER_ACTUALIZARDOMICILIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<DomicilioDTO> updateAdress(@RequestBody DomicilioDTO domicilio) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<String> listRoles = SecurityUtils.getCurrentUser().getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toList());

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        } else if (!listRoles.contains("ROLE_ADMIN") && userUidCia != domicilio.getIdCiaEmpleado().intValue()) {
            log.error(LogConstants.LOG_ERROR_LISTADODOMICILIOS, DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException(ErrorConstants.MSGERROR_SOLO_PUEDE_CAMBIAR_DOMICILIO + ErroresEnum.UNAUTHORIZED);
        }

        log.info(LogConstants.LOG_UPDATE_DOMICILIO, DomiciliosEmpleadoController.class.getSimpleName());

        try {
            domicilioEmpleadoService.update(domicilio, userUidCia);

            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

}
