package es.futurespace.intranet.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.fichajes.FichajeOnlineServiceImpl;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Date;

import java.util.List;

import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AcFichajes.class, AuthoritiesConstants.class})
public class FichajeOnlineServiceImplTest {

    private final static Date FECHA_FICHAJE = new java.util.Date();
    private static final int ID_CIA = 1;
    private static final int ORIGEN = 0;
    private static final int TIPO_CONEXION = 0;
    private static final String TARJETA = "TARJETA1";

    @InjectMocks
    private FichajeOnlineServiceImpl fichajeOnlineService;

    @Mock
    private AcFichajesRepository acFichajesRepository;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void givenAllCreateFichajeThenOK() throws Exception{

        PowerMockito.mockStatic(SecurityUtils.class);
        EmEmpleados empleado = new EmEmpleados();

        //Given
        AcFichajes fichaje = new AcFichajes();

        fichaje.setTipoConexion(TIPO_CONEXION);
        fichaje.setIdProcedencia(ORIGEN);
        fichaje.setHoraFichaje(FECHA_FICHAJE);
        fichaje.setTarjeta(TARJETA);
        fichaje.setIdCiaUsuario(ID_CIA);

        //When
        when(acFichajesRepository.save(fichaje)).thenReturn(fichaje);
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        AcFichajes createdFichaje = fichajeOnlineService.createFichaje(fichaje);

        //Then
        Assert.assertEquals(fichaje, createdFichaje);
    }

    @Test
    public void givenExistingFichajeWhenGetLastConnexionThenOk(){

        //Given
        AcFichajes fichaje = new AcFichajes();
        fichaje.setTipoConexion(TIPO_CONEXION);
        fichaje.setIdProcedencia(ORIGEN);
        fichaje.setHoraFichaje(FECHA_FICHAJE);
        fichaje.setTarjeta(TARJETA);
        fichaje.setIdCiaUsuario(ID_CIA);

        List<AcFichajes> acFichajesList = new ArrayList<>();
        acFichajesList.add(fichaje);
        AcFichajes fichajeAux = acFichajesList.get(0);

        //When
        when(acFichajesRepository.getUltimaConexion(ID_CIA,ORIGEN)).thenReturn(acFichajesList);

        //Then
        Assert.assertEquals(fichaje, fichajeAux);
    }

    @Test
    public void givenExistingFichajeWhenGetTimeConnexionThenOk(){

        //Given
        Date horaConexion;
        List<AcFichajes> fichajesList = new ArrayList<>();
        AcFichajes fichaje = new AcFichajes();
        fichaje.setTipoConexion(TIPO_CONEXION);
        fichaje.setIdProcedencia(ORIGEN);
        fichaje.setHoraFichaje(FECHA_FICHAJE);
        fichaje.setTarjeta(TARJETA);
        fichaje.setIdCiaUsuario(ID_CIA);

        fichajesList.add(fichaje);
        horaConexion = fichajesList.get(0).getHoraFichaje();

        //When
        when(acFichajesRepository.getHoraConexion(ID_CIA,ORIGEN,TIPO_CONEXION)).thenReturn(fichajesList);

        //Then
        Assert.assertEquals(horaConexion, FECHA_FICHAJE);

    }

    @Test
    public void givenNonExistingFichajeWhenGetTimeConnexionThenOk(){

        //EmEmpleados
        PowerMockito.mockStatic(SecurityUtils.class);
        EmEmpleados empleado = new EmEmpleados();

        //Given
        Date horaConexion;
        List<AcFichajes> fichajesList = new ArrayList<>();
        AcFichajes fichaje = new AcFichajes();

        fichajesList.add(fichaje);
        horaConexion = fichajesList.get(0).getHoraFichaje();

        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        when(acFichajesRepository.getHoraConexion(ID_CIA,ORIGEN,TIPO_CONEXION)).thenReturn(fichajesList);

        //Then
        Assert.assertEquals(horaConexion, null);

    }
}
