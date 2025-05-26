package es.futurespace.intranet.service.proyectos;


import es.futurespace.intranet.dto.proyectos.PrValidadoresCreateDTO;
import es.futurespace.intranet.dto.proyectos.PrValidadoresUpdateDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.PrValidadoresDataVerseRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;

import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Calendar;


@Service("prValidadoresNuevoService")
@Log4j2
public class PrValidadoresDataVerseServiceImpl implements PrValidadoresDataVerseService {

    private final PrValidadoresDataVerseRepository prValidadoresRepository;
    private final EmpleadosRepository empleadosRepository;
    private final ProyectoRepository proyectoRepository;

    public PrValidadoresDataVerseServiceImpl(PrValidadoresDataVerseRepository prValidadoresRepository,
                                         EmpleadosRepository empleadosRepository,
                                         ProyectoRepository proyectoRepository) {
        this.prValidadoresRepository = prValidadoresRepository;
        this.empleadosRepository = empleadosRepository;
        this.proyectoRepository = proyectoRepository;
    }

    private java.sql.Date convertUtilDateToSqlDate(java.util.Date utilDate) {
        return (utilDate != null) ? new java.sql.Date(utilDate.getTime()) : null;
    }
    private java.util.Date adjustDateToDayEnd(java.util.Date utilDate) {
        if (utilDate == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(utilDate);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }
    private java.util.Date adjustDateToDayStart(java.util.Date utilDate) {
        if (utilDate == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(utilDate);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    @Override
    @Transactional
    public PrValidadores create(PrValidadoresCreateDTO createDTO) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("Usuario {} ({}) intentando crear nuevo Validador", userLoggedIn, userUidCia);

        PrValidadores newValidador = new PrValidadores();
        newValidador.setIdCiaEmpleado(createDTO.getIdCiaEmpleado());
        newValidador.setIdProyecto(createDTO.getIdProyecto());
        newValidador.setFechaInicio(createDTO.getFechaInicio());
        newValidador.setFechaFin(createDTO.getFechaFin());
        newValidador.setFechaModi(createDTO.getFechaModi());
        newValidador.setIdCiaUsuarioModi(createDTO.getIdCiaUsuarioModi());
        if (createDTO.getFechaAlta() != null){
            newValidador.setFechaAlta(createDTO.getFechaAlta());
        } else {
            newValidador.setFechaAlta(new Date());
            log.warn("fechaAlta no proporcionada, usando fecha actual");
        }
        if (createDTO.getIdCiaUsuarioAlta() != null){
            newValidador.setIdCiaUsuarioAlta(createDTO.getIdCiaUsuarioAlta());
        } else {
            if (userUidCia == null){
                log.error("Usuario logueado ID es null y idCiaUsuarioAlta no fue proporcionado en DTO");
                throw new IntranetException(ErroresEnum.UNAUTHORIZED);
            }
            newValidador.setIdCiaUsuarioAlta(userUidCia);
            log.warn("idCiaUsuarioAlta no proporcionado, usando el ID de usuario logueado {}.",userUidCia);
        }

        try {
            return prValidadoresRepository.save(newValidador);
        } catch (Exception e) {
            log.error("Error al guardar el nuevo PrValidadores: {}", e.getMessage(), e);
            throw new IntranetException("Error al crear el validador.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PrValidadores> getById(Integer id) {
        log.info("Buscando PrValidadores con id: {}", id);
        return prValidadoresRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> getAll(Pageable pageable) {
        log.info("Obteniendo página de todos los PrValidadores. Paginación: {}", pageable);
        return prValidadoresRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public PrValidadores patch(Integer id, PrValidadoresUpdateDTO updateDTO) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("Usuario {} ({}) intentando actualizar un Validador con id: {}", userLoggedIn, userUidCia, id);

        PrValidadores existingValidador = prValidadoresRepository.findById(id)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        boolean modified = false;

        if (updateDTO.getIdCiaEmpleado() != null) { existingValidador.setIdCiaEmpleado(updateDTO.getIdCiaEmpleado()); modified = true; }
        if (updateDTO.getIdProyecto() != null) { existingValidador.setIdProyecto(updateDTO.getIdProyecto()); modified = true; }
        if (updateDTO.getFechaInicio() != null) { existingValidador.setFechaInicio(updateDTO.getFechaInicio()); modified = true; }
        if (updateDTO.getFechaFin() != null) { existingValidador.setFechaFin(updateDTO.getFechaFin()); modified = true; }
        if (updateDTO.getFechaAlta() != null) { existingValidador.setFechaAlta(updateDTO.getFechaAlta()); modified = true; }
        if (updateDTO.getIdCiaUsuarioAlta() != null) { existingValidador.setIdCiaUsuarioAlta(updateDTO.getIdCiaUsuarioAlta()); modified = true; }
        if (updateDTO.getFechaModi() != null) { existingValidador.setFechaModi(updateDTO.getFechaModi()); modified = true; }
        if (updateDTO.getIdCiaUsuarioModi() != null) { existingValidador.setIdCiaUsuarioModi(updateDTO.getIdCiaUsuarioModi()); modified = true; }
        if (modified) {
            if (updateDTO.getFechaModi() == null) existingValidador.setFechaModi(new Date());
            if (updateDTO.getIdCiaUsuarioModi() == null) existingValidador.setIdCiaUsuarioModi(userUidCia);

            try {
                return prValidadoresRepository.save(existingValidador);
            } catch (Exception e) {
                log.error("Error al guardar PrValidadores con id {} después del patch: {}", id, e.getMessage(), e);
                throw new IntranetException("Error al actualizar el validador. Revise los IDs relacionados o campos obligatorios.");
            }
        }
        return existingValidador;
    }


    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByIdCiaEmpleado(Integer idCiaEmpleado, Pageable pageable) throws IntranetException {
        log.info("Buscando validaciones para idCiaEmpleado: {}", idCiaEmpleado);
        Optional<EmEmpleados> empleadoOpt = empleadosRepository.findActiveEmployeeById(idCiaEmpleado);
        if (empleadoOpt.isEmpty()) {
            log.warn("Empleado con idCiaEmpleado {} no encontrado o no activo. No se buscarán validaciones.", idCiaEmpleado);
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }
        try {
            log.debug("Empleado {} encontrado, buscando sus validaciones.", idCiaEmpleado);
            return prValidadoresRepository.findByIdCiaEmpleado(idCiaEmpleado, pageable);
        } catch (Exception e) {
            log.error("Error buscando validaciones por idCiaEmpleado {}: {}", idCiaEmpleado, e.getMessage(), e);
            throw new IntranetException("Error al buscar validaciones para el empleado.".getClass(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByIdProyecto(Integer idProyecto, Pageable pageable) throws IntranetException {
        log.info("Buscando validaciones para idProyecto: {}", idProyecto);
        Optional<PrProyectos> proyectoOpt = proyectoRepository.findById(idProyecto);
        if (proyectoOpt.isEmpty()) {
            log.warn("Proyecto con idProyecto {} no encontrado o no activo. No se buscarán validaciones.", idProyecto);
            throw new IntranetException(ErroresEnum.NOT_PROJECTS_FOUNDS);
        }
        try {
            log.debug("Proyecto {} encontrado, buscando sus validaciones.", idProyecto);
            return prValidadoresRepository.findByIdProyecto(idProyecto, pageable);
        } catch (Exception e) {
            log.error("Error buscando validaciones por idProyecto {}: {}", idProyecto, e.getMessage(), e);
            throw new IntranetException("Error al buscar validaciones para el proyecto.".getClass(), e);
        }
    }
    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByFechaInicio(java.util.Date fechaInicioUtil, Pageable pageable) throws IntranetException {
        if (fechaInicioUtil == null) throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
        return prValidadoresRepository.findByFechaInicio(convertUtilDateToSqlDate(adjustDateToDayStart(fechaInicioUtil)), pageable);
    }
    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByFechaFin(java.util.Date fechaFinUtil, Pageable pageable) throws IntranetException {
        if (fechaFinUtil == null) throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        return prValidadoresRepository.findByFechaFin(convertUtilDateToSqlDate(adjustDateToDayStart(fechaFinUtil)), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByFechaInicioAndFechaFin(java.util.Date fechaInicioUtil, java.util.Date fechaFinUtil, Pageable pageable) throws IntranetException {
        if (fechaInicioUtil == null || fechaFinUtil == null) {
            throw new IntranetException("Las fechas de inicio y fin son obligatorias.");
        }
        if (fechaInicioUtil.after(fechaFinUtil)) {
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_ACTUAL);
        }

        java.sql.Date inicioSql = convertUtilDateToSqlDate(fechaInicioUtil);
        java.sql.Date finSql = convertUtilDateToSqlDate(fechaFinUtil);

        log.info("Buscando PrValidadores paginados por fechaInicio: {} y fechaFin: {} con paginación: {}",
                inicioSql, finSql, pageable);
        try {
            return prValidadoresRepository.findByFechaInicioAndFechaFin(inicioSql, finSql, pageable);
        } catch (Exception e) {
            log.error("Error buscando PrValidadores por fechaInicio {} y fechaFin {}: {}",
                    inicioSql, finSql, e.getMessage(), e);
            throw new IntranetException("Error al buscar validadores por rango de fechas de inicio y fin.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByFechaAlta(java.util.Date fechaAltaUtil, Pageable pageable) throws IntranetException {
        if (fechaAltaUtil == null) {
            throw new IntranetException("La fecha de alta es obligatoria para la búsqueda.");
        }
        java.util.Date inicioDelDia = adjustDateToDayStart(fechaAltaUtil);
        java.util.Date finDelDia = adjustDateToDayEnd(fechaAltaUtil);

        log.info("Buscando PrValidadores paginados por fechaAlta entre {} y {} con paginación: {}",
                inicioDelDia, finDelDia, pageable);
        try {
            return prValidadoresRepository.findByFechaAltaBetween(inicioDelDia, finDelDia, pageable);
        } catch (Exception e) {
            log.error("Error buscando PrValidadores paginados por fechaAlta entre {} y {}: {}",
                    inicioDelDia, finDelDia, e.getMessage(), e);
            throw new IntranetException("Error al buscar validadores por fecha de alta.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByFechaModiAfter(java.util.Date fechaUtil, Pageable pageable) throws IntranetException {
        if (fechaUtil == null) throw new IntranetException(ErroresEnum.INVALID_DATES);
        return prValidadoresRepository.findByFechaModiAfter(adjustDateToDayEnd(fechaUtil), pageable);
    }
    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByFechaModiBetween(java.util.Date fechaInicioUtil, java.util.Date fechaFinUtil, Pageable pageable) throws IntranetException {
        if (fechaInicioUtil == null || fechaFinUtil == null) throw new IntranetException(ErroresEnum.INVALID_DATES);
        if (fechaInicioUtil.after(fechaFinUtil)) throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL);
        return prValidadoresRepository.findByFechaModiBetween(adjustDateToDayStart(fechaInicioUtil), adjustDateToDayEnd(fechaFinUtil), pageable);
    }
    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Pageable pageable) throws IntranetException {
        if (idCiaUsuarioAlta == null) throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        return prValidadoresRepository.findByIdCiaUsuarioAlta(idCiaUsuarioAlta, pageable);
    }
    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByIdCiaUsuarioModi(Integer idCiaUsuarioModi, Pageable pageable) throws IntranetException {
        if (idCiaUsuarioModi == null) throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        return prValidadoresRepository.findByIdCiaUsuarioModi(idCiaUsuarioModi, pageable);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByIdCiaEmpleadoAndFechaModiBetween(
            Integer idCiaEmpleado, java.util.Date fechaModiInicioUtil, java.util.Date fechaModiFinUtil, Pageable pageable) throws IntranetException {

        if (idCiaEmpleado == null || fechaModiInicioUtil == null || fechaModiFinUtil == null) {
            throw new IntranetException("Parámetros obligatorios incompletos.");
        }
        if (fechaModiInicioUtil.after(fechaModiFinUtil)) {
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL);
        }
        if (empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado).isEmpty()) {
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }

        java.util.Date inicioDelRango = adjustDateToDayStart(fechaModiInicioUtil);
        java.util.Date finDelRango = adjustDateToDayEnd(fechaModiFinUtil);

        log.info("Buscando PrValidadores paginados por empleado {}, fechaModi entre {} y {} con paginación: {}",
                idCiaEmpleado, inicioDelRango, finDelRango, pageable);
        try {
            return prValidadoresRepository.findByIdCiaEmpleadoAndFechaModiBetween(idCiaEmpleado, inicioDelRango, finDelRango, pageable);
        } catch (Exception e) {
            log.error("Error buscando PrValidadores por empleado {} y fechaModi entre {} y {}: {}",
                    idCiaEmpleado, inicioDelRango, finDelRango, e.getMessage(), e);
            throw new IntranetException("Error al buscar validadores por empleado y rango de fecha de modificación.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByIdCiaEmpleadoAndIdProyectoAndFechaInicioAndFechaFin(
            Integer idCiaEmpleado, Integer idProyecto, java.util.Date fechaInicioUtil, java.util.Date fechaFinUtil, Pageable pageable) throws IntranetException {
        if (idCiaEmpleado == null || idProyecto == null || fechaInicioUtil == null || fechaFinUtil == null) {
            throw new IntranetException("Todos los parámetros son obligatorios.");
        }
        java.sql.Date fechaInicioSql = convertUtilDateToSqlDate(fechaInicioUtil);
        java.sql.Date fechaFinSql = convertUtilDateToSqlDate(fechaFinUtil);
        if (fechaInicioUtil.after(fechaFinUtil)) { throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL); }

        if (empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado).isEmpty()) throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        if (proyectoRepository.findProyectoById(idProyecto) == null) throw new IntranetException(ErroresEnum.NOT_PROJECTS_FOUNDS);

        return prValidadoresRepository.findByIdCiaEmpleadoAndIdProyectoAndFechaInicioAndFechaFin(
                idCiaEmpleado, idProyecto, fechaInicioSql, fechaFinSql, pageable);
    }

    @Override
    @Transactional
    public List<PrValidadores> batchPatchByEmpleadoAndFechaModi(
            Integer empleadoId, java.util.Date fechaModiInicioUtil, java.util.Date fechaModiFinUtil, PrValidadoresUpdateDTO updateDTO) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        log.info("Usuario {} ({}) intentando actualizar masivamente validaciones para empleado ID: {} con rango fechaModi: {} - {}",
                userLoggedIn, userUidCia, empleadoId, fechaModiInicioUtil, fechaModiFinUtil);

        //Validar parámetros de búsqueda
        if (empleadoId == null) {
            log.warn("idCiaEmpleado es nulo en la actualización masiva.");
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        if (fechaModiInicioUtil == null) {
            log.warn("Fecha de inicio es nula en la actualización masiva para empleado {}.", empleadoId);
            throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
        }
        if (fechaModiFinUtil == null) {
            log.warn("Fecha de fin de fechaModi es nula en la actualización masiva para empleado {}.", empleadoId);
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }

        if (fechaModiInicioUtil.after(fechaModiFinUtil)) {
            log.warn("Fecha de inicio ({}) es posterior a fecha de fin ({}) en la actualización masiva para empleado {}.", fechaModiInicioUtil, fechaModiFinUtil, empleadoId);
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL);
        }

        // Ajustar fechas a rangos de día completo
        java.util.Date inicioDelRango = adjustDateToDayStart(fechaModiInicioUtil);
        java.util.Date finDelRango = adjustDateToDayEnd(fechaModiFinUtil);

        List<PrValidadores> validadoresToUpdate = prValidadoresRepository.findByIdCiaEmpleadoAndFechaModiBetween(
                empleadoId, inicioDelRango, finDelRango);

        if (validadoresToUpdate.isEmpty()) {
            log.warn("No se encontraron validadores para actualizar masivamente con criterios empleado {} y fechaModi {} - {}.",
                    empleadoId, inicioDelRango, finDelRango);
            return validadoresToUpdate; // Devuelve lista vacía
        }
        boolean anyModified = false;
        for (PrValidadores validador : validadoresToUpdate) {
            boolean currentValidadorModified = false;

            // Fechas de inicio/fin
            if (updateDTO.getFechaInicio() != null) { validador.setFechaInicio(updateDTO.getFechaInicio()); currentValidadorModified = true; }
            if (updateDTO.getIdProyecto() != null) { validador.setIdProyecto(updateDTO.getIdProyecto()); currentValidadorModified = true; }
            if (updateDTO.getFechaFin() != null) { validador.setFechaFin(updateDTO.getFechaFin()); currentValidadorModified = true; }
            if (updateDTO.getFechaAlta() != null) { validador.setFechaAlta(updateDTO.getFechaAlta()); currentValidadorModified = true; }
            if (updateDTO.getIdCiaUsuarioAlta() != null) { validador.setIdCiaUsuarioAlta(updateDTO.getIdCiaUsuarioAlta()); currentValidadorModified = true; }
            if (updateDTO.getFechaModi() != null) { validador.setFechaModi(updateDTO.getFechaModi()); currentValidadorModified = true; }
            if (updateDTO.getIdCiaUsuarioModi() != null) { validador.setIdCiaUsuarioModi(updateDTO.getIdCiaUsuarioModi()); currentValidadorModified = true; }

            // Si ningún campo del DTO era no-null, currentPeriodModified será false
            if (currentValidadorModified) {
                if (updateDTO.getFechaModi() == null) validador.setFechaModi(new Date());
                if (updateDTO.getIdCiaUsuarioModi() == null) validador.setIdCiaUsuarioModi(userUidCia); // Usuario logueado si no viene

                anyModified = true;
            }
        }
        if (anyModified) {
            try {
                prValidadoresRepository.saveAll(validadoresToUpdate);
                log.info("Actualizados {} validadores masivamente.", validadoresToUpdate.size());
            } catch (Exception e) {
                log.error("Error al guardar validadores en la actualización masiva: {}", e.getMessage(), e);
                throw new IntranetException("Error al guardar los validadores actualizados masivamente.");
            }
        } else {
            log.info("Ningún campo fue marcado para modificación en el DTO o ningún validador fue encontrado. No se guardaron cambios.");
        }
        return validadoresToUpdate;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrValidadores> findByIdCiaEmpleadoAndFechaInicioAndFechaFin(
            Integer idCiaEmpleado, java.util.Date fechaInicioUtil, java.util.Date fechaFinUtil, Pageable pageable) throws IntranetException {

        log.info("Buscando validadores paginados por idCiaEmpleado: {}, fechaInicio (util): {}, fechaFin (util): {} con paginación: {}",
                idCiaEmpleado, fechaInicioUtil, fechaFinUtil, pageable);

        if (idCiaEmpleado == null) {
            log.warn("idCiaEmpleado es nulo en la búsqueda por tres campos.");
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        if (fechaInicioUtil == null) {
            log.warn("fechaInicio es nula en la búsqueda por tres campos para empleado {}.", idCiaEmpleado);
            throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
        }
        if (fechaFinUtil == null) {
            log.warn("fechaFin es nula en la búsqueda por tres campos para empleado {} con fechaInicio {}.", idCiaEmpleado, fechaInicioUtil);
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }
        if (fechaInicioUtil.after(fechaFinUtil)) {
            log.warn("Fecha de inicio ({}) es posterior a fecha de fin ({}) en búsqueda por tres campos para empleado {}.", fechaInicioUtil, fechaFinUtil, idCiaEmpleado);
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL);
        }
        Optional<EmEmpleados> empleadoOpt = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado);
        if (empleadoOpt.isEmpty()) {
            log.warn("Empleado con idCiaEmpleado {} no encontrado. No se buscarán validadores por tres campos.", idCiaEmpleado);
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }
        java.sql.Date fechaInicioSql = convertUtilDateToSqlDate(fechaInicioUtil);
        java.sql.Date fechaFinSql = convertUtilDateToSqlDate(fechaFinUtil);

        log.debug("Buscando validadores paginados por idCiaEmpleado {}, fechaInicio (sql): {}, fechaFin (sql): {}",
                idCiaEmpleado, fechaInicioSql, fechaFinSql);
        try {
            return prValidadoresRepository.findByIdCiaEmpleadoAndFechaInicioAndFechaFin(idCiaEmpleado, fechaInicioSql, fechaFinSql, pageable);
        } catch (Exception e) {
            log.error("Error buscando validadores paginados por idCiaEmpleado {}, fechaInicio {} y fechaFin {}: {}",
                    idCiaEmpleado, fechaInicioSql, fechaFinSql, e.getMessage(), e);
            throw new IntranetException("Error al buscar validadores paginados por empleado y rango de fechas.");
        }
    }
}