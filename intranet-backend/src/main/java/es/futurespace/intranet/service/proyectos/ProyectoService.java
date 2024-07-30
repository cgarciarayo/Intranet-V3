package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;

import jakarta.mail.MessagingException;

import java.sql.Date;
import java.util.List;

/**
 * Interfaz de contiene los metodos relacionado con alguno de los componentes de un proyecto
 */
public interface ProyectoService {
    ProyectosDTO getProyectoDTO(Integer idProyecto, String usserLogged) throws IntranetException;

    List<PrEquiposTrabajo> getEquipoDeTrabajoProyecto( Integer idProyecto) throws IntranetException;
    PrProyectos getProyectoInfoIA(Integer idProyecto, String usserLogged) throws IntranetException;

    //Añadir fecha de baja
    PrProyectos updateFechaBaja(Integer idProyecto) throws IntranetException;

    //Eliminar fecha de baja
    PrProyectos borrarFechaBaja(Integer idProyecto) throws IntranetException;

    ProyectosDTO updateProyectoDTO(Integer idProyecto, ProyectosDTO proyectosDTO) throws IntranetException;

    ProyectosDTO createProyectoDTO(ProyectosDTO proyectosDTO, Boolean pasaActividad, Boolean migrarImputaciones) throws IntranetException, MessagingException;

    List<ProyectosDTO> createProyectosDTO(List<ProyectosDTO> proyectosDTO) throws IntranetException;

    List<ProyectosDTO> updateProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException;

    List<EmEmpleados> getEmpleadosCanBeValidators() throws IntranetException;

    List<Integer> getProjectsIdsByIdRT(Integer idCiaRT) throws IntranetException;

    List<Integer> getAllEmployeesIdsByProjectsIds(List<Integer> projectsIds) throws IntranetException;

    List<EmEmpleados> getAllEmployeesByProjectsIds(List<Integer> projectsIds) throws IntranetException;

    List<PrProyectos> getHijos(Integer idProyecto) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdRT(Integer idCiaRT) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdRC(Integer idCiaRC) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdsUE(List<Integer> idsUE) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdValidador(Integer idCiaValidador) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdManager(Integer idCiaManager) throws IntranetException;

    List<IaImputacionesProyectos> pasarActividadDesarrolloProyectoHijo(Integer idProyectoPadre);
}
