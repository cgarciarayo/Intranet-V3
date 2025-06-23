package es.futurespace.intranet.service.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.repository.mantenimiento.calendario.CaTiposJornadasRepository;
import jakarta.transaction.Transactional;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@Log4j2
public class CaTiposJornadasServiceImpl implements CaTiposJornadasService {

    @Autowired
    private CaTiposJornadasRepository caTiposJornadasRepository;

    @Override
    public Page<CaTiposJornadas> getAllTiposJornadas(Pageable pageable) {
        log.info("Obteniendo todos los tipos de jornada de forma paginada. Página: {}, Tamaño: {}", pageable.getPageNumber(), pageable.getPageSize());
        return caTiposJornadasRepository.findAll(pageable);
    }

    @Override
    public Page<CaTiposJornadas> findByIdCiaUsuarioAltaAndFechaAltaBetween(
            Integer idCiaUsuarioAlta,
            Date fechaInicio,
            Date fechaFin,
            Pageable pageable) {
        log.info("Buscando tipos de jornada por idCiaUsuarioAlta: {} y rango de fechaAlta entre {} y {}. Página: {}, Tamaño: {}",
                idCiaUsuarioAlta, fechaInicio, fechaFin, pageable.getPageNumber(), pageable.getPageSize());
        return caTiposJornadasRepository.findByIdCiaUsuarioAltaAndFechaAltaBetween(idCiaUsuarioAlta, fechaInicio, fechaFin, pageable);
    }

    @Override
    public Page<CaTiposJornadas> findByFechaModiGreaterThanEqual(Date fechaModi, Pageable pageable) {
        log.info("Buscando tipos de jornada con fechaModi mayor o igual que {}. Página: {}, Tamaño: {}",
                fechaModi, pageable.getPageNumber(), pageable.getPageSize());
        return caTiposJornadasRepository.findByFechaModiGreaterThanEqual(fechaModi, pageable);
    }

    @Override
    @Transactional
    public CaTiposJornadas patchTipoJornada(Integer idTipoJornada, Map<String, Object> updates) {
        log.info("Iniciando PATCH para el tipo de jornada con ID: {}", idTipoJornada);

        return caTiposJornadasRepository.findById(idTipoJornada)
                .map(jornadaExistente -> {
                    boolean updated = false;

                    for (Map.Entry<String, Object> entry : updates.entrySet()) {
                        String key = entry.getKey();
                        Object value = entry.getValue();

                        switch (key) {
                            case "nombre":
                                if (value instanceof String) {
                                    jornadaExistente.setNombre((String) value);
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'nombre'. Se esperaba String, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'nombre' debe ser String.");
                                }
                                break;
                            case "horas":
                                if (value instanceof Number) {
                                    jornadaExistente.setHoras(new BigDecimal(String.valueOf(value)));
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'horas'. Se esperaba un número, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'horas' debe ser un número.");
                                }
                                break;
                            case "periodoAplicacion":
                                if (value instanceof Integer) {
                                    jornadaExistente.setPeriodoAplicacion((Integer) value);
                                    updated = true;
                                } else if (value instanceof Number) {
                                    jornadaExistente.setPeriodoAplicacion(((Number) value).intValue());
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'periodoAplicacion'. Se esperaba Integer, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'periodoAplicacion' debe ser un número entero.");
                                }
                                break;
                            case "idOficina":
                                if (value instanceof Integer) {
                                    jornadaExistente.setIdOficina((Integer) value);
                                    updated = true;
                                } else if (value instanceof Number) {
                                    jornadaExistente.setIdOficina(((Number) value).intValue());
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'idOficina'. Se esperaba Integer, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'idOficina' debe ser un número entero.");
                                }
                                break;
                            case "idCiaUsuarioModi":
                                if (value instanceof Integer) {
                                    jornadaExistente.setIdCiaUsuarioModi((Integer) value);
                                    updated = true;
                                } else if (value instanceof Number) {
                                    jornadaExistente.setIdCiaUsuarioModi(((Number) value).intValue());
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'idCiaUsuarioModi'. Se esperaba Integer, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'idCiaUsuarioModi' debe ser un número entero.");
                                }
                                break;
                            case "activo":
                                if (value instanceof Boolean) {
                                    jornadaExistente.setActivo((Boolean) value);
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'activo'. Se esperaba Boolean, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'activo' debe ser un valor booleano (true/false).");
                                }
                                break;
                            default:
                                log.warn("Campo '{}' no reconocido o no permitido para PATCH.", key);
                                break;
                        }
                    }

                    if (updated) {
                        jornadaExistente.setFechaModi(new Date()); // Se actualiza la fecha de modificación al momento actual
                        log.info("Tipo de jornada con ID {} actualizado. Fecha de modificación establecida a: {}", idTipoJornada, jornadaExistente.getFechaModi());
                    } else {
                        log.info("No se realizaron cambios en el tipo de jornada con ID {}. Fecha de modificación no actualizada.", idTipoJornada);
                    }

                    return caTiposJornadasRepository.save(jornadaExistente);
                })
                .orElseThrow(() -> {
                    log.error("Tipo de jornada con ID {} no encontrado para PATCH.", idTipoJornada);
                    return new NoSuchElementException("No se encontró el tipo de jornada con ID: " + idTipoJornada);
                });
    }

