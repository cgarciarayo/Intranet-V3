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


    boolean existsByProbabilidad(Integer probabilidad);


    List<CtProbabilidadesVenta> findCtProbabilidadesVentaByFechaBajaIsNull();



}
