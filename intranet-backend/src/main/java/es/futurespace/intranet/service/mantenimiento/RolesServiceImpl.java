package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.enums.RolesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static es.futurespace.intranet.exception.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.constants.Constants.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

/**
 * Clase que implementa interfaz RolesService para la gestion de operaciones relativas a Roles de Empleados
 */
@Service
public class RolesServiceImpl implements RolesService {

    private static final Logger log = FsLogManager.getLogger(RolesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private static final int FILTER_OPTION_RESP_TECNICO = 1;
    private static final int FILTER_OPTION_RESP_COMERCIAL = 2;
    private static final int FILTER_OPTION_EU = 3;
    private static final int FILTER_OPTION_ALL = 4;

    private final EmpleadosRepository empleadosRepository;

    private final RolesEmpleadoRepository rolesEmpleadoRepository;

    private final ProyectoRepository proyectoRepository;

    @Autowired
    public RolesServiceImpl(RolesEmpleadoRepository rolesEmpleadoRepository, EmpleadosRepository empleadosRepository, ProyectoRepository proyectoRepository) {
        this.empleadosRepository = empleadosRepository;
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;
        this.proyectoRepository = proyectoRepository;
    }

    /**
     * Metodo para recoger todos los empleados que no tengan un determinado rol, y para el caso de rol de usuario, que
     * tengan roles adicionales al de usuario
     *
     * @param idRol        id del rol para el que se desean buscar los usuarios que no lo tengan
     * @param userLoggedIn usuario logado
     * @return ArrayList de empleados que no poseen el rol pasado por parametro
     * @throws IntranetException excepcion por validacion del campo idRol
     */
    @Override
    public List<EmpleadosDTO> getAllEmpleadosWithoutIdRol(Integer idRol, String userLoggedIn) throws IntranetException {
        try {
            log.debug(TRACE_LOG_IDROL, userLoggedIn, idRol);

            validateIdRol(idRol, userLoggedIn);
            List<EmEmpleados> emList;
            if (idRol == 8) {
                emList = empleadosRepository.findEmpleadosWithMoreThanUserRole();
            } else {
                emList = empleadosRepository.findEmpleadosWithoutConsultedIdRol(idRol);
            }
            return emList.stream().map(e -> new EmpleadosDTO(e.getIdCiaEmpleado(), e.getNombre(), e.getPrimerApellido(), e.getSegundoApellido(), e.getEmail(), e.getRoles(), e.getOficina(), e.getPuesto())).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para recoger todos los empleados que tengan un determinado rol
     *
     * @param idRol        id del rol para el que se desean buscar los usuarios
     * @param userLoggedIn usuario logueado
     * @return ArrayList de empleados que poseen el rol pasado por parametro
     * @throws IntranetException excepcion por validacion del campo idRol
     */
    @Override
    public List<EmpleadosDTO> getAllEmpleadosWithIdRol(Integer idRol, String userLoggedIn) throws IntranetException {
        try {
            log.debug(TRACE_LOG_IDROL, userLoggedIn, idRol);

            validateIdRol(idRol, userLoggedIn);
            List<EmEmpleados> emList = empleadosRepository.findEmpleadosWithIdRol(idRol);

            return emList.stream().map(e -> new EmpleadosDTO(e.getIdCiaEmpleado(), e.getNombre(), e.getPrimerApellido(), e.getSegundoApellido(), e.getEmail(), e.getRoles(), e.getOficina(), e.getPuesto())).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que añade el rol deseado a los empleados cuyo id cia se pasa por parametro
     *
     * @param idRol          rol a añadir a los empleados
     * @param idCiasEmpleado listado de id Cias de los empleados a los que se desea añadir el rol
     * @param userLoggedIn   usuario logado
     * @return Arraylist de roles de empleados resultante de la insercion
     */
    @Override
    public List<EmRolesEmpleado> addRoleToEmpleados(Integer idRol, List<Integer> idCiasEmpleado, String userLoggedIn) throws IntranetException {

        this.checkAdminPermissions();

        try {

            log.debug(TRACE_LOG_IDROL, userLoggedIn, idRol);
            log.debug(TRACE_LOG_IDCIA, userLoggedIn, idCiasEmpleado);
            List<EmRolesEmpleado> rolesEmpleadosReturn = new ArrayList<>();

            validateIdRol(idRol, userLoggedIn);
            validateidCiasEmpleadoList(idCiasEmpleado, userLoggedIn);
            validateRoleAlreadyExistsInIdCiasEmpleadoList(idRol, idCiasEmpleado, userLoggedIn);
            for (Integer idCiaEmpleado : idCiasEmpleado) {

                EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
                rolEmpleado.setIdRol(idRol);
                rolEmpleado.setIdCiaEmpleado(idCiaEmpleado);
                rolEmpleado.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                rolesEmpleadosReturn.add(rolesEmpleadoRepository.save(rolEmpleado));
            }

            return rolesEmpleadosReturn;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Metodo para añadir varios roles a un empleado
     *
     * @param idCiaEmpleado id Cia del empleado al que se le desean añadir roles
     * @param idRoles       listado de id de Roles que se quieren asignar al empleado
     * @param userLoggedIn  usuario logado
     * @return Arraylist de roles de empleados resultante de la insercion
     */
    @Override
    public List<EmRolesEmpleado> addRolesToAnEmpleado(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) throws IntranetException {

        this.checkAdminPermissions();

        try {
            log.debug(TRACE_LOG_IDROL, userLoggedIn, idRoles);
            log.debug(TRACE_LOG_IDCIA, userLoggedIn, idCiaEmpleado);
            List<EmRolesEmpleado> rolesEmpleadosReturn = new ArrayList<>();

            validateIdCiaEmpleado(idCiaEmpleado, userLoggedIn);
            validateIdRolesList(idRoles, userLoggedIn);
            validateRoleAlreadyExistsInRoleList(idCiaEmpleado, idRoles, userLoggedIn);
            for (Integer idRol : idRoles) {
                EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
                rolEmpleado.setIdRol(idRol);
                rolEmpleado.setIdCiaEmpleado(idCiaEmpleado);
                rolEmpleado.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                rolesEmpleadosReturn.add(rolesEmpleadoRepository.save(rolEmpleado));
            }

            return rolesEmpleadosReturn;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Metodo para eliminar varios roles a un empleado
     *
     * @param idCiaEmpleado id Cia del empleado del que se desean eliminar roles
     * @param idRoles       listado de id de Roles que se quieren eliminar del empleado
     * @param userLoggedIn  usuario logado
     */
    @Override
    public void deleteRolesFromAnEmpleado(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) throws IntranetException {

        try {
            this.checkAdminPermissions();
            log.debug(TRACE_LOG_IDROL, userLoggedIn, idRoles);
            log.debug(TRACE_LOG_IDCIA, userLoggedIn, idCiaEmpleado);

            validateIdCiaEmpleado(idCiaEmpleado, userLoggedIn);
            validateIdRolesList(idRoles, userLoggedIn);
            validateRoleIsNotFoundInRoleList(idCiaEmpleado, idRoles, userLoggedIn);

            for (Integer idRol : idRoles) {
                List<EmRolesEmpleado> rolesEmpleados = rolesEmpleadoRepository.findByIdRolAndIdCiaEmpleado(idRol, idCiaEmpleado);
                EmRolesEmpleado rolEmpleado = rolesEmpleados.get(0);
                rolesEmpleadoRepository.save(rolEmpleado);
                rolesEmpleadoRepository.deleteEmRolesEmpleadoByIdRolAndIdCiaEmpleado(idRol, idCiaEmpleado);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que retorna un objeto EmpleadosDTO con el idCia del empleado y los roles
     *
     * @param idCiaEmpleado
     * @return
     * @throws IntranetException
     */
    @Override
    public EmpleadosDTO getEmpleadoWithRoles(Integer idCiaEmpleado) throws IntranetException {

        //Lista de roles que tiene el empleado
        List<Integer> rolesUser = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(idCiaEmpleado);
        //Proyectos Activos de los que el empleado es RT y RC
        Optional<List<PrProyectos>> optionalProyectosRT = proyectoRepository.getProjectsByRT(idCiaEmpleado);
        Optional<List<PrProyectos>> optionalProyectosRC = proyectoRepository.getProjectsByRC(idCiaEmpleado);
        //Lista de roles que acompaña al idCia del empleado
        List<Integer> idRoles = new ArrayList<>();


        rolesUser.forEach(rol -> {
            if (rol.equals(ROLE_JEFE_PROYECTO.getIdRol())) {//Verifico si el empleado tiene ese rol
                if (optionalProyectosRT.isPresent()) {//Verifico si es RT de algun proyecto
                    idRoles.add(rol); //Lo añado a la lista
                }
            } else if (rol.equals(ROLE_RESP_COMERCIAL.getIdRol())) {
                if (optionalProyectosRC.isPresent()) {
                    idRoles.add(rol);
                }
            }
        });

        EmpleadosDTO empleadoAsignaciones = new EmpleadosDTO(idCiaEmpleado, idRoles); //Objeto que se devuelve

        return empleadoAsignaciones;
    }

    /**
     * Metodo que recupera las diferentes opciones de filtrado de proyectos segun el rol del empleado
     *
     * @param idCiaEmpleado id del empleado del que se quieren ver las opciones de filtrado de proyectos
     * @return listado de opciones de filtrado
     */
    @Override
    public List<Integer> getFilterOptionsByIdCia(Integer idCiaEmpleado) {
        List<Integer> roles = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(idCiaEmpleado);
        List<Integer> filterOptions = new ArrayList<>();

        if (roles.contains(RolesEnum.ROLE_ADMIN.getIdRol()) || roles.contains(RolesEnum.ROLE_DIRECTOR.getIdRol())) {
            filterOptions.add(FILTER_OPTION_RESP_TECNICO);
            filterOptions.add(FILTER_OPTION_RESP_COMERCIAL);
            filterOptions.add(FILTER_OPTION_EU);
            filterOptions.add(FILTER_OPTION_ALL);
        } else if (roles.contains(RolesEnum.ROLE_JEFE_PROYECTO.getIdRol()) || roles.contains(RolesEnum.ROLE_RESP_COMERCIAL.getIdRol())) {
            filterOptions.add(FILTER_OPTION_RESP_TECNICO);
            filterOptions.add(FILTER_OPTION_RESP_COMERCIAL);
        }
        return filterOptions;
    }


    /**
     * Metodo para validar que el id de un rol no sea nulo o menor que cero
     *
     * @param idRol        id del rol
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateIdRol(Integer idRol, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando idRol [{}]", userLoggedIn, idRol);
        if (idRol == null || idRol < 0) {
            log.error("[{}] El campo idRol no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ROLE_ID);
        }
    }

    /**
     * Metodo para validar que el id de un empleado no sea nulo o menor que cero
     *
     * @param idCiaEmpleado idCia del empleado
     * @param userLoggedIn  usuario persistido en sesion (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateIdCiaEmpleado(Integer idCiaEmpleado, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando idCiaEmpleado [{}]", userLoggedIn, idCiaEmpleado);
        if (idCiaEmpleado == null || idCiaEmpleado < 0) {
            log.error("[{}] El campo idCiaEmpleado no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_EMPLOYEE_CODE);
        }
    }

    /**
     * Metodo para validar que el listado de id Roles no es nulo y no contiene valores nulos en sus id
     *
     * @param idRoles      listado de id Rol
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateIdRolesList(List<Integer> idRoles, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando idRoles [{}]", userLoggedIn, idRoles);
        if (idRoles == null) {
            log.error("[{}] El campo idRoles no puede ser nulo. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ROLE_ID_LIST);
        }

        for (Integer idRol : idRoles) {
            validateIdRol(idRol, userLoggedIn);
        }
    }


    /**
     * Metodo para validar que el listado de idCias de empleados no es nulo y no contiene valores nulos en sus id
     *
     * @param idCiasEmpleado listado de idCias de empleados
     * @param userLoggedIn   usuario persistido en sesion (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateidCiasEmpleadoList(List<Integer> idCiasEmpleado, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando idCiasEmpleado [{}]", userLoggedIn, idCiasEmpleado);
        if (idCiasEmpleado == null) {
            log.error("[{}] El campo idCiasEmpleado no puede ser nulo. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_EMPLOYEE_CODE_LIST);
        }

        for (Integer idCia : idCiasEmpleado) {
            validateIdCiaEmpleado(idCia, userLoggedIn);
        }
    }

    /**
     * Metodo para validar si una relacion idRol - idCiaEmpleado ya existe
     *
     * @param idRol         id del rol a validar
     * @param idCiaEmpleado idCia del empleado del que se quiere validar la existencia del rol
     * @param userLoggedIn  usuario persistido en sesion (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateRoleAlreadyExists(Integer idRol, Integer idCiaEmpleado, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando idCiaEmpleado [{}]", userLoggedIn, idCiaEmpleado);

        List<EmRolesEmpleado> rolesEmpleados = rolesEmpleadoRepository.findByIdRolAndIdCiaEmpleado(idRol, idCiaEmpleado);

        if (null != rolesEmpleados && !rolesEmpleados.isEmpty()) {
            log.error("[{}] El campo idCiasEmpleado no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EM_ROLES_EMPLEADO_ALREADY_EXISTS);
        }
    }

    /**
     * Metodo para validar la existencia previa de los roles para un empleado dado
     *
     * @param idCiaEmpleado idCia del empleado
     * @param idRoles       listado de idRoles de los que se quiere validar su existencia
     * @param userLoggedIn  usuario persistido en sesion (usuario logeado)
     * @throws IntranetException si la relacion ya existe
     */
    private void validateRoleAlreadyExistsInRoleList(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando idRoles [{}]", userLoggedIn, idCiaEmpleado);
        for (Integer idRol : idRoles) {
            validateRoleAlreadyExists(idRol, idCiaEmpleado, userLoggedIn);
        }
    }

    /**
     * Metodo para validar que el la existencia previa del rol para un listado de empleados
     *
     * @param idRol          id del rol a validar su existencia
     * @param idCiasEmpleado listado de idCias de empleados
     * @param userLoggedIn   usuario persistido en sesion (usuario logeado)
     * @throws IntranetException si la relacion ya existe
     */
    private void validateRoleAlreadyExistsInIdCiasEmpleadoList(Integer idRol, List<Integer> idCiasEmpleado, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando idCiasEmpleado [{}]", userLoggedIn, idRol);
        for (Integer idCiaEmpleado : idCiasEmpleado) {
            validateRoleAlreadyExists(idRol, idCiaEmpleado, userLoggedIn);
        }
    }

    /**
     * Metodo para validar que un rol no exista para un empleado dado
     *
     * @param idRol         id del rol que se quiere comprobar que exista
     * @param idCiaEmpleado idCia del empleado
     * @param userLoggedIn  usuario persistido en sesion (usuario logeado)
     * @throws IntranetException si el id del rol no existe para ese usuario
     */
    private void validateRoleIsFound(Integer idRol, Integer idCiaEmpleado, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando idRol [{}]", userLoggedIn, idRol);

        List<EmRolesEmpleado> rolesEmpleados = rolesEmpleadoRepository.findByIdRolAndIdCiaEmpleado(idRol, idCiaEmpleado);

        if (null == rolesEmpleados || rolesEmpleados.size() != 1) {
            log.error("[{}] El campo idCiasEmpleado no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EM_ROLES_EMPLEADO_NOT_FOUND);
        }
    }

    /**
     * Metodo para comprobar que un empleado tiene los roles asignados y generar un error si alguno de ellos no existe
     *
     * @param idCiaEmpleado idCia del empleado
     * @param idRoles       listado de id de roles de los que se quiere comprobar su existencia
     * @param userLoggedIn  usuario persistido en seseion (usuario logeado)
     * @throws IntranetException si alguno de los ids no existen para el empleado
     */
    private void validateRoleIsNotFoundInRoleList(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando existencia de idRoles en tablas [{}]", userLoggedIn, idRoles);
        for (Integer idRol : idRoles) {
            validateRoleIsFound(idRol, idCiaEmpleado, userLoggedIn);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkAdminPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

}
