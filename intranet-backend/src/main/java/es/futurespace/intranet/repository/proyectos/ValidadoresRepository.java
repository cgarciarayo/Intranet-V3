package es.futurespace.intranet.repository.proyectos;


import es.futurespace.intranet.entity.proyectos.PrValidadores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

import java.sql.Date;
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
    @Query("SELECT v FROM PrValidadores v WHERE v.idProyecto = :idProyecto AND v.fechaFin = NULL")
    List<PrValidadores> findActiveValidadoresByIdProyecto(@Param("idProyecto") Integer idProyecto);

    /**
     * Método para todos los proyectos a los que está asociado un validador
     *
     * @param idCiaEmpleado idCia del empleado validador
     * @return la lista de proyectos a las que está asignado.
     */
    @Query("SELECT v.idProyecto FROM PrValidadores v WHERE v.idCiaEmpleado = :idCiaEmpleado")
    List<Integer> findProjectsByValidador(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Método para dar de baja a un validador activo de un proyecto, solo tiene efecto si tiene la fechaFin a null
     *
     * @param idProyecto    id del proyecto en cuestión
     * @param idCiaEmpleado idCiaEmpleado del validador en cuestión
     */
    /*@Modifying
    @Query(value = "UPDATE PR_VALIDADORES v SET v.fechaFin = CURRENT_DATE WHERE v.idProyecto = :idProyecto AND " +
            "v.idCiaEmpleado = :idCiaEmpleado AND ISNULL(v.fechaFin)", nativeQuery = true)
    void dischargeValidadorByIdProyectoAndIdCia(@Param("idProyecto") Integer idProyecto,
                                                @Param("idCiaEmpleado") Integer idCiaEmpleado);*/

    /**
     * Query que modifica la "fechaFin" del validador a la fecha actual para darlo de baja.
     * @param idCiaEmpleado
     * @param idProyecto
     * @param fechaFin
     */
    @Modifying
    @Query(value = "UPDATE PR_VALIDADORES v SET v.fechaFin = :fechaFin WHERE v.idProyecto = :idProyecto AND " +
            "v.idCiaEmpleado = :idCiaEmpleado", nativeQuery = true)
    void darDeBajaValidadorByIdProyectoAndIdCia(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                @Param("idProyecto") Integer idProyecto,
                                                @Param("fechaFin") Date fechaFin);
    @Modifying
    @Query("""
            UPDATE PrValidadores v SET v.fechaFin = CURRENT_DATE WHERE v.idProyecto = :idProyecto \
            AND v.idCiaEmpleado = :idCiaEmpleado AND v.fechaFin IS NULL\
            """)
    void dischargeValidadorByIdProyectoAndIdCia(@Param("idProyecto") Integer idProyecto,
                                                @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Query que modifica la "fechaFin" del validador a Null para volver a darlo de alta.
     * @param idProyecto
     * @param idCiaEmpleado
     */
    @Modifying
    @Query("""
            UPDATE PrValidadores v SET v.fechaFin = NULL WHERE v.idProyecto = :idProyecto \
            AND v.idCiaEmpleado = :idCiaEmpleado\
            """)
    void addValidador(@Param("idProyecto") Integer idProyecto,
                      @Param("idCiaEmpleado") Integer idCiaEmpleado);


}
