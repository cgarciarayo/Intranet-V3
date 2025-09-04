package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidadRent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public interface RtEstadosRentabilidadRentRepository extends JpaRepository<RtEstadosRentabilidadRent, Integer> {

    @Query(value = "SELECT r from RtEstadosRentabilidadRent r where r.idProyecto = :idProyecto")
    RtEstadosRentabilidadRent getEstadosRentabilidadByIDProyectoRent(@Param("idProyecto") Integer idProyecto);

    //obtiene el estado de rentabiludad de un proyecto por su id
    @Query(value = "SELECT r from RtEstadosRentabilidadRent r where r.idProyecto = :idProyecto")
    RtEstadosRentabilidadRent getEstadosRentabilidadByIDProyecto(@Param("idProyecto") Integer idProyecto);


    //Da de alta o modifica un estado de rentabilidad
    @Modifying(clearAutomatically = true)
    @Query(value = """
            UPDATE RtEstadosRentabilidadRent er SET er.valorOferta = :valorOferta, \
            er.rentabilidadMinimaObjetivo = :rentMinObjetivo, er.rentabilidadInicial = :rentInicial, \
            er.rentabilidadActualFinal = :rentActualFinal, er.idCiaUsuarioModi = :idCiaUsuarioModi WHERE er.idProyecto = :idProyecto\
            """)
    void updateEstadosRent(@Param("idProyecto") Integer idProyecto,
                           @Param("valorOferta") BigDecimal valorOferta,
                           @Param("rentMinObjetivo") BigDecimal rentMinObjetivo,
                           @Param("rentInicial") BigDecimal rentInicial,
                           @Param("rentActualFinal") BigDecimal rentActualFinal,
                           @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    /////////////// CONSULTAS DE RENTABILIDAD ///////////////////

    /**
     * Consulta dinamica para ADMIN, dependiendo si estan presentes los parámetros los utlizará o no en la consulta al repositorio
     **/
    @Query(value = """
            SELECT rt FROM RtEstadosRentabilidadRent rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin \
            AND ( :#{#idProyectos.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idProyectos)) \
            AND ( :#{#idUnidades.isEmpty()} = true OR rt.proyecto.idUnidadEjecucion IN (:idUnidades)) \
            AND ( :#{#idRTs.isEmpty()} = true OR rt.proyecto.idCiaRT IN (:idRTs)) \
            AND ( :#{#idRCs.isEmpty()} = true OR rt.proyecto.idCiaRC IN (:idRCs)) \
            AND ( :#{#idClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idClientes)) \
            """)
    List<RtEstadosRentabilidadRent> getRentByDinamicQuery(@Param("fechaInicio") Date fechaInicio,
                                                      @Param("fechaFin") Date fechaFin,
                                                      @Param("idProyectos") List<Integer> idProyecto,
                                                      @Param("idUnidades") List<Integer> idsUnits,
                                                      @Param("idRTs") List<Integer> idsRT,
                                                      @Param("idRCs") List<Integer> idsRC,
                                                      @Param("idClientes") List<Integer> idsCliente);

    /**
     * Consulta dinámica para Responsable Comercial
     **/
    @Query(value = """
            SELECT rt FROM RtEstadosRentabilidadRent rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin \
            AND ( :#{#idProyectos.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idProyectos)) \
            AND ( :#{#idUnidades.isEmpty()} = true OR rt.proyecto.idUnidadEjecucion IN (:idUnidades)) \
            AND ( :#{#idRTs.isEmpty()} = true OR rt.proyecto.idCiaRT IN (:idRTs)) \
            AND ( :#{#idRCs.isEmpty()} = true OR rt.proyecto.idCiaRC IN (:idRCs)) \
            AND ( :#{#idClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idClientes)) \
            """)
    List<RtEstadosRentabilidadRent> getRentByRC(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idProyectos") List<Integer> idProyecto,
                                            @Param("idUnidades") List<Integer> idsUnits,
                                            @Param("idRTs") List<Integer> idsRT,
                                            @Param("idRCs") List<Integer> idsRC,
                                            @Param("idClientes") List<Integer> idsCliente);

    /**
     * Consulta dinámica para Responsable Técnico
     **/
    @Query(value = """
            SELECT rt FROM RtEstadosRentabilidadRent rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin \
            AND ( :#{#idProyectos.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idProyectos)) \
            AND ( :#{#idUnidades.isEmpty()} = true OR rt.proyecto.idUnidadEjecucion IN (:idUnidades)) \
            AND ( :#{#idRTs.isEmpty()} = true OR rt.proyecto.idCiaRT IN (:idRTs)) \
            AND ( :#{#idRCs.isEmpty()} = true OR rt.proyecto.idCiaRC IN (:idRCs)) \
            AND ( :#{#idClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idClientes)) \
            """)
    List<RtEstadosRentabilidadRent> getRentByRT(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idProyectos") List<Integer> idProyecto,
                                            @Param("idUnidades") List<Integer> idsUnits,
                                            @Param("idRTs") List<Integer> idsRT,
                                            @Param("idRCs") List<Integer> idsRC,
                                            @Param("idClientes") List<Integer> idsCliente);

    // Obtiene una lista de estados de rentabilidad creados o modificados a partir de una fecha
    @Query("SELECT ue FROM RtEstadosRentabilidadRent ue " +
            "WHERE ue.fechaAlta >= :fecha OR ue.fechaModi >= :fecha")
    Page<RtEstadosRentabilidadRent> obtenerEstadosRentabilidadCreadosOModificadosDesde(@Param("fecha") java.util.Date fecha, Pageable pageable);
}

