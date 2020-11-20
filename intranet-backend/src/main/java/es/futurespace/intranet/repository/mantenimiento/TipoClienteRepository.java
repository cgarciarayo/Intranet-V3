package es.futurespace.intranet.repository.mantenimiento;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;

import java.util.List;

@Repository
@Transactional
public interface TipoClienteRepository extends JpaRepository<CtTipoCliente, Integer>{
	/**
	 * Query que busca por el nombre los tipo cliente
	 * @param name string con el nombre que queremos buscar
	 * @return TipoCliente que tiene el nombre que buscmaos
	 */
	//public CtTipoCliente findByName (String name);

	/**
	 * Query que devuelve todos los tipo cliente activos
	 * @return TipoCliente que no tenga fecha de baja
	 */
	//Returns all TipoCliente that do not have fechabaja or is null
	//@Query(value = "SELECT tipo FROM ct_tipos_cliente tipo WHERE tipo.fechaBaja = null ")
	//public List<CtTipoCliente> getAllNotFechaBaja();
}