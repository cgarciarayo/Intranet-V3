package es.futurespace.intranet.controller.fichajes;


import es.futurespace.intranet.dto.fichajes.ApiAcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.ApiAcFichajesHorasTotalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;

@RestController
@RequestMapping("/api/ac/fichajes-horas-totales")
public class ApiAcFichajesHorasTotalesController {

    @Autowired
    ApiAcFichajesHorasTotalesService apiFHTService;
    @GetMapping("getFichajesHorasTotales")
    public ResponseEntity<?> getFichajesHorasTotales (
        @RequestParam(name = "idFichajesHorasTotales", required = false) Integer idFichajesHorasTotales,
        @RequestParam(name = "idCiaEmpleado", required = false) Integer idCiaEmpleado,
        @RequestParam(name = "fechaJornada", required = false) String fechaJornada,
        @RequestParam(name = "sinceFechaJornada", required = false) String sinceFechaJornada,
        @RequestParam(name = "tiempoTotal", required = false) Integer tiempoTotal,
        @RequestParam(name = "tiempoTotalGE", required = false) Integer tiempoTotalGE,
        @RequestParam(name = "estado", required = false) Integer estado,
        @RequestParam(name = "pageNumber", required = false) Integer pageNumber,
        @RequestParam(name = "pageSize", required = false) Integer pageSize
    ) throws IntranetException {
        Integer paramsCount = 0;

        if (idFichajesHorasTotales != null) paramsCount++;
        if (idCiaEmpleado != null) paramsCount++;
        if (fechaJornada != null) paramsCount++;
        if (sinceFechaJornada != null) paramsCount++;
        if (tiempoTotal != null) paramsCount++;
        if (tiempoTotalGE != null) paramsCount++;
        if (estado != null) paramsCount++;

        if (paramsCount > 1) {
            throw new IntranetException("Máximo se puede pasar un parámetro");
        }

        if (idFichajesHorasTotales != null && pageNumber == null && pageSize == null) {
            return apiFHTService.getByIdFichajesHorasTotales(idFichajesHorasTotales);
        } else if (idCiaEmpleado != null) {
            return apiFHTService.getByIdCiaEmpleado(idCiaEmpleado,pageNumber,pageSize);
        } else if (fechaJornada != null) {
            return apiFHTService.getByFechaJornada(fechaJornada,pageNumber,pageSize);
        } else if (sinceFechaJornada != null) {
            return apiFHTService.getSinceFechaJornada(sinceFechaJornada,pageNumber,pageSize);
        } else if (tiempoTotal != null) {
            return apiFHTService.getByTiempoTotal(tiempoTotal,pageNumber,pageSize);
        } else if (tiempoTotalGE != null) {
            return apiFHTService.getByTiempoTotalGreaterThanEqual(tiempoTotalGE,pageNumber,pageSize);
        } else if (estado != null) {
            return apiFHTService.getByEstado(estado,pageNumber,pageSize);
        } else if (paramsCount == 0) {
            return apiFHTService.getAll(pageNumber, pageSize);
        } else {
            throw new IntranetException("Consulta no valida");
        }
    }

    @PostMapping("createFichajeHorasTotales")
    ResponseEntity<AcFichajesHorasTotales> createFichajeHorasTotales (
            @RequestBody ApiAcFichajesHorasTotalesDTO fichajeDTO
    ) throws IntranetException {
        return apiFHTService.createFichajeHorasTotales(fichajeDTO);
    }

    @PatchMapping("updateFichajeHorasTotales/{idFichajeHorasTotales}")
    ResponseEntity<AcFichajesHorasTotales> updateFichajeHorasTotales (
            @PathVariable Integer idFichajeHorasTotales,
            @RequestBody ApiAcFichajesHorasTotalesDTO fichajeDTO
    ) throws IntranetException {
        return apiFHTService.updateFichajeHorasTotales(idFichajeHorasTotales,fichajeDTO);
    }

}
