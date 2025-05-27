package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.ApiAcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.ApiAcFichajesHorasTotalesRepository;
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
public class ApiAcFichajesHorasTotalesServiceImpl implements ApiAcFichajesHorasTotalesService{
    @Autowired
    ApiAcFichajesHorasTotalesRepository apiFHTRepository;

    private void throwIdCiaEmpleadoDoesNotExist(Integer idCiaEmpleado) throws IntranetException {
        List<Integer> idsEmpleados = apiFHTRepository.getIdsEmpleados();
        if (!idsEmpleados.contains(idCiaEmpleado)) {
            throw new IntranetException("El idCiaEmpleado no existe");
        }
    }

    private void throwEstadoDoesNotExistException(Integer estado) throws IntranetException {
        List<Integer> idsEstados = apiFHTRepository.getIdsEstados();
        if(!idsEstados.contains(estado)) {
            throw new IntranetException("El estado no existe");
        }
    }

    private void setContenidoFichaje(ApiAcFichajesHorasTotalesDTO fichajeDTO, AcFichajesHorasTotales fichaje) throws IntranetException {
        if (fichajeDTO.getIdCiaEmpleado() != null) {
            throwIdCiaEmpleadoDoesNotExist(fichajeDTO.getIdCiaEmpleado());
            fichaje.setIdCiaEmpleado(fichajeDTO.getIdCiaEmpleado());
        }
        if (fichajeDTO.getFechaJornada() != null) {
            fichaje.setFechaJornada(fichajeDTO.getFechaJornada());
        }
        if (fichajeDTO.getTiempoTotal() != null) {
            fichaje.setTiempoTotal(fichajeDTO.getTiempoTotal());
        }
        if (fichajeDTO.getEstado() != null) {
            throwEstadoDoesNotExistException(fichajeDTO.getEstado());
            fichaje.setIdEstado(fichajeDTO.getEstado());
        }
    }

    public ResponseEntity<Page<AcFichajesHorasTotales>> getAll (Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<AcFichajesHorasTotales> fichajes = apiFHTRepository.getAll(pageable);
        return new ResponseEntity<>(fichajes, HttpStatus.OK);
    }

    public ResponseEntity<AcFichajesHorasTotales> getByIdFichajesHorasTotales(Integer idFichajeHorasTotales) {
        AcFichajesHorasTotales fichaje = apiFHTRepository.getByIdFichajeHorasTotales(idFichajeHorasTotales);
        return new ResponseEntity<>(fichaje, HttpStatus.OK);
    }

    public ResponseEntity<Page<AcFichajesHorasTotales>> getByIdCiaEmpleado (Integer idCiaEmpleado, Integer pageNumber, Integer pageSize)
    throws IntranetException {
        throwIdCiaEmpleadoDoesNotExist(idCiaEmpleado);
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<AcFichajesHorasTotales> fichajes = apiFHTRepository.getByIdCiaEmpleado(idCiaEmpleado,pageable);
        return new ResponseEntity<>(fichajes, HttpStatus.OK);
    }



    public ResponseEntity<Page<AcFichajesHorasTotales>> getByFechaJornada (String fechaJornada, Integer pageNumber, Integer pageSize) {
        Date fechaJornadaDate = Date.valueOf(fechaJornada);
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<AcFichajesHorasTotales> fichajes = apiFHTRepository.getByFechaJornada(fechaJornadaDate,pageable);
        return new ResponseEntity<>(fichajes, HttpStatus.OK);
    }

    public ResponseEntity<Page<AcFichajesHorasTotales>> getSinceFechaJornada (String fechaJornada, Integer pageNumber, Integer pageSize) {
        Date fechaJornadaDate = Date.valueOf(fechaJornada);
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<AcFichajesHorasTotales> fichajes = apiFHTRepository.getSinceFechaJornada(fechaJornadaDate,pageable);
        return new ResponseEntity<>(fichajes, HttpStatus.OK);
    }

    public ResponseEntity<Page<AcFichajesHorasTotales>> getByTiempoTotal (Integer tiempoTotal, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<AcFichajesHorasTotales> fichajes = apiFHTRepository.getByTiempoTotal(tiempoTotal,pageable);
        return new ResponseEntity<>(fichajes, HttpStatus.OK);
    }

    public ResponseEntity<Page<AcFichajesHorasTotales>> getByTiempoTotalGreaterThanEqual (Integer tiempoTotal, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<AcFichajesHorasTotales> fichajes = apiFHTRepository.getByTiempoTotalGreaterThanEqual(tiempoTotal,pageable);
        return new ResponseEntity<>(fichajes, HttpStatus.OK);
    }

    public ResponseEntity<Page<AcFichajesHorasTotales>> getByEstado (Integer estado, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwEstadoDoesNotExistException(estado);
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<AcFichajesHorasTotales> fichajes = apiFHTRepository.getByEstado(estado,pageable);
        return new ResponseEntity<>(fichajes, HttpStatus.OK);
    }



    public ResponseEntity<AcFichajesHorasTotales> createFichajeHorasTotales(ApiAcFichajesHorasTotalesDTO fichajeDTO) throws IntranetException {
        AcFichajesHorasTotales fichaje = new AcFichajesHorasTotales();
        setContenidoFichaje(fichajeDTO, fichaje);
        apiFHTRepository.save(fichaje);
        return new ResponseEntity<>(fichaje, HttpStatus.CREATED);
    }

    public ResponseEntity<AcFichajesHorasTotales> updateFichajeHorasTotales(Integer idFichajeHorasTotales, ApiAcFichajesHorasTotalesDTO fichajeDTO) throws IntranetException {
        AcFichajesHorasTotales fichaje = apiFHTRepository.getByIdFichajeHorasTotales(idFichajeHorasTotales);
        setContenidoFichaje(fichajeDTO, fichaje);
        apiFHTRepository.save(fichaje);
        return new ResponseEntity<>(fichaje, HttpStatus.OK);
    }



}
