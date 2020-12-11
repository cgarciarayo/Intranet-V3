package es.futurespace.intranet.repository.proyectos.rentabilidad;

import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.entity.proyectos.RtEstadosRentabilidad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;


@Repository
@Transactional
public interface RtEstadosRentabilidadRepository extends JpaRepository<RtEstadosRentabilidad,Long> {

    //obtiene el estado de rentabiludad de un proyecto por su id
    @Query(value = "SELECT r from RtEstadosRentabilidad r where r.idProyecto = :idProyecto")
    RtEstadosRentabilidad proyectosEstadosRentabilidadByID(@Param("idProyecto") Integer idProyecto);

    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM RT_ESTADOS_RENTABILIDAD WHERE idProyecto = :idProyecto")
    void deleteEstadosRentabilidad(@Param("idProyecto") long idProyecto);

    //Comentario
    @Modifying
    @Query(nativeQuery = true, value = "INSERT INTO INTRANET_INT.RT_ESTADOS_RENTABILIDAD (idProyecto,valorOferta," +
            "rentMinObjetivo,rentInicial,rentActualFinal,idUsuarioAlta) " +
            "VALUES(:idProyecto,:valOfer,:rentMinObjetivo,:rentIni,:rentActualFinal,:idUsualta)")
    void saveEstadosRent(@Param("idProyecto") long idProyecto, @Param("valOfer") BigDecimal valOfer,
                         @Param("rentMinObjetivo") BigDecimal rentMinObjetivo, @Param("rentIni") BigDecimal rentIni,
                         @Param("rentActualFinal") BigDecimal rentActualFinal, @Param("idUsualta") int idUsualta);

    //Comentario
    @Modifying
    @Query(value = "UPDATE RtEstadosRentabilidad r SET r.valorOferta= :valOfer," +
            "r.rentabilidadMinimaObjetivo= :rentMinObjetivo,r.rentabilidadInicial=:rentIni," +
            "r.rentabilidadActualFinal=:rentActualFinal,r.usumodi=:idUsuModi WHERE r.idProyecto = :idProyecto")
    void updateEstadosRent(@Param("idProyecto") long idProyecto, @Param("valOfer") BigDecimal valOfer,
                           @Param("rentMinObjetivo") BigDecimal rentMinObjetivo, @Param("rentIni") BigDecimal rentIni,
                           @Param("rentActualFinal") BigDecimal rentActualFinal, @Param("idUsuModi") int idUsuModi);

    // Obtiene la lista de estados de rentabilidad de todos los proyectos (incluido inactivos)
    @Query(value = "SELECT r.proyecto.id, r.proyecto.descripcion, r.proyecto.finicio, r.proyecto.ffin, " +
            "r.proyecto.fgarantia, r.proyecto.estadopro, r.proyecto.cliente, r.proyecto.empresponsable.id, " +
            "r.proyecto.empcomercial.id, r.proyecto.proyectopadre, r.valorOferta, r.rentabilidadMinimaObjetivo, " +
            "r.rentabilidadInicial, r.rentabilidadActualFinal FROM RtEstadosRentabilidad r ")
    List<RtEstadosRentabilidad> proyectosRentabilidadGetAll();

    //Obtiene el valor oferta dado un proyecto
    @Query(value = "SELECT r.valorOferta FROM RtEstadosRentabilidad r WHERE r.idProyecto = :idProyecto")
    BigDecimal getValorOfertaPadre(@Param("idProyecto") long idProyecto);

    //Obtiene la rentabilidad inicial dado un proyecto
    @Query(value = "SELECT r.rentabilidadInicial FROM RtEstadosRentabilidad r WHERE r.idProyecto = :idProyecto")
    BigDecimal getRentabilidadInicial(@Param("idProyecto") long idProyecto);

    //Obtiene Rentabilidad Actual-Final de los hijos pasando el id del proyecto padre por parametro
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE r.proyecto.proyectopadre.id = :idPadre")
    List<RtEstadosRentabilidad> getRtEstadosRentHijos(@Param("idPadre") long idPadre);

    //Obtiene el valor oferta dado un proyecto
    @Query(value = "SELECT r.valorOferta FROM RtEstadosRentabilidad r WHERE r.idProyecto = :idProyecto")
    BigDecimal getValorOferta(@Param("idProyecto") long idProyecto);

    @Query(value = "SELECT r.valorOferta FROM RtEstadosRentabilidad r WHERE r.idProyecto = :idProyecto " +
            "AND r.valorOferta IS NOT NULL")
    BigDecimal getValorOfertaNotNull(@Param("idProyecto") long idProyecto);

    //Obtiene el valor oferta dado un proyecto
    @Query(value = "SELECT DISTINCT r.proyecto FROM RtEstadosRentabilidad r")
    List<Proyecto> getProyectosRent();

    @Query(value = "SELECT r FROM RtEstadosRentabilidad r")
    List<RtEstadosRentabilidad> getEstadosRent();

    @Query(value = "SELECT r FROM RtEstadosRentabilidad r WHERE r.idProyecto IN :idsPadre")
    List<RtEstadosRentabilidad> getRtPadres(@Param("idsPadre") List<Long> idsPadre);

    /////////////////////////////////////////////CONSULTAS\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\


