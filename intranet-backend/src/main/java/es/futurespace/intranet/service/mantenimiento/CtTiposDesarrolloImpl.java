package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.repository.mantenimiento.CtTiposDesarrolloRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

@Service
public class CtTiposDesarrolloImpl implements CtTiposDesarrolloService{

    @Autowired
    private CtTiposDesarrolloRepository tdr;

    //GETS
    public Page<CtTiposDesarrollo> getAll(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return tdr.findAll(pageable);
    }

    public CtTiposDesarrollo getID(Integer id){
        return tdr.findByIdTipoDesarrollo(id);
    }

    public Page<CtTiposDesarrollo> getFechaAlta(Date fecha, int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        LocalDate localDate = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Date startOfDay = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date endOfDay = Date.from(localDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusNanos(1).toInstant());

        return tdr.findByFechaAltaBetween(startOfDay, endOfDay, pageable);
    }

    public Page<CtTiposDesarrollo> getIdCiaUsuario(Integer id, int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return tdr.findByIdCiaUsuarioAlta(id, pageable);
    }

    public Page<CtTiposDesarrollo> buscarPorEmpleadoYFechasPaginado(Integer idCiaEmpleado, Date fechaAlta, Date fechaBaja, Pageable pageable) {
        return tdr.findByIdCiaUsuarioAltaAndFechaAltaBetween(idCiaEmpleado, fechaAlta, fechaBaja, pageable);
    }

    public Page<CtTiposDesarrollo> buscarPorFechaModiMayorIgual(Date fechaModi, Pageable pageable) {
        return tdr.findByFechaModiGreaterThanEqual(fechaModi, pageable);
    }

    //PATCH
    @Transactional
    public CtTiposDesarrollo actualizarParcial(Integer idTipoDesarrollo, CtTiposDesarrollo nuevosDatos) {
        CtTiposDesarrollo existente = tdr.findById(idTipoDesarrollo)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));

        if (nuevosDatos.getNombre() != null) {
            existente.setNombre(nuevosDatos.getNombre());
        }
        if (nuevosDatos.getFechaAlta() != null) {
            existente.setFechaAlta(nuevosDatos.getFechaAlta());
        }
        if (nuevosDatos.getIdCiaUsuarioAlta() != null) {
            existente.setIdCiaUsuarioAlta(nuevosDatos.getIdCiaUsuarioAlta());
        }
        if (nuevosDatos.getFechaModi() != null) {
            existente.setFechaModi(nuevosDatos.getFechaModi());
        }
        if (nuevosDatos.getIdCiaUsuarioModi() != null) {
            existente.setIdCiaUsuarioModi(nuevosDatos.getIdCiaUsuarioModi());
        }
        if (nuevosDatos.getFechaBaja() != null) {
            existente.setFechaBaja(nuevosDatos.getFechaBaja());
        }
        if (nuevosDatos.getIdCiaUsuarioBaja() != null) {
            existente.setIdCiaUsuarioBaja(nuevosDatos.getIdCiaUsuarioBaja());
        }

        return tdr.save(existente);
    }

    @Transactional
    public CtTiposDesarrollo actualizarPorFechaYEmpleado(Date fechaModi, Integer idCiaEmpleadoAlta, CtTiposDesarrollo nuevosDatos) {
        // Obtener inicio y fin del día
        LocalDate localDate = fechaModi.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Date inicioDia = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date finDia = Date.from(localDate.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant());

        CtTiposDesarrollo td = tdr.findByFechaModiBetweenAndIdCiaUsuarioAlta(inicioDia, finDia, idCiaEmpleadoAlta);

        if (td == null) {
            throw new RuntimeException("Registro no encontrado");
        }
        // Actualiza campos
        if (nuevosDatos.getNombre() != null) {
            td.setNombre(nuevosDatos.getNombre());
        }
        if (nuevosDatos.getFechaAlta() != null) {
            td.setFechaAlta(nuevosDatos.getFechaAlta());
        }
        if (nuevosDatos.getIdCiaUsuarioAlta() != null) {
            td.setIdCiaUsuarioAlta(nuevosDatos.getIdCiaUsuarioAlta());
        }
        if (nuevosDatos.getFechaModi() != null) {
            td.setFechaModi(nuevosDatos.getFechaModi());
        }
        if (nuevosDatos.getIdCiaUsuarioModi() != null) {
            td.setIdCiaUsuarioModi(nuevosDatos.getIdCiaUsuarioModi());
        }
        if (nuevosDatos.getFechaBaja() != null) {
            td.setFechaBaja(nuevosDatos.getFechaBaja());
        }
        if (nuevosDatos.getIdCiaUsuarioBaja() != null) {
            td.setIdCiaUsuarioBaja(nuevosDatos.getIdCiaUsuarioBaja());
        }

        return tdr.save(td);
    }

    //PUTS
    @Transactional
    public CtTiposDesarrollo actualizarNombre(Integer id, String nuevoNombre){
        CtTiposDesarrollo td = tdr.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        td.setNombre(nuevoNombre);

        return tdr.save(td);
    }

    /*

    Estos campos no se pueden modficar pero se quedan hechos por si en un futuro se necesitasen

    @Transactional
    public CtTiposDesarrollo actualizarIdCiaUsuarioAlta(Integer id, Integer nuevoId){
        CtTiposDesarrollo td = tdr.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        td.setIdCiaUsuarioAlta(nuevoId);

        return tdr.save(td);
    }

    @Transactional
    public CtTiposDesarrollo actualizarIdCiaUsuarioModi(Integer id, Integer nuevoId){
        CtTiposDesarrollo td = tdr.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        td.setIdCiaUsuarioModi(nuevoId);

        return tdr.save(td);
    }

    @Transactional
    public CtTiposDesarrollo actualizarIdCiaUsuarioBaja(Integer id, Integer nuevoId){
        CtTiposDesarrollo td = tdr.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        td.setIdCiaUsuarioBaja(nuevoId);

        return tdr.save(td);
    }
    */

    //POST
    @Transactional
    public CtTiposDesarrollo crearTipoDesarrollo(CtTiposDesarrollo td) {
        CtTiposDesarrollo nuevo = new CtTiposDesarrollo();

        nuevo.setNombre(td.getNombre());
        nuevo.setIdCiaUsuarioAlta(td.getIdCiaUsuarioAlta());
        nuevo.setIdCiaUsuarioModi(td.getIdCiaUsuarioModi());
        nuevo.setIdCiaUsuarioBaja(td.getIdCiaUsuarioBaja());

        return tdr.save(nuevo);
    }
}
