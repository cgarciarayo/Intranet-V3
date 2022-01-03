package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import java.util.List;

public interface DomicilioEmpleadoService {

    List<EmDomiciliosEmpleado> getAllAdress(Integer idCiaEmpleado);
    List<EmDomiciliosEmpleado> getAll();
    EmDomiciliosEmpleado getHabitual(Integer idCiaEmpleado);
    EmDomiciliosEmpleado getProvisional(Integer idCiaEmpleado);
    void update(EmDomiciliosEmpleado domicilio);
    void newAdress(EmDomiciliosEmpleado domicilio);

}
