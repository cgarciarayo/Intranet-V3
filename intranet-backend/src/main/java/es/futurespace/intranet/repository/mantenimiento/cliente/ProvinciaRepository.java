package es.futurespace.intranet.repository.mantenimiento.cliente;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

@Repository
@Transactional
public interface ProvinciaRepository extends JpaRepository<CtProvincias, Integer> {
}
