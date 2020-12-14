package es.futurespace.intranet.repository.proyectos.rentabilidad;

import es.futurespace.intranet.dto.proyectos.RentabilidadDTO;
import es.futurespace.intranet.entity.proyectos.RtEjecuciones;
import es.futurespace.intranet.entity.proyectos.RtEjecucionesPk;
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
public interface RtEjecucionesRepository extends JpaRepository<RtEjecuciones, RtEjecucionesPk> {

    @Query(value = "SELECT count(r) > 0 FROM RtEjecuciones r " +
            "WHERE r.rtEjecucionesPk.idProyecto = :idProyecto AND r.rtEjecucionesPk.idTipoCal = :idTipocal AND r.rtEjecucionesPk.mes = :fMes")
    boolean rentEjecucionByIds(@Param("idProyecto") int idProyecto, @Param("idTipocal") int idTipocal, @Param("fMes") Date fMes);

    //Insertar nuevo valor
    @Modifying
    @Query(nativeQuery = true, value = "INSERT INTO RT_EJECUCIONES (RT_EJECUCIONES.idProyecto, RT_EJECUCIONES.idTipoCal, RT_EJECUCIONES.mes, RT_EJECUCIONES.valor, RT_EJECUCIONES.idUsuarioAlta) " +
            "VALUE (:idProyecto, :idTipocal, :fMes, :valor, :idUsualta)")
    void save(@Param("idProyecto") int idProyecto, @Param("idTipocal") int idTipocal, @Param("fMes") Date fMes,
              @Param("valor") BigDecimal valor, @Param("idUsualta") int idUsualta);

    //Actualizar registros
    @Modifying
    @Query(value = "UPDATE RtEjecuciones r SET r.rtEjecucionesPk.idProyecto = :idProyecto, r.rtEjecucionesPk.idTipoCal = :idTipocal, r.rtEjecucionesPk.mes = :fMes, r.valor = :valor, r.idUsumodi = :idUsumodi WHERE r.rtEjecucionesPk.idProyecto = :idProyecto AND r.rtEjecucionesPk.idTipoCal = :idTipocal AND r.rtEjecucionesPk.mes = :fMes")
    void update(@Param("idProyecto") int idProyecto, @Param("idTipocal") int idTipocal, @Param("fMes") Date fMes, @Param("valor") BigDecimal valor, @Param("idUsumodi") int idUsumodi);

    //Eliminar registros
    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM RT_EJECUCIONES WHERE idProyecto = :idProyecto AND idTipoCal = :idCalculo AND mes = :mes")
    void delete(@Param("idProyecto") int idProyecto, @Param("idCalculo") int idCalculo, @Param("mes") Date mes);

    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM RT_EJECUCIONES WHERE idProyecto = :idProyecto")
    void deleteEjecucion(@Param("idProyecto") long idProyecto);

