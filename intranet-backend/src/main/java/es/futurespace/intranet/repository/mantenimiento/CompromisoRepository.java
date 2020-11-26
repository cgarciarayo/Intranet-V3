package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface CompromisoRepository extends JpaRepository<CtCompromisos, Long> {

	public CtCompromisos findByNombre(String nombre);

	public List<CtCompromisos> findByfechaBajaIsNull();
}
