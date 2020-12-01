package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface UnidadEjecucionRepository extends JpaRepository<CtUnidadesEjecucion, Integer> {

	@Query(value = "SELECT p FROM CtUnidadesEjecucion p" +
			" WHERE (p.fechaBaja is null OR p.fechaBaja > NOW()) ORDER BY p.nombre ASC")
	List<CtUnidadesEjecucion> searchActives();

	@Query (nativeQuery = true, value = "SELECT * " +
			" FROM EM_EMPLEADOS where ID_EMPLEADO_CIA = :idEmpleado")
	Object [] findPMorDirector (@Param("idEmpleado") Integer idEmpleado);

}
