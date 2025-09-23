package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.migracion.EmpleadoMigracionRepository;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static es.futurespace.intranet.utils.enums.ErroresEnum.*;

/**
 * Servicio de empleados utilizado para la tabla de empleados en la migración al dataverso
 * Maneja las operaciones CRUD de empleados.
 */
@Service
@Log4j2
public class EmpleadoMigracionServiceImpl implements EmpleadoMigracionService {

    private final EmpleadoMigracionRepository empleadoMigracionRepository;

    // mapper utilizado para facilitar las operaciones patch
    private final ObjectMapper objectMapper;

    private static final String[] CAMPOS_IGNORADOS_CREATE = {"fechaAlta", "fechaModi", "idCiaUsuarioModi", "idCiaUsuarioAlta"};
    private static final String[] CAMPOS_IGNORADOS_UPDATE = {"idEmpleado", "idCiaEmpleado", "fechaAlta", "fechaModi", "idCiaUsuarioModi", "idCiaUsuarioAlta"};

    @Autowired
    public EmpleadoMigracionServiceImpl(EmpleadoMigracionRepository empleadoMigracionRepository, ObjectMapper objectMapper) {
        this.empleadoMigracionRepository = empleadoMigracionRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public Page<EmEmpleados> findByFechaAltaDesde(Date fechaAlta, Pageable pageable) {
        return empleadoMigracionRepository.findByFechaAltaGreaterThanEqual(fechaAlta, pageable);
    }

    @Override
    public Page<EmEmpleados> findByFechaModiDesde(Date fechaModi, Pageable pageable) {
        return empleadoMigracionRepository.findByFechaModiGreaterThanEqual(fechaModi, pageable);
    }

    @Override
    public Page<EmEmpleados> findByFechaAltaDesdeOrFechaModiDesde(Date fecha, Pageable pageable) {
        return empleadoMigracionRepository.findByFechaModiGreaterThanEqual(fecha, pageable);
    }


    @Override
    public Page<EmEmpleados> findAll(Pageable p) {
        return empleadoMigracionRepository.findAll(p);
    }

    /**
     * Encuentra un empleado a partir de su idCia
     * @param id el idCia del empleado
     * @return el empleado con el idCia especificado
     * @throws IntranetException Lanza una excepción si no existe el empleado que se pide
     */
    @Override
    public EmEmpleados findById(Long id) throws IntranetException {
        return this.empleadoMigracionRepository.findByIdCiaEmpleado(id)
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
    }

    /**
     * Reemplaza por completo el registro de un empleado, evitando modificar los campos id e idCia
     * @param id el idCia del empleado
     * @param empleado el nuevo empleado
     * @return el nuevo empleado una vez creado
     * @throws IntranetException lanza esta excepción si no se encuentra el empleado
     */
    @Override
    public EmEmpleados update(Long id, EmEmpleados empleado, Integer usuarioModi) throws IntranetException {
        EmEmpleados oldEmployee = empleadoMigracionRepository.findByIdCiaEmpleado(id)
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

        // Copia todos los campos del empleado nuevo al antiguo, con la excepción de los ids
        BeanUtils.copyProperties(empleado, oldEmployee, CAMPOS_IGNORADOS_UPDATE);
        oldEmployee.setFechaModi(new Date());
        oldEmployee.setIdCiaUsuarioModi(usuarioModi);

        return empleadoMigracionRepository.save(oldEmployee);
    }

    /**
     * Crea un nuevo empleado
     * @param empleado el empleado que va a ser añadido a la base de datos
     * @return el empleado creado
     */
    @Override
    public EmEmpleados create(EmEmpleados empleado, Integer usuarioAlta) throws IntranetException {
        validateEmployee(empleado, String.valueOf(usuarioAlta));

        EmEmpleados nuevoEmpleado = new EmEmpleados();
        BeanUtils.copyProperties(empleado, nuevoEmpleado, CAMPOS_IGNORADOS_CREATE);
        nuevoEmpleado.setFechaAlta(new Date());
        nuevoEmpleado.setIdCiaUsuarioAlta(usuarioAlta);

        return empleadoMigracionRepository.save(nuevoEmpleado);
    }

    /**
     * Modifica parcialmente un empleado
     * @param id id del empleado que se va a modificar
     * @param patchMap el json con los datos parciales del empleado
     * @return el empleado con los cambios aplicados
     * @throws IntranetException lanza esta excepción si no se encuentra el empleado
     * @throws JsonMappingException lanza esta excepción si se introduce un campo inválido
     */
    @Override
    public EmEmpleados patch(Long id, Map<String, Object> patchMap, Integer usuarioModi) throws IntranetException, JsonMappingException {
        EmEmpleados existingEmployee = empleadoMigracionRepository.findByIdCiaEmpleado(id)
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

        // Aplicar cambios en los campos permitidos
        for(String key: CAMPOS_IGNORADOS_UPDATE){
            patchMap.remove(key);
        }
        objectMapper.updateValue(existingEmployee, patchMap);
        existingEmployee.setFechaModi(new Date());
        existingEmployee.setIdCiaUsuarioModi(usuarioModi);

        return empleadoMigracionRepository.save(existingEmployee);
    }

    @Override
    public List<EmEmpleados> findByUnidadEjecucion(Integer idUnidadEjecucion) {
        return empleadoMigracionRepository.findByIdUnidadEjecucion(idUnidadEjecucion);
    }

    @Override
    public EmEmpleados findByEmail(String email) throws IntranetException {
        return empleadoMigracionRepository.findByEmail(email).orElseThrow(()-> new IntranetException(EMPLOYEE_NOT_FOUND));
    }

    @Override
    public List<EmEmpleados> findByNombre(String nombre) {
        return empleadoMigracionRepository.findByNombre(nombre);
    }

    @Override
    public List<EmEmpleados> findByPuesto(Integer idPuesto) {
        return empleadoMigracionRepository.findByIdPuesto(idPuesto);
    }

    private void validateEmployee(EmEmpleados empleado, String userLoggedIn) throws IntranetException {

        Integer idCiaEmpleado = empleado.getIdCiaEmpleado();
        BigDecimal horasSemanales = empleado.getHorasSemanales();
        java.sql.Date fechaAltaCia = empleado.getFechaAltaCia();
        java.sql.Date fechaBajaCia = empleado.getFechaBajaCia();
        String nombre = empleado.getNombre();
        String primerApellido = empleado.getPrimerApellido();
        String email = empleado.getEmail();
        Integer idPuesto = empleado.getIdPuesto();
        Integer idOficina = empleado.getIdOficina();
        Integer idCiaManager = empleado.getIdCiaManager();

        if (idCiaEmpleado == null) {
            log.error(LogConstants.LOG_EMPLOYEE_ID_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }

        if (idCiaEmpleado.equals(idCiaManager)) {
            log.error(LogConstants.LOG_EMPLOYEE_NOT_MANAGER, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EMPLOYEE_EQUALS_MANAGER);
        }

        if (horasSemanales == null) {
            log.error(LogConstants.LOG_HOURS_PER_WEEK_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.HOURS_PER_WEEK_NULL);
        }

        if (fechaAltaCia == null) {
            log.error(LogConstants.LOG_JOIN_DATE_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EMPLOYEE_JOINING_DATE_NULL);
        }

        if (fechaBajaCia != null) {
            LocalDate fechaBaja = fechaBajaCia.toLocalDate();
            LocalDate fechaAlta = fechaAltaCia.toLocalDate();

            if (fechaBaja.isBefore(fechaAlta)) {
                log.error(LogConstants.LOG_LEAVED_BEFORE_JOIND, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_COMPANY_LEAVING_DATE);
            }
        }

        if (nombre == null) {
            log.error(LogConstants.LOG_NAME_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if (primerApellido == null) {
            log.error(LogConstants.LOG_SURNAME_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.SURNAME_NULL);
        }

        if (email == null) {
            log.error(LogConstants.LOG_EMAIL_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EMAIL_NULL);
        }

        if (idPuesto == null) {
            log.error(LogConstants.LOG_ID_POSITION_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.POSITION_ID_NULL);
        }

        if (idOficina == null) {
            log.error(LogConstants.LOG_ID_OFFICE_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }

        if (idCiaManager == null) {
            log.error(LogConstants.LOG_ID_MANAGER_NULL, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_MANAGER_NULL);
        }
    }

    @Override
    public Page<EmEmpleados> findByIdAndFechaAltaBetween(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Pageable pageable) {
        return empleadoMigracionRepository.findByIdCiaEmpleadoAndFechaAltaBetween(idCiaEmpleado, fechaInicio, fechaFin, pageable);
    }

    @Override
    public EmEmpleados patchEmpleado(Integer idCiaUsuario, Date fechaModi, EmEmpleados cambios) {

        LocalDate localDate = fechaModi.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Date fechaModiTruncada = java.sql.Date.valueOf(localDate);

        EmEmpleados empleado = empleadoMigracionRepository
                .findFirstByIdCiaUsuarioAltaAndFechaModiGreaterThanEqual(idCiaUsuario, fechaModiTruncada);

        if (empleado == null) {
            throw new RuntimeException("Empleado no encontrado para idCiaUsuario=" + idCiaUsuario +
                    " y fechaModi=" + fechaModi);
        }

        if (cambios.getEmail() != null) empleado.setEmail(cambios.getEmail());
        if (cambios.getNombre() != null) empleado.setNombre(cambios.getNombre());
        if (cambios.getPrimerApellido() != null) empleado.setPrimerApellido(cambios.getPrimerApellido());
        if (cambios.getSegundoApellido() != null) empleado.setSegundoApellido(cambios.getSegundoApellido());
        if (cambios.getHorasSemanales() != null) empleado.setHorasSemanales(cambios.getHorasSemanales());
        if (cambios.getIdUnidadEjecucion() != null) empleado.setIdUnidadEjecucion(cambios.getIdUnidadEjecucion());
        if (cambios.getIdPuesto() != null) empleado.setIdPuesto(cambios.getIdPuesto());
        if (cambios.getFechaAltaCia() != null) empleado.setFechaAltaCia(cambios.getFechaAltaCia());
        if (cambios.getFechaBajaCia() != null) empleado.setFechaBajaCia(cambios.getFechaBajaCia());
        if (cambios.getDiasVacacionesPasado() != null) empleado.setDiasVacacionesPasado(cambios.getDiasVacacionesPasado());
        if (cambios.getDiasVacacionesPresente() != null) empleado.setDiasVacacionesPresente(cambios.getDiasVacacionesPresente());
        if (cambios.getDiasVacacionesFuturo() != null) empleado.setDiasVacacionesFuturo(cambios.getDiasVacacionesFuturo());
        if (cambios.getDiasSobreesfuerzo() != null) empleado.setDiasSobreesfuerzo(cambios.getDiasSobreesfuerzo());
        if (cambios.getCuentaBancaria() != null) empleado.setCuentaBancaria(cambios.getCuentaBancaria());
        if (cambios.getIdOficina() != null) empleado.setIdOficina(cambios.getIdOficina());
        if (cambios.getTarjeta() != null) empleado.setTarjeta(cambios.getTarjeta());
        if (cambios.getIdCiaUsuarioModi() != null) empleado.setIdCiaUsuarioModi(cambios.getIdCiaUsuarioModi());
        if (cambios.getFechaBaja() != null) empleado.setFechaBaja(cambios.getFechaBaja());

        return empleadoMigracionRepository.save(empleado);
    }

}
