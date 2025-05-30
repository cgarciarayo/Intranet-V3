package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidadRent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

public interface RtEstadosRentabilidadRentService {
    public Page<RtEstadosRentabilidadRent> all(Pageable pageable);

    public Page<RtEstadosRentabilidadRent> findByFechaModiAfter(LocalDate fecha, Pageable pageable);

    public RtEstadosRentabilidadRent patchRentabilidad(Integer idProyecto, Map<String, Object> updates);

    Page<RtEstadosRentabilidadRent> findByFechaAltaBetween(LocalDate fechaInicio, LocalDate fechaFin, Pageable pageable);

    Page<RtEstadosRentabilidadRent> findByRentabilidadMinimaObjetivoAndRentabilidadInicial(
            BigDecimal rentabilidadMinimaObjetivo,
            BigDecimal rentabilidadInicial,
            Pageable pageable);

    RtEstadosRentabilidadRent crearEstado(RtEstadosRentabilidadRent nuevoEstado);
}
