package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Clase que implementa interfaz RolesService para la gestion de operaciones relativas a Roles
 */
@Service
public class RolesServiceImpl implements RolesService{

    private static final Logger log = FsLogManager.getLogger(RolesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private RolesRepository rolesRepository;

    @Override
    public List<Empleado> getAllRolesEmpleados(String userLoggedIn) {
        List<Integer> idCias = rolesRepository.findIdEmpleadosNotUser();
        System.out.println(idCias);
        return empleadoRepository.findEmpleadosNotOnlyUser();
    }

    @Override
    public List<Empleado> getAllRolesEmpleadosExcept(Integer idRol, String userLoggedIn) {

        if(idRol == 8){
            return empleadoRepository.findEmpleadosNotOnlyUser();
        }else{
            return empleadoRepository.findEmpleadosRolesExcept(idRol);
        }
    }
}
