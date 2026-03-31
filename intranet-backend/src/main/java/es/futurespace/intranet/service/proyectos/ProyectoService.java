package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;

import jakarta.mail.MessagingException;

import java.math.BigDecimal;
import java.sql.Date;
import java.text.ParseException;
import java.util.List;

/**
 * Interfaz de contiene los metodos relacionado con alguno de los componentes de un proyecto
 */
public interface ProyectoService {
    ProyectosDTO getProyectoDTO(Integer idProyecto, String usserLogged) throws IntranetException;

    List<PrEquiposTrabajo> getEquipoDeTrabajoProyecto( Integer idProyecto) throws IntranetException;
    PrProyectos getProyectoInfoIA(Integer idProyecto, String usserLogged) throws IntranetException;

    ProyectosDTO updateProyectoDTO(Integer idProyecto, ProyectosDTO proyectosDTO) throws IntranetException;

    List<java.util.Date> comprobarImputacionesProyecto(Integer idProyecto) throws IntranetException;

    List<java.util.Date> comprobarMesesPlanning(Integer idProyecto) throws IntranetException;

    boolean comprobarValoresPlanning(Integer idProyecto, Date fechaInicio, Date fechaFin) throws IntranetException;

    boolean comprobarValoresEjecuciones(Integer idProyecto, Date fechaInicio, Date fechaFin) throws IntranetException;

    void eliminarRegistrosPlanningFueraFecha(Integer idProyecto, Date fechaInicio, Date fechaFin) throws IntranetException;

    PrProyectos updateFechaBaja(Integer idProyecto) throws IntranetException;

    PrProyectos borrarFechaBaja(Integer idProyecto) throws IntranetException;

    Integer transparentSave(ProyectosDTO proyectosDTO, Boolean pasarActivdad, Boolean migrarImputaciones) throws IntranetException;

    ProyectosDTO createProyectoDTO(ProyectosDTO proyectosDTO, Boolean pasaActividad, Boolean migrarImputaciones) throws IntranetException, MessagingException;

    boolean comprobarFechaImputaciones21(Date fechaInicio, Date fechaFin, Integer idProyectoPadre) throws IntranetException;

    boolean comprobarNombre(String nombre) throws IntranetException;

    boolean comprobarSumaOferta(Integer idProyectoPadre, Integer idProyecto, BigDecimal valorOferta) throws IntranetException;

    List<ProyectosDTO> createProyectosDTO(List<ProyectosDTO> proyectosDTO) throws IntranetException;

    List<ProyectosDTO> updateProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException;

    void deleteProyectoVolverCancelar(Integer idProyecto) throws IntranetException;

    void deleteEmployeeOfWorkteam(Integer idCiaEmpleado, Integer idProyecto) throws IntranetException;

    void editEmployeeOfWorkteam(Integer idCiaEmpleado, Date fechaInicioOld, Date fechaFinOld,
                                Date fechaInicioNew, Date fechaFinNew, Integer dedicationPorcentageEdit, Integer idProyecto) throws IntranetException;
    //void cancelEquipoTrabajo (List<EmpleadoEquipoDTO> equipo , Integer idProyecto) throws IntranetException, ParseException;

    void deletevalidador (Integer idCiaEmpleado, Integer idProyecto) throws IntranetException, ParseException;

    void addValidador (List<Integer> validadores, Integer idProyecto) throws IntranetException, ParseException;

    List<EmEmpleados> getEmpleadosCanBeValidators() throws IntranetException;

    List<Integer> getProjectsIdsByIdRT(Integer idCiaRT) throws IntranetException;

    List<Integer> getAllEmployeesIdsByProjectsIds(List<Integer> projectsIds) throws IntranetException;

    Integer getIdProjectByName(String nombre) throws IntranetException;

    List<EmEmpleados> getAllEmployeesByProjectsIds(List<Integer> projectsIds) throws IntranetException;

    List<PrProyectos> getHijos(Integer idProyecto) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdRT(Integer idCiaRT) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdRC(Integer idCiaRC) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdsUE(List<Integer> idsUE) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdValidador(Integer idCiaValidador) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdManager(Integer idCiaManager) throws IntranetException;

    List<IaImputacionesProyectos> pasarActividadDesarrolloProyectoHijo(Integer idProyectoPadre);

    boolean getTamSdmCliente(Integer idProyecto, Integer userLogged) throws IntranetException;

    boolean tamEntradaProyectos(Integer idCliente, Integer userLogged) throws IntranetException;
}