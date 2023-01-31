package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface TipoClienteService {
    /**
     * Clase que devuelve una lista de todos los clientes de la base de datos actualmente, da igual que estén
     * dados de baja o no.
     *
     * @return devuelve todos los clientes de la base de datos, incluyendo su id(código de identificación
     * de la base de datos, abreviatura que tiene cada uno, su nombre, el usuario que ha dado de alta ese tipo
     * de cliente, fecha de alta que se genera automáticamente cuando se genera un nuevo tipo de cliente,
     * fecha de moficación en caso de que se modifique el nombre de un tipo e cliente, el usuario que
     * ha realizado la modificación, la fecha de baja en caso de dar de baja dicho tipo de cliente que se genera
     * automáticamente cuando se da de baja , y el usuario que da de baja dicho tipo de cliente. todas las fechas
     * vienen dadas en día, mes, año, horas, minutos y segundos.
     */
    List<CtTiposCliente> getAllTipoCliente() throws IntranetException;

    /**
     * Clase que crea un tipo de cliente nuevo
     *
     * @param tipoCliente es un objeto de tipo cliente que está formado por todos los parámeros nesarios para crear
     *                    un nuevo tipoCliente.
     * @return Tipocliente con los datos necesarios para que esté dado de alta en la BDD
     * @throws IntranetException
     */
    CtTiposCliente createTipoCliente(CtTiposCliente tipoCliente) throws Exception;

    /**
     * Modifica un objeto de TipoCliente y devuelve su valor.
     *
     * @param tipoCliente TipoCliente que se va a modificar
     * @return TipoCliente con fechaModi y iCiaUsuarioModificacion cambiados.
     * @throws IntranetException
     */
    CtTiposCliente updateTipoCliente(CtTiposCliente tipoCliente) throws Exception;

    /**
     * Función que da de baja un tipoCliente, modificando su fecha de baja y el usuario que ha realizado la operacion
     *
     * @param tipoCliente Iinteger con el identificador único del tipocliente para buscarlo en la lista de la base de datos
     *                    del tipo de cliente
     * @return TipoCliente con fechaBaja modificado con la fecha en la que se da de baja y el ususario que ha realizado la accioón
     * @throws IntranetException
     */
    CtTiposCliente bajaTipoCliente(CtTiposCliente tipoCliente) throws Exception;

    /**
     * Función que devuelve solo los tipo cliente que estan activos, es decir, fecha de baja null
     *
     * @return TipoCliente que fechabaja es null
     */
    List<CtTiposCliente> getTipoClienteFiltereActive();

    /**
     * Devuelve el tipo cliente que contenga le nombre pasado por parámetro
     *
     * @param nombre String con el nombre que queremos buscar
     * @return TipoCliente que contenga le nombre especificado por parámetro
     * @throws IntranetException
     */
    CtTiposCliente getTipoClienteByName(String nombre) throws IntranetException;

    /**
     * Devuelve el tipo cliente que contenga le nombre pasado por parámetro
     *
     * @param idTipoCliente String con el id a buscar
     * @return TipoCliente que contenga le nombre especificado por parámetro
     * @throws IntranetException
     */
    CtTiposCliente getTipoClienteById(Integer idTipoCliente) throws IntranetException;

    CtTiposCliente activarTipoCliente(CtTiposCliente tipoCliente, String userLoggedIn) throws Exception;
}
