package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidadRent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface RtEstadosRentabilidadRentBecaRepository extends JpaRepository<RtEstadosRentabilidadRent, Integer> {


    Page<RtEstadosRentabilidadRent> findByFechaModiGreaterThanEqual(LocalDate fecha, Pageable pageable);

    Optional<RtEstadosRentabilidadRent> findById(Integer idProyecto);

    Page<RtEstadosRentabilidadRent> findByFechaAltaBetween(LocalDate fechaInicio, LocalDate fechaFin, Pageable pageable);

    Page<RtEstadosRentabilidadRent> findByRentabilidadMinimaObjetivoAndRentabilidadInicial(
            BigDecimal rentabilidadMinimaObjetivo,
            BigDecimal rentabilidadInicial,
            Pageable pageable);


}
