package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.ApiCtEstadosOfertaDTO;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ApiCtEstadosOfertaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.List;

@Service
public class ApiCtEstadosOfertaServiceImpl implements ApiCtEstadosOfertaService{
    @Autowired
    ApiCtEstadosOfertaRepository apiCtEstadosOfertaRepository;

    private void throwIdCiaEmpleadoException(Integer idCiaEmpleado, String message) throws IntranetException {
        List<Integer> idsEmpleados = apiCtEstadosOfertaRepository.getIdsEmpleados();
        if (!idsEmpleados.contains(idCiaEmpleado)) {
            throw new IntranetException(message);
        }
    }

    private void throwIdEstadoOfertaException(int idEstadoOferta, String message) throws IntranetException {
        List<Integer> idsEstadosOferta = apiCtEstadosOfertaRepository.getIdsEstadosOferta();
        if (!idsEstadosOferta.contains(idEstadoOferta)) {
            throw new IntranetException(message);
        }
    }

    private void setContenidoEstado(ApiCtEstadosOfertaDTO estadoDTO, CtEstadosOferta estado) throws IntranetException {
        if (estadoDTO.getNombre() != null) {
            estado.setNombre(estadoDTO.getNombre());
        }

        if (estadoDTO.getFechaAlta() != null) {
            estado.setFechaAlta(estadoDTO.getFechaAlta());
        }

        if (estadoDTO.getIdCiaUsuarioAlta() != null) {
            throwIdCiaEmpleadoException(estadoDTO.getIdCiaUsuarioAlta(), "El idCiaUsuarioAlta no existe");
            estado.setIdCiaUsuarioAlta(estadoDTO.getIdCiaUsuarioAlta());
        }

        if (estadoDTO.getFechaModi() != null) {
            estado.setFechaModi(estadoDTO.getFechaModi());
        }

        if (estadoDTO.getIdCiaUsuarioModi() != null) {
            throwIdCiaEmpleadoException(estadoDTO.getIdCiaUsuarioModi(), "El idCiaUsuarioModi no existe");
            estado.setIdCiaUsuarioModi(estadoDTO.getIdCiaUsuarioModi());
        }

        if (estadoDTO.getFechaBaja() != null) {
            estado.setFechaBaja(estadoDTO.getFechaBaja());
        }

        if (estadoDTO.getIdCiaUsuarioBaja() != null) {
            throwIdCiaEmpleadoException(estadoDTO.getIdCiaUsuarioBaja(), "El idCiaUsuarioBaja no existe");
            estado.setIdCiaUsuarioBaja(estadoDTO.getIdCiaUsuarioBaja());
        }
    }

    public ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOferta(int pageNumber, int pageSize){
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<CtEstadosOferta> estados = apiCtEstadosOfertaRepository.getAllCtEstadosOferta(pageable);
        return new ResponseEntity<>(estados, HttpStatus.OK);
    }

    public ResponseEntity<CtEstadosOferta> getCtEstadosOfertaById(int idEstadoOferta) throws IntranetException {
        throwIdEstadoOfertaException(idEstadoOferta, "El id estado oferta no existe");
        CtEstadosOferta estado = apiCtEstadosOfertaRepository.getCtEstadosOfertaByIdEstadoOferta(idEstadoOferta);
        return new ResponseEntity<>(estado, HttpStatus.OK);
    }



    public ResponseEntity<CtEstadosOferta> getCtEstadosOfertaByNombre(String nombre){
        CtEstadosOferta estado = apiCtEstadosOfertaRepository.getCtEstadosOfertaByNombre(nombre);
        return new ResponseEntity<>(estado, HttpStatus.OK);
    }

    public ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByFechaAlta(int pageNumber, int pageSize, String fechaAlta){
        Date fechaAltaDate = java.sql.Date.valueOf(fechaAlta);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<CtEstadosOferta> estados = apiCtEstadosOfertaRepository.getCtEstadosOfertaByFechaAlta(fechaAltaDate,pageable);
        return new ResponseEntity<>(estados, HttpStatus.OK);
    }

