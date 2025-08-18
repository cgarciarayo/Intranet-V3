package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.ClClientes_beca;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a EstadosProyecto
 */
public interface EstadosProyectoService {

    //Obtiene todos los EstadosProyecto
    Page<CtEstadosProyecto> getAllEstadosProyecto(Pageable pageable, boolean filterActive) throws IntranetException;
    List<CtEstadosProyecto> getAllEstadosProyectoList(boolean filterActive) throws IntranetException;

    //Da de alta un ctEstadosProyecto
    CtEstadosProyecto createEstadosProyecto(CtEstadosProyecto ctEstadosProyecto) throws IntranetException;

    //Modifica un puesto
    CtEstadosProyecto updateEstadosProyecto(CtEstadosProyecto ctEstadosProyecto) throws IntranetException;

    //Da de baja un puesto
    CtEstadosProyecto bajaEstadosProyecto(Integer idEstadoProyecto) throws IntranetException;

    List<CtEstadosProyecto> getEstadosProyectoForActiveProjectsOrAllProjects(boolean filterActive);

    CtEstadosProyecto activarEstadosProyecto(CtEstadosProyecto estadoPoyecto) throws IntranetException;

    Page<CtEstadosProyecto> findByFechaAltaDesdeOrFechaModiDesde(LocalDateTime fecha, Pageable pageable);
}
