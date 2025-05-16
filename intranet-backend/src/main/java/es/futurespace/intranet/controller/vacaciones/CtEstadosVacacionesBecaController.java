package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.service.ia.CtEstadosImputacionesBecaService;
import es.futurespace.intranet.service.vacaciones.CtEstadosVacacionesBecaService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vacacionesEstados")
@Log4j2
public class CtEstadosVacacionesBecaController {

    @Autowired
    CtEstadosVacacionesBecaService ctEstadosVacacionesBecaService;

    @GetMapping("/all")
    public List<CtEstadosVacaciones> todas(){return ctEstadosVacacionesBecaService.todos();}

    @GetMapping("/{idEstado}")
    public CtEstadosVacaciones id(@PathVariable int idEstado){return ctEstadosVacacionesBecaService.porId(idEstado);}

    @PostMapping("/nuevo")
    public ResponseEntity<?> nuevoEstado(@RequestBody CtEstadosVacaciones nuevoEstado){
        try
        {
            CtEstadosVacaciones estadoCreado = ctEstadosVacacionesBecaService.crearNuevo(nuevoEstado);
            return new ResponseEntity<>(estadoCreado, HttpStatus.CREATED);
        }
        catch (Exception e)
        {
            log.error("Error al crear la imputación en la base de datos local: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al crear la imputación");
        }
    }

    @PatchMapping("/modificar/{idEstado}")
    public ResponseEntity<?> modificar(@RequestBody CtEstadosVacaciones modificado,
                                       @PathVariable("idEstado") int id) {
        try {
            ctEstadosVacacionesBecaService.modificarEstado(id, modificado);
            return ResponseEntity.status(HttpStatus.OK).body("Registro con actualizado con exito");
        } catch (Exception e) {
            log.error("Error al modificar la imputación en la base de datos local: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al modificar la imputación");
        }
    }

}
