package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.entity.mantenimiento.Cliente;
import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ContactosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import java.math.BigDecimal;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class ContactosServiceImplTest {

    private final static String DESCRIPTION = "descripcion";
    private final static String ID_USER = "id";
    private final static int ID = 0;
    private final static BigDecimal COST_PER_HOUR = new BigDecimal(10);

    @Mock
    private ContactosRepository contactosRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private ContactosServiceImpl contactosService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    //Create
    @Test
    public void givenNullClienteWhenCreateContactoThrowException() throws Exception {
        //Empleado
        PowerMockito.mockStatic(SecurityUtils.class);
        Empleado empleado = new Empleado();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        Cliente cliente = new Cliente();
        contacto.setCliente(cliente);

        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        Exception exception = null;
        try{
            CtContactos createContacto = contactosService.createContacto(contacto);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingContactoWhenCreateContactoThrowEx() throws Exception {
        //Empleado
        PowerMockito.mockStatic(SecurityUtils.class);
        Empleado empleado = new Empleado();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        contacto.setIdContacto(ID);
        Cliente cliente = new Cliente();
        cliente.setId(0L);
        contacto.setCliente(cliente);

        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        Exception exception = null;
        try{
            CtContactos createdContacto = contactosService.createContacto(contacto);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingContactoWhenCreateContactoThenOk() throws Exception {
        //Empleado
        PowerMockito.mockStatic(SecurityUtils.class);
        Empleado empleado = new Empleado();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        contacto.setIdContacto(ID);
        Cliente cliente = new Cliente();
        cliente.setId(0L);
        contacto.setCliente(cliente);

        //When
        when(contactosRepository.save(contacto)).thenReturn(contacto);
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        CtContactos createdContactos = contactosService.createContacto(contacto);

        //Then
        Assert.assertEquals(contacto, createdContactos);
    }

    //UPDATE
    @Test
    public void givenNullClienteWhenUpdateContactoThrowException(){
        //Empleado
        PowerMockito.mockStatic(SecurityUtils.class);
        Empleado empleado = new Empleado();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        Cliente cliente = new Cliente();
        contacto.setCliente(cliente);

        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        Exception exception = null;
        try{
            CtContactos updatedContacto = contactosService.updateContacto(contacto);
        } catch (IntranetException e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingContactoWhenUpdateContactoThrowException(){
        //Empleado
        PowerMockito.mockStatic(SecurityUtils.class);
        Empleado empleado = new Empleado();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        contacto.setIdContacto(ID);


        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        Exception exception = null;
        try{
            CtContactos updatedContacto = contactosService.updateContacto(contacto);
        } catch (IntranetException e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingContactoWhenUpdateContactoThenOk() throws Exception {
        //Empleado
        PowerMockito.mockStatic(SecurityUtils.class);
        Empleado empleado = new Empleado();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        contacto.setIdContacto(ID);
        Cliente cliente = new Cliente();
        cliente.setId(0L);
        contacto.setCliente(cliente);

        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        when(contactosRepository.save(contacto)).thenReturn(contacto);
        CtContactos updatedContacto = contactosService.updateContacto(contacto);

        //Then
        Assert.assertEquals(contacto, updatedContacto);
    }

    //DELETE
    @Test
    public void givenNonExistingContactoWhenDeleteContactoThenReturnOK(){
        //Empleado
        PowerMockito.mockStatic(SecurityUtils.class);
        Empleado empleado = new Empleado();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        Cliente cliente = new Cliente();
        contacto.setCliente(cliente);
        cliente.setId(1L);
        contacto.setIdContacto(ID);



        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        when(contactosRepository.findById(ID)).thenReturn(java.util.Optional.of(contacto));
        when(contactosRepository.removeContactoByIdAndCliente(contacto.getIdContacto(),cliente.getId())).thenReturn(0);
        when(contactosRepository.removeContactoByIdAndClienteHistoric(contacto.getIdContacto(),cliente.getId())).thenReturn(0);
        Exception exception = null;
        int resultado=0;
        try{
            resultado = contactosService.deleteContacto(contacto.getIdContacto(),cliente.getId());
        } catch (IntranetException e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(resultado, 0);
    }

    @Test
    public void givenExistingContactoWhenDeleteContactoThenOk() throws Exception {
        //Empleado
        PowerMockito.mockStatic(SecurityUtils.class);
        Empleado empleado = new Empleado();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        Cliente cliente = new Cliente();
        contacto.setCliente(cliente);
        cliente.setId(1L);
        contacto.setIdContacto(ID);

        when(contactosRepository.findById(ID)).thenReturn(java.util.Optional.of(contacto));

        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        Exception exception = null;
        try{
        contactosService.deleteContacto(contacto.getIdContacto(),cliente.getId());
        } catch (IntranetException e) {
            exception = e;
        }

        //Then
        Assert.assertNull(exception); // No exception
    }
}