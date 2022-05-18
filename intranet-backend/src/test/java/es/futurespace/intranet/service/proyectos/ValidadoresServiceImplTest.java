package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import es.futurespace.intranet.utils.enums.RolesEnum;
import es.futurespace.intranet.utils.mail.MailSender;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class ValidadoresServiceImplTest {
    private final static String USER_LOGGED_IN = "user";
    private EmEmpleados empleadoTest;
    private PrProyectos proyectoTest;
    private PrValidadores validadorTest;

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private EmpleadosRepository empleadosRepository;

    @Mock
    private ValidadoresRepository validadoresRepository;

    @Mock
    private RolesEmpleadoRepository rolesEmpleadoRepository;

    @Mock
    private MailSender mailSender;

    @InjectMocks
    private ValidadoresServiceImpl validadoresService;

    @Before
    public void init(){
        initTestEmployee();
        initTestProject();
        initTestValidador();
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SecurityUtils.class);

        ReflectionTestUtils.setField(validadoresService, "proyectoRepository", proyectoRepository);
        ReflectionTestUtils.setField(validadoresService, "validadoresRepository", validadoresRepository);
        ReflectionTestUtils.setField(validadoresService, "rolesEmpleadoRepository", rolesEmpleadoRepository);
        ReflectionTestUtils.setField(validadoresService, "empleadosRepository", empleadosRepository);
        ReflectionTestUtils.setField(validadoresService, "mailSender", mailSender);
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
        empleadoTest.setManager(empleadoManager);

        CtRoles roles = new CtRoles();
        roles.setIdRol(RolesEnum.ROLE_VALIDADOR.getIdRol());

        empleadoTest.setRoles(new ArrayList<>());
        empleadoTest.getRoles().add(roles);
    }

    private void initTestProject(){

        proyectoTest = new PrProyectos();
        proyectoTest.setIdProyecto(100000);
    }
    private void initTestValidador(){
        EmEmpleados empleadoManager = new EmEmpleados();
        empleadoManager.setIdCiaEmpleado(9998);
        empleadoManager.setNombre("Antonela");
        empleadoManager.setPrimerApellido("Manivela");
        empleadoManager.setSegundoApellido("Pomela");
        empleadoManager.setEmail("notafakemail2@futrespace.test");

        validadorTest = new PrValidadores();
        validadorTest.setIdCiaEmpleado(9997);
        validadorTest.setIdProyecto(17999);
        validadorTest.setIdValidador(1);
        validadorTest.setFechaInicio(Date.valueOf(LocalDate.of(2020,1,1)));
        validadorTest.setFechaFin(Date.valueOf(LocalDate.of(2022,1,1)));
    }

    @Test
    public void givenIdProyectoWhenGetValidadoresByIdProyectoThenOk(){
        // WHEN
        Exception exception = null;
        List<PrValidadores> validadoresList = new ArrayList<>();
        List<PrValidadores> result = null;
        validadoresList.add(validadorTest);
        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(validadoresRepository.findActiveValidadoresByIdProyecto(any())).thenReturn(validadoresList);

            result = validadoresService.getValidadoresByIdProyecto(1,USER_LOGGED_IN);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
        Assert.assertEquals(validadoresList, result);
    }

    @Test
    public void givenInvalidIdProyectoWhenGetValidadoresByIdProyectoThenThrowIntranetException(){
        // WHEN
        Exception exception = null;

        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(null);
            validadoresService.getValidadoresByIdProyecto(1,USER_LOGGED_IN);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenAnyErrorWhenGetValidadoresByIdProyectoThenThrowAnyException(){
        // WHEN
        Exception exception = null;

        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(validadoresRepository.findActiveValidadoresByIdProyecto(any())).thenThrow(new NullPointerException());
            validadoresService.getValidadoresByIdProyecto(1,USER_LOGGED_IN);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(NullPointerException.class, exception.getClass());
    }

    @Test
    public void givenListWhenSaveValidadoresForNewProjectThenOk(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);

        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(validadoresRepository.save(any())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());
            validadoresService.saveValidadoresForNewProject(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenEmptyListWhenSaveValidadoresForNewProjectThenOk(){
        // WHEN
        Exception exception = null;

        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(validadoresRepository.save(any())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());
            validadoresService.saveValidadoresForNewProject(new ArrayList<>(),proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }
        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenInvalidIdProyectoWhenSaveValidadoresForNewProjectThenThrowIntranetException(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);

        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());
            validadoresService.saveValidadoresForNewProject(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenAnyErrorWhenSaveValidadoresForNewProjectThenThrowAnyException(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);
        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(validadoresRepository.save(any())).thenThrow(new NullPointerException());
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());
            validadoresService.saveValidadoresForNewProject(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(NullPointerException.class, exception.getClass());
    }

    @Test
    public void givenListWhenUpdateValidadoresProyectoThenOk(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);
        new EmEmpleados();
        EmEmpleados anotherEmployee;
        anotherEmployee = new EmEmpleados();
        anotherEmployee.setIdCiaEmpleado(9950);
        anotherEmployee.setNombre("Isabel");
        anotherEmployee.setPrimerApellido("Diaz");
        anotherEmployee.setSegundoApellido("Ayuso");
        anotherEmployee.setEmail("iayuso@futrespace.test");
        anotherEmployee.setIdOficina(1);
        empleadosList.add(anotherEmployee);


        List<PrValidadores> validadoresList = new ArrayList<>();
        validadoresList.add(validadorTest);
        PrValidadores anotherValidador = new PrValidadores();
        anotherValidador.setIdValidador(2);
        anotherValidador.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        anotherValidador.setIdProyecto(proyectoTest.getIdProyecto());
        validadoresList.add(anotherValidador);

        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(validadoresRepository.findActiveValidadoresByIdProyecto(any())).thenReturn(validadoresList);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());
            doNothing().when(validadoresRepository).dischargeValidadorByIdProyectoAndIdCia(proyectoTest.getIdProyecto(),
                    empleadoTest.getIdCiaEmpleado());
            when(validadoresRepository.save(any())).thenReturn(null);
            validadoresService.updateValidadoresProyecto(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenInvalidIdProyectoWhenUpdateValidadoresProyectoThenThrowIntranetException(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);

        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());
            validadoresService.updateValidadoresProyecto(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenEmptyListWhenUpdateValidadoresProyectoThenOk(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();

        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(validadoresRepository.save(any())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());
            validadoresService.updateValidadoresProyecto(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }
        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenAnyErrorWhenUpdateValidadoresProyectoThenThrowAnyException(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);
        List<PrValidadores> validadoresList = new ArrayList<>();
        validadoresList.add(validadorTest);

        try {
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(validadoresRepository.findActiveValidadoresByIdProyecto(any())).thenReturn(validadoresList);
            when(validadoresRepository.save(any())).thenThrow(new NullPointerException());
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());
            validadoresService.updateValidadoresProyecto(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(NullPointerException.class, exception.getClass());
    }

    @Test
    public void givenValidListWhenValidateValidadoresThenOk(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);
        EmEmpleados anotherEmployee = new EmEmpleados();
        anotherEmployee.setIdCiaEmpleado(9950);
        anotherEmployee.setNombre("Isabel");
        anotherEmployee.setPrimerApellido("Diaz");
        anotherEmployee.setSegundoApellido("Ayuso");
        anotherEmployee.setEmail("iayuso@futrespace.test");
        anotherEmployee.setIdOficina(1);
        empleadosList.add(anotherEmployee);

        try {
            when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleadoTest);
            when(rolesEmpleadoRepository.save(any())).thenReturn(null);
            validadoresService.validateValidadores(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenNonExistingEmployeeWhenValidateValidadoresThenThrowIntranetException(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);

        try {
            when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(null);
            when(rolesEmpleadoRepository.save(any())).thenReturn(null);
            validadoresService.validateValidadores(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenDischargedEmployeeWhenValidateValidadoresThenThrowIntranetException(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);
        EmEmpleados anotherEmployee = new EmEmpleados();
        anotherEmployee.setIdCiaEmpleado(9950);
        anotherEmployee.setNombre("Isabel");
        anotherEmployee.setPrimerApellido("Diaz");
        anotherEmployee.setSegundoApellido("Ayuso");
        anotherEmployee.setEmail("iayuso@futrespace.test");
        anotherEmployee.setIdOficina(1);
        anotherEmployee.setIdPuesto(PuestosEnum.BECARIO.getIdPuesto());
        anotherEmployee.setFechaBajaCia(Date.valueOf(LocalDate.of(2005,1,1)));
        empleadosList.add(anotherEmployee);

        try {
            when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(anotherEmployee);
            when(rolesEmpleadoRepository.save(any())).thenReturn(null);
            validadoresService.validateValidadores(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenEmployeeWithNotValidPuestoWhenValidateValidadoresThenThrowIntranetException(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);
        EmEmpleados anotherEmployee = new EmEmpleados();
        anotherEmployee.setIdCiaEmpleado(9950);
        anotherEmployee.setNombre("Isabel");
        anotherEmployee.setPrimerApellido("Diaz");
        anotherEmployee.setSegundoApellido("Ayuso");
        anotherEmployee.setEmail("iayuso@futrespace.test");
        anotherEmployee.setIdOficina(1);
        anotherEmployee.setIdPuesto(PuestosEnum.BECARIO.getIdPuesto());
        empleadosList.add(anotherEmployee);

        try {
            when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(anotherEmployee);
            when(rolesEmpleadoRepository.save(any())).thenReturn(null);
            validadoresService.validateValidadores(empleadosList,proyectoTest.getIdProyecto());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
}
