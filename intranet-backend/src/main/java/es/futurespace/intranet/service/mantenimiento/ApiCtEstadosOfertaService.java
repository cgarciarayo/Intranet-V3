package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.ApiCtEstadosOfertaDTO;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

public interface ApiCtEstadosOfertaService {
    ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOferta(int pageNumber, int pageSize);

    ResponseEntity<CtEstadosOferta> getCtEstadosOfertaById(int idEstadoOferta) throws IntranetException;

    ResponseEntity<CtEstadosOferta> getCtEstadosOfertaByNombre(String nombre);

    ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByFechaAlta(int pageNumber, int pageSize, String fechaAlta);

    ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByIdCiaUsuarioAlta(int pageNumber, int pageSize, int idCiaUsuarioAlta) throws IntranetException;

    ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByFechaModi(int pageNumber, int pageSize, String fechaModi);

    ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaSinceFechaModi(int pageNumber, int pageSize, String fechaModi);

    ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByIdCiaUsuarioModi(int pageNumber, int pageSize, int idCiaUsuarioModi) throws IntranetException;

    ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByFechaBaja(int pageNumber, int pageSize, String fechaBaja);

    ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByIdCiaUsuarioBaja(int pageNumber, int pageSize, int idCiaUsuarioBaja) throws IntranetException;

    ResponseEntity<CtEstadosOferta> createEstado(ApiCtEstadosOfertaDTO estadoDTO) throws IntranetException;

    ResponseEntity<CtEstadosOferta> updateEstado(Integer idEstadoOferta , ApiCtEstadosOfertaDTO estadoDTO) throws IntranetException;
}
