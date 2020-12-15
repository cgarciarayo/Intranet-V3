package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleado.EmpleadoPorManagerService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EmpleadosPorManagerController {

    private static final Logger log = FsLogManager.getLogger(EmpleadosPorManagerController.class);

    private EmpleadoPorManagerService empleadoPorManagerService;

    @RequestMapping(value = "/empleadosManager",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllManager() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - GET roles", userLoggedIn, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmEmpleados> empleados = empleadoPorManagerService.getAllManager();
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(empleados, httpStatus);
//        }catch(IntranetException e){
//            httpStatus = HttpStatus.BAD_REQUEST;
//            return new ResponseEntity<>(httpStatus);
        } catch(Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }
}
