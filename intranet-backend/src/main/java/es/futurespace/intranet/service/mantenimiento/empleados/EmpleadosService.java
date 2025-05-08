package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

public interface EmpleadosService {
    List<EmEmpleados> getAllEmployees(boolean active, String originView) throws IntranetException;
    EmEmpleados findEmpleadoByIdCia(Integer idCiaEmpleado) throws IntranetException;
    EmEmpleados obtenerEmpleadoAutenticado() throws IntranetException;
    List<EmEmpleados> findEmpleadosByIdsCia(List<Integer> empleadosIds);
    List<EmEmpleados> findEmpleadoByIdPuesto(Integer idPuesto);
    List<EmEmpleados> findEmpleadoByIdPuestoTamSdm();
    EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException;
    EmEmpleados updateIdCiaManagerEmployee(Integer idCiaEmpleado, Integer idCiaManager, Integer userUidCia, String userLoggedIn) throws IntranetException;
    EmEmpleados updateEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn) throws IntranetException;
    Integer existsByEmail(String email);
//    Integer bajaEmpleado(Integer id, Integer userUidCia, String userLoggedIn) throws IntranetException;
    List<EmpleadosDTO> getAllManager(boolean managersActive) throws IntranetException;
    Page<EmEmpleados> findEmployeesPlMngDir(Pageable pageable, Boolean activos, String userTextFilter);
    List<Integer> getCountEmployeesAssigned2Managers(List<Integer> empleados) throws IntranetException;
    List<List<EmEmpleados>> getAllEmpleadoPorManager(List<Integer> manager) throws IntranetException;
    List<EmEmpleados> getAllEmpleadoPorRt(List<Integer> idCiaRts) throws IntranetException;
    List<EmEmpleados> getEmployeesByRTList(List<Integer> idRTList) throws IntranetException;
    ModelAndView getEmpleadosIdDeManagerExcelView(List<Integer> idsEmpleadosManager, HttpServletResponse response) throws IntranetException;
    List<EmEmpleados> findEmpleadosWithIdRol(Integer idRol);

    ////////////////////////////////////////////// Vacaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    EmEmpleados updateVacationDaysEmployee(Integer idCiaEmpleado, int consumedPastDays, int consumedPresentDays, int consumedOverexertionDays, int consumedFutureDays, Integer idCiaUsuarioModi) throws IntranetException;
    List<EmEmpleados> getRts() throws IntranetException;
    List<EmEmpleados> getRcs() throws IntranetException;
    Page<EmpleadoManagerSelectorDTO> getEmpleados(Boolean activos, String originView, Pageable page, String userTextFilter, Integer idCiaEmpleado) throws IntranetException;
    int[] calculaDiasAPagarAEmpleadoDadoDeBaja(Integer idEmpleado, java.sql.Date fechaBajaCia) throws IntranetException;
    Page<EmEmpleados> getEmpleados(Pageable pageable, Boolean activos, String userTextFilter) throws IntranetException;
    void activarEmpleado(Integer idCiaEmpleado) throws IntranetException;
}