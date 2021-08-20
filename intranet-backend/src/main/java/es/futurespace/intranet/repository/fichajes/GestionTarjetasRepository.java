package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface GestionTarjetasRepository  extends JpaRepository<EmEmpleados, Integer> {


    //Obtiene una lista de empleados activos con tarjeta de empleado en el momento de la consulta
    @Query("SELECT e FROM EmEmpleados e WHERE (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE AND e.tarjeta IS NOT NULL)")
    List<EmEmpleados> getAllActiveEmployeesWithCard();
}
