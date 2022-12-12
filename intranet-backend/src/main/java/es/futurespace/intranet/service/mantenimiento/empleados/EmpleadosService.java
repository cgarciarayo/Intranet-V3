package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.List;

public interface EmpleadosService {

    List<EmEmpleados> getAllEmployees(boolean active, String originView);


    List<EmEmpleados> getAllActiveEmployeesOnDateRange(Date fechaInicio, Date fechaFin, Integer userUidCia,
                                                       String userLoggedIn);

    EmEmpleados findEmpleadoByIdCia(Integer idCiaEmpleado);

    List<EmEmpleados> findEmpleadosByIdsCia(List<Integer> empleadosIds);

    List<EmEmpleados> findEmpleadoByIdPuesto(Integer idPuesto);

    List<EmEmpleados> findEmpleadoByIdPuestoTamSdm();

    EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException;

    EmEmpleados updateIdCiaManagerEmployee(Integer idCiaEmpleado, Integer idCiaManager, Integer userUidCia, String userLoggedIn) throws IntranetException;

    EmEmpleados updateEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException;

    List<EmpleadosDTO> getAllManager(boolean managersActive) throws IntranetException;

    List<Integer> getCountEmployeesAssigned2Managers(List<Integer> empleados) throws IntranetException;

    List<List<EmEmpleados>> getAllEmpleadoPorManager(List<Integer> manager) throws IntranetException;

    List<EmEmpleados> getAllEmpleadoPorRt(List<Integer> idCiaRts) throws IntranetException;

    List<EmEmpleados> getEmployeeByIdCiaManager(Integer idCiaManager);

    List<EmpleadoManagerSelectorDTO> getAllActiveEmpleadosCanBeAssigned2ThisManager(Integer idCiaManager) throws IntranetException;

    List<EmEmpleados> getEmployeesByManagers(List<Integer> idManagersList);

    List<EmEmpleados> getEmployeesByRTList(List<Integer> idRTList);

    List<EmEmpleados> getAllActiveEmployeesOnDateRangeByManager(Date fechaInicio, Date fechaFin,
                                                                List<Integer> idsCiaManagers);

    ModelAndView getEmpleadosIdDeManagerExcelView(List<Integer> idsEmpleadosManager, HttpServletResponse response) throws IntranetException;

    List<Integer> getEmpleadosByManager(Integer idCiaManager) throws IntranetException;

    List<EmEmpleados> findEmpleadosWithIdRol(Integer idRol);

    List<EmEmpleados> getAllActiveEmployeesOnDateRangeByIdCIa(List<Integer> idsCiaEmpleados, Date fechaInicio, Date fechaFin);

    List<Integer> findIdsCiaEmpleadoManagerByIdCiaManager(List<Integer> idsCiaManagers);

    Integer getIdEmpleadoByTarjeta(String tarjeta);

    EmEmpleados getManagerUser();


    List<EmpleadosDTO> findEmpleadosByIdCiaValidador(Integer idCiaValidaor) throws IntranetException;

    List<EmpleadosDTO> findEmpleadosByIdCiaRC(Integer idCiaRC) throws IntranetException;

    ////////////////////////////////////////////// Vacaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    EmEmpleados updateVacationDaysEmployee(Integer idCiaEmpleado, int consumedPastDays, int consumedPresentDays, int consumedOverexertionDays, Integer idCiaUsuarioModi) throws IntranetException;

    List<EmEmpleados> getRts() throws IntranetException;

    List<EmEmpleados> getRcs() throws IntranetException;

    Page<EmpleadoManagerSelectorDTO> getEmpleados(Boolean activos, String originView, Pageable page, String userTextFilter, Integer idCiaEmpleado) throws IntranetException;
}


