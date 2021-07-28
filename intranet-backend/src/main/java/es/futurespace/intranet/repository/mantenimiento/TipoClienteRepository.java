package es.futurespace.intranet.repository.mantenimiento;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;

import java.util.List;

@Repository
@Transactional
public interface TipoClienteRepository extends JpaRepository<CtTipoCliente, Integer>{

	/**
	 * Query que devuelve todos los tipo cliente activos
	 * @return TipoCliente que no tenga fecha de baja
	 */
	//Returns all TipoCliente that do not have fechabaja or is null
	@Query(value = "SELECT tipo FROM CtTipoCliente tipo WHERE tipo.fechaBaja is null ORDER BY tipo.nombre ASC ")
	List<CtTipoCliente> findAllFilterActives();

	@Modifying
	@Transactional
	@Query(value = "UPDATE CtTipoCliente ct SET ct.nombre = :nombre," +
			" ct.idCiaUsuarioModificacion = :idCiaUsuarioModificacion"+
			" WHERE ct.idTipoCliente = :idTipoCliente")
	void updateTiposCliente(@Param("idTipoCliente") Integer idTipoCliente,
						   @Param("nombre") String nombre,
						   @Param("idCiaUsuarioModificacion") Integer idCiaUsuarioModificacion);
}
