package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

/**
 * Interfaz del servicio de TipoProyecto
 */
public interface TiposProyectoService {

    List<CtTiposProyecto> getAllTipoProyectos(boolean soloActivos);

    CtTiposProyecto getTipoProyectos(Integer idTipoProyecto) throws IntranetException;

    CtTiposProyecto createTipoProyectos(CtTiposProyecto ctTiposProyecto) throws IntranetException;

    CtTiposProyecto updateTipoProyectos(CtTiposProyecto ctTiposProyecto) throws IntranetException;

    CtTiposProyecto bajaTipoProyectos(Integer idTipoProyecto) throws IntranetException;

    CtTiposProyecto ActivarTipoProyecto(CtTiposProyecto tiposProyecto) throws IntranetException;

    Page<CtTiposProyecto> getByFechaAltaOrFechaModi(Date fecha, int page, int size);

}
