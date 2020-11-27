package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface CompromisoRepository extends JpaRepository<CtCompromisos, Long> {

	public CtCompromisos findByNombre(String nombre);

	public List<CtCompromisos> findByfechaBajaIsNull();

	@Query(value = "SELECT p FROM CtCompromisos p" +
			" WHERE (p.fechaBaja is null OR p.fechaBaja > NOW()) ORDER BY p.nombre ASC")
	public List<CtCompromisos> searchActives();
}
