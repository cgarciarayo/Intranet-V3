package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Compromisos
 */
public interface CompromisosService {


    List<CtCompromisos> getAllCompromisos(String userLoggedIn) throws IntranetException;


    List<CtCompromisos> getCompromisosActiveList(String userLoggedIn) throws IntranetException;


    CtCompromisos getCompromiso(Integer idCompromiso, String userLoggedIn) throws IntranetException;


    CtCompromisos createCompromiso(CtCompromisos compromiso, String userLoggedIn) throws IntranetException;


    CtCompromisos updateCompromiso(CtCompromisos compromiso, String userLoggedIn) throws IntranetException;

    CtCompromisos activarCompromiso(CtCompromisos compromiso, String userLoggedIn) throws IntranetException;

    CtCompromisos bajaCompromiso(Integer idCompromiso, String userLoggedIn) throws IntranetException;
}
