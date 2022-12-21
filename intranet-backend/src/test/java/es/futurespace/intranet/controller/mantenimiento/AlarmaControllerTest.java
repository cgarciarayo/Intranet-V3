package es.futurespace.intranet.controller.mantenimiento;

import com.fasterxml.jackson.databind.introspect.TypeResolutionContext;
import es.futurespace.intranet.controller.mantenimiento.AlarmaController;
import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.alarma.AlarmaService;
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

public class AlarmaControllerTest {

    @InjectMocks
    private AlarmaController alarmaController;

    @Mock
    private AlarmaService alarmaService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void createAlarmTest(){

        MockSecurityTest.mockSecurity();
        ResponseEntity<AlAlarmas> result = null;
        try {
            AlAlarmas alAlarmas = new AlAlarmas();
            alAlarmas.setIdAlarma(0);
            Mockito.when(alarmaService.createAlarma(Mockito.anyString(),Mockito.any())).thenReturn(alAlarmas);
            result=alarmaController.createAlarm(new AlAlarmas());
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void  getAllAlarmasTest(){


        List<AlAlarmas> result1,result2 = null;
        MockSecurityTest.mockSecurity();
        List<AlAlarmas> alAlarmasList = new ArrayList<>();
        alAlarmasList.add(new AlAlarmas());
        Mockito.when(alarmaService.getAllAlarmas(Mockito.anyString(), Mockito.anyBoolean())).thenReturn(alAlarmasList);
        result1 = alarmaController.getAllAlarmas(true);
        result2 = alarmaController.getAllAlarmas(false);

        Assert.assertTrue(!result1.isEmpty());
        Assert.assertTrue(!result2.isEmpty());
    }

    @Test
    public void updateAlarmaTest(){

        MockSecurityTest.mockSecurity();
        ResponseEntity<AlAlarmas> result = null;

        try{
            AlAlarmas alAlarmas = new AlAlarmas();
            alAlarmas.setIdAlarma(0);
            Mockito.when(alarmaService.updateAlarma(Mockito.anyString(),Mockito.any())).thenReturn(alAlarmas);
            result = alarmaController.updateAlarma(new AlAlarmas());
        } catch(IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void getAlarmaTest(){

        MockSecurityTest.mockSecurity();
        ResponseEntity<AlAlarmas> result = null;
        try {
            Integer idAlarma = Integer.valueOf(0);
            AlAlarmas alAlarmas = new AlAlarmas();
            Mockito.when(alarmaService.getAlarma(Mockito.anyString(),Mockito.anyInt())).thenReturn(alAlarmas);
            result = alarmaController.getAlarma(idAlarma);
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());

    }
    @Test
    public void deleteAlarmaTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<AlAlarmas> result = null;

        try{
            AlAlarmas alAlarmas = new AlAlarmas();
            Mockito.when(alarmaService.deleteAlarma(Mockito.anyString(),Mockito.anyInt())).thenReturn(alAlarmas);
            result=alarmaController.deleteAlarma(Integer.valueOf(0));
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
       // Assert.assertNotNull(result.getBody());

    }
}
