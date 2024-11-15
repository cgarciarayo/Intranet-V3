package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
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
public class GestionTarjetasControllerTest{

    @InjectMocks
    GestionTarjetasController gestionTarjetasController;

    @Mock
    GestionTarjetasService gestionTarjetasService;

    @Test
    public void testGetAllActiveEmployeeCards() {
        /*MockSecurityTest.mockSecurity();
        List<AcTarjetas> acTarjetas = new ArrayList<>();
        acTarjetas.add(new AcTarjetas());
        ResponseEntity<List<AcTarjetas>> result = null;

        try{
            Mockito.when(gestionTarjetasService.getAllActiveEmployeeCards()).thenReturn(acTarjetas);
            result=gestionTarjetasController.getAllActiveEmployeeCards();
        } catch (Exception e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());*/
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
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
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
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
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
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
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
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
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
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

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
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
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
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK,result.getStatusCode());
        Assertions.assertNull(result.getBody());
    }

    @Test
    public void testDeleteTarjetasEmpleados() {
        /*MockSecurityTest.mockSecurity();
        AcTarjetas acTarjetas = new AcTarjetas();
        Integer id = Integer.valueOf(0);
        ResponseEntity<Void> result = null;

        try {
            Mockito.when(gestionTarjetasService.deleteCardForEmployee(Mockito.anyInt(),Mockito.any())).thenReturn(acTarjetas);
            result=gestionTarjetasController.deleteTarjetasEmpleados(id);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK,result.getStatusCode());
        Assertions.assertNull(result.getBody());*/
    }
}