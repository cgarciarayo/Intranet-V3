package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.security.SecurityUtils;

import java.util.List;

public interface ValidacionVacacionesService {

    //Metodo que devuelve las todas solicitudes de vacaciones del manager seleccionado por su idCia
    List<EmPeticionesVacaciones> getHollidaysToValidate(Integer idCiaManager);

    //Metodo que devuelve las todas solicitudes de vacaciones del manager seleccionado por su idCia
    void setHollidaysToAcept(Integer idEstadoVacaciones, String descripcion, Integer idCiaUsuarioModi, Integer idPeticionesVacaciones);
}