    // Consulta común?
    @Query("SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin,r.proyecto.fgarantia," +
            "r.proyecto.estadopro, r.proyecto.cliente, r.proyecto.empresponsable.id, r.proyecto.empcomercial.id," +
            "r.proyecto.proyectopadre, r.valorOferta, r.rentabilidadMinimaObjetivo, r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r " +
            "WHERE ((r.proyecto.fgarantia >= :fechaIniPeriodo AND r.proyecto.fgarantia IS NOT NULL) " +
            "OR ((r.proyecto.ffin>= :fechaIniPeriodo OR r.proyecto.ffin IS NULL) AND (r.proyecto.estadopro.idEstadosProyecto = 3 " +
            "OR r.proyecto.estadopro.idEstadosProyecto = 4 OR r.proyecto.estadopro.idEstadosProyecto = 6 OR r.proyecto.estadopro.idEstadosProyecto = 7))) " +
            "AND ( r.proyecto.estadopro.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO')" +
            "OR r.proyecto.estadopro.idEstadosProyecto = 10) ")
    Page<RtEstadosRentabilidad> findAllProyectosActivos(@Param("fechaIniPeriodo") Date fechaIni,
                                                        @Param("pageable") Pageable pageable);

    //
    @Query("SELECT p.id,p.descripcion,p.finicio,p.ffin,p.fgarantia,p.estadopro,p.cliente,p.empresponsable.id," +
            "p.empcomercial, p.proyectopadre FROM Proyecto p WHERE ((p.fgarantia >= :fechaIniPeriodo AND " +
            "p.fgarantia IS NOT NULL) OR ((p.ffin>= :fechaIniPeriodo OR p.ffin IS NULL) AND (p.estadopro.idEstadosProyecto = 3 " +
            "OR p.estadopro.idEstadosProyecto = 4 OR p.estadopro.idEstadosProyecto = 6 OR p.estadopro.idEstadosProyecto = 7))) AND ( p.estadopro.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR p.estadopro.idEstadosProyecto = 10) AND p.id NOT IN :idsProyectosFinal")
    Page<Proyecto> findAllProyectosActivosSinRentabilidad(@Param("fechaIniPeriodo") Date fechaIni,
                                                          @Param("pageable") Pageable pageable,
                                                          @Param("idsProyectosFinal") List<Long> idsProyectosFinal);


    //Comentario
    @Query("SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin,r.proyecto.fgarantia," +
            "r.proyecto.estadopro,r.proyecto.cliente,r.proyecto.empresponsable.id,r.proyecto.empcomercial.id," +
            "r.proyecto.proyectopadre,r.valorOferta,r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r ")
    Page<RtEstadosRentabilidad> findAllProyectosActivosNoActivos(@Param("pageable") Pageable pageable);

