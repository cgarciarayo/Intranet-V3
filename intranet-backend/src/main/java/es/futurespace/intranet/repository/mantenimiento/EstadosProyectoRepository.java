package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.util.List;

public interface EstadosProyectoRepository extends JpaRepository<CtEstadosProyecto, Integer> {

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep WHERE ep.fechaBaja is NULL or ep.fechaAlta < current_date and" +
            " ep.idCiaUsuarioBaja is null AND ep.idEstadoProyecto NOT IN (:ids)")
    Page<CtEstadosProyecto> findAllEstadosProyectoActivos(Pageable pageable, @Param("ids") Integer... estados);
/*
 @Query(value = "SELECT * FROM CO_COMPANIA co LEFT OUTER JOIN CT_SECTORES s ON co.idSector = s.idSector" +
            " WHERE CAST(co.idCompania as CHAR) LIKE %:userTextFilter% and co.fechaBaja is null or co.nombre LIKE %:userTextFilter% and co.fechaBaja is null " +
            "or co.cif LIKE %:userTextFilter% and co.fechaBaja is null or s.nombre LIKE %:userTextFilter%", nativeQuery = true)
    Page<CoCompania> findCoCompaniaPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);

 */
    @Query(value = "SELECT ep FROM CtEstadosProyecto ep")
    Page<CtEstadosProyecto>  findAllEstadosProyecto(Pageable pageable,@Param("ids") Integer... estados);

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep WHERE ep.idEstadoProyecto NOT IN (:ids)")
    Page<CtEstadosProyecto>  findAllEstadosNotAdmin(Pageable pageable,@Param("ids") Integer... estados);

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep WHERE ep.idEstadoProyecto IN (:ids)")
    List<CtEstadosProyecto> getEstadosProyectoById(@Param("ids") Integer... estados);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtEstadosProyecto ct SET ct.nombre = :nombre, " +
            "ct.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE ct.idEstadoProyecto = :idEstadoProyecto")
    void updateEstadosProyecto(@Param("idEstadoProyecto") Integer idEstadoProyecto,
                               @Param("nombre") String nombre,
                               @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    boolean existsByNombre(String nombre);
}
