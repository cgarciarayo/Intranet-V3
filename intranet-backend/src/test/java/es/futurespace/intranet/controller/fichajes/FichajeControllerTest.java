package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.fichajes.FichajeOnlineService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;


/**
 * Clase de test encargada de reproducir el comportamiento de FichajeController
 */
@ExtendWith(MockitoExtension.class)
public class FichajeControllerTest {

    @InjectMocks
    private FichajesController fichajesController;

    @Mock
    private FichajeOnlineService fichajeOnlineService;

    @Test
    public void newAcFichajesRegisterTest(){

        MockSecurityTest.mockSecurity();
        String tipoFichaje = StringUtils.EMPTY;
        AcFichajes acFichajes = new AcFichajes();
        ResponseEntity<AcFichajes> result = null;


        try {
            Mockito.when(fichajeOnlineService.setNewFichajeOnline(Mockito.any(), Mockito.anyString())).thenReturn(acFichajes);
            result = fichajesController.newAcFichajesRegister(tipoFichaje);
        } catch (IntranetException e){
            Assertions.fail();
        } catch (Exception e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());


    }
    @Test
    public void checkConnectionStateTest(){

        MockSecurityTest.mockSecurity();
        ResponseEntity<AcFichajes> result = null;
        AcFichajes acFichajes = new AcFichajes();

        try{

            Mockito.when(fichajeOnlineService.getLastConnexion(Mockito.any(),Mockito.anyInt())).thenReturn(acFichajes);
            result = fichajesController.checkConnectionState();
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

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
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void lastSignInByTypeTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<Date> result = null;
        Date lastfichaje = new Date();
        try{
            Mockito.when(fichajeOnlineService.getLastConnectionDateByType(Mockito.any(),Mockito.anyInt(),Mockito.any())).thenReturn(lastfichaje);
            result = fichajesController.lastSignInByType(Integer.valueOf(0));
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void tiemposPausaTest(){

        List<Date> tiemposPausa = new ArrayList<>();
        tiemposPausa.add(new Date());

        MockSecurityTest.mockSecurity();
        try {
            Mockito.when(fichajeOnlineService.getTimesPause(Mockito.anyInt())).thenReturn(tiemposPausa);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        ResponseEntity<List<Date>> result=null;

        try{
            result=fichajesController.tiemposPausa();
        } catch (IntranetException e){
            Assertions.fail(e.getLocalizedMessage());
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());

    }

    @Test
    public void getAllFichajesByIdCiaTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<Pair<Pair<Integer, String>, List<AcFichajes>>>> response = null;
        List<Pair<Pair<Integer, String>, List<AcFichajes>>> result = new ArrayList<>();
        List<Integer> integerList = Arrays.asList(0,1,2);
        java.sql.Date fechaInicio = new java.sql.Date(System.currentTimeMillis());
        java.sql.Date fechaFin = new java.sql.Date(System.currentTimeMillis());
        try {
            Mockito.when(fichajeOnlineService.getAllFichajesByFechasAndId(
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any()
            )).thenReturn(result);
            response = fichajesController.getAllFichajesByIdCia(
                    integerList,
                    fechaInicio,
                    fechaFin
            );

            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assertions.fail();
        }


    }

    @Test
    public void getAllFichajesErroneosTest(){
        MockSecurityTest.mockSecurity();

        List<AcFichajesErroneos> acFichajesErroneos=new ArrayList<>();
        acFichajesErroneos.add(new AcFichajesErroneos());
        ResponseEntity<List<AcFichajesErroneos>> result = null;
        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());
        try{
            Mockito.when(fichajeOnlineService.getAllFichajesErroneosByFechas(Mockito.any(),Mockito.any(),Mockito.anyString())).thenReturn(acFichajesErroneos);
            result =fichajesController.getAllFichajesErroneos(fecha1,fecha2);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());

    }

    @Test
    public void getConsultaExcelTest(){
        MockSecurityTest.mockSecurity();
        ModelAndView response = new ModelAndView();
        response.setStatus(HttpStatus.OK);
        java.sql.Date fechaInicio = new java.sql.Date(System.currentTimeMillis());
        java.sql.Date fechaFin = new java.sql.Date(System.currentTimeMillis());
        List<Integer> integerList = Arrays.asList(0,1);
        List<Pair<Pair<Integer, String>, List<AcFichajes>>> fichajesPorEmpleado = new ArrayList<>();

        try {
            Mockito.when(fichajeOnlineService.getAllFichajesByFechasAndId(
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any()
            )).thenReturn(fichajesPorEmpleado);
            Mockito.when(fichajeOnlineService.getConsultaExcel(
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any()
            )).thenReturn(response);
            response = fichajesController.getConsultaExcel(
                    integerList,
                    fechaInicio,
                    fechaFin,
                    Mockito.mock(HttpServletResponse.class)
            );
            Assertions.assertEquals(HttpStatus.OK, response.getStatus());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }

    @Test
    public void getAllHorasTotalesByIdCiaTest(){
        MockSecurityTest.mockSecurity();

        List<AcFichajesHorasTotalesDTO> acFichajesHorasTotalesDTOS=new ArrayList<>();
        acFichajesHorasTotalesDTOS.add(new AcFichajesHorasTotalesDTO());
        ResponseEntity<List<AcFichajesHorasTotalesDTO>> result = null;
        List<Integer> data1 = Arrays.asList(0, 1, 2, 3);
        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        try{
            Mockito.when(fichajeOnlineService.getAllHorasTotalesByFechasAndId(Mockito.any(),Mockito.any(),Mockito.anyList(),Mockito.any(),Mockito.any())).thenReturn(acFichajesHorasTotalesDTOS);
            result = fichajesController.getAllHorasTotalesByIdCia(data1,fecha1,fecha2,true);
        }catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void getConsultaHorasTotalesExcelTest(){

        java.sql.Date fechaInicio = new java.sql.Date(System.currentTimeMillis());
        java.sql.Date fechaFin = new java.sql.Date(System.currentTimeMillis());
        List<Integer> idCiaList = new ArrayList<>();
        HttpServletResponse mockResponse = Mockito.mock(HttpServletResponse.class);

        ModelAndView response = new ModelAndView();


        try {
            Mockito.when(fichajeOnlineService.getHorasTotalesExcel(
                    Mockito.anyList(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any()
            )).thenReturn(new ModelAndView());

            response = fichajesController.getConsultaHorasTotalesExcel(
                    idCiaList,
                    fechaInicio,
                    fechaFin,
                    true,
                    mockResponse
            );
        } catch (IntranetException e) {
            Assertions.fail(e.getLocalizedMessage());
        }

        Assertions.assertNotNull(response);

    }
}
