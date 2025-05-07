package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.migracion.EmpleadoMigracionRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

import static es.futurespace.intranet.utils.enums.ErroresEnum.EMPLOYEE_NOT_FOUND;

/**
 * Servicio de empleados utilizado para la tabla de empleados en la migración al dataverso
 * Maneja las operaciones CRUD de empleados.
 */
@Service
public class EmpleadoMigracionServiceImpl implements EmpleadoMigracionService {

    private final EmpleadoMigracionRepository empleadoMigracionRepository;

    // mapper utilizado para facilitar las operaciones patch
    private final ObjectMapper objectMapper;

    @Autowired
    public EmpleadoMigracionServiceImpl(EmpleadoMigracionRepository empleadoMigracionRepository, ObjectMapper objectMapper) {
        this.empleadoMigracionRepository = empleadoMigracionRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Devuelve de la base de datos todos los empleados, separándolos por páginas para reducir el tamaño de las respuestas.
     *
     * @param p                 objeto de paginación, contiene el comienzo y tamaño de la página
     * @param fechaModificacion filtro para buscar los empleados que han sido modificados a partir de una cierta fecha
     * @return Una página con los empleados pedidos
     */
    @Override
    public Page<EmEmpleados> findAll(Pageable p, java.util.Date fechaModificacion) {
        if (fechaModificacion != null) {
            return this.empleadoMigracionRepository.findByFechaModiAfter(fechaModificacion, p);
        } else {
            return this.empleadoMigracionRepository.findAll(p);
        }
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
    public EmEmpleados update(Long id, EmEmpleados empleado) throws IntranetException {
        EmEmpleados oldEmployee = empleadoMigracionRepository.findByIdCiaEmpleado(id)
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

        // Copia todos los campos del empleado nuevo al antiguo, con la excepción de los ids
        BeanUtils.copyProperties(empleado, oldEmployee, "idEmpleado", "idCiaEmpleado");

        return empleadoMigracionRepository.save(oldEmployee);
    }

    /**
     * Crea un nuevo empleado
     * @param empleado el empleado que va a ser añadido a la base de datos
     * @return el empleado creado
     */
    @Override
    public EmEmpleados create(EmEmpleados empleado) {
        return this.empleadoMigracionRepository.save(empleado);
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
    public EmEmpleados patch(Long id, Map<String, Object> patchMap) throws IntranetException, JsonMappingException {
        EmEmpleados existingEmployee = empleadoMigracionRepository.findByIdCiaEmpleado(id)
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

        // Aplicar cambios en los campos permitidos
        patchMap.remove("idEmpleado");
        patchMap.remove("idCiaEmpleado");
        objectMapper.updateValue(existingEmployee, patchMap);

        return empleadoMigracionRepository.save(existingEmployee);
    }

}
