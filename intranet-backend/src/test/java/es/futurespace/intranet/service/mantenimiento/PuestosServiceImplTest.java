package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosServiceImpl;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({ EmEmpleados.class, SecurityUtils.class, PuestosOnStartupCache.class, AuthoritiesConstants.class})
public class PuestosServiceImplTest {

    private final static String DESCRIPTION = "descripcion";
    private final static String ID_USER = "id";
    private final static int ID = 0;
    private final static BigDecimal COST_PER_HOUR = new BigDecimal(10);

    @Mock
    private PuestosRepository puestosRepository;

    @Mock
    private EmpleadosServiceImpl empleadosService;

    @InjectMocks
    private PuestosServiceImpl puestosService;

    private EmEmpleados empleadoTest;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PuestosOnStartupCache.class);
        ReflectionTestUtils.setField(puestosService,
                "puestosRepository",
                puestosRepository);
        ReflectionTestUtils.setField(puestosService, "empleadosService", empleadosService);
        initTestEmployee();
    }

    private void initTestEmployee(){
        EmEmpleados empleadoManager = new EmEmpleados();
        empleadoManager.setIdCiaEmpleado(9998);
        empleadoManager.setNombre("Antonela");
        empleadoManager.setPrimerApellido("Manivela");
        empleadoManager.setSegundoApellido("Pomela");
        empleadoManager.setEmail("notafakemail2@futrespace.test");

        empleadoTest = new EmEmpleados();
        empleadoTest.setIdCiaEmpleado(9999);
        empleadoTest.setNombre("Pablo Emilio");
        empleadoTest.setPrimerApellido("Escobar");
        empleadoTest.setSegundoApellido("Gaviria");
        empleadoTest.setEmail("notafakemail@futrespace.test");
        empleadoTest.setIdOficina(1);
        empleadoTest.setDiasVacacionesFuturo(22);
        empleadoTest.setDiasVacacionesPresente(9);
        empleadoTest.setDiasVacacionesPasado(3);
        empleadoTest.setDiasVacacionesTotal(12);
        empleadoTest.setVacacionesPasadoNoCaducan(false);
        empleadoTest.setManager(empleadoManager);
    }

    //Create
    @Test
    public void givenNullDescriptionWhenCreatePuestoThrowException() throws Exception {
        //Given
        CtPuestos puesto = new CtPuestos();
        puesto.setCosteHora(COST_PER_HOUR);
        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(null);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtPuestos createPuesto = puestosService.createPuestos(puesto, ID_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingPuestoWhenCreatePuestoThrowEx() throws Exception {
        //Given
        CtPuestos puesto = new CtPuestos();
        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        puesto.setNombre(DESCRIPTION);
        puesto.setCosteHora(COST_PER_HOUR);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(puesto);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtPuestos createdPuesto = puestosService.createPuestos(puesto, ID_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingPuestoWhenCreatePuestoThenOk() throws Exception {
        //Given
        CtPuestos puestos = new CtPuestos();
        List<CtPuestos> puestosList = new ArrayList<>();

        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        puestos.setNombre(DESCRIPTION);
        puestos.setCosteHora(COST_PER_HOUR);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(null);
        when(puestosRepository.save(puestos)).thenReturn(puestos);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        CtPuestos createdPuestos = puestosService.createPuestos(puestos, ID_USER);

        //Then
        Assert.assertEquals(puestos, createdPuestos);
    }

    //UPDATE
    @Test
    public void givenNullDescriptionWhenUpdatePuestoThrowException(){
        //Given
        CtPuestos puestos = new CtPuestos();
        puestos.setIdPuesto(ID);
        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(puestos);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtPuestos updatedPuesto = puestosService.updatePuestos(puestos, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingPuestoWhenUpdatePuestoThrowException(){
        //Given
        CtPuestos puestos = new CtPuestos();
        puestos.setIdPuesto(ID);
        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(null);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtPuestos updatedPuesto = puestosService.updatePuestos(puestos, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingPuestoWhenUpdatePuestoThenOk() throws Exception {
        //Given
        CtPuestos puestos = new CtPuestos();
        puestos.setIdPuesto(1);
        puestos.setNombre(DESCRIPTION);
        puestos.setCosteHora(COST_PER_HOUR);

        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosById(any())).thenReturn(puestos);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);
        when(puestosRepository.findById(any())).thenReturn(Optional.of(puestos));

        //When
        CtPuestos updatedPuesto = puestosService.updatePuestos(puestos, ID_USER);

        //Then
        Assert.assertEquals(puestos, updatedPuesto);
    }

    //DELETE
    @Test
    public void givenNonExistingPuestoWhenDeletePuestoThenThrowException(){
        //Given
        CtPuestos puestos = new CtPuestos();
        puestos.setIdPuesto(ID);

        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosById(puestos.getIdPuesto())).thenReturn(null);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtPuestos deletedPuesto = puestosService.bajaPuestos(puestos.getIdPuesto(), ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingPuestoWhenDeletePuestoThenOk() throws Exception {
        //Given
        CtPuestos puestos = new CtPuestos();
        puestos.setIdPuesto(ID);
        List<EmEmpleados> listaE = new ArrayList<>();

        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosById(any())).thenReturn(puestos);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);
        when(empleadosService.getAllEmployees(true, "empleados")).thenReturn(listaE);

        //When
        CtPuestos deletedPuesto = puestosService.bajaPuestos(puestos.getIdPuesto(), ID_USER);

        //Then
        Assert.assertEquals(deletedPuesto, puestos);
    }

    @Test
    public void givenExistingPositionAssignedToEmployeeWhenDeletePositionThenThrowException() throws Exception {
        //Given
        CtPuestos puesto = new CtPuestos();

        puesto.setConRentabilidad(false);
        puesto.setCosteHora(new BigDecimal(5));
        puesto.setNombre("test");
        puesto.setIdPuesto(ID);
        empleadoTest.setIdPuesto(ID);
        empleadoTest.setPuesto(puesto);
        List<EmEmpleados> listaE = new ArrayList<>();
        listaE.add(empleadoTest);

        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosById(any())).thenReturn(puesto);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);
        when(empleadosService.getAllEmployees(true, "empleados")).thenReturn(listaE);
        //When
        Exception exception = null;
        try{
            CtPuestos deletedPuesto = puestosService.bajaPuestos(puesto.getIdPuesto(), ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

}