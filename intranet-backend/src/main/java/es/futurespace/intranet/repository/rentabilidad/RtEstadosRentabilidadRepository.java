package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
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
public interface RtEstadosRentabilidadRepository extends JpaRepository<RtEstadosRentabilidad, Integer> {

    //obtiene el estado de rentabiludad de un proyecto por su id
    @Query(value = "SELECT r from RtEstadosRentabilidad r where r.idProyecto = :idProyecto")
    RtEstadosRentabilidad getEstadosRentabilidadByIDProyecto(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT r from RtEstadosRentabilidad r where r.idProyecto = :idProyecto")
    <T> T getEstadosRentabilidadByIDProyecto(@Param("idProyecto") Integer idProyecto, Class<T> type);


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
    Double getValorOferta(@Param("idProyecto") Integer idProyecto);

    /////////////// CONSULTAS DE RENTABILIDAD ///////////////////

    /**
     * Consulta dinamica para ADMIN, dependiendo si estan presentes los parámetros los utlizará o no en la consulta al repositorio
     **/
    @Query(value = "SELECT rt FROM RtEstadosRentabilidad rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin " +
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

    /**
     * Consulta dinámica para Responsable Comercial
     **/
    @Query(value = "SELECT rt FROM RtEstadosRentabilidad rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin " +
            "AND rt.proyecto.idCiaRC = :idCiaEmpleado " +
            "AND ( :#{#idsProjects.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idsProjects)) " +
            "AND ( :#{#idsClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idsClientes)) ")
    List<RtEstadosRentabilidad> getRentByRC(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                            @Param("idsProjects") List<Integer> idsProjects,
                                            @Param("idsClientes") List<Integer> idsClientes);

    /**
     * Consulta dinámica para Responsable Técnico
     **/
    @Query(value = "SELECT rt FROM RtEstadosRentabilidad rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin " +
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

}