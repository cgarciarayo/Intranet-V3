package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CtTiposProyectoCreateDTO;
import es.futurespace.intranet.dto.mantenimiento.CtTiposProyectoUpdateDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.CtTiposProyectoRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.PropertyUtils;

import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service("ctTiposProyectoNuevoService")
@Log4j2
public class CtTiposProyectoServiceImpl implements CtTiposProyectoService {

    private final CtTiposProyectoRepository tipoProyectoRepository;
    private final AuthenticationFacade principal;
    private final EmpleadosRepository empleadosRepository;

    public CtTiposProyectoServiceImpl(CtTiposProyectoRepository tipoProyectoRepository,
                                           AuthenticationFacade principal,
                                           EmpleadosRepository empleadosRepository) {
        this.tipoProyectoRepository = tipoProyectoRepository;
        this.principal = principal;
        this.empleadosRepository = empleadosRepository;
    }

    @Override
    @Transactional
    public CtTiposProyecto create(CtTiposProyectoCreateDTO createDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("Usuario {} ({}) intentando crear CtTiposProyecto con nombre: {}", userLoggedIn, userUidCia, createDTO.getNombre());

        // 1. Validación de negocio: Nombre único
        if (tipoProyectoRepository.existsByNombre(createDTO.getNombre())) {
            log.warn("Intento de crear CtTiposProyecto con nombre duplicado: {}", createDTO.getNombre());
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS);
        }

        CtTiposProyecto newTipoProyecto = new CtTiposProyecto();
        newTipoProyecto.setNombre(createDTO.getNombre());

        // Mapear campos opcionales/de auditoría/baja del DTO
        // Si el DTO tiene un valor (incluso si es null explícitamente), lo mapeamos.
        newTipoProyecto.setFechaAlta(createDTO.getFechaAlta());
        newTipoProyecto.setIdCiaUsuarioAlta(createDTO.getIdCiaUsuarioAlta());

        newTipoProyecto.setFechaModi(createDTO.getFechaModi());
        newTipoProyecto.setIdCiaUsuarioModi(createDTO.getIdCiaUsuarioModi());

        newTipoProyecto.setFechaBaja(createDTO.getFechaBaja());
        newTipoProyecto.setIdCiaUsuarioBaja(createDTO.getIdCiaUsuarioBaja());

