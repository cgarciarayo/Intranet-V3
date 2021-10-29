package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcMantenimientoFichajes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;

@Repository
@Transactional

/*
 * Esta clase es el repository de AcMantenimientoFichajes que sirve de interfaz para realizar operaciones con la base de datos y la tabla
 * AC_MANTENIMIENTO_FICHAJES
 */

public interface AcMantenimientoFichajesRepository extends JpaRepository<AcMantenimientoFichajes, Integer> {

//    /**
//     * Query para obtener el último mantenimento de un determinado tipo
//     * @param descripcion del mantenimiento
//     * @return el AcMantenimientoFichaje correspondiente
//     */
//    @Query(value = "SELECT * FROM AC_MANTENIMIENTO_FICHAJES WHERE descripcion = :descripcion ORDER BY fechaJornada DESC LIMIT 1", nativeQuery = true)
//    AcMantenimientoFichajes getLastAcMantenimientoFichajesByDescripcion(@Param("descripcion") String descripcion );

    @Query(value = "SELECT ac FROM AcMantenimientoFichajes ac WHERE ac.idMantenimientoFichajes = :id")
    AcMantenimientoFichajes findMantenimientoById(@Param("id")int id);

    @Modifying
    @Query(value = "UPDATE AcMantenimientoFichajes ac SET ac.fechaRegistro = :fechaRegistro WHERE ac.idMantenimientoFichajes = :idMantenimientoFichajes")
    void update(@Param ("fechaRegistro") Date fechaRegistro, @Param ("idMantenimientoFichajes") Integer idMantenimientoFichajes);

    @Query(value = "SELECT CURRENT_TIMESTAMP", nativeQuery = true)
    Date getCurrentTimestamp();
}
