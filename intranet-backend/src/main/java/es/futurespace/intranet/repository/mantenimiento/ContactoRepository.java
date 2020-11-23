package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.Cliente;
import es.futurespace.intranet.entity.mantenimiento.Contacto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import javax.transaction.Transactional;
import java.util.List;


@Repository
@Transactional
public interface ContactoRepository extends JpaRepository<Contacto, Long> {

	Contacto findByClienteLike(@Param("cliente") Cliente cliente);

	@Query(value = "SELECT p FROM Contacto p " +
			"WHERE p.id LIKE CONCAT('%',:query,'%') " +
			"OR LOWER(p.nombre) LIKE LOWER(CONCAT('%',:query,'%'))"+
			"OR LOWER(p.apellido1) LIKE LOWER(CONCAT('%',:query,'%'))"+
			"OR LOWER(p.apellido2) LIKE LOWER(CONCAT('%',:query,'%'))")
	public Page<Contacto> search(@Param("query") String query, @Param("pageable") Pageable pageable);

	//Método complementario al anterior para poder mostrar proyectos con menor cantidad de información
	//No cambiar de posicion p.id ya que va a afectar a la funcionalidad provocando que falle en los metodos en los que se llama
	@Query(value = "SELECT " +
			"p.id, p.nombre, p.apellido1, p.apellido2, p.cliente.descripcion FROM Contacto p")
	public List<Contacto> findAllLazySummarized();
}
