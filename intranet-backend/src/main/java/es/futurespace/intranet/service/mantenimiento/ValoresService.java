package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Valores
 */
public interface ValoresService {


    List<CtValores> getAllValores() throws IntranetException;


    CtValores createValores(CtValores valores) throws Exception;


    CtValores updateValores(CtValores valores) throws Exception;


    CtValores bajaValores(CtValores valores) throws Exception;


    List<CtValores> getValoresFiltereActive() ;


    CtValores findValoresByDescripcion (String descripcion) throws IntranetException;


    CtValores findValoresByIdValores (Integer idValores) throws IntranetException;


    CtValores findValoresByClaveAndTipo(String clave, Integer tipo) throws IntranetException;

}

