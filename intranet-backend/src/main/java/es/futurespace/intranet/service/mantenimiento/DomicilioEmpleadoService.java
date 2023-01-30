package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;

import java.util.List;

public interface DomicilioEmpleadoService {

    List<EmDomiciliosEmpleado> getAllAdress(Integer idCiaEmpleado);

    List<EmDomiciliosEmpleado> getAll();

    DomicilioDTO getHabitual(Integer idCiaEmpleado);

    DomicilioDTO getProvisional(Integer idCiaEmpleado);

    void update(DomicilioDTO domicilio, Integer userUidCia);

    void guardarDomicilio(DomicilioDTO domicilio, Integer userUidCia);

}
