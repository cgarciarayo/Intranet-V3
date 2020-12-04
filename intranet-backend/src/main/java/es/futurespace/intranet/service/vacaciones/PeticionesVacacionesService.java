package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;

import java.util.List;

/**
 * Interfaz del servicio de PeticionesVacaciones
 */
public interface PeticionesVacacionesService {

    /**
     * Metodo que devuelve todas las peticiones de vacaciones del año en curso
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return peticionesVacacionesList lista de las peticiones de vacaciones
     */
    List<EmPeticionesVacaciones> getAllPeticionesVacacionesAñoEnCurso(String userLoggedIn);
}
