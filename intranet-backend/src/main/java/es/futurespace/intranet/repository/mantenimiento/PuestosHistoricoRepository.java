package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestosH;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Transactional
@Repository
public interface PuestosHistoricoRepository extends JpaRepository<CtPuestosH, Integer> {

    @Query("SELECT pu.costeHora FROM CtPuestosH pu WHERE pu.idPuesto = :id AND pu.costeHora IS NOT NULL AND :proyectoFechaInicio BETWEEN pu.fechaInicioAplicacion AND COALESCE(pu.fechaFinAplicacion, CURRENT_DATE) ORDER BY pu.fechaModi DESC")
    Double findHistoricalPuestoByDate(@Param("id") Integer id, @Param("proyectoFechaInicio") Date proyectoFechaInicio);
}
