package es.futurespace.intranet.repository.permisos;


import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
@Repository
@Transactional
public interface PermisosRepository extends JpaRepository<CtTipoPermiso,Integer> {

    boolean existsByNombre(String nombre);

    List<CtTipoPermiso> findAll();


    /**
     * Método que devuelve los nombres de los permisos activos
     * @return una lista con los nombres de los permisos activos
     */
    @Query(value = "SELECT p from CtTipoPermiso p WHERE p.fechaBaja=null ")
    List<CtTipoPermiso> findByBajaNull();

}
