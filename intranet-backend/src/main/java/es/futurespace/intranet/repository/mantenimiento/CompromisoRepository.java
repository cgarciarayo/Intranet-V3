package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.Compromiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface CompromisoRepository extends JpaRepository<Compromiso, Long> {

	public Compromiso findByDescripcion(String descripcion);

	public List<Compromiso> findByfechaBajaIsNull();
}
