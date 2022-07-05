package es.futurespace.intranet.service.proyectos;


import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import javax.mail.MessagingException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

/** Interfaz de contiene los metodos relacionado con alguno de los componentes de un proyecto*/
public interface ProyectoService{


    ProyectosDTO getProyectoDTO (Integer idProyecto, String usserLogged) throws IntranetException;

    PrProyectos getProyectoInfoIA (Integer idProyecto, String usserLogged) throws IntranetException;

    ProyectosDTO updateProyectoDTO (Integer idProyecto, ProyectosDTO proyectosDTO) throws IntranetException, MessagingException;

    ProyectosDTO createProyectoDTO (ProyectosDTO proyectosDTO) throws IntranetException, MessagingException;

    List<ProyectosDTO> createProyectosDTO(List<ProyectosDTO> proyectosDTO) throws IntranetException, MessagingException;

    List<ProyectosDTO> updateProyectosDTO(List<ProyectosDTO> proyectosDTOList) throws IntranetException, MessagingException, InvocationTargetException, IllegalAccessException;

    List<EmEmpleados> getEmpleadosCanBeValidators();

    List<Integer> getProjectsIdsByIdRT(Integer idCiaRT) throws IntranetException;

    List<Integer> getAllEmployeesIdsByProjectsIds(List<Integer> projectsIds) throws IntranetException;

    List<EmEmpleados> getAllEmployeesByProjectsIds(List<Integer> projectsIds) throws IntranetException;

    List<EmEmpleados> getRTsByIdProjects(List<Integer> projectsIds) throws IntranetException;

    List<EmEmpleados> getRCsByIdProjects(List<Integer> projectsIds) throws IntranetException;

    EmEmpleados getAdminUser();

    List<PrProyectos> getHijos(Integer idProyecto);

    List<SelectorProyectosDTO> getAllProjectsByIdRT(Integer idCiaRT) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdRC(Integer idCiaRC) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdsUE(List<Integer> idsUE) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdValidador(Integer idCiaValidador) throws IntranetException;

    List<SelectorProyectosDTO> getAllProjectsByIdManager(Integer idCiaManager) throws IntranetException;

    Page<PrProyectos> findAllBySpecification(String search, Pageable page);


//
//    /**
//     * //Lista los estados siguientes al estado actual del proyecto
//     * @param estadoActualProyecto - entero que contiene el id del estado
//     * @return List<Integer>
//     */
//    List<Integer> getSiguienteEstadoByEstadoActual(Integer estadoActualProyecto,String usserLoggedIn) throws IntranetException;
//
//    /** Comprueba si el proyecto tiene analistas o han imputado analistas al proyecto
//     * @param idProyecto id del proyecto
//     * @param idsAnalistas lista de ids de los puestos de analistas
//     * @return boolean que indica si contiene los puestos o no
//     * */
//    boolean projectWithAnalysts(Integer idProyecto, List<Integer> idsAnalistas,String usserLoggedIn) throws IntranetException;
//
//    /** Crea el bean con los datos de guardado de proyecto extrayendolos de la request que llega del front*/
//    PanelProyectoDTO createDTO (HttpServletRequest request,String userLoggedIn);
//
//    /** Este metodo crea el correo que se le envia a sistemas para solicitar la creacion de carpetas (Gestor Documental) */
//    List <Mail> CrearCorreoGestorDocumental(PanelProyectoDTO proyectoDTO,String usserLoggedIn ) throws IntranetException;
//
//    /** Metodo utilizado para guardar/editar un proyecto */
//    String saveAllProyecto(HttpServletRequest request,String usserLoggedIn) throws Exception;
//
//
//    /** Este metodo se utiliza para devolver al front informacion de los proyectos Padre-Hijo (Como puede ser fechas o IDs) */
//    JSONObject getProjectFamilyInfo(PrProyectos proyecto,String usserLoggedIn) throws IntranetException;
//
//    /**
//     *  Devuelve el proyecto por id
//     * @param idProyecto id del proyecto
//     * @return devuelve el proyecto
//     */
//    PrProyectos findById(Integer idProyecto,String usserLoggedIn) throws IntranetException;
//
//    /**
//     *  Creamos un DTO para devolver todos los datos necesario para la edicion del panel de proyecto
//     * @param idProyecto - id del proyecto que se esta editando
//     * @return Bean con los datos del contenedor de proyecto para ese proyecto
//     * */
//    PanelProyectoDTO createDTOEditPanelProyeto (Integer idProyecto, String usserLoggedIn) throws IntranetException;


}
