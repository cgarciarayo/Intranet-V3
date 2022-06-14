package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.entity.fichajes.AcTipoFichaje;
import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.AcFichajesErroneosRepository;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.ValidationService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import static es.futurespace.intranet.utils.Constants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore("javax.management.*")
@PrepareForTest({SecurityUtils.class, AcFichajes.class, AcFichajesErroneos.class, AuthoritiesConstants.class})
public class FichajeOnlineServiceImplTest {

    private final static Date FECHA_FICHAJE = new java.util.Date();
    private static final int ID_CIA_EMPLEADO1 = 1;
    private static final int ID_CIA_EMPLEADO2 = 2;
    private static final int ORIGEN = 0;
    private static final int TIPO_CONEXION = 0;
    private static final String TARJETA = "TARJETA1";
    private static final Date FECHA_AFTER_CURRENT = new java.util.Date(System.currentTimeMillis() + 2629746000L); // Current date plus one month
    private static final Date FECHA_BEFORE_CURRENT = new java.util.Date(System.currentTimeMillis() - 2629746000L); // Current date minus one month
    private static final String USER_LOGGED = "TEST_USER";

    @Mock
    private AcFichajesRepository acFichajesRepository;
    @Mock
    private AcFichajesErroneosRepository acFichajesErroneosRepository;

    @InjectMocks
    private FichajeOnlineServiceImpl fichajeOnlineService;

    @InjectMocks
    private ValidationService serviceVal;

    private List<Integer> idList;

    private EmEmpleados empleados;

    private AcFichajes lastFichaje,lastFichajeCon, fichajePausa;

    private AcTipoProcedencia tipoProcedencia;

    private AcTipoFichaje tipoFichaje;

    private final Integer idProcedencia = 0;
    private Date l;

    private List<Date> fichajesPausa;

    private List<AcFichajes> fichajesList, fichajesListEmpty;

    private List<AcFichajesErroneos> acFichajesErroneos;

    private AcFichajesErroneos acFichajeErroneo;

    private boolean fichajeAnteriorPausa;

    private Integer tipoFichajeInt;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(fichajeOnlineService,
                "acFichajesRepository",
                acFichajesRepository);
        l = new java.sql.Date(System.currentTimeMillis());

        empleados = new EmEmpleados(9990, "Calimero", "Sanchez", "Robles", "ffe@gmail.com");

        tipoProcedencia = new AcTipoProcedencia(0);

        tipoFichaje = new AcTipoFichaje(1);

        Integer idTipoFichaje = tipoFichaje.getTipoFichaje();
        tipoFichaje.setTipoFichaje(0);
        tipoFichaje.setNombre("Conexion");
        lastFichaje = new AcFichajes(1, 9990, "Tarjeta1", l, tipoProcedencia,tipoFichaje);
        tipoFichaje.setTipoFichaje(2);
        tipoFichaje.setNombre("Pausa");
        lastFichajeCon = new AcFichajes(1, 9990, "Tarjeta1", l, tipoProcedencia,tipoFichaje);
        AcFichajes lastFichajeNull = new AcFichajes();
        lastFichajeNull = null;

        idList = new ArrayList<>();
        idList.add(1);
        idList.add(2);
        idList.add(1);

        fichajesPausa = new ArrayList<>();
        fichajesPausa.add(l);
        fichajesPausa.add(l);
        fichajePausa = new AcFichajes();


        fichajesList = new ArrayList<>();
        fichajesListEmpty = new ArrayList<>();
        /*fichajesList.add(lastFichaje);          // AcTipoFichaje Pausa
        fichajesList.add(lastFichajeCon);       // AcTipoFichaje Conexion*/


