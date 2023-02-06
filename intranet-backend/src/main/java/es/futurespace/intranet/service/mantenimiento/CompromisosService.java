package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Compromisos
 */
public interface CompromisosService {


    Page<CtCompromisos> getTodosLosCompromisos(String userTextFilter, Pageable pageable) throws IntranetException;


    Page<CtCompromisos> getCompromisosActivos(String userTextFilter, Pageable pageable) throws IntranetException;


    CtCompromisos getCompromiso(Integer idCompromiso, String userLoggedIn) throws IntranetException;


    CtCompromisos createCompromiso(CtCompromisos compromiso, String userLoggedIn) throws IntranetException;


    CtCompromisos updateCompromiso(CtCompromisos compromiso, String userLoggedIn) throws IntranetException;

    CtCompromisos activarCompromiso(CtCompromisos compromiso, String userLoggedIn) throws IntranetException;

    CtCompromisos bajaCompromiso(Integer idCompromiso, String userLoggedIn) throws IntranetException;
}
