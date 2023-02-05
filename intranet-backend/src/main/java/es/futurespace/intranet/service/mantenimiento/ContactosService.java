package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


/**
 * Esta interfaz contiene los metodos para la gestion de las operaciones relacionadas con los Contactos.
 */
public interface ContactosService {
    /**
     * Método para dar de alta un nuevo ctContactos
     *
     * @param ctContactos ctContactos que se va a insertar en Base de Datos
     * @return el ctContactos que se da de alta
     * @throws IntranetException en el caso de que ocurra un error  o validacion
     */
    CtContactos createContacto(CtContactos ctContactos) throws IntranetException;

    /**
     * Método para actualizar un ctContactos
     *
     * @param ctContactos ctContactos modificado para actualizar en Base de datos
     * @return el ctContactos modificado
     * @throws IntranetException en el caso de que se produzca un error o validacion
     */
    CtContactos updateContacto(CtContactos ctContactos) throws IntranetException;

    /**
     * Método que obtiene una lista con todos los Contactos de la Base de Datos
     *
     * @return La lista de Contactos
     * @throws IntranetException en el caso de que se produzca un error o no se encuente el CtContactos
     */
    Page<CtContactos> getContactos(Pageable pageable, String userTextFilter) throws IntranetException;

    /**
     * Método que obtiene un contacto en función del id pasado por parámetro
     *
     * @return el contacto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el CtContactos
     */
    CtContactos getContacto(Integer id) throws IntranetException;

    /**
     * Método para eliminar Contactos
     *
     * @param idContacto id del contacto al que se quiere dar de baja
     * @param idCliente  usuario persistido en sesión (usuario logeado)
     * @throws IntranetException en el caso de que se produzca un error o validacion
     */
    int deleteContacto(Integer idContacto, Integer idCliente) throws IntranetException;
}
