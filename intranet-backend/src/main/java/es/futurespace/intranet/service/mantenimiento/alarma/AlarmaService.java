package es.futurespace.intranet.service.mantenimiento.alarma;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface AlarmaService {

    AlAlarmas createAlarma(AlAlarmas alarma) throws IntranetException;

    List<AlAlarmas> getAllAlarmas(boolean soloActivos);

    AlAlarmas updateAlarma(AlAlarmas alarma) throws IntranetException;

    AlAlarmas getAlarma(Integer idAlarma) throws IntranetException;

    AlAlarmas deleteAlarma(Integer idAlarma) throws IntranetException;

    AlAlarmas activarAlarma(AlAlarmas alAlarmas, String userLoggedIn) throws IntranetException;
}
