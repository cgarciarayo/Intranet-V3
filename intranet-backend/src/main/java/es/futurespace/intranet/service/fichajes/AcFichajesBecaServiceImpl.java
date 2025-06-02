package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesCreateDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesUpdateDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcTipoFichaje;
import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.AcFichajesBecaRepository;
import es.futurespace.intranet.repository.fichajes.AcTipoFichajeBecaRepository;
import es.futurespace.intranet.repository.fichajes.AcTipoProcedenciaBecaRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.enums.ErroresEnum;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Log4j2
public class AcFichajesBecaServiceImpl implements AcFichajesBecaService {

    private final AcFichajesBecaRepository fichajesRepository;
    private final AcTipoFichajeBecaRepository tipoFichajeRepository;
    private final AcTipoProcedenciaBecaRepository tipoProcedenciaRepository;
    private final EmpleadosRepository empleadosRepository;

    @Autowired
    public AcFichajesBecaServiceImpl(AcFichajesBecaRepository fichajesRepository,
                                     AcTipoFichajeBecaRepository tipoFichajeRepository,
                                     AcTipoProcedenciaBecaRepository tipoProcedenciaRepository,
                                     EmpleadosRepository empleadosRepository) {
        this.fichajesRepository = fichajesRepository;
        this.tipoFichajeRepository = tipoFichajeRepository;
        this.tipoProcedenciaRepository = tipoProcedenciaRepository;
        this.empleadosRepository = empleadosRepository;
    }

