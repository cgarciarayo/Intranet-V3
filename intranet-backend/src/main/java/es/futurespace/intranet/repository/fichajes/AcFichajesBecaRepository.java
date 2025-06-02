package es.futurespace.intranet.repository.fichajes;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface AcFichajesBecaRepository extends JpaRepository<AcFichajes, Integer> {

    Page<AcFichajes> findByIdCiaEmpleado(Integer idCiaEmpleado, Pageable pageable);

    Page<AcFichajes> findByIdCiaEmpleadoAndHoraFichajeBetween(Integer idCiaEmpleado, Date from, Date to, Pageable pageable);

    Page<AcFichajes> findByHoraFichajeAfter(Date since, Pageable pageable);
}