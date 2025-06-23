package es.futurespace.intranet.repository.mantenimiento.cliente;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
@Transactional
public interface CtTiposActividadBecaRepository extends JpaRepository<CtTiposActividad, Integer> {

    Page<CtTiposActividad> findByFechaAltaBetween(Date startDate, Date endDate, Pageable pageable);

    Page<CtTiposActividad> findByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Pageable pageable);

    Page<CtTiposActividad> findByFechaModiBetween(Date startDate, Date endDate, Pageable pageable);

}
