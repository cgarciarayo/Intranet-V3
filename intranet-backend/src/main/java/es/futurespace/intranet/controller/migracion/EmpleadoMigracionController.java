package es.futurespace.intranet.controller.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.migracion.EmpleadoMigracionService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Controlador utilizado para la migración al dataverso.
 * Maneja las peticiones relacionadas con las operaciones CRUD sobre empleados.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class EmpleadoMigracionController {

    private final EmpleadoMigracionService empleadoMigracionService;

    @Autowired
    public EmpleadoMigracionController(EmpleadoMigracionService empleadoMigracionService) {
        this.empleadoMigracionService = empleadoMigracionService;
    }

    /**
     * Endpoint de recogida múltiple de empleados
     * @param p objeto de paginación, contiene el inicio y tamaño de la página
     * @return una serie de empleados en una página
     */
    @GetMapping(path = "/migracion/empleados", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmEmpleados>> getEmpleados(
            Pageable p) {
        Page<EmEmpleados> empleados = empleadoMigracionService.findAll(p);
        return new ResponseEntity<>(empleados, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/empleados/byFecha/{fechaAlta}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmEmpleados>> getByFechaAlta(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaAlta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<EmEmpleados> empleados = empleadoMigracionService.findByFechaAltaDesde(fechaAlta, pageable);
        return new ResponseEntity<>(empleados, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/empleados/byFechaModi/{fechaModi}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmEmpleados>> getByFechaModi(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaModi,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<EmEmpleados> empleados = empleadoMigracionService.findByFechaModiDesde(fechaModi, pageable);
        return new ResponseEntity<>(empleados, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/empleados/byFechaAltaOrModi/{fecha}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmEmpleados>> getByFechaAltaOrModi(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "1000") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("idEmpleado").ascending());
        Page<EmEmpleados> empleados = empleadoMigracionService.findByFechaAltaDesdeOrFechaModiDesde(fecha, pageable);
        return ResponseEntity.ok(empleados);
    }

    @GetMapping(path = "/migracion/empleados/byPuesto", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getByPuesto(@RequestParam Integer idPuesto) {
        List<EmEmpleados> empleados = empleadoMigracionService.findByPuesto(idPuesto);
        return new ResponseEntity<>(empleados, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/empleados/byUnidadEjecucion", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getByUnidadEjecucion(@RequestParam Integer idUnidadEjecucion) {
        List<EmEmpleados> empleados = empleadoMigracionService.findByUnidadEjecucion(idUnidadEjecucion);
        return new ResponseEntity<>(empleados, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/empleados/byEmail", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> getByEmail(@RequestParam String email) throws IntranetException {
        EmEmpleados empleados = empleadoMigracionService.findByEmail(email);
        return new ResponseEntity<>(empleados, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/empleados/byNombre", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getByNombre(@RequestParam String nombre) {
        List<EmEmpleados> empleados = empleadoMigracionService.findByNombre(nombre);
        return new ResponseEntity<>(empleados, HttpStatus.OK);
    }

    /**
     * Endpoint de creación de empleado
     * @param entity empleado a crear
     * @return el empleado después de la creación
     */
    @PostMapping(path = "/migracion/empleados", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> createEmpleado(@RequestBody EmEmpleados entity) throws IntranetException {
        Integer usuarioAlta = SecurityUtils.getCurrentUserUidCia();
        EmEmpleados empleado = empleadoMigracionService.create(entity, usuarioAlta);
        return new ResponseEntity<>(empleado, HttpStatus.OK);
    }

    /**
     * Endpoint de búsqueda de un empleado por el idCia
     * @param id el idCia del empleado
     * @return el empleado con el idCia especificado
     * @throws IntranetException lanza esta excepción en caso de que no exista el empleado
     */
    @GetMapping(path = "/migracion/empleados/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> getEmpleadoCia(@PathVariable Long id) throws IntranetException {
        EmEmpleados empleado = empleadoMigracionService.findById(id);

        return new ResponseEntity<>(empleado, HttpStatus.OK);
    }

    /**
     * Endpoint de reemplazo de un empleado
     * @param id el idCia del empleado
     * @param entity el nuevo empleado
     * @return el empleado después de reemplazarlo
     * @throws IntranetException lanza esta excepción si no se encuentra el empleado
     */
    @PutMapping(path = "/migracion/empleados/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> updateEmpleado(@PathVariable Long id,
                                                        @RequestBody EmEmpleados entity) throws IntranetException {
        Integer usuarioModi = SecurityUtils.getCurrentUserUidCia();
        EmEmpleados empleado = empleadoMigracionService.update(id, entity, usuarioModi);
        return new ResponseEntity<>(empleado, HttpStatus.OK);
    }

    /**
     * Endpoint de edición parcial del un empleado
     * @param id el idCia del empleado
     * @param entity los campos que cambian en la petición
     * @return el empleado una vez cambiado
     * @throws IntranetException Lanza esta excepción si no existe el empleado
     * @throws JsonMappingException Lanza esta excepción si se intenta cambiar un campo que no existe
     */
    @PatchMapping(path = "/migracion/empleados/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> patchEmpleado(@PathVariable Long id,
                                                      @RequestBody Map<String, Object> entity) throws IntranetException, JsonMappingException {
        Integer usuarioModi = SecurityUtils.getCurrentUserUidCia();
        EmEmpleados empleado = empleadoMigracionService.patch(id, entity, usuarioModi);
        return new ResponseEntity<>(empleado, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/empleados/porIdAndFechas/{idCiaEmpleado}/{fechaInicio}/{fechaFin}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmEmpleados>> getByIdAndFechas(
            @PathVariable Integer idCiaEmpleado,
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaInicio,
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<EmEmpleados> empleados = empleadoMigracionService.findByIdAndFechaAltaBetween(idCiaEmpleado, fechaInicio, fechaFin, pageable);
        return new ResponseEntity<>(empleados, HttpStatus.OK);
    }

    @PatchMapping(path = "/migracion/empleados/{idCiaUsuarioAlta}/{fechaModi}",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> patchEmpleadoPorIdUsuarioAlta(
            @PathVariable Integer idCiaUsuarioAlta,
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaModi,
            @RequestBody EmEmpleados cambios) throws Exception {

        EmEmpleados actualizado = empleadoMigracionService.patchEmpleado(idCiaUsuarioAlta, fechaModi, cambios);
        return new ResponseEntity<>(actualizado, HttpStatus.OK);
    }

}
