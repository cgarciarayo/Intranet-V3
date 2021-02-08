package es.futurespace.intranet.repository.ia;
import es.futurespace.intranet.entity.ia.ImputacionHoras;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface ImputacionHorasRepository extends JpaRepository<ImputacionHoras, Long> {

    @Query(value = "SELECT COUNT(ia) FROM ImputacionHoras ia WHERE ia.imputacionHorasPK.iaImputacionesActividad.idProyecto = :idProyecto " +
            "AND ia.imputacionHorasPK.iaImputacionesActividad.empleado.idPuesto IN :puestosAnalysts")
    boolean areAnalystsInProject(@Param("puestosAnalysts") List<Integer> puestosAnalysts, @Param("idProyecto") Integer idProyecto);

//
//    @Query(value = "SELECT ih FROM ImputacionHoras ih WHERE " +
//            "ih.imputacionHorasPK.tipoActividad.idTipoActividad = 21 AND " +
//            "(ih.imputacionHorasPK.iaImputacionesActividad.estadosImputaciones = 'V' OR ih.imputacionHorasPK.iaImputacionesActividad.estadosImputaciones = 'C') AND " +
//            "ih.imputacionHorasPK.iaImputacionesActividad.idProyecto <> 0 " +
//            "AND ih.imputacionHorasPK.iaImputacionesActividad.idProyecto NOT IN :idsPadres " +
//            "AND ih.imputacionHorasPK.proyectoImputado.proyectoImputadoPK.proyecto.tipoproyecto.idTipoProyecto = 1 " +
//            "AND ih.imputacionHorasPK.proyectoImputado.proyectoImputadoPK.proyecto.fechaFin > :fInicioRent " +
//            "AND (ih.imputacionHorasPK.proyectoImputado.fechaAlta <= :fechaInicioIAs " +
//            "OR ih.imputacionHorasPK.proyectoImputado.fechaModificacion <= :fechaInicioIAs " +
//            "OR ih.fechaAlta <= :fechaInicioIAs OR ih.fechaModificacion <= :fechaInicioIAs) " +
//            "AND ih.imputacionHorasPK.fActividad >= :inicioRango AND ih.imputacionHorasPK.fActividad <:finRango " +
//            "AND ih.imputacionHorasPK.proyectoImputado.proyectoImputadoPK.proyecto.idProyecto IN :idsProyectos")
//    List<ImputacionHoras> imputacionesProyectoActivoByFechaInicioAndIdsProyectos(@Param("fInicioRent") Date fInicioRent, @Param("idsPadres") List<Integer> idsPadres,
//                                                                                 @Param("fechaInicioIAs") java.sql.Timestamp fechaInicioIAs,
//                                                                                 @Param("inicioRango") Date inicioRango, @Param("finRango") Date finRango,
//                                                                                 @Param("idsProyectos") List<Integer> idsProyectos);
//    @Query(value = "SELECT ih FROM ImputacionHoras ih WHERE " +
//            "ih.imputacionHorasPK.tipoActividad.idTipoActividad = 21 AND " +
//            "(ih.imputacionHorasPK.proyectoImputado.estado = 'V' OR ih.imputacionHorasPK.proyectoImputado.estado = 'C') AND " +
//            "ih.imputacionHorasPK.proyectoImputado.proyectoImputadoPK.proyecto.idProyecto <> 0 " +
//            "AND ih.imputacionHorasPK.proyectoImputado.proyectoImputadoPK.proyecto.idProyecto NOT IN :idsPadres " +
//            "AND ih.imputacionHorasPK.proyectoImputado.proyectoImputadoPK.proyecto.tipoproyecto.idTipoProyecto = 1 " +
//            "AND ih.imputacionHorasPK.proyectoImputado.proyectoImputadoPK.proyecto.fechaFin > :fInicioRent " +
//            "AND (ih.imputacionHorasPK.proyectoImputado.fechaAlta <= :fechaInicioIAs " +
//            "OR ih.imputacionHorasPK.proyectoImputado.fechaModificacion <= :fechaInicioIAs " +
//            "OR ih.fechaAlta <= :fechaInicioIAs OR ih.fechaModificacion <= :fechaInicioIAs) " +
//            "AND ih.imputacionHorasPK.fActividad >= :inicioRango AND ih.imputacionHorasPK.fActividad <:finRango")
//    List<ImputacionHoras> imputacionesProyectoActivoByFechaInicio(@Param("fInicioRent") Date fInicioRent, @Param("idsPadres") List<Integer> idsPadres,
//                                                                  @Param("fechaInicioIAs") java.sql.Timestamp fechaInicioIAs,
//                                                                  @Param("inicioRango") Date inicioRango, @Param("finRango") Date finRango);
//    @Query(value = "SELECT ih FROM ImputacionHoras ih WHERE " +
//            "ih.imputacionHorasPK.tipoActividad.idTipoActividad = 21 AND (ih.imputacionHorasPK.proyectoImputado.fechaAlta >= :fechaInicioIAs " +
//            "OR ih.imputacionHorasPK.proyectoImputado.fechaModificacion >= :fechaInicioIAs " +
//            "OR ih.fechaAlta >= :fechaInicioIAs OR ih.fechaModificacion >= :fechaInicioIAs) " +
//            "AND ih.imputacionHorasPK.proyectoImputado.proyectoImputadoPK.proyecto.idProyecto NOT IN :idsPadres " +
//            "AND ih.imputacionHorasPK.proyectoImputado.proyectoImputadoPK.proyecto.tipoproyecto.idTipoProyecto = 1" +
//            "AND ih.imputacionHorasPK.proyectoImputado.estado <> 'P'")
//    List<ImputacionHoras> imputacionesUltimaSemana(@Param("fechaInicioIAs") java.sql.Timestamp fechaInicioIAs, @Param("idsPadres") List<Integer> idsPadres);

   /* @Query(nativeQuery =true, value = "SELECT EM_IMPUTACIONES_HORAS_H.N_HORAS  FROM EM_IMPUTACIONES_HORAS_H " +
            "WHERE EM_IMPUTACIONES_HORAS_H.ID_PROYECTO = :idProyecto AND EM_IMPUTACIONES_HORAS_H.F_ACTIVIDAD = :fechaIA " +
            "AND EM_IMPUTACIONES_HORAS_H.ID_EMPLEADO = :idEmpleado AND EM_IMPUTACIONES_HORAS_H.F_INICIO = :finicio " +
            "AND EM_IMPUTACIONES_HORAS_H.F_FIN = :ffin AND EM_IMPUTACIONES_HORAS_H.ID_TIPOACT = :tipoAct " +
            "AND EM_IMPUTACIONES_HORAS_H.F_MODI IS NOT NULL AND EM_IMPUTACIONES_HORAS_H.F_MODI >= :fechaInicioIAs " +
            "AND EM_IMPUTACIONES_HORAS_H.F_ALTA < :fechaInicioIAs " +
            "ORDER BY  EM_IMPUTACIONES_HORAS_H.F_MODI ASC LIMIT 1")
    BigDecimal iaNHorasHistorico2 (@Param("idEmpleado") Integer idEmpleado, @Param("idProyecto") Integer idProyecto,
                                   @Param("finicio") Date finicio, @Param("ffin") Date ffin, @Param("fechaIA") Date fechaIA,
                                   @Param("tipoAct") Long tipoAct, @Param("fechaInicioIAs") java.sql.Timestamp fechaInicioIAs);*/

    /*@Query(nativeQuery =true, value = "SELECT EM_PROYECTOS_IMPUTADOS_H.C_ESTADO FROM EM_PROYECTOS_IMPUTADOS_H " +
            "WHERE EM_PROYECTOS_IMPUTADOS_H.ID_PROYECTO = :idProyecto " +
            "AND EM_PROYECTOS_IMPUTADOS_H.ID_EMPLEADO = :idEmpleado AND EM_PROYECTOS_IMPUTADOS_H.F_INICIO = :finicio " +
            "AND EM_PROYECTOS_IMPUTADOS_H.F_FIN = :ffin " +
            "AND EM_PROYECTOS_IMPUTADOS_H.F_MODI IS NOT NULL AND EM_PROYECTOS_IMPUTADOS_H.F_MODI >= :fechaInicioIAs " +
            "AND EM_PROYECTOS_IMPUTADOS_H.F_ALTA < :fechaInicioIAs " +
            "ORDER BY EM_PROYECTOS_IMPUTADOS_H.F_MODI ASC LIMIT 1")
    Character iaEstadoHistorico2 (@Param("idEmpleado") Integer idEmpleado, @Param("idProyecto") Integer idProyecto,
                                  @Param("finicio") Date finicio, @Param("ffin") Date ffin,@Param("fechaInicioIAs") java.sql.Timestamp fechaInicioIAs);

*/
}


