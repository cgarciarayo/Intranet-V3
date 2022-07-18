package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.DomicilioEmpleadoService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.Constants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_ADMIN;

/**
 * Rest Controller for Domicilios
 * **/
@RestController
@CrossOrigin
@RequestMapping("/api")
public class DomiciliosEmpleadoController {

    private static final Logger log = LogManager.getLogger(DomiciliosEmpleadoController.class);
    private final DomicilioEmpleadoService domicilioEmpleadoService;
    private final DomiciliosEmpleadoRepository domiciliosEmpleadoRepository;


    @Autowired
    public DomiciliosEmpleadoController(DomicilioEmpleadoService domicilioEmpleadoService,
                                        DomiciliosEmpleadoRepository domiciliosEmpleadoRepository){
        this.domicilioEmpleadoService = domicilioEmpleadoService;
        this.domiciliosEmpleadoRepository = domiciliosEmpleadoRepository;

    }
    /** obtiene todos los domicilios **/
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = "/domicilios", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDomiciliosEmpleado>> getAll() throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<EmDomiciliosEmpleado> domicilios = domicilioEmpleadoService.getAll();
            return new ResponseEntity<>(domicilios,httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
        log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
     }
    }

    /** obtiene el domicilio habitual de un empleado **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @GetMapping(value = "/domicilios/empleado/habitual", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DomicilioDTO> getHabitual(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        String listRoles = SecurityUtils.getCurrentUser().getRoles().stream()
                .map(r -> r.getNombre()).collect(Collectors.joining(","));

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }else if(listRoles.contains("ROLE_USER") && !listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error("Solo puede listar los domicilios el dueño del mismo o un ADMIN, Lanzando {}", DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException("Solo listar los domicilios el dueño del los mismos o un ADMIN " + ErroresEnum.UNAUTHORIZED);
        }

            try{
            DomicilioDTO domicilio = domicilioEmpleadoService.getHabitual(idCiaEmpleado);
            log.info("[{}] GET - domicilio habitual de empleado con id=[{}]. Lanzando {}", userLoggedIn, userUidCia, DomiciliosEmpleadoController.class.getSimpleName());
            return new ResponseEntity<>(domicilio, httpStatus);
        }catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
        log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
    }


    }
    /** obtiene el domicilio provisional de un empleado **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @GetMapping(value = "/domicilios/empleado/provisional", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DomicilioDTO> getProvisional(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        String listRoles = SecurityUtils.getCurrentUser().getRoles().stream()
                .map(r -> r.getNombre()).collect(Collectors.joining(","));

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }else if(listRoles.contains("ROLE_USER") && !listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error("Solo puede listar los domicilios el dueño del mismo o un ADMIN, Lanzando {}", DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException("Solo puede listar los domicilios el dueño del los mismos o un ADMIN " + ErroresEnum.UNAUTHORIZED);
        }

         try{
             DomicilioDTO domicilio = domicilioEmpleadoService.getProvisional(idCiaEmpleado);
             log.info("[{}] GET - domicilio provisional de empleado con id=[{}]. Lanzando {}", userLoggedIn, userUidCia, DomiciliosEmpleadoController.class.getSimpleName());
             return new ResponseEntity<>(domicilio,httpStatus);
         }catch (Exception e){
             httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
             return new ResponseEntity<>(httpStatus);
         } finally{
             log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
         }

    }

    /** obtiene todos los domicilios de un empleado **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @GetMapping(value = "/domicilios/empleado", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDomiciliosEmpleado>> getAllAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException{

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        String listRoles = SecurityUtils.getCurrentUser().getRoles().stream()
                .map(r -> r.getNombre()).collect(Collectors.joining(","));

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }else if(listRoles.contains("ROLE_USER") && !listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()){
            log.error("Solo puede listar los domicilios el dueño del mismo o un ADMIN, Lanzando {}", DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException("Solo listar los domicilios el dueño del los mismos o un ADMIN "+ ErroresEnum.UNAUTHORIZED);
        }

        try{
            List<EmDomiciliosEmpleado> domicilios = domiciliosEmpleadoRepository.getAllAdress(idCiaEmpleado);
            log.info("[{}] GET - obteniendo domicilios de empleado con id[{}]. Lanzando {}", userLoggedIn, idCiaEmpleado, DomiciliosEmpleadoController.class.getSimpleName());
            return new ResponseEntity<>(domicilios,httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }



    }

    /** crea un nuevo domicilio **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @PostMapping(value = "/domicilios/nuevo",produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<DomicilioDTO> newAdress(@RequestBody DomicilioDTO domicilio) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String listRoles = SecurityUtils.getCurrentUser().getRoles().stream()
                .map(r -> r.getNombre()).collect(Collectors.joining(","));

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }else if(listRoles.contains("ROLE_USER") && !listRoles.contains("ROLE_ADMIN") && userUidCia != domicilio.getIdCiaEmpleado().intValue()){
            log.error("Solo puede crear el domicilio el dueño del mismo o un ADMIN, Lanzando {}", DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException("Solo crear cambiar el domicilio el dueño del mismo o un ADMIN "+ ErroresEnum.UNAUTHORIZED);
        }

        try{
            domicilioEmpleadoService.newAdress(domicilio, userUidCia);
            return new ResponseEntity<>(httpStatus);
        }catch(Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }


    }

    /** actualiza un domicilio **/
    @PreAuthorize("hasRole('ROLE_ADMIN')  OR hasRole('ROLE_USER')")
    @PutMapping(value= "/domicilios/update",produces = MediaType.APPLICATION_JSON_VALUE )
    @ResponseBody
    public ResponseEntity<DomicilioDTO> updateAdress(@RequestBody DomicilioDTO domicilio) throws IntranetException{

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String listRoles = SecurityUtils.getCurrentUser().getRoles().stream()
                            .map(r -> r.getNombre()).collect(Collectors.joining(","));

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }else if(listRoles.contains("ROLE_USER") && !listRoles.contains("ROLE_ADMIN") && userUidCia != domicilio.getIdCiaEmpleado().intValue()){
            log.error("Solo puede cambiar el domicilio el dueño del mismo o un ADMIN, Lanzando {}", DomiciliosEmpleadoController.class.getSimpleName());
            throw new IntranetException("Solo puede cambiar el domicilio el dueño del mismo o un ADMIN "+ ErroresEnum.UNAUTHORIZED);
        }

        log.info("UPDATE - domicilio. Lanzando {}", DomiciliosEmpleadoController.class.getSimpleName());

        try{
            domicilioEmpleadoService.update(domicilio, userUidCia);

            return new ResponseEntity<>(httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

}
