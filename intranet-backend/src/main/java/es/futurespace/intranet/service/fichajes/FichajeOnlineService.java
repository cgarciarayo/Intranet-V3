package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;

import java.util.Date;
import java.util.List;

public interface FichajeOnlineService {

    AcFichajes createFichaje (AcFichajes acFichajes) throws Exception;

    AcFichajes getLastConnexion (Integer id, Integer procedencia);

    Date getTimeConnexion (Integer id);

    Date getTimePause (Integer id);

    List<Date> getTimesPause (Integer id);

}
