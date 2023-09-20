package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.LineasNegocioService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller para gestionar las unidades de ejecución
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class LineasNegocioController {

    private final LineasNegocioService lineasNegocioService;

    @Autowired
    public LineasNegocioController(LineasNegocioService lineasNegocioService) {
        this.lineasNegocioService = lineasNegocioService;
    }

    /**
     * GET /lineasNegocio
     * Obtiene todas las líneas de ejecución
     *
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.LINEASNEGOCIOCONTROLLER_GETLINEASNEGOCIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtLineasNegocio>> getAllLineasNegocio(@RequestParam("unidadEjecucion") Integer unidadEjecucion)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        log.info(LogConstants.LOG_GET_LINEASNEGOCIO, userLoggedIn, RequestMethod.GET);

        List<CtLineasNegocio> lineasNegocio = lineasNegocioService.getAllLineasNegocio(unidadEjecucion);
        return new ResponseEntity<>(lineasNegocio, HttpStatus.OK);
    }

}