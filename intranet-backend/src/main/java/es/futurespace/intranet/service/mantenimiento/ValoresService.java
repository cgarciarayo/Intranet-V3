package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;

import java.sql.Date;
import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Valores
 */
public interface ValoresService {

    List<CtValores> getAllValores() throws IntranetException;

    CtValores createValores(CtValores valores) throws IntranetException;

    CtValores updateValores(CtValores valores) throws IntranetException;

    CtValores bajaValores(Integer idValor) throws IntranetException;

    List<CtValores> getValoresFilteredActive();

    CtValores findValoresByIdValores(Integer idValores) throws IntranetException;

    CtValores findValoresByClaveAndTipo(String clave, Integer tipo) throws IntranetException;

    CtValores activarValor(CtValores ctValores, String userLoggedIn) throws IntranetException;

    Date sumar3Dias(Date fecha);

}

