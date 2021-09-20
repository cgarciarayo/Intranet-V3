package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesMesesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface FichajeOnlineService {

    AcFichajes setNewFichajeOnline (EmEmpleados empleado, String connectionType) throws IntranetException;

    AcFichajes getLastConnexion (EmEmpleados empleado, Integer idProcedencia);

    Date getLastConnectionDateByType(EmEmpleados empleado, Integer idProcedencia, Integer idCheckOutType) throws IntranetException;

    Date getDatabaseCurrentTimestamp();

    List<Date> getTimesPause (Integer id);

    /*CONSULTAS*/

    Map<Integer, List<AcFichajes>> getAllFichajesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException;

    ModelAndView getConsultaExcel(Map<Integer, List<AcFichajes>> fichajesPorEmpleado, Date fechaInicio, Date fechaFin, HttpServletResponse response);

    Map<Integer, List<AcFichajesHorasTotales>> getAllHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException;

    List <AcFichajesHorasTotalesDTO> getTodasHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, Boolean desglose, String userLogin) throws IntranetException;

    ModelAndView getHorasTotalesExcel(Map<Integer, List<AcFichajesHorasTotales>> fichajesPorEmpleado, HttpServletResponse response);

    List<AcFichajesErroneos> getAllFichajesErroneosByFechas(Date fechaInicio, Date fechaFin, String userLogin) throws IntranetException;


}
