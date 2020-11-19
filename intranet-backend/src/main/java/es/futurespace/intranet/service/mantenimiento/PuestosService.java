package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.Puestos;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface PuestosService {

     //Obtiene todos los puestos
     List<Puestos> getAllPuestos(String userLoggedIn);
     //Obtiene el puesto con idPuesto pasado por parámetro
     Puestos getPuestos(Long idPuesto, String userLoggedIn) throws IntranetException;
     //Da de alta un puesto
     Puestos createPuestos(Puestos puestos, String userLoggedIn) throws Exception;
     //Modifica un puesto
     Puestos updatePuestos(Puestos puestos, String userLoggedIn) throws Exception;
     //Da de baja un puesto
     Puestos bajaPuestos(Long idPuesto, String userLoggedIn) throws Exception;
     //Valida una descripción nula
     void validateDescription(String description, String userLoggedIn) throws IntranetException;
     //Valida un id inexistente
     void validateId(Long idPuesto, String userLoggedIn) throws IntranetException;
     //Valida que la descripción no exista en un puesto no dado de baja
     void validateDescriptionExists(PuestosOnStartupCache PuestosCache, long idPuesto, String description,
                                    String userLoggedIn) throws IntranetException;

}
