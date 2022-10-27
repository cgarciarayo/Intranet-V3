package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import java.util.AbstractMap;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;

public interface FichajeOnlineService {

    AcFichajes setNewFichajeOnline (EmEmpleados empleado, String connectionType) throws IntranetException;

    AcFichajes getLastConnexion (EmEmpleados empleado, Integer idProcedencia);

    Date getLastConnectionDateByType(EmEmpleados empleado, Integer idProcedencia, Integer idCheckOutType) throws IntranetException;

    Date getDatabaseCurrentTimestamp();

    List<Date> getTimesPause (Integer id);

    /*CONSULTAS*/

    List<AbstractMap.SimpleEntry<AbstractMap.SimpleEntry<Integer,String>, List<AcFichajes>>> getAllFichajesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException;

    ModelAndView getConsultaExcel(List<AbstractMap.SimpleEntry<AbstractMap.SimpleEntry<Integer,String>, List<AcFichajes>>> fichajesPorEmpleado, Date fechaInicio, Date fechaFin, HttpServletResponse response);

    List <AcFichajesHorasTotalesDTO> getAllHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, Boolean desglose, String userLogin) throws IntranetException;

    ModelAndView getHorasTotalesExcel(List<Integer> idList, Date fechaInicio, Date fechaFin, Boolean desglose, HttpServletResponse response, String userLogged);

    List<AcFichajesErroneos> getAllFichajesErroneosByFechas(Date fechaInicio, Date fechaFin, String userLogin) throws IntranetException;


}
