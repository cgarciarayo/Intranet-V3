package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasBecaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestionar las imputaciones de horas.
 */
@Service
public class IaImputacionesHorasBecaServiceImpl implements IaImputacionesHorasBecaService {

    @Autowired
    private IaImputacionesHorasBecaRepository iaImputacionesHorasBecaRepository;

    /**
     * Consulta todas las imputaciones de horas con paginación.
     *
     * @param pageable Información de paginación.
     * @return Página de imputaciones de horas.
     */
    public Page<IaImputacionesHoras> all(Pageable pageable) {
        return iaImputacionesHorasBecaRepository.findAll(pageable);
    }

    /**
     * Modifica una imputación de horas existente.
     *
     * @param imputacionModificada La imputación de horas modificada.
     */
    public void modificarImputacion(IaImputacionesHoras imputacionModificada) {
        if (iaImputacionesHorasBecaRepository.existsById(imputacionModificada.getIdImputacion())) {
            IaImputacionesHoras imputacionExistente = iaImputacionesHorasBecaRepository.findById(imputacionModificada.getIdImputacion()).orElse(null);

            if (imputacionExistente != null) {
                // Actualizar los campos
                imputacionExistente.setIdImputacionProyecto(imputacionModificada.getIdImputacionProyecto());
                imputacionExistente.setFechaImputacion(imputacionModificada.getFechaImputacion());
                imputacionExistente.setHorasImputadas(imputacionModificada.getHorasImputadas());

                if (imputacionModificada.getFechaModi() != null) {
                    imputacionExistente.setFechaModi(imputacionModificada.getFechaModi());
                } else {
                    imputacionExistente.setFechaModi(new Date()); // O la lógica que necesites para la fecha de modificación
                }
                if (imputacionModificada.getIdCiaUsuarioModi() != null) {
                    imputacionExistente.setIdCiaUsuarioModi(imputacionModificada.getIdCiaUsuarioModi());
                }
                // Guardar los cambios en la base de datos
                iaImputacionesHorasBecaRepository.save(imputacionExistente);
            } else {
                throw new RuntimeException("No se encontró la imputación con ID: " + imputacionModificada.getIdImputacion());
            }
        } else {
            throw new RuntimeException("No existe una imputación con el ID proporcionado: " + imputacionModificada.getIdImputacion());
        }
    }


    /**
     * Modifica una imputación existente en la base de datos.
     *
     * @param idImputacion el ID de la imputación que se desea modificar.
     * @param imputacionModificada el objeto que contiene los nuevos valores para la imputación.
     * @throws RuntimeException si no se encuentra la imputación con el ID proporcionado.
     */
    public void modificarImputacionId(Integer idImputacion, IaImputacionesHoras imputacionModificada) {
        Optional<IaImputacionesHoras> optionalImputacion = iaImputacionesHorasBecaRepository.findByIdImputacion(idImputacion);
        if (optionalImputacion.isPresent()) {
            IaImputacionesHoras imputacionExistente = optionalImputacion.get();
            
            imputacionExistente.setIdImputacionProyecto(imputacionModificada.getIdImputacionProyecto());
            imputacionExistente.setFechaImputacion(imputacionModificada.getFechaImputacion());
            imputacionExistente.setHorasImputadas(imputacionModificada.getHorasImputadas());

            if (imputacionModificada.getFechaModi() != null) {
                imputacionExistente.setFechaModi(imputacionModificada.getFechaModi());
            } else {
                imputacionExistente.setFechaModi(new Date());
            }
            if (imputacionModificada.getIdCiaUsuarioModi() != null) {
                imputacionExistente.setIdCiaUsuarioModi(imputacionModificada.getIdCiaUsuarioModi());
            }

            iaImputacionesHorasBecaRepository.save(imputacionExistente);
        }
    }

    public List<IaImputacionesHoras> consultarPorFechaModiMayorOIgual(LocalDate fechaModi) {
         return iaImputacionesHorasBecaRepository.findByFechaModiGreaterThanEqual(fechaModi);
    }

    /**
     * Obtiene una imputación de horas por su ID.
     *
     * @param idImputacion ID de la imputación.
     * @return La imputación de horas correspondiente al ID, o null si no se encuentra.
     */
    public IaImputacionesHoras obtenerPorId(Integer idImputacion) {
        return iaImputacionesHorasBecaRepository.findByIdImputacion(idImputacion).orElse(null);
    }

    /**
     * Crea una nueva imputación de horas.
     *
     * @param nuevaImputacion La nueva imputación de horas.
     * @return La imputación de horas creada.
     */
    public IaImputacionesHoras crearImputacion(IaImputacionesHoras nuevaImputacion) {
        // Establecer la fecha de alta si no viene en la petición
        if (nuevaImputacion.getFechaAlta() == null) {
            nuevaImputacion.setFechaAlta(new Date());
        }
        return iaImputacionesHorasBecaRepository.save(nuevaImputacion);
    }

    /**
     * Consulta las imputaciones de horas entre dos fechas.
     *
     * @param startDate Fecha de inicio.
     * @param endDate Fecha de fin.
     * @return Lista de imputaciones de horas entre las fechas especificadas.
     */
    public List<IaImputacionesHoras> consultarFechas(LocalDate startDate, LocalDate endDate) {
        return iaImputacionesHorasBecaRepository.consultaFechas(startDate, endDate);
    }
}
