package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.ClientesService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class ClientesControllerTest {

    @InjectMocks
    private ClientesController clientesController;

    @Mock
    private ClientesService clientesService;

    @Test
    public void testGetClientsPageable() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Page<ClClientes>> result = null;
        Pageable pageable = PageRequest.of(0, 8);

        ClClientes cliente = new ClClientes();
        List<ClClientes> clientesList = new ArrayList<>();
        clientesList.add(cliente);
        Page<ClClientes> clientesPage = new PageImpl<>(clientesList, pageable, clientesList.size());

        try {
            Mockito.when(clientesService.getClientsPageable(Mockito.any(Pageable.class), Mockito.anyString()))
                    .thenReturn(clientesPage);
            result = clientesController.getClientsPageable(pageable, "Clientes",0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());

    }

    @Test
    public void testGetAllClientesInClientesLimitedDTO() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<ClienteLimitedDTO>> result = null;
        List<ClienteLimitedDTO> clienteLimitedDTOArrayList = new ArrayList<>();
        ClienteLimitedDTO clienteLimitedDTO = new ClienteLimitedDTO();
        clienteLimitedDTOArrayList.add(clienteLimitedDTO);

        try {
            Mockito.when(clientesService.getAllClientesInClientesLimitedDTO())
                    .thenReturn(clienteLimitedDTOArrayList);
            result = clientesController.getAllClientesInClientesLimitedDTO(0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertFalse(result.getBody().isEmpty());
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

            result = clientesController.getClientesByRTDTO(0);
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }


    @Test
    public void testGetClientesLimitedFromProjectsForCurrentUser() {

        ResponseEntity<List<ClienteLimitedDTO>> result1, result2 = null;
        ClienteLimitedDTO clienteLimitedDTO = new ClienteLimitedDTO();
        List<ClienteLimitedDTO> clienteLimitedDTOList = new ArrayList<>();
        clienteLimitedDTOList.add(clienteLimitedDTO);

        try {
            Mockito.when(clientesService.getClientesFromProjectsByCurrentUser(Mockito.anyBoolean()))
                    .thenReturn(clienteLimitedDTOList);

            result1 = clientesController.getClientesLimitedFromProjectsForCurrentUser(true,0);
            result2 = clientesController.getClientesLimitedFromProjectsForCurrentUser(false,0);

        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assertions.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assertions.assertFalse(result1.getBody().isEmpty());

        Assertions.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assertions.assertFalse(result2.getBody().isEmpty());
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

            result = clientesController.createCliente(new ClClientes(),0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(result);
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    /*@Test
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
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }*/
}