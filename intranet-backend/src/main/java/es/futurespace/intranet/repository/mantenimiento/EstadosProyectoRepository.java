package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.ClClientes_beca;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface EstadosProyectoRepository extends JpaRepository<CtEstadosProyecto, Integer> {

    @Query(value = """
            SELECT ep FROM CtEstadosProyecto ep WHERE ep.fechaBaja is NULL or ep.fechaAlta < current_date and\
             ep.idCiaUsuarioBaja is null AND ep.idEstadoProyecto NOT IN (:ids) ORDER BY ep.nombre ASC\
            """)
    Page<CtEstadosProyecto> findAllEstadosProyectoActivos(Pageable pageable, @Param("ids") Integer... estados);

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep  ORDER BY ep.nombre ASC")
    Page<CtEstadosProyecto>  findAllEstadosProyecto(Pageable pageable,@Param("ids") Integer... estados);

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep WHERE ep.idEstadoProyecto NOT IN (:ids) ORDER BY ep.nombre ASC")
    Page<CtEstadosProyecto>  findAllEstadosNotAdmin(Pageable pageable,@Param("ids") Integer... estados);

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep WHERE ep.idEstadoProyecto IN (:ids)")
    List<CtEstadosProyecto> getEstadosProyectoById(@Param("ids") Integer... estados);
    @Query(value = """
            SELECT ep FROM CtEstadosProyecto ep WHERE ep.fechaBaja is NULL or ep.fechaAlta < current_date and\
             ep.idCiaUsuarioBaja is null AND ep.idEstadoProyecto NOT IN (:ids) ORDER BY ep.nombre ASC\
            """)
    List<CtEstadosProyecto> findAllEstadosProyectoActivos(@Param("ids") Integer... estados);
    //Añado el order by
    @Query(value = "SELECT ep FROM CtEstadosProyecto ep ORDER BY ep.nombre ASC")
    List<CtEstadosProyecto>  findAllEstadosProyecto(@Param("ids") Integer... estados);

    boolean existsByNombre(String nombre);

    /**
     * Query para conseguir todos los estados de los proyectos.
     * @return
     */
    @Query(value = "SELECT td FROM CtEstadosProyecto td ORDER BY td.nombre ASC")
    List<CtEstadosProyecto> findAll();

    // Estados de proyecto desde la fecha de alta o modificación
    Page<CtEstadosProyecto> findByFechaAltaGreaterThanEqualOrFechaModiGreaterThanEqual(LocalDateTime fechaAlta, LocalDateTime fechaModi, Pageable pageable);


}
