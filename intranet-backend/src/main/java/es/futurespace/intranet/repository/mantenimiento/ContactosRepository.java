package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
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
    /*@Modifying
    @Transactional
    @Query(value = "DELETE FROM CT_CONTACTOS_H  WHERE idContacto = :idContacto AND idCliente = :idCliente", nativeQuery = true)
    int removeContactoByIdAndClienteHistoric(@Param("idContacto") Integer idContacto,
                                             @Param("idCliente") long idCliente);*/
    @Modifying
    @Transactional
    @Query("DELETE FROM CtContactos a  WHERE a.idContacto = :idContacto AND a.idCliente = :idCliente")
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

    /*@Query(value = "SELECT * FROM CT_CONTACTOS co " +
            " WHERE CAST(co.idContacto as CHAR) LIKE %:userTextFilter% or co.nombre LIKE %:userTextFilter% ORDER BY co.nombre ASC"
            , nativeQuery = true)
    Page<CtContactos> getContactos(Pageable pageable, @Param("userTextFilter") String userTextFilter);*/
    @Query("""
            SELECT co FROM CtContactos co \
            WHERE CONCAT(co.idContacto, '') LIKE %:userTextFilter% OR co.nombre LIKE %:userTextFilter% ORDER BY co.nombre ASC\
            """)
    Page<CtContactos> getContactos(Pageable pageable, @Param("userTextFilter") String userTextFilter);


}