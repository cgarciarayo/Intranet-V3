package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.dto.rentabilidad.RentabilidadHistorico;
import es.futurespace.intranet.utils.SecurityUtils;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;


@Repository
@Transactional
public interface RtEstadosRentabilidadRepository extends JpaRepository<RtEstadosRentabilidad, Integer> {

    //obtiene el estado de rentabiludad de un proyecto por su id
    @Query(value = "SELECT r from RtEstadosRentabilidad r where r.idProyecto = :idProyecto")
    RtEstadosRentabilidad getEstadosRentabilidadByIDProyecto(@Param("idProyecto") Integer idProyecto);


    //Da de alta o modifica un estado de rentabilidad
    @Modifying(clearAutomatically = true)
    @Query(value = """
            UPDATE RtEstadosRentabilidad er SET er.valorOferta = :valorOferta, \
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
            SELECT rt FROM RtEstadosRentabilidad rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin \
            AND ( :#{#idProyectos.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idProyectos)) \
            AND ( :#{#idUnidades.isEmpty()} = true OR rt.proyecto.idUnidadEjecucion IN (:idUnidades)) \
            AND ( :#{#idRTs.isEmpty()} = true OR rt.proyecto.idCiaRT IN (:idRTs)) \
            AND ( :#{#idRCs.isEmpty()} = true OR rt.proyecto.idCiaRC IN (:idRCs)) \
            AND ( :#{#idClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idClientes)) \
            """)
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
    @Query(value = """
            SELECT rt FROM RtEstadosRentabilidad rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin \
            AND ( :#{#idProyectos.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idProyectos)) \
            AND ( :#{#idUnidades.isEmpty()} = true OR rt.proyecto.idUnidadEjecucion IN (:idUnidades)) \
            AND ( :#{#idRTs.isEmpty()} = true OR rt.proyecto.idCiaRT IN (:idRTs)) \
            AND ( :#{#idRCs.isEmpty()} = true OR rt.proyecto.idCiaRC IN (:idRCs)) \
            AND ( :#{#idClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idClientes)) \
            """)
    List<RtEstadosRentabilidad> getRentByRC(@Param("fechaInicio") Date fechaInicio,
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
            SELECT rt FROM RtEstadosRentabilidad rt WHERE rt.proyecto.fechaInicio >= :fechaInicio AND rt.proyecto.fechaFin <= :fechaFin \
            AND ( :#{#idProyectos.isEmpty()} = true OR rt.proyecto.idProyecto IN (:idProyectos)) \
            AND ( :#{#idUnidades.isEmpty()} = true OR rt.proyecto.idUnidadEjecucion IN (:idUnidades)) \
            AND ( :#{#idRTs.isEmpty()} = true OR rt.proyecto.idCiaRT IN (:idRTs)) \
            AND ( :#{#idRCs.isEmpty()} = true OR rt.proyecto.idCiaRC IN (:idRCs)) \
            AND ( :#{#idClientes.isEmpty()} = true OR rt.proyecto.idCliente IN (:idClientes)) \
            """)
    List<RtEstadosRentabilidad> getRentByRT(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idProyectos") List<Integer> idProyecto,
                                            @Param("idUnidades") List<Integer> idsUnits,
                                            @Param("idRTs") List<Integer> idsRT,
                                            @Param("idRCs") List<Integer> idsRC,
                                            @Param("idClientes") List<Integer> idsCliente);

    @Query(value = """
            SELECT 
                valorOferta AS valorOferta, 
                rentInicial AS rentInicial, 
                fechaModi AS fechaModi, 
                idCiaUsuarioModi AS idCiaUsuarioModi ,
                idCiaUsuarioAlta AS idCiaUsuarioAlta,
                fechaAlta AS fechaAlta
            FROM RT_ESTADOS_RENTABILIDAD_H
            WHERE idProyecto = :idProyecto
            AND fechaModi >= :fechaModi
        """,
            nativeQuery = true)
    List<RentabilidadHistorico> getHistoricoRentabilidad(@Param("idProyecto") Integer idProyecto,
                                                         @Param("fechaModi") Timestamp fechaModi);

    @Query(value = """
            SELECT
                valorOferta AS valorOferta,
                rentInicial AS rentInicial,
                fechaModi AS fechaModi,
                idCiaUsuarioModi AS idCiaUsuarioModi,
                idCiaUsuarioAlta AS idCiaUsuarioAlta,
                fechaAlta AS fechaAlta
            FROM RT_ESTADOS_RENTABILIDAD_H
            WHERE idProyecto = :idProyecto
            AND (fechaModi < :fechaModi OR fechaModi IS NULL)
            ORDER BY fechaModi DESC LIMIT 1
            """, nativeQuery = true)
    RentabilidadHistorico getHistoricoRentabilidadAntesDePedido(@Param("idProyecto") Integer idProyecto,
                                                                @Param("fechaModi") Timestamp fechaModi);

    @Query(value = """
            SELECT r.fechaModi FROM RtEstadosRentabilidad r
            WHERE r.idProyecto = :idProyecto
            """)
    Timestamp getFechaModiRegistroActual(@Param("idProyecto") Integer idProyecto);
}