    private Date adjustDateToDayStart(Date utilDate) {
        if (utilDate == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(utilDate);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private Date adjustDateToDayEnd(Date utilDate) {
        if (utilDate == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(utilDate);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }


    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajes> getAllFichajes(Pageable pageable) {
        return fichajesRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AcFichajes> getFichajeById(Integer id) {
        return fichajesRepository.findById(id);
    }

    @Override
    @Transactional
    public AcFichajes createFichaje(AcFichajesCreateDTO createDTO) throws IntranetException {
        log.info("Creando fichaje para empleado ID {}", createDTO.getIdCiaEmpleado());

        empleadosRepository.findByIdCiaEmpleado(createDTO.getIdCiaEmpleado())
                .orElseThrow(() -> new IntranetException("Empleado con ID " + createDTO.getIdCiaEmpleado() + " no encontrado."));
        AcTipoFichaje tipoFichaje = tipoFichajeRepository.findById(createDTO.getTipoFichajeId())
                .orElseThrow(() -> new IntranetException("Tipo de Fichaje con ID " + createDTO.getTipoFichajeId() + " no encontrado."));
        AcTipoProcedencia tipoProcedencia = tipoProcedenciaRepository.findById(createDTO.getTipoProcedenciaId())
                .orElseThrow(() -> new IntranetException("Tipo de Procedencia con ID " + createDTO.getTipoProcedenciaId() + " no encontrado."));

        AcFichajes nuevoFichaje = new AcFichajes();
        nuevoFichaje.setIdCiaEmpleado(createDTO.getIdCiaEmpleado());
        nuevoFichaje.setAcTipoFichaje(tipoFichaje);
        nuevoFichaje.setTarjeta(createDTO.getTarjeta());
        nuevoFichaje.setAcTipoProcedencia(tipoProcedencia);
        nuevoFichaje.setHoraFichaje(new Date());

        try {
            return fichajesRepository.save(nuevoFichaje);
        } catch (Exception e) {
            throw new IntranetException(("Error al guardar el fichaje: " + e.getMessage()).getClass(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajes> findByIdCiaEmpleado(Integer idCiaEmpleado, Pageable pageable) throws IntranetException {
        if (idCiaEmpleado == null) {
            throw new IntranetException("ID de empleado es obligatorio.");
        }
        empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                .orElseThrow(() -> new IntranetException("Empleado con ID " + idCiaEmpleado + " no encontrado."));
        return fichajesRepository.findByIdCiaEmpleado(idCiaEmpleado, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajes> findByIdCiaEmpleadoAndHoraFichajeBetween(Integer idCiaEmpleado, java.time.LocalDate fromLocalDate, java.time.LocalDate toLocalDate, Pageable pageable) throws IntranetException {
        if (idCiaEmpleado == null || fromLocalDate == null || toLocalDate == null) {
            throw new IntranetException("Empleado, fecha desde y fecha hasta son obligatorios.");
        }
        if (fromLocalDate.isAfter(toLocalDate)) {
            throw new IntranetException("Fecha 'desde' no puede ser posterior a fecha 'hasta'.");
        }
        empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                .orElseThrow(() -> new IntranetException("Empleado con ID " + idCiaEmpleado + " no encontrado."));

        // Ajustar fechas para cubrir días completos
        LocalDateTime fromDateTime = fromLocalDate.atStartOfDay(); // YYYY-MM-DD 00:00:00
        LocalDateTime toDateTime = toLocalDate.atTime(LocalTime.MAX);   // YYYY-MM-DD 23:59:59.999999999

        Date fromDate = Date.from(fromDateTime.atZone(ZoneId.systemDefault()).toInstant());
        Date toDate = Date.from(toDateTime.atZone(ZoneId.systemDefault()).toInstant());

        log.info("Buscando fichajes para empleado {} entre {} y {} (día completo)", idCiaEmpleado, fromDate, toDate);
        return fichajesRepository.findByIdCiaEmpleadoAndHoraFichajeBetween(idCiaEmpleado, fromDate, toDate, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajes> findByHoraFichajeAfter(java.time.LocalDate sinceLocalDate, Pageable pageable) throws IntranetException {
        if (sinceLocalDate == null) {
            throw new IntranetException("Fecha 'desde' es obligatoria.");
        }
        LocalDateTime sinceDateTimeEnd = sinceLocalDate.atTime(LocalTime.MAX); // YYYY-MM-DD 23:59:59.999999999
        Date sinceDateUtil = Date.from(sinceDateTimeEnd.atZone(ZoneId.systemDefault()).toInstant());

        log.info("Buscando fichajes con horaFichaje después de {} (fin del día)", sinceDateUtil);
        return fichajesRepository.findByHoraFichajeAfter(sinceDateUtil, pageable);
    }

    @Override
    @Transactional
    public Optional<AcFichajes> updateFichaje(Integer id, AcFichajesUpdateDTO updateDTO) throws IntranetException {
        log.info("Actualizando (PUT) fichaje con ID {}", id);

        Optional<AcFichajes> optionalFichaje = fichajesRepository.findById(id);
        if (optionalFichaje.isEmpty()) {
            return Optional.empty();
        }
        AcFichajes existingFichaje = optionalFichaje.get();
        empleadosRepository.findByIdCiaEmpleado(updateDTO.getIdCiaEmpleado())
                .orElseThrow(() -> new IntranetException("Empleado con ID " + updateDTO.getIdCiaEmpleado() + " no encontrado para actualización."));

        AcTipoFichaje tipoFichaje = tipoFichajeRepository.findById(updateDTO.getTipoFichajeId())
                .orElseThrow(() -> new IntranetException("Tipo de Fichaje con ID " + updateDTO.getTipoFichajeId() + " no encontrado para actualización."));

        AcTipoProcedencia tipoProcedencia = tipoProcedenciaRepository.findById(updateDTO.getTipoProcedenciaId())
                .orElseThrow(() -> new IntranetException("Tipo de Procedencia con ID " + updateDTO.getTipoProcedenciaId() + " no encontrado para actualización."));

        existingFichaje.setIdCiaEmpleado(updateDTO.getIdCiaEmpleado());
        existingFichaje.setAcTipoFichaje(tipoFichaje);
        existingFichaje.setTarjeta(updateDTO.getTarjeta());
        existingFichaje.setAcTipoProcedencia(tipoProcedencia);
        existingFichaje.setHoraFichaje(new Date());

        return Optional.of(fichajesRepository.save(existingFichaje));
    }


    @Override
    @Transactional
    public Optional<AcFichajes> patchFichaje(Integer id, Map<String, Object> updates) throws IntranetException {
        log.info("Actualizando (PATCH) fichaje con ID {} con updates: {}", id, updates.keySet());

        Optional<AcFichajes> optionalFichaje = fichajesRepository.findById(id);
        if (optionalFichaje.isEmpty()) {
            return Optional.empty();
        }

        AcFichajes existingFichaje = optionalFichaje.get();
        boolean modified = false;

        if (updates.containsKey("idCiaEmpleado")) {
            Integer newIdCiaEmpleado = (Integer) updates.get("idCiaEmpleado");
            empleadosRepository.findByIdCiaEmpleado(newIdCiaEmpleado)
                    .orElseThrow(() -> new IntranetException("Empleado (idCiaEmpleado) con ID " + newIdCiaEmpleado + " no encontrado para PATCH."));
            existingFichaje.setIdCiaEmpleado(newIdCiaEmpleado);
            modified = true;
        }

        if (updates.containsKey("tipoFichajeId")) {
            Integer tipoFichajeId = (Integer) updates.get("tipoFichajeId");
            AcTipoFichaje tipoFichaje = tipoFichajeRepository.findById(tipoFichajeId)
                    .orElseThrow(() -> new IntranetException("Tipo de Fichaje con ID " + tipoFichajeId + " no encontrado para PATCH."));
            existingFichaje.setAcTipoFichaje(tipoFichaje);
            modified = true;
        }

        if (updates.containsKey("tarjeta")) {
            existingFichaje.setTarjeta((String) updates.get("tarjeta"));
            modified = true;
        }

        if (updates.containsKey("tipoProcedenciaId")) {
            Integer tipoProcedenciaId = (Integer) updates.get("tipoProcedenciaId");
            AcTipoProcedencia tipoProcedencia = tipoProcedenciaRepository.findById(tipoProcedenciaId)
                    .orElseThrow(() -> new IntranetException("Tipo de Procedencia con ID " + tipoProcedenciaId + " no encontrado para PATCH."));
            existingFichaje.setAcTipoProcedencia(tipoProcedencia);
            modified = true;
        }

        if (updates.containsKey("horaFichaje")) {
            Object horaValue = updates.get("horaFichaje");
            if (horaValue == null) {
                existingFichaje.setHoraFichaje(null);
                log.debug("Estableciendo horaFichaje a null para ID {}", id);
            } else if (horaValue instanceof Number) {
                existingFichaje.setHoraFichaje(new Date(((Number) horaValue).longValue()));
                log.debug("Estableciendo horaFichaje desde timestamp para ID {}", id);
            } else if (horaValue instanceof String) {
                // formato: "2025-05-23T10:15:30Z"
                try {
                    Instant instant = Instant.parse((String) horaValue);
                    existingFichaje.setHoraFichaje(Date.from(instant));
                    log.debug("Estableciendo horaFichaje desde String ISO 8601 '{}' para ID {}", horaValue, id);

                } catch (Exception e) {
                    log.warn("No se pudo parsear la cadena de horaFichaje '{}' para ID {}: {}. No se actualiza horaFichaje.", horaValue, id, e.getMessage());
                    throw new IntranetException("Formato de horaFichaje inválido: " + horaValue);
                }
            } else {
                log.warn("Tipo inesperado para horaFichaje en PATCH para ID {}: {}", id, horaValue.getClass().getName());
            }
            modified = true;
        }
        if (modified) {
            log.debug("Guardando cambios en fichaje ID {}", id);
            try {
                AcFichajes saved = fichajesRepository.save(existingFichaje);
                return Optional.of(saved);
            } catch (Exception e) {
                log.error("Error al actualizar el fichaje (PATCH) con ID {}: {}", id, e.getMessage(), e);
                throw new IntranetException(("Error al actualizar el fichaje: " + e.getMessage()).getClass(), e);
            }
        } else {
            log.info("No se realizaron modificaciones válidas en el PATCH para fichaje ID {}", id);
            return Optional.of(existingFichaje);
        }
    }

    private Integer convertToInteger(Object value, String fieldName) throws IntranetException {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                throw new IntranetException("Valor para '" + fieldName + "' no es un número válido: " + value);
            }
        }
        throw new IntranetException("Tipo inesperado para '" + fieldName + "': " + value.getClass().getName());
    }
}