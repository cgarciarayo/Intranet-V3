package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.alarma.AlarmaService;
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
public class AlarmaControllerTest {

    @InjectMocks
    private AlarmaController alarmaController;

    @Mock
    private AlarmaService alarmaService;

    @Test
    public void createAlarmTest(){

        ResponseEntity<AlAlarmas> result = null;
        try {
            AlAlarmas alAlarmas = new AlAlarmas();
            alAlarmas.setIdAlarma(0);
            Mockito.when(alarmaService.createAlarma(Mockito.any())).thenReturn(alAlarmas);
            result=alarmaController.createAlarm(new AlAlarmas());
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void  getAllAlarmasTest(){


        List<AlAlarmas> result1 = null,result2 = null;

        List<AlAlarmas> alAlarmasList = new ArrayList<>();
        alAlarmasList.add(new AlAlarmas());
        Mockito.when(alarmaService.getAllAlarmas(Mockito.anyBoolean())).thenReturn(alAlarmasList);
        result1 = alarmaController.getAllAlarmas(true).getBody();
        result2 = alarmaController.getAllAlarmas(false).getBody();

        Assertions.assertTrue(!result1.isEmpty());
        Assertions.assertTrue(!result2.isEmpty());
    }

    @Test
    public void updateAlarmaTest(){

        ResponseEntity<AlAlarmas> result = null;

        try{
            AlAlarmas alAlarmas = new AlAlarmas();
            alAlarmas.setIdAlarma(0);
            Mockito.when(alarmaService.updateAlarma(Mockito.any())).thenReturn(alAlarmas);
            result = alarmaController.updateAlarma(new AlAlarmas());
        } catch(IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void getAlarmaTest(){

        ResponseEntity<AlAlarmas> result = null;
        try {
            AlAlarmas alAlarmas = new AlAlarmas();
            Mockito.when(alarmaService.getAlarma(Mockito.anyInt())).thenReturn(alAlarmas);
            result = alarmaController.getAlarma(0);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

    }
    @Test
    public void deleteAlarmaTest(){
        ResponseEntity<AlAlarmas> result = null;

        try{
            AlAlarmas alAlarmas = new AlAlarmas();
            Mockito.when(alarmaService.deleteAlarma(Mockito.anyInt())).thenReturn(alAlarmas);
            result=alarmaController.deleteAlarma(0);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}
