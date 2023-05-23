package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface AlarmasRepository extends JpaRepository<AlAlarmas, Integer> {
    @Query("SELECT alarma FROM AlAlarmas alarma WHERE (alarma.fechaBaja IS NULL) AND (alarma.periodicidad > 0) ORDER BY alarma.nombre ASC")
    List<AlAlarmas> findAllActivas();

    List<AlAlarmas> findByEstado(Boolean estado);

    boolean existsByNombre(String nombre);
}
