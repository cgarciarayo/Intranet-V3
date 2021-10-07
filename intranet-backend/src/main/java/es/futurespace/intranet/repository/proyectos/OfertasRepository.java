package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface OfertasRepository extends JpaRepository<PrOfertas, Integer> {

    @Query("FROM PrOfertas f WHERE f.idProyecto.id = :idProyecto")
    List<PrOfertas> findByProyecto(@Param("idProyecto") Integer idProyecto);

    @Transactional
    @Modifying
    @Query("UPDATE PrOfertas oferta set oferta.url =:url where oferta.idOferta =:idOferta")
    void actualizarUrlOfertaPorIdOferta(@Param("idOferta") Integer idOferta, @Param("url") String url);

    @Query("select distinct o.nOferta from PrOfertas o where o.idProyecto.id =:idProyecto")
    List<Integer> getAllnumOfertaByIdPro(@Param("idProyecto") Long idProyecto);

    @Query("select distinct o.idProyecto.id from PrOfertas o")
    List<Long> getOfertasProyectoIdOnly();
}