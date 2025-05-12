package es.futurespace.intranet.controller.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.migracion.EstadoProyectoMigracionService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * El controlador utilizado en la migración al dataverso de la tabla CT_ESTADOS_PROYECTO
 * Responde a las llamadas GET, POST, PUT y PATCH para este recurso
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class EstadoProyectoMigracionController {

    private final EstadoProyectoMigracionService estadoProyectoMigracionService;

    @Autowired
    public EstadoProyectoMigracionController(EstadoProyectoMigracionService estadoProyectoMigracionService) {
        this.estadoProyectoMigracionService = estadoProyectoMigracionService;
    }

    /**
     * Búsqueda de varios registros al mismo tiempo.
     * @param fechaModi la fecha de modificación mínima para los registros devueltos.
     * @param fechaAlta la fecha de creación mínima para los registros devueltos.
     * @return Una lista con los estados de proyecto que cumplen los filtros establecidos.
     */
    @GetMapping(path = "/migracion/estados-proyecto", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtEstadosProyecto>> getEstadosProyecto(@RequestParam(required = false)  @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaModi,
                                                                      @RequestParam(required = false)  @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaAlta){
        List<CtEstadosProyecto> estadosProyecto = estadoProyectoMigracionService.findAll(fechaModi, fechaAlta);
        return new ResponseEntity<>(estadosProyecto, HttpStatus.OK);
    }

    /**
     * Creación de un nuevo estado de proyecto
     * @param estadoProyecto el nuevo estado
     * @return El nuevo estado una vez creado
     * @throws IntranetException en caso de que no se pueda obtener el usuario logueado
     */
    @PostMapping(path = "/migracion/estados-proyecto", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosProyecto> createEstadoProyecto(@RequestBody CtEstadosProyecto estadoProyecto) throws IntranetException {
        Integer idUsuarioCreate = SecurityUtils.getCurrentUserUidCia();
        CtEstadosProyecto nuevoEstado = estadoProyectoMigracionService.create(estadoProyecto, idUsuarioCreate);
        return new ResponseEntity<>(nuevoEstado, HttpStatus.CREATED);
    }

    /**
     * Busca un estado de proyecto a partir de su id
     * @param id el id del estado de proyecto buscado
     * @return el estado de proyecto con el id especificado
     * @throws IntranetException en caso de que no se encuentre un estado de proyecto
     */
    @GetMapping(path = "/migracion/estados-proyecto/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosProyecto> getEstadoProyectoId(@PathVariable Integer id) throws IntranetException {
        CtEstadosProyecto nuevoEstado = estadoProyectoMigracionService.findById(id);
        return new ResponseEntity<>(nuevoEstado, HttpStatus.OK);
    }

    /**
     * Modifica un estado de proyecto con un id específico, reemplazándolo por completo
     * @param id el id del estado modificado
     * @param estado el nuevo valor
     * @return el estado de proyecto una vez realizados los cambios
     * @throws IntranetException en caso de que no se encuentre el registro a partir del id o si no se encuentra el usuario logueado
     */
    @PutMapping(path = "/migracion/estados-proyecto/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes =  MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosProyecto> updateEstadoProyecto (@PathVariable Integer id, @RequestBody CtEstadosProyecto estado) throws IntranetException {
        Integer idUsuarioMod = SecurityUtils.getCurrentUserUidCia();
        CtEstadosProyecto nuevoEstado = estadoProyectoMigracionService.update(id, estado, idUsuarioMod);
        return new ResponseEntity<>(nuevoEstado, HttpStatus.OK);
    }

    /**
     * Modifica un estado de proyecto, permitiendo modificar solo campos específicos.
     * @param id el id del estado de proyecto que va a ser modificado
     * @param partialEntity un mapa con los campos que van a ser modificados y su valor
     * @return el estado de proyecto una vez modificado.
     * @throws IntranetException en caso de que no se encuentre el registro con el id o en caso de que no se encuentre el usuario logueado.
     * @throws JsonMappingException en caso de que se intente modificar un campo que no existe
     */
    @PatchMapping(path = "/migracion/estados-proyecto/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes =  MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosProyecto> updateEstadoProyecto (@PathVariable Integer id, @RequestBody Map<String, Object> partialEntity) throws IntranetException, JsonMappingException {
        Integer idUsuarioMod = SecurityUtils.getCurrentUserUidCia();
        CtEstadosProyecto nuevoEstado = estadoProyectoMigracionService.patch(id, partialEntity, idUsuarioMod);
        return new ResponseEntity<>(nuevoEstado, HttpStatus.OK);
    }








}
