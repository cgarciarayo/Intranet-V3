package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidadRent;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRentBecaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class RtEstadosRentabilidadRentServiceImpl implements RtEstadosRentabilidadRentService{

    @Autowired
    private RtEstadosRentabilidadRentBecaRepository rtEstadosRentabilidadRentBecaRepository;


    @Override
     public Page<RtEstadosRentabilidadRent> all(Pageable pageable) {
         return rtEstadosRentabilidadRentBecaRepository.findAll(pageable);
     }


    // El método debe aceptar LocalDate
    public Page<RtEstadosRentabilidadRent> findByFechaModiAfter(LocalDate fecha, Pageable pageable) {
        return rtEstadosRentabilidadRentBecaRepository.findByFechaModiGreaterThanEqual(fecha, pageable);
    }

    @Override
    @Transactional
    public RtEstadosRentabilidadRent patchRentabilidad(Integer idProyecto, Map<String, Object> updates) {
        return rtEstadosRentabilidadRentBecaRepository.findById(idProyecto)
                .map(rentabilidadExistente -> {
                    updates.forEach((key, value) -> {
                        switch (key) {
                            case "valorOferta":
                                if (value instanceof Number) {
                                    rentabilidadExistente.setValorOferta(new BigDecimal(String.valueOf(value)));
                                }
                                break; // Se mantiene el break para salir del 'case'
                            case "rentabilidadMinimaObjetivo":
                                if (value instanceof Number) {
                                    rentabilidadExistente.setRentabilidadMinimaObjetivo(new BigDecimal(String.valueOf(value)));
                                }
                                break;
                            case "rentabilidadInicial":
                                if (value instanceof Number) {
                                    rentabilidadExistente.setRentabilidadInicial(new BigDecimal(String.valueOf(value)));
                                }
                                break;
                            case "rentabilidadActualFinal":
                                if (value instanceof Number) {
                                    rentabilidadExistente.setRentabilidadActualFinal(new BigDecimal(String.valueOf(value)));
                                }
                                break;
                            case "rentabilidadFechaFin":
                                if (value instanceof Number) {
                                    rentabilidadExistente.setRentabilidadFechaFin(new BigDecimal(String.valueOf(value)));
                                }
                                break;
                            case "fechaModi":
                                if (value instanceof String) {
                                    rentabilidadExistente.setFechaModi(LocalDate.parse((String) value));
                                } else if (value instanceof LocalDate) {
                                    rentabilidadExistente.setFechaModi((LocalDate) value);
                                }
                                break;
                            case "idCiaUsuarioModi":
                                if (value instanceof Number) {
                                    rentabilidadExistente.setIdCiaUsuarioModi(((Number) value).intValue());
                                }
                                break;
                            default:

                        }
                    });

                    // Esta lógica se mantiene para asegurar que fechaModi se actualice si no viene en el body
                    if (!updates.containsKey("fechaModi")) {
                        rentabilidadExistente.setFechaModi(LocalDate.now());
                    }

                    return rtEstadosRentabilidadRentBecaRepository.save(rentabilidadExistente);
                })
                // orElseThrow lanza una NoSuchElementException por defecto si el Optional está vacío
                // y no se proporciona un supplier de excepción específico.
                .orElseThrow(() -> new NoSuchElementException("No se encontró la rentabilidad con ID de proyecto: " + idProyecto));
    }

    @Override
    public Page<RtEstadosRentabilidadRent> findByFechaAltaBetween(LocalDate fechaInicio, LocalDate fechaFin, Pageable pageable) {
        return rtEstadosRentabilidadRentBecaRepository.findByFechaAltaBetween(fechaInicio, fechaFin, pageable);
    }

    @Override
    public Page<RtEstadosRentabilidadRent> findByRentabilidadMinimaObjetivoAndRentabilidadInicial(
            BigDecimal rentabilidadMinimaObjetivo,
            BigDecimal rentabilidadInicial,
            Pageable pageable) {
        return rtEstadosRentabilidadRentBecaRepository.findByRentabilidadMinimaObjetivoAndRentabilidadInicial(
                rentabilidadMinimaObjetivo,
                rentabilidadInicial,
                pageable
        );
    }

    public RtEstadosRentabilidadRent crearEstado(RtEstadosRentabilidadRent nuevoEstado) {
        // Establecer la fecha de alta si no viene en la petición
        if (nuevoEstado.getFechaAlta() == null) {
            nuevoEstado.setFechaAlta(LocalDate.now());
        }
        return rtEstadosRentabilidadRentBecaRepository.save(nuevoEstado);
    }


}
