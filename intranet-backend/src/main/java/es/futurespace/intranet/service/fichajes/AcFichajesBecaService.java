package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesCreateDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesUpdateDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.exception.IntranetException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AcFichajesBecaService {

    Page<AcFichajes> getAllFichajes(Pageable pageable);
    Optional<AcFichajes> getFichajeById(Integer id);
    AcFichajes createFichaje(AcFichajesCreateDTO createDTO) throws IntranetException;
    Optional<AcFichajes> updateFichaje(Integer id, AcFichajesUpdateDTO updateDTO) throws IntranetException;
    Optional<AcFichajes> patchFichaje(Integer id, Map<String, Object> updates) throws IntranetException;

    Page<AcFichajes> findByIdCiaEmpleado(Integer idCiaEmpleado, Pageable pageable) throws IntranetException;
    Page<AcFichajes> findByIdCiaEmpleadoAndHoraFichajeBetween(Integer idCiaEmpleado, java.time.LocalDate from, java.time.LocalDate to, Pageable pageable) throws IntranetException;
    Page<AcFichajes> findByHoraFichajeAfter(java.time.LocalDate since, Pageable pageable) throws IntranetException;
}