    //Obtener lso datos para enviar a FRONT
    @Query(value = "SELECT r.rtEjecucionesPk.idTipoCal, r.rtEjecucionesPk.mes, r.valor FROM RtEjecuciones r " +
            "WHERE r.rtEjecucionesPk.idProyecto = :idProyecto")
    List<RentabilidadDTO> findAllById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT DISTINCT r.rtEjecucionesPk.idProyecto FROM RtEjecuciones r " +
            "WHERE r.rtEjecucionesPk.idTipoCal = 1")
    List<Integer> getProyectosUpdateRent();

    @Query(value = "SELECT r FROM RtEjecuciones r " +
            "WHERE r.rtEjecucionesPk.idTipoCal IN (4,5,6,7,8,13,14,15,16,17)")
    List<RtEjecuciones> getDatosEjecucion(@Param("idProyecto") int idProyecto);

    // Consultas Rentabilidad Álex
    @Query(value="SELECT r FROM RtEjecuciones r "+
            "WHERE ( "+
            "(r.rtEjecucionesPk.mes >= :finicio AND r.rtEjecucionesPk.mes <= :ffin)"+
            "AND r.rtEjecucionesPk.idTipoCal IN (1,2)"+
            "AND (r.proyecto.finicio<= :ffin AND r.proyecto.ffin>= :finicio)"+
            "AND (r.proyecto.unidadEjecucion.id IN (:idsSeccion)) "+
            "AND (r.proyecto.id IN (:idsProyectos)) "+
            "AND (r.proyecto.cliente.id IN (:idsClientes)) )" +
            "ORDER BY r.proyecto.id DESC, r.rtEjecucionesPk.mes ASC")
    List<RtEjecuciones> getConsultaRentabilidadActivos(@Param("finicio") Date finicio, @Param("ffin") Date ffin,
                                                       @Param("idsSeccion") List<Integer> idsSeccion, @Param("idsProyectos") List<Integer> idsProyectos,
                                                       @Param("idsClientes") List<Long> idsClientes);

   @Query(value="SELECT r FROM RtEjecuciones r "+
            "WHERE ( "+
            "(r.rtEjecucionesPk.mes >= :finicio AND r.rtEjecucionesPk.mes <= :ffin)"+
            "AND r.rtEjecucionesPk.idTipoCal IN (1,2)"+
            "AND (r.proyecto.unidadEjecucion.id IN (:idsSeccion)) "+
            "AND (r.proyecto.id IN (:idsProyectos)) "+
            "AND (r.proyecto.cliente.id IN (:idsClientes)) )" +
            "ORDER BY r.proyecto.id DESC, r.rtEjecucionesPk.mes ASC")
    List<RtEjecuciones> getConsultaRentabilidadActivosInactivos(@Param("finicio") Date finicio, @Param("ffin") Date ffin,
                                                                @Param("idsSeccion") List<Integer> idsSeccion, @Param("idsProyectos") List<Integer> idsProyectos,
                                                                @Param("idsClientes") List<Long> idsClientes);

   //Cron Integracion IAs: Obtener los registros de horas que deben eliminarse para actualizar
   @Query(value = "SELECT r FROM RtEjecuciones r WHERE r.rtEjecucionesPk.idTipoCal <> 1 AND r.rtEjecucionesPk.idTipoCal <> 8 " +
           "AND r.rtEjecucionesPk.idTipoCal <> 2 AND r.rtEjecucionesPk.mes < :fActual AND r.rtEjecucionesPk.mes >= :fechaInicioRango " +
           "AND r.rtEjecucionesPk.mes < :fechaFinRango")
   List<RtEjecuciones> findHorasToUpdate(@Param("fActual") Date fActual, @Param("fechaInicioRango") Date fechaInicioRango,
                                         @Param("fechaFinRango") Date fechaFinRango);

    @Query(value = "SELECT r FROM RtEjecuciones r WHERE r.rtEjecucionesPk.idTipoCal <> 1 AND r.rtEjecucionesPk.idTipoCal <> 8 " +
            "AND r.rtEjecucionesPk.idTipoCal <> 2 AND r.rtEjecucionesPk.mes < :fActual AND r.rtEjecucionesPk.mes >= :fechaInicioRango " +
            "AND r.rtEjecucionesPk.mes < :fechaFinRango AND r.rtEjecucionesPk.idProyecto IN :idsProyectos")
    List<RtEjecuciones> findHorasToUpdateByProyectos(@Param("fActual") Date fActual, @Param("fechaInicioRango") Date fechaInicioRango,
                                          @Param("fechaFinRango") Date fechaFinRango, @Param("idsProyectos") List<Integer> idsProyectos);

    @Query(value = "SELECT r.valor  " +
            "FROM RtEjecuciones r " +
            "WHERE r.rtEjecucionesPk.idProyecto = :idProyecto " +
            "AND r.rtEjecucionesPk.idTipoCal = :idTipocal " +
            "AND r.rtEjecucionesPk.mes = :mes")
    BigDecimal findValorByPK(@Param("idProyecto") int idProyecto, @Param("idTipocal") int idTipocal, @Param("mes") Date mes);

    @Query(value = "SELECT r FROM RtEjecuciones r WHERE (r.rtEjecucionesPk.idTipoCal = 4 OR r.rtEjecucionesPk.idTipoCal = 5 OR r.rtEjecucionesPk.idTipoCal = 6 OR r.rtEjecucionesPk.idTipoCal = 7 OR r.rtEjecucionesPk.idTipoCal = 13) AND r.rtEjecucionesPk.mes = :mes ")
    List<RtEjecuciones> findByUpdateFirstFriday(@Param("mes") Date mes);

    @Query(value = "SELECT DISTINCT r.rtEjecucionesPk.idProyecto FROM RtEjecuciones r")
    List<Integer> findIds();

    @Query(value = "SELECT r  " +
            "FROM RtEjecuciones r " +
            "WHERE r.rtEjecucionesPk.idProyecto = :idProyecto " +
            "AND r.rtEjecucionesPk.idTipoCal IN (4,5,6,7,8,13) ")
    List<RtEjecuciones> findGastosByProyecto(@Param("idProyecto") int idProyecto);

}
