package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface EmpleadosService {

    ////////////////// REVISADOS \\\\\\\\\\\

    List<EmEmpleados> getAllEmployees (boolean actives, String originView);

    EmEmpleados findEmpleadoByIdCia (Integer idCiaEmpleado);

    List<EmEmpleados> findEmpleadoByIdPuesto (Integer idPuesto);

    EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn ) throws IntranetException;

    EmEmpleados updateEmployee(EmEmpleados empleado,Integer userUidCia, String userLoggedIn) throws IntranetException;

    /////////////////////////////////////////////

    List<EmEmpleados> getAllManager() throws IntranetException;

    List<EmEmpleados> getAllEmpleadosManagerById(List<Integer> idManager) throws IntranetException;

    Map<Integer,List<EmEmpleados>> getAllEmpleadoPorManager(List<Integer> manager) throws IntranetException;

    ModelAndView getEmpleadosIdDeManagerExcelView(List<Integer> idsEmpleadosManager, HttpServletResponse response);

    Integer findNumTotalVacationsAvailableByEmpleado();

    Integer findNumPendingVacationsByEmpleado();
}
