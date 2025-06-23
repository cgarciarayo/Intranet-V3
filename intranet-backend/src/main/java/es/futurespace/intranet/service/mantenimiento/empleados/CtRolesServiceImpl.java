package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.repository.mantenimiento.cliente.CtRolesRepository;
import jakarta.transaction.Transactional;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@Log4j2
public class CtRolesServiceImpl implements CtRolesService {

    @Autowired
    private CtRolesRepository ctRolesRepository;

    @Override
    @Transactional
    public List<CtRoles> getAllRoles() {
        log.info("Obteniendo todos los roles.");
        return ctRolesRepository.findAll();
    }

    @Override
    @Transactional
    public Optional<CtRoles> getRoleById(Integer idRol) {
        log.info("Obteniendo rol por ID: {}", idRol);
        return ctRolesRepository.findById(idRol);
    }

    @Override
    @Transactional
    public CtRoles createRole(CtRoles newRole) {
        log.info("Intentando crear un nuevo rol: {}", newRole.getNombre());

        // Asegurar que el ID sea nulo para que la base de datos lo autogenere
        if (newRole.getIdRol() != null) {
            log.warn("Se proporcionó un ID ({}) para el nuevo rol. Se ignorará y se generará uno nuevo por la DB.", newRole.getIdRol());
            newRole.setIdRol(null);
        }

        // Validación básica
        if (newRole.getNombre() == null || newRole.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del rol no puede ser nulo o vacío.");
        }

        // Opcional: Verificar si ya existe un rol con este nombre
        if (ctRolesRepository.findByNombre(newRole.getNombre()).isPresent()) {
            log.warn("Ya existe un rol con el nombre '{}'.", newRole.getNombre());
            throw new IllegalArgumentException("Ya existe un rol con el nombre '" + newRole.getNombre() + "'.");
        }

        CtRoles savedRole = ctRolesRepository.save(newRole);
        log.info("Rol creado exitosamente con ID: {}", savedRole.getIdRol());
        return savedRole;
    }

    @Override
    @Transactional
    public CtRoles patchRole(Integer idRol, Map<String, Object> updates) {
        log.info("Iniciando PATCH para el rol con ID: {}", idRol);

        return ctRolesRepository.findById(idRol)
                .map(existingRole -> {
                    boolean updated = false;
                    for (Map.Entry<String, Object> entry : updates.entrySet()) {
                        String key = entry.getKey();
                        Object value = entry.getValue();

                        switch (key) {
                            case "nombre":
                                if (value instanceof String) {
                                    String newNombre = ((String) value).trim();
                                    if (newNombre.isEmpty()) {
                                        throw new IllegalArgumentException("El nombre del rol no puede estar vacío.");
                                    }
                                    // Opcional: Verificar duplicidad del nombre al actualizar
                                    Optional<CtRoles> existingRoleWithName = ctRolesRepository.findByNombre(newNombre);
                                    if (existingRoleWithName.isPresent() &&
                                            !existingRoleWithName.get().getIdRol().equals(idRol)) {
                                        log.warn("Se intentó cambiar el nombre del rol a '{}', pero ya existe otro rol con este nombre.", newNombre);
                                        throw new IllegalArgumentException("Ya existe otro rol con el nombre '" + newNombre + "'.");
                                    }
                                    existingRole.setNombre(newNombre);
                                    updated = true;
                                } else {
                                    log.warn("Tipo de valor inválido para 'nombre'. Se esperaba String, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'nombre' debe ser una cadena de texto.");
                                }
                                break;
                            default:
                                log.warn("Campo '{}' no reconocido o no permitido para PATCH en CtRoles.", key);
                                break;
                        }
                    }
                    if (!updated) {
                        log.info("No se aplicaron cambios al rol con ID {}.", idRol);
                    }
                    log.info("Rol con ID {} actualizado parcialmente con éxito.", idRol);
                    return ctRolesRepository.save(existingRole);
                })
                .orElseThrow(() -> {
                    log.error("No se encontró el rol con ID {} para la operación PATCH.", idRol);
                    return new NoSuchElementException("No se encontró el rol con ID " + idRol + ".");
                });
    }

}
