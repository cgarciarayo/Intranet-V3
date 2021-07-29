package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface ClientesService {

    /**
     * Metodo que devuelve una lista de todos los clientes
     * @return List<ClClientes> Lista de clientes almacenados
     * @throws IntranetException IntranetException
     */
    List<ClClientes> getAllClientes() throws IntranetException;

    /**
     * Metodo para dar de alta un nuevo cliente
     * @param cliente Objeto cliente a ser almacenado
     * @return ClClientes Objeto cliente que se ha dado de alta
     * @throws IntranetException IntranetException
     */
    ClClientes createCliente(ClClientes cliente) throws IntranetException;

    /**
     * Metodo para actualizar un cliente
     * @param cliente Objeto cliente modificado para actualizar al anterior
     * @return ClClientes objeto cliente actualizddo
     * @throws IntranetException IntranetException
     */
    ClClientes updateCliente(ClClientes cliente) throws IntranetException;

}
