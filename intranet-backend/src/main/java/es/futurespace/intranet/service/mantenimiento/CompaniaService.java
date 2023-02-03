package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CompaniaDTO;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CompaniaService {

    /**
     * Método que devuelve una lista de las compañias con paginación y
     * filtra la lista según la palabra introducida en el filtro de busqueda
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF,  o Sector. Input de busqueda.
     * @return Devuelve la lista de clientes con paginación dependiendo del filtro de busqueda
     * @throws IntranetException IntranetException
     */
    Page<CoCompania> getCompaniaPageable(Pageable pageable, String userTextFilter) throws IntranetException;

    /**
     * Método que devuelve una lista de las compañias con paginación y
     * filtra la lista según la palabra introducida en el filtro de busqueda
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF,  o Sector. Input de busqueda.
     * @return Devuelve la lista de clientes con paginación dependiendo del filtro de busqueda
     */
    Page<CompaniaDTO> getCompaniaDTOPageable(Pageable pageable, String userTextFilter) throws IntranetException;

    /**
     * Metodo para dar de alta un nuevo cliente
     *
     * @param compania Objeto compania a ser almacenado
     * @return CoCompania Objeto compania que se ha dado de alta
     * @throws IntranetException IntranetException
     */
    CoCompania createCompania(CoCompania compania) throws IntranetException;

    /**
     * Método que obtiene la compañia por defecto para que, al crear un proyecto, siempre esté seleccionada.
     *
     * @return CompaniaDTO
     */
    CompaniaDTO getDefaultCompaniaDTO() throws IntranetException;

    /**
     * Método que actualiza una compañia existente en BBDD a partir de un objeto  CoCompania
     *
     * @param compania
     * @return
     */
    CoCompania updateCompania(CoCompania compania) throws IntranetException;
    CoCompania bajaCompania(Integer idCompania, String userLoggedIn) throws IntranetException;
    CoCompania activarCompania(CoCompania compania, String userLoggedIn) throws Exception;
    Page<CoCompania> getAllCompanias(Pageable pageable,String userTextFilter) throws IntranetException;


}