package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.EstadoRentabilidadDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;


@Repository
@Transactional
public interface RtEstadosRentabilidadRepository extends JpaRepository<RtEstadosRentabilidad,Integer> {

    //obtiene el estado de rentabiludad de un proyecto por su id
    @Query(value = "SELECT r from RtEstadosRentabilidad r where r.idProyecto = :idProyecto")
    RtEstadosRentabilidad getEstadosRentabilidadByIDProyecto(@Param("idProyecto") Integer idProyecto);


    //Da de alta o modifica un estado de rentabilidad
    @Modifying(clearAutomatically = true)
    @Query(value = "UPDATE RtEstadosRentabilidad er SET er.valorOferta = :valorOferta, " +
            "er.rentabilidadMinimaObjetivo = :rentMinObjetivo, er.rentabilidadInicial = :rentInicial, " +
            "er.rentabilidadActualFinal = :rentActualFinal, er.idCiaUsuarioModi = :idCiaUsuarioModi WHERE er.idProyecto = :idProyecto")
    void updateEstadosRent(@Param("idProyecto") Integer idProyecto,
                         @Param("valorOferta") BigDecimal valorOferta,
                         @Param("rentMinObjetivo") BigDecimal rentMinObjetivo,
                         @Param("rentInicial") BigDecimal rentInicial,
                         @Param("rentActualFinal") BigDecimal rentActualFinal,
                         @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM RT_ESTADOS_RENTABILIDAD WHERE idProyecto = :idProyecto")
    void deleteEstadosRentabilidad(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT r.valorOferta FROM RtEstadosRentabilidad r WHERE r.idProyecto = :idProyecto " +
            "AND r.valorOferta IS NOT NULL")
    BigDecimal getValorOfertaNotNull(@Param("idProyecto") Integer idProyecto);

    //Obtiene el valor oferta dado un proyecto
    @Query(value = "SELECT DISTINCT r.proyecto FROM RtEstadosRentabilidad r")
    List<PrProyectos> getProyectosRent();

    //Obtiene Rentabilidad Actual-Final de los hijos pasando el id del proyecto padre por parametro
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE r.proyecto.idProyectoPadre = :idPadre")
    List<RtEstadosRentabilidad> getRtEstadosRentHijos(@Param("idPadre") Integer idPadre);

    //Obtiene el valor oferta dado un proyecto
    @Query(value = "SELECT r.valorOferta FROM RtEstadosRentabilidad r WHERE r.idProyecto = :idProyecto")
    BigDecimal getValorOferta(@Param("idProyecto") Integer idProyecto);

    //Obtiene el valor oferta dado un proyecto
    @Query(value = "SELECT r.valorOferta FROM RtEstadosRentabilidad r WHERE r.idProyecto = :idProyecto")
    BigDecimal getValorOfertaPadre(@Param("idProyecto") Integer idProyecto);

    //Obtiene la rentabilidad inicial dado un proyecto
    @Query(value = "SELECT r.rentabilidadInicial FROM RtEstadosRentabilidad r WHERE r.idProyecto = :idProyecto")
    BigDecimal getRentabilidadInicialByIdProyecto(@Param("idProyecto") Integer idProyecto);

                                       /////////////// CONSULTAS DE RENTABILIDAD ///////////////////

    /**Consulta dinamica para ADMIN, dependiendo si estan presentes los parámetros los utlizará o no en la consulta al repositorio **/
    @Query(value="SELECT rt FROM RtEstadosRentabilidad rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin " +
            "AND ( :#{#idProyectos.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idProyectos)) " +
            "AND ( :#{#idUnidades.isEmpty()} = true OR rt.proyecto.idUnidadEjecucion IN (:idUnidades)) " +
            "AND ( :#{#idRTs.isEmpty()} = true OR rt.proyecto.idCiaRT IN (:idRTs)) " +
            "AND ( :#{#idRCs.isEmpty()} = true OR rt.proyecto.idCiaRC IN (:idRCs)) " +
            "AND ( :#{#idClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idClientes)) ")
    List<RtEstadosRentabilidad> getRentByDinamicQuery(@Param("fechaInicio") Date fechaInicio,
                                                                @Param("fechaFin") Date fechaFin,
                                                                @Param("idProyectos") List<Integer> idProyecto,
                                                                @Param("idUnidades") List<Integer> idsUnits,
                                                                @Param("idRTs") List<Integer> idsRT,
                                                                @Param("idRCs") List<Integer> idsRC,
                                                                @Param("idClientes") List<Integer> idsCliente);

    /**Consulta dinámica para Responsable Comercial **/
    @Query(value="SELECT rt FROM RtEstadosRentabilidad rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin " +
            "AND rt.proyecto.idCiaRC = :idCiaEmpleado " +
            "AND ( :#{#idsProjects.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idsProjects)) " +
            "AND ( :#{#idsClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idsClientes)) ")
    List<RtEstadosRentabilidad> getRentByRC(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                            @Param("idsProjects") List<Integer> idsProjects,
                                            @Param("idsClientes") List<Integer> idsClientes);

    /**Consulta dinámica para Responsable Técnico **/
    @Query(value="SELECT rt FROM RtEstadosRentabilidad rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin " +
            "AND rt.proyecto.idCiaRT = :idCiaEmpleado " +
            "AND ( :#{#idsProjects.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idsProjects)) " +
            "AND ( :#{#idsClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idsClientes)) ")
    List<RtEstadosRentabilidad> getRentByRT(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                            @Param("idsProjects") List<Integer> idsProjects,
                                            @Param("idsClientes") List<Integer> idsClientes);

    @Query(value = "SELECT r  " +
            "FROM RtEjecuciones r " +
            "WHERE r.idProyecto = :idProyecto " +
            "AND r.idTipoCalculoRentabilidad IN :idsTipoCalculoRentabilidad ")
    List<RtEjecuciones> findGastosByProyecto(@Param("idProyecto") int idProyecto,
                                             @Param("idsTipoCalculoRentabilidad") List<Integer> idsTipoCalculoRentabilidad);


/*
    //Comentario
    @Modifying
    @Query(value = "UPDATE RtEstadosRentabilidad r SET r.valorOferta= :valOfer," +
            "r.rentabilidadMinimaObjetivo= :rentMinObjetivo,r.rentabilidadInicial=:rentIni," +
            "r.rentabilidadActualFinal=:rentActualFinal,r.idCiaUsuarioModi=:idCiaUsuarioModi WHERE r.idProyecto = :idProyecto")
    void updateEstadosRent(@Param("idProyecto") long idProyecto, @Param("valOfer") BigDecimal valOfer,
                           @Param("rentMinObjetivo") BigDecimal rentMinObjetivo, @Param("rentIni") BigDecimal rentIni,
                           @Param("rentActualFinal") BigDecimal rentActualFinal, @Param("idCiaUsuarioModi") int idCiaUsuarioModi);

    // Obtiene la lista de estados de rentabilidad de todos los proyectos (incluido inactivos)
    @Query(value = "SELECT r.proyecto.idProyecto, r.proyecto.nombre, r.proyecto.fechaInicio, r.proyecto.fechaFin, " +
            "r.proyecto.fechaGarantia, r.proyecto.estadoproyecto, r.proyecto.cliente, r.proyecto.responsablePR.idCiaEmpleado, " +
            "r.proyecto.responsableCM.idCiaEmpleado, r.proyecto.idProyectoPadre, r.valorOferta, r.rentabilidadMinimaObjetivo, " +
            "r.rentabilidadInicial, r.rentabilidadActualFinal FROM RtEstadosRentabilidad r ")
    List<RtEstadosRentabilidad> proyectosRentabilidadGetAll();


    //Obtiene Rentabilidad Actual-Final de los hijos pasando el id del proyecto padre por parametro
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE r.proyecto.idProyectoPadre.idProyecto = :idPadre")
    List<RtEstadosRentabilidad> getRtEstadosRentHijos(@Param("idPadre") Integer idPadre);




    @Query(value = "SELECT r FROM RtEstadosRentabilidad r")
    List<RtEstadosRentabilidad> getEstadosRent();

    @Query(value = "SELECT r FROM RtEstadosRentabilidad r WHERE r.idProyecto IN :idsPadre")
    List<RtEstadosRentabilidad> getRtPadres(@Param("idsPadre") List<Integer> idsPadre);

    /////////////////////////////////////////////CONSULTAS\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\


    // Consulta común?
    @Query("SELECT r.proyecto.idProyecto,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin,r.proyecto.fechaGarantia," +
            "r.proyecto.estadoproyecto, r.proyecto.cliente, r.proyecto.responsablePR.idCiaEmpleado, r.proyecto.responsableCM.idCiaEmpleado," +
            "r.proyecto.idProyectoPadre, r.valorOferta, r.rentabilidadMinimaObjetivo, r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r " +
            "WHERE ((r.proyecto.fechaGarantia >= :fechaIniPeriodo AND r.proyecto.fechaGarantia IS NOT NULL) " +
            "OR ((r.proyecto.fechaFin>= :fechaIniPeriodo OR r.proyecto.fechaFin IS NULL) AND (r.proyecto.estadoproyecto.idEstadoProyecto = 3 " +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 4 OR r.proyecto.estadoproyecto.idEstadoProyecto = 6 OR r.proyecto.estadoproyecto.idEstadoProyecto = 7))) " +
            "AND ( r.proyecto.estadoproyecto.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO')" +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 10) ")
    Page<RtEstadosRentabilidad> findAllProyectosActivos(@Param("fechaIniPeriodo") Date fechaIni,
                                                        @Param("pageable") Pageable pageable);

    //
    @Query("SELECT p.idProyecto,p.nombre,p.fechaInicio,p.fechaFin,p.fechaGarantia,p.estadoproyecto,p.cliente,p.responsablePR.idCiaEmpleado," +
            "p.responsableCM.idCiaEmpleado, p.idProyectoPadre.idProyecto FROM PrProyectos p WHERE ((p.fechaGarantia >= :fechaIniPeriodo AND " +
            "p.fechaGarantia IS NOT NULL) OR ((p.fechaFin>= :fechaIniPeriodo OR p.fechaFin IS NULL) AND (p.estadoproyecto.idEstadoProyecto = 3 " +
            "OR p.estadoproyecto.idEstadoProyecto = 4 OR p.estadoproyecto.idEstadoProyecto = 6 OR p.estadoproyecto.idEstadoProyecto = 7))) AND ( p.estadoproyecto.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR p.estadoproyecto.idEstadoProyecto = 10) AND p.idProyecto NOT IN :idsProyectosFinal")
    Page<PrProyectos> findAllProyectosActivosSinRentabilidad(@Param("fechaIniPeriodo") Date fechaIni,
                                                          @Param("pageable") Pageable pageable,
                                                          @Param("idsProyectosFinal") List<Integer> idsProyectosFinal);


    //Comentario
    @Query("SELECT r.proyecto.idProyecto,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin,r.proyecto.fechaGarantia," +
            "r.proyecto.estadoproyecto,r.proyecto.cliente,r.proyecto.responsablePR.idCiaEmpleado,r.proyecto.responsableCM.idCiaEmpleado," +
            "r.proyecto.idProyecto,r.valorOferta,r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r ")
    Page<RtEstadosRentabilidad> findAllProyectosActivosNoActivos(@Param("pageable") Pageable pageable);

    @Query("SELECT r.idProyecto,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado,r.idProyectoPadre FROM PrProyectos r WHERE (r.idProyecto IN (:idsProyectos))")
    Page<PrProyectos> findAllProyectosActivosNoActivosSinRent(@Param("idsProyectos") List<Integer> idsProyectos,
                                                           @Param("pageable") Pageable pageable);


    // Comentario
    @Query(value = "SELECT r.proyecto.idProyecto,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin," +
            "r.proyecto.fechaGarantia,r.proyecto.estadoproyecto,r.proyecto.cliente,r.proyecto.responsablePR.idCiaEmpleado," +
            "r.proyecto.responsableCM.idCiaEmpleado,r.proyecto.idProyectoPadre,r.valorOferta,r.rentabilidadMinimaObjetivo," +
            "r.rentabilidadInicial,r.rentabilidadActualFinal FROM RtEstadosRentabilidad r " +
            "WHERE (((r.proyecto.fechaGarantia >= :fechaIniPeriodo AND r.proyecto.fechaGarantia IS NOT NULL)  " +
            "OR ((r.proyecto.fechaFin>= :fechaIniPeriodo OR r.proyecto.fechaFin IS NULL) AND (r.proyecto.estadoproyecto.idEstadoProyecto = 3 " +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 4 OR r.proyecto.estadoproyecto.idEstadoProyecto = 6 OR r.proyecto.estadoproyecto.idEstadoProyecto = 7)))  " +
            "AND (r.proyecto.fechaInicio IS NOT NULL ) AND (r.proyecto.responsablePR.idCiaEmpleado = :id " +
            "OR r.proyecto.responsableCM.idCiaEmpleado = :id) AND ( r.proyecto.estadoproyecto.nombre IN ('PROPUESTA','ACUERDO'," +
            "'CIERRE','PEDIDO')OR r.proyecto.estadoproyecto.idEstadoProyecto = 10))OR (r.proyecto.idProyectoPadre IN(SELECT r.proyecto.idProyecto " +
            "FROM PrProyectos p WHERE (((r.proyecto.fechaGarantia >= :fechaIniPeriodo AND r.proyecto.fechaGarantia IS NOT NULL) " +
            "OR ((r.proyecto.fechaFin>= :fechaIniPeriodo OR r.proyecto.fechaFin IS NULL) AND (r.proyecto.estadoproyecto.idEstadoProyecto = 3 " +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 4 OR r.proyecto.estadoproyecto.idEstadoProyecto = 6 OR r.proyecto.estadoproyecto.idEstadoProyecto = 7)))  " +
            "AND (r.proyecto.fechaInicio IS NOT NULL ) AND (r.proyecto.responsablePR.idCiaEmpleado = :id " +
            "OR r.proyecto.responsableCM.idCiaEmpleado = :id) AND ( r.proyecto.estadoproyecto.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.proyecto.estadoproyecto.idEstadoProyecto = 10))))  ")
    Page<RtEstadosRentabilidad> findProyectosActivosResp(@Param("fechaIniPeriodo") Date fechaIni,
                                                         @Param("id") Integer id, Pageable pageable);

    //
    @Query(value = "SELECT r.idProyecto,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente," +
            "r.responsablePR.idCiaEmpleado, r.responsableCM.idCiaEmpleado, r.idProyectoPadre FROM PrProyectos r " +
            "WHERE (((r.fechaGarantia >= :fechaIniPeriodo AND r.fechaGarantia IS NOT NULL)  " +
            "OR ((r.fechaFin>= :fechaIniPeriodo OR r.fechaFin IS NULL) AND (r.estadoproyecto.idEstadoProyecto = 3 OR r.estadoproyecto.idEstadoProyecto = 4 " +
            "OR r.estadoproyecto.idEstadoProyecto = 6 OR r.estadoproyecto.idEstadoProyecto = 7))) AND (r.fechaInicio IS NOT NULL ) " +
            "AND (r.responsablePR.idCiaEmpleado = :id OR r.responsableCM.idCiaEmpleado = :id) AND ( r.estadoproyecto.nombre IN " +
            "('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadoproyecto.idEstadoProyecto = 10)) OR (r.idProyectoPadre IN(  " +
            "SELECT r.idProyecto FROM PrProyectos pr WHERE (((r.fechaGarantia >= :fechaIniPeriodo AND r.fechaGarantia IS NOT NULL)  " +
            "OR ((r.fechaFin>= :fechaIniPeriodo OR r.fechaFin IS NULL) AND (r.estadoproyecto.idEstadoProyecto = 3 OR r.estadoproyecto.idEstadoProyecto = 4 " +
            "OR r.estadoproyecto.idEstadoProyecto = 6 OR r.estadoproyecto.idEstadoProyecto = 7))) AND (r.fechaInicio IS NOT NULL ) " +
            "AND (r.responsablePR.idCiaEmpleado = :id OR r.responsableCM.idCiaEmpleado = :id)  " +
            "AND ( r.estadoproyecto.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadoproyecto.idEstadoProyecto = 10))))  " +
            "AND r.idProyecto NOT IN :idsProyectosFinal")
    Page<PrProyectos> findProyectosActivosRespSinRentabilidad(@Param("fechaIniPeriodo") Date fechaIni, @Param("id") Integer id,
                                                           @Param("pageable") Pageable pageable,
                                                           @Param("idsProyectosFinal") List<Integer> idsProyectosFinal);

    //Comentario
    @Query(value = "SELECT r.idProyecto,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado, r.proyectopadre FROM PrProyectos r WHERE (r.id IN (:idsProyectos)) " +
            "AND (((r.fechaGarantia >= :fechaIniPeriodo AND r.fechaGarantia IS NOT NULL) OR ((r.fechaFin>= :fechaIniPeriodo " +
            "OR r.fechaFin IS NULL) AND (r.estadoproyecto.idEstadoProyecto = 3 OR r.estadoproyecto.idEstadoProyecto = 4 OR r.estadoproyecto.idEstadoProyecto = 6 " +
            "OR r.estadoproyecto.idEstadoProyecto=7))) AND (r.fechaInicio IS NOT NULL ) AND (r.responsablePR.idCiaEmpleado=:id OR r.responsableCM.idCiaEmpleado=:id)" +
            "AND ( r.estadoproyecto.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadoproyecto.idEstadoProyecto = 10))  ")
    Page<PrProyectos> findProyectosActivosRespSinRent(@Param("idsProyectos") List<Integer> idsProyectos,
                                                          @Param("fechaIniPeriodo") Date fechaIni,
                                                          @Param("id") Long id, Pageable pageable);

    //Revisar esta query
    @Query("SELECT r.proyecto.id,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin,r.proyecto.fechaGarantia," +
            "r.proyecto.estadoproyecto, r.proyecto.cliente, r.proyecto.responsablePR.idCiaEmpleado, r.proyecto.responsableCM.idCiaEmpleado," +
            "r.proyecto.proyectopadre,r.valorOferta,r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE r.proyecto.unidadEjecucion.id IN(:idDirector)" +
            "AND (r.proyecto.fechaFin >= :date OR (r.proyecto.fechaGarantia >= :date AND r.proyecto.fechaGarantia != null))")
    Page<RtEstadosRentabilidad> findProyectosActivosBySeccion(@Param("idDirector") List<Long> id,
                                                              @Param("date") Date date,
                                                              @Param("pageable") Pageable pageable);

    //
    @Query("SELECT r.id, r.nombre, r.fechaInicio, r.fechaFin, r.fechaGarantia, r.estadoproyecto, r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado, r.proyectopadre FROM Proyecto r WHERE r.unidadEjecucion.id IN (:idDirector) " +
            "AND (r.fechaFin >= :date OR (r.fechaGarantia >= :date AND r.fechaGarantia != null))AND r.id NOT IN :idsProyectosFinal")
    Page<PrProyectos> findProyectosActivosBySeccionSinRentabilidad(@Param("idDirector") List<Long> id,
                                                                @Param("date") Date date,
                                                                @Param("pageable") Pageable pageable,
                                                                @Param("idsProyectosFinal") List<Long> idsProyectosFinal);


    //Selecciona los proyectos activos role Admin
    @Query(value = "SELECT r.proyecto.idProyecto,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin,r.proyecto.fechaGarantia," +
            "r.proyecto.estadoproyecto,r.proyecto.cliente,r.proyecto.responsablePR.idCiaEmpleado,r.proyecto.responsableCM.idCiaEmpleado," +
            "r.proyecto.proyectopadre,r.valorOferta, r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r " +
            "WHERE (( r.proyecto.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.proyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND ((r.proyecto.fechaGarantia >= :fechaIniPeriodo AND r.proyecto.fechaGarantia IS NOT NULL) " +
            "OR ((r.proyecto.fechaFin>= :fechaIniPeriodo OR r.proyecto.fechaFin IS NULL) " +
            "AND (r.proyecto.estadoproyecto.idEstadoProyecto = 3 OR r.proyecto.estadoproyecto.idEstadoProyecto = 4 OR r.proyecto.estadoproyecto.idEstadoProyecto = 6 " +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 7))) " +
            "AND ( r.proyecto.estadoproyecto.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') " +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 10) ")
    Page<RtEstadosRentabilidad> searchAllActivosFiltrado(@Param("query") String query,
                                                         @Param("fechaIniPeriodo") Date fechaIni, Pageable pageable);

    //Comentario
    @Query(value = "SELECT r.idProyecto,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado,r.proyectopadre FROM PrProyectos r WHERE (r.id IN (:idsProyectos)) AND ((r.id LIKE CONCAT" +
            "('%',:query,'%') OR LOWER(r.nombre) LIKE LOWER(CONCAT('%',:query,'%'))OR LOWER(r.proyectopadre.id) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.fechaInicio) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) )) AND ((r.fechaGarantia >= :fechaIniPeriodo AND r.fechaGarantia IS NOT NULL) " +
            "OR ((r.fechaFin>= :fechaIniPeriodo OR r.fechaFin IS NULL) AND (r.estadoproyecto.idEstadoProyecto = 3 OR r.estadoproyecto.idEstadoProyecto = 4 " +
            "OR r.estadoproyecto.idEstadoProyecto = 6 OR r.estadoproyecto.idEstadoProyecto = 7))) AND ( r.estadoproyecto.nombre IN " +
            "('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadoproyecto.idEstadoProyecto = 10) ")
    Page<PrProyectos> searchAllActivosFiltradoSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                   @Param("query") String query,
                                                   @Param("fechaIniPeriodo") Date fechaIni, Pageable pageable);



    //busca todos los proyectos activos de un pl, validador o responsable tecnico que coincidan con una query
    @Query(value = "SELECT r.proyecto.idProyecto,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin," +
            "r.proyecto.fechaGarantia,r.proyecto.estadoproyecto,r.proyecto.cliente,r.proyecto.responsablePR.idCiaEmpleado," +
            "r.proyecto.responsableCM.idCiaEmpleado,r.proyecto.proyectopadre,r.valorOferta,r.rentabilidadMinimaObjetivo," +
            "r.rentabilidadInicial,r.rentabilidadActualFinal FROM RtEstadosRentabilidad r " +
            "WHERE ((( r.proyecto.idProyecto LIKE CONCAT('%',:query,'%') OR LOWER(r.proyecto.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.idProyectoPadre.idProyecto) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.estadoproyecto.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.cliente.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.fechaInicio) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) )) AND ((r.proyecto.responsablePR.idCiaEmpleado = :id " +
            "OR r.proyecto.responsableCM.idCiaEmpleado=:id)) AND ((r.proyecto.fechaFin>= :fechaIniPeriodo OR r.proyecto.fechaFin IS NULL " +
            "OR r.proyecto.fechaGarantia >= :fechaIniPeriodo) AND (r.proyecto.estadoproyecto.idEstadoProyecto=3 OR r.proyecto.estadoproyecto.idEstadoProyecto=4" +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 6 OR r.proyecto.estadoproyecto.idEstadoProyecto = 7))) OR (r.proyecto.idProyectoPadre in" +
            "(SELECT r.proyecto.idProyecto FROM PrProyectos p WHERE (r.proyecto.responsablePR.idCiaEmpleado = :id " +
            "OR r.proyecto.responsableCM.idCiaEmpleado=:id)) AND ((r.proyecto.fechaFin>= :fechaIniPeriodo OR r.proyecto.fechaFin IS NULL " +
            "OR r.proyecto.fechaGarantia >= :fechaIniPeriodo) AND (r.proyecto.estadoproyecto.idEstadoProyecto=3 OR r.proyecto.estadoproyecto.idEstadoProyecto=4" +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto=6 OR r.proyecto.estadoproyecto.idEstadoProyecto=7)AND (r.proyecto.id LIKE CONCAT('%',:query,'%')" +
            "OR LOWER(r.proyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.idProyectoPadre.idProyecto) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%'))) )) ")
    Page<RtEstadosRentabilidad> searchActivosPL(@Param("query") String query,
                                                @Param("fechaIniPeriodo") Date fechaIni, @Param("id") Long id,
                                                @Param("pageable") Pageable pageable);

    //Comentario
    @Query(value = "SELECT r.idProyecto, r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado, r.proyectopadre FROM PrProyectos r WHERE (r.id IN (:idsProyectos)) AND ((( r.id " +
            "LIKE CONCAT('%',:query,'%') OR LOWER(r.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.estadoproyecto.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) ))AND ((r.responsablePR.idCiaEmpleado = :id " +
            "OR r.responsableCM.idCiaEmpleado = :id)) AND ((r.fechaFin>= :fechaIniPeriodo OR r.fechaFin IS NULL " +
            "OR r.fechaGarantia >= :fechaIniPeriodo) AND (r.estadoproyecto.idEstadoProyecto = 3 OR r.estadoproyecto.idEstadoProyecto = 4 OR r.estadoproyecto.idEstadoProyecto = 6 " +
            "OR r.estadoproyecto.idEstadoProyecto = 7))) ")
    Page<PrProyectos> searchActivosPLSinRent(@Param("idsProyectos") List<Integer> idsProyectos,
                                          @Param("query") String query, @Param("fechaIniPeriodo") Date fechaIni,
                                          @Param("id") Long id, @Param("pageable") Pageable pageable);


    //Busca todos los proyectos activos de una unidadEjecucion y que coincidan con una query
    @Query(value = "SELECT r.proyecto.idProyecto,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin,r.proyecto.fechaGarantia," +
            "r.proyecto.estadoproyecto, r.proyecto.cliente, r.proyecto.responsablePR.idCiaEmpleado, r.proyecto.responsableCM.idCiaEmpleado, " +
            "r.proyecto.proyectopadre,r.valorOferta,r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE (( r.proyecto.id LIKE CONCAT" +
            "('%',:query,'%') OR LOWER(r.proyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER" +
            "(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%'))OR LOWER(r.proyecto.estadoproyecto.nombre)" +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.cliente.nombre) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) )) AND " +
            "(((r.proyecto.fechaGarantia >= :fechaIniPeriodo AND r.proyecto.fechaGarantia IS NOT NULL) OR " +
            "((r.proyecto.fechaFin>= :fechaIniPeriodo OR r.proyecto.fechaFin IS NULL) AND (r.proyecto.estadoproyecto.idEstadoProyecto = 3 " +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 4 OR r.proyecto.estadoproyecto.idEstadoProyecto = 6 OR r.proyecto.estadoproyecto.idEstadoProyecto = 7))) " +
            "AND ( r.proyecto.estadoproyecto.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO')" +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 10)) AND r.proyecto.unidadEjecucion.id IN ( :id )")
    Page<RtEstadosRentabilidad> searchAllActivosSeccion(@Param("query") String query,
                                                        @Param("fechaIniPeriodo") Date fechaIni,
                                                        @Param("id") List<Long> id, Pageable pageable);

    //
    @Query(value = "SELECT r.idProyecto,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado, r.proyectopadre FROM PrProyectos r WHERE (r.id IN (:idsProyectos)) AND (( r.id " +
            "LIKE CONCAT('%',:query,'%') OR LOWER(r.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER" +
            "(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.estadoproyecto.nombre)" +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) )) AND (((r.fechaGarantia >= :fechaIniPeriodo " +
            "AND r.fechaGarantia IS NOT NULL) OR ((r.fechaFin>= :fechaIniPeriodo OR r.fechaFin IS NULL) AND " +
            "(r.estadoproyecto.idEstadoProyecto = 3 OR r.estadoproyecto.idEstadoProyecto = 4 OR r.estadoproyecto.idEstadoProyecto = 6 OR r.estadoproyecto.idEstadoProyecto = 7))) " +
            "AND ( r.estadoproyecto.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadoproyecto.idEstadoProyecto = 10))" +
            "AND r.unidadEjecucion.id IN ( :id )")
    Page<PrProyectos> searchAllActivosSeccionSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                  @Param("query") String query, @Param("fechaIniPeriodo") Date fechaIni,
                                                  @Param("id") List<Long> id, Pageable pageable);

    // busca todos los proyectos de un jefe de proyecto
    @Query("SELECT r FROM RtEstadosRentabilidad r WHERE r.proyecto.responsablePR.idCiaEmpleado = :id " +
            "OR r.proyecto.responsableCM.idCiaEmpleado = :id")
    Page<RtEstadosRentabilidad> findProyectosJefeProyectofiltro(@Param("id") Long id,
                                                                @Param("pageable") Pageable pageable);

    @Query("SELECT r FROM PrProyectos r WHERE (r.idProyecto IN (:idsProyectos)) AND r.responsablePR.idCiaEmpleado = :id " +
            "OR r.responsableCM.idCiaEmpleado = :id")
    Page<PrProyectos> findProyectosJefeProyectofiltroSinRent(@Param("idsProyectos") List<Integer> idsProyectos,
                                                          @Param("id") Long id, @Param("pageable") Pageable pageable);


    // busca todos los proyectos de una o varias unidades de ejecucion
    @Query("SELECT r FROM RtEstadosRentabilidad r WHERE r.proyecto.unidadEjecucion.id IN (:idUnidadEjecucion)")
    public Page<RtEstadosRentabilidad> findProyectosBySeccion(@Param("idUnidadEjecucion") List<Long> id,
                                                              @Param("pageable") Pageable pageable);

    @Query("SELECT r FROM PrProyectos r WHERE (r.idProyecto IN (:idsProyectos)) AND r.unidadEjecucion.id IN (:idUnidadEjecucion)")
    Page<PrProyectos> findProyectosBySeccionSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                 @Param("idUnidadEjecucion") List<Long> id, @Param("pageable") Pageable pageable);

    //Metodo utilizado para obtener los proyectos de los que alguien es responsable
    @Query("SELECT r FROM RtEstadosRentabilidad r WHERE (r.proyecto.responsablePR.idCiaEmpleado = :id " +
            "OR r.proyecto.responsableCM.idCiaEmpleado = :id) OR (r.proyecto.proyectopadre in(SELECT r.proyecto.id FROM Proyecto p " +
            "WHERE (r.proyecto.responsablePR.idCiaEmpleado = :id OR r.proyecto.responsableCM.idCiaEmpleado = :id)))")
    Page<RtEstadosRentabilidad> findProyectosResponsableProyectos(@Param("id") Long id,
                                                                  @Param("pageable") Pageable pageable);

    @Query("SELECT r.id,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado, r.proyectopadre FROM Proyecto r WHERE (r.id IN (:idsProyectos))" +
            "AND (r.responsablePR.idCiaEmpleado = :id OR r.responsableCM.idCiaEmpleado = :id) ")
    Page<PrProyectos> findProyectosResponsableProyectosSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                            @Param("id") Long id, @Param("pageable") Pageable pageable);

    //Query que devuelve los proyectos por id, nombre, proyecto padre, estado, cliente y fecha
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE r.proyecto.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.proyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%'))" +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%'))")
    Page<RtEstadosRentabilidad> searchAll(@Param("query") String query, @Param("pageable") Pageable pageable);

    //
    @Query(value = "SELECT r FROM PrProyectos r " +
            "WHERE (r.id IN (:idsProyectos)) AND r.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.nombre) LIKE LOWER(CONCAT('%',:query,'%'))" +
            "OR LOWER(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%'))")
    Page<PrProyectos> searchAllSinRent(@Param("idsProyectos") List<Long> idsProyectos, @Param("query") String query,
                                    @Param("pageable") Pageable pageable);


    //busca todos los proyectos activos de un pl, validador o responsable tecnico que coincidan con una query
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE (( r.proyecto.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.proyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND ((r.proyecto.responsablePR.idCiaEmpleado = :id " +
            "OR r.proyecto.responsableCM.idCiaEmpleado = :id))")
    Page<RtEstadosRentabilidad> searchProyectosPL(@Param("query") String query, @Param("id") Long id, Pageable pageable);

    @Query(value = "SELECT r FROM PrProyectos r " +
            "WHERE (r.id IN (:idsProyectos)) AND (( r.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND ((r.responsablePR.idCiaEmpleado = :id " +
            "OR r.responsableCM.idCiaEmpleado = :id))")
    Page<PrProyectos> searchProyectosPLSinRent(@Param("idsProyectos") List<Long> idsProyectos, @Param("query") String query,
                                            @Param("id") Long id, Pageable pageable);

    //busca todos los proyectos de una unidadEjecucion que coincidan con una query
    @Query(value = "SELECT r FROM Proyecto r " +
            "WHERE (r.id IN (:idsProyectos)) AND (( r.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND r.unidadEjecucion.id IN ( :id )")
    Page<PrProyectos> searchAllSeccionSinRent(@Param("idsProyectos") List<Long> idsProyectos, @Param("query") String query,
                                           @Param("id") List<Long> id, Pageable pageable);


    //Comentario
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE (( r.proyecto.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.proyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) )) " +
            "AND r.proyecto.unidadEjecucion.id IN ( :id )")
    Page<RtEstadosRentabilidad> searchAllSeccion(@Param("query") String query,
                                                 @Param("id") List<Long> id, Pageable pageable);


    //Query que devuelve los proyectos por id o nombre para los empleados con rol responsable, comercial, validador o director de proyecto.
    @Query(value = "SELECT r FROM RtEstadosRentabilidad r " +
            "WHERE (( r.proyecto.id LIKE CONCAT('%',:query,'%') OR LOWER(r.proyecto.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) ) AND (r.proyecto.responsablePR.idCiaEmpleado = :id " +
            "OR r.proyecto.responsableCM.idCiaEmpleado = :id OR r.proyecto.proyectopadre.id IN (SELECT pr FROM Proyecto pr " +
            "WHERE pr.responsablePR.idCiaEmpleado = :id OR pr.responsableCM.idCiaEmpleado = :id AND ( pr.estadoproyecto.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO','PERDIDA') OR pr.estadoproyecto.idEstadoProyecto = 351 ) ) " +
            "AND ( r.proyecto.estadoproyecto.nombre IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO','PERDIDA') " +
            "OR r.proyecto.estadoproyecto.idEstadoProyecto = 351 ))) OR (r.proyecto.proyectopadre.id in(SELECT r.proyecto.id " +
            "FROM Proyecto p WHERE (r.proyecto.responsablePR.idCiaEmpleado = :id OR r.proyecto.responsableCM.idCiaEmpleado = :id) " +
            "AND (r.proyecto.id LIKE CONCAT('%',:query,'%') OR LOWER(r.proyecto.nombre) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.proyecto.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyecto.fechaInicio) " +
            "LIKE LOWER(CONCAT('%',:query,'%'))) )) ")
    Page<RtEstadosRentabilidad> search(@Param("query") String query, @Param("id") Long id,
                                       @Param("pageable") Pageable pageable);

    @Query(value = "SELECT p FROM PrProyectos p " +
            "WHERE (p.id IN (:idsProyectos)) AND (( p.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(p.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.proyectopadre.id) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) ) " +
            "AND (  p.responsablePR.idCiaEmpleado = :id " +
            "OR p.responsableCM.idCiaEmpleado = :id)) ")
    Page<PrProyectos> searchSinRent(@Param("idsProyectos") List<Long> idsProyectos, @Param("query") String query,
                                 @Param("id") Long id, @Param("pageable") Pageable pageable);

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////// CONSULTAS RENTABILIDAD ADMIN ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////


    //Crea una lista de proyectos filtrando por fecha role Admin
    @Query(value = "SELECT r.proyecto.id,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin,r.proyecto.fechaGarantia," +
            "r.proyecto.estadoproyecto,r.proyecto.cliente,r.proyecto.responsablePR.idCiaEmpleado,r.proyecto.responsableCM.idCiaEmpleado," +
            "r.proyecto.proyectopadre, r.valorOferta, r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE ((r.proyecto.fechaInicio<= :fechaFin " +
            "AND r.proyecto.fechaFin>= :fechaIni) AND (r.proyecto.unidadEjecucion.id IN (:idsSeccion)) AND (r.proyecto.id " +
            "IN (:idsProyectos)) AND (r.proyecto.responsablePR.idCiaEmpleado IN (:idsResponsablesTecnicos)) " +
            "AND (r.proyecto.responsableCM.idCiaEmpleado IN (:idsResponsablesComercial)) AND (r.proyecto.cliente.id " +
            "IN (:idsClientes)) )")
    List<RtEstadosRentabilidad> getRentabilidadAdminAllFiltro(@Param("fechaIni") Date fechaInicio,
                                                              @Param("fechaFin") Date fechaFin,
                                                              @Param("idsSeccion") List<Long> idsSeccion,
                                                              @Param("idsProyectos") List<Long> idsProyectos,
                                                              @Param("idsResponsablesTecnicos")
                                                                      List<Long> idsResponsablesTecnicos,
                                                              @Param("idsResponsablesComercial")
                                                                      List<Long> idsResponsablesComercial,
                                                              @Param("idsClientes") List<Long> idsClientes);

    // Obtiene todos los proyectos con rentabilidad filtrados por fecha role Admin
    @Query(value = "SELECT r.proyecto.id,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin,r.proyecto.fechaGarantia," +
            "r.proyecto.estadoproyecto,r.proyecto.cliente, r.proyecto.responsablePR.idCiaEmpleado, r.proyecto.responsableCM.idCiaEmpleado," +
            "r.proyecto.proyectopadre, r.valorOferta, r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE ((r.proyecto.fechaInicio<= :fechaFin " +
            "AND r.proyecto.fechaFin>= :fechaIni)AND (r.proyecto.unidadEjecucion.id IN (:idsSeccion)) " +
            "AND (r.proyecto.id IN (:idsProyectos)) AND (r.proyecto.responsablePR.idCiaEmpleado IN (:idsResponsablesTecnicos)) " +
            "AND (r.proyecto.responsableCM.idCiaEmpleado IN (:idsResponsablesComercial)) AND (r.proyecto.cliente.id " +
            "IN (:idsClientes)) )")
    Page<RtEstadosRentabilidad> getRentabilidadAdminAllFiltros(@Param("fechaIni") Date fechaInicio,
                                                               @Param("fechaFin") Date fechaFin,
                                                               @Param("idsSeccion") List<Long> idsSeccion,
                                                               @Param("idsProyectos") List<Long> idsProyectos,
                                                               @Param("idsResponsablesTecnicos")
                                                                       List<Long> idsResponsablesTecnicos,
                                                               @Param("idsResponsablesComercial")
                                                                       List<Long> idsResponsablesComercial,
                                                               @Param("idsClientes") List<Long> idsClientes,
                                                               @Param("pageable") Pageable pageable);

    //Obtiene todos los proyectos con renntabilidad role Admin
    @Query(value = "SELECT r.proyecto.id,r.proyecto.nombre,r.proyecto.fechaInicio,r.proyecto.fechaFin,r.proyecto.fechaGarantia," +
            "r.proyecto.estadoproyecto,r.proyecto.cliente,r.proyecto.responsablePR.idCiaEmpleado,r.proyecto.responsableCM.idCiaEmpleado," +
            "r.proyecto.proyectopadre, r.valorOferta,r.rentabilidadMinimaObjetivo,r.rentabilidadInicial," +
            "r.rentabilidadActualFinal FROM RtEstadosRentabilidad r WHERE ((r.proyecto.unidadEjecucion.id " +
            "IN (:idsSeccion))AND (r.proyecto.id IN (:idsProyectos))AND (r.proyecto.responsablePR.idCiaEmpleado " +
            "IN (:idsResponsablesTecnicos)) AND (r.proyecto.responsableCM.idCiaEmpleado IN (:idsResponsablesComercial)) " +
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
    @Query(value = "SELECT r.id,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente, r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado, r.proyectopadre FROM PrProyectos r WHERE ((r.fechaInicio<= :fechaFin AND r.fechaFin>= :fechaIni)" +
            "AND (r.unidadEjecucion.id IN (:idsSeccion)) AND (r.id IN (:idsProyectos)) AND (r.responsablePR.idCiaEmpleado " +
            "IN (:idsResponsablesTecnicos)) AND (r.responsableCM.idCiaEmpleado IN (:idsResponsablesComercial)) AND (r.cliente.id " +
            "IN (:idsClientes)) )")
    Page<PrProyectos> getSinRentabilidadAdminAllFiltros(@Param("fechaIni") Date fechaInicio, @Param("fechaFin") Date fechaFin,
                                                     @Param("idsSeccion") List<Long> idsSeccion,
                                                     @Param("idsProyectos") List<Long> idsProyectos,
                                                     @Param("idsResponsablesTecnicos")
                                                             List<Long> idsResponsablesTecnicos,
                                                     @Param("idsResponsablesComercial")
                                                             List<Long> idsResponsablesComercial,
                                                     @Param("idsClientes") List<Long> idsClientes,
                                                     @Param("pageable") Pageable pageable);

    //Obtiene todos los proyectos sin rentabilidad role Admin
    @Query(value = "SELECT r.idProyecto,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado,r.idProyectoPadre FROM PrProyectos r WHERE ((r.unidadEjecucion.idUnidadEjecucion IN (:idsSeccion)) " +
            "AND (r.idProyecto IN (:idsProyectos)) AND (r.responsablePR.idCiaEmpleado IN (:idsResponsablesTecnicos)) " +
            "AND (r.responsableCM.idCiaEmpleado IN (:idsResponsablesComercial))AND (r.cliente.idCliente IN (:idsClientes)) )")
    Page<PrProyectos> getSinRentabilidadAdminTodosAllFiltros(@Param("idsSeccion") List<Integer> idsSeccion,
                                                          @Param("idsProyectos") List<Integer> idsProyectos,
                                                          @Param("idsResponsablesTecnicos")
                                                                  List<Integer> idsResponsablesTecnicos,
                                                          @Param("idsResponsablesComercial")
                                                                  List<Integer> idsResponsablesComercial,
                                                          @Param("idsClientes") List<Integer> idsClientes,
                                                          @Param("pageable") Pageable pageable);


////////////////////////////////////CONSULTAS sin uso?\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    //Esta query no es usable
    @Query(value = "SELECT p.id FROM RtEstadosRentabilidad p")
    public List<Long> findAllIdsProyectoRent();


    //No se usa el método que llama a esta query
    @Query("SELECT r.id,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado FROM PrProyectos r WHERE (r.id IN (:idsProyectos)) AND ((r.fechaGarantia >= :fechaIniPeriodo " +
            "AND r.fechaGarantia IS NOT NULL) OR ((r.fechaFin>= :fechaIniPeriodo OR r.fechaFin IS NULL) AND (r.estadoproyecto.idEstadoProyecto = 3 " +
            "OR r.estadoproyecto.idEstadoProyecto = 4 OR r.estadoproyecto.idEstadoProyecto = 6 OR r.estadoproyecto.idEstadoProyecto = 7))) AND ( r.estadoproyecto.nombre IN " +
            "('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadoproyecto.idEstadoProyecto = 10) ")
    Page<PrProyectos> findAllProyectosActivosSinRent(@Param("idsProyectos") List<Long> idsProyectos,
                                                  @Param("fechaIniPeriodo") Date fechaIni,
                                                  @Param("pageable") Pageable pageable);

    //No se usa el método que llama a esta query
    @Query(value = "SELECT r.idPrProyectos,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado, r.PrProyectospadre FROM PrProyectos r WHERE (( r.id LIKE CONCAT('%',:query,'%') OR LOWER" +
            "(r.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.proyectopadre.id) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.fechaInicio) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) )) AND (((r.fechaGarantia >= :fechaIniPeriodo AND r.fechaGarantia IS NOT NULL) OR " +
            "((r.fechaFin>= :fechaIniPeriodo OR r.fechaFin IS NULL) AND (r.estadoproyecto.idEstadoProyecto = 3 OR r.estadoproyecto.idEstadoProyecto = 4 " +
            "OR r.estadoproyecto.idEstadoProyecto = 6 OR r.estadoproyecto.idEstadoProyecto = 7))) AND ( r.estadoproyecto.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR r.estadoproyecto.idEstadoProyecto = 10)) AND r.unidadEjecucion.id IN ( :id )" +
            "AND r.id NOT IN :idsProyectosFinal")
    Page<PrProyectos> searchAllActivosSeccionSinRentabilidad(@Param("query") String query,
                                                          @Param("fechaIniPeriodo") Date fechaIni,
                                                          @Param("id") List<Integer> id,
                                                          @Param("pageable") Pageable pageable,
                                                          @Param("idsProyectosFinal") List<Integer> idsProyectosFinal);

    //No se usa el método que la llama
    @Query("SELECT r.idProyecto,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente,r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado, r.idProyectoPadre FROM PrProyectos r WHERE (r.idProyecto IN (:idsProyectos)) AND r.unidadEjecucion.idUnidadEjecucion " +
            "IN (:idDirector) AND (r.fechaFin >= :date OR (r.fechaGarantia >= :date AND r.fechaGarantia != null))")
    Page<PrProyectos> findProyectosActivosBySeccionSinRent(@Param("idsProyectos") List<Integer> idsProyectos,
                                                        @Param("idDirector") List<Integer> id, @Param("date") Date date,
                                                        @Param("pageable") Pageable pageable);

    //No se usa el método que llama a esta query
    @Query(value = "SELECT r.idProyecto,r.nombre,r.fechaInicio,r.fechaFin,r.fechaGarantia,r.estadoproyecto,r.cliente, r.responsablePR.idCiaEmpleado," +
            "r.responsableCM.idCiaEmpleado, r.idProyectoPadre FROM PrProyectos r WHERE ((( r.idProyecto LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(r.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.idProyectoPadre.idProyecto) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.fechaInicio) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) )) AND ((r.responsablePR.idCiaEmpleado = :id OR r.responsableCM.idCiaEmpleado = :id)) " +
            "AND ((r.fechaFin>= :fechaIniPeriodo OR r.fechaFin IS NULL OR r.fechaGarantia >= :fechaIniPeriodo) " +
            "AND (r.estadoproyecto.idEstadoProyecto = 3 OR r.estadoproyecto.idEstadoProyecto = 4 OR r.estadoproyecto.idEstadoProyecto = 6 " +
            "OR r.estadoproyecto.idEstadoProyecto = 7))) " +
            "OR (r.idProyectoPadre in(SELECT r.idProyecto FROM PrProyectos p WHERE (r.responsablePR.idCiaEmpleado = :id " +
            "OR r.responsableCM.idCiaEmpleado = :id)) AND ((r.fechaFin>= :fechaIniPeriodo OR r.fechaFin IS NULL " +
            "OR r.fechaGarantia >= :fechaIniPeriodo) AND (r.estadoproyecto.idEstadoProyecto = 3 OR r.estadoproyecto.idEstadoProyecto = 4 " +
            "OR r.estadoproyecto.idEstadoProyecto = 6 " +
            "OR r.estadoproyecto.idEstadoProyecto = 7) AND (r.idProyecto LIKE CONCAT('%',:query,'%') OR LOWER(r.nombre) LIKE LOWER" +
            "(CONCAT('%',:query,'%')) OR LOWER(r.idProyectoPadre.idProyecto) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(r.estadoproyecto.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.cliente.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(r.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%'))) ))" +
            "AND r.idProyecto NOT IN :idsProyectosFinal ")
    Page<PrProyectos> searchActivosPLSinRentabilidad(@Param("query") String query, @Param("fechaIniPeriodo") Date fechaIni,
                                                  @Param("id") Integer id, @Param("pageable") Pageable pageable,
                                                  @Param("idsProyectosFinal") List<Integer> idsProyectosFinal);

    //No se usa El método que llama a esta query
    @Query(value = "SELECT p.idProyecto,p.nombre,p.fechaInicio,p.fechaFin,p.fechaGarantia,p.estadoproyecto,p.cliente,p.responsablePR.idCiaEmpleado," +
            "p.responsableCM.idCiaEmpleado, p.idProyectoPadre FROM PrProyectos p WHERE (( p.idProyecto LIKE CONCAT('%',:query,'%') " +
            "OR LOWER (p.nombre) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(p.idProyectoPadre.idProyecto) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(p.estadoproyecto.nombre) " +
            "LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(p.cliente.nombre) LIKE LOWER(CONCAT('%',:query,'%')) " +
            "OR LOWER(p.fechaInicio) LIKE LOWER(CONCAT('%',:query,'%')) )) AND ((p.fechaGarantia >= :fechaIniPeriodo " +
            "AND p.fechaGarantia IS NOT NULL) " +
            "OR ((p.fechaFin>= :fechaIniPeriodo OR p.fechaFin IS NULL) AND (p.estadoproyecto.idEstadoProyecto = 3 OR p.estadoproyecto.idEstadoProyecto = 4 " +
            "OR p.estadoproyecto.idEstadoProyecto = 6 OR p.estadoproyecto.idEstadoProyecto = 7))) AND ( p.estadoproyecto.nombre " +
            "IN ('PROPUESTA','ACUERDO','CIERRE','PEDIDO') OR p.estadoproyecto.idEstadoProyecto = 10) AND p.id NOT IN :idsProyectosFinal")
    Page<PrProyectos> searchAllActivosFiltradoSinRentabilidad(@Param("query") String query,
                                                           @Param("fechaIniPeriodo") Date fechaIni,
                                                           @Param("pageable") Pageable pageable,
                                                           @Param("idsProyectosFinal") List<Integer> idsProyectosFinal);
    // No se usa el método que llama a esta query
    @Query(value = "SELECT r from RtEstadosRentabilidad r " +
            "where (r.proyecto.fechaGarantia >= current_date  or " +
            "(r.proyecto.fechaGarantia is null and r.proyecto.fechaFin >= current_date ))")
    List<RtEstadosRentabilidad> proyectosRentabilidadGetActivos();

 */
}
