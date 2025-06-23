package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.repository.mantenimiento.cliente.CtTiposActividadBecaRepository;
import jakarta.transaction.Transactional;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@Log4j2
public class CtTiposActividadBecaServiceImpl implements CtTiposActividadBecaService {

    @Autowired
    private CtTiposActividadBecaRepository ctTiposActividadBecaRepository;

    @Override
    @Transactional // La transacción es de solo lectura ya que solo se obtienen datos
    public Page<CtTiposActividad> getAllTiposActividad(Pageable pageable) {
        log.info("Obteniendo todos los tipos de actividad de forma paginada. Página: {}, Tamaño: {}", pageable.getPageNumber(), pageable.getPageSize());
        return ctTiposActividadBecaRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public Page<CtTiposActividad> getByFechaAltaBetween(Date startDate, Date endDate, Pageable pageable) {
        log.info("Buscando tipos de actividad por fechaAlta entre {} y {}. Página: {}, Tamaño: {}",
                startDate, endDate, pageable.getPageNumber(), pageable.getPageSize());
        return ctTiposActividadBecaRepository.findByFechaAltaBetween(startDate, endDate, pageable);
    }

    @Override
    @Transactional
    public Page<CtTiposActividad> getByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Pageable pageable) {
        log.info("Buscando tipos de actividad por idCiaUsuarioAlta: {}. Página: {}, Tamaño: {}",
                idCiaUsuarioAlta, pageable.getPageNumber(), pageable.getPageSize());
        return ctTiposActividadBecaRepository.findByIdCiaUsuarioAlta(idCiaUsuarioAlta, pageable);
    }

    @Override
    @Transactional
    public Page<CtTiposActividad> getByFechaModiBetween(Date startDate, Date endDate, Pageable pageable) {
        log.info("Buscando tipos de actividad por fechaModi entre {} y {}. Página: {}, Tamaño: {}",
                startDate, endDate, pageable.getPageNumber(), pageable.getPageSize());
        return ctTiposActividadBecaRepository.findByFechaModiBetween(startDate, endDate, pageable);
    }

