package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoClienteOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface TipoClienteService {
    /**
     * Clase que devuelve una lista de todos los clientes de la base de datos actualmente, da igual que estén
     * dados de baja o no.
     * @param idCia
     * @return devuelve todos los clientes de la base de datos, incluyendo su id(código de identificación
     * de la base de datos, abreviatura que tiene cada uno, su nombre, el usuario que ha dado de alta ese tipo
     * de cliente, fecha de alta que se genera automáticamente cuando se genera un nuevo tipo de cliente,
     * fecha de moficación en caso de que se modifique el nombre de un tipo e cliente, el usuario que
     * ha realizado la modificación, la fecha de baja en caso de dar de baja dicho tipo de cliente que se genera
     * automáticamente cuando se da de baja , y el usuario que da de baja dicho tipo de cliente. todas las fechas
     * vienen dadas en día, mes, año, horas, minutos y segundos.
     */
    List<CtTipoCliente> getAllTipoCliente(Integer idCia);

    /**
     * Clase que devuelve un tipo de cliente deseado, ya que le pasamos como parámetro el id de el tipo de cliente
     * @param id identificador de la base de datos del tipo de cliente, es un identificador único que se incremnta
     *           automáticamente a la hora de genera run nuevo tipo de cliente.
     * @param idCia
     * @return Devuelve el tipo de cliente buscado mediante el id. AL devolver un TipoCliente nos importa toda la
     * información de ese cliente:
     * -id: identificador único del tipo de cliente que se genera automáticamente al dar de alta un tipo cliente
     * en la base de datos.
     * -fechaAlta: fecha de alta de un tipo cliente que se genera automáticamente en la Base de datos una vez que
     * se da de alta un nuevo tipo cliente.
     * -usuarioAlta: indica el usuario que ha dado de alta el tipo de cliente mediante su iiCia de la tabla de empleados
     * de la base de datos.
     * -abreviatura: siglas del tipo de cliente que no se pueden modificar una vez generadas.
     * -descripcion: breve descripción del tipo de cliente
     * -fechamodificacion: fecha generada por la base de datos en caso de modificar algun campo de dicho tipo de cliente
     * -usuarioModificación: usuario que modifica la base de datos, se indica mediante su idcia de la tabla empleado.
     * -fechaBaja: fecha generada por el back del tipo java.util.date en caso de dar de baja un tipo de cliente
     * -usuarioBaja: usuario que da de baja un tipo cliente, se indica mediante su idcia de la tabla empleado.
     * @throws IntranetException
     */
    CtTipoCliente getTipoCliente(Integer id, Integer idCia) throws IntranetException;

    /**
     * Clase que crea un tipo de cliente nuevo
     * @param tipoCliente es un objeto de tipo cliente que está formado por todos los parámeros nesarios para crear
     *                    un nuevo tipoCliente.
     * @param idCia  Integer que indica el usuario que ha dado de alta el tipo de cliente mediante su idiCia de la tabla de empleados
     * @return Tipocliente con los datos necesarios para que esté dado de alta en la BDD
     * @throws Exception
     */
    CtTipoCliente createTipoCliente(CtTipoCliente tipoCliente, Integer idCia) throws Exception;

    /**
     * Modifica un objeto de TipoCliente y devuelve su valor.
     * @param tipoCliente TipoCliente que se va a modificar
     * @param idCia Integer que indica el usuario que ha modificado el tipo de cliente mediante su idiCia de la tabla de empleados
     * @return TipoCliente con fechaModificacion y iCiaUsuarioModificacion cambiados.
     * @throws Exception
     */
    CtTipoCliente updateTipoCliente(CtTipoCliente tipoCliente, Integer idCia) throws Exception;

    /**
     *Función que da de baja un tipoCliente, modificando su fecha de baja y el usuario que ha realizado la operacion
     * @param tipoClienteid Iinteger con el identificador único del tipocliente para buscarlo en la lista de la base de datos
     *                      del tipo de cliente
     * @param trid         Integer indica el usuario que ha dado de baja el tipo de cliente mediante su iiCia de la tabla de empleados
     * @return TipoCliente con fechaBaja modificado con la fecha en la que se da de baja y el ususario que ha realizado la accioón
     * @throws Exception
     */
    CtTipoCliente bajaTipoCliente(Integer tipoClienteid, Integer trid) throws Exception;

    /**
     * Función que devuelve solo los tipo cliente que estan activos, es decir, fecha de baja null
     * @param idCia identificador del usuario que realiza la acción
     * @return TipoCliente que fechabaja es null
     * @throws IntranetException
     */
    List<CtTipoCliente> getTipoClienteActivoList(Integer idCia) throws IntranetException;

    /**
     * Devuelve el tipo cliente que contenga le nombre pasado por parámetro
     * @param nombre String con el nombre que queremos buscar
     * @param idCia Integer con el identificador del ususario que realiza la consulta
     * @return TipoCliente que contenga le nombre especificado por parámetro
     * @throws IntranetException
     */
    CtTipoCliente findTipoclienteByName (String nombre, Integer idCia) throws IntranetException;

    /**
     * Validamos que el nombre introducido no es null, en caso de que el campo esté vacío no se puede introducir en la BDD
     * @param nombre string con el nombre que se ha instroducido
     * @param idCia Integer con el id del usuario que quiere realizar la acción
     * @throws IntranetException
     */
    void validateName(String nombre, Integer idCia) throws IntranetException;

    /**
     * Valida si el id introducido existe o es válido, en caos contrario no se puede instroducir a la lista
     * @param id Integer con el identificador que se quiere instroducir
     * @param idCia Integer con el id del usuario que quiere realizar la acción
     * @throws IntranetException
     */
    void validateId(Integer id,Integer idCia) throws IntranetException;

    /**
     * Comprueba que el nombre del nuevo TipoCliente no existe, ya que no puede haber dos iguales.
     * @param tipoClienteCache TipoCliente que está en caché
     * @param idTipoCliente integer con el id del nuevo tipo cliente
     * @param nombre String con el nombre que se quiere añadir
     * @param userLoggedIn integer con el id del ususario que quiere realizar la acción
     * @throws IntranetException
     */
    void validateNameExists(TipoClienteOnStartupCache tipoClienteCache, Integer idTipoCliente, String nombre,
                            Integer userLoggedIn) throws IntranetException;
}
