package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class ContactosServiceImplTest {

    private final static int ID = 0;

    @Mock
    private ContactosRepository contactosRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private ContactosServiceImpl contactosService;

    @Before
    public void init(){

        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(contactosService,
                "contactosRepository",
                contactosRepository);
    }

    //Create
    @Test
    public void givenNullClienteWhenCreateContactoThrowException() throws Exception {
        //EmEmpleados
        PowerMockito.mockStatic(SecurityUtils.class);
        EmEmpleados empleado = new EmEmpleados();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        CltClientes cliente = new CltClientes();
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
    public void givenNotExistingContactoWhenCreateContactoThenOk() throws Exception {
        //EmEmpleados
        PowerMockito.mockStatic(SecurityUtils.class);
        EmEmpleados empleado = new EmEmpleados();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        contacto.setIdContacto(ID);
        CltClientes cliente = new CltClientes();
        cliente.setIdCliente(ID);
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
        //EmEmpleados
        PowerMockito.mockStatic(SecurityUtils.class);
        EmEmpleados empleado = new EmEmpleados();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        CltClientes cliente = new CltClientes();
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
        //EmEmpleados
        PowerMockito.mockStatic(SecurityUtils.class);
        EmEmpleados empleado = new EmEmpleados();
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
        //EmEmpleados
        PowerMockito.mockStatic(SecurityUtils.class);
        EmEmpleados empleado = new EmEmpleados();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        contacto.setIdContacto(ID);
        CltClientes cliente = new CltClientes();
        cliente.setIdCliente(ID);
        contacto.setCliente(cliente);

        //When
        when(contactosRepository.findById(any())).thenReturn(Optional.of(contacto));
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        when(contactosRepository.save(contacto)).thenReturn(contacto);
        CtContactos updatedContacto = contactosService.updateContacto(contacto);

        //Then
        Assert.assertEquals(contacto, updatedContacto);
    }

    //DELETE
    @Test
    public void givenNonExistingContactoWhenDeleteContactoThenReturnOK(){
        //EmEmpleados
        PowerMockito.mockStatic(SecurityUtils.class);
        EmEmpleados empleado = new EmEmpleados();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        CltClientes cliente = new CltClientes();
        contacto.setCliente(cliente);
        cliente.setIdCliente(1);
        contacto.setIdContacto(ID);



        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        when(contactosRepository.findById(ID)).thenReturn(java.util.Optional.of(contacto));
        when(contactosRepository.removeContactoByIdAndCliente(contacto.getIdContacto(),cliente.getIdCliente())).thenReturn(0);
        when(contactosRepository.removeContactoByIdAndClienteHistoric(contacto.getIdContacto(),cliente.getIdCliente())).thenReturn(0);
        Exception exception = null;
        int resultado=0;
        try{
            resultado = contactosService.deleteContacto(contacto.getIdContacto(),cliente.getIdCliente());
        } catch (IntranetException e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(resultado, 0);
    }

    @Test
    public void givenExistingContactoWhenDeleteContactoThenOk() throws Exception {
        //EmEmpleados
        PowerMockito.mockStatic(SecurityUtils.class);
        EmEmpleados empleado = new EmEmpleados();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");

        //Given
        CtContactos contacto = new CtContactos();
        CltClientes cliente = new CltClientes();
        contacto.setCliente(cliente);
        cliente.setIdCliente(1);
        contacto.setIdContacto(ID);

        when(contactosRepository.findById(ID)).thenReturn(java.util.Optional.of(contacto));

        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        Exception exception = null;
        try{
        contactosService.deleteContacto(contacto.getIdContacto(),cliente.getIdCliente());
        } catch (IntranetException e) {
            exception = e;
        }

        //Then
        Assert.assertNull(exception); // No exception
    }
}