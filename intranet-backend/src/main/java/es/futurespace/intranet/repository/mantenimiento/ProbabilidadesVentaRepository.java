package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
public interface ProbabilidadesVentaRepository extends JpaRepository<CtProbabilidadesVenta, Integer> {


    @Modifying
    @Query(value = "SELECT ct FROM CtProbabilidadesVenta ct WHERE ct.fechaBaja is null OR ct.fechaBaja > current_date AND " +
            "ct.idCiaUsuarioBaja is null ORDER BY ct.idProbabilidadesVenta ASC")
    List<CtProbabilidadesVenta> findAllActive();

    CtProbabilidadesVenta findCtProbabilidadesVentaByProbabilidad(Integer probabilidad);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtProbabilidadesVenta ct SET ct.probabilidad = :probabilidad, " +
            "ct.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE ct.idProbabilidadesVenta = :idProbabilidadesVenta")
    void updateProbabilidadesVenta(@Param("idProbabilidadesVenta") Integer idProbabilidadesVenta,
                                   @Param("probabilidad") Integer probabilidad,
                                   @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtProbabilidadesVenta ct SET ct.fechaBaja = :fechaBaja, " +
            "ct.idCiaUsuarioBaja = :idCiaUsuarioBaja " +
            "WHERE ct.idProbabilidadesVenta = :idProbabilidadesVenta")
    void dischargeProbabilidadesVenta(@Param("idProbabilidadesVenta") Integer idProbabilidadesVenta,
                                      @Param("fechaBaja") Date fechaBaja,
                                      @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);
}
