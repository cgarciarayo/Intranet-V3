package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase que implementa interfaz RolesService para la gestion de operaciones relativas a Roles
 */
@Service
public class RolesServiceImpl implements RolesService{

    private static final Logger log = FsLogManager.getLogger(RolesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private EmpleadoRepository empleadosRepository;

    @Autowired
    private RolesRepository rolesRepository;

    @Override
    public List<EmEmpleados> getAllRolesEmpleados(String userLoggedIn) {
        List<Integer> idCias = rolesRepository.findIdEmpleadosNotUser();
        System.out.println(idCias);
        return empleadosRepository.findEmpleadosNotOnlyUser();
    }

    @Override
    public List<EmEmpleados> getAllRolesEmpleadosExcept(Integer idRol, String userLoggedIn) {

        if(idRol == 8){
            return empleadosRepository.findEmpleadosNotOnlyUser();
        }else{
            return empleadosRepository.findEmpleadosWithoutConsultedIdRol(idRol);
        }
    }

    @Override
    public List<EmRolesEmpleado> addRoleToEmpleados(Integer idRol, List<Integer> idCiasEmpleado, String userLoggedIn) {

        List<EmRolesEmpleado> rolesEmpleadosReturn = new ArrayList<>();
        for(Integer idCiaEmpleado: idCiasEmpleado){

            EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
            rolEmpleado.setIdRol(idRol);
            rolEmpleado.setIdCiaEmpleado(idCiaEmpleado);
            rolEmpleado.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            rolesEmpleadosReturn.add(rolesRepository.save(rolEmpleado));
        }

        return rolesEmpleadosReturn;
    }

    @Override
    public List<EmRolesEmpleado> addRolesToAnEmpleados(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) {

        List<EmRolesEmpleado> rolesEmpleadosReturn = new ArrayList<>();
        for(Integer idRol: idRoles){

            EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
            rolEmpleado.setIdRol(idRol);
            rolEmpleado.setIdCiaEmpleado(idCiaEmpleado);
            rolEmpleado.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            rolesEmpleadosReturn.add(rolesRepository.save(rolEmpleado));
        }

        return rolesEmpleadosReturn;
    }

    @Override
    public void deleteRolesFromAnEmpleado(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) {

        for(Integer idRol: idRoles){

            EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();

//            rolEmpleado.setIdCiaEmpleado(idCiaEmpleado);
//            rolEmpleado.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            rolesRepository.deleteEmRolesEmpleadoByIdRolAndIdCiaEmpleado(idRol, idCiaEmpleado);

        }

    }
}
