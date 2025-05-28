package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import org.springframework.data.domain.Page;

import java.util.Date;
import java.util.Map;

public interface CoCompaniaService {
    //GetAllCompanias
    Page<CoCompania> getAllCompanias(int page, int size);

    //GET por idCompania
    CoCompania getIdCompania(Integer id);

    //GET por nombre igual o parcial
    Page<CoCompania> getCompaniasPorNombre(String nombre, int page, int size);

    //GET por cif
    CoCompania getCompaniaPorCif(String cif);

    //GET por codigo postal parcial o igual
    Page<CoCompania> getCompaniasPorCodigoPostal(String codigoPostal, int page, int size);

    //GET por idCiaEmpleado, fecha alta y fecha baja(null)
    Page<CoCompania> getCompaniasPorIdCiaEmpleadoYFechas(Integer idCiaEmpleado, String fechaAlta, String fechaBaja, int page, int size);

    //GET por idCiaEmpleado, fecha alta y fecha baja
    Page<CoCompania> getCompaniasPorIdCiaEmpleadoYFechasYBaja(Integer idCiaEmpleado, String fechaAlta, String fechaBaja, int page, int size);

    //GET por fecha modi mayor o igual que, no se usa porque siempre es null
    //Page<CoCompania> getCompaniasPorFechaModiMayorIgual(String fecha, int page, int size);

    //PATCH por idCompania
    CoCompania actualizarCompaniaPorId(Integer idCompania, CoCompania nuevosDatos);

    //PATCH por cif
    CoCompania actualizarPorCif(String cif, CoCompania nuevosDatos);

    //POST completo
    CoCompania crearCoCompania(CoCompania nuevaCompania);

}
