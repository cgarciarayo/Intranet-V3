package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TipoCalculoRentabilidadService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping(ApiConstants.API_PATH)
public class TipoRentabilidadController {

    private final TipoCalculoRentabilidadService tipoRentabilidadService;

    @Autowired
    public TipoRentabilidadController(TipoCalculoRentabilidadService tipoRentabilidadService) {
        this.tipoRentabilidadService = tipoRentabilidadService;
    }


    /**
     * GET  /tipoDesarrollo : Devuelve todos los tipos de desarrollo segun el filtro de entrada.
     *
     * @param filtroActivos Valor booleano que indicia si debemos devolver la lista filtrada por activos o no
     * @return - ResponseEntity con status 200 (OK) y body con una lista de tipos de desarrollo,
     * - ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es valido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @GetMapping(value = ApiConstants.TIPORENTABILIDADCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTipoCalculoRentabilidad>> getAllTiposDesarrollo() throws IntranetException {
        return ResponseEntity.ok(tipoRentabilidadService.getAllTipoCalculoRentabilidad());
    }
}
