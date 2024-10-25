package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.utils.constants.AlarmaConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface AlarmasRepository extends JpaRepository<AlAlarmas, Integer> {
    @Query("SELECT alarma FROM AlAlarmas alarma WHERE (alarma.fechaBaja IS NULL) AND (alarma.periodicidad >= "+ AlarmaConstants.PERIODICIDAD_ALARMA_MIN +") ORDER BY alarma.nombre ASC")
    List<AlAlarmas> findAllActivas();

    List<AlAlarmas> findByEstado(Boolean estado);

    @Query("SELECT alarma FROM AlAlarmas alarma WHERE (alarma.fechaBaja IS NULL) AND alarma.estado = :estado")
    List<AlAlarmas> findByEstadoAndActivas(@Param("estado") Boolean estado);

    boolean existsByNombre(String nombre);
}