    public ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByIdCiaUsuarioAlta(int pageNumber, int pageSize, int idCiaUsuarioAlta) throws IntranetException{
        throwIdCiaEmpleadoException(idCiaUsuarioAlta, "El idCiaUsuarioAlta no existe");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<CtEstadosOferta> estados = apiCtEstadosOfertaRepository.getCtEstadosOfertaByIdCiaUsuarioAlta(idCiaUsuarioAlta, pageable);
        return new ResponseEntity<>(estados, HttpStatus.OK);
    }

    public ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByFechaModi(int pageNumber, int pageSize, String fechaModi){
        Date fechaModiDate = java.sql.Date.valueOf(fechaModi);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<CtEstadosOferta> estados = apiCtEstadosOfertaRepository.getCtEstadosOfertaByFechaModi(fechaModiDate,pageable);
        return new ResponseEntity<>(estados, HttpStatus.OK);
    }

    public ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaSinceFechaModi(int pageNumber, int pageSize, String fechaModi){
        Date fechaModiDate = java.sql.Date.valueOf(fechaModi);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<CtEstadosOferta> estados = apiCtEstadosOfertaRepository.getCtEstadosOfertaSinceFechaModi(fechaModiDate,pageable);
        return new ResponseEntity<>(estados, HttpStatus.OK);
    }

    public ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByIdCiaUsuarioModi(int pageNumber, int pageSize, int idCiaUsuarioModi) throws IntranetException{
        throwIdCiaEmpleadoException(idCiaUsuarioModi, "El idCiaUsuarioModi no existe");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<CtEstadosOferta> estados = apiCtEstadosOfertaRepository.getCtEstadosOfertaByIdCiaUsuarioModi(idCiaUsuarioModi, pageable);
        return new ResponseEntity<>(estados, HttpStatus.OK);
    }

    public ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByFechaBaja(int pageNumber, int pageSize, String fechaBaja){
        Date fechaBajaDate = java.sql.Date.valueOf(fechaBaja);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<CtEstadosOferta> estados = apiCtEstadosOfertaRepository.getCtEstadosOfertaByFechaBaja(fechaBajaDate,pageable);
        return new ResponseEntity<>(estados, HttpStatus.OK);
    }

    public ResponseEntity<Page<CtEstadosOferta>> getAllCtEstadosOfertaByIdCiaUsuarioBaja(int pageNumber, int pageSize, int idCiaUsuarioBaja) throws IntranetException{
        throwIdCiaEmpleadoException(idCiaUsuarioBaja, "El idCiaUsuarioBaja no existe");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<CtEstadosOferta> estados = apiCtEstadosOfertaRepository.getCtEstadosOfertaByIdCiaUsuarioBaja(idCiaUsuarioBaja, pageable);
        return new ResponseEntity<>(estados, HttpStatus.OK);
    }
    
    public ResponseEntity<CtEstadosOferta> createEstado(ApiCtEstadosOfertaDTO estadoDTO) throws IntranetException{

        CtEstadosOferta estado = new CtEstadosOferta();

        setContenidoEstado(estadoDTO, estado);

        apiCtEstadosOfertaRepository.save(estado);
        
        return new ResponseEntity<>(estado, HttpStatus.CREATED);
    }

    public ResponseEntity<CtEstadosOferta> updateEstado(Integer idEstadoOferta , ApiCtEstadosOfertaDTO estadoDTO) throws IntranetException{
        throwIdEstadoOfertaException(idEstadoOferta, "El idEstadoOferta no existe");

        CtEstadosOferta estado = apiCtEstadosOfertaRepository.getCtEstadosOfertaByIdEstadoOferta(idEstadoOferta);

        setContenidoEstado(estadoDTO, estado);

        apiCtEstadosOfertaRepository.save(estado);

        return new ResponseEntity<>(estado, HttpStatus.CREATED);
    }




}
