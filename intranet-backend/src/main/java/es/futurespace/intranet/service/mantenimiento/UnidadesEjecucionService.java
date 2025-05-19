package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Unidades de Ejecucion
 */
public interface UnidadesEjecucionService {

    CtUnidadesEjecucion createUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion) throws IntranetException;
    CtUnidadesEjecucion updateUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion) throws IntranetException;
    List<CtUnidadesEjecucion> getAllUnits();
    List<CtUnidadesEjecucion> getAllUnidadesEjecucion(String vistaOrigen);
    Page<UnidadesEjecucionDTO> getUnidadesEjecicion(Boolean activos, Pageable pageable, String userTextFilter);
    List<CtUnidadesEjecucion> getUnidadesEjecucionActivasList() throws IntranetException;
    List<CtUnidadesEjecucion> getAllUnidadesEjecucionNoPage() throws IntranetException;
    CtUnidadesEjecucion deleteUnidadEjecucion(Integer idUnidadEjecucion) throws IntranetException;
    CtUnidadesEjecucion activarUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion) throws IntranetException;
    EmEmpleados findEmpleadoPM(UnidadesEjecucionDTO u);
    EmEmpleados findEmpleadoDirector(UnidadesEjecucionDTO u) throws IntranetException;
    List<UnidadesEjecucionDTO> setEmpleados(List<CtUnidadesEjecucion> unidadesEjecucion);
    Page<UnidadesEjecucionDTO> setEmpleadosPaginados(Page<CtUnidadesEjecucion> unidadesEjecucion);
    //API - DATAVERSO
    public Page <UnidadesEjecucionDTO> getAll_UnidadesEjecucion(Pageable pageable);
    public CtUnidadesEjecucion getByIdUnidadEjecucion(Integer id);
    public List<UnidadesEjecucionDTO> findFechaModi(LocalDate fModi);
    public List<UnidadesEjecucionDTO> findByIdCiaDirector(Integer id);

    public List<UnidadesEjecucionDTO> idCiaUsuarioModi(Integer idCiaUsuarioModi);

    public List<UnidadesEjecucionDTO> idCiaUsuarioAlta(Integer idCiaUsuarioAlta);

    public CtUnidadesEjecucion addUnidadEjecucion (CtUnidadesEjecucion uniE);
}
