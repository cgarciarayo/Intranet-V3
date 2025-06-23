package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import es.futurespace.intranet.repository.mantenimiento.cliente.CtTipoGestorDocumentalRepository;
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
public class CtTipoGestorDocumentalServiceImpl implements CtTipoGestorDocumentalService {

    @Autowired
    private CtTipoGestorDocumentalRepository ctTipoGestorDocumentalRepository;

    @Override
    @Transactional // La transacción es de solo lectura
    public List<CtTiposGestorDocumentacion> getAllTiposGestorDocumental() {
        log.info("Obteniendo todos los tipos de gestor documental (sin paginar).");
        return ctTipoGestorDocumentalRepository.findAll();
    }

    @Override
    @Transactional
    public Optional<CtTiposGestorDocumentacion> getByIdTipoGestorDocumental(Integer idTipoGestorDocumental) {
        log.info("Buscando tipo de gestor documental por ID: {}", idTipoGestorDocumental);
        return ctTipoGestorDocumentalRepository.findById(idTipoGestorDocumental);
    }

    @Override
    @Transactional
    public CtTiposGestorDocumentacion createTipoGestorDocumental(CtTiposGestorDocumentacion nuevoTipoGestorDocumental) {
        log.info("Iniciando la creación de un nuevo tipo de gestor documental: {}", nuevoTipoGestorDocumental.getDescripcion());

        // Asegurarse de que el ID sea nulo para que la base de datos lo genere automáticamente
        if (nuevoTipoGestorDocumental.getIdTipoGestorDocumental() != null) {
            log.warn("Se proporcionó un ID ({}) para un nuevo tipo de gestor documental. Se ignorará y se generará uno nuevo.", nuevoTipoGestorDocumental.getIdTipoGestorDocumental());
            nuevoTipoGestorDocumental.setIdTipoGestorDocumental(null);
        }

        // Validación de campos obligatorios
        if (nuevoTipoGestorDocumental.getDescripcion() == null || nuevoTipoGestorDocumental.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción del tipo de gestor documental es obligatoria.");
        }

        CtTiposGestorDocumentacion savedGestorDocumental = ctTipoGestorDocumentalRepository.save(nuevoTipoGestorDocumental);
        log.info("Tipo de gestor documental creado exitosamente con ID: {}", savedGestorDocumental.getIdTipoGestorDocumental());
        return savedGestorDocumental;
    }

    @Override
    @Transactional
    public CtTiposGestorDocumentacion patchTipoGestorDocumental(Integer idTipoGestorDocumental, Map<String, Object> updates) {
        log.info("Iniciando PATCH para el tipo de gestor documental con ID: {}", idTipoGestorDocumental);

        return ctTipoGestorDocumentalRepository.findById(idTipoGestorDocumental)
                .map(gestorExistente -> {
                    for (Map.Entry<String, Object> entry : updates.entrySet()) {
                        String key = entry.getKey();
                        Object value = entry.getValue();

                        switch (key) {
                            case "descripcion":
                                if (value instanceof String) {
                                    String newDescription = ((String) value).trim();
                                    if (newDescription.isEmpty()) {
                                        throw new IllegalArgumentException("La descripción no puede estar vacía.");
                                    }
                                    gestorExistente.setDescripcion(newDescription);
                                } else {
                                    log.warn("Valor incorrecto para 'descripcion'. Se esperaba String, se recibió: {}", value.getClass().getName());
                                    throw new IllegalArgumentException("El campo 'descripcion' debe ser una cadena de texto.");
                                }
                                break;
                            default:
                                log.warn("Campo '{}' no reconocido o no permitido para PATCH en CtTiposGestorDocumentacion.", key);
                                // Si quieres lanzar un error por campos no permitidos, descomenta la siguiente línea:
                                // throw new IllegalArgumentException("Campo no permitido para actualización: " + key);
                                break;
                        }
                    }
                    log.info("Tipo de gestor documental con ID {} actualizado correctamente.", idTipoGestorDocumental);
                    return ctTipoGestorDocumentalRepository.save(gestorExistente);
                })
                .orElseThrow(() -> {
                    log.error("Tipo de gestor documental con ID {} no encontrado para PATCH.", idTipoGestorDocumental);
                    return new NoSuchElementException("No se encontró el tipo de gestor documental con ID: " + idTipoGestorDocumental);
                });
    }

}
