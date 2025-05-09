package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectoApiRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class IaImputacionesProyectoServiceApiImpl implements IaImputacionesProyectoApiService {

    @Autowired
    private IaImputacionesProyectoApiRepository imputacionesProyectoRepositorio;

    public Page<IaImputacionesProyectos> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return imputacionesProyectoRepositorio.findAll(pageable);
    }
    public IaImputacionesProyectos getID(Integer id){
        return imputacionesProyectoRepositorio.findByIdImputacionProyecto(id);
    }

    public List<IaImputacionesProyectos> getUsuarioAlta(Integer id){
        return imputacionesProyectoRepositorio.findByIdCiaUsuarioAlta(id);
    }

    public Page<IaImputacionesProyectos> getIdCiaValidador(Integer id, int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return imputacionesProyectoRepositorio.findByIdCiaValidador(id, pageable);
    }

    public Page<IaImputacionesProyectos> getFechaAlta(Date fecha, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        LocalDate localDate = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        Date startOfDay = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date endOfDay = Date.from(localDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusNanos(1).toInstant());

        return imputacionesProyectoRepositorio.findByFechaAltaBetween(startOfDay, endOfDay, pageable);
    }

    @Transactional
    public IaImputacionesProyectos actualizarIdPeriodoImputacion(Integer id, Integer nuevoId){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
            .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setIdPeriodoImputacion(nuevoId);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos actualizarIdProyecto(Integer id, Integer nuevoId){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setIdProyecto(nuevoId);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos actualizarIdTipoActividad(Integer id, Integer nuevoId){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setIdTipoActividad(nuevoId);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos actualizarIdEstadoImputacion(Integer id, Integer nuevoId){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setIdEstadoImputacion(nuevoId);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos actualizarObservaciones(Integer id, String nuevaObservacion){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setObservaciones(nuevaObservacion);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos actualizarIdCiaValidador(Integer id, Integer nuevoId){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setIdCiaValidador(nuevoId);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos actualizarFechaAlta(Integer id, Date nuevaFecha){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setFechaAlta(nuevaFecha);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos actualizarIdCiaUsuarioAlta(Integer id, Integer nuevoId){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setIdCiaUsuarioAlta(nuevoId);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos actualizarFechaModi(Integer id, Date nuevaFecha){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setFechaModi(nuevaFecha);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos actualizarIdCiaUsuarioModi(Integer id, Integer nuevoId){
        IaImputacionesProyectos ia = imputacionesProyectoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Id no encontrado"));
        ia.setIdCiaUsuarioModi(nuevoId);

        return imputacionesProyectoRepositorio.save(ia);
    }

    @Transactional
    public IaImputacionesProyectos crearImputacion(IaImputacionesProyectos ia) {
        IaImputacionesProyectos nueva = new IaImputacionesProyectos();

        nueva.setIdPeriodoImputacion(ia.getIdPeriodoImputacion());
        nueva.setIdProyecto(ia.getIdProyecto());
        nueva.setIdTipoActividad(ia.getIdTipoActividad());
        nueva.setIdEstadoImputacion(ia.getIdEstadoImputacion());
        nueva.setObservaciones(ia.getObservaciones());
        nueva.setIdCiaUsuarioAlta(ia.getIdCiaUsuarioAlta());

        return imputacionesProyectoRepositorio.save(nueva);
    }

}
