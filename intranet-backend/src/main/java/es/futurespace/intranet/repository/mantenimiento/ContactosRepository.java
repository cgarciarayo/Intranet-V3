package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

/**
 * Esta clase es el repository de Contactos que sirve de interfaz para realizar operaciones con la base de datos y la tabla
 * CT_CONTACTOS
 */
@Repository
@Transactional
public interface ContactosRepository extends JpaRepository<CtContactos, Integer> {

	/**
	 *  Query para eliminar definitivamente un contacto mediante su ID y el ID de cliente Asoacido
	 * @param idContacto - Id del contacto a eliminar
	 * @param idCliente - Id del cliente asociado al contacto a eliminar
	 * @return Entero que indica el numero de filas eliminadas
	 */
	@Modifying
	@Transactional
	@Query("DELETE FROM CtContactos ct WHERE (ct.idContacto=:idContacto and ct.cliente.id=:idCliente)")
	int removeContactoByIdAndCliente(@Param("idContacto") Integer idContacto,@Param("idCliente") long idCliente);

	/**
	 *  Query para eliminar definitvamente del historico todas las entradas de un contacto mediante su ID y el ID de cliente Asoacido
	 * @param idContacto - Id del contacto a eliminar
	 * @param idCliente - Id del cliente asociado al contacto a eliminar
	 * @return Entero que indica el numero de filas eliminadas
	 */
	@Modifying
	@Transactional
	@Query(nativeQuery = true, value = "DELETE FROM CT_CONTACTOS WHERE (idContacto = :idContacto AND idCliente = :idCliente)")
	int removeContactoByIdAndClienteHistoric(@Param("idContacto") Integer idContacto,@Param("idCliente") long idCliente);
}
