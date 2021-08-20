package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.fichajes.GestionTarjetasRepository;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosServiceImpl;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestionTarjetasServiceImpl implements GestionTarjetasService {

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(EmpleadosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String CREATE = "create";
    private static final String UPDATE = "update";
    private static final String CONFIRM = "confirm";

    private final GestionTarjetasRepository gestionTarjetasRepository;

    @Autowired
    public GestionTarjetasServiceImpl (GestionTarjetasRepository gestionTarjetasRepository){
        this.gestionTarjetasRepository = gestionTarjetasRepository;

    }

    public List<EmEmpleados> getEmployeeCards (){

        List<EmEmpleados> tarjetasEmpleados;

        try{
            // Obtiene los empleados activos desde la vista de mantenimiento "Empleados"

                tarjetasEmpleados = gestionTarjetasRepository.getAllActiveEmployeesWithCard();

                // Obtiene los empleados activos con campos campados desde cualquier otra vista

        }catch (Exception e){
            log.error("Error getting list of employees", e);
            throw e;
        }
        return tarjetasEmpleados;
    }

}
