package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.service.ia.IaImputacionesProyectoApiService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class IaImputacionesProyectoApiController {

    @Autowired
    private IaImputacionesProyectoApiService imputacionesProyectosService;

    //GET http://localhost:8080/api/imputacionesProyectosApi?page=0&size=2
    @GetMapping("/imputacionesProyectosApi")
    public Page<IaImputacionesProyectos> getImputacionesPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size) {
        return imputacionesProyectosService.getAll(page, size);
    }

    @GetMapping("/imputacionesProyectosApi/{id}")
    public IaImputacionesProyectos getImputacionesProyectosId(@PathVariable Integer id){
        return imputacionesProyectosService.getID(id);
    }
    //Get por idCiaValidador, por fechaAlta

    @GetMapping("/imputacionesProyectosApi/usuarioAlta/{id}")
    public List<IaImputacionesProyectos> getUsuarioAltaId(@PathVariable Integer id){
        return imputacionesProyectosService.getUsuarioAlta(id);
    }

    @GetMapping("/imputacionesProyectosApi/idCiaValidador/{id}")
    public Page<IaImputacionesProyectos> getCiaValidador(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size){
        return imputacionesProyectosService.getIdCiaValidador(id, page, size);
    }

    @GetMapping("/imputacionesProyectosApi/fechaAlta/{fecha}")
    public Page<IaImputacionesProyectos> getFechaAlta(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return imputacionesProyectosService.getFechaAlta(fecha, page, size);
    }

    @PutMapping("/imputacionesProyectosApi/updateIdPeriodoImputacion/{id}")
    public ResponseEntity<IaImputacionesProyectos> actualizarPeriodoImputacion(@PathVariable Integer id,
                                                                               @RequestBody Map<String, Integer> body) {
        Integer nuevoId = body.get("idPeriodoImputacion");
        IaImputacionesProyectos actualizado = imputacionesProyectosService.actualizarIdPeriodoImputacion(id, nuevoId);
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/imputacionesProyectosApi/updateIdProyecto/{id}")
    public ResponseEntity<IaImputacionesProyectos> actualizarProyecto(@PathVariable Integer id,
                                                                      @RequestBody Map<String, Integer> body){
        Integer nuevoId = body.get("idProyecto");
        IaImputacionesProyectos actualizado = imputacionesProyectosService.actualizarIdProyecto(id, nuevoId);
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/imputacionesProyectosApi/updateObservaciones/{id}")
    public ResponseEntity<IaImputacionesProyectos> actualizarObservaciones(@PathVariable Integer id,
                                                                           @RequestBody Map<String, String> body){
        String nuevaObservacion = body.get("observaciones");
        IaImputacionesProyectos actualizado = imputacionesProyectosService.actualizarObservaciones(id, nuevaObservacion);
        return ResponseEntity.ok(actualizado);
    }

    /*
    Estos tres metodos no modifican el campo puesto que el campo no se puede modificar por la estructura de la bbdd
    y sus relaciones, se quedan comentados por si en un futuro fueran necesarios.

    @PutMapping("/imputacionesProyectosApi/updateFechaAlta/{id}")
    public ResponseEntity<IaImputacionesProyectos> actualizarFechaAlta(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {

        try {
            String fechaStr = body.get("fechaAlta");
            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date nuevaFecha = formato.parse(fechaStr);

            IaImputacionesProyectos actualizado = imputacionesProyectosService.actualizarFechaAlta(id, nuevaFecha);
            return ResponseEntity.ok(actualizado);

        } catch (ParseException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PutMapping("/imputacionesProyectosApi/updateIdCiaUsuarioAlta/{id}")
    public ResponseEntity<IaImputacionesProyectos> actualizarIdCiaUsuarioAlta(@PathVariable Integer id,
                                                                              @RequestBody Map<String, Integer> body){
        Integer nuevoId = body.get("idCiaUsuarioAlta");
        IaImputacionesProyectos actualizado = imputacionesProyectosService.actualizarIdCiaUsuarioAlta(id, nuevoId);
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/imputacionesProyectosApi/updateFechaModi/{id}")
    public ResponseEntity<IaImputacionesProyectos> actualizarFechaModi(@PathVariable Integer id,
                                                                       @RequestBody Map<String, String> body){

        try {
            String fechaStr = body.get("fechaModi");
            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date nuevaFecha = formato.parse(fechaStr);

            IaImputacionesProyectos actualizado = imputacionesProyectosService.actualizarFechaModi(id, nuevaFecha);
            return ResponseEntity.ok(actualizado);

        } catch (ParseException e) {
            return ResponseEntity.badRequest().body(null);
        }

    }
    */

    @PutMapping("/imputacionesProyectosApi/updateIdCiaUsuarioModi/{id}")
    public ResponseEntity<IaImputacionesProyectos> actualizarIdCiaUsuarioModi(@PathVariable Integer id,
                                                                              @RequestBody Map<String, Integer> body){
        Integer nuevoId = body.get("idCiaUsuarioModi");
        IaImputacionesProyectos actualizado = imputacionesProyectosService.actualizarIdCiaUsuarioModi(id, nuevoId);
        return ResponseEntity.ok(actualizado);
    }

    @PostMapping("/imputacionesProyectosApi/create")
    public ResponseEntity<IaImputacionesProyectos> crearImputacionProyecto(
            @RequestBody IaImputacionesProyectos ia) {

        IaImputacionesProyectos nueva = imputacionesProyectosService.crearImputacion(ia);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }
}
