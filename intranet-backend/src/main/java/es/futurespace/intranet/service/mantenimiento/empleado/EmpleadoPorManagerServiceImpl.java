package es.futurespace.intranet.service.mantenimiento.empleado;

import es.futurespace.intranet.cache.onstartup.ValoresOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosPorManagerRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesRepository;
import es.futurespace.intranet.security.SecurityUtils;

import java.util.ArrayList;
import java.util.List;

public class EmpleadoPorManagerServiceImpl implements EmpleadoPorManagerService{

    private EmpleadoRepository empleadoRepository;

    private EmpleadosPorManagerRepository empleadoPorManagerRepository;

    @Override
    public List<Empleado> getAllManager() throws IntranetException {
//        List<Integer> idCias = empleadoPorManagerRepository.findIdEmpleadosManager();
//        System.out.println(idCias);
//        return empleadoRepository.findEmpleadosRoles();
        return new ArrayList<Empleado>();
    }
}
