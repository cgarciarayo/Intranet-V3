package es.futurespace.intranet.repository.migracion;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.Optional;

/**
 * Repositorio JPA utilizado en la migración al dataverso
 */
public interface EmpleadoMigracionRepository extends JpaRepository<EmEmpleados, Long> {
    Optional<EmEmpleados> findByIdCiaEmpleado(Long id);

    Page<EmEmpleados> findByFechaModiAfter(Date date, Pageable p);

    Page<EmEmpleados> findByFechaModiAfterAndFechaAltaAfter(Date fechaModificacion, Date fechaAlta, Pageable p);

    Page<EmEmpleados> findByFechaAltaAfter(Date fechaAlta, Pageable p);
}
