package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

public class GestionTarjetasControllerTest{

    @InjectMocks
    GestionTarjetasController gestionTarjetasController;

    @Mock
    GestionTarjetasService gestionTarjetasService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAllActiveEmployeeCards() {
        MockSecurityTest.mockSecurity();
        List<AcTarjetas> acTarjetas = new ArrayList<>();
        acTarjetas.add(new AcTarjetas());
        ResponseEntity<List<AcTarjetas>> result = null;

        try{
            Mockito.when(gestionTarjetasService.getAllActiveEmployeeCards()).thenReturn(acTarjetas);
            result=gestionTarjetasController.getAllActiveEmployeeCards();
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetAllCardsFromRaspberrys() {
        MockSecurityTest.mockSecurity();
        List<TarjetasControlAccesoDTO> tarjetasControlAccesoDTOS = new ArrayList<>();
        tarjetasControlAccesoDTOS.add(new TarjetasControlAccesoDTO());
        ResponseEntity<List<TarjetasControlAccesoDTO>> result = null;

        try{
            Mockito.when(gestionTarjetasService.getAllCardsFromRaspberrys()).thenReturn(tarjetasControlAccesoDTOS);
            result = gestionTarjetasController.getAllCardsFromRaspberrys();
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetAllActiveExternalUserCards() {
        MockSecurityTest.mockSecurity();
        List<AcTarjetasDTO> acTarjetasDTOS = new ArrayList<>();
        acTarjetasDTOS.add(new AcTarjetasDTO());
        ResponseEntity<List<AcTarjetasDTO>> result = null;

        try{
            Mockito.when(gestionTarjetasService.getAllActiveExternalUserCards()).thenReturn(acTarjetasDTOS);
            result=gestionTarjetasController.getAllActiveExternalUserCards();
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testCreateTemporaryEmployeeCard() {
        MockSecurityTest.mockSecurity();
        AcTarjetas acTarjetas = new AcTarjetas();
        ResponseEntity<AcTarjetas> result = null;

        acTarjetas.setIdCiaEmpleado(0);

        try {
            Mockito.when(gestionTarjetasService.createTemporaryEmployeeCard(Mockito.any())).thenReturn(acTarjetas);
            result=gestionTarjetasController.createTemporaryEmployeeCard(new AcTarjetas());
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testCreateExternalUserCard() {
        MockSecurityTest.mockSecurity();
        AcTarjetas acTarjetas= new AcTarjetas();
        ResponseEntity<AcTarjetas> result = null;
        acTarjetas.setIdUsuario(0);

        try {
            Mockito.when(gestionTarjetasService.createExternalUserCard(Mockito.any())).thenReturn(acTarjetas);
            result=gestionTarjetasController.createExternalUserCard(new AcTarjetas());
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testUpdateExternalUserCard() {
        MockSecurityTest.mockSecurity();
        AcTarjetas acTarjetas = new AcTarjetas();
        ResponseEntity<AcTarjetas> result = null;

        acTarjetas.setIdUsuario(0);

        try {
            Mockito.when(gestionTarjetasService.updateExternalUserCard(Mockito.any())).thenReturn(acTarjetas);
            result = gestionTarjetasController.updateExternalUserCard(new AcTarjetas());
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);

    }

    @Test
    public void testUpdateEmployeeCard() {
        MockSecurityTest.mockSecurity();
        AcTarjetas acTarjetas = new AcTarjetas();
        ResponseEntity<AcTarjetas> result = null;

        acTarjetas.setIdUsuario(0);

        try {
            Mockito.when(gestionTarjetasService.updateEmployeeCard(Mockito.any())).thenReturn(acTarjetas);
            result = gestionTarjetasController.updateEmployeeCard(new AcTarjetas());
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testDeleteTarjetasUsuarioExterno() {
        MockSecurityTest.mockSecurity();
        AcTarjetas acTarjetas= new AcTarjetas();
        Integer id = Integer.valueOf(0);
        ResponseEntity<Void> result = null;

        try {
            Mockito.when(gestionTarjetasService.deleteCardForExternalUser(Mockito.anyInt(),Mockito.any())).thenReturn(acTarjetas);
            result = gestionTarjetasController.deleteTarjetasUsuarioExterno(id);
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK,result.getStatusCode());
        Assert.assertTrue(result.getBody()==null);
    }

    @Test
    public void testDeleteTarjetasEmpleados() {
        MockSecurityTest.mockSecurity();
        AcTarjetas acTarjetas = new AcTarjetas();
        Integer id = Integer.valueOf(0);
        ResponseEntity<Void> result = null;

        try {
            Mockito.when(gestionTarjetasService.deleteCardForEmployee(Mockito.anyInt(),Mockito.any())).thenReturn(acTarjetas);
            result=gestionTarjetasController.deleteTarjetasEmpleados(id);
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK,result.getStatusCode());
        Assert.assertTrue(result.getBody()==null);
    }
}