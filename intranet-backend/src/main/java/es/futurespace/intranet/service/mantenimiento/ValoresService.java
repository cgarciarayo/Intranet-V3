package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.cache.onstartup.ValoresOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface ValoresService {
    List<CtValores> getAllValores() throws IntranetException;


    CtValores createValores(CtValores valores) throws Exception;


    CtValores updateValores(CtValores valores) throws Exception;


    CtValores bajaValores(CtValores valores) throws Exception;


    List<CtValores> getValoresFiltereActive() ;


    CtValores findValoresByDescripcion (String descripcion) throws IntranetException;


    CtValores findValoresByIdValores (Integer idValores) throws IntranetException;


    void validateDescripcion(String descripcion) throws IntranetException;


    void validateIdValores(Integer idValores) throws IntranetException;


    void validateNameExists(ValoresOnStartupCache valores, Integer idValores, String descripcion,
                            Integer userLoggedIn) throws IntranetException;
}

