package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface TipoDesarrolloRepository extends JpaRepository<CtTiposDesarrollo, Integer> {
    @Override
    @NonNull
    @Query(value = "SELECT td FROM CtTiposDesarrollo td ORDER BY td.nombre ASC")
    List<CtTiposDesarrollo> findAll();

    /* Devuelve una lista con los tipos de desarrollo activos (fechaBaja != null)*/
    @Query(value = "SELECT td FROM CtTiposDesarrollo td WHERE td.fechaBaja is null ORDER BY td.nombre ASC")
    List<CtTiposDesarrollo> findAllFilterActives();

    Optional<CtTiposDesarrollo> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    /**
     * El método verifica si existe un registro en la tabla o entidad rrollo que cumpla la condición de tener
     * el mismo nombre pero que no tenga el mismo idTipoDesarrollo pasado por parámetro.
     * @param nombre
     * @param idTipoDesarrollo
     * @return true o false
     */
    @Query(value = "SELECT count(td) > 0 FROM CtTiposDesarrollo td WHERE td.nombre = :nombre And td.idTipoDesarrollo != :idTipoDesarrollo")
    boolean existsByNombreAndDifferentId (@Param("nombre") String nombre, @Param("idTipoDesarrollo") Integer idTipoDesarrollo);

    // Estados de proyecto desde la fecha de alta o modificación
    Page<CtTiposDesarrollo> findByFechaAltaGreaterThanEqualOrFechaModiGreaterThanEqual(LocalDateTime fechaAlta, LocalDateTime fechaModi, Pageable pageable);

}
