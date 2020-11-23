package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.SectoresOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface SectoresService {
    //Obtiene todos los sectores
    List<CtSectores> getAllSectores(String userLoggedIn, boolean filterActive);
    //Obtiene un sector con idSector pasado por parámetro
    CtSectores getSector(Integer idSector, String userLoggedIn) throws IntranetException;
    //Da de alta un ctSectores
    CtSectores createSector(CtSectores ctSectores, String userLoggedIn) throws Exception;
    //Modifica un puesto
    CtSectores updateSector(CtSectores ctSectores, String userLoggedIn) throws Exception;
    //Da de baja un puesto
    CtSectores bajaSector(Integer idSector, String userLoggedIn) throws Exception;

    //Valida un nombre nulo
    void validateName(String nombre, String userLoggedIn) throws IntranetException;
    //Valida un id inexistente
    void validateId(Integer idSector, String userLoggedIn) throws IntranetException;
    //Valida que el nombre no exista en un sector no dado de baja
    void validateNameExists(SectoresOnStartupCache SectoresCache, Integer idSector, String nombre,
                            String userLoggedIn) throws IntranetException;

}
