package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.List;
import java.util.Map;

public interface EmpleadosService {

    List<EmEmpleados> getAllEmployees (boolean active, String originView);

    List<EmEmpleados> getAllActiveEmployeesOnDateRange(Date fechaInicio, Date fechaFin, Integer userUidCia,
                                                       String userLoggedIn);

    EmEmpleados findEmpleadoByIdCia (Integer idCiaEmpleado);

    List<EmEmpleados> findEmpleadoByIdPuesto (Integer idPuesto);

    EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn ) throws IntranetException;

    EmEmpleados updateEmployee(EmEmpleados empleado,Integer userUidCia, String userLoggedIn) throws IntranetException;

    List<EmEmpleados> getAllManager(Boolean managersActive) throws IntranetException;

    List<Boolean> getIfEmployeesHaveManagerRole(List<Integer> idCiaManagers);

    List<Integer> getCountEmployeesAssigned2Managers(List<Integer> empleados);

    List<List<EmEmpleados>> getAllEmpleadoPorManager(List<Integer> manager) throws IntranetException;

    List<EmEmpleados> getAllActiveEmployeesNotAssigned2ThisManager(Integer idCiaManager);

    List<EmEmpleados> getAllActiveEmployeesOnDateRangeByManager (Date fechaInicio, Date fechaFin,
                                                                 List<Integer> idsCiaManagers);

    ModelAndView getEmpleadosIdDeManagerExcelView(List<Integer> idsEmpleadosManager, HttpServletResponse response);

    List<Integer> getEmpleadosByManager(Integer idCiaManager) throws IntranetException;

    List<EmEmpleados> findEmpleadosWithIdRol (Integer idRol);

    List<EmEmpleados> getAllActiveEmployeesOnDateRangeByIdCIa(List<Integer> idsCiaEmpleados, Date fechaInicio, Date fechaFin);

    List<Integer> findIdsCiaEmpleadoManagerByIdCiaManager(List<Integer> idsCiaManagers);

    Integer getIdEmpleadoByTarjeta(String tarjeta);

    ////////////////////////////////////////////// Vacaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    EmEmpleados updateVacationDaysEmployee(Integer idCiaEmpleado, int consumedPastDays, int consumedPresentDays, Integer idCiaUsuarioModi) throws IntranetException;


}
