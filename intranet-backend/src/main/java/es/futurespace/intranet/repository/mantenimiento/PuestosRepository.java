package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;


@Transactional
public interface PuestosRepository extends JpaRepository<CtPuestos, Integer> {

	@Query(value = "SELECT p FROM CtPuestos p" +
			" WHERE (p.fechaBaja is null OR p.fechaBaja > NOW()) ORDER BY p.nombre ASC")
	List<CtPuestos> searchActives();

}
