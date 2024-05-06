package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.LineasNegocioDTO;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface LineasNegocioRepository extends JpaRepository<CtLineasNegocio, Integer> {

    @Query(value = "SELECT p FROM CtLineasNegocio p WHERE p.idUnidadEjecucion = :unidadEjecucion AND p.activo = true")
    List<CtLineasNegocio> findAllByIdUnidadEjecucion(@Param("unidadEjecucion") Integer unidadEjecucion);

    @Query(value = """
            SELECT new es.futurespace.intranet.dto.mantenimiento.LineasNegocioDTO(\
            l.idLineaNegocio, l.lineaNegocio, l.activo, u.idUnidadEjecucion, u.nombre) FROM CtLineasNegocio l INNER JOIN CtUnidadesEjecucion u \
            ON l.idUnidadEjecucion = u.idUnidadEjecucion WHERE l.lineaNegocio like %:userTextFilter%\
            """)
    Page<LineasNegocioDTO> findAllByFilter(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = """
            SELECT new es.futurespace.intranet.dto.mantenimiento.LineasNegocioDTO(\
            l.idLineaNegocio, l.lineaNegocio, l.activo, u.idUnidadEjecucion, u.nombre) FROM CtLineasNegocio l INNER JOIN CtUnidadesEjecucion u \
            ON l.idUnidadEjecucion = u.idUnidadEjecucion WHERE l.lineaNegocio like %:userTextFilter% AND l.activo = true\
            """)
    Page<LineasNegocioDTO> findAllByFilterActivos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Modifying
    @Query(value = "UPDATE CtLineasNegocio l SET l.activo = false WHERE l.idLineaNegocio = :id")
    void deactivateById(@Param("id") Integer id);

    @Modifying
    @Query(value = "UPDATE CtLineasNegocio l SET l.activo = true WHERE l.idLineaNegocio = :id")
    void activateById(@Param("id") Integer id);
}