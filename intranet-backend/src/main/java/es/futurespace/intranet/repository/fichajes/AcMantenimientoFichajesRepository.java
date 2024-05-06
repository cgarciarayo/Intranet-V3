package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcMantenimientoFichajes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface AcMantenimientoFichajesRepository extends JpaRepository<AcMantenimientoFichajes, Integer> {

    /**
     * Obtiene mantenimiento fichaje por ID
     * @param id identificador
     * @return AcMantenimientoFichajes
     */
    @Query(value = "SELECT ac FROM AcMantenimientoFichajes ac WHERE ac.idMantenimientoFichajes = :id")
    AcMantenimientoFichajes obtenerMantenimientoFichaje(@Param("id") int id);


    @Query(value = "SELECT ac FROM AcMantenimientoFichajes ac ORDER BY ac.idMantenimientoFichajes DESC")
    List<AcMantenimientoFichajes> obtenerUltimoMantenimientoFichaje();

    /**
     * Actualiza mantenimiento fichaje
     * @param fechaRegistro fecha de registro
     * @param idMantenimientoFichajes identificador
     */
    @Modifying
    @Query(value = "UPDATE AcMantenimientoFichajes ac SET ac.fechaRegistro = :fechaRegistro WHERE ac.idMantenimientoFichajes = :idMantenimientoFichajes")
    void actualizarMantenimientoFichaje(@Param("fechaRegistro") Date fechaRegistro, @Param("idMantenimientoFichajes") Integer idMantenimientoFichajes);

}