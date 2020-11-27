package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface CompromisosService {
    //Obtiene todos los compromisos
    List<CtCompromisos> getAllCompromisos(String userLoggedIn) throws IntranetException;
    //Obtiene todos los compromisos activos
    List<CtCompromisos> getCompromisosActiveList(String userLoggedIn) throws IntranetException;
    //Obtiene un compromiso a partir de su id
    CtCompromisos getCompromiso(Integer idCompromiso, String userLoggedIn) throws IntranetException;
    //Da de alta un compromiso
    CtCompromisos createCompromiso(CtCompromisos compromiso, String userLoggedIn) throws Exception;
    //Modifica un compromiso
    CtCompromisos updateCompromiso(CtCompromisos compromiso, String userLoggedIn) throws Exception;
    //Da de baja un compromiso
    CtCompromisos bajaCompromiso(Integer idCompromiso, String userLoggedIn) throws Exception;
}
