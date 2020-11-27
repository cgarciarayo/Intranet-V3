package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadVentas;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProbabilidadVentasRepository extends JpaRepository<CtProbabilidadVentas, Integer> {

    public List<CtProbabilidadVentas> findByOrderByProbabilidadAsc();
}
