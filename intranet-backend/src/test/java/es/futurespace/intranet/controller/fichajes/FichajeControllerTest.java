package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.controller.fichajes.FichajesController;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;

import es.futurespace.intranet.service.fichajes.FichajeOnlineService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * Clase de test encargada de reproducir el comportamiento de FichajeController
 */
public class FichajeControllerTest {

    @InjectMocks
    private FichajesController fichajesController;

    @Mock
    private FichajeOnlineService fichajeOnlineService;

    @Before
    public void init(){ MockitoAnnotations.initMocks(this);
    }

    @Test
    public void newAcFichajesRegisterTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<AcFichajes> result = null;

    }
    @Test
    @Ignore
    public void checkConnectionStateTest(){


        MockSecurityTest.mockSecurity();
        ResponseEntity<AcFichajes> result = null;

        try{
            AcFichajes acFichajes = new AcFichajes();
            Mockito.when(fichajeOnlineService.getLastConnexion(Mockito.any(),Mockito.any())).thenReturn(acFichajes);
            result = fichajesController.checkConnectionState();
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);

    }

    @Test
    public void getDatabaseCurrentTimestampTest(){

        Date currentTimestamp = new Date();
        MockSecurityTest.mockSecurity();
        Mockito.when(fichajeOnlineService.getDatabaseCurrentTimestamp()).thenReturn(currentTimestamp);

        ResponseEntity<Date> result = null;

        try{
            result=fichajesController.getDatabaseCurrentTimestamp();
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());

    }

    @Test
    public void lastSignInByTypeTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<Date> result = null;
        Date lastfichaje = new Date();
        try{
            Mockito.when(fichajeOnlineService.getLastConnectionDateByType(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(lastfichaje);
            result = fichajesController.lastSignInByType(Integer.valueOf(0));
        } catch (IntranetException e){
            Assert.fail();
        }
    }

    @Test
    public void tiemposPausaTest(){

        List<Date> tiemposPausa = new ArrayList<>();
        tiemposPausa.add(new Date());

        MockSecurityTest.mockSecurity();
        Mockito.when(fichajeOnlineService.getTimesPause(Mockito.anyInt())).thenReturn(tiemposPausa);

        ResponseEntity<List<Date>> result=null;

        try{
            result=fichajesController.tiemposPausa();
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());

    }
}
