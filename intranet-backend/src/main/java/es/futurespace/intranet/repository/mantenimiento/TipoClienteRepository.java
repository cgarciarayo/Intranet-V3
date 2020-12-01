package es.futurespace.intranet.repository.mantenimiento;

import javax.transaction.Transactional;

import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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
	@Query(value = "SELECT tipo FROM CtTipoCliente tipo WHERE tipo.fechaBaja is null ORDER BY nombre ASC ")
	List<CtTipoCliente> findAllFilterActives();
}
