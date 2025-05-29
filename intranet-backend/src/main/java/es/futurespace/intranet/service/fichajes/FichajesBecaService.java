package es.futurespace.intranet.service.fichajes;


import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.repository.fichajes.AcFichajesBecaRepository;
import es.futurespace.intranet.repository.fichajes.AcTipoFichajeBecaRepository;
import es.futurespace.intranet.repository.fichajes.AcTipoProcedenciaBecaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class FichajesBecaService {

    @Autowired
    private AcFichajesBecaRepository repository;

    @Autowired
    private AcTipoFichajeBecaRepository tipoFichajeRepository;

    @Autowired
    private AcTipoProcedenciaBecaRepository tipoProcedenciaRepository;

    public Page<AcFichajes> getAllFichajes(Pageable pageable) {
        return repository.findAll(pageable);
    }


    public Optional<AcFichajes> getFichajeById(Integer id) {
        return repository.findById(id);
    }

    public AcFichajes save(AcFichajes fichaje) {
        return repository.save(fichaje);
    }

    public List<AcFichajes> getByIdCiaEmpleado(Integer idCiaEmpleado) {
        return repository.findByIdCiaEmpleado(idCiaEmpleado);
    }

    public List<AcFichajes> findByidCiaEmpleadoAndHoraFichajeBetween(Integer idCiaEmpleado, Date from, Date to) {
        return repository.findByIdCiaEmpleadoAndHoraFichajeBetween(idCiaEmpleado, from, to);
    }

    public List<AcFichajes> findByHoraFichajeAfter(Date since) {
        return repository.findByHoraFichajeAfter(since);
    }

    public Optional<AcFichajes> updateFichaje(Integer id, AcFichajes updatedData) {
        return repository.findById(id).map(existing -> {
            existing.setIdCiaEmpleado(updatedData.getIdCiaEmpleado());

            // Actualización de entidades relacionadas
            Optional.ofNullable(updatedData.getAcTipoFichaje())
                    .flatMap(tipoFichaje -> tipoFichajeRepository.findById(tipoFichaje.getTipoFichaje()))
                    .ifPresent(existing::setAcTipoFichaje);

            existing.setTarjeta(updatedData.getTarjeta());

            Optional.ofNullable(updatedData.getAcTipoProcedencia())
                    .flatMap(tipoProcedencia -> tipoProcedenciaRepository.findById(tipoProcedencia.getIdProcedencia()))
                    .ifPresent(existing::setAcTipoProcedencia);

            existing.setHoraFichaje(new Date()); // Se actualiza la hora de fichaje como fecha de modificación
            return repository.save(existing);
        });
    }

    public Optional<AcFichajes> patchFichaje(Integer id, Map<String, Object> updates) {
        Optional<AcFichajes> optionalFichaje = repository.findById(id);
        if (optionalFichaje.isEmpty()) return Optional.empty();

        AcFichajes existing = optionalFichaje.get();

        updates.forEach((key, value) -> {
            switch (key) {
                case "idCiaEmpleado" -> existing.setIdCiaEmpleado((Integer) value);
                case "tipoFichaje" -> {
                    if (value instanceof Integer) {
                        tipoFichajeRepository.findById((Integer) value)
                                .ifPresent(existing::setAcTipoFichaje);
                    }
                }
                case "tarjeta" -> existing.setTarjeta((String) value);
                case "idProcedencia" -> {
                    if (value instanceof Integer) {
                        tipoProcedenciaRepository.findById((Integer) value)
                                .ifPresent(existing::setAcTipoProcedencia);
                    }
                }
                case "horaFichaje" -> existing.setHoraFichaje(new Date(((Number) value).longValue()));
            }
        });
        existing.setHoraFichaje(new Date()); // Se actualiza la hora de fichaje como fecha de modificación
        return Optional.of(repository.save(existing));
    }
}