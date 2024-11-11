package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.DomicilioEmpleadoService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class DomiciliosEmpleadoControllerTest{

    @InjectMocks
    private DomiciliosEmpleadoController domiciliosEmpleadoController;

    @Mock
    private DomicilioEmpleadoService domicilioEmpleadoService;

    /**
     * Mock DomicilioDTO
     * @return DomicilioDTO
     */
    private DomicilioDTO mockDomicilioDTO() {
        DomicilioDTO domicilioDTO = new DomicilioDTO();
        domicilioDTO.setIdDomicilio(0);
        domicilioDTO.setIdCiaEmpleado(0);
        return domicilioDTO;
    }

    @Test
    public void testGetAll() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmDomiciliosEmpleado>> result = null;

        try {
            List<EmDomiciliosEmpleado> emDomiciliosEmpleadoList = new ArrayList<>();
            emDomiciliosEmpleadoList.add(new EmDomiciliosEmpleado());
            Mockito.when(domicilioEmpleadoService.getAll()).thenReturn(emDomiciliosEmpleadoList);

            result = domiciliosEmpleadoController.getAll();
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetHabitual() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<DomicilioDTO> result = null;

        try {
            DomicilioDTO domicilioDTO = new DomicilioDTO();
            Mockito.when(domicilioEmpleadoService.getHabitual(Mockito.any())).thenReturn(domicilioDTO);
            result = domiciliosEmpleadoController.getHabitual(0,0);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetProvisional() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<DomicilioDTO> result = null;

        try {
            DomicilioDTO domicilioDTO = new DomicilioDTO();
            Mockito.when(domicilioEmpleadoService.getProvisional(Mockito.any())).thenReturn(domicilioDTO);
            result = domiciliosEmpleadoController.getProvisional(0,0);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }



     @Test
    public void testNewAddress() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        try {
            Mockito.doNothing().when(domicilioEmpleadoService).guardarDomicilio(Mockito.any(),Mockito.anyInt());
            result = domiciliosEmpleadoController.newAddress(mockDomicilioDTO(),0);
        } catch (Exception e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }



    @Test
    public void testUpdateAddress() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;

        try {
            Mockito.doNothing().when(domicilioEmpleadoService).update(Mockito.any(), Mockito.any());
            result = domiciliosEmpleadoController.updateAddress(mockDomicilioDTO(),0);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }


}