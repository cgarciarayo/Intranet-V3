package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.ApiAcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

public interface ApiAcFichajesHorasTotalesService {

    ResponseEntity<Page<AcFichajesHorasTotales>> getAll (Integer pageNumber, Integer pageSize);

    ResponseEntity<AcFichajesHorasTotales> getByIdFichajesHorasTotales(Integer idFichajeHorasTotales);

    ResponseEntity<Page<AcFichajesHorasTotales>> getByIdCiaEmpleado (Integer idCiaEmpleado, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<AcFichajesHorasTotales>> getByFechaJornada (String fechaJornada, Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<AcFichajesHorasTotales>> getSinceFechaJornada (String fechaJornada, Integer pageNumber, Integer pageSize);

    public ResponseEntity<Page<AcFichajesHorasTotales>> getByTiempoTotal (Integer tiempoTotal, Integer pageNumber, Integer pageSize);

    public ResponseEntity<Page<AcFichajesHorasTotales>> getByTiempoTotalGreaterThanEqual (Integer tiempoTotal, Integer pageNumber, Integer pageSize);

    public ResponseEntity<Page<AcFichajesHorasTotales>> getByEstado (Integer estado, Integer pageNumber, Integer pageSize) throws IntranetException;

    public ResponseEntity<AcFichajesHorasTotales> createFichajeHorasTotales(ApiAcFichajesHorasTotalesDTO fichajeDTO) throws IntranetException;

    public ResponseEntity<AcFichajesHorasTotales> updateFichajeHorasTotales(Integer idFichajeHorasTotales, ApiAcFichajesHorasTotalesDTO fichajeDTO) throws IntranetException;
}
