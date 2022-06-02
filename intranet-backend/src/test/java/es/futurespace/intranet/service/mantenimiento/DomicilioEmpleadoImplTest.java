package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

class DomicilioEmpleadoImplTest {

    @Mock
    private DomiciliosEmpleadoRepository repository;

    @InjectMocks
    private DomicilioEmpleadoImpl service;
    private Integer userUidCia;
    private EmDomiciliosEmpleado domicilio, domicilioNull, updateDomicilio;
    private DomicilioDTO domActu;
    private List<EmDomiciliosEmpleado> listaDomicilio;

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

        userUidCia = 9197;
        Date fecha = new Date(System.currentTimeMillis());
        domActu = new DomicilioDTO(2,9187,"Rigoberto House","28701",fecha,fecha,79,9,1,"Madrid");
        listaDomicilio = new ArrayList<>();
        listaDomicilio.add(domicilio);
        listaDomicilio.add(domicilio);
        updateDomicilio = new EmDomiciliosEmpleado(domicilio.getIdCiaEmpleado(),domicilio.getIdPais(),
                domicilio.getIdProvincia(), domicilio.getLocalidad(), domicilio.getCodigoPostal(),
                "Nueva Direccion", domicilio.getFechaFin(), domicilio.getFechaFin(),
                domicilio.getIdTipoDomicilio(), domicilio.getFechaAlta(), domicilio.getIdCiaUsuarioAlta() );



    }
    /** TEST's DEL METODO getProvisional **/
    @Test
    void testGetProvisional() {

        when(repository.getProvisionalAdress(domicilio.getIdCiaEmpleado())).thenReturn(domicilio);
        assertNotNull(service.getProvisional(domicilio.getIdCiaEmpleado()));
    }

    @Test
    void testGetProvisionalNull() {

        when(repository.getProvisionalAdress(domicilio.getIdCiaEmpleado())).thenReturn(null);
        assertNull(service.getProvisional(domicilio.getIdCiaEmpleado()));
    }
    /** TEST's DEL METODO getHabitual **/
    @Test
    void testGetHabitual() {

        when(repository.getHabitualAdress(domicilio.getIdCiaEmpleado())).thenReturn(domicilio);
        assertNotNull(service.getHabitual(domicilio.getIdCiaEmpleado()));
    }

    @Test
    void testGetHabitualNull() {

        when(repository.getHabitualAdress(domicilio.getIdCiaEmpleado())).thenReturn(null);
        assertNull(service.getHabitual(domicilio.getIdCiaEmpleado()));
    }

    /** TEST's DEL METODO update **/

    @Test
    void testUpdate() {
        when(repository.getOne(domicilio.getIdDomicilio())).thenReturn(domicilio);
        assertNotEquals(domicilio, repository.getOne(domicilio.getIdDomicilio()));
    }

    /** TEST's DEL METODO newAdress **/
    @Test
    void testNewAddress(){
        repository.save(domicilio);
        when(repository.getOne(domicilio.getIdCiaEmpleado())).thenReturn(domicilio);
        assertEquals(domicilio, repository.getOne(domicilio.getIdCiaEmpleado()));
    }

    /** TEST's DEL METODO getAllAdress **/
    @Test
    void testGetAllAdress(){

        when(repository.getAllAdress(domicilio.getIdCiaEmpleado())).thenReturn(listaDomicilio);
        assertEquals(listaDomicilio,service.getAllAdress(domicilio.getIdCiaEmpleado()));

    }

    /** TEST's DEL METODO getAll **/
    @Test
    void testGetAll(){
        when(repository.findAll()).thenReturn(listaDomicilio);
        assertEquals(listaDomicilio,service.getAll());
    }
}