package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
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
public interface RtEjecucionesRepository extends JpaRepository<RtEjecuciones, Integer> {


    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idEjecucion = :idEjecucion ")
    List<RtEjecuciones> getDatosEjecucionById(@Param("idEjecucion") int idEjecucion);

    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto ")
    List<RtEjecuciones> getDatosEjecucionByIdProyecto(@Param("idProyecto") int idProyecto);

    @Query(value = "SELECT count(r) > 0 FROM RtEjecuciones r " +
            "WHERE r.idProyecto = :idProyecto AND r.idTipoCalculoRentabilidad = :idTipoCalculoRentabilidad AND r.mes = :fMes")
    boolean datoEjecucionExist(@Param("idProyecto") int idProyecto, @Param("idTipoCalculoRentabilidad") int idTipoCalculoRentabilidad, @Param("fMes") Date fMes);

    //Insertar nuevo valor
    @Modifying
    @Query(nativeQuery = true, value = "INSERT INTO RtEjecuciones re (re.idProyecto, re.idTipoCalculoRentabilidad, " +
            "re.mes, re.valor, re.idCiaUsuarioAlta) " +
            "VALUES (:idProyecto, :idTipoCalculoRentabilidad, :fMes, :valor, :idCiaUsuarioAlta)")
    void save(@Param("idProyecto") int idProyecto,
              @Param("idTipoCalculoRentabilidad") int idTipoCalculoRentabilidad,
              @Param("fMes") Date fMes,
              @Param("valor") BigDecimal valor,
              @Param("idCiaUsuarioAlta") int idCiaUsuarioAlta);

    /*
    //Insertar nuevo valor
    @Modifying
    @Query(nativeQuery = true, value = "INSERT INTO re RtEjecuciones SET re.idProyecto =: idProyecto, re.idTipoCalculoRentabilidad =: idTiopoCalculoRentabilidad, " +
            "re.mes =: fmes, re.valor =: valor, re.idCiaUsuarioAlta =: idCiaUsiarioAlta")
//            "VALUE (:idProyecto, :idTipoCalculoRentabilidad, :fMes, :valor, :idCiaUsuarioAlta)")
    void save(@Param("idProyecto") int idProyecto,
              @Param("idTipoCalculoRentabilidad") int idTipoCalculoRentabilidad,
              @Param("fMes") Date fMes,
              @Param("valor") BigDecimal valor,
              @Param("idCiaUsuarioAlta") int idCiaUsuarioAlta);
     */
    //Actualizar registros
    @Modifying
    @Query(value = "UPDATE RtEjecuciones r SET r.idProyecto = :idProyecto, r.idTipoCalculoRentabilidad = :idTipoCalculoRentabilidad, " +
            "r.mes = :fMes, r.valor = :valor, r.idCiaUsuarioModi = :idCiaUsuarioModi WHERE r.idEjecucion = :idEjecucion")
    RtEjecuciones updateEjecucion(@Param("idEjecucion") int idEjecucion,
                @Param("idProyecto") long idProyecto,
                @Param("idTipoCalculoRentabilidad") int idTipoCalculoRentabilidad,
                @Param("fMes") Date fMes,
                @Param("valor") BigDecimal valor,
                @Param("idCiaUsuarioModi") int idCiaUsuarioModi);


    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    //Eliminar registros
    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM RT_EJECUCIONES WHERE idProyecto = :idProyecto AND idTipoCalculoRentabilidad = :idTipoCalculoRentabilidad AND mes = :mes")
    void delete(@Param("idProyecto") int idProyecto, @Param("idTipoCalculoRentabilidad") int idTipoCalculoRentabilidad, @Param("mes") Date mes);

    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM RT_EJECUCIONES WHERE idProyecto = :idProyecto")
    void deleteEjecucion(@Param("idProyecto") long idProyecto);

