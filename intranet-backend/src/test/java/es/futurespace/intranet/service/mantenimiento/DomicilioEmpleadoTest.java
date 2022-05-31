package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class DomicilioEmpleadoTest {

    @Mock
    private DomiciliosEmpleadoRepository repository;

    @InjectMocks
    private DomicilioEmpleadoImpl service;

    private EmDomiciliosEmpleado domicilio;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.initMocks(this);

        domicilio = new EmDomiciliosEmpleado();
        domicilio.setIdTipoDomicilio(2);
        domicilio.setIdCiaEmpleado(9187);
        domicilio.setIdProvincia(9);
        domicilio.setIdPais(79);
        domicilio.setCodigoPostal("28701");
        domicilio.setDireccion("Av de valdelasfuentes 34");
        domicilio.setLocalidad("Sanse");
    }

    @Test
    void getProvisional() {

        when(repository.getProvisionalAdress(domicilio.getIdCiaEmpleado())).thenReturn(domicilio);
        assertNotNull(service.getProvisional(domicilio.getIdCiaEmpleado()));
    }
}
