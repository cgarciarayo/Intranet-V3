package es.futurespace.intranet.service.mantenimiento.alarma;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface AlarmaService {

    AlAlarmas createAlarma(String userLoggedIn, AlAlarmas alarma) throws IntranetException;

    List<AlAlarmas> getAllAlarmas(String userLoggedIn, boolean soloActivos);

    List<AlAlarmas> getAllAlarmasEncendidas(String userLoggedIn);

    List<AlAlarmas> getAllEventosUpdatedProject(String userLoggedIn, boolean soloActivos);

    List<AlAlarmas> getAllEventosModifiedIA(String userLoggedIn, boolean soloActivos);

    AlAlarmas updateAlarma(String userLoggedIn, AlAlarmas alarma) throws IntranetException;

    AlAlarmas getAlarma(String userLoggedIn, Integer idAlarma) throws IntranetException;

    AlAlarmas deleteAlarma(String userLoggedIn, Integer idAlarma) throws IntranetException;
}
