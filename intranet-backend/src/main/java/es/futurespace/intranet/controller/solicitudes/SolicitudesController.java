package es.futurespace.intranet.controller.solicitudes;


import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.solicitudes.SolicitudesService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SolicitudesController {

    private static final Logger log = LogManager.getLogger(SolicitudesController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";

    private final SolicitudesService solicitudesService;

    public SolicitudesController(SolicitudesService solicitudesService) {
        this.solicitudesService = solicitudesService;
    }

    @GetMapping(value = "/solicitudes/sobreesfuerzo/validacion",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDiasSobreesfuerzo>> getSolicitudesSobreesfuerzoValidacion() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} -  Get overexertion request for validation",
                userLoggedIn, RequestMethod.GET);

        try{
            List<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = solicitudesService.getSolicitudesSobreesfuerzoPendienteValidar();
            return new ResponseEntity<>(solicitudesSobreesfuerzoValidacion, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
}
