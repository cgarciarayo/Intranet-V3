package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.DomicilioEmpleadoService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

public class DomiciliosEmpleadoControllerTest{

    @InjectMocks
    private DomiciliosEmpleadoController domiciliosEmpleadoController;

    @Mock
    private DomicilioEmpleadoService domicilioEmpleadoService;

    @Before
    public void setUp(){
    }

    @Test
    public void testGetAll() {
        MockSecurityTest.mockSecurity();
        EmDomiciliosEmpleado emDomiciliosEmpleado = new EmDomiciliosEmpleado();
        List<EmDomiciliosEmpleado> emDomiciliosEmpleadoList = Arrays.asList(emDomiciliosEmpleado);
        ResponseEntity<List<EmDomiciliosEmpleado>> result = null;

        try {
            Mockito.when(domicilioEmpleadoService.getAll()).thenReturn(emDomiciliosEmpleadoList);
            result = domiciliosEmpleadoController.getAll();
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetHabitual() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<DomicilioDTO> result = null;

        try {
            Integer idCiaEmpleado = Integer.valueOf(0);
            DomicilioDTO domicilioDTO = new DomicilioDTO();
            Mockito.when(domicilioEmpleadoService.getHabitual(idCiaEmpleado)).thenReturn(domicilioDTO);
            result = domiciliosEmpleadoController.getHabitual(Integer.valueOf(0));
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetProvisional() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<DomicilioDTO> result = null;

        try {
            Integer idCiaEmpleado = Integer.valueOf(0);
            DomicilioDTO domicilioDTO = new DomicilioDTO();
            Mockito.when(domicilioEmpleadoService.getProvisional(idCiaEmpleado)).thenReturn(domicilioDTO);
            result = domiciliosEmpleadoController.getProvisional(Integer.valueOf(0));
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetAllAdress() {
        MockSecurityTest.mockSecurity();
        EmDomiciliosEmpleado emDomiciliosEmpleado = new EmDomiciliosEmpleado();
        List<EmDomiciliosEmpleado> emDomiciliosEmpleadoList = Arrays.asList(emDomiciliosEmpleado);
        ResponseEntity<List<EmDomiciliosEmpleado>> result = null;

        try {
            Integer idCiaEmpleado = Integer.valueOf(0);
            DomicilioDTO domicilioDTO = new DomicilioDTO();
            Mockito.when(domicilioEmpleadoService.getAllAdress(idCiaEmpleado)).thenReturn(emDomiciliosEmpleadoList);
            result = domiciliosEmpleadoController.getAllAdress(Integer.valueOf(0));
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    @Ignore
    public void testNewAdress() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<DomicilioDTO> result = null;
        DomicilioDTO domicilioDTO = new DomicilioDTO();
        domicilioDTO.setIdDomicilio(0);

        try {
           // Mockito.when(domicilioEmpleadoService.newAdress(Mockito.any(),Mockito.any()));
            result = domiciliosEmpleadoController.newAdress(new DomicilioDTO());
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);

    }

    @Test
    @Ignore
    public void testUpdateAdress() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<DomicilioDTO> result = null;
        DomicilioDTO domicilioDTO = new DomicilioDTO();
        domicilioDTO.setIdDomicilio(0);

        try {
            // Mockito.when(domicilioEmpleadoService.update(Mockito.any(),Mockito.anyInt()));

            result = domiciliosEmpleadoController.updateAdress(domicilioDTO);
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);

    }
}