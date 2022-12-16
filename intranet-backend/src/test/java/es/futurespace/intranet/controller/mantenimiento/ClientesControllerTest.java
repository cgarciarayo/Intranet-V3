package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.ClientesService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClientesControllerTest{

    @InjectMocks
    private ClientesController clientesController;

    @Mock
    private ClientesService clientesService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetClientsPageable() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Page<ClClientes>> result = null;
        Pageable pageable = PageRequest.of(0, 8);;

        ClClientes cliente = new ClClientes();
        List<ClClientes> clientesList = new ArrayList<>();
        clientesList.add(cliente);
        Page<ClClientes> clientesPage = new PageImpl<>(clientesList, pageable, clientesList.size());

        try {
            Mockito.when(clientesService.getClientsPageable(Mockito.any(Pageable.class), Mockito.anyString()))
                    .thenReturn(clientesPage);
            result = clientesController.getClientsPageable(pageable , "Clientes");
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(clientesPage.getContent() != null);
    }

    @Test
    public void testGetAllClientesInClientesLimitedDTO() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<ClienteLimitedDTO>> result = null;
        List<ClienteLimitedDTO> clienteLimitedDTOArrayList = new ArrayList<>();
        ClienteLimitedDTO clienteLimitedDTO = new ClienteLimitedDTO();
        clienteLimitedDTOArrayList.add(clienteLimitedDTO);

        Mockito.when(clientesService.getAllClientesInClientesLimitedDTO())
                .thenReturn(clienteLimitedDTOArrayList);
        result = clientesController.getAllClientesInClientesLimitedDTO();

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetClientesByIdPojectsDTO() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<ClienteLimitedDTO>> result = null;
        List<ClienteLimitedDTO> clienteLimitedDTOS = new ArrayList<>();
        ClienteLimitedDTO clienteLimitedDTO = new ClienteLimitedDTO();
        clienteLimitedDTOS.add(clienteLimitedDTO);

        try {
            Mockito.when(clientesService.getClientesByIdProjectsDTO(Mockito.anyList()))
                    .thenReturn(clienteLimitedDTOS);

            result = clientesController.getClientesByIdPojectsDTO(Arrays.asList(0));

        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetClientesByRTDTO() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<ClienteLimitedDTO>> result = null;
        ClienteLimitedDTO clienteLimitedDTO = new ClienteLimitedDTO();
        List<ClienteLimitedDTO> clienteLimitedDTOList = new ArrayList<>();
        clienteLimitedDTOList.add(clienteLimitedDTO);

        try {
            Mockito.when(clientesService.getClientesByRT(Mockito.anyInt()))
                    .thenReturn(clienteLimitedDTOList);

            result = clientesController.getClientesByRTDTO();
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }
    @Test
    public void testGetClientesByRCDTO() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<ClienteLimitedDTO>> result = null;
        ClienteLimitedDTO clienteLimitedDTO = new ClienteLimitedDTO();
        List<ClienteLimitedDTO> clienteLimitedDTOList = new ArrayList<>();
        clienteLimitedDTOList.add(clienteLimitedDTO);

        try {
            Mockito.when(clientesService.getClientesByRC(Mockito.anyInt()))
                    .thenReturn(clienteLimitedDTOList);

            result = clientesController.getClientesByRCDTO();
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetClientesLimitedFromProjectsForCurrentUser() {

        MockSecurityTest.mockSecurity();

        ResponseEntity<List<ClienteLimitedDTO>> result1, result2 = null;
        ClienteLimitedDTO clienteLimitedDTO = new ClienteLimitedDTO();
        List<ClienteLimitedDTO> clienteLimitedDTOList = new ArrayList<>();
        clienteLimitedDTOList.add(clienteLimitedDTO);

        try {
            Mockito.when(clientesService.getClientesFromProjectsByCurrentUser(Mockito.anyBoolean()))
                    .thenReturn(clienteLimitedDTOList);

            result1 = clientesController.getClientesLimitedFromProjectsForCurrentUser(true);
            result2 = clientesController.getClientesLimitedFromProjectsForCurrentUser(false);

        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertTrue(!result1.getBody().isEmpty());

        Assert.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assert.assertTrue(!result2.getBody().isEmpty());
    }
    @Test
    public void testCreateCliente() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<ClClientes> result = null;


        try {
            ClClientes clientes = new ClClientes();
            clientes.setIdCliente(0);
            Mockito.when(clientesService.createCliente(Mockito.any()))
                    .thenReturn(clientes);

            result = clientesController.createCliente(new ClClientes());
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertTrue(result != null);
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
    }

    @Test
    public void testUpdateCliente() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<ClClientes> result = null;

        try {
            ClClientes clientes = new ClClientes();
            clientes.setIdCliente(0);

            Mockito.when(clientesService.updateCliente(Mockito.any()))
                    .thenReturn(clientes);

            result = clientesController.updateCliente(clientes);
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }
}