package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.util.Pair;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;

public interface FichajeOnlineService {
    AcFichajes setNewFichajeOnline(Integer idCiaEmpleado, String connectionType) throws IntranetException;
    AcFichajes getLastConnexion(Integer idCiaEmpleado, Integer idProcedencia) throws IntranetException;
    Date getLastConnectionDateByType(Integer idCiaEmpleado, Integer idProcedencia, Integer idCheckOutType) throws IntranetException;
    Long getConnectionTimestamp(Integer idCiaEmpleado) throws IntranetException;
    AcFichajes getLastConnectionByType(Integer idCiaEmpleado, Integer connectionType) throws IntranetException;

    /*CONSULTAS*/
    List<Pair<Pair<Integer, String>, List<AcFichajes>>> getAllFichajesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException;
    ModelAndView getConsultaExcel(List<Pair<Pair<Integer, String>, List<AcFichajes>>> fichajesPorEmpleado, Date fechaInicio, Date fechaFin, HttpServletResponse response) throws IntranetException;
    List<AcFichajesHorasTotalesDTO> getAllHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, Boolean desglose, String userLogin) throws IntranetException;
    ModelAndView getHorasTotalesExcel(List<Integer> idList, Date fechaInicio, Date fechaFin, Boolean desglose, HttpServletResponse response, String userLogged) throws IntranetException;
    ModelAndView getHorasMesCompleto(Date fechaInicio, String ambito, HttpServletResponse response, String userLogged) throws IntranetException;
    List<AcFichajesErroneos> getAllFichajesErroneosByFechas(Date fechaInicio, Date fechaFin, String userLogin) throws IntranetException;

    List<Object[]> getEntradasSalidasSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado)
            throws IntranetException;

    List<Object[]> getHorasTotalesSemana(java.sql.Date fechaInicio,
                                         java.sql.Date fechaFin,
                                         Integer idCiaEmpleado) throws IntranetException;

    /**
     * Guarda/actualiza los fichajes de una semana para el empleado logado
     * desde la pantalla Mis Fichajes.
     */
    void guardarFichajesSemanaMisFichajes(Integer idCiaEmpleado,
                                          List<AcFichajesDTO> diasSemana) throws IntranetException;

    List<Object[]> getDescansosManualesSemana(java.sql.Date fechaInicio,
                                              java.sql.Date fechaFin,
                                              Integer idCiaEmpleado) throws IntranetException;
}
