package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.rentabilidad.CtTipoCalculoRentabilidadDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TipoCalculoRentabilidadService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class TipoRentabilidadController {

    private final TipoCalculoRentabilidadService tipoRentabilidadService;

    @Autowired
    public TipoRentabilidadController(TipoCalculoRentabilidadService tipoRentabilidadService) {
        this.tipoRentabilidadService = tipoRentabilidadService;
    }


    /**
     * GET  /tipoDesarrollo : Devuelve todos los tipos de desarrollo segun el filtro de entrada.
     *
     * @param idProyecto identificador del proyecto
     * @return - ResponseEntity con status 200 (OK) y body con una lista de tipos de rentbailidad,
     * - ResponseEntity con status 400 (Bad Request) si rentbailidad no es valido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @GetMapping(value = ApiConstants.TIPORENTABILIDADCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTipoCalculoRentabilidadDTO>> getAllTipoCalculoRentabilidad(@PathVariable Integer idProyecto)
            throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);
        try {
            log.info(LogConstants.LOG_GET_ALLTIPORENTABILIDAD,userLogin, RequestMethod.GET);
            return ResponseEntity.ok(tipoRentabilidadService.getAllTipoCalculoRentabilidad(idProyecto));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /**
     * Devuelve todos los tipos de desarrollo segun el filtro de entrada para la pestaña planning.
     * @param idProyecto
     * @return
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.TIPORENTABILIDADCONTROLLER_PLANNING_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTipoCalculoRentabilidadDTO>> getAllTipoCalculoRentabilidadPlanning(@PathVariable Integer idProyecto)
            throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);
        try {
            log.info(LogConstants.LOG_GET_ALLTIPORENTABILIDAD,userLogin, RequestMethod.GET);
            return ResponseEntity.ok(tipoRentabilidadService.getAllTipoCalculoRentabilidad(idProyecto));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }
}
