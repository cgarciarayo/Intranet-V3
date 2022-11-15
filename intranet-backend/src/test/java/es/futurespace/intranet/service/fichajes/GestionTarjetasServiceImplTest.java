package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.FichajesControlAccesoDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.entity.fichajes.AcMantenimientoFichajes;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.*;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.mail.MailSender;
import org.json.simple.parser.ParseException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

import static es.futurespace.intranet.utils.Constants.CONNECT_CHECK_OUT;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AcTarjetas.class, AuthoritiesConstants.class, GestionTarjetasServiceImpl.class})
public class GestionTarjetasServiceImplTest {

    private static final String USER_LOGGED = "TEST_USER";
    private static final int USER_LOGGED_ID_CIA = -2;
    private static final String PROCEDENCIA = "ninguna";
    private static final String NUM_TARJETA = "000000000000";
    private static final String DESCRIPCION = "PruebaTest";
    private static final String TIPO_TARJETA = "Permanente";
    private static final int ID_EMPLEADO = -1;
    private static final int ID_USUARIO = 0;
    private static final String MADRID = "madrid";
    private static final String CUENCA = "cuenca";
    private static final String CPD = "CPD";
    private static final String ALMACEN = "Almacen";

    @InjectMocks
    private GestionTarjetasServiceImpl gestionTarjetasService;

    @Mock
    private EmpleadosRepository empleadosRepository;

    @Mock
    private GestionTarjetasRepository gestionTarjetasRepository;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private Environment env;

    @Mock
    @Qualifier("smtpMailSender")
    private MailSender mailSender;

    @Mock
    private AcMantenimientoFichajesRepository mantenimientoFichajesRepository;

    @Mock
    private AcFichajesRepository fichajesRepository;

    @Mock
    private AcFichajesErroneosRepository fichajesErroneosRepository;

