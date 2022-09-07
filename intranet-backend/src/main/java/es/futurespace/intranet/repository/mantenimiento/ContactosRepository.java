package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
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
	 *  Query para eliminar definitivamente un contacto mediante su ID y el ID de cliente Asoacido
	 * @param idContacto - Id del contacto a eliminar
	 * @param idCliente - Id del cliente asociado al contacto a eliminar
	 * @return Entero que indica el numero de filas eliminadas
	 */
	@Modifying
	@Transactional
	@Query("DELETE FROM CtContactos ct WHERE (ct.idContacto=:idContacto and ct.cliente.idCliente=:idCliente)")
	int removeContactoByIdAndCliente(@Param("idContacto") Integer idContacto,
									 @Param("idCliente") Integer idCliente);

	/**
	 *  Query para eliminar definitvamente del historico todas las entradas de un contacto mediante su ID y el ID de cliente Asoacido
	 * @param idContacto - Id del contacto a eliminar
	 * @param idCliente - Id del cliente asociado al contacto a eliminar
	 * @return Entero que indica el numero de filas eliminadas
	 */
	@Modifying
	@Transactional
	@Query( value = "DELETE FROM CT_CONTACTOS_H  WHERE idContacto = :idContacto AND idCliente = :idCliente",nativeQuery = true)
	int removeContactoByIdAndClienteHistoric(@Param("idContacto") Integer idContacto,
											 @Param("idCliente") long idCliente);

	@Modifying
	@Transactional
	@Query(value = "UPDATE CtContactos ct SET ct.nombre = :nombre, ct.primerApellido=:apellido1, " +
			"ct.segundoApellido=:apellido2, ct.email=:email, ct.departamento=:departamento," +
			" ct.telefono1=:telefono1, ct.telefono2=:telefono2, ct.cargo=:cargo, " +
			"ct.direccion=:direccion, ct.localidad=:localidad, ct.provincia=:provincia, " +
			"ct.pais=:pais, ct.codigoPostal=:codigoPostal, ct.cliente=:cliente," +
			"ct.idCiaUsuarioAlta=:idCiaUsuarioAlta, ct.idCiaUsuarioModi=:idCiaUsuarioModi"+
			" WHERE ct.idContacto = :idContacto")
	void updateContacto(@Param("idContacto") Integer idContacto,
						@Param("nombre") String nombre,
						@Param("apellido1") String apellido1,
						@Param("apellido2") String apellido2,
						@Param("email") String email,
						@Param("departamento") String departamento,
						@Param("telefono1") String telefono1,
						@Param("telefono2") String telefono2,
						@Param("cargo") String cargo,
						@Param("direccion") String direccion,
						@Param("localidad") String localidad,
						@Param("provincia") CtProvincias provincia,
						@Param("pais") CtPaises pais,
						@Param("codigoPostal") String codigoPostal,
						@Param("cliente") ClClientes cliente,
						@Param("idCiaUsuarioAlta") Integer idCiaUsuarioAlta,
						@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

	@Query (value = "SELECT c FROM CtContactos c WHERE c.email = :email")
	List<CtContactos> getCtContactosByEmail(@Param("email") String email);

}
