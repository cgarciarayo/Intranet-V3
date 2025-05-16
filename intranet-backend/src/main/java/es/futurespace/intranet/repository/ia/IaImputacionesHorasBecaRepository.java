package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IaImputacionesHorasBecaRepository extends JpaRepository<IaImputacionesHoras, Integer> {

    @Query(value = "SELECT * FROM INTRANET_V3.IA_IMPUTACIONES_HORAS", nativeQuery = true )
    List<IaImputacionesHoras> findAll();

    @Query(value = "SELECT * FROM INTRANET_V3.IA_IMPUTACIONES_HORAS\n" +
            "where idImputacion = :idImputacion", nativeQuery = true)
    Optional<IaImputacionesHoras> findByIdImputacion(@Param("idImputacion") Integer idImputacion);

    @Query(value = "SELECT * FROM INTRANET_V3.IA_IMPUTACIONES_HORAS " +
            "WHERE fechaImputacion BETWEEN :startDate AND :endDate",
            nativeQuery = true)
    List<IaImputacionesHoras> consultaFechas(@Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);


    @Query(value = "SELECT * FROM INTRANET_V3.IA_IMPUTACIONES_HORAS " +
            "WHERE fechaModi >= :fechaModi", nativeQuery = true)
    List<IaImputacionesHoras> findByFechaModiGreaterThanEqual(@Param("fechaModi") LocalDate fechaModi);


}
