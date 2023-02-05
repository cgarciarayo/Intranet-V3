package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

/**
 * Esta clase es el repository de Contactos que sirve de interfaz para realizar operaciones con la base de datos y la tabla
 * CT_CONTACTOS
 */
@Repository
@Transactional
public interface ContactosRepository extends JpaRepository<CtContactos, Integer> {

    /**
     * Query para eliminar definitivamente un contacto mediante su ID y el ID de cliente Asoacido
     *
     * @param idContacto - Id del contacto a eliminar
     * @param idCliente  - Id del cliente asociado al contacto a eliminar
     * @return Entero que indica el numero de filas eliminadas
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM CtContactos ct WHERE (ct.idContacto=:idContacto and ct.cliente.idCliente=:idCliente)")
    int removeContactoByIdAndCliente(@Param("idContacto") Integer idContacto,
                                     @Param("idCliente") Integer idCliente);

    /**
     * Query para eliminar definitvamente del historico todas las entradas de un contacto mediante su ID y el ID de cliente Asoacido
     *
     * @param idContacto - Id del contacto a eliminar
     * @param idCliente  - Id del cliente asociado al contacto a eliminar
     * @return Entero que indica el numero de filas eliminadas
     */
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM CT_CONTACTOS_H  WHERE idContacto = :idContacto AND idCliente = :idCliente", nativeQuery = true)
    int removeContactoByIdAndClienteHistoric(@Param("idContacto") Integer idContacto,
                                             @Param("idCliente") long idCliente);


    /**
     * Query para obtener los contactos por email
     *
     * @param email
     * @return
     */
    @Query(value = "SELECT c FROM CtContactos c WHERE c.email = :email")
    List<CtContactos> getCtContactosByEmail(@Param("email") String email);

    @Query(value = "SELECT c FROM CtContactos c WHERE c.idContacto = :idContacto")
    CtContactos getContactoById(@Param("idContacto") Integer idContacto);

    @Modifying
    @Query(value = "UPDATE CtContactos c SET c.nombre = :nombre, c.primerApellido = :primerApellido, c.segundoApellido = :segundoApellido, c.email = :email, c.departamento = :departamento, c.telefono1 = :telefono1, c.telefono2 = :telefono2, c.cargo = :cargo, c.direccion = :direccion, c.localidad = :localidad, c.idProvincia = :idProvincia, c.idPais = :idPais, c.codigoPostal = :codigoPostal, c.idCliente = :idCliente WHERE c.idContacto = :idContacto")
    void updateContacto(@Param("idContacto") Integer idContacto,
                        @Param("nombre") String nombre,
                        @Param("primerApellido") String primerApellido,
                        @Param("segundoApellido") String segundoApellido,
                        @Param("email") String email,
                        @Param("departamento") String departamento,
                        @Param("telefono1") String telefono1,
                        @Param("telefono2") String telefono2,
                        @Param("cargo") String cargo,
                        @Param("direccion") String direccion,
                        @Param("localidad") String localidad,
                        @Param("idProvincia") Integer idProvincia,
                        @Param("idPais") Integer idPais,
                        @Param("codigoPostal") String codigoPostal,
                        @Param("idCliente") Integer idCliente);

    @Query(value = "SELECT * FROM CT_CONTACTOS co " +
            " WHERE CAST(co.idContacto as CHAR) LIKE %:userTextFilter% or co.nombre LIKE %:userTextFilter% "
            , nativeQuery = true)
    Page<CtContactos> getContactos(Pageable pageable, @Param("userTextFilter") String userTextFilter);
}
