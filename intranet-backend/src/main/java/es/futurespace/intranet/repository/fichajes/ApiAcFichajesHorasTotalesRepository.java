package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public interface ApiAcFichajesHorasTotalesRepository extends JpaRepository<AcFichajesHorasTotales, Integer> {
    @Query(value = "Select fht from AcFichajesHorasTotales fht")
    Page<AcFichajesHorasTotales> getAll (Pageable pageable);

    @Query(value = "Select fht from AcFichajesHorasTotales fht where fht.idFichajeHorasTotales = :idFichajeHorasTotales")
    AcFichajesHorasTotales getByIdFichajeHorasTotales (Integer idFichajeHorasTotales);

    @Query(value = "Select fht from AcFichajesHorasTotales fht where fht.idCiaEmpleado = :idCiaEmpleado")
    Page<AcFichajesHorasTotales> getByIdCiaEmpleado (Integer idCiaEmpleado, Pageable pageable);

    @Query(value = "Select fht from AcFichajesHorasTotales fht where fht.fechaJornada = :fechaJornada")
    Page<AcFichajesHorasTotales> getByFechaJornada (Date fechaJornada, Pageable pageable);

    @Query(value = "Select fht from AcFichajesHorasTotales fht where fht.fechaJornada >= :fechaJornada")
    Page<AcFichajesHorasTotales> getSinceFechaJornada (Date fechaJornada, Pageable pageable);

    @Query(value = "Select fht from AcFichajesHorasTotales fht where fht.tiempoTotal = :tiempoTotal")
    Page<AcFichajesHorasTotales> getByTiempoTotal (Integer tiempoTotal, Pageable pageable);

    @Query(value = "Select fht from AcFichajesHorasTotales fht where fht.tiempoTotal >= :tiempoTotal")
    Page<AcFichajesHorasTotales> getByTiempoTotalGreaterThanEqual (Integer tiempoTotal, Pageable pageable);

    @Query(value = "Select fht from AcFichajesHorasTotales fht where fht.idEstado = :estado")
    Page<AcFichajesHorasTotales> getByEstado (Integer estado, Pageable pageable);

    @Query(value = "Select em.idCiaEmpleado from EmEmpleados em")
    List<Integer> getIdsEmpleados();

    @Query(value = "Select estados.idEstadoFichaje from CtEstadosFichajeHorasTotales estados")
    List<Integer> getIdsEstados();
}
