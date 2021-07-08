package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class ClientesServiceImplTest {

    private final static int ID = 0;
    private final static String NAME = "TEST";

    @Mock
    private ClienteRepository clientesRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private ClientesServiceImpl clientesService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(clientesService,
                "clienteRepository",
                clientesRepository);
    }

    //Create
    @Test
    public void givenNullNameWhenCreateClienteThrowException() throws Exception {
        //Given
        CltClientes cliente = new CltClientes();
        cliente.setIdCliente(ID);

        when(clientesRepository.save(any())).thenReturn(null);
        when(clientesRepository.getOne(any())).thenReturn(null);

        //When
        Exception exception = null;
        try{
            clientesService.createCliente(cliente);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingNameWhenCreateClienteThenTrowException() throws Exception {
        //Given
        CltClientes cliente = new CltClientes();
        cliente.setIdCliente(ID);
        cliente.setNombre(NAME);

        CltClientes clienteAux = new CltClientes();
        clienteAux.setIdCliente(ID+1);
        clienteAux.setNombre(NAME);

        when(clientesRepository.save(any())).thenReturn(cliente);
        when(clientesRepository.findByNombreLike(any())).thenReturn(clienteAux);
        when(clientesRepository.getOne(any())).thenReturn(cliente);

        //When
        Exception exception = null;
        try{
            clientesService.createCliente(cliente);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidNotExistingNameWhenCreateClienteThenOk() throws Exception {
        //Given
        CltClientes cliente = new CltClientes();
        cliente.setIdCliente(-1);
        cliente.setNombre(NAME);

        when(clientesRepository.save(any())).thenReturn(cliente);
        when(clientesRepository.findByNombreLike(any())).thenReturn(cliente);
        when(clientesRepository.getOne(any())).thenReturn(cliente);

        //When
        CltClientes createdCliente = clientesService.createCliente(cliente);

        //Then
        Assert.assertEquals(cliente, createdCliente);
    }

    //UPDATE
    @Test
    public void givenNullIdWhenUpdateClienteThrowException(){
        //Given
        CltClientes cliente = new CltClientes();

        when(clientesRepository.getOne(any())).thenReturn(null);

        //When
        Exception exception = null;
        try{
            clientesService.updateCliente(cliente);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullNameWhenUpdateClienteThrowException(){
        //Given
        CltClientes cliente = new CltClientes();
        cliente.setIdCliente(ID);

        when(clientesRepository.getOne(any())).thenReturn(null);
        when(clientesRepository.findByIdCliente(any())).thenReturn(cliente);

        //When
        Exception exception = null;
        try{
            clientesService.updateCliente(cliente);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenNotExistingIdWhenUpdateClienteThrowException(){
        //Given
        CltClientes cliente = new CltClientes();

        when(clientesRepository.getOne(any())).thenReturn(null);
        when(clientesRepository.findByIdCliente(any())).thenReturn(null);

        //When
        Exception exception = null;
        try{
            clientesService.updateCliente(cliente);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenExistingNameWhenUpdateClienteThrowException(){
        //Given
        CltClientes cliente = new CltClientes();
        cliente.setIdCliente(ID);
        cliente.setNombre(NAME);

        CltClientes clienteAux = new CltClientes();
        clienteAux.setIdCliente(ID+1);
        clienteAux.setNombre(NAME);

        when(clientesRepository.getOne(any())).thenReturn(cliente);
        when(clientesRepository.findByIdCliente(any())).thenReturn(cliente);
        when(clientesRepository.findByNombreLike(any())).thenReturn(clienteAux);

        //When
        Exception exception = null;
        try{
            clientesService.updateCliente(cliente);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenNotExistingNameWhenUpdateClienteOk() throws IntranetException {
        //Given
        CltClientes cliente = new CltClientes();
        cliente.setIdCliente(ID);
        cliente.setNombre(NAME);

        when(clientesRepository.getOne(any())).thenReturn(cliente);
        when(clientesRepository.findByIdCliente(any())).thenReturn(cliente);
        when(clientesRepository.findByNombreLike(any())).thenReturn(null);

        //When
        CltClientes clienteUpdated = clientesService.updateCliente(cliente);

        //Then
        Assert.assertEquals(clienteUpdated, cliente);
    }

}