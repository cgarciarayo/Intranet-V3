package es.futurespace.intranet.repository.migracion;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repositorio utilizado para la migración de la tabla CT_ESTADOS_PROYECTO al dataverso
 */
@Repository
@Transactional
public interface EstadoProyectoMigracionRepository  extends JpaRepository<CtEstadosProyecto, Integer> {
    List<CtEstadosProyecto> findByFechaModiAfter(Date fechaModificacion);
    List<CtEstadosProyecto> findByIdCiaUsuarioModi(Integer usuarioModificacion);
    List<CtEstadosProyecto> findByFechaModiAfterAndIdCiaUsuarioModi(Date fechaModificacion, Integer usuarioModificacion);
}
