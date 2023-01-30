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

    /**
     * Obtiene la fecha en la que se inicio sesion correctamente por última vez, cuando el empleado tenia la cuenta
     * habilitada
     *
     * @param idCiaEmpleado Id del empleado
     * @return Date
     */
    @Query(value = "SELECT edm.ultimoInicioSesion FROM EmDatosSesion edm where edm.idCiaEmpleado = :idCiaEmpleado")
    Date obtenerUltimoInicioSesion(@Param("idCiaEmpleado") Integer idCiaEmpleado);


    /**
     * Introduce los valores de sesión de un empleado que no se encontraba en la tabla de datos de sesion de BBDD
     *
     * @param idCiaEmpleado Id del empleado
     */
    @Query(value = "INSERT INTO EM_DATOS_SESION (idCiaEmpleado) VALUE (:idCiaEmpleado)", nativeQuery = true)
    @Modifying
    void primeraIncorporacion(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Actualiza la última fecha en la que el empleado se autentico correctamente en la aplicación y su cuenta estaba
     * habilitada
     *
     * @param idCiaEmpleado Id del empleado
     */
    @Query(value = "UPDATE EmDatosSesion set anteriorInicioSesion = ultimoInicioSesion , ultimoInicioSesion= current_timestamp where idCiaEmpleado = :idCiaEmpleado ")
    @Modifying
    void actualizarUltimaFechaAutenticacion(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Actualiza el numero de inicios de sesion fallidos
     *
     * @param iniciosSesionFallidos Numero de inicios de sesion fallidos
     * @param idCiaEmpleado Id del empleado
     */
    @Query(value = "UPDATE EmDatosSesion e SET e.iniciosSesionFallidos = :iniciosSesionFallidos WHERE e.idCiaEmpleado = :idCiaEmpleado")
    @Modifying
    void actualizarInicioSesionFallido(@Param("iniciosSesionFallidos") Integer iniciosSesionFallidos, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Actualiza la fecha de desbloqueo de la cuenta del empleado, hasta que no pase esa fecha, el empleado no podrá
     * entrar a la aplicación
     *
     * @param fechaDesbloqueo Fecha de desbloqueo
     * @param idCiaEmpleado Id del empleado
     */
    @Query(value = "UPDATE EmDatosSesion e SET e.fechaDesbloqueo = :fechaDesbloqueo, e.habilitada = 0  WHERE e.idCiaEmpleado = :idCiaEmpleado")
    @Modifying
    void actualizarFechaDesbloqueo(@Param("fechaDesbloqueo") Date fechaDesbloqueo, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Obtiene el numero de inicios de sesion fallidos
     *
     * @param idCiaEmpleado Id del empleado
     * @return Integer
     */
    @Query(value = "SELECT edm.iniciosSesionFallidos FROM EmDatosSesion edm where edm.idCiaEmpleado = :idCiaEmpleado")
    Integer obtenerIniciosSesionFallidos(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Obtiene la fecha de desbloqueo de la sesion del empleado
     *
     * @param idCiaEmpleado Id del empleado
     * @return fecha de desbloqueo
     */
    @Query(value = "SELECT edm.fechaDesbloqueo FROM EmDatosSesion edm where edm.idCiaEmpleado = :idCiaEmpleado")
    Date obtenerFechaDesbloqueo(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Obtiene el valor de habilitacion para saber si un empleado tiene la cuenta bloqueada o no
     *
     * @param idCiaEmpleado Id del empleado
     * @return valor de habilitacion
     */
    @Query(value = "SELECT edm.habilitada FROM EmDatosSesion edm where edm.idCiaEmpleado = :idCiaEmpleado")
    Integer estaHabilitada(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Actualiza si un empleado tiene la cuenta bloqueada o no
     *
     * @param habilitada Indicador de cuenta habilitada
     * @param idCiaEmpleado Id del empleado
     */
    @Query(value = "UPDATE EmDatosSesion e SET e.habilitada = :habilitada WHERE e.idCiaEmpleado = :idCiaEmpleado")
    @Modifying
    void actualizarHabilitada(@Param("habilitada") Integer habilitada, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Si el empleado ya inicio sesión, devuelve true, en caso contrario, devuelve false
     *
     * @param idCiaEmpleado Id del empleado
     * @return boolean
     */
    boolean existsByEmpleado_IdCiaEmpleadoEquals(Integer idCiaEmpleado);

}