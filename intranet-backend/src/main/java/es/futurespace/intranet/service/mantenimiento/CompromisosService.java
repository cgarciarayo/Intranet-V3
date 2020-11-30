package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Compromisos
 */
public interface CompromisosService {

    /**
     * Metodo que obtiene todos los compromisos existentes
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos CtCompromisos con los compromisos existentes
     * @throws IntranetException
     */
    List<CtCompromisos> getAllCompromisos(String userLoggedIn) throws IntranetException;

    /**
     * Metodo que obtiene todos los compromisos activos
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos CtCompromisos con los compromisos activos
     * @throws IntranetException
     */
    List<CtCompromisos> getCompromisosActiveList(String userLoggedIn) throws IntranetException;

    /**
     * Metodo que obtiene un compromiso a partir de su id
     * @param idCompromiso id del compromiso a buscar
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtCompromiso con la informacion del compromiso encontrado
     * @throws IntranetException
     */
    CtCompromisos getCompromiso(Integer idCompromiso, String userLoggedIn) throws IntranetException;

    /**
     * Metodo que da de alta un compromiso
     * @param compromiso objeto CtCompromisos con la informacion del compromiso a dar de alta
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtCompromiso creado
     * @throws Exception
     */
    CtCompromisos createCompromiso(CtCompromisos compromiso, String userLoggedIn) throws Exception;

    /**
     * Metodo que actualiza un compromiso
     * @param compromiso objeto CtCompromisos con la información del compromiso a actualizar
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtCompromiso actualizado
     * @throws Exception
     */
    CtCompromisos updateCompromiso(CtCompromisos compromiso, String userLoggedIn) throws Exception;

    /**
     * Metodo que da de baja de manera logica un compromiso
     * @param idCompromiso id del compromiso a dar de baja
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtCompromiso dado de baja
     * @throws Exception
     */
    CtCompromisos bajaCompromiso(Integer idCompromiso, String userLoggedIn) throws Exception;
}