        acFichajeErroneo = new AcFichajesErroneos(1,9990, "Tarjeta1", l, tipoProcedencia, tipoFichaje);
        acFichajesErroneos = new ArrayList<>();
        acFichajesErroneos.add(acFichajeErroneo);
        acFichajesErroneos.add(acFichajeErroneo);
        acFichajesErroneos.add(acFichajeErroneo);

    }

    @Test
    public void testGetLastConnexionLastFichajeNotNull(){

        when(acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(empleados.getIdCiaEmpleado(), idProcedencia)).thenReturn(lastFichaje);
        Assertions.assertEquals(l, lastFichaje.getHoraFichaje());
        Assertions.assertNotNull(fichajeOnlineService.getLastConnexion(empleados,idProcedencia));
    }

    @Test
    public void testGetLastConnexionLastFichajeNull(){

        when(acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(empleados.getIdCiaEmpleado(), idProcedencia)).thenReturn(null);
        Assertions.assertEquals(l, lastFichaje.getHoraFichaje());
        assertNull(fichajeOnlineService.getLastConnexion(empleados,idProcedencia));
    }

    @Test
    public void testGetTimesPauseEmpty(){
        Integer id = empleados.getIdCiaEmpleado();
        when(acFichajesRepository.getFichajesOnDate(id, idProcedencia)).thenReturn(fichajesListEmpty);
        Assertions.assertEquals(fichajesListEmpty, fichajeOnlineService.getTimesPause(id));
    }

   /* @Test
    public void testGetTimesPauseTrue(){
       Integer id = empleados.getIdCiaEmpleado();
        fichajesList.add(lastFichajeCon);       // AcTipoFichaje Conexion
        fichajesList.add(lastFichaje);          // AcTipoFichaje Pausa

       when(acFichajesRepository.getFichajesOnDate(id, idProcedencia)).thenReturn(fichajesList);
       Assertions.assertEquals(fichajesPausa, fichajeOnlineService.getTimesPause(id));
   }*/

    @Test
    public void testGetAllFichajesErroneosByFechas(){
        Exception ex = null;
        try{
            when(acFichajesErroneosRepository.getFichajesErroneosByFechas(l,l)).thenReturn(acFichajesErroneos);
            Assert.assertEquals(acFichajesErroneos,fichajeOnlineService.getAllFichajesErroneosByFechas(l,l,anyString()));
        }catch(IntranetException e){
            ex = e;
        }
        assert ex != null;
        Assert.assertEquals(IntranetException.class, ex.getClass());
    }


    @Test
    public void givenAlreadyConnectedEmployeeWhenConnectionThrowException(){
        //Given
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO1);

        AcFichajes acFichajes = new AcFichajes();

        acFichajes.setAcTipoFichaje(new AcTipoFichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje()));

        when(acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(any(),any())).thenReturn(acFichajes);

        //When
        Exception exception = null;
        try{
            fichajeOnlineService.setNewFichajeOnline(empleado,CONNECT_CHECK_OUT);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());

    }

    @Test
    public void givenAlreadyDisconnectedEmployeeWhenDisconnectionThrowException(){
        //Given
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO1);

        AcFichajes acFichajes = new AcFichajes();

        acFichajes.setAcTipoFichaje(new AcTipoFichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()));

        when(acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(any(),any())).thenReturn(acFichajes);

        //When
        Exception exception = null;
        try{
            fichajeOnlineService.setNewFichajeOnline(empleado,DISCONNECT_CHECK_OUT);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());

    }

    @Test
    public void givenAlreadyPausedEmployeeWhenPausedThrowException(){
        //Given
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO1);

        AcFichajes acFichajes = new AcFichajes();

        acFichajes.setAcTipoFichaje(new AcTipoFichaje(TipoFichajesEnum.PAUSA.getIdTipoFichaje()));

        when(acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(any(),any())).thenReturn(acFichajes);

        //When
        Exception exception = null;
        try{
            fichajeOnlineService.setNewFichajeOnline(empleado,PAUSE_CHECK_OUT);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());

    }

    @Test
    public void givenNullSearchParameters(){
        Exception exception = null;
        Date fechaFinal = FECHA_AFTER_CURRENT;
        Date fechaInicial = null; // We put a null parameter
        List<Integer> idsEmpleados = new ArrayList<>();
        idsEmpleados.add(ID_CIA_EMPLEADO1);
        idsEmpleados.add(ID_CIA_EMPLEADO2);
        try{
            fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicial, fechaFinal, idsEmpleados, USER_LOGGED);
        }catch(Exception e){
            exception = e;
        }
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenRepeatedElemntsInList(){
        Exception exception = null;
        Date fechaInicial = FECHA_BEFORE_CURRENT;
        Date fechaFinal = FECHA_AFTER_CURRENT;
        List<Integer> idsEmpleados = new ArrayList<>();
        idsEmpleados.add(ID_CIA_EMPLEADO1);
        idsEmpleados.add(ID_CIA_EMPLEADO1); // Repeated ids
        try{
            fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicial, fechaFinal, idsEmpleados, USER_LOGGED);
        }catch(Exception e){
            exception = e;
        }
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenDateBeforeCurrent(){
        Exception exception = null;
        Date fechaInicial = FECHA_AFTER_CURRENT; // Date before the current one
        Date fechaFinal = new Date(System.currentTimeMillis());
        List<Integer> idsEmpleados = new ArrayList<>();
        idsEmpleados.add(ID_CIA_EMPLEADO1);
        idsEmpleados.add(ID_CIA_EMPLEADO2);
        try{
            fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicial, fechaFinal, idsEmpleados, USER_LOGGED);
        }catch(Exception e){
            exception = e;
        }
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenInitialDateAfterFinal(){
        Exception exception = null;
        Date fechaInicial = FECHA_BEFORE_CURRENT; // Date before the current one by one month
        Date fechaFinal = new Date(System.currentTimeMillis() - 2*2629746000L); // Date before the current one by two months
        List<Integer> idsEmpleados = new ArrayList<>();
        idsEmpleados.add(ID_CIA_EMPLEADO1);
        idsEmpleados.add(ID_CIA_EMPLEADO2);
        try{
            fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicial, fechaFinal, idsEmpleados, USER_LOGGED);
        }catch(Exception e){
            exception = e;
        }
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidSearchThenOk(){ //Code smell, Tests should include asserions
        Exception exception = null;
        Date fechaInicial = FECHA_BEFORE_CURRENT;
        Date fechaFinal = FECHA_AFTER_CURRENT;
        List<Integer> idsEmpleados = new ArrayList<>();
        idsEmpleados.add(ID_CIA_EMPLEADO1);
        idsEmpleados.add(ID_CIA_EMPLEADO2);
        List<AcFichajes> acFichajesList1 = new ArrayList<>();
        AcFichajes fichaje1 = new AcFichajes();

        fichaje1.setAcTipoFichaje(new AcTipoFichaje(TIPO_CONEXION));
        fichaje1.setAcTipoProcedencia(new AcTipoProcedencia(ORIGEN));
        fichaje1.setHoraFichaje(FECHA_FICHAJE);
        fichaje1.setTarjeta(TARJETA);
        fichaje1.setIdCiaEmpleado(ID_CIA_EMPLEADO1);
        acFichajesList1.add(fichaje1);
        List<AcFichajes> acFichajesList2 = new ArrayList<>();
        AcFichajes fichaje2 = new AcFichajes();

        fichaje2.setAcTipoFichaje(new AcTipoFichaje(TIPO_CONEXION));
        fichaje2.setAcTipoProcedencia(new AcTipoProcedencia(ORIGEN));
        fichaje2.setHoraFichaje(FECHA_FICHAJE);
        fichaje2.setTarjeta(TARJETA);
        fichaje2.setIdCiaEmpleado(ID_CIA_EMPLEADO2);
        acFichajesList2.add(fichaje2);

        when(acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(fechaInicial, fechaFinal, ID_CIA_EMPLEADO1)).thenReturn(acFichajesList1);
        when(acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(fechaInicial, fechaFinal, ID_CIA_EMPLEADO2)).thenReturn(acFichajesList2);
        try{
            fichajeOnlineService.getAllFichajesByFechasAndId(fechaInicial, fechaFinal, idsEmpleados, USER_LOGGED);
        }catch(Exception e){
            exception = e;
        }
        assert exception == null;
    }

    @Test
    public void getLastConnectionDateByTypeNull(){

        Integer idTipoFichaje = tipoFichaje.getTipoFichaje();
        when(acFichajesRepository.getLastAcFichajesByIdCiaAndIdProcedenciaAndIdTipoFichaje(
                empleados.getIdCiaEmpleado(), idProcedencia, idTipoFichaje)).thenReturn(null);
        assertNull(fichajeOnlineService.getLastConnectionDateByType(empleados,idProcedencia,idTipoFichaje));

    }
    @Test
    public void getLastConnectionDateByType(){

        Integer idTipoFichaje = tipoFichaje.getTipoFichaje();
        when(acFichajesRepository.getLastAcFichajesByIdCiaAndIdProcedenciaAndIdTipoFichaje(
                empleados.getIdCiaEmpleado(), idProcedencia, idTipoFichaje)).thenReturn(lastFichaje);
        assertNotNull(fichajeOnlineService.getLastConnectionDateByType(empleados,idProcedencia,idTipoFichaje));

    }
}
