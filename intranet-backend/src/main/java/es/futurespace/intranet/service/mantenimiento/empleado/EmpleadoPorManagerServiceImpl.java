package es.futurespace.intranet.service.mantenimiento.empleado;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosPorManagerRepository;

import java.util.ArrayList;
import java.util.List;

public class EmpleadoPorManagerServiceImpl implements EmpleadoPorManagerService{

    private EmpleadosRepository empleadosRepository;

    private EmpleadosPorManagerRepository empleadoPorManagerRepository;

    @Override
    public List<EmEmpleados> getAllManager() throws IntranetException {
//        List<Integer> idCias = empleadoPorManagerRepository.findIdEmpleadosManager();
//        System.out.println(idCias);
//        return empleadoRepository.findEmpleadosRoles();
        return new ArrayList<EmEmpleados>();
    }
}
