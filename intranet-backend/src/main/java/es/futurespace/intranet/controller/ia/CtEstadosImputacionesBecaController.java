package es.futurespace.intranet.controller.ia;

import com.azure.core.annotation.Get;
import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.service.ia.CtEstadosImputacionesBecaService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Log4j2
public class CtEstadosImputacionesBecaController {

    @Autowired
    CtEstadosImputacionesBecaService ctEstadosImputacionesBecaService;

    @GetMapping("/estados")
    public List<CtEstadosImputaciones> obtenerTodos(){return ctEstadosImputacionesBecaService.todas();}

    @GetMapping("/estados/{idEstado}")
    public CtEstadosImputaciones obtenerPorId(@PathVariable int idEstado){
        return ctEstadosImputacionesBecaService.obtenerEstadoId(idEstado);
    }

    @PostMapping("/nueva")
    public ResponseEntity<?> nuevoEstado(@RequestBody CtEstadosImputaciones nuevaImputacion){
        try
        {
            CtEstadosImputaciones estadoCreado = ctEstadosImputacionesBecaService.crearNueva(nuevaImputacion);
            return new ResponseEntity<>(estadoCreado, HttpStatus.CREATED);
        }
        catch (Exception e)
        {
            log.error("Error al crear la imputación en la base de datos local: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al crear la imputación");
        }
    }

    @PatchMapping("/modificar/{idEstado}")
    public ResponseEntity<?> modificar(@RequestBody CtEstadosImputaciones modificada,
                                       @PathVariable("idEstado") int id) {
        try {
            ctEstadosImputacionesBecaService.modificarEstado(id, modificada);
            return ResponseEntity.status(HttpStatus.OK).body("Registro con actualizado con exito");
        } catch (Exception e) {
            log.error("Error al modificar la imputación en la base de datos local: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al modificar la imputación");
        }
    }


}