    //Obtener lso datos para enviar a FRONT
    @Query(value = "SELECT r.idTipoCalculoRentabilidad, r.mes, r.valor FROM RtEjecuciones r " +
            "WHERE r.idProyecto = :idProyecto")
    List<RtEjecuciones> findAllById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT DISTINCT r.idProyecto FROM RtEjecuciones r " +
            "WHERE r.idTipoCalculoRentabilidad = 1")
    List<Integer> getProyectosUpdateRent();

    @Query(value = "SELECT r FROM RtEjecuciones r " +
            "WHERE r.idTipoCalculoRentabilidad IN (4,5,6,7,8,13,14,15,16,17)")
    List<RtEjecuciones> getDatosEjecucion(@Param("idProyecto") int idProyecto);

    // Consultas Rentabilidad Álex
    @Query(value="SELECT r FROM RtEjecuciones r "+
            "WHERE ( "+
            "(r.mes >= :finicio AND r.mes <= :ffin)"+
            "AND r.idTipoCalculoRentabilidad IN (1,2)"+
            "AND (r.proyecto.fechaInicio<= :ffin AND r.proyecto.fechaFin>= :finicio)"+
            "AND (r.proyecto.unidadEjecucion.idUnidadEjecucion IN (:idsSeccion)) "+
            "AND (r.proyecto.idProyecto IN (:idsProyectos)) "+
            "AND (r.proyecto.cliente.idCliente IN (:idsClientes)) )" +
            "ORDER BY r.proyecto.idProyecto DESC, r.mes ASC")
    List<RtEjecuciones> getConsultaRentabilidadActivos(@Param("finicio") Date finicio, @Param("ffin") Date ffin,
                                                       @Param("idsSeccion") List<Integer> idsSeccion, @Param("idsProyectos") List<Integer> idsProyectos,
                                                       @Param("idsClientes") List<Integer> idsClientes);

   @Query(value="SELECT r FROM RtEjecuciones r "+
            "WHERE ( "+
            "(r.mes >= :finicio AND r.mes <= :ffin)"+
            "AND r.idTipoCalculoRentabilidad IN (1,2)"+
            "AND (r.proyecto.unidadEjecucion.idUnidadEjecucion IN (:idsSeccion)) "+
            "AND (r.proyecto.idProyecto IN (:idsProyectos)) "+
            "AND (r.proyecto.cliente.idCliente IN (:idsClientes)) )" +
            "ORDER BY r.proyecto.idProyecto DESC, r.mes ASC")
    List<RtEjecuciones> getConsultaRentabilidadActivosInactivos(@Param("finicio") Date finicio, @Param("ffin") Date ffin,
                                                                @Param("idsSeccion") List<Integer> idsSeccion, @Param("idsProyectos") List<Integer> idsProyectos,
                                                                @Param("idsClientes") List<Integer> idsClientes);

   //Cron Integracion IAs: Obtener los registros de horas que deben eliminarse para actualizar
   @Query(value = "SELECT r FROM RtEjecuciones r WHERE r.idTipoCalculoRentabilidad <> 1 AND r.idTipoCalculoRentabilidad <> 8 " +
           "AND r.idTipoCalculoRentabilidad <> 2 AND r.mes < :fActual AND r.mes >= :fechaInicioRango " +
           "AND r.mes < :fechaFinRango")
   List<RtEjecuciones> findHorasToUpdate(@Param("fActual") Date fActual, @Param("fechaInicioRango") Date fechaInicioRango,
                                         @Param("fechaFinRango") Date fechaFinRango);

    @Query(value = "SELECT r FROM RtEjecuciones r WHERE r.idTipoCalculoRentabilidad <> 1 AND r.idTipoCalculoRentabilidad <> 8 " +
            "AND r.idTipoCalculoRentabilidad <> 2 AND r.mes < :fActual AND r.mes >= :fechaInicioRango " +
            "AND r.mes < :fechaFinRango AND r.idProyecto IN :idsProyectos")
    List<RtEjecuciones> findHorasToUpdateByProyectos(@Param("fActual") Date fActual, @Param("fechaInicioRango") Date fechaInicioRango,
                                          @Param("fechaFinRango") Date fechaFinRango, @Param("idsProyectos") List<Integer> idsProyectos);

    @Query(value = "SELECT r.valor  " +
            "FROM RtEjecuciones r " +
            "WHERE r.idProyecto = :idProyecto " +
            "AND r.idTipoCalculoRentabilidad = :idTipoCalculoRentabilidad " +
            "AND r.mes = :mes")
    BigDecimal findValorByPK(@Param("idProyecto") int idProyecto, @Param("idTipoCalculoRentabilidad") int idTipoCalculoRentabilidad, @Param("mes") Date mes);

    @Query(value = "SELECT r FROM RtEjecuciones r WHERE (r.idTipoCalculoRentabilidad = 4 OR r.idTipoCalculoRentabilidad = 5 OR r.idTipoCalculoRentabilidad = 6 OR r.idTipoCalculoRentabilidad = 7 OR r.idTipoCalculoRentabilidad = 13) AND r.mes = :mes ")
    List<RtEjecuciones> findByUpdateFirstFriday(@Param("mes") Date mes);

    @Query(value = "SELECT DISTINCT r.idProyecto FROM RtEjecuciones r")
    List<Integer> findIds();

    @Query(value = "SELECT r  " +
            "FROM RtEjecuciones r " +
            "WHERE r.idProyecto = :idProyecto " +
            "AND r.idTipoCalculoRentabilidad IN (4,5,6,7,8,13) ")
    List<RtEjecuciones> findGastosByProyecto(@Param("idProyecto") int idProyecto);

}
