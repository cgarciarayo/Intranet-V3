package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import junit.framework.TestCase;
import org.junit.*;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;

import static org.mockito.Mockito.when;

public class DomicilioEmpleadoImplTest extends TestCase {

    @InjectMocks
    EmDomiciliosEmpleado emDomiciliosEmpleado;

    @BeforeEach
    void setup() {
        //DomiciliosEmpleadoRepository hace una consulta a getHabitualAdress(idCiaEmpleado)
        // y devuelve un objeto EM_DOMICILIOS_EMPLEADO
        DomiciliosEmpleadoRepository domiciliosEmpleadoRepository;
        Integer idCiaEmpleado;

    }
    /*@Test
    void testGetHabitual() {
        when();
        assertEquals();
    }*/
}