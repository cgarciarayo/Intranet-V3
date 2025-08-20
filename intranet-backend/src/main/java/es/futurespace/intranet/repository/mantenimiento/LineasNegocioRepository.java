package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.LineasNegocioDTO;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface LineasNegocioRepository extends JpaRepository<CtLineasNegocio, Integer> {

    @Query(value = "SELECT p FROM CtLineasNegocio p WHERE p.idUnidadEjecucion = :unidadEjecucion AND p.activo = true")
    List<CtLineasNegocio> findAllByIdUnidadEjecucion(@Param("unidadEjecucion") Integer unidadEjecucion);

    @Query(value = """
        SELECT new es.futurespace.intranet.dto.mantenimiento.LineasNegocioDTO(
            l.idLineaNegocio,
            l.lineaNegocio,
            l.activo,
            u.idUnidadEjecucion,
            u.nombre,
            l.idCiaUsuarioAlta,
            DATE_FORMAT(STR_TO_DATE(l.fechaAlta, '%Y-%m-%d %H:%i:%s'), '%d/%m/%Y') as fechaAlta,
            DATE_FORMAT(STR_TO_DATE(l.fechaBaja, '%Y-%m-%d %H:%i:%s'), '%d/%m/%Y') as fechaBaja,
            l.idCiaUsuarioModi,
            l.idCiaUsuarioBaja
        ) 
        FROM CtLineasNegocio l 
        INNER JOIN CtUnidadesEjecucion u ON l.idUnidadEjecucion = u.idUnidadEjecucion 
        WHERE l.lineaNegocio like %:userTextFilter%
        """)
    Page<LineasNegocioDTO> findAllByFilter(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = """
        SELECT new es.futurespace.intranet.dto.mantenimiento.LineasNegocioDTO(
            l.idLineaNegocio,
            l.lineaNegocio,
            l.activo,
            u.idUnidadEjecucion,
            u.nombre,
            l.idCiaUsuarioAlta,
            DATE_FORMAT(STR_TO_DATE(l.fechaAlta, '%Y-%m-%d %H:%i:%s'), '%d/%m/%Y') as fechaAlta,
            DATE_FORMAT(STR_TO_DATE(l.fechaBaja, '%Y-%m-%d %H:%i:%s'), '%d/%m/%Y') as fechaBaja,
            l.idCiaUsuarioModi,
            l.idCiaUsuarioBaja
        ) 
        FROM CtLineasNegocio l 
        INNER JOIN CtUnidadesEjecucion u ON l.idUnidadEjecucion = u.idUnidadEjecucion 
        WHERE l.lineaNegocio LIKE %:userTextFilter% 
        AND l.activo = true
        """)
    Page<LineasNegocioDTO> findAllByFilterActivos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    // Lineas de negocio desde la fecha de alta o modificación
    Page<CtLineasNegocio> findByFechaAltaGreaterThanEqualOrFechaModiGreaterThanEqual(LocalDateTime fechaAlta, LocalDateTime fechaModi, Pageable pageable);

    @Modifying
    @Query(value = "UPDATE CtLineasNegocio l SET l.activo = false, l.fechaBaja = NOW(), l.idCiaUsuarioBaja = :userLoggedIn, l.idCiaUsuarioModi = null WHERE l.idLineaNegocio = :id")
    void deactivateById(@Param("id") Integer id, @Param("userLoggedIn") Integer userLoggedIn);

    @Modifying
    @Query(value = "UPDATE CtLineasNegocio l SET l.activo = true, l.fechaBaja = null, l.idCiaUsuarioBaja = null, l.idCiaUsuarioModi = :userLoggedIn  WHERE l.idLineaNegocio = :id")
    void activateById(@Param("id") Integer id, @Param("userLoggedIn") Integer userLoggedIn);

    @Query(value = "SELECT count(l)>0 FROM CtLineasNegocio l where l.fechaBaja IS NULL AND l.lineaNegocio = :nombre AND l.idUnidadEjecucion = :unidadEjecucion")
    boolean existsByNombreUnidadEjecucionAndFechaBajaNull(String nombre, Integer unidadEjecucion);

    @Query(value = "SELECT count(l)>0 FROM CtLineasNegocio l where l.fechaBaja IS NOT NULL AND l.lineaNegocio = :nombre AND l.idUnidadEjecucion = :unidadEjecucion")
    boolean existsByNombreUnidadEjecucionAndFechaBajaNotNull(String nombre, Integer unidadEjecucion);

    @Query(value = "SELECT count(l)>0 FROM CtLineasNegocio l where l.lineaNegocio = :nombre AND l.idUnidadEjecucion = :unidadEjecucion")
    boolean existsByNombreAndUnidadEjecucion(String nombre, Integer unidadEjecucion);

    @Query(value = "SELECT l FROM CtLineasNegocio l WHERE l.lineaNegocio = :nombre AND l.idUnidadEjecucion = :unidadEjecucion")
    List<CtLineasNegocio> findByNombreAndUnidadEjecucion(String nombre, Integer unidadEjecucion);

    /**
     * El método verifica si existe un registro en la tabla o entidad CtLineasNegocio que cumpla la condición de tener
     * el mismo nombre pero que no tenga el mismo idLineaNegocio pasado por parámetro.
     * @param nombre
     * @param unidadEjecucion
     * @param id
     * @return true o false
     */
    @Query(value = """
                SELECT count(l) > 0 FROM CtLineasNegocio l
                WHERE l.lineaNegocio = :nombre AND l.idUnidadEjecucion = :unidadEjecucion AND l.idLineaNegocio != :id
                """)
    boolean existsByNombreAndUnidadEjecucionAndDifferentId
            (@Param("nombre") String nombre, @Param("unidadEjecucion") Integer unidadEjecucion, @Param("id") Integer id);
}