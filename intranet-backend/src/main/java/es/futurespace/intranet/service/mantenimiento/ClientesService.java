package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface ClientesService {

    /**
     * Metodo que devuelve una lista de todos los clientes
     * @return List<CltClientes> Lista de clientes almacenados
     * @throws IntranetException IntranetException
     */
    List<CltClientes> getAllClientes() throws IntranetException;

    /**
     * Metodo que devuelve un DTO que contiene listas de paises y provincias
     * @return UbicacionesDTO DTO con listas las listas
     * @throws IntranetException IntranetException
     */
    UbicacionesDTO getUbicaciones() throws IntranetException;


    /**
     * Metodo para dar de alta un nuevo cliente
     * @param cliente Objeto cliente a ser almacenado
     * @return CltClientes Objeto cliente que se ha dado de alta
     * @throws IntranetException IntranetException
     */
    CltClientes createCliente(CltClientes cliente) throws IntranetException;

    /**
     * Metodo para actualizar un cliente
     * @param cliente Objeto cliente modificado para actualizar al anterior
     * @return CltClientes objeto cliente actualizddo
     * @throws IntranetException IntranetException
     */
    CltClientes updateCliente(CltClientes cliente) throws IntranetException;

}
