package es.futurespace.intranet.repository.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
@Transactional
public interface CaTiposJornadasRepository extends JpaRepository<CaTiposJornadas, Integer> {

    Page<CaTiposJornadas> findByIdCiaUsuarioAltaAndFechaAltaBetween(
            Integer idCiaUsuarioAlta,
            Date fechaInicio,
            Date fechaFin,
            Pageable pageable);

    Page<CaTiposJornadas> findByFechaModiGreaterThanEqual(Date fechaModi, Pageable pageable);

    Page<CaTiposJornadas> findByPeriodoAplicacion(Integer periodoAplicacion, Pageable pageable);

}
