package es.futurespace.intranet.repository.migracion;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA utilizado en la migración al dataverso
 */
@Repository
public interface EmpleadoMigracionRepository extends JpaRepository<EmEmpleados, Long> {
    Optional<EmEmpleados> findByIdCiaEmpleado(Long id);

    Page<EmEmpleados> findByFechaAltaGreaterThanEqual(Date fechaAlta, Pageable pageable);

    Page<EmEmpleados> findByFechaModiGreaterThanEqual(Date fechaModi, Pageable pageable);

    List<EmEmpleados> findByIdUnidadEjecucion(Integer idUnidadEjecucion);

    Optional<EmEmpleados> findByEmail(String email);

    @Query("SELECT e FROM EmEmpleados e WHERE CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:nombreCompleto%")
    List<EmEmpleados> findByNombre(@Param("nombreCompleto") String nombreCompleto);

    List<EmEmpleados> findByIdPuesto(Integer idPuesto);
    Page<EmEmpleados> findByIdCiaEmpleadoAndFechaAltaBetween(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Pageable pageable);

    EmEmpleados findFirstByIdCiaUsuarioAltaAndFechaModiGreaterThanEqual(Integer idCiaUsuario, Date fechaModi);

}
