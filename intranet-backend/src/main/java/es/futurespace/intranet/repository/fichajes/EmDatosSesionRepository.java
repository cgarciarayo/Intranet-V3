package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.EmDatosSesion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;

@Repository
@Transactional

public interface EmDatosSesionRepository extends JpaRepository<EmDatosSesion, Integer> {
    @Query(value = "SELECT edm.ultimoInicioSesion FROM EmDatosSesion edm where edm.idCiaEmpleado = :idCiaEmpleado")
    Date getUltimoInicioSesion(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query (value = "INSERT INTO EM_DATOS_SESION (idCiaEmpleado) VALUE (:idCiaEmpleado)", nativeQuery = true)
    @Modifying
    void primeraIncorporacion(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "UPDATE EmDatosSesion set anteriorInicioSesion = ultimoInicioSesion , ultimoInicioSesion= current_timestamp where idCiaEmpleado = :idCiaEmpleado ")
    @Modifying
    void updateUltimaFecha(@Param("idCiaEmpleado") Integer idCiaEmpleado);

}