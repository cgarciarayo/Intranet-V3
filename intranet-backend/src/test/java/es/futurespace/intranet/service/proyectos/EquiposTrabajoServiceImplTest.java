//package es.futurespace.intranet.service.proyectos;
//
//import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
//import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
//import es.futurespace.intranet.entity.proyectos.PrProyectos;
//import es.futurespace.intranet.exception.IntranetException;
//import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
//import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
//import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
//import es.futurespace.intranet.security.SecurityUtils;
//import es.futurespace.intranet.utils.AuthoritiesConstants;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.powermock.core.classloader.annotations.PowerMockIgnore;
//import org.powermock.core.classloader.annotations.PrepareForTest;
//import org.powermock.modules.junit4.PowerMockRunner;
//
//import java.sql.Date;
//import java.util.ArrayList;
//import java.util.List;
//import es.futurespace.intranet.utils.Mail;
//import org.springframework.test.util.ReflectionTestUtils;
//import org.yaml.snakeyaml.tokens.Token;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//
//@RunWith(PowerMockRunner.class)
//@PowerMockIgnore({"javax.management.*"})
//@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
//public class EquiposTrabajoServiceImplTest {
//
//    private final static String USER_LOGGED = "TEST_USER";
//    private final static Integer ID_PROJECT = 3761;
//    private final static Integer ID_EMPLOYEE=1081;
//
//    @InjectMocks
//    private EquiposTrabajoServiceImpl equiposTrabajoService;
//
//    @Mock
//    private EquiposTrabajoRepository equiposTrabajoRepository;
//
//    @Mock
//    private EmpleadosRepository empleadosRepository;
//
//    @Mock
//    private ProyectoRepository proyectoRepository;
//
//    @Before
//    public void init(){
//        MockitoAnnotations.initMocks(this);
//        ReflectionTestUtils.setField(equiposTrabajoService,
//                "equiposTrabajoRepository",
//                equiposTrabajoRepository);
//    }
//
//    // Save Equipo Trabajo
//    @Test
//    public void givenNullIdCiaEmpleadoWhenSaveEquipoTrabajoThrowsException(){
//        //Given
//        List<EmEmpleados> empleadosList = new ArrayList<>();
//        empleadosList.add(new EmEmpleados());
//
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.saveEquipoTrabajo(empleadosList,ID_PROJECT);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    // Update Equipo Trabajo
//    @Test
//    public void givenNullIdCiaEmpleadoWhenUpdateEquipoTrabajoThrowsException(){
//        //Given
//        List<EmEmpleados> empleadosList = new ArrayList<>();
//        empleadosList.add(new EmEmpleados());
//
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.updateEquipoTrabajo(empleadosList,ID_PROJECT);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    /*
//    @Test
//    public void givenEquipoTrabajoWhenSaveEquipoTrabajoThenOK(){
//        //Given
//        EmEmpleados empleado=new EmEmpleados();
//        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setIdProyecto(ID_PROJECT);
//        List<EmEmpleados> empleadoList=new ArrayList<>();
//        empleadoList.add(empleado);
//
//        //Given
//        List<Mail> equipoTrabajoGiven = new ArrayList<>();
//
//        // WHEN
//        Exception exception = null;
//        try {
//            when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleado);
//            when(empleadosRepository.findEmpleadosfromWorkTeam(any())).thenReturn(empleadoList);
//            when(proyectoRepository.getProyectoById(any())).thenReturn(proyecto);
//
//            List<Mail> equiposTrabajoFound = equiposTrabajoService.saveEquipoTrabajo(empleadoList,ID_PROJECT);
//
//        } catch (Exception e) {
//            exception = e;
//            e.printStackTrace();
//        }
//
//        // THEN
//        Assert.assertNull(exception);
//    }
//
//     */
//}
