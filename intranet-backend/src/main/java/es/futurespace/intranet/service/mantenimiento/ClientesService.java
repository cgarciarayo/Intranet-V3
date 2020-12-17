package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtClientes;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface ClientesService {

    /**
     * Metodo que devuelve una lista de todos los clientes
     * @return List<CtClientes> Lista de clientes almacenados
     * @throws IntranetException
     */
    List<CtClientes> getAllClientes() throws IntranetException;

    /**
     * Metodo para dar de alta un nuevo cliente
     * @param cliente Objeto cliente a ser almacenado
     * @retur CtClientes Objeto cliente que se ha dado de alta
     * @throws IntranetException
     */
    CtClientes createCliente(CtClientes cliente) throws IntranetException;

    /**
     * Metodo para actualizar un cliente
     * @param cliente Objeto cliente modificado para actualizar al anterior
     * @return CtClientes objeto cliente actualizddo
     * @throws IntranetException
     */
    CtClientes updateCliente(CtClientes cliente) throws IntranetException;

}
