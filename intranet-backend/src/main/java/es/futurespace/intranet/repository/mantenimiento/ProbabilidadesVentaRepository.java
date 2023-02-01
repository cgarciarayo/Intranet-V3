package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProbabilidadesVentaRepository extends JpaRepository<CtProbabilidadesVenta, Integer> {


    boolean existsByProbabilidad(Integer probabilidad);

    List<CtProbabilidadesVenta> findCtProbabilidadesVentaByFechaBajaIsNull();

}