        if (newTipoProyecto.getIdCiaUsuarioAlta() == null) {
            log.warn("idCiaUsuarioAlta no proporcionado en DTO para tipo {}, usando ID de usuario logueado {}", createDTO.getNombre(), userUidCia);
            if (userUidCia == null) {
                log.error("Usuario logueado ID (userUidCia) es null y idCiaUsuarioAlta no vino en DTO.");
                throw new IntranetException(ErroresEnum.UNAUTHORIZED);
            }
            newTipoProyecto.setIdCiaUsuarioAlta(userUidCia);
        }
        try {
            CtTiposProyecto savedTipoProyecto = tipoProyectoRepository.save(newTipoProyecto);
            log.info("Nuevo CtTiposProyecto creado con ID: {}", savedTipoProyecto.getIdTipoProyecto());
            return savedTipoProyecto;
        } catch (Exception e) {
            log.error("Error al guardar el nuevo CtTiposProyecto con nombre {}: {}", createDTO.getNombre(), e.getMessage(), e);
            throw new IntranetException("Error al guardar el tipo de proyecto.".getClass(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CtTiposProyecto> getById(Integer id) {
        log.info("Buscando CtTiposProyecto con id: {}", id);
        return tipoProyectoRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CtTiposProyecto> getAll(boolean soloActivos, Pageable pageable) {
        log.info("Obteniendo página de CtTiposProyecto. Solo activos: {}, Paginación: {}", soloActivos, pageable);
        if (soloActivos) {
            return tipoProyectoRepository.findByFechaBajaIsNull(pageable);
        } else {
            return tipoProyectoRepository.findAll(pageable);
        }
    }


    @Override
    @Transactional
    public CtTiposProyecto patch(Integer id, CtTiposProyectoUpdateDTO updateDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("Usuario {} ({}) intentando actualizar CtTiposProyecto con nombre: {}", userLoggedIn, userUidCia, updateDTO.getNombre());

        Optional<CtTiposProyecto> optionalTipoProyecto = tipoProyectoRepository.findById(id);
        if (optionalTipoProyecto.isEmpty()) {
            log.warn("CtTiposProyecto con id {} no encontrado para actualizar.", id);
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND);
        }
        CtTiposProyecto existingTipoProyecto = optionalTipoProyecto.get();


        boolean modified = false;

        // 2. Aplicar cambios SOLO si el campo está presente en el DTO (no es null)
        if (updateDTO.getNombre() != null) {
            // Validación de negocio: Nombre único
            if (tipoProyectoRepository.existsByNombreAndIdNot(updateDTO.getNombre(), id)) {
                log.warn("Intento de actualizar CtTiposProyecto con id {} a nombre duplicado: {}", id, updateDTO.getNombre());
                throw new IntranetException(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS);
            }
            log.debug("[ID:{}] Patching nombre de '{}' a '{}'", id, existingTipoProyecto.getNombre(), updateDTO.getNombre());
            existingTipoProyecto.setNombre(updateDTO.getNombre());
            modified = true;
        }

        // 3. Establecer campos de auditoría de modificación SOLO si algo cambió
        if (modified) {
            if (userUidCia == null) {
                log.error("Usuario logueado ID (userUidCia) es null al intentar modificar un tipo de proyecto.");
                throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
            }
            log.debug("[ID:{}] Estableciendo campos de auditoría de modificación", id);
            existingTipoProyecto.setIdCiaUsuarioModi(userUidCia);
            existingTipoProyecto.setFechaModi(new Date());

            // 4. Guardar la entidad actualizada
            try {
                CtTiposProyecto updatedTipoProyecto = tipoProyectoRepository.save(existingTipoProyecto);
                log.info("CtTiposProyecto con id {} actualizado PARCIALMENTE correctamente por usuario {}", id, userLoggedIn);
                return updatedTipoProyecto;
            } catch (Exception e) {
                log.error("Error al guardar el CtTiposProyecto con id {} después del patch: {}", id, e.getMessage(), e);
                throw new IntranetException("Error al guardar el tipo de proyecto actualizado.".getClass(), e);
            }
        } else {
            log.info("CtTiposProyecto con id {} no fue modificado (no se enviaron campos válidos para actualizar)", id);
            return existingTipoProyecto; // Devolver la entidad sin cambios
        }
    }

    @Override
    @Transactional
    public CtTiposProyecto deactivate(Integer id) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        Optional<CtTiposProyecto> optionalTipoProyecto = tipoProyectoRepository.findById(id);
        if (optionalTipoProyecto.isEmpty()) {
            log.warn("CtTiposProyecto con id {} no encontrado para desactivar.", id);
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND);
        }
        CtTiposProyecto existingTipoProyecto = optionalTipoProyecto.get();

        // 2. Verificar si ya está dado de baja
        if (existingTipoProyecto.getFechaBaja() != null) {
            log.warn("CtTiposProyecto con id {} ya estaba dado de baja.", id);
            return existingTipoProyecto;
        }

        // 3. Establecer campos de baja
        if (userUidCia == null) {
            log.error("Usuario logueado ID (userUidCia) es null al intentar desactivar un tipo de proyecto.");
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        existingTipoProyecto.setIdCiaUsuarioBaja(userUidCia);
        existingTipoProyecto.setFechaBaja(new Date());

        // 4. Actualizar campos de modificación
        existingTipoProyecto.setIdCiaUsuarioModi(userUidCia);
        existingTipoProyecto.setFechaModi(new Date());

        // 5. Guardar en la base de datos
        try {
            CtTiposProyecto deactivatedTipoProyecto = tipoProyectoRepository.save(existingTipoProyecto);
            log.info("CtTiposProyecto con id {} dado de baja lógicamente por usuario {}", id, userLoggedIn);
            return deactivatedTipoProyecto;
        } catch (Exception e) {
            log.error("Error al guardar el CtTiposProyecto con id {} después de dar de baja: {}", id, e.getMessage(), e);
            throw new IntranetException("Error al dar de baja el tipo de proyecto.".getClass(), e);
        }
    }

    @Override
    @Transactional
    public CtTiposProyecto activate(Integer id) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        // 1. Buscar la entidad existente
        Optional<CtTiposProyecto> optionalTipoProyecto = tipoProyectoRepository.findById(id);
        if (optionalTipoProyecto.isEmpty()) {
            log.warn("CtTiposProyecto con id {} no encontrado para activar.", id);
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND);
        }
        CtTiposProyecto existingTipoProyecto = optionalTipoProyecto.get();

        // 2. Verificar si ya está activo
        if (existingTipoProyecto.getFechaBaja() == null) {
            log.warn("CtTiposProyecto con id {} ya estaba activo.", id);
            return existingTipoProyecto;
        }

        // 3. Limpiar campos de baja
        if (userUidCia == null) {
            log.error("Usuario logueado ID (userUidCia) es null al intentar activar un tipo de proyecto.");
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        existingTipoProyecto.setFechaBaja(null);
        existingTipoProyecto.setIdCiaUsuarioBaja(null);

        // 4. Actualizar campos de modificación

        existingTipoProyecto.setIdCiaUsuarioModi(userUidCia);
        existingTipoProyecto.setFechaModi(new Date());

        // 5. Guardar en la base de datos
        try {
            CtTiposProyecto activatedTipoProyecto = tipoProyectoRepository.save(existingTipoProyecto);
            log.info("CtTiposProyecto con id {} activado por usuario {}", id, userLoggedIn);
            return activatedTipoProyecto;
        } catch (Exception e) {
            log.error("Error al guardar el CtTiposProyecto con id {} después de activar: {}", id, e.getMessage(), e);
            throw new IntranetException("Error al activar el tipo de proyecto.".getClass(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CtTiposProyecto> findByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Pageable pageable) throws IntranetException {
        log.info("Buscando CtTiposProyecto paginados por idCiaUsuarioAlta: {} con paginación: {}", idCiaUsuarioAlta, pageable);
        if (idCiaUsuarioAlta == null) {
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        Optional<EmEmpleados> usuarioOpt = empleadosRepository.findActiveEmployeeById(idCiaUsuarioAlta);
        if (usuarioOpt.isEmpty()) {
            log.warn("Usuario de alta con id {} no encontrado.", idCiaUsuarioAlta);
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }

        try {
            return tipoProyectoRepository.findByIdCiaUsuarioAlta(idCiaUsuarioAlta, pageable);
        } catch (Exception e) {
            log.error("Error buscando CtTiposProyecto paginados por idCiaUsuarioAlta {}: {}", idCiaUsuarioAlta, e.getMessage(), e);
            throw new IntranetException("Error al buscar tipos de proyecto por usuario de alta.".getClass(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CtTiposProyecto> findByIdCiaUsuarioModi(Integer idCiaUsuarioModi, Pageable pageable) throws IntranetException {
        log.info("Buscando CtTiposProyecto paginados por idCiaUsuarioModi: {} con paginación: {}", idCiaUsuarioModi, pageable);
        if (idCiaUsuarioModi == null) {
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        Optional<EmEmpleados> usuarioOpt = empleadosRepository.findActiveEmployeeById(idCiaUsuarioModi);
        if (usuarioOpt.isEmpty()) {
            log.warn("Usuario de modificación con id {} no encontrado.", idCiaUsuarioModi);
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }
        try {
            return tipoProyectoRepository.findByIdCiaUsuarioModi(idCiaUsuarioModi, pageable);
        } catch (Exception e) {
            log.error("Error buscando CtTiposProyecto paginados por idCiaUsuarioModi {}: {}", idCiaUsuarioModi, e.getMessage(), e);
            throw new IntranetException("Error al buscar tipos de proyecto por usuario de modificación.".getClass(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CtTiposProyecto> findByFechaModiAfter(java.util.Date fecha, Pageable pageable) throws IntranetException {
        if (fecha == null) {
            throw new IntranetException("La fecha 'modificadoDespues' no puede ser nula.");
        }
        // Queremos buscar DESPUÉS de ese día, es decir, >= al día siguiente a las 00:00:00
        // O, lo que es lo mismo, > fecha a las 23:59:59.999
        // Por lo tanto, si recibimos 2025-04-29, buscaremos estrictamente después de: 2025-04-29T23:59:59.999 (fin del día)
        Calendar cal = Calendar.getInstance();
        cal.setTime(fecha);
        // Ajustar la hora a 23:59:59.999 del día proporcionado
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        java.util.Date fechaFinDelDia = cal.getTime();

        log.info("Buscando tipo de proyecto modificados estrictamente después de: {} (fin del día)", fechaFinDelDia);
        try {
            return tipoProyectoRepository.findByFechaModiAfterQuery(fechaFinDelDia, pageable);
        } catch (Exception e) {
            log.error("Error buscando periodos modificados después de {}: {}", fechaFinDelDia, e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos modificados después de una fecha.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CtTiposProyecto> findByFechaModiBetween(java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException {
        if (fechaInicio == null || fechaFin == null) {
            throw new IntranetException("Las fechas 'modificadoInicio' y 'modificadoFin' no pueden ser nulas para búsqueda por rango.");
        }
        if (fechaInicio.after(fechaFin)) {
            log.warn("La fecha de inicio ({}) es posterior a la fecha de fin ({}) en la búsqueda por fecha de modificación.", fechaInicio, fechaFin);
            throw new IntranetException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }

        // fechaInicio es YYYY-MM-DD (representa inicio de ese día, 00:00:00)
        // fechaFin es YYYY-MM-DD (representa inicio de ese día, 00:00:00)
        // Queremos incluir todo el día de fechaFin.
        // Por lo tanto, el rango es [fechaInicio 00:00:00.000, fechaFin 23:59:59.999]
        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaInicio);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date inicioDelRango = cal.getTime();


        // Ajustar fechaFin para que sea el final del día
        cal.setTime(fechaFin);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        java.util.Date finDelRango = cal.getTime();

        log.info("Buscando tipo de proyectos modificados entre {} (inicio del día) y {} (fin del día)", inicioDelRango, finDelRango);
        try {
            return tipoProyectoRepository.findByFechaModiBetweenQuery(inicioDelRango, finDelRango, pageable);
        } catch (Exception e) {
            log.error("Error buscando periodos modificados entre {} y {}: {}", inicioDelRango, finDelRango, e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos modificados en un rango de fechas.");
        }
    }

}