    @Mock
    private AcFichajesExternosRepository fichajesExternosRepository;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SecurityUtils.class);

        ReflectionTestUtils.setField(gestionTarjetasService, "gestionTarjetasRepository", gestionTarjetasRepository);
        ReflectionTestUtils.setField(gestionTarjetasService, "empleadosRepository", empleadosRepository);
        ReflectionTestUtils.setField(gestionTarjetasService, "env", env);
        ReflectionTestUtils.setField(gestionTarjetasService, "restTemplate", restTemplate);
        ReflectionTestUtils.setField(gestionTarjetasService, "mailSender", mailSender);
        ReflectionTestUtils.setField(gestionTarjetasService, "mantenimientoFichajesRepository", mantenimientoFichajesRepository);
        ReflectionTestUtils.setField(gestionTarjetasService, "fichajesRepository", fichajesRepository);
        ReflectionTestUtils.setField(gestionTarjetasService, "fichajesExternosRepository", fichajesExternosRepository);
        ReflectionTestUtils.setField(gestionTarjetasService, "fichajesErroneosRepository", fichajesErroneosRepository);

        when(SecurityUtils.getCurrentUserLogin()).thenReturn(this.getClass().getSimpleName());
    }

    //CreateExternalUserCards
    @Test
    public void givenNullNameWhenCreateExternalUserCardThenThrowException() throws Exception {
        //Given
        AcTarjetas acTarjetas = new AcTarjetas();

        when(gestionTarjetasRepository.save(any())).thenReturn(null);
        when(gestionTarjetasRepository.getOne(any())).thenReturn(null);

        //When
        Exception exception = null;
        try{
            gestionTarjetasService.createExternalUserCard(acTarjetas);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingNameWhenCreateExternalUserCardThenTrowException() throws Exception {
        //Given
        AcTarjetas acTarjetas = new AcTarjetas();
        acTarjetas.setTarjeta(NUM_TARJETA);

        AcTarjetas acTarjetasAux = new AcTarjetas();
        acTarjetasAux.setTarjeta(NUM_TARJETA);

        when(gestionTarjetasRepository.save(any())).thenReturn(acTarjetas);
        when(gestionTarjetasRepository.findByTarjetaLike(any())).thenReturn(acTarjetasAux);
        when(gestionTarjetasRepository.getOne(any())).thenReturn(acTarjetas);

        //When
        Exception exception = null;
        try{
            gestionTarjetasService.createExternalUserCard(acTarjetas);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenVoidWhenGetAllActiveExternalUserCardsThenOk() throws Exception{

        //When
        Exception exception = null;
        List<AcTarjetasDTO> result = null;
        try{
            result = gestionTarjetasService.getAllActiveExternalUserCards();
        } catch (Exception e){
            exception = e;
        }
        //Then
        Assert.assertNull(exception);
        Assert.assertNotNull(result);

    }
    @Test
    public void givenValidCardWhenCreateExternalUserCardThenOk() throws Exception {

        //Given
        AcTarjetas acTarjetas = new AcTarjetas();

        acTarjetas.setTarjeta(NUM_TARJETA);
        acTarjetas.setProcedencia(CUENCA);
        acTarjetas.setDescripcion("PruebaTest");
        acTarjetas.setTipoTarjeta("Permanente");
        acTarjetas.setFechaAltaTarjeta(new Date());

        //When
        when(gestionTarjetasRepository.save(any())).thenReturn(acTarjetas);

        Exception exception = null;

        try{
            gestionTarjetasService.createExternalUserCard(acTarjetas);

        } catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertNotNull(acTarjetas);
    }
    @Test
    public void givenInvalidDatesWhenCreateExternalUserCardThrowException(){
        //Given
        AcTarjetas acTarjetas = new AcTarjetas();
        acTarjetas.setTarjeta(NUM_TARJETA);
        acTarjetas.setProcedencia(CUENCA);
        acTarjetas.setDescripcion("PruebaTest");
        acTarjetas.setTipoTarjeta("Permanente");

        Calendar fechaBajaaux = new GregorianCalendar(2020, 2,11);
        Date fechaBaja = fechaBajaaux.getTime();
        acTarjetas.setFechaBajaTarjeta(fechaBaja);
        acTarjetas.setFechaAltaTarjeta(new Date());


        //When
        Exception exception = null;
        try{
            gestionTarjetasService.createExternalUserCard(acTarjetas);

        } catch (IntranetException  e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //UpdateExternalUserCards

    @Test
    public void givenNullCardWhenUpdateExternalUserCardThenThrowException(){
        //Given
        AcTarjetas acTarjetas = new AcTarjetas();
        acTarjetas.setIdUsuario(ID_USUARIO);

        when(gestionTarjetasRepository.getOne(any())).thenReturn(null);
        when(gestionTarjetasRepository.findExternalUserCardById(any())).thenReturn(acTarjetas);

        //When
        Exception exception = null;
        try{
            gestionTarjetasService.updateExternalUserCard(acTarjetas);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingCardWhenUpdateExternalUserCardThenThrowException(){
        //Given
        AcTarjetas acTarjetas = new AcTarjetas();
        acTarjetas.setIdUsuario(ID_USUARIO);
        acTarjetas.setTarjeta(NUM_TARJETA);

        AcTarjetas acTarjetasAux = new AcTarjetas();
        acTarjetasAux.setIdUsuario(ID_USUARIO+1);
        acTarjetasAux.setTarjeta(NUM_TARJETA);

        when(gestionTarjetasRepository.save(any())).thenReturn(acTarjetas);
        when(gestionTarjetasRepository.findByTarjetaLike(any())).thenReturn(acTarjetasAux);
        when(gestionTarjetasRepository.getOne(any())).thenReturn(acTarjetas);

        //When
        Exception exception = null;
        try{
            gestionTarjetasService.updateExternalUserCard(acTarjetas);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //CreateTemporaryEmployeeCards
    @Test
    public void givenNullNameWhenCreateTemporaryEmployeeCardThenThrowException() throws Exception {
        //Given
        AcTarjetas acTarjetas = new AcTarjetas();

        when(gestionTarjetasRepository.save(any())).thenReturn(null);
        when(gestionTarjetasRepository.getOne(any())).thenReturn(null);

        //When
        Exception exception = null;
        try{
            gestionTarjetasService.createTemporaryEmployeeCard(acTarjetas);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    @Ignore
    public void givenVoidWhenGetAllActiveEmployeeCardsThenOk() throws Exception{

        //When
        Exception exception = null;
        List<AcTarjetas> result = null;
        try{
            result = gestionTarjetasService.getAllActiveEmployeeCards();
        } catch (Exception e){
            exception = e;
        }
        //Then
        Assert.assertNull(exception);
        Assert.assertNotNull(result);

    }

    @Test
    @Ignore
    public void givenValidCardWhenCreateTemporaryEmployeeCardThenOk() throws Exception {

        //Given
        AcTarjetas acTarjetas = new AcTarjetas();

        //GestionTarjetasServiceImpl gestionTarjetasService = new GestionTarjetasServiceImpl(gestionTarjetasRepository, empleadosRepository, env, restTemplate, mailSender);
        GestionTarjetasServiceImpl gestionTarjetasServiceSpy = Mockito.spy(gestionTarjetasService);

        //gestionTarjetasServiceSpy = new GestionTarjetasServiceImpl(gestionTarjetasRepository, empleadosRepository, env, restTemplate, mailSender);

        acTarjetas.setTarjeta(NUM_TARJETA);
        acTarjetas.setProcedencia(CUENCA);
        acTarjetas.setDescripcion(DESCRIPCION);
        acTarjetas.setTipoTarjeta(TIPO_TARJETA);
        acTarjetas.setIdCiaEmpleado(ID_EMPLEADO);
        acTarjetas.setFechaAltaTarjeta(new Date());


        when(gestionTarjetasRepository.findEmployeeCardByIdCia(any())).thenReturn(acTarjetas);
        when(gestionTarjetasServiceSpy.deleteCardFromRaspBerry(anyString(), anyString(), anyString(), anyString())).thenReturn(null);
        doNothing().when(gestionTarjetasRepository).delete(any());
        doNothing().when(gestionTarjetasRepository.save(any()));

        when(gestionTarjetasRepository.findByTarjetaLike(any())).thenReturn(acTarjetas);
        Exception exception = null;

        try{
            gestionTarjetasService.createTemporaryEmployeeCard(acTarjetas);

        } catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        Assert.assertNull(exception);
        Assert.assertNotNull(acTarjetas);
    }


    @Test
    @Ignore
    public void givenInvalidDatesWhenCreateTemporaryEmployeeCardThrowException(){
        //Given
        AcTarjetas acTarjetas = new AcTarjetas();
        acTarjetas.setTarjeta(NUM_TARJETA);
        acTarjetas.setIdCiaEmpleado(ID_EMPLEADO);
        acTarjetas.setProcedencia(CUENCA);
        acTarjetas.setDescripcion(DESCRIPCION);
        acTarjetas.setTipoTarjeta(TIPO_TARJETA);

        Calendar fechaBajaaux = new GregorianCalendar(2020, 2,11);
        Date fechaBaja = fechaBajaaux.getTime();
        acTarjetas.setFechaBajaTarjeta(fechaBaja);
        acTarjetas.setFechaAltaTarjeta(new Date());


        //When
        Exception exception = null;
        try{
            gestionTarjetasService.createTemporaryEmployeeCard(acTarjetas);

        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //UpdateTemporaryEmployeeCards

    @Test
    public void givenNullCardWhenUpdateEmployeeCardThenThrowException(){
        //Given
        AcTarjetas acTarjetas = new AcTarjetas();
        acTarjetas.setIdCiaEmpleado(ID_EMPLEADO);

        when(gestionTarjetasRepository.getOne(any())).thenReturn(null);
        when(gestionTarjetasRepository.findEmployeeCardByIdCia(any())).thenReturn(acTarjetas);

        //When
        Exception exception = null;
        try{
            gestionTarjetasService.updateEmployeeCard(acTarjetas);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingCardWhenUpdateEmployeeCardThenThrowException(){
        //Given
        AcTarjetas acTarjetas = new AcTarjetas();
        acTarjetas.setIdCiaEmpleado(ID_EMPLEADO);
        acTarjetas.setTarjeta(NUM_TARJETA);

        AcTarjetas acTarjetasAux = new AcTarjetas();
        acTarjetasAux.setIdCiaEmpleado(ID_EMPLEADO+1);
        acTarjetasAux.setTarjeta(NUM_TARJETA);

        when(gestionTarjetasRepository.save(any())).thenReturn(acTarjetas);
        when(gestionTarjetasRepository.findByTarjetaLike(any())).thenReturn(acTarjetasAux);
        when(gestionTarjetasRepository.getOne(any())).thenReturn(acTarjetas);

        //When
        Exception exception = null;
        try{
            gestionTarjetasService.updateEmployeeCard(acTarjetas);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenInvalidUserDeleteCardForExternalUserThenThrowException(){
        when(gestionTarjetasRepository.findExternalUserCardById(any())).thenReturn(null);
        doNothing().when(gestionTarjetasRepository).delete(any());
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.deleteCardForExternalUser(-1,CONNECT_CHECK_OUT);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidUserDeleteCardForExternalUserThenOk(){
        AcTarjetas tarjeta = new AcTarjetas();
        tarjeta.setIdUsuario(20000);
        tarjeta.setTarjeta("ABCD0123EFGH");

        when(gestionTarjetasRepository.findExternalUserCardById(any())).thenReturn(tarjeta);
        doNothing().when(gestionTarjetasRepository).delete(any());
        ResponseEntity<String> response = new ResponseEntity<>(HttpStatus.OK);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(response);

        //When
        Exception exception = null;
        AcTarjetas result = null;
        try {
            result = gestionTarjetasService.deleteCardForExternalUser(20000,USER_LOGGED);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(tarjeta, result);
    }


    @Test
    public void canNotConnectWhenGetAccessControlCardsBySiteThenThrowException(){

        //Se lanza una excepción de que no puede conectarse a la rasp. Da un poco igual desde que linea se lance mientras
        //esté dentro del try
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenThrow(
                ResourceAccessException.class);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.getAccessControlCardsBySite(PROCEDENCIA,USER_LOGGED);
        } catch (IntranetException | ParseException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void responseOkAndBodyNullWhenGetAccessControlCardsBySiteThenOk(){

        ResponseEntity<String> response = new ResponseEntity<>(HttpStatus.OK);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(response);
        //When
        Exception exception = null;
        List<TarjetasControlAccesoDTO> result = null;
        try{
            result = gestionTarjetasService.getAccessControlCardsBySite(MADRID,USER_LOGGED);
        } catch (IntranetException | ParseException e){
            exception = e;
        }
        //Then
        Assert.assertNull(exception);
        Assert.assertNotNull(result);

    }

    @Test
    public void responseNotOkWhenGetAccessControlCardsBySiteThenThrowIntranetException(){

        ResponseEntity<String> response = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(response);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.getAccessControlCardsBySite(MADRID,USER_LOGGED);
        } catch (IntranetException | ParseException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());

    }

    @Test
    public void responseOkAndBodyNotNullWhenGetAccessControlCardsBySiteThenThrowIntranetException(){


        String body= "{\"data\": [{\"id\": 1413, \"card\": \"0F00992401B3\"}, {\"id\": 1201, \"card\": \"0F0098CD2E74\"}, {\"id\": 1365, \"card\": \"0F0098CD2D77\"}, {\"id\": 1426, \"card\": \"0F0098CD2B71\"}, {\"id\": 1582, \"card\": \"0F0098CD257F\"}, {\"id\": 1096, \"card\": \"0F0096D681CE\"}, {\"id\": 1044, \"card\": \"0F0096D45B16\"}, {\"id\": 1586, \"card\": \"0F0096C68CD3\"}, {\"id\": 1241, \"card\": \"0F00104E1746\"}, {\"id\": 1633, \"card\": \"0F0010C1CC12\"}, {\"id\": 1570, \"card\": \"0F0016BEF651\"}, {\"id\": 1043, \"card\": \"0F000E7998E0\"}, {\"id\": 1634, \"card\": \"0F000D1B445D\"}, {\"id\": 1637, \"card\": \"0F000C9BF860\"}, {\"id\": 1357, \"card\": \"0F0001FC08FA\"}, {\"id\": 1592, \"card\": \"0F00107AD8BD\"}, {\"id\": 1521, \"card\": \"0F0098D0E3A4\"}, {\"id\": 1444, \"card\": \"0F0099243381\"}, {\"id\": 1579, \"card\": \"0F000FED04E9\"}, {\"id\": 1589, \"card\": \"0F00009654CD\"}, {\"id\": 1398, \"card\": \"0F00992403B1\"}, {\"id\": 1472, \"card\": \"0F0096C5B4E8\"}, {\"id\": 1320, \"card\": \"0F00992402B0\"}, {\"id\": 1648, \"card\": \"0F0010ACC271\"}, {\"id\": 1670, \"card\": \"0F0010989413\"}, {\"id\": 1674, \"card\": \"0F0011AC3F8D\"}, {\"id\": 1539, \"card\": \"0F0098D0E5A2\"}, {\"id\": 1700, \"card\": \"0F001172E589\"}, {\"id\": 1703, \"card\": \"0F0011A12699\"}, {\"id\": 1713, \"card\": \"0F001179D5B2\"}, {\"id\": 1717, \"card\": \"0F00115EF9B9\"}, {\"id\": 3002, \"card\": \"4400515FACE6\"}, {\"id\": 3003, \"card\": \"4400516D4139\"}, {\"id\": 3004, \"card\": \"4400518346D0\"}, {\"id\": 3008, \"card\": \"4400518425B4\"}, {\"id\": 1626, \"card\": \"0F0009A79B3A\"}, {\"id\": 1727, \"card\": \"0F000CAC8827\"}, {\"id\": 1124, \"card\": \"0F000E57A5F3\"}, {\"id\": 1614, \"card\": \"0F0096DB6A28\"}, {\"id\": 1694, \"card\": \"0F0096CAB1E2\"}, {\"id\": 1682, \"card\": \"0F0011EA9C68\"}, {\"id\": 1693, \"card\": \"0F001047CE96\"}, {\"id\": 1580, \"card\": \"0F001043623E\"}, {\"id\": 1696, \"card\": \"0F001040ADF2\"}, {\"id\": 1557, \"card\": \"0F000FF78D7A\"}, {\"id\": 1668, \"card\": \"0F000E576D3B\"}, {\"id\": 1680, \"card\": \"0F000D622040\"}, {\"id\": 1081, \"card\": \"0F000CAC67C8\"}, {\"id\": 1660, \"card\": \"0F0009A862CC\"}, {\"id\": 1599, \"card\": \"0F00021F3A28\"}, {\"id\": 1646, \"card\": \"0F000FEEA34D\"}, {\"id\": 1665, \"card\": \"0F000C4AB3FA\"}, {\"id\": 1661, \"card\": \"0F0011AC61D3\"}, {\"id\": 1691, \"card\": \"0F0010620\\u00ae67B\"}, {\"id\": 1733, \"card\": \"0F001098D354\"}, {\"id\": 1732, \"card\": \"0F0010C1E53B\"}, {\"id\": 1728, \"card\": \"0F0011818E11\"}, {\"id\": 1740, \"card\": \"0F00115E93D3\"}, {\"id\": 1438, \"card\": \"0F00992400B2\"}, {\"id\": 1663, \"card\": \"0F0010C231EC\"}, {\"id\": 1690, \"card\": \"0F0010C212CF\"}, {\"id\": 1712, \"card\": \"0F001098D85F\"}, {\"id\": 3007, \"card\": \"4400516C9FE6\"}, {\"id\": 1606, \"card\": \"0F00020A8A8D\"}, {\"id\": 9165, \"card\": \"0F000FBF50EF\"}, {\"id\": 1041, \"card\": \"0F001074DAB1\"}, {\"id\": 1666, \"card\": \"0F000C43B8F8\"}, {\"id\": 1676, \"card\": \"0F000D258AAD\"}, {\"id\": 1566, \"card\": \"0F0096DA4506\"}, {\"id\": 9155, \"card\": \"0F000D5E7925\"}, {\"id\": 1002, \"card\": \"0F000CB241F0\"}, {\"id\": 5001, \"card\": \"86\"}, {\"id\": 1524, \"card\": \"0F00992405B7\"}, {\"id\": 3001, \"card\": \"44005151387C\"}, {\"id\": 1642, \"card\": \"0F00107ACFAA\"}, {\"id\": 1970, \"card\": \"111111A\"}], \"error\": false}";

        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(ResponseEntity.ok().body(body));
        when(gestionTarjetasRepository.findExternalUserCardById(anyInt())).thenReturn(null);
        when(gestionTarjetasRepository.findEmployeeCardByIdCia(anyInt())).thenReturn(null);
        //When
        Exception exception = null;
        List<TarjetasControlAccesoDTO> result = null;
        try{
            result = gestionTarjetasService.getAccessControlCardsBySite(MADRID,USER_LOGGED);
        } catch (IntranetException | ParseException e){
            exception = e;
        }
        //Then
        Assert.assertNull(exception);
        Assert.assertNotNull(result);

    }


    @Test
    public void canNotConnectWhenAddCard2RaspBerryThenThrowException(){
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenThrow(
                ResourceAccessException.class);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.addCard2RaspBerry("-1", NUM_TARJETA, PROCEDENCIA, USER_LOGGED) ;
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidUserWhenAddCard2RaspBerryThenOk(){
        ResponseEntity<String> response = new ResponseEntity<>(HttpStatus.OK);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(response);

        //When
        Exception exception = null;
        ResponseEntity<String> result = null;
        try {
            result = gestionTarjetasService.addCard2RaspBerry("-1", NUM_TARJETA, PROCEDENCIA, USER_LOGGED);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertNotNull(result);
    }

    @Test
    public void canNotConnectWhenModifyCardFromRaspBerryThenThrowException(){
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenThrow(
                ResourceAccessException.class);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.modifyCardFromRaspBerry("-1", NUM_TARJETA, PROCEDENCIA, USER_LOGGED);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidUserWhenModifyCardFromRaspBerryThenOk(){
        ResponseEntity<String> response = new ResponseEntity<>(HttpStatus.OK);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(response);

        //When
        Exception exception = null;
        ResponseEntity<String> result = null;
        try {
            result = gestionTarjetasService.modifyCardFromRaspBerry("-1", NUM_TARJETA, PROCEDENCIA, USER_LOGGED);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertNotNull(result);
    }

    @Test
    public void canNotConnectDeleteCardFromRaspBerryThenThrowException(){
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenThrow(
                ResourceAccessException.class);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.deleteCardFromRaspBerry("-1", NUM_TARJETA, PROCEDENCIA, USER_LOGGED);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidUserWhenDeleteCardFromRaspBerryThenOk(){
        ResponseEntity<String> response = new ResponseEntity<>(HttpStatus.OK);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(response);

        //When
        Exception exception = null;
        ResponseEntity<String> result = null;
        try {
            result = gestionTarjetasService.deleteCardFromRaspBerry("-1", NUM_TARJETA, PROCEDENCIA, USER_LOGGED);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertNotNull(result);
    }

    @Test
    public void employeeNullWhenRegisterPermanentCardForEmployeeThenThrowException(){
        EmEmpleados empleado = new EmEmpleados();
        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(null);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.registerPermanentCardForEmployee(empleado, USER_LOGGED, USER_LOGGED_ID_CIA);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void employeeCardNullWhenRegisterPermanentCardForEmployeeThenThrowException(){
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(-1);
        empleado.setTarjeta(null);
        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(null);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.registerPermanentCardForEmployee(empleado, USER_LOGGED, USER_LOGGED_ID_CIA);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void employeeCardRegisterWhenRegisterPermanentCardForEmployeeThenThrowException(){
        AcTarjetas tarjeta = new AcTarjetas();
        EmEmpleados empleado = new EmEmpleados();
        tarjeta.setTarjeta("000000000000");
        when(gestionTarjetasRepository.getEmployeeCardById(any())).thenReturn(tarjeta);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.registerPermanentCardForEmployee(empleado, USER_LOGGED, USER_LOGGED_ID_CIA);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void canNotConnectWhenGetSignsFromRapsBerryThenThrowException(){
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenThrow(
                ResourceAccessException.class);

        Date date = new Date();
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.getSignsFromRapsBerry(date, PROCEDENCIA, USER_LOGGED);
        } catch (IntranetException | ParseException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidDateWhenGetSignsFromRapsBerryThenOk(){
        ResponseEntity<String> response = new ResponseEntity<>("{\"data\": [{\"card\": \"4400518425B4\", \"idEmpleado\": 3008, \"id\": 352561, \"ts\": 1632386701, \"puerta\": 1}, {\"card\": \"\\u0002FD7E5EF0614C\\u0003\", \"idEmpleado\": -1, \"id\": 352562, \"ts\": 1632386934, \"puerta\": 1}], \"error\": false}",HttpStatus.OK);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(response);

        Date date = new Date();
        //When
        Exception exception = null;
        List<FichajesControlAccesoDTO> result = null;
        try {
            result = gestionTarjetasService.getSignsFromRapsBerry(date, PROCEDENCIA, USER_LOGGED);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertNotNull(result);
    }

    @Test
    public void empleadoWithTemporalCardAndFechaBajaGreaterThenCurrentDateWhenDeleteExpiredTemporalCardsThenOk(){
        String body= "{\"data\": [{\"id\": 1413, \"card\": \"0F00992401B3\"}, {\"id\": 1201, \"card\": \"0F0098CD2E74\"}, {\"id\": 1365, \"card\": \"0F0098CD2D77\"}, {\"id\": 1426, \"card\": \"0F0098CD2B71\"}, {\"id\": 1582, \"card\": \"0F0098CD257F\"}, {\"id\": 1096, \"card\": \"0F0096D681CE\"}, {\"id\": 1044, \"card\": \"0F0096D45B16\"}, {\"id\": 1586, \"card\": \"0F0096C68CD3\"}, {\"id\": 1241, \"card\": \"0F00104E1746\"}, {\"id\": 1633, \"card\": \"0F0010C1CC12\"}, {\"id\": 1570, \"card\": \"0F0016BEF651\"}, {\"id\": 1043, \"card\": \"0F000E7998E0\"}, {\"id\": 1634, \"card\": \"0F000D1B445D\"}, {\"id\": 1637, \"card\": \"0F000C9BF860\"}, {\"id\": 1357, \"card\": \"0F0001FC08FA\"}, {\"id\": 1592, \"card\": \"0F00107AD8BD\"}, {\"id\": 1521, \"card\": \"0F0098D0E3A4\"}, {\"id\": 1444, \"card\": \"0F0099243381\"}, {\"id\": 1579, \"card\": \"0F000FED04E9\"}, {\"id\": 1589, \"card\": \"0F00009654CD\"}, {\"id\": 1398, \"card\": \"0F00992403B1\"}, {\"id\": 1472, \"card\": \"0F0096C5B4E8\"}, {\"id\": 1320, \"card\": \"0F00992402B0\"}, {\"id\": 1648, \"card\": \"0F0010ACC271\"}, {\"id\": 1670, \"card\": \"0F0010989413\"}, {\"id\": 1674, \"card\": \"0F0011AC3F8D\"}, {\"id\": 1539, \"card\": \"0F0098D0E5A2\"}, {\"id\": 1700, \"card\": \"0F001172E589\"}, {\"id\": 1703, \"card\": \"0F0011A12699\"}, {\"id\": 1713, \"card\": \"0F001179D5B2\"}, {\"id\": 1717, \"card\": \"0F00115EF9B9\"}, {\"id\": 3002, \"card\": \"4400515FACE6\"}, {\"id\": 3003, \"card\": \"4400516D4139\"}, {\"id\": 3004, \"card\": \"4400518346D0\"}, {\"id\": 3008, \"card\": \"4400518425B4\"}, {\"id\": 1626, \"card\": \"0F0009A79B3A\"}, {\"id\": 1727, \"card\": \"0F000CAC8827\"}, {\"id\": 1124, \"card\": \"0F000E57A5F3\"}, {\"id\": 1614, \"card\": \"0F0096DB6A28\"}, {\"id\": 1694, \"card\": \"0F0096CAB1E2\"}, {\"id\": 1682, \"card\": \"0F0011EA9C68\"}, {\"id\": 1693, \"card\": \"0F001047CE96\"}, {\"id\": 1580, \"card\": \"0F001043623E\"}, {\"id\": 1696, \"card\": \"0F001040ADF2\"}, {\"id\": 1557, \"card\": \"0F000FF78D7A\"}, {\"id\": 1668, \"card\": \"0F000E576D3B\"}, {\"id\": 1680, \"card\": \"0F000D622040\"}, {\"id\": 1081, \"card\": \"0F000CAC67C8\"}, {\"id\": 1660, \"card\": \"0F0009A862CC\"}, {\"id\": 1599, \"card\": \"0F00021F3A28\"}, {\"id\": 1646, \"card\": \"0F000FEEA34D\"}, {\"id\": 1665, \"card\": \"0F000C4AB3FA\"}, {\"id\": 1661, \"card\": \"0F0011AC61D3\"}, {\"id\": 1691, \"card\": \"0F0010620\\u00ae67B\"}, {\"id\": 1733, \"card\": \"0F001098D354\"}, {\"id\": 1732, \"card\": \"0F0010C1E53B\"}, {\"id\": 1728, \"card\": \"0F0011818E11\"}, {\"id\": 1740, \"card\": \"0F00115E93D3\"}, {\"id\": 1438, \"card\": \"0F00992400B2\"}, {\"id\": 1663, \"card\": \"0F0010C231EC\"}, {\"id\": 1690, \"card\": \"0F0010C212CF\"}, {\"id\": 1712, \"card\": \"0F001098D85F\"}, {\"id\": 3007, \"card\": \"4400516C9FE6\"}, {\"id\": 1606, \"card\": \"0F00020A8A8D\"}, {\"id\": 9165, \"card\": \"0F000FBF50EF\"}, {\"id\": 1041, \"card\": \"0F001074DAB1\"}, {\"id\": 1666, \"card\": \"0F000C43B8F8\"}, {\"id\": 1676, \"card\": \"0F000D258AAD\"}, {\"id\": 1566, \"card\": \"0F0096DA4506\"}, {\"id\": 9155, \"card\": \"0F000D5E7925\"}, {\"id\": 1002, \"card\": \"0F000CB241F0\"}, {\"id\": 5001, \"card\": \"86\"}, {\"id\": 1524, \"card\": \"0F00992405B7\"}, {\"id\": 3001, \"card\": \"44005151387C\"}, {\"id\": 1642, \"card\": \"0F00107ACFAA\"}, {\"id\": 1970, \"card\": \"111111A\"}], \"error\": false}";

        java.sql.Date fechaBaja = java.sql.Date.valueOf(LocalDate.of(2021,1,1).plusDays(5));

        List<AcTarjetas> listaTarjetasCaducadas = new ArrayList<>();
        AcTarjetas tarjeta = new AcTarjetas();
        tarjeta.setTipoTarjeta("0");
        tarjeta.setIdUsuario(4001);
        tarjeta.setIdCiaEmpleado(4001);

        listaTarjetasCaducadas.add(tarjeta);

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(4001);
        empleado.setFechaBajaCia(fechaBaja);
        empleado.setTarjeta("000011112222");
        empleado.setAccesoAlmacen(true);
        empleado.setAccesoCPD(true);


        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(ResponseEntity.ok().body(body));
        when(gestionTarjetasRepository.findExternalUserCardById(anyInt())).thenReturn(null);
        when(gestionTarjetasRepository.findEmployeeCardByIdCia(anyInt())).thenReturn(tarjeta);
        when(gestionTarjetasRepository.findAllExpiredCardsForCurrentTimestamp()).thenReturn(listaTarjetasCaducadas);
        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleado);
        doNothing().when(gestionTarjetasRepository).delete(any());
        doNothing().when(empleadosRepository).updateEmployee(any(),anyString(),anyBoolean(),anyBoolean(),any(),any(),
                any(),anyString(),anyString(),anyString(),anyString(),anyInt(),anyInt(),anyBoolean(),anyInt(),anyInt(),
                anyBoolean(),anyInt(),anyInt(),anyInt(),anyInt());

        Exception exception = null;
        try {
            gestionTarjetasService.deleteExpiredTemporalCards(USER_LOGGED, USER_LOGGED_ID_CIA);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        Assert.assertNull(exception);
    }

    @Test
    public void allOkWhenGetSignsFromRaspberriesAndSaveInDataBaseThenOk(){
        AcMantenimientoFichajes mantenimientoFichajes = new AcMantenimientoFichajes();
        mantenimientoFichajes.setIdMantenimientoFichajes(1);
        mantenimientoFichajes.setDescripcion("");
        mantenimientoFichajes.setFechaRegistro(java.util.Date.from(ZonedDateTime.of(2021,8,1,0,0,0,0,ZoneId.of("Europe/Madrid")).toInstant()));

        Date currentTimestamp = Date.from(ZonedDateTime.of(2021,8,5,0,0,0,0,ZoneId.of("Europe/Madrid")).toInstant());

        ResponseEntity<String> response = new ResponseEntity<>("{\"data\": [{\"card\": \"4400518425B4\", \"idEmpleado\": 3008, \"id\": 352561, \"ts\": 1632386701, \"puerta\": 1}, {\"card\": \"\\u0002FD7E5EF0614C\\u0003\", \"idEmpleado\": -1, \"id\": 352562, \"ts\": 1632386934, \"puerta\": 1}], \"error\": false}",HttpStatus.OK);

        when(mantenimientoFichajesRepository.findMantenimientoById(anyInt())).thenReturn(mantenimientoFichajes);
        when(mantenimientoFichajesRepository.getCurrentTimestamp()).thenReturn(currentTimestamp);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(response);
        when(fichajesRepository.getLastFichajeNotOnline()).thenReturn(null);
        when(fichajesErroneosRepository.getLastFichaje()).thenReturn(null);
        when(fichajesExternosRepository.getLastFichaje()).thenReturn(null);

        when(fichajesRepository.save(any())).thenReturn(null);
        when(fichajesExternosRepository.save(any())).thenReturn(null);
        when(fichajesErroneosRepository.save(any())).thenReturn(null);
        doNothing().when(mantenimientoFichajesRepository).update(any(),anyInt());

        //When
        Exception exception = null;
        try {
            gestionTarjetasService.getSignsFromRaspberriesAndSaveInDataBase(USER_LOGGED_ID_CIA,USER_LOGGED);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        //Then
        Assert.assertNull(exception);
    }

    @Test
    public void allRaspberriesFailedWhenGetSignsFromRaspberriesAndSaveInDataBaseThenOk(){
        AcMantenimientoFichajes mantenimientoFichajes = new AcMantenimientoFichajes();
        mantenimientoFichajes.setIdMantenimientoFichajes(1);
        mantenimientoFichajes.setDescripcion("");
        mantenimientoFichajes.setFechaRegistro(java.util.Date.from(ZonedDateTime.of(2021,8,1,0,0,0,0,ZoneId.of("Europe/Madrid")).toInstant()));

        Date currentTimestamp = Date.from(ZonedDateTime.of(2021,8,5,0,0,0,0,ZoneId.of("Europe/Madrid")).toInstant());

        when(mantenimientoFichajesRepository.findMantenimientoById(anyInt())).thenReturn(mantenimientoFichajes);
        when(mantenimientoFichajesRepository.getCurrentTimestamp()).thenReturn(currentTimestamp);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenThrow(
                ResourceAccessException.class);
        when(fichajesRepository.getLastFichajeNotOnline()).thenReturn(null);
        when(fichajesErroneosRepository.getLastFichaje()).thenReturn(null);
        when(fichajesExternosRepository.getLastFichaje()).thenReturn(null);

        when(fichajesRepository.save(any())).thenReturn(null);
        when(fichajesExternosRepository.save(any())).thenReturn(null);
        when(fichajesErroneosRepository.save(any())).thenReturn(null);
        when(env.getProperty(anyString())).thenReturn(null);

        try {
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());
        }catch (Exception e){
            e.printStackTrace();
        }

        //When
        Exception exception = null;
        try {
            gestionTarjetasService.getSignsFromRaspberriesAndSaveInDataBase(USER_LOGGED_ID_CIA,USER_LOGGED);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        //Then
        Assert.assertNull(exception);
    }

    @Test
    public void employeesDischargedWhenDeleteDischargedEmployeeCardsThenOk(){

        java.sql.Date fechaBaja = java.sql.Date.valueOf(LocalDate.of(2021,1,1).plusDays(5));
        ResponseEntity<String> response = new ResponseEntity<>(HttpStatus.OK);

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(4001);
        empleado.setFechaBajaCia(fechaBaja);
        empleado.setTarjeta("000011112222");
        empleado.setAccesoAlmacen(true);
        empleado.setAccesoCPD(true);
        empleado.setIdOficina(1);

        List<AcTarjetas> listaTarjetas = new ArrayList<>();
        AcTarjetas tarjeta = new AcTarjetas();
        tarjeta.setTarjeta(empleado.getTarjeta());
        tarjeta.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
        tarjeta.setProcedencia(ProcedenciaEnum.MADRID.getNombreOficina());
        tarjeta.setAccesoAlmacen(true);
        tarjeta.setAccesoCPD(true);

        listaTarjetas.add(tarjeta);

        doNothing().when(empleadosRepository).updateEmployee(anyInt(),anyString(),anyBoolean(),anyBoolean(),any(),
                any(),any(),anyString(),anyString(),anyString(),anyString(),anyInt(),anyInt(),anyBoolean(),anyInt(),
                anyInt(),anyBoolean(),anyInt(),anyInt(),anyInt(),anyInt());
        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleado);
        when(gestionTarjetasRepository.findCardsOfDischargedEmployees()).thenReturn(listaTarjetas);
        when(gestionTarjetasRepository.findEmployeeCardByIdCia(any())).thenReturn(tarjeta);
        when(restTemplate.exchange(anyString(),eq(HttpMethod.POST),any(),eq(String.class))).thenReturn(response);
        doNothing().when(gestionTarjetasRepository).delete(any());

        //When
        Exception exception = null;
        try {
            gestionTarjetasService.deleteDischargedEmployeeCards(USER_LOGGED,USER_LOGGED_ID_CIA);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        //Then
        Assert.assertNull(exception);
    }
}
