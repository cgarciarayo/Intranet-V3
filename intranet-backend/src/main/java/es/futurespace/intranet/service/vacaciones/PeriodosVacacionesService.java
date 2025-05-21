package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesApiRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
public class PeriodosVacacionesService {

    @Autowired
    private PeriodosVacacionesApiRepository repository;

    public List<VcPeriodosVacaciones> getAllPeriodos() {
        return repository.findAll();
    }

    public Optional<VcPeriodosVacaciones> getPeriodoById(Integer id) {
        return repository.findById(id);
    }

    public Optional<VcPeriodosVacaciones> updatePeriodo(Integer id, VcPeriodosVacaciones updatedData) {
        return repository.findById(id).map(existing -> {
            existing.setFechaInicio(updatedData.getFechaInicio());
            existing.setFechaFin(updatedData.getFechaFin());
            existing.setIdCiaUsuarioModi(updatedData.getIdCiaUsuarioModi());
            existing.setFechaModi(new java.util.Date());
            return repository.save(existing);
        });
    }

    public VcPeriodosVacaciones save(VcPeriodosVacaciones periodo) {
        return repository.save(periodo);
    }


    public List<VcPeriodosVacaciones> getByIdCiaEmpleado(Integer idCiaEmpleado) {
        return repository.findByIdCiaEmpleado(idCiaEmpleado);
    }

    public List<VcPeriodosVacaciones> getByIdSolicitud(Integer idSolicitud) {
        return repository.findByIdSolicitudVacaciones(idSolicitud);
    }

    public List<VcPeriodosVacaciones> findByFechaBetween(java.sql.Date from, java.sql.Date to) {
        return repository.findByFechaInicioGreaterThanEqualAndFechaFinLessThanEqual(from, to);
    }

    public List<VcPeriodosVacaciones> findByFechaModiAfter(java.util.Date since) {
        return repository.findByFechaModiAfter(since);
    }

    public Optional<VcPeriodosVacaciones> patchPeriodo(Integer id, Map<String, Object> updates) {
        Optional<VcPeriodosVacaciones> optionalPeriodo = repository.findById(id);
        if (optionalPeriodo.isEmpty()) return Optional.empty();

        VcPeriodosVacaciones existing = optionalPeriodo.get();

        updates.forEach((key, value) -> {
            switch (key) {
                case "idSolicitudVacaciones" -> existing.setIdSolicitudVacaciones((Integer) value);
                case "idCiaEmpleado" -> existing.setIdCiaEmpleado((Integer) value);
                case "fechaInicio" -> existing.setFechaInicio(java.sql.Date.valueOf(value.toString()));
                case "fechaFin" -> existing.setFechaFin(java.sql.Date.valueOf(value.toString()));
                case "idCiaUsuarioModi" -> existing.setIdCiaUsuarioModi((Integer) value);
            }
        });
        return Optional.of(repository.save(existing));
    }



}
