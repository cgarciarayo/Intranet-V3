package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * Contoller para gestionar Puestos
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
public class PuestosController {

    private final PuestosService puestosService;

    @Autowired
    public PuestosController(PuestosService puestosService) {
        this.puestosService = puestosService;
    }

    /**
     * POST  /puestos
     * Método que crea un nuevo puesto de empleado
     *
     * @param puesto Parámetro con toda la información necesaria para crear el puesto
     * @return ResponseEntity con status 201 (Created) y body del nuevo puesto
     * ResponseEntity con status 400 (Bad Request) si el puesto ya existe
     * ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo crear
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.PUESTOSCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtPuestos> createPuestos(@RequestBody CtPuestos puesto) throws IntranetException {
        return ResponseEntity.ok(puestosService.createPuesto(puesto));
    }

    /**
     * PUT  /puestos
     * Metodo que actualiza el puesto de empleado pasado por parametro
     *
     * @param puestos Parametro con la informacion del puesto a actualizar
     * @return ResponseEntity con status 200 (OK) y body del puesto actualizado
     * ResponseEntity con status 400 (Bad Request) si el puesto no es valido
     * ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo actualizar
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PUESTOSCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtPuestos> updatePuestos(@RequestBody CtPuestos puestos) throws IntranetException {
        return ResponseEntity.ok(puestosService.updatePuestos(puestos));
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PUESTOSCONTROLLER_ACTIVAR_PUESTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtPuestos> activarPuestos(@RequestBody CtPuestos puestos) throws IntranetException {
        return ResponseEntity.ok(puestosService.activarPuestos(puestos));
    }

    /**
     * GET  /puestos
     * Metodo que devuelve todos los puestos activos o totales en funcion del parametro de entrada
     *
     * @param filtroActivo Boolean indicativo de si se filtra por puestos activos (true) o todos (false)
     * @return ResponseEntity con status 200 (OK) y body con puestos activos/todos
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.PUESTOSCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtPuestos>> getPuestos(boolean filtroActivo) throws IntranetException {
        List<CtPuestos> puestos = (filtroActivo) ?
                puestosService.getAllPuestosActivos() : puestosService.getAllPuestos();

        return ResponseEntity.ok(puestos);
    }

    /**
     * DELETE  /puestos/:id
     * Metodo que borra de manera logica el puesto a partir de su id
     *
     * @param id id del puesto a borrar de manera logica
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PUESTOSCONTROLLER_BORRARPUESTOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaPuestos(@PathVariable Integer id) throws Exception {
        puestosService.bajaPuestos(id);
        return ResponseEntity.ok().build();
    }
}