package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Interfaz del servicio de migración de empleados
 */
public interface EmpleadoMigracionService {
        Page<EmEmpleados> findAll(Pageable p, java.util.Date fechaModificacion);

        EmEmpleados findById(Long id) throws IntranetException;

        EmEmpleados update(Long id, EmEmpleados empleado) throws IntranetException;

        EmEmpleados create(EmEmpleados empleado);

        EmEmpleados patch(Long id, Map<String, Object> updates) throws IntranetException, JsonMappingException;
}
