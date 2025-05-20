package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.repository.mantenimiento.CtPuestosBecaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.*;

@Service
public class CtPuestosBecaService {

    @Autowired
    private CtPuestosBecaRepository repository;

    public Optional<CtPuestos> findById(Integer id) {
        return repository.findById(id);
    }

    public List<CtPuestos> findByUsuarioAltaAndFechaInicioBetween(Integer idCiaUsuarioAlta, Date from, Date to) {
        return repository.findByIdCiaUsuarioAltaAndFechaInicioAplicacionBetween(idCiaUsuarioAlta, from, to);
    }

    public List<CtPuestos> findByFechaModiAfter(Date since) {
        return repository.findByFechaModiAfter(since);
    }

    public CtPuestos save(CtPuestos puesto) {
        return repository.save(puesto);
    }

    public Optional<CtPuestos> update(Integer id, CtPuestos updated) {
        return repository.findById(id).map(existing -> {
            existing.setNombre(updated.getNombre());
            existing.setConRentabilidad(updated.getConRentabilidad());
            existing.setFechaInicioAplicacion(updated.getFechaInicioAplicacion());
            existing.setCosteHora(updated.getCosteHora());
            existing.setFechaBaja(updated.getFechaBaja());
            existing.setIdCiaUsuarioModi(updated.getIdCiaUsuarioModi());
            existing.setFechaModi(new java.sql.Date(System.currentTimeMillis()));
            return repository.save(existing);
        });
    }

    public Optional<CtPuestos> partialUpdate(Integer id, CtPuestos partial) {
        return repository.findById(id).map(existing -> {
            if (partial.getNombre() != null) existing.setNombre(partial.getNombre());
            if (partial.getConRentabilidad() != null) existing.setConRentabilidad(partial.getConRentabilidad());
            if (partial.getFechaInicioAplicacion() != null) existing.setFechaInicioAplicacion(partial.getFechaInicioAplicacion());
            if (partial.getFechaBaja() != null) existing.setFechaBaja(partial.getFechaBaja());
            if (partial.getCosteHora() != null) existing.setCosteHora(partial.getCosteHora());
            if (partial.getIdCiaUsuarioModi() != null) existing.setIdCiaUsuarioModi(partial.getIdCiaUsuarioModi());

            existing.setFechaModi(new java.sql.Date(System.currentTimeMillis()));
            return repository.save(existing);
        });
    }
}
