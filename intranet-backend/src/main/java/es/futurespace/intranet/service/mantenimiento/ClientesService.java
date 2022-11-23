package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface ClientesService {


    /**
     * Método que devuelve una lista de los cientes con paginación y
     * filtra la lista según la palabra introducida en el filtro de busqueda
     *
     * @param pageable       Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter String que se utiliza para filtrar por Código, Nombre, CIF, Tipo Cliente o Sector. Input de busqueda.
     * @return Devuelve la lista de clientes con paginación dependiendo del filtro de busqueda
     * @throws IntranetException IntranetException
     */
    Page<ClClientes> getClientsPageable(Pageable pageable, String userTextFilter) throws IntranetException;

    /**
     * Metodo para dar de alta un nuevo cliente
     *
     * @param cliente Objeto cliente a ser almacenado
     * @return ClClientes Objeto cliente que se ha dado de alta
     * @throws IntranetException IntranetException
     */
    ClClientes createCliente(ClClientes cliente) throws IntranetException;

    /**
     * Metodo para actualizar un cliente
     *
     * @param cliente Objeto cliente modificado para actualizar al anterior
     * @return ClClientes objeto cliente actualizddo
     * @throws IntranetException IntranetException
     */
    ClClientes updateCliente(ClClientes cliente) throws IntranetException;

    List<ClienteLimitedDTO> getAllClientesInClientesLimitedDTO();

    List<ClienteLimitedDTO> getClientesByIdProjectsDTO(List<Integer> idProyectos) throws IntranetException;

    List<ClienteLimitedDTO> getClientesByRT(Integer idCiaRT) throws IntranetException;

    List<ClienteLimitedDTO> getClientesByRC(Integer idCiaRC) throws IntranetException;

    List<ClienteLimitedDTO> getClientesFromProjectsByCurrentUser(boolean fromActiveProjects) throws IntranetException;
}