    @Override
    public Page<CaTiposJornadas> findByPeriodoAplicacion(Integer periodoAplicacion, Pageable pageable) {
        log.info("Buscando tipos de jornada por periodoAplicacion: {}. Página: {}, Tamaño: {}",
                periodoAplicacion, pageable.getPageNumber(), pageable.getPageSize());
        return caTiposJornadasRepository.findByPeriodoAplicacion(periodoAplicacion, pageable);
    }

    @Override
    @Transactional
    public CaTiposJornadas createTipoJornada(CaTiposJornadas nuevoTipoJornada) {
        log.info("Iniciando la creación de un nuevo tipo de jornada: {}", nuevoTipoJornada.getNombre());

        if (nuevoTipoJornada.getIdTipoJornada() != null) {
            log.warn("Se proporcionó un ID para un nuevo tipo de jornada. Se ignorará y se generará uno nuevo.");
            nuevoTipoJornada.setIdTipoJornada(null); // Asegura que el ID se genere automáticamente
        }

        nuevoTipoJornada.setFechaAlta(new Date());

        if (nuevoTipoJornada.getFechaModi() == null) {
            nuevoTipoJornada.setFechaModi(nuevoTipoJornada.getFechaAlta());
        }

        if (nuevoTipoJornada.getActivo() == null) {
            nuevoTipoJornada.setActivo(true);
        }

        if (nuevoTipoJornada.getNombre() == null || nuevoTipoJornada.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del tipo de jornada es obligatorio.");
        }
        if (nuevoTipoJornada.getHoras() == null || nuevoTipoJornada.getHoras().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Las horas son obligatorias y deben ser un valor positivo.");
        }
        if (nuevoTipoJornada.getPeriodoAplicacion() == null) {
            throw new IllegalArgumentException("El periodo de aplicación es obligatorio.");
        }
        if (nuevoTipoJornada.getIdOficina() == null) {
            throw new IllegalArgumentException("El ID de la oficina es obligatorio.");
        }
        if (nuevoTipoJornada.getIdCiaUsuarioAlta() == null) {
            throw new IllegalArgumentException("El ID de la compañía de usuario de alta es obligatorio.");
        }


        CaTiposJornadas savedJornada = caTiposJornadasRepository.save(nuevoTipoJornada);
        log.info("Tipo de jornada creado exitosamente con ID: {}", savedJornada.getIdTipoJornada());
        return savedJornada;
    }

}
