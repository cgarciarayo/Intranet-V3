package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase que implementa interfaz RolesService para la gestion de operaciones relativas a Roles de Empleados
 */
@Service
public class RolesServiceImpl implements RolesService{

    private static final Logger log = FsLogManager.getLogger(RolesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private static final String TRACE_LOG_IDROL = "[{}] idRol {}";
    private static final String TRACE_LOG_IDCIA = "[{}] idCia {}";
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

    @Autowired
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private RolesRepository rolesRepository;

    /**
     * Metodo para recoger todos los empleados que no tengan un determinado rol, y para el caso de rol de usuario, que
     * tengan roles adicionales al de usuario
     * @param idRol id del rol para el que se desean buscar los usuarios que no lo tengan
     * @param userLoggedIn usuario logado
     * @return ArrayList de empleados que no poseen el rol pasado por parametro
     */
    @Override
    public List<EmEmpleados> getAllEmpleadosWithoutIdRol(Integer idRol, String userLoggedIn) {
        try{
            log.debug(TRACE_LOG_IDROL, userLoggedIn, idRol);
            if(idRol == 8){
                return empleadosRepository.findEmpleadosWithMoreThanUserRole();
            }else{
                return empleadosRepository.findEmpleadosWithoutConsultedIdRol(idRol);
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que añade el rol deseado a los empleados cuyo id cia se pasa por parametro
     * @param idRol rol a añadir a los empleados
     * @param idCiasEmpleado listado de id Cias de los empleados a los que se desea añadir el rol
     * @param userLoggedIn usuario logado
     * @return Arraylist de roles de empleados resultante de la insercion
     */
    @Override
    public List<EmRolesEmpleado> addRoleToEmpleados(Integer idRol, List<Integer> idCiasEmpleado, String userLoggedIn) {
        try{
            log.debug(TRACE_LOG_IDROL, userLoggedIn, idRol);
            log.debug(TRACE_LOG_IDCIA, userLoggedIn, idCiasEmpleado);
            List<EmRolesEmpleado> rolesEmpleadosReturn = new ArrayList<>();
            for(Integer idCiaEmpleado: idCiasEmpleado){

                EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
                rolEmpleado.setIdRol(idRol);
                rolEmpleado.setIdCiaEmpleado(idCiaEmpleado);
                rolEmpleado.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                rolesEmpleadosReturn.add(rolesRepository.save(rolEmpleado));
            }

            return rolesEmpleadosReturn;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Metodo para añadir varios roles a un empleado
     * @param idCiaEmpleado id Cia del empleado al que se le desean añadir roles
     * @param idRoles listado de id de Roles que se quieren asignar al empleado
     * @param userLoggedIn usuario logado
     * @return Arraylist de roles de empleados resultante de la insercion
     */
    @Override
    public List<EmRolesEmpleado> addRolesToAnEmpleado(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) {
        try{
            log.debug(TRACE_LOG_IDROL, userLoggedIn, idRoles);
            log.debug(TRACE_LOG_IDCIA, userLoggedIn, idCiaEmpleado);
            List<EmRolesEmpleado> rolesEmpleadosReturn = new ArrayList<>();

            for(Integer idRol: idRoles){
                EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
                rolEmpleado.setIdRol(idRol);
                rolEmpleado.setIdCiaEmpleado(idCiaEmpleado);
                rolEmpleado.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                rolesEmpleadosReturn.add(rolesRepository.save(rolEmpleado));
            }

            return rolesEmpleadosReturn;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Metodo para eliminar varios roles a un empleado
     * @param idCiaEmpleado id Cia del empleado del que se desean eliminar roles
     * @param idRoles listado de id de Roles que se quieren eliminar del empleado
     * @param userLoggedIn usuario logado
     */
    @Override
    public void deleteRolesFromAnEmpleado(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) {
        try {
            log.debug(TRACE_LOG_IDROL, userLoggedIn, idRoles);
            log.debug(TRACE_LOG_IDCIA, userLoggedIn, idCiaEmpleado);
            for(Integer idRol: idRoles){
                rolesRepository.deleteEmRolesEmpleadoByIdRolAndIdCiaEmpleado(idRol, idCiaEmpleado);
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

}
