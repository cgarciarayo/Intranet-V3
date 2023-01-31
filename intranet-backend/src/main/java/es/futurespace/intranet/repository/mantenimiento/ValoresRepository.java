package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtValores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
public interface ValoresRepository extends JpaRepository<CtValores, Integer> {


    @Query("SELECT ct from CtValores ct where ct.idValor = :idValores")
    CtValores findCtValoresById(@Param("idValores")Integer idValores);

    @Query("SELECT ct.valor from CtValores ct where ct.idValor = :idValores")
    int findCtValoresValueById(@Param("idValores") Integer idValores);

    @Query("SELECT value.valor from CtValores value where value.tipo = ?001 AND value.clave like :key")
    String getDaysValidationByClave(@Param("key") String key);

    @Query("SELECT value from CtValores value where value.tipo = ?001")
    List<CtValores> getValoresByTipoString(); //Función intermedia para tratar la función de "getDaysValidationByClave"

    @Transactional
    @Modifying
    @Query(value = "DELETE FROM CtValores p WHERE p.idValor = ?1")
    int deleteValores(@Param("idValores") Integer idValores); //Al ser un cambio en la BD, no se lleva a Caché

    /* Devuelve una lista con los tipos de desarrollo*/
    @Query(value = "SELECT td FROM CtValores td")
    List<CtValores> findAllFilterActives();

    @Modifying
    @javax.transaction.Transactional
    @Query(value = "UPDATE CtValores ct SET ct.descripcion = :descripcion," +
            "ct.tipo =:tipo," + "ct.clave =:clave," + "ct.valor =:valor," +
            " ct.idCiaUsuarioModi = :idCiaUsuarioModificacion" +
            " WHERE ct.idValor = :idValores")
    void updateValores(@Param("idValores") Integer idValores,
                       @Param("descripcion") String descripcion,
                       @Param("tipo") Integer tipo,
                       @Param("clave") String clave,
                       @Param("valor") Integer valor,
                       @Param("idCiaUsuarioModificacion") Integer idCiaUsuarioModificacion);

    Optional<CtValores> findByClaveAndTipo(String clave, Integer tipo);

    boolean existsByClave(String clave);
}
