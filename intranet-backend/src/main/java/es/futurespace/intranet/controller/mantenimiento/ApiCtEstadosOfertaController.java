package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.ApiCtEstadosOfertaDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.ApiCtEstadosOfertaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ct/estados-oferta")
public class ApiCtEstadosOfertaController {
    @Autowired
    ApiCtEstadosOfertaService apiCtEstadosOfertaService;

    @GetMapping("getEstadosOferta")
    public ResponseEntity<?> getEstadosOferta(
            @RequestParam(name = "idEstadoOferta", required = false) Integer idEstadoOferta,
            @RequestParam(name = "nombre", required = false) String nombre,
            @RequestParam(name = "fechaAlta", required = false) String fechaAlta,
            @RequestParam(name = "idCiaUsuarioAlta", required = false) Integer idCiaUsuarioAlta,
            @RequestParam(name = "fechaModi", required = false) String fechaModi,
            @RequestParam(name = "sinceFechaModi", required = false) String sinceFechaModi,
            @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi,
            @RequestParam(name = "fechaBaja", required = false) String fechaBaja,
            @RequestParam(name = "idCiaUsuarioBaja", required = false) Integer idCiaUsuarioBaja,
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", required = false) Integer pageSize) throws IntranetException {

        int paramsCount = 0;
        if (idEstadoOferta != null) paramsCount++;
        if (nombre != null) paramsCount++;
        if (fechaAlta != null) paramsCount++;
        if (idCiaUsuarioAlta != null) paramsCount++;
        if (fechaModi != null) paramsCount++;
        if (idCiaUsuarioModi != null) paramsCount++;
        if (fechaBaja != null) paramsCount++;
        if (idCiaUsuarioBaja != null) paramsCount++;

        if (paramsCount > 1) {
            throw new IntranetException("Solo se permite un parámetro de filtro a la vez.");
        }

        if (idEstadoOferta != null && pageNumber == null && pageSize == null){
            return apiCtEstadosOfertaService.getCtEstadosOfertaById(idEstadoOferta);
        } else if (nombre != null && pageNumber == null && pageSize == null){
            return apiCtEstadosOfertaService.getCtEstadosOfertaByNombre(nombre);
        } else if (fechaAlta != null) {
            return apiCtEstadosOfertaService.getAllCtEstadosOfertaByFechaAlta(pageNumber,pageSize,fechaAlta);
        } else if (idCiaUsuarioAlta != null) {
            return apiCtEstadosOfertaService.getAllCtEstadosOfertaByIdCiaUsuarioAlta(pageNumber,pageSize,idCiaUsuarioAlta);
        } else if (fechaModi != null) {
            return apiCtEstadosOfertaService.getAllCtEstadosOfertaByFechaModi(pageNumber,pageSize,fechaModi);
        } else if (sinceFechaModi != null) {
            return apiCtEstadosOfertaService.getAllCtEstadosOfertaSinceFechaModi(pageNumber,pageSize,sinceFechaModi);
        } else if (idCiaUsuarioModi != null) {
            return apiCtEstadosOfertaService.getAllCtEstadosOfertaByIdCiaUsuarioModi(pageNumber,pageSize,idCiaUsuarioModi);
        } else if (fechaBaja != null) {
            return apiCtEstadosOfertaService.getAllCtEstadosOfertaByFechaBaja(pageNumber,pageSize,fechaBaja);
        } else if (idCiaUsuarioBaja != null) {
            return apiCtEstadosOfertaService.getAllCtEstadosOfertaByIdCiaUsuarioBaja(pageNumber,pageSize,idCiaUsuarioBaja);
        } else if (paramsCount == 0) {
            return apiCtEstadosOfertaService.getAllCtEstadosOferta(pageNumber,pageSize);
        } else {
            throw new IntranetException("Consulta no válida");
        }
        
    }

    @PostMapping("createEstado")
    public ResponseEntity<?> createEstado(
            @RequestBody ApiCtEstadosOfertaDTO estadoDTO) throws IntranetException {
        return apiCtEstadosOfertaService.createEstado(estadoDTO);
    }

    @PatchMapping("updateEstado/{idEstadoOferta}")
    public ResponseEntity<?> updateEstado(
            @PathVariable Integer idEstadoOferta,
            @RequestBody ApiCtEstadosOfertaDTO estadoDTO) throws IntranetException {
        return apiCtEstadosOfertaService.updateEstado(idEstadoOferta, estadoDTO);
    }
}
