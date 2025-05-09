package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import org.springframework.data.domain.Page;

import java.util.Date;
import java.util.List;

public interface IaImputacionesProyectoApiService {

    Page<IaImputacionesProyectos> getAll(int page, int size);
    IaImputacionesProyectos getID(Integer id);

    List<IaImputacionesProyectos> getUsuarioAlta(Integer id);

    Page<IaImputacionesProyectos> getIdCiaValidador(Integer id, int page, int size);

    Page<IaImputacionesProyectos> getFechaAlta(Date fecha, int page, int size);

    IaImputacionesProyectos actualizarIdPeriodoImputacion(Integer id, Integer nuevoId);

    IaImputacionesProyectos actualizarIdProyecto(Integer id, Integer nuevoId);

    IaImputacionesProyectos actualizarIdTipoActividad(Integer id, Integer nuevoId);

    IaImputacionesProyectos actualizarIdEstadoImputacion(Integer id, Integer nuevoId);

    IaImputacionesProyectos actualizarObservaciones(Integer id, String nuevaObservacion);

    IaImputacionesProyectos actualizarIdCiaValidador(Integer id, Integer nuevoId);

    IaImputacionesProyectos actualizarFechaAlta(Integer id, Date nuevaFecha);

    IaImputacionesProyectos actualizarIdCiaUsuarioAlta(Integer id, Integer nuevoId);

    IaImputacionesProyectos actualizarFechaModi(Integer id, Date nuevaFecha);

    IaImputacionesProyectos actualizarIdCiaUsuarioModi(Integer id, Integer nuevoId);

    IaImputacionesProyectos crearImputacion(IaImputacionesProyectos ia);

}
