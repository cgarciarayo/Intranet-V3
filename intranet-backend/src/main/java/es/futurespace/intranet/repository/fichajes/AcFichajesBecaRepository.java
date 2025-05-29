package es.futurespace.intranet.repository.fichajes;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;

public interface AcFichajesBecaRepository extends JpaRepository<AcFichajes, Integer> {

    Page<AcFichajes> findAll(Pageable pageable);

    // Recupera fichajes por idCiaEmpleado
    List<AcFichajes> findByIdCiaEmpleado(Integer idCiaEmpleado);

    // Recupera fichajes por idCiaEmpleado y dentro de un rango de fechas
    List<AcFichajes> findByIdCiaEmpleadoAndHoraFichajeBetween(Integer idCiaEmpleado, Date from, Date to);

    // Recupera fichajes con horaFichaje posterior a una fecha dada (equivalente a "modificado después de")
    List<AcFichajes> findByHoraFichajeAfter(Date since);
}