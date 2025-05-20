package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.UnidadesEjecucionService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class Unidades_EjecucionController {

    @Autowired // Inyección de dependencia para usar el servicio EmpleadoService
    UnidadesEjecucionService unidadesEjecucionService ;

    /**
     * método que devuelve la lista con todas las unidades de ejecucion
     **/
    @GetMapping(path = "/unidadesEjecucion/all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<UnidadesEjecucionDTO>> getAll(Pageable pageable) throws IntranetException {
        return new ResponseEntity<>(unidadesEjecucionService.getAll_UnidadesEjecucion(pageable), HttpStatus.OK);
    }


    /**
     * método que devuelve la lista con todas las unidades de ejecucion por idUnidadEjecucion
     **/
    @GetMapping(path = "/unidadesEjecucion/idUnidadEjecucion/{id_unidadEjecucion}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getByIdUnidadEjecucion(@PathVariable Integer id_unidadEjecucion) throws IntranetException {
        return new ResponseEntity<>(unidadesEjecucionService.getByIdUnidadEjecucion(id_unidadEjecucion), HttpStatus.OK);
    }


    @GetMapping("/unidadesEjecucion/fechaModi/{f_modi}")
    @ResponseBody
    public ResponseEntity<?>getByFechModi(@PathVariable ("f_modi")  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate f_modi ) throws IntranetException {
        log.info("Recuperando la informacion");

        try {
            return ResponseEntity.ok(unidadesEjecucionService.findFechaModi(f_modi));
        } catch (Exception e) {
            throw new IntranetException(e.getMessage());

        }
    }



    @GetMapping("/unidadesEjecucion/idCiaUsuarioModi/{idCiaUsuarioModi}")
    @ResponseBody
    public ResponseEntity<?>getidCiaUsuarioModi(@PathVariable ("idCiaUsuarioModi")  Integer idCiaUsuarioModi ) throws IntranetException {
        log.info("Recuperando la informacion");
        try {
            return ResponseEntity.ok(unidadesEjecucionService.idCiaUsuarioModi(idCiaUsuarioModi));
        } catch (Exception e) {
            throw new IntranetException(e.getMessage());
        }
    }

    @GetMapping("/unidadesEjecucion/idCiaUsuarioAlta/{idCiaUsuarioAlta}")
    @ResponseBody
    public ResponseEntity<?>getidCiaUsuarioAlta(@PathVariable ("idCiaUsuarioAlta")  Integer idCiaUsuarioAlta ) throws IntranetException {
        log.info("Recuperando la informacion");
        try {
            return ResponseEntity.ok(unidadesEjecucionService.idCiaUsuarioAlta(idCiaUsuarioAlta));
        } catch (Exception e) {
            throw new IntranetException(e.getMessage());
        }
    }

    @GetMapping("/unidadesEjecucion/idCiaDirector/{idCiaDirector}")
    @ResponseBody
    public ResponseEntity<?>getidCiaDirector(@PathVariable ("idCiaDirector")  Integer idCiaDirector ) throws IntranetException {
        log.info("Recuperando la informacion");
        try {
            return ResponseEntity.ok(unidadesEjecucionService.findByIdCiaDirector(idCiaDirector));
        } catch (Exception e) {
            throw new IntranetException(e.getMessage());
        }
    }

    @PostMapping("/unidadesEjecucion/addUnidadEjecucion")
    public ResponseEntity<?>addUnidadEjecucion(@Valid @RequestBody CtUnidadesEjecucion uniE)  throws IntranetException {
        log.info("Agregando la informacion");

        try {
            return ResponseEntity.ok(unidadesEjecucionService.addUnidadEjecucion(uniE));
        } catch (Exception e) {
            log.info("Recuperando la informacion ", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/unidadesEjecucion/updateUnidadEjecucion/{id}")
    public ResponseEntity<?> patchUnidadEjecucion(@PathVariable Integer id, @RequestBody UnidadesEjecucionDTO dto) throws IntranetException {
        try {
            CtUnidadesEjecucion unidad = unidadesEjecucionService.getByIdUnidadEjecucion(id);
            if (unidad == null) {
                return ResponseEntity.notFound().build();
            }

            // Aplicamos los cambios solo si vienen en el DTO
            if (dto.getNombre() != null) {
                unidad.setNombre(dto.getNombre());
            }

            if (dto.getIdCiaDirector() != null) {
                unidad.setIdCiaDirector(dto.getIdCiaDirector());
            }

            if (dto.getIdCiaPM() != null) {
                unidad.setIdCiaPM(dto.getIdCiaPM());
            }

            if (dto.getFechaBaja() != null) {
                unidad.setFechaBaja(dto.getFechaBaja());
            }

            CtUnidadesEjecucion unidadActualizada = unidadesEjecucionService.save(unidad);
            return ResponseEntity.ok(new UnidadesEjecucionDTO(unidadActualizada));

        } catch (Exception e) {
            throw new IntranetException("Error al actualizar parcialmente la unidad de ejecución: " + e.getMessage());
        }
    }







}
