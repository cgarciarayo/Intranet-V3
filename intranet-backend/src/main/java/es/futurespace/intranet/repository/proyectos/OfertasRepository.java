package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.Ofertas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface OfertasRepository extends JpaRepository<Ofertas, Integer> {

    @Query("FROM Ofertas f WHERE f.idProyecto.id = :idProyecto")
    List<Ofertas> findByProyecto(@Param("idProyecto") Integer idProyecto);

    @Transactional
    @Modifying
    @Query("UPDATE Ofertas oferta set oferta.url =:url where oferta.idOferta =:idOferta")
    void actualizarUrlOfertaPorIdOferta(@Param("idOferta") Integer idOferta, @Param("url") String url);

    @Query("select distinct o.nOferta from Ofertas o where o.idProyecto.id =:idProyecto")
    List<Integer> getAllnumOfertaByIdPro(@Param("idProyecto") Long idProyecto);

    @Query("select distinct o.idProyecto.id from Ofertas o")
    List<Long> getOfertasProyectoIdOnly();
}