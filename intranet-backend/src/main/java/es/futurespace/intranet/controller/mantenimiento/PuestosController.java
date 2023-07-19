package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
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
@Log4j2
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
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREAR_PUESTO,userLoggedIn,RequestMethod.POST);
            return ResponseEntity.ok(puestosService.createPuesto(puesto));
        }catch (Exception e){
            log.error(e.getMessage());
            throw e;
        }

    }

    /**
     * PUT  /puesto
     * Método que actualiza el puesto de empleado pasado por parámetro
     *
     * @param puestos Parámetro con la información del puesto a actualizar
     * @return ResponseEntity con status 200 (OK) y body del puesto actualizado
     * ResponseEntity con status 400 (Bad Request) si el puesto no es válido
     * ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo actualizar
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PUESTOSCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtPuestos> updatePuestos(@RequestBody CtPuestos puestos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_UPDATE_PUESTO,userLoggedIn,RequestMethod.PUT,puestos.getIdPuesto());
            return ResponseEntity.ok(puestosService.updatePuestos(puestos));
        }catch (Exception e){
            log.error(e.getMessage());
            throw e;
        }

    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PUESTOSCONTROLLER_ACTIVAR_PUESTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtPuestos> activarPuestos(@RequestBody CtPuestos puestos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_ACTIVATE_PUESTO,userLoggedIn,RequestMethod.PUT,puestos.getIdPuesto());
            return ResponseEntity.ok(puestosService.activarPuestos(puestos));
        }catch (Exception e){
            log.error(e.getMessage());
            throw e;
        }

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
    @GetMapping(value = ApiConstants.PUESTOSCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtPuestos>> getPuestos(boolean filtroActivo) throws IntranetException {
        List<CtPuestos> puestos = (filtroActivo) ?
                puestosService.getAllPuestosActivos() : puestosService.getAllPuestos();

        return ResponseEntity.ok(puestos);
    }

    /**
     * DELETE  /puestos/:id
     * Metodo que borra de manera lógica el puesto a partir de su id
     *
     * @param id id del puesto a borrar de manera logica
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.PUESTOSCONTROLLER_BORRARPUESTOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaPuestos(@PathVariable Integer id) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_BAJA_PUESTO,userLoggedIn,RequestMethod.PUT,id);
            puestosService.bajaPuestos(id);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }
}