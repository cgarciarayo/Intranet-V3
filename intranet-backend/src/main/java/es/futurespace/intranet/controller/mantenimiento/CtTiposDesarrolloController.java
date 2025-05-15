package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.service.mantenimiento.CtTiposDesarrolloService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class CtTiposDesarrolloController {

    @Autowired
    private CtTiposDesarrolloService tds;

    ///GETS///
    @GetMapping("/tiposDesarrollo")
    public Page<CtTiposDesarrollo> getAll(@RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "2") int size){
        return tds.getAll(page, size);
    }

    @GetMapping("/tiposDesarrollo/{id}")
    public CtTiposDesarrollo getTiposDesarrolloId(@PathVariable Integer id){
        return tds.getID(id);
    }

    @GetMapping("/tiposDesarrolloFecha/{fecha}")
    public Page<CtTiposDesarrollo> getTiposFecha(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size){
        return tds.getFechaAlta(fecha, page, size);
    }

    @GetMapping("/tiposDesarrolloUsuario/{id}")
    public Page<CtTiposDesarrollo> getTiposUsuario(@PathVariable Integer id,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "2") int size){
        return tds.getIdCiaUsuario(id, page, size);
    }

    @GetMapping("/tiposDesarrollo/filtro")
    public Page<CtTiposDesarrollo> getPorEmpleadoYFechasPaginado(
            @RequestParam Integer idCiaEmpleado,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaAlta,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaBaja,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return tds.buscarPorEmpleadoYFechasPaginado(idCiaEmpleado, fechaAlta, fechaBaja, pageable);
    }

    @GetMapping("/tiposDesarrollo/fechaModi")
    public Page<CtTiposDesarrollo> getPorFechaModiMayorIgual(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaModi,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return tds.buscarPorFechaModiMayorIgual(fechaModi, pageable);
    }

    ///PATCH/////
    @PatchMapping("/tiposDesarrollo/{id}")
    public ResponseEntity<CtTiposDesarrollo> patchTipoDesarrollo(@PathVariable Integer id,
                                                                 @RequestBody CtTiposDesarrollo nuevosDatos) {
        CtTiposDesarrollo actualizado = tds.actualizarParcial(id, nuevosDatos);
        return ResponseEntity.ok(actualizado);
    }

    @PatchMapping("/tiposDesarrollo/actualizarPorFechaYEmpleado")
    public ResponseEntity<CtTiposDesarrollo> actualizarPorFechaYEmpleado(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaModi,
                                                                         @RequestParam Integer idCiaEmpleadoAlta,
                                                                         @RequestBody CtTiposDesarrollo datosActualizados) {
        CtTiposDesarrollo actualizado = tds.actualizarPorFechaYEmpleado(fechaModi, idCiaEmpleadoAlta, datosActualizados);
        return ResponseEntity.ok(actualizado);
    }

    ///PUTS///
    @PutMapping("/tiposDesarrollo/updateNombre/{id}")
    public ResponseEntity<CtTiposDesarrollo> actualizarNombe(@PathVariable Integer id,
                                                             @RequestBody Map<String, String> body){
        String nuevoNombre = body.get("nombre");
        CtTiposDesarrollo actualizado = tds.actualizarNombre(id, nuevoNombre);
        return ResponseEntity.ok(actualizado);
    }

    /*

    Estos campos son una clave primaria en otra tabla y no se puede actualizar

    @PutMapping("/tiposDesarrollo/updateIdCiaUsuarioAlta/{id}")
    public ResponseEntity<CtTiposDesarrollo> actualizarIdCiaUsuarioAlta(@PathVariable Integer id,
                                                             @RequestBody Map<String, Integer> body){
        Integer nuevoId = body.get("idCiaUsuarioAlta");
        CtTiposDesarrollo actualizado = tds.actualizarIdCiaUsuarioAlta(id, nuevoId);
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/tiposDesarrollo/updateIdCiaUsuarioModi/{id}")
    public ResponseEntity<CtTiposDesarrollo> actualizarIdCiaUsuarioAlta(@PathVariable Integer id,
                                                                        @RequestBody Map<String, Integer> body) {
        Integer nuevoId = body.get("idCiaUsuarioModi");
        CtTiposDesarrollo actualizado = tds.actualizarIdCiaUsuarioModi(id, nuevoId);
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/tiposDesarrollo/updateIdCiaUsuarioBaja/{id}")
    public ResponseEntity<CtTiposDesarrollo> actualizarIdCiaUsuarioBaja(@PathVariable Integer id,
                                                                        @RequestBody Map<String, Integer> body) {
        Integer nuevoId = body.get("idCiaUsuarioBaja");
        CtTiposDesarrollo actualizado = tds.actualizarIdCiaUsuarioBaja(id, nuevoId);
        return ResponseEntity.ok(actualizado);
    }
    */

    ///POST///
    @PostMapping("/tiposDesarrollo/create")
    public ResponseEntity<CtTiposDesarrollo> crearTipoDesarrollo(@RequestBody CtTiposDesarrollo td) {
        CtTiposDesarrollo nueva = tds.crearTipoDesarrollo(td);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }
}