    @Query("SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id,r.proyectopadre FROM Proyecto r WHERE (r.id IN (:idsProyectos))")
    Page<Proyecto> findAllProyectosActivosNoActivosSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                           @Param("pageable") Pageable pageable);


    // Comentario
    @Query(value = "SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin," +
            "r.proyecto.fgarantia,r.proyecto.estadopro,r.proyecto.cliente,r.proyecto.empresponsable.id," +
            "r.proyecto.empcomercial.id,r.proyecto.proyectopadre,r.valorOferta,r.rentabilidadMinimaObjetivo," +
            "r.rentabilidadInicial,r.rentabilidadActualFinal FROM RtEstadosRentabilidad r " +
            "WHERE (((r.proyecto.fgarantia >= :fechaIniPeriodo AND r.proyecto.fgarantia IS NOT NULL)  " +
            "OR ((r.proyecto.ffin>= :fechaIniPeriodo OR r.proyecto.ffin IS NULL) AND (r.proyecto.estadopro.idEstadosProyecto = 3 " +
            "OR r.proyecto.estadopro.idEstadosProyecto = 4 OR r.proyecto.estadopro.idEstadosProyecto = 6 OR r.proyecto.estadopro.idEstadosProyecto = 7)))  " +
            "AND (r.proyecto.finicio IS NOT NULL ) AND (r.proyecto.empresponsable.id = :id " +
            "OR r.proyecto.empcomercial.id = :id) AND ( r.proyecto.estadopro.nombre IN ('PROPUESTA','ACUERDO'," +
            "'CIERRE','PEDIDO')OR r.proyecto.estadopro.idEstadosProyecto = 10))OR (r.proyecto.proyectopadre IN(SELECT r.proyecto.id " +
            "FROM Proyecto p WHERE (((r.proyecto.fgarantia >= :fechaIniPeriodo AND r.proyecto.fgarantia IS NOT NULL) " +
            "OR ((r.proyecto.ffin>= :fechaIniPeriodo OR r.proyecto.ffin IS NULL) AND (r.proyecto.estadopro.idEstadosProyecto = 3 " +
            "OR r.proyecto.estadopro.idEstadosProyecto = 4 OR r.proyecto.estadopro.idEstadosProyecto = 6 OR r.proyecto.estadopro.idEstadosProyecto = 7)))  " +
            "AND (r.proyecto.finicio IS NOT NULL ) AND (r.proyecto.empresponsable.id = :id " +
            "OR r.proyecto.empcomercial.id = :id) AND ( r.proyecto.estadopro.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.proyecto.estadopro.idEstadosProyecto = 10))))  ")
    Page<RtEstadosRentabilidad> findProyectosActivosResp(@Param("fechaIniPeriodo") Date fechaIni,
                                                         @Param("id") Long id, Pageable pageable);

    //
    @Query(value = "SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente," +
            "r.empresponsable.id, r.empcomercial.id, r.proyectopadre FROM Proyecto r " +
            "WHERE (((r.fgarantia >= :fechaIniPeriodo AND r.fgarantia IS NOT NULL)  " +
            "OR ((r.ffin>= :fechaIniPeriodo OR r.ffin IS NULL) AND (r.estadopro.idEstadosProyecto = 3 OR r.estadopro.idEstadosProyecto = 4 " +
            "OR r.estadopro.idEstadosProyecto = 6 OR r.estadopro.idEstadosProyecto = 7))) AND (r.finicio IS NOT NULL ) " +
            "AND (r.empresponsable.id = :id OR r.empcomercial.id = :id) AND ( r.estadopro.nombre IN " +
            "('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadopro.idEstadosProyecto = 10)) OR (r.proyectopadre IN(  " +
            "SELECT r.id FROM Proyecto pr WHERE (((r.fgarantia >= :fechaIniPeriodo AND r.fgarantia IS NOT NULL)  " +
            "OR ((r.ffin>= :fechaIniPeriodo OR r.ffin IS NULL) AND (r.estadopro.idEstadosProyecto = 3 OR r.estadopro.idEstadosProyecto = 4 " +
            "OR r.estadopro.idEstadosProyecto = 6 OR r.estadopro.idEstadosProyecto = 7))) AND (r.finicio IS NOT NULL ) " +
            "AND (r.empresponsable.id = :id OR r.empcomercial.id = :id)  " +
            "AND ( r.estadopro.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadopro.idEstadosProyecto = 10))))  " +
            "AND r.id NOT IN :idsProyectosFinal")
    Page<Proyecto> findProyectosActivosRespSinRentabilidad(@Param("fechaIniPeriodo") Date fechaIni, @Param("id") Long id,
                                                           @Param("pageable") Pageable pageable,
                                                           @Param("idsProyectosFinal") List<Long> idsProyectosFinal);

    //Comentario
    @Query(value = "SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id, r.proyectopadre FROM Proyecto r WHERE (r.id IN (:idsProyectos)) " +
            "AND (((r.fgarantia >= :fechaIniPeriodo AND r.fgarantia IS NOT NULL) OR ((r.ffin>= :fechaIniPeriodo " +
            "OR r.ffin IS NULL) AND (r.estadopro.idEstadosProyecto = 3 OR r.estadopro.idEstadosProyecto = 4 OR r.estadopro.idEstadosProyecto = 6 " +
            "OR r.estadopro.idEstadosProyecto=7))) AND (r.finicio IS NOT NULL ) AND (r.empresponsable.id=:id OR r.empcomercial.id=:id)" +
            "AND ( r.estadopro.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadopro.idEstadosProyecto = 10))  ")
    Page<Proyecto> findProyectosActivosRespSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                          @Param("fechaIniPeriodo") Date fechaIni,
                                                          @Param("id") Long id, Pageable pageable);

    //Revisar esta query
    @Query("SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin,r.proyecto.fgarantia," +
            "r.proyecto.estadopro, r.proyecto.cliente, r.proyecto.empresponsable.id, r.proyecto.empcomercial.id," +
            "r.proyecto.proyectopadre,r.valorOferta,r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE r.proyecto.unidadEjecucion.id IN(:idDirector)" +
            "AND (r.proyecto.ffin >= :date OR (r.proyecto.fgarantia >= :date AND r.proyecto.fgarantia != null))")
    Page<RtEstadosRentabilidad> findProyectosActivosBySeccion(@Param("idDirector") List<Long> id,
                                                              @Param("date") Date date,
                                                              @Param("pageable") Pageable pageable);

    //
    @Query("SELECT r.id, r.descripcion, r.finicio, r.ffin, r.fgarantia, r.estadopro, r.cliente,r.empresponsable.id," +
            "r.empcomercial.id, r.proyectopadre FROM Proyecto r WHERE r.unidadEjecucion.id IN (:idDirector) " +
            "AND (r.ffin >= :date OR (r.fgarantia >= :date AND r.fgarantia != null))AND r.id NOT IN :idsProyectosFinal")
    Page<Proyecto> findProyectosActivosBySeccionSinRentabilidad(@Param("idDirector") List<Long> id,
                                                                @Param("date") Date date,
                                                                @Param("pageable") Pageable pageable,
                                                                @Param("idsProyectosFinal") List<Long> idsProyectosFinal);


    //Selecciona los proyectos activos role Admin
    @Query(value = "SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin,r.proyecto.fgarantia," +
            "r.proyecto.estadopro,r.proyecto.cliente,r.proyecto.empresponsable.id,r.proyecto.empcomercial.id," +
            "r.proyecto.proyectopadre,r.valorOferta, r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r " +
            "WHERE (( r.proyecto.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.proyecto.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.finicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND ((r.proyecto.fgarantia >= :fechaIniPeriodo AND r.proyecto.fgarantia IS NOT NULL) " +
            "OR ((r.proyecto.ffin>= :fechaIniPeriodo OR r.proyecto.ffin IS NULL) " +
            "AND (r.proyecto.estadopro.idEstadosProyecto = 3 OR r.proyecto.estadopro.idEstadosProyecto = 4 OR r.proyecto.estadopro.idEstadosProyecto = 6 " +
            "OR r.proyecto.estadopro.idEstadosProyecto = 7))) " +
            "AND ( r.proyecto.estadopro.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') " +
            "OR r.proyecto.estadopro.idEstadosProyecto = 10) ")
    Page<RtEstadosRentabilidad> searchAllActivosFiltrado(@Param("query") String query,
                                                         @Param("fechaIniPeriodo") Date fechaIni, Pageable pageable);

    //Comentario
    @Query(value = "SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id,r.proyectopadre FROM Proyecto r WHERE (r.id IN (:idsProyectos)) AND ((r.id LIKE CONCAT" +
            "('%',:query,'%') OR LOWER(r.descripcion) LIKE LOWER(CONCAT('%',:query,'%'))OR LOWER(r.proyectopadre.id) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.finicio) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) )) AND ((r.fgarantia >= :fechaIniPeriodo AND r.fgarantia IS NOT NULL) " +
            "OR ((r.ffin>= :fechaIniPeriodo OR r.ffin IS NULL) AND (r.estadopro.idEstadosProyecto = 3 OR r.estadopro.idEstadosProyecto = 4 " +
            "OR r.estadopro.idEstadosProyecto = 6 OR r.estadopro.idEstadosProyecto = 7))) AND ( r.estadopro.nombre IN " +
            "('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadopro.idEstadosProyecto = 10) ")
    Page<Proyecto> searchAllActivosFiltradoSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                   @Param("query") String query,
                                                   @Param("fechaIniPeriodo") Date fechaIni, Pageable pageable);



    //busca todos los proyectos activos de un pl, validador o responsable tecnico que coincidan con una query
    @Query(value = "SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin," +
            "r.proyecto.fgarantia,r.proyecto.estadopro,r.proyecto.cliente,r.proyecto.empresponsable.id," +
            "r.proyecto.empcomercial.id,r.proyecto.proyectopadre,r.valorOferta,r.rentabilidadMinimaObjetivo," +
            "r.rentabilidadInicial,r.rentabilidadActualFinal FROM RtEstadosRentabilidad r " +
            "WHERE ((( r.proyecto.id LIKE CONCAT('%',:query,'%') OR LOWER(r.proyecto.descripcion) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.proyectopadre.id) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.estadopro.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.cliente.descripcion) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.finicio) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) )) AND ((r.proyecto.empresponsable.id = :id " +
            "OR r.proyecto.empcomercial.id=:id)) AND ((r.proyecto.ffin>= :fechaIniPeriodo OR r.proyecto.ffin IS NULL " +
            "OR r.proyecto.fgarantia >= :fechaIniPeriodo) AND (r.proyecto.estadopro.idEstadosProyecto=3 OR r.proyecto.estadopro.idEstadosProyecto=4" +
            "OR r.proyecto.estadopro.idEstadosProyecto = 6 OR r.proyecto.estadopro.idEstadosProyecto = 7))) OR (r.proyecto.proyectopadre in" +
            "(SELECT r.proyecto.id FROM Proyecto p WHERE (r.proyecto.empresponsable.id = :id " +
            "OR r.proyecto.empcomercial.id=:id)) AND ((r.proyecto.ffin>= :fechaIniPeriodo OR r.proyecto.ffin IS NULL " +
            "OR r.proyecto.fgarantia >= :fechaIniPeriodo) AND (r.proyecto.estadopro.idEstadosProyecto=3 OR r.proyecto.estadopro.idEstadosProyecto=4" +
            "OR r.proyecto.estadopro.idEstadosProyecto=6 OR r.proyecto.estadopro.idEstadosProyecto=7)AND (r.proyecto.id LIKE CONCAT('%',:query,'%')" +
            "OR LOWER(r.proyecto.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.finicio) LIKE LOWER(CONCAT('%',:query,'%'))) )) ")
    Page<RtEstadosRentabilidad> searchActivosPL(@Param("query") String query,
                                                @Param("fechaIniPeriodo") Date fechaIni, @Param("id") Long id,
                                                @Param("pageable") Pageable pageable);

    //Comentario
    @Query(value = "SELECT r.id, r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id, r.proyectopadre FROM Proyecto r WHERE (r.id IN (:idsProyectos)) AND ((( r.id " +
            "LIKE CONCAT('%',:query,'%') OR LOWER(r.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.estadopro.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.finicio) LIKE LOWER(CONCAT('%',:query,'%')) ))AND ((r.empresponsable.id = :id " +
            "OR r.empcomercial.id = :id)) AND ((r.ffin>= :fechaIniPeriodo OR r.ffin IS NULL " +
            "OR r.fgarantia >= :fechaIniPeriodo) AND (r.estadopro.idEstadosProyecto = 3 OR r.estadopro.idEstadosProyecto = 4 OR r.estadopro.idEstadosProyecto = 6 " +
            "OR r.estadopro.idEstadosProyecto = 7))) ")
    Page<Proyecto> searchActivosPLSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                          @Param("query") String query, @Param("fechaIniPeriodo") Date fechaIni,
                                          @Param("id") Long id, @Param("pageable") Pageable pageable);


    //Busca todos los proyectos activos de una unidadEjecucion y que coincidan con una query
    @Query(value = "SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin,r.proyecto.fgarantia," +
            "r.proyecto.estadopro, r.proyecto.cliente, r.proyecto.empresponsable.id, r.proyecto.empcomercial.id, " +
            "r.proyecto.proyectopadre,r.valorOferta,r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE (( r.proyecto.id LIKE CONCAT" +
            "('%',:query,'%') OR LOWER(r.proyecto.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER" +
            "(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%'))OR LOWER(r.proyecto.estadopro.nombre)" +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.cliente.descripcion) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.finicio) LIKE LOWER(CONCAT('%',:query,'%')) )) AND " +
            "(((r.proyecto.fgarantia >= :fechaIniPeriodo AND r.proyecto.fgarantia IS NOT NULL) OR " +
            "((r.proyecto.ffin>= :fechaIniPeriodo OR r.proyecto.ffin IS NULL) AND (r.proyecto.estadopro.idEstadosProyecto = 3 " +
            "OR r.proyecto.estadopro.idEstadosProyecto = 4 OR r.proyecto.estadopro.idEstadosProyecto = 6 OR r.proyecto.estadopro.idEstadosProyecto = 7))) " +
            "AND ( r.proyecto.estadopro.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO')" +
            "OR r.proyecto.estadopro.idEstadosProyecto = 10)) AND r.proyecto.unidadEjecucion.id IN ( :id )")
    Page<RtEstadosRentabilidad> searchAllActivosSeccion(@Param("query") String query,
                                                        @Param("fechaIniPeriodo") Date fechaIni,
                                                        @Param("id") List<Long> id, Pageable pageable);

    //
    @Query(value = "SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id, r.proyectopadre FROM Proyecto r WHERE (r.id IN (:idsProyectos)) AND (( r.id " +
            "LIKE CONCAT('%',:query,'%') OR LOWER(r.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER" +
            "(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.estadopro.nombre)" +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.finicio) LIKE LOWER(CONCAT('%',:query,'%')) )) AND (((r.fgarantia >= :fechaIniPeriodo " +
            "AND r.fgarantia IS NOT NULL) OR ((r.ffin>= :fechaIniPeriodo OR r.ffin IS NULL) AND " +
            "(r.estadopro.idEstadosProyecto = 3 OR r.estadopro.idEstadosProyecto = 4 OR r.estadopro.idEstadosProyecto = 6 OR r.estadopro.idEstadosProyecto = 7))) " +
            "AND ( r.estadopro.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadopro.idEstadosProyecto = 10))" +
            "AND r.unidadEjecucion.id IN ( :id )")
    Page<Proyecto> searchAllActivosSeccionSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                  @Param("query") String query, @Param("fechaIniPeriodo") Date fechaIni,
                                                  @Param("id") List<Long> id, Pageable pageable);

    // busca todos los proyectos de un jefe de proyecto
    @Query("SELECT r FROM RtEstadosRentabilidad r WHERE r.proyecto.empresponsable.id = :id " +
            "OR r.proyecto.empcomercial.id = :id")
    Page<RtEstadosRentabilidad> findProyectosJefeProyectofiltro(@Param("id") Long id,
                                                                @Param("pageable") Pageable pageable);

    @Query("SELECT r FROM Proyecto r WHERE (r.id IN (:idsProyectos)) AND r.empresponsable.id = :id " +
            "OR r.empcomercial.id = :id")
    Page<Proyecto> findProyectosJefeProyectofiltroSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                          @Param("id") Long id, @Param("pageable") Pageable pageable);


    // busca todos los proyectos de una o varias unidades de ejecucion
    @Query("SELECT r FROM RtEstadosRentabilidad r WHERE r.proyecto.unidadEjecucion.id IN (:idUnidadEjecucion)")
    public Page<RtEstadosRentabilidad> findProyectosBySeccion(@Param("idUnidadEjecucion") List<Long> id,
                                                              @Param("pageable") Pageable pageable);

    @Query("SELECT r FROM Proyecto r WHERE (r.id IN (:idsProyectos)) AND r.unidadEjecucion.id IN (:idUnidadEjecucion)")
    Page<Proyecto> findProyectosBySeccionSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                 @Param("idUnidadEjecucion") List<Long> id, @Param("pageable") Pageable pageable);

    //Metodo utilizado para obtener los proyectos de los que alguien es responsable
    @Query("SELECT r FROM RtEstadosRentabilidad r WHERE (r.proyecto.empresponsable.id = :id " +
            "OR r.proyecto.empcomercial.id = :id) OR (r.proyecto.proyectopadre in(SELECT r.proyecto.id FROM Proyecto p " +
            "WHERE (r.proyecto.empresponsable.id = :id OR r.proyecto.empcomercial.id = :id)))")
    Page<RtEstadosRentabilidad> findProyectosResponsableProyectos(@Param("id") Long id,
                                                                  @Param("pageable") Pageable pageable);

    @Query("SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id, r.proyectopadre FROM Proyecto r WHERE (r.id IN (:idsProyectos))" +
            "AND (r.empresponsable.id = :id OR r.empcomercial.id = :id) ")
    Page<Proyecto> findProyectosResponsableProyectosSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                            @Param("id") Long id, @Param("pageable") Pageable pageable);

    //Query que devuelve los proyectos por id, descripcion, proyecto padre, estado, cliente y fecha
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE r.proyecto.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.proyecto.descripcion) LIKE LOWER(CONCAT('%',:query,'%'))" +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.finicio) LIKE LOWER(CONCAT('%',:query,'%'))")
    Page<RtEstadosRentabilidad> searchAll(@Param("query") String query, @Param("pageable") Pageable pageable);

    //
    @Query(value = "SELECT r FROM Proyecto r " +
            "WHERE (r.id IN (:idsProyectos)) AND r.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.descripcion) LIKE LOWER(CONCAT('%',:query,'%'))" +
            "OR LOWER(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.finicio) LIKE LOWER(CONCAT('%',:query,'%'))")
    Page<Proyecto> searchAllSinRent(@Param("idsProyectos") List<Long> idsProyectos, @Param("query") String query,
                                    @Param("pageable") Pageable pageable);


    //busca todos los proyectos activos de un pl, validador o responsable tecnico que coincidan con una query
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE (( r.proyecto.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.proyecto.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.finicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND ((r.proyecto.empresponsable.id = :id " +
            "OR r.proyecto.empcomercial.id = :id))")
    Page<RtEstadosRentabilidad> searchProyectosPL(@Param("query") String query, @Param("id") Long id, Pageable pageable);

    @Query(value = "SELECT r FROM Proyecto r " +
            "WHERE (r.id IN (:idsProyectos)) AND (( r.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.finicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND ((r.empresponsable.id = :id " +
            "OR r.empcomercial.id = :id))")
    Page<Proyecto> searchProyectosPLSinRent(@Param("idsProyectos") List<Long> idsProyectos, @Param("query") String query,
                                            @Param("id") Long id, Pageable pageable);

    //busca todos los proyectos de una unidadEjecucion que coincidan con una query
    @Query(value = "SELECT r FROM Proyecto r " +
            "WHERE (r.id IN (:idsProyectos)) AND (( r.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.finicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND r.unidadEjecucion.id IN ( :id )")
    Page<Proyecto> searchAllSeccionSinRent(@Param("idsProyectos") List<Long> idsProyectos, @Param("query") String query,
                                           @Param("id") List<Long> id, Pageable pageable);


    //Comentario
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE (( r.proyecto.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.proyecto.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.finicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND r.proyecto.unidadEjecucion.id IN ( :id )")
    Page<RtEstadosRentabilidad> searchAllSeccion(@Param("query") String query,
                                                 @Param("id") List<Long> id, Pageable pageable);


    //Query que devuelve los proyectos por id o descripcion para los empleados con rol responsable, comercial, validador o director de proyecto.
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE (( r.proyecto.id LIKE CONCAT('%',:query,'%') OR LOWER(r.proyecto.descripcion) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.finicio) LIKE LOWER(CONCAT('%',:query,'%')) ) AND (r.proyecto.empresponsable.id = :id " +
            "OR r.proyecto.empcomercial.id = :id OR r.proyecto.proyectopadre.id IN (SELECT pr FROM Proyecto pr " +
            "WHERE pr.empresponsable.id = :id OR pr.empcomercial.id = :id AND ( pr.estadopro.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO','PERDIDA') OR pr.estadopro.idEstadosProyecto = 351 ) ) " +
            "AND ( r.proyecto.estadopro.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO','PERDIDA') " +
            "OR r.proyecto.estadopro.idEstadosProyecto = 351 ))) OR (r.proyecto.proyectopadre.id in(SELECT r.proyecto.id " +
            "FROM Proyecto p WHERE (r.proyecto.empresponsable.id = :id OR r.proyecto.empcomercial.id = :id) " +
            "AND (r.proyecto.id LIKE CONCAT('%',:query,'%') OR LOWER(r.proyecto.descripcion) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.finicio) " +
            "LIKE LOWER(CONCAT('%',:query,'%'))) )) ")
    Page<RtEstadosRentabilidad> search(@Param("query") String query, @Param("id") Long id,
                                       @Param("pageable") Pageable pageable);

    @Query(value = "SELECT p FROM Proyecto p " +
            "WHERE (p.id IN (:idsProyectos)) AND (( p.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(p.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.finicio) LIKE LOWER(CONCAT('%',:query,'%')) ) " +
            "AND (  p.empresponsable.id = :id " +
            "OR p.empcomercial.id = :id)) ")
    Page<Proyecto> searchSinRent(@Param("idsProyectos") List<Long> idsProyectos, @Param("query") String query,
                                 @Param("id") Long id, @Param("pageable") Pageable pageable);

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////// CONSULTAS RENTABILIDAD ADMIN ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////


    //Crea una lista de proyectos filtrando por fecha role Admin
    @Query(value = "SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin,r.proyecto.fgarantia," +
            "r.proyecto.estadopro,r.proyecto.cliente,r.proyecto.empresponsable.id,r.proyecto.empcomercial.id," +
            "r.proyecto.proyectopadre, r.valorOferta, r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE ((r.proyecto.finicio<= :fechaFin " +
            "AND r.proyecto.ffin>= :fechaIni) AND (r.proyecto.unidadEjecucion.id IN (:idsSeccion)) AND (r.proyecto.id " +
            "IN (:idsProyectos)) AND (r.proyecto.empresponsable.id IN (:idsResponsablesTecnicos)) " +
            "AND (r.proyecto.empcomercial.id IN (:idsResponsablesComercial)) AND (r.proyecto.cliente.id " +
            "IN (:idsClientes)) )")
    List<RtEstadosRentabilidad> getRentabilidadAdminAllFiltro(@Param("fechaIni") Date fInicio,
                                                              @Param("fechaFin") Date fFin,
                                                              @Param("idsSeccion") List<Long> idsSeccion,
                                                              @Param("idsProyectos") List<Long> idsProyectos,
                                                              @Param("idsResponsablesTecnicos")
                                                                      List<Long> idsResponsablesTecnicos,
                                                              @Param("idsResponsablesComercial")
                                                                      List<Long> idsResponsablesComercial,
                                                              @Param("idsClientes") List<Long> idsClientes);

    // Obtiene todos los proyectos con rentabilidad filtrados por fecha role Admin
    @Query(value = "SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin,r.proyecto.fgarantia," +
            "r.proyecto.estadopro,r.proyecto.cliente, r.proyecto.empresponsable.id, r.proyecto.empcomercial.id," +
            "r.proyecto.proyectopadre, r.valorOferta, r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE ((r.proyecto.finicio<= :fechaFin " +
            "AND r.proyecto.ffin>= :fechaIni)AND (r.proyecto.unidadEjecucion.id IN (:idsSeccion)) " +
            "AND (r.proyecto.id IN (:idsProyectos)) AND (r.proyecto.empresponsable.id IN (:idsResponsablesTecnicos)) " +
            "AND (r.proyecto.empcomercial.id IN (:idsResponsablesComercial)) AND (r.proyecto.cliente.id " +
            "IN (:idsClientes)) )")
    Page<RtEstadosRentabilidad> getRentabilidadAdminAllFiltros(@Param("fechaIni") Date fInicio,
                                                               @Param("fechaFin") Date fFin,
                                                               @Param("idsSeccion") List<Long> idsSeccion,
                                                               @Param("idsProyectos") List<Long> idsProyectos,
                                                               @Param("idsResponsablesTecnicos")
                                                                       List<Long> idsResponsablesTecnicos,
                                                               @Param("idsResponsablesComercial")
                                                                       List<Long> idsResponsablesComercial,
                                                               @Param("idsClientes") List<Long> idsClientes,
                                                               @Param("pageable") Pageable pageable);

    //Obtiene todos los proyectos con renntabilidad role Admin
    @Query(value = "SELECT r.proyecto.id,r.proyecto.descripcion,r.proyecto.finicio,r.proyecto.ffin,r.proyecto.fgarantia," +
            "r.proyecto.estadopro,r.proyecto.cliente,r.proyecto.empresponsable.id,r.proyecto.empcomercial.id," +
            "r.proyecto.proyectopadre, r.valorOferta,r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE ((r.proyecto.unidadEjecucion.id " +
            "IN (:idsSeccion))AND (r.proyecto.id IN (:idsProyectos))AND (r.proyecto.empresponsable.id " +
            "IN (:idsResponsablesTecnicos)) AND (r.proyecto.empcomercial.id IN (:idsResponsablesComercial)) " +
            "AND (r.proyecto.cliente.id IN (:idsClientes)) )")
    Page<RtEstadosRentabilidad> getRentabilidadAdminTodosAllFiltros(@Param("idsSeccion") List<Long> idsSeccion,
                                                                    @Param("idsProyectos") List<Long> idsProyectos,
                                                                    @Param("idsResponsablesTecnicos")
                                                                            List<Long> idsResponsablesTecnicos,
                                                                    @Param("idsResponsablesComercial")
                                                                            List<Long> idsResponsablesComercial,
                                                                    @Param("idsClientes") List<Long> idsClientes,
                                                                    @Param("pageable") Pageable pageable);

    // Obtiene los proyectos sin rentabiliad filtrando por fecha role Admin
    @Query(value = "SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente, r.empresponsable.id," +
            "r.empcomercial.id, r.proyectopadre FROM Proyecto r WHERE ((r.finicio<= :fechaFin AND r.ffin>= :fechaIni)" +
            "AND (r.unidadEjecucion.id IN (:idsSeccion)) AND (r.id IN (:idsProyectos)) AND (r.empresponsable.id " +
            "IN (:idsResponsablesTecnicos)) AND (r.empcomercial.id IN (:idsResponsablesComercial)) AND (r.cliente.id " +
            "IN (:idsClientes)) )")
    Page<Proyecto> getSinRentabilidadAdminAllFiltros(@Param("fechaIni") Date fInicio, @Param("fechaFin") Date fFin,
                                                     @Param("idsSeccion") List<Long> idsSeccion,
                                                     @Param("idsProyectos") List<Long> idsProyectos,
                                                     @Param("idsResponsablesTecnicos")
                                                             List<Long> idsResponsablesTecnicos,
                                                     @Param("idsResponsablesComercial")
                                                             List<Long> idsResponsablesComercial,
                                                     @Param("idsClientes") List<Long> idsClientes,
                                                     @Param("pageable") Pageable pageable);

    //Obtiene todos los proyectos sin rentabilidad role Admin
    @Query(value = "SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id,r.proyectopadre FROM Proyecto r WHERE ((r.unidadEjecucion.id IN (:idsSeccion)) " +
            "AND (r.id IN (:idsProyectos)) AND (r.empresponsable.id IN (:idsResponsablesTecnicos)) " +
            "AND (r.empcomercial.id IN (:idsResponsablesComercial))AND (r.cliente.id IN (:idsClientes)) )")
    Page<Proyecto> getSinRentabilidadAdminTodosAllFiltros(@Param("idsSeccion") List<Long> idsSeccion,
                                                          @Param("idsProyectos") List<Long> idsProyectos,
                                                          @Param("idsResponsablesTecnicos")
                                                                  List<Long> idsResponsablesTecnicos,
                                                          @Param("idsResponsablesComercial")
                                                                  List<Long> idsResponsablesComercial,
                                                          @Param("idsClientes") List<Long> idsClientes,
                                                          @Param("pageable") Pageable pageable);


////////////////////////////////////CONSULTAS sin uso?\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    //Esta query no es usable
    @Query(value = "SELECT p.id FROM RtEstadosRentabilidad p")
    public List<Long> findAllIdsProyectoRent();


    //No se usa el método que llama a esta query
    @Query("SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id FROM Proyecto r WHERE (r.id IN (:idsProyectos)) AND ((r.fgarantia >= :fechaIniPeriodo " +
            "AND r.fgarantia IS NOT NULL) OR ((r.ffin>= :fechaIniPeriodo OR r.ffin IS NULL) AND (r.estadopro.idEstadosProyecto = 3 " +
            "OR r.estadopro.idEstadosProyecto = 4 OR r.estadopro.idEstadosProyecto = 6 OR r.estadopro.idEstadosProyecto = 7))) AND ( r.estadopro.nombre IN " +
            "('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadopro.idEstadosProyecto = 10) ")
    Page<Proyecto> findAllProyectosActivosSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                  @Param("fechaIniPeriodo") Date fechaIni,
                                                  @Param("pageable") Pageable pageable);

    //No se usa el método que llama a esta query
    @Query(value = "SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id, r.proyectopadre FROM Proyecto r WHERE (( r.id LIKE CONCAT('%',:query,'%') OR LOWER" +
            "(r.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyectopadre.id) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.finicio) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) )) AND (((r.fgarantia >= :fechaIniPeriodo AND r.fgarantia IS NOT NULL) OR " +
            "((r.ffin>= :fechaIniPeriodo OR r.ffin IS NULL) AND (r.estadopro.idEstadosProyecto = 3 OR r.estadopro.idEstadosProyecto = 4 " +
            "OR r.estadopro.idEstadosProyecto = 6 OR r.estadopro.idEstadosProyecto = 7))) AND ( r.estadopro.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadopro.idEstadosProyecto = 10)) AND r.unidadEjecucion.id IN ( :id )" +
            "AND r.id NOT IN :idsProyectosFinal")
    Page<Proyecto> searchAllActivosSeccionSinRentabilidad(@Param("query") String query,
                                                          @Param("fechaIniPeriodo") Date fechaIni,
                                                          @Param("id") List<Long> id,
                                                          @Param("pageable") Pageable pageable,
                                                          @Param("idsProyectosFinal") List<Long> idsProyectosFinal);

    //No se usa el método que la llama
    @Query("SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente,r.empresponsable.id," +
            "r.empcomercial.id, r.proyectopadre FROM Proyecto r WHERE (r.id IN (:idsProyectos)) AND r.unidadEjecucion.id " +
            "IN (:idDirector) AND (r.ffin >= :date OR (r.fgarantia >= :date AND r.fgarantia != null))")
    Page<Proyecto> findProyectosActivosBySeccionSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                        @Param("idDirector") List<Long> id, @Param("date") Date date,
                                                        @Param("pageable") Pageable pageable);

    //No se usa el método que llama a esta query
    @Query(value = "SELECT r.id,r.descripcion,r.finicio,r.ffin,r.fgarantia,r.estadopro,r.cliente, r.empresponsable.id," +
            "r.empcomercial.id, r.proyectopadre FROM Proyecto r WHERE ((( r.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyectopadre.id) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.finicio) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) )) AND ((r.empresponsable.id = :id OR r.empcomercial.id = :id)) " +
            "AND ((r.ffin>= :fechaIniPeriodo OR r.ffin IS NULL OR r.fgarantia >= :fechaIniPeriodo) " +
            "AND (r.estadopro.idEstadosProyecto = 3 OR r.estadopro.idEstadosProyecto = 4 OR r.estadopro.idEstadosProyecto = 6 OR r.estadopro.idEstadosProyecto = 7))) " +
            "OR (r.proyectopadre in(SELECT r.id FROM Proyecto p WHERE (r.empresponsable.id = :id " +
            "OR r.empcomercial.id = :id)) AND ((r.ffin>= :fechaIniPeriodo OR r.ffin IS NULL " +
            "OR r.fgarantia >= :fechaIniPeriodo) AND (r.estadopro.idEstadosProyecto = 3 OR r.estadopro.idEstadosProyecto = 4 OR r.estadopro.idEstadosProyecto = 6 " +
            "OR r.estadopro.idEstadosProyecto = 7) AND (r.id LIKE CONCAT('%',:query,'%') OR LOWER(r.descripcion) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.estadopro.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.cliente.descripcion) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.finicio) LIKE LOWER(CONCAT('%',:query,'%'))) ))" +
            "AND r.id NOT IN :idsProyectosFinal ")
    Page<Proyecto> searchActivosPLSinRentabilidad(@Param("query") String query, @Param("fechaIniPeriodo") Date fechaIni,
                                                  @Param("id") Long id, @Param("pageable") Pageable pageable,
                                                  @Param("idsProyectosFinal") List<Long> idsProyectosFinal);

    //No se usa El método que llama a esta query
    @Query(value = "SELECT p.id,p.descripcion,p.finicio,p.ffin,p.fgarantia,p.estadopro,p.cliente,p.empresponsable.id," +
            "p.empcomercial.id, p.proyectopadre FROM Proyecto p WHERE (( p.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER (p.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(p.proyectopadre.id) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(p.estadopro.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(p.cliente.descripcion) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.finicio) LIKE LOWER(CONCAT('%',:query,'%')) )) AND ((p.fgarantia >= :fechaIniPeriodo " +
            "AND p.fgarantia IS NOT NULL) " +
            "OR ((p.ffin>= :fechaIniPeriodo OR p.ffin IS NULL) AND (p.estadopro.idEstadosProyecto = 3 OR p.estadopro.idEstadosProyecto = 4 " +
            "OR p.estadopro.idEstadosProyecto = 6 OR p.estadopro.idEstadosProyecto = 7))) AND ( p.estadopro.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR p.estadopro.idEstadosProyecto = 10) AND p.id NOT IN :idsProyectosFinal")
    Page<Proyecto> searchAllActivosFiltradoSinRentabilidad(@Param("query") String query,
                                                           @Param("fechaIniPeriodo") Date fechaIni,
                                                           @Param("pageable") Pageable pageable,
                                                           @Param("idsProyectosFinal") List<Long> idsProyectosFinal);
    // No se usa el método que llama a esta query
    @Query(value = "SELECT r from RtEstadosRentabilidad r " +
            "where (r.proyecto.fgarantia >= CURDATE()  or " +
            "(r.proyecto.fgarantia is null and r.proyecto.ffin >= CURDATE()))")
    List<RtEstadosRentabilidad> proyectosRentabilidadGetActivos();
}