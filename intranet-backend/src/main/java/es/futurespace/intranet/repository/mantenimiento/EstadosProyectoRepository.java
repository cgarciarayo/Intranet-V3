package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

public interface EstadosProyectoRepository extends JpaRepository<CtEstadosProyecto, Integer> {

    List<CtEstadosProyecto> findByOrderByNombreAsc();

    CtEstadosProyecto findByNombre(String nombre);

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep where ep.fechaBaja is NULL or ep.fechaAlta < current_date and" +
            " ep.idCiaUsuarioBaja is null")
    List<CtEstadosProyecto>  findAllEstadosProyectoActivos();

    //@Query(value = "SELECT * FROM CtEstadosProyecto")
    //List<CtEstadosProyecto>  findAllEstadosProyecto();

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep where ep.fechaBaja is NULL ")
    List<CtEstadosProyecto> getAllNotFbaja();

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep WHERE ep.idEstadoProyecto = :idEstadoProyecto")
    CtEstadosProyecto getEstadoProyectoById(@Param("idEstadoProyecto") Integer idEstadoProyecto);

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

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtEstadosProyecto ct SET ct.fechaBaja = null, ct.idCiaUsuarioBaja= null where ct.idEstadoProyecto = :idEstadoProyecto")
    void recreateProject(@Param("idEstadoProyecto") Integer idEstadoProyecto);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtEstadosProyecto ct SET ct.fechaBaja = :fechaBaja, " +
            "ct.idCiaUsuarioBaja = :idCiaUsuarioBaja " +
            "WHERE ct.idEstadoProyecto = :idEstadoProyecto")
    void dischargeEstadosProyecto(@Param("idEstadoProyecto") Integer idEstadoProyecto,
                                  @Param("fechaBaja") Date fechaBaja,
                                  @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);

    boolean existsByNombre(String nombre);
}
