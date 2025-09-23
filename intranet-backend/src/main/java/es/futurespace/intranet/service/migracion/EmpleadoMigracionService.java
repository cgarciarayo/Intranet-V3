package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Interfaz del servicio de migración de empleados
 */
public interface EmpleadoMigracionService {
        Page<EmEmpleados> findAll(Pageable p);

        Page<EmEmpleados> findByFechaAltaDesde(Date fechaAlta, Pageable pageable);
        Page<EmEmpleados> findByFechaModiDesde(Date fechaModi, Pageable pageable);
        Page<EmEmpleados> findByFechaAltaDesdeOrFechaModiDesde(Date fecha, Pageable pageable);

        EmEmpleados findById(Long id) throws IntranetException;

        EmEmpleados update(Long id, EmEmpleados empleado, Integer usuarioAlta) throws IntranetException;

        EmEmpleados create(EmEmpleados empleado, Integer usuarioAlta) throws IntranetException;

        EmEmpleados patch(Long id, Map<String, Object> updates, Integer usuarioAlta) throws IntranetException, JsonMappingException;

        List<EmEmpleados> findByUnidadEjecucion(Integer idUnidadEjecucion);

        EmEmpleados findByEmail(String email) throws IntranetException;

        List<EmEmpleados> findByNombre(String nombre);

        List<EmEmpleados> findByPuesto(Integer idPuesto);
        Page<EmEmpleados> findByIdAndFechaAltaBetween(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Pageable pageable);

        EmEmpleados patchEmpleado(Integer idCiaUsuario, Date fechaModi, EmEmpleados cambios) throws RuntimeException;
}
