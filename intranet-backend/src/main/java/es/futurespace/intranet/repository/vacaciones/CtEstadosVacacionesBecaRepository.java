package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface CtEstadosVacacionesBecaRepository extends JpaRepository<CtEstadosVacaciones, Integer> {
}
