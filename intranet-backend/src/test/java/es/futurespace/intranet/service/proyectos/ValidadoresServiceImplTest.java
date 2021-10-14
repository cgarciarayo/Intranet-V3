package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.EquipoTrabajoId;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

//@RunWith(PowerMockRunner.class)
//@PowerMockIgnore({"javax.management.*"})
//@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class ValidadoresServiceImplTest {
//    private final static String USER_LOGGED_IN = "user";
//    private final static Integer ID_PROJECT = 3761;
//    private final static Integer ID_EMPLOYEE=1081;
//
//    @Mock
//    private ProyectoRepository proyectoRepository;
//
//    @Mock
//    private EmpleadosRepository empleadosRepository;
//
//    @Mock
//    private ValidadoresRepository validadoresRepository;
//
//    @InjectMocks
//    private ValidadoresServiceImpl validadoresService;
//
//    @Before
//    public void init(){
//        MockitoAnnotations.initMocks(this);
//    }
//
//    //setValidador
////    @Test
////    public void givenNullIdProyectoWhenSetValidadorThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        Integer idProyecto = null;
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(idProyecto);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEmp(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.setValidador(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenNullIdCiaEmpleadoWhenSetValidadorThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_PROJECT);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        Integer idCiaEmpleado=null;
////        empleado.setIdCiaEmpleado(idCiaEmpleado);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.setValidador(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenNullFechaInicioWhenSetValidadorThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_PROJECT);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=null;
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.setValidador(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenNullFechaFinWhenSetValidadorThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_PROJECT);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=null;
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.setValidador(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenInvalidIdProyectoWhenSetValidadorThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_PROJECT);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
////        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleado);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.setValidador(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenInvalidIdCiaEmpleadoWhenSetValidadorThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_EMPLOYEE);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.setValidador(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    //deleteValidadores
////    @Test
////    public void givenNullIdProyectoWhenDeleteValidadoresThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        Integer idProyecto = null;
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(idProyecto);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.deleteValidadores(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenNullIdCiaEmpleadoWhenDeleteValidadoresThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_PROJECT);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        Integer idCiaEmpleado=null;
////        empleado.setIdCiaEmpleado(idCiaEmpleado);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.deleteValidadores(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenNullFechaInicioWhenDeleteValidadoresThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_PROJECT);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=null;
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.deleteValidadores(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenNullFechaFinWhenDeleteValidadoresThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_PROJECT);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=null;
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.deleteValidadores(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenInvalidIdProyectoWhenDeleteValidadoresThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_PROJECT);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
////        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleado);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.deleteValidadores(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
////
////    @Test
////    public void givenInvalidIdCiaEmpleadoWhenDeleteValidadoresThrowsException(){
////        //Given
////        PrValidadores validador=new PrValidadores();
////        PrProyectos proyecto=new PrProyectos();
////        proyecto.setId(ID_EMPLOYEE);
////        EquipoTrabajoId equipoTrabajoId=new EquipoTrabajoId();
////        EmEmpleados empleado=new EmEmpleados();
////        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
////        equipoTrabajoId.setEmpleado(empleado);
////        equipoTrabajoId.setProyecto(proyecto);
////        Date fechaInicio=Date.valueOf("2020-10-12");
////        Date fechafin=Date.valueOf("2020-11-12");
////        validador.setEpid(equipoTrabajoId);
////        validador.setFechaInicio(fechaInicio);
////        validador.setFechaFin(fechafin);
////        List<PrValidadores> validadores=new ArrayList<>();
////        validadores.add(validador);
////        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.deleteValidadores(validadores, USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
//
////    //getValidadores
////    public void givenNullidProyectoWhenGetValidadorThrowsException(){
////
////        //When
////        Exception exception = null;
////        try{
////            validadoresService.getValidador(ID_PROJECT,USER_LOGGED_IN);
////        } catch (Exception e){
////            exception = e;
////        }
////        //Then
////        assert exception != null;
////        Assert.assertEquals(IntranetException.class, exception.getClass());
////    }
//
//    @Test
//    public void givenIdProyectoWhenGetValidadoresThenOk() throws IntranetException {
//        //Given
//        List<PrValidadores> validadoresGiven = new ArrayList<>();
//        List<Integer> proyectos=new ArrayList<>();
//        proyectos.add(ID_PROJECT);
//        when(proyectoRepository.findAllIdsProyecto()).thenReturn(proyectos);
//        //When
//        List<PrValidadores> validadoresFound = validadoresService.getValidador(ID_PROJECT,USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(validadoresGiven, validadoresFound);
//    }


}
