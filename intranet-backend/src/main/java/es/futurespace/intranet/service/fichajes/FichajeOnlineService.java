package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.exception.IntranetException;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface FichajeOnlineService {

    AcFichajes createFichaje (AcFichajes acFichajes) throws Exception;

    AcFichajes getLastConnexion (Integer id, Integer procedencia);

    Date getTimeConnexion (Integer id);

    Date getTimePause (Integer id);

    List<Date> getTimesPause (Integer id);

    /*CONSULTA FICHAJES*/

    Map<Integer, List<AcFichajes>> getAllFichajesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException;

}
