package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.Map;

/**
 * Interfaz del servicio de migración de empleados
 */
public interface EmpleadoMigracionService {
        Page<EmEmpleados> findAll(Pageable p, Date fechaModificacion, Date fechaAlta);

        EmEmpleados findById(Long id) throws IntranetException;

        EmEmpleados update(Long id, EmEmpleados empleado, Integer usuarioAlta) throws IntranetException;

        EmEmpleados create(EmEmpleados empleado, Integer usuarioAlta) throws IntranetException;

        EmEmpleados patch(Long id, Map<String, Object> updates, Integer usuarioAlta) throws IntranetException, JsonMappingException;
}
