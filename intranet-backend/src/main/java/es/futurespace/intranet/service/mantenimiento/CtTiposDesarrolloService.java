package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;


public interface CtTiposDesarrolloService {

    //GETS
    Page<CtTiposDesarrollo> getAll(int page, int size);

    CtTiposDesarrollo getID(Integer id);

    Page<CtTiposDesarrollo> getFechaAlta(Date fecha, int page, int size);

    Page<CtTiposDesarrollo> getIdCiaUsuario(Integer id, int page, int size);

    Page<CtTiposDesarrollo> buscarPorEmpleadoYFechasPaginado(Integer idCiaEmpleado, Date fechaAlta, Date fechaBaja, Pageable pageable);

    Page<CtTiposDesarrollo> buscarPorFechaModiMayorIgual(Date fechaModi, Pageable pageable);

    //PATCH
    CtTiposDesarrollo actualizarParcial(Integer id, CtTiposDesarrollo nuevosDatos);

    CtTiposDesarrollo actualizarPorFechaYEmpleado(Date fechaModi, Integer idCiaEmpleadoAlta, CtTiposDesarrollo nuevosDatos);

    //PUTS
    CtTiposDesarrollo actualizarNombre(Integer id, String nuevoNombre);

    //CtTiposDesarrollo actualizarIdCiaUsuarioAlta(Integer id, Integer nuevoId);
    //CtTiposDesarrollo actualizarIdCiaUsuarioModi(Integer id, Integer nuevoId);
    //CtTiposDesarrollo actualizarIdCiaUsuarioBaja(Integer id, Integer nuevoId);

    //POST
    CtTiposDesarrollo crearTipoDesarrollo(CtTiposDesarrollo td);
}
