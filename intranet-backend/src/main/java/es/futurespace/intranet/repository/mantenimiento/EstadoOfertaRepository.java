package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface EstadoOfertaRepository extends JpaRepository<CtEstadosOferta, Integer> {

    @Override
    @NonNull
    @Query(value = "SELECT td FROM CtEstadosOferta td ORDER BY td.nombre ASC")
    List<CtEstadosOferta> findAll();

    @Query(value = "SELECT td FROM CtEstadosOferta td WHERE td.fechaBaja is null and td.idCiaUsuarioBaja is null ORDER BY td.nombre ASC")
    List<CtEstadosOferta> findAllActive();

    @Query(value = "SELECT td FROM CtEstadosOferta td WHERE td.fechaBaja is null and td.idCiaUsuarioBaja is null" +
            " AND (td.idEstadoOferta = 1 OR td.idEstadoOferta = 2 OR td.idEstadoOferta = 3) ORDER BY td.nombre ASC")
    List<CtEstadosOferta> findAllActiveAlta();

    Optional<CtEstadosOferta> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    @Query("SELECT count(e) > 0 FROM CtEstadosOferta e WHERE e.nombre = :nombre AND e.idEstadoOferta != :idEstadoOferta AND (e.fechaBaja IS NULL OR e.fechaBaja > CURRENT_DATE)")
    boolean existsByNombreAndDifferentId(@Param("nombre") String nombre, @Param("idEstadoOferta") Integer idEstadoOferta);
}