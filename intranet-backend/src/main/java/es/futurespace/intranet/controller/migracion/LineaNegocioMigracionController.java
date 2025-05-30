package es.futurespace.intranet.controller.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.migracion.LineaNegocioMigracionService;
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
 * Controlador utilizado para la migración de las líneas de negocio al dataverso.
 * Maneja las peticiones relacionadas con operaciones CRUD sobre la tabla CT_LINEAS_NEGOCIO
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class LineaNegocioMigracionController {

    private  final LineaNegocioMigracionService lineaNegocioMigracionService;

    @Autowired
    public LineaNegocioMigracionController(LineaNegocioMigracionService lineaNegocioMigracionService) {
        this.lineaNegocioMigracionService = lineaNegocioMigracionService;
    }

    /**
     * Responde a las peticiones de búsqueda de líneas de negocio
     * @return una serie de líneas de negocio estructuradas en páginas
     */
    @GetMapping(path = "/migracion/lineas-negocio", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtLineasNegocio>> getLineasNegocio(){
        List<CtLineasNegocio> lineas = lineaNegocioMigracionService.findAll();
        return new ResponseEntity<>(lineas, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/lineas-negocio/fechaIdAlta", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtLineasNegocio>> getLineasNegocio(@RequestParam Integer id, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha) throws IntranetException{
        List<CtLineasNegocio> lineas = this.lineaNegocioMigracionService.findByFechaAltaAndIdCiaUsuarioAlta(fecha,id);
        return new ResponseEntity<>(lineas, HttpStatus.OK);
    }


    @GetMapping(path = "/migracion/lineas-negocio/byFecha", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtLineasNegocio>> getByFecha(@RequestParam(required = false)  @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaModi, @RequestParam(required = false)  @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaAlta){
        List<CtLineasNegocio> lineas = lineaNegocioMigracionService.findByFecha(fechaModi, fechaAlta);
        return new ResponseEntity<>(lineas, HttpStatus.OK);
    }


    @GetMapping(path = "/migracion/lineas-negocio/byUnidadEjecucion", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtLineasNegocio>> getLineasNegocioByUnidadEjecucion(@RequestParam Integer idUnidadEjecucion){
        List<CtLineasNegocio> lineas = lineaNegocioMigracionService.findByUnidadEjecucion(idUnidadEjecucion);
        return new ResponseEntity<>(lineas, HttpStatus.OK);
    }

    /**
     * Responde a las peticiones de creación de líneas de negocio
     * @param entity la nueva línea de negocio que va a ser creada
     * @return la nueva línea de negocio una vez creada
     * @throws IntranetException en caso de que no se encuentre el usuario logueado
     */
    @PostMapping(path = "/migracion/lineas-negocio", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtLineasNegocio> createLineaNegocio(@RequestBody CtLineasNegocio entity) throws IntranetException {
        Integer idUsuarioCreate = SecurityUtils.getCurrentUserUidCia();
        CtLineasNegocio nuevaLinea = lineaNegocioMigracionService.create(entity, idUsuarioCreate);
        return  new ResponseEntity<>(nuevaLinea, HttpStatus.CREATED);
    }

    @GetMapping(path = "/migracion/lineas-negocio/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public  ResponseEntity<CtLineasNegocio> getLineaNegocio(@PathVariable Integer id) throws IntranetException{
        CtLineasNegocio linea = lineaNegocioMigracionService.findById(id);
        return  new ResponseEntity<>(linea, HttpStatus.OK);
    }

    @PutMapping(path = "/migracion/lineas-negocio/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtLineasNegocio> putLineaNegocio(@PathVariable Integer id, @RequestBody CtLineasNegocio entity) throws IntranetException {
        Integer idUsuarioMod = SecurityUtils.getCurrentUserUidCia();
        CtLineasNegocio nuevaLinea = lineaNegocioMigracionService.update(id, entity, idUsuarioMod);
        return  new ResponseEntity<>(nuevaLinea, HttpStatus.OK);
    }

    @PutMapping(path = "/migracion/lineas-negocio/modFechaIdAlta", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtLineasNegocio>> putLineaNegocio(@RequestParam Integer id, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestBody CtLineasNegocio entity) throws IntranetException {
        Integer idUsuarioMod = SecurityUtils.getCurrentUserUidCia();
        List<CtLineasNegocio> nuevaLinea = this.lineaNegocioMigracionService.updateByIdAndFecha(idUsuarioMod, id, fecha, entity);
        return  new ResponseEntity<>(nuevaLinea, HttpStatus.OK);
    }

    @PatchMapping(path = "/migracion/lineas-negocio/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtLineasNegocio> patchLineaNegocio(@PathVariable Integer id, @RequestBody Map<String, Object> entity) throws IntranetException, JsonMappingException {
        Integer idUsuarioMod = SecurityUtils.getCurrentUserUidCia();
        CtLineasNegocio nuevaLinea = lineaNegocioMigracionService.patch(id, entity, idUsuarioMod);
        return  new ResponseEntity<>(nuevaLinea, HttpStatus.OK);
    }


}