    @Override
    @Transactional
    public CtTiposActividad patchTipoActividad(Integer idTipoActividad, Map<String, Object> updates) {
        log.info("Iniciando PATCH para el tipo de actividad con ID: {}", idTipoActividad);

        return ctTiposActividadBecaRepository.findById(idTipoActividad)
                .map(actividadExistente -> {
                    boolean updated = false; // Bandera para saber si se hizo alguna actualización

                    for (Map.Entry<String, Object> entry : updates.entrySet()) {
                        String key = entry.getKey();
                        Object value = entry.getValue();

                        switch (key) {
                            case "nombre":
                                if (value instanceof String) {
                                    actividadExistente.setNombre((String) value);
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'nombre'. Se esperaba String, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'nombre' debe ser String.");
                                }
                                break;
                            case "idCiaUsuarioModi": // Permite actualizar manualmente quién lo modificó
                                if (value instanceof Integer) {
                                    actividadExistente.setIdCiaUsuarioModi((Integer) value);
                                    updated = true;
                                } else if (value instanceof Number) { // Permite números que no sean Integer directos (ej. 1.0)
                                    actividadExistente.setIdCiaUsuarioModi(((Number) value).intValue());
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'idCiaUsuarioModi'. Se esperaba Integer, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'idCiaUsuarioModi' debe ser un número entero.");
                                }
                                break;
                            case "fechaBaja": // Permite dar de baja o revertir la baja
                                // Asume que la fecha de baja puede venir como String "yyyy-MM-dd HH:mm:ss" o null
                                if (value == null) {
                                    actividadExistente.setFechaBaja(null);
                                    updated = true;
                                } else if (value instanceof String) {
                                    try {
                                        // Usa un SimpleDateFormat para parsear la fecha completa
                                        // Ajusta el formato si los datos de entrada pueden ser diferentes
                                        actividadExistente.setFechaBaja(new Date(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse((String) value).getTime()));
                                        updated = true;
                                    } catch (java.text.ParseException e) {
                                        log.warn("Formato de fecha incorrecto para 'fechaBaja'. Se esperaba 'yyyy-MM-dd HH:mm:ss'. Recibido: {}", value);
                                        throw new IllegalArgumentException("El campo 'fechaBaja' tiene un formato de fecha incorrecto. Use 'yyyy-MM-dd HH:mm:ss'.");
                                    }
                                } else if (value instanceof Date) { // Si el JSON ya mapea a Date directamente
                                    actividadExistente.setFechaBaja((Date) value);
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'fechaBaja'. Se esperaba String o Date, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'fechaBaja' debe ser una fecha en formato String 'yyyy-MM-dd HH:mm:ss' o null.");
                                }
                                break;
                            case "idCiaUsuarioBaja": // Permite actualizar quién dio de baja
                                if (value == null) {
                                    actividadExistente.setIdCiaUsuarioBaja(null);
                                    updated = true;
                                } else if (value instanceof Integer) {
                                    actividadExistente.setIdCiaUsuarioBaja((Integer) value);
                                    updated = true;
                                } else if (value instanceof Number) {
                                    actividadExistente.setIdCiaUsuarioBaja(((Number) value).intValue());
                                    updated = true;
                                } else {
                                    log.warn("Valor incorrecto para 'idCiaUsuarioBaja'. Se esperaba Integer o null, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'idCiaUsuarioBaja' debe ser un número entero o null.");
                                }
                                break;
                            // Campos que generalmente NO se actualizan con PATCH o se manejan automáticamente:
                            // idTipoActividad (PK), fechaAlta (set by creation), idCiaUsuarioAlta (set by creation)
                            // fechaModi (se actualiza automáticamente en este método)
                            default:
                                log.warn("Campo '{}' no reconocido o no permitido para PATCH en CtTiposActividad.", key);
                                // Opcional: lanzar una excepción si un campo no permitido es enviado
                                // throw new IllegalArgumentException("Campo no permitido para actualización: " + key);
                                break;
                        }
                    }

                    // Si se realizó alguna actualización, establecer la fecha de modificación
                    if (updated) {
                        actividadExistente.setFechaModi(new Date()); // Fecha de modificación actual
                        log.info("Tipo de actividad con ID {} actualizado. Fecha de modificación establecida a: {}", idTipoActividad, actividadExistente.getFechaModi());
                    } else {
                        log.info("No se realizaron cambios en el tipo de actividad con ID {}. Fecha de modificación no actualizada.", idTipoActividad);
                    }

                    return ctTiposActividadBecaRepository.save(actividadExistente);
                })
                .orElseThrow(() -> {
                    log.error("Tipo de actividad con ID {} no encontrado para PATCH.", idTipoActividad);
                    return new NoSuchElementException("No se encontró el tipo de actividad con ID: " + idTipoActividad);
                });
    }

    @Override
    @Transactional
    public CtTiposActividad createTipoActividad(CtTiposActividad nuevoTipoActividad) {
        log.info("Iniciando la creación de un nuevo tipo de actividad: {}", nuevoTipoActividad.getNombre());

        // Asegurarse de que el ID sea nulo para que la base de datos lo genere automáticamente
        if (nuevoTipoActividad.getIdTipoActividad() != null) {
            log.warn("Se proporcionó un ID ({}) para un nuevo tipo de actividad. Se ignorará y se generará uno nuevo.", nuevoTipoActividad.getIdTipoActividad());
            nuevoTipoActividad.setIdTipoActividad(null);
        }

        // Establecer la fecha de alta automáticamente al momento actual
        Date now = new Date();
        nuevoTipoActividad.setFechaAlta(now);

        // Opcional: Si fechaModi debe ser igual a fechaAlta en la creación, si no se proporciona
        if (nuevoTipoActividad.getFechaModi() == null) {
            nuevoTipoActividad.setFechaModi(now);
        }

        // Asegurarse de que los campos de baja estén nulos en la creación de un nuevo registro activo
        nuevoTipoActividad.setFechaBaja(null);
        nuevoTipoActividad.setIdCiaUsuarioBaja(null);


        // Validaciones básicas antes de guardar (puedes añadir más si es necesario)
        if (nuevoTipoActividad.getNombre() == null || nuevoTipoActividad.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del tipo de actividad es obligatorio.");
        }
        if (nuevoTipoActividad.getIdCiaUsuarioAlta() == null) {
            throw new IllegalArgumentException("El ID de la compañía del usuario de alta es obligatorio.");
        }


        CtTiposActividad savedActividad = ctTiposActividadBecaRepository.save(nuevoTipoActividad);
        log.info("Tipo de actividad creado exitosamente con ID: {}", savedActividad.getIdTipoActividad());
        return savedActividad;
    }

}
