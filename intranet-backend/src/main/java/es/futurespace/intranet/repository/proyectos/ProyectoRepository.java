package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface ProyectoRepository extends JpaRepository<Proyecto, Integer> {


    Proyecto findByDescripcionLike(String descripcion);

    @Query(value = "SELECT p FROM Proyecto p WHERE p.id = :id")
    public Optional<Proyecto> findById(@Param("id") Integer id);

    @Query(value = "SELECT p FROM Proyecto p WHERE p.id = :idProyecto")
    public Proyecto findProyectoById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p) > 0 " +
            "from Proyecto p " +
            "where p.proyectopadre.id = :idProyecto ")
    boolean isProyectFather(@Param("idProyecto") Integer idProyecto);


    @Query(value = "select p " +
            "from Proyecto p " +
            "where p.proyectopadre.id = :idProyecto ")
    List<Proyecto> getProyectosHijosCompletos (@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p) > 0 " +
            "from Proyecto p " +
            "where p.id = :idProyecto AND p.proyectopadre.id <> 0 ")
    boolean isProyectHijo(@Param("idProyecto") Integer idProyecto);

    @Query(nativeQuery =true, value = "SELECT PR_PROYECTOS_H.idEstadosProyecto FROM PR_PROYECTOS_H " +
            "WHERE ID_PROYECTO= :idProyecto " +
            "AND (idEstadosProyecto = 4  OR idEstadosProyecto = 6)")
    List<Integer> getEstadosAnterioresProyecto (@Param("idProyecto")Long idProyecto);

    @Query(value = "select count(p) > 0 " +
            "from Proyecto p " +
            "where p.id = :idProyecto " +
            "and (p.ffin >= current_date " +
            "or p.fgarantia >= current_date)")
    boolean isProyectActive(@Param("idProyecto") Integer proyectoId);

    @Query(value = "SELECT p from Proyecto p " +
            "where p.id = :id " +
            "AND (p.fgarantia >= CURDATE()  or " +
            "(p.fgarantia is null and p.ffin >= CURDATE()))")
    Proyecto findByIdProAndIsActive(@Param("id") Integer id);

    @Query(value = "select count(p) > 0 " +
            "from Proyecto p " +
            "where p.empcomercial.id = :idEmpleado " +
            "and p.id = :idProyecto ")
    boolean isRespComercialProyecto(@Param("idEmpleado") Integer idEmpleado, @Param("idProyecto") Integer proyectoId);

    @Query(value = "SELECT p.id from Proyecto p WHERE p.fgarantia >= CURDATE() OR p.fgarantia is null and p.ffin >= CURDATE()")
    public List<Integer> findAllIdsProyectoActivos();

    @Query(value = "SELECT p.id from Proyecto p")
    public List<Integer> findAllIdsProyecto();

    @Query(value = "select p.id " +
            "from Proyecto p " +
            "where p.proyectopadre.id = :idProyecto ")
    List<Long> getProyectosHijos(@Param("idProyecto") Long idProyecto);

    @Query(value = "SELECT p.proyectopadre.id FROM Proyecto p where p.id = :idProyecto AND p.proyectopadre.id is not null")
    long getPadre(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p.finicio FROM Proyecto p WHERE p.id = :idP")

    Date findFechaInicio(@Param("idP") Integer idP);
    @Query(value = "SELECT DISTINCT p.proyectopadre.id FROM Proyecto p")
    List<Integer> getIdsPadres();

    @Query(value="SELECT p FROM Proyecto p WHERE p.id=:idProyecto")
    Proyecto getProyectoById(@Param("idProyecto") Long idProyecto);


    @Query(value = "SELECT p FROM Proyecto p WHERE p.id = 0")
    public Proyecto getProyecto0();

}

