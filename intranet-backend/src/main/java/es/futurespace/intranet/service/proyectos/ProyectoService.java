package es.futurespace.intranet.service.proyectos;


import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;

import javax.mail.MessagingException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

/**
 * Interfaz de contiene los metodos relacionado con alguno de los componentes de un proyecto
 */
public interface ProyectoService {


    ProyectosDTO getProyectoDTO(Integer idProyecto, String usserLogged) throws IntranetException;

    PrProyectos getProyectoInfoIA(Integer idProyecto, String usserLogged) throws IntranetException;

    ProyectosDTO updateProyectoDTO(Integer idProyecto, ProyectosDTO proyectosDTO) throws IntranetException, MessagingException;

    ProyectosDTO createProyectoDTO(ProyectosDTO proyectosDTO) throws IntranetException, MessagingException;

    List<ProyectosDTO> createProyectosDTO(List<ProyectosDTO> proyectosDTO) throws IntranetException, MessagingException;

    List<ProyectosDTO> updateProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException, MessagingException, InvocationTargetException, IllegalAccessException;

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





}
