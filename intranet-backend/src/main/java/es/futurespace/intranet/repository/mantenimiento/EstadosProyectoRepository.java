package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

public interface EstadosProyectoRepository extends JpaRepository<CtEstadosProyecto, Integer> {

    List<CtEstadosProyecto> findByOrderByNombreAsc();

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep where ep.fechaBaja = null ")
    List<CtEstadosProyecto> getAllNotFbaja();

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep WHERE ep.idEstadosProyecto =: idEstadosProyecto")
    CtEstadosProyecto getEstadoProyectoById(@Param("idEstadosPryecto") Integer idEstadosProyecto);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtEstadosProyecto ct SET ct.nombre = :nombre, " +
            "ct.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE ct.idEstadosProyecto = :idEstadosProyecto")
    void updateEstadosProyecto(@Param("idEstadosProyecto") Integer idEstadosProyecto,
                            @Param("nombre") String nombre,
                            @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtEstadosProyecto ct SET ct.fechaBaja = :fechaBaja, " +
            "ct.idCiaUsuarioBaja = :idCiaUsuarioBaja " +
            "WHERE ct.idEstadosProyecto = :idEstadosProyecto")
    void dischargeEstadosProyecto(@Param("idEstadosProyecto") Integer idEstadosProyecto,
                               @Param("fechaBaja") Date fechaBaja,
                               @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);
}
