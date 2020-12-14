package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;

import java.util.List;

public interface PeticionesVacacionesService {

    //Metodo que devuelve todas las peticiones de vacaciones del año en curso
    List<EmPeticionesVacaciones> getAllRequestHollidayCurrentYear(String userLoggedIn);
}
