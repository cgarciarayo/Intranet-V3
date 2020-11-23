package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface PuestosService {

     //Obtiene todos los puestos
     List<CtPuestos> getAllPuestos(String userLoggedIn);
     //Obtiene el puesto con idPuesto pasado por parámetro
     CtPuestos getPuestos(Integer idPuesto, String userLoggedIn) throws IntranetException;
     //Da de alta un puesto
     CtPuestos createPuestos(CtPuestos puestos, String userLoggedIn) throws Exception;
     //Modifica un puesto
     CtPuestos updatePuestos(CtPuestos puestos, String userLoggedIn) throws Exception;
     //Da de baja un puesto
     CtPuestos bajaPuestos(Integer idPuesto, String userLoggedIn) throws Exception;
     //Valida una descripción nula
     void validateDescription(String description, String userLoggedIn) throws IntranetException;
     //Valida un id inexistente
     void validateId(Integer idPuesto, String userLoggedIn) throws IntranetException;
     //Valida que la descripción no exista en un puesto no dado de baja
     void validateDescriptionExists(PuestosOnStartupCache PuestosCache, int idPuesto, String description,
                                    String abreviatura, String userLoggedIn) throws IntranetException;
     //Obtiene los puestos activos
     List<CtPuestos> getPuestosActivosList (String userLoggedIn) throws IntranetException;

}
