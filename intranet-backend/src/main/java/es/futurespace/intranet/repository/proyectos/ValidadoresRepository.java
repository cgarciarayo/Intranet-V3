package es.futurespace.intranet.repository.proyectos;


import es.futurespace.intranet.entity.proyectos.PrValidadores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;


@Repository
@Transactional
public interface ValidadoresRepository extends JpaRepository<PrValidadores, Long> {

    /**
     * Método para obtener todos los validadores de un determinado proyecto
     *
     * @param idProyecto el proyecto del que se quieren obtener los validadores
     * @return la lista con los validadores
     */
    @Query("SELECT v FROM PrValidadores v WHERE v.idProyecto = :idProyecto AND (v.fechaFin IS NULL)")
    List<PrValidadores> findActiveValidadoresByIdProyecto(@Param("idProyecto") Integer idProyecto);

    /**
     * Método para dar de baja a todos los validadores activos de un proyecto
     *
     * @param idProyecto id del proyecto en cuestión
     */
    @Modifying
    @Query(value = "UPDATE PR_VALIDADORES v SET v.fechaFin = CURRENT_DATE WHERE v.idProyecto = :idProyecto AND " +
            "ISNULL(v.fechaFin)", nativeQuery = true)
    void dischargeAllValidadoresByIdProyecto(@Param("idProyecto") Integer idProyecto);

    /**
     * Método para dar de baja a un validador activo de un proyecto, solo tiene efecto si tiene la fechaFin a null
     *
     * @param idProyecto    id del proyecto en cuestión
     * @param idCiaEmpleado idCiaEmpleado del validador en cuestión
     */
    @Modifying
    @Query(value = "UPDATE PR_VALIDADORES v SET v.fechaFin = CURRENT_DATE WHERE v.idProyecto = :idProyecto AND " +
            "v.idCiaEmpleado = :idCiaEmpleado AND ISNULL(v.fechaFin)", nativeQuery = true)
    void dischargeValidadorByIdProyectoAndIdCia(@Param("idProyecto") Integer idProyecto,
                                                @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Modifying
    @Query(value = "DELETE FROM PrValidadores v WHERE v.idProyecto = :idProyecto")
    void deleteAllValidadoresByIdProyecto(@Param("idProyecto") Integer idProyecto);

    @Modifying
    @Query(value = "DELETE FROM PrValidadores v WHERE v.idProyecto = :idProyecto AND " +
            "v.idCiaEmpleado = :idCiaEmpleado")
    void deleteEmpleadoByIdProyectoAndIdCiaEmpleado(@Param("idProyecto") Integer idProyecto,
                                                    @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT v FROM PrValidadores v WHERE v.idCiaEmpleado = :idCiaEmpleado")
    List<PrValidadores> findByIdValidador(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT v FROM PrValidadores v WHERE v.idProyecto = :idProyecto")
    PrValidadores findValidadorById(@Param("idProyecto") Integer idProyecto);
}
