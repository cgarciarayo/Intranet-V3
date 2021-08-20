package es.futurespace.intranet.controller.fichajes;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static es.futurespace.intranet.utils.Constants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_INFO;

@RestController
@RequestMapping("/api")
public class GestionTarjetasController {

    private static final Logger log = FsLogManager.getLogger(GestionTarjetasController.class);

    private final GestionTarjetasService gestionTarjetasService;

    @Autowired
    public GestionTarjetasController(GestionTarjetasService gestionTarjetasService) {
        this.gestionTarjetasService = gestionTarjetasService;
    }

    @GetMapping(value = "/gestionTarjetas/tarjetas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllEmployeesCards () throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + " get all employee cards. Active:{}, Origin View:{}",
                userLoggedIn, RequestMethod.GET);

        try{
            List<EmEmpleados> tarjetasEmpleados = gestionTarjetasService.getEmployeeCards();
            return new ResponseEntity<>(tarjetasEmpleados, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

}
