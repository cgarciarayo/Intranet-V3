package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.DomicilioEmpleadoService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static es.futurespace.intranet.utils.Constants.FINALLY_RESPONSE;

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
    @GetMapping(value = "/domicilios/empleado/habitual", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmDomiciliosEmpleado> getHabitual(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            EmDomiciliosEmpleado domicilio = domicilioEmpleadoService.getHabitual(idCiaEmpleado);
            return new ResponseEntity<>(domicilio, httpStatus);
        }catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
        log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
    }


    }
    /** obtiene el domicilio provisional de un empleado **/
    @GetMapping(value = "/domicilios/empleado/provisional", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmDomiciliosEmpleado> getProvisional(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

         try{
             EmDomiciliosEmpleado domicilio = domicilioEmpleadoService.getProvisional(idCiaEmpleado);
             return new ResponseEntity<>(domicilio,httpStatus);
         }catch (Exception e){
             httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
             return new ResponseEntity<>(httpStatus);
         } finally{
             log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
         }

    }

    /** obtiene todos los domicilios de un empleado **/
    @GetMapping(value = "/domicilios/empleado", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDomiciliosEmpleado>> getAllAdress(@Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException{

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            List<EmDomiciliosEmpleado> domicilios = domiciliosEmpleadoRepository.getAllAdress(idCiaEmpleado);
            return new ResponseEntity<>(domicilios,httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }



    }

    /** crea un nuevo domicilio **/
    @PostMapping(value = "/domicilios/nuevo",produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<EmDomiciliosEmpleado> newAdress(@RequestBody EmDomiciliosEmpleado domicilio) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            domicilioEmpleadoService.newAdress(domicilio);
            return new ResponseEntity<>(httpStatus);
        }catch(Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }


    }

    /** actualiza un domicilio **/
    @PutMapping(value= "/domicilios/update",produces = MediaType.APPLICATION_JSON_VALUE )
    @ResponseBody
    public ResponseEntity<EmDomiciliosEmpleado> updateAdress(@RequestBody EmDomiciliosEmpleado domicilio) throws IntranetException{

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            domicilioEmpleadoService.update(domicilio);
            return new ResponseEntity<>(httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

}
