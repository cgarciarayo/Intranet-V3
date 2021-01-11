package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadVentas;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
public interface ProbabilidadVentasRepository extends JpaRepository<CtProbabilidadVentas, Integer> {

    List<CtProbabilidadVentas> findByOrderByProbabilidadAsc();
    @Modifying
    @Transactional
    @Query(value = "UPDATE CtProbabilidadVentas ct SET ct.probabilidad = :probabilidad, " +
            "ct.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE ct.idProbabilidadVentas = :idProbabilidadVentas")
    void updateProbabilidadVentas(@Param("idProbabilidadVentas") Integer idProbabilidadVentas,
                            @Param("probabilidad") Integer probabilidad,
                            @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtProbabilidadVentas ct SET ct.fechaBaja = :fechaBaja, " +
            "ct.idCiaUsuarioBaja = :idCiaUsuarioBaja " +
            "WHERE ct.idProbabilidadVentas = :idProbabilidadVentas")
    void dischargeProbabilidadVentas(@Param("idProbabilidadVentas") Integer idProbabilidadVentas,
                               @Param("fechaBaja") Date fechaBaja,
                               @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);
}
