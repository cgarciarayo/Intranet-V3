package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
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
import es.futurespace.intranet.utils.Mail;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

//@RunWith(PowerMockRunner.class)
//@PowerMockIgnore({"javax.management.*"})
//@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class EquiposTrabajoServiceImplTest {

//    private final static String USER_LOGGED_IN = "user";
//    private final static Integer ID_PROJECT = 3761;
//    private final static Integer ID_EMPLOYEE=1081;
//        @Mock
//        private EquiposTrabajoRepository equiposTrabajoRepository;
//
//        @Mock
//        private EmpleadosRepository empleadosRepository;
//
//        @Mock
//        private ProyectoRepository proyectoRepository;
//
//        @InjectMocks
//        private EquiposTrabajoServiceImpl equiposTrabajoService;
//
//        @Before
//        public void init(){
//            MockitoAnnotations.initMocks(this);
//        }

    //findOfertasByProyecto
//    @Test
//    public void givenNullIdProyectoWhenFindEquipoTrabajoThrowsException(){
//        //Given
//        Integer idProyecto = null;
//        List<Integer> ids=new ArrayList<>();
//        ids.add(idProyecto);
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.findByIds(ids, USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Test
//    public void givenIdProyectoWhenEquipoTrabajoThenOk() throws IntranetException {
//        //Given
//        List<PrEquiposTrabajo> equipoTrabajoGiven = new ArrayList<>();
//        List<Integer> ids=new ArrayList<>();
//        ids.add(ID_PROJECT);
//
//        //When
//        List<PrEquiposTrabajo> equipoTrabajoFound = equiposTrabajoService.findByIds(ids, USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(equipoTrabajoGiven, equipoTrabajoFound);
//    }
//
//    //getbyIdEmpleadoProyecto
//    @Test
//    public void givenNullIdProyectoWhenFindIdEmpleadoForProyectThrowsException(){
//        //Given
//        Integer idProyecto = null;
//        //When
//        Exception exception = null;
//        try{
//           equiposTrabajoService.getIdByIdEmpleadosDelProyecto(idProyecto,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Test
//    public void givenIdProyectoWhenFindIdEmpleadoForProyectThenOk() throws IntranetException {
//        //Given
//        List<Integer> empleadosGiven = new ArrayList<>();
//
//        //When
//        List<Integer> empleadosFound = equiposTrabajoService.getIdByIdEmpleadosDelProyecto(ID_PROJECT,USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(empleadosGiven, empleadosFound);
//    }
//
//    //getEmpleadoPorProyecto
//    @Test
//    public void givenNullIdProyectoWhenFindEmpleadoPorProyectoThrowsException(){
//        //Given
//        Integer idProyecto = null;
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.getEmpleadoPorProyecto(idProyecto,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Test
//    public void givenIdProyectoWhenGetEmpleadoPorProyectThenOk() throws IntranetException {
//        //Given
//        List<EmEmpleados> empleadosGiven = new ArrayList<>();
//
//        //When
//        List<EmEmpleados> empleadosFound = equiposTrabajoService.getEmpleadoPorProyecto(ID_PROJECT,USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(empleadosGiven, empleadosFound);
//    }
//
//    //FindByIdProyecto
//    @Test
//    public void givenNullIdProyectoWhenFindByIdProyectoThrowsException(){
//        //Given
//        Integer idProyecto = null;
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.findByIdProyecto(idProyecto,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Test
//    public void givenIdProyectoWhenFinByIdProyectoThenOk() throws IntranetException {
//        //Given
//        List<PrEquiposTrabajo> equiposTrabajoGiven = new ArrayList<>();
//
//        //When
//        List<PrEquiposTrabajo> equiposTrabajoFound = equiposTrabajoService.findByIdProyecto(ID_PROJECT,USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(equiposTrabajoGiven, equiposTrabajoFound);
//    }
//
//    //FindByIdempleadoIdProyecto
//    @Test
//    public void givenNullIdProyectoWhenFindByIdEmpleadoIdProyectoThrowsException(){
//        //Given
//        Integer idProyecto = null;
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.findByIdEmpleadoAndIdProyecto(ID_EMPLOYEE,idProyecto,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//    @Test
//    public void givenNullIdCiaEmpleadoWhenFindByIdEmpleadoIdProyectoThrowsException(){
//        //Given
//        Integer idEmpleado=null;
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.findByIdEmpleadoAndIdProyecto(idEmpleado,ID_PROJECT,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//    @Test
//    public void givenIdProyectoWhenFindByIdEmpleadoAndIdProyectoThenOk() throws IntranetException {
//        //Given
//        PrEquiposTrabajo equiposTrabajoGiven = new PrEquiposTrabajo();
//        EmEmpleados empleado=new EmEmpleados();
//        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
//        Date fechaInicio=Date.valueOf("2020-01-1");
//        Date fechaFin=Date.valueOf("2020-12-31");
//        Integer dedicacion=50;
//        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
//        equiposTrabajoGiven.setEmpleado(empleado);
//        PrProyectos proyecto=new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        equiposTrabajoGiven.setProyecto(proyecto);
//        equiposTrabajoGiven.setFechaInicio(fechaInicio);
//        equiposTrabajoGiven.setFechaFin(fechaFin);
//        equiposTrabajoGiven.setDedicacion(dedicacion);
//        equiposTrabajoGiven.setFechaAlta(fechaAlta);
//        equiposTrabajoGiven.setIdProyectoEmpleado(3);
//        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleado);
//        when(equiposTrabajoRepository.findByIdEmpleadoAndIdProyecto(any(),any())).thenReturn(equiposTrabajoGiven);
//        //When
//        PrEquiposTrabajo equiposTrabajoFound = equiposTrabajoService.findByIdEmpleadoAndIdProyecto(ID_EMPLOYEE,ID_PROJECT,USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(equiposTrabajoGiven, equiposTrabajoFound);
//    }
//
//    //getEmpleadosNoHanImputado
//    @Test
//    public void givenNullIdProyectoWhenGetEmpleadosNoHanImputadoThrowsException(){
//        //Given
//        Integer idProyecto=null;
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.getEmpleadosNoHanImputadoAlProyecto(idProyecto,null,null,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Test
//    public void givenNullFechaInicioWhenGetEmpleadosNoHanImputadoThrowsException(){
//        //Given
//        Date fechaInicio=null;
//        Date fechafin=Date.valueOf("2020-11-12");
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.getEmpleadosNoHanImputadoAlProyecto(ID_PROJECT,fechaInicio,fechafin,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//    @Test
//    public void givenNullFechaFinWhenGetEmpleadosNoHanImputadoThrowsException(){
//        //Given
//        Date fechaInicio=Date.valueOf("2020-10-12");
//        Date fechafin=null;
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.getEmpleadosNoHanImputadoAlProyecto(ID_PROJECT,fechaInicio,fechafin,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//    @Test
//    public void givenIdProyectoWhenGetEmpleadosNoHanImputadoThenOk() throws IntranetException {
//        //Given
//        List<EmEmpleados> empleadosGiven = new ArrayList<>();
//        Date fechInicio=Date.valueOf("2020-10-12");
//        Date fechafin=Date.valueOf("2020-11-12");
//        //When
//        List<EmEmpleados> empleadosFound = equiposTrabajoService.getEmpleadosNoHanImputadoAlProyecto(ID_PROJECT,fechInicio,fechafin,USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(empleadosGiven, empleadosFound);
//    }
//
//    //AsignarequipoTrabajo
//    @Test
//    public void givenNullIdCiaEmpleadoWhenAsignarEquipoTrabajoThrowsException(){
//        //Given
//        Date fechaInicio=Date.valueOf("2020-01-1");
//        Date fechaFin=Date.valueOf("2020-12-31");
//        EmEmpleados empleado=new EmEmpleados();
//        Integer dedicacion=50;
//        PrProyectos proyecto=new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
//        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
//        equipo.setProyecto(proyecto);
//        equipo.setEmpleado(empleado);
//        equipo.setDedicacion(dedicacion);
//        equipo.setFechaAlta(fechaAlta);
//        equipo.setFechaFin(fechaFin);
//        equipo.setFechaInicio(fechaInicio);
//        List<PrEquiposTrabajo> aux=new ArrayList<>();
//        aux.add(equipo);
//
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//    @Test
//    public void givenNullFechaInicioWhenAsignarEquipoTrabajoThrowsException(){
//        //Given
//        Date fechaInicio=null;
//        Date fechaFin=Date.valueOf("2020-12-31");
//        EmEmpleados empleado=new EmEmpleados();
//        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
//        Integer dedicacion=50;
//        PrProyectos proyecto=new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
//        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
//        equipo.setProyecto(proyecto);
//        equipo.setEmpleado(empleado);
//        equipo.setDedicacion(dedicacion);
//        equipo.setFechaAlta(fechaAlta);
//        equipo.setFechaFin(fechaFin);
//        equipo.setFechaInicio(fechaInicio);
//        List<PrEquiposTrabajo> aux=new ArrayList<>();
//        aux.add(equipo);
//
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Test
//    public void givenNullFechaFinWhenAsignarEquipoTrabajoThrowsException(){
//        //Given
//        Date fechaInicio=Date.valueOf("2020-01-1");
//        Date fechaFin=null;
//        EmEmpleados empleado=new EmEmpleados();
//        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
//        Integer dedicacion=50;
//        PrProyectos proyecto=new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
//        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
//        equipo.setProyecto(proyecto);
//        equipo.setEmpleado(empleado);
//        equipo.setDedicacion(dedicacion);
//        equipo.setFechaAlta(fechaAlta);
//        equipo.setFechaFin(fechaFin);
//        equipo.setFechaInicio(fechaInicio);
//        List<PrEquiposTrabajo> aux=new ArrayList<>();
//        aux.add(equipo);
//
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Test
//    public void givenNullDedicacionWhenAsignarEquipoTrabajoThrowsException(){
//        //Given
//        Date fechaInicio=Date.valueOf("2020-01-1");
//        Date fechaFin=Date.valueOf("2020-12-31");
//        EmEmpleados empleado=new EmEmpleados();
//        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
//        Integer dedicacion=null;
//        PrProyectos proyecto=new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
//        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
//        equipo.setProyecto(proyecto);
//        equipo.setEmpleado(empleado);
//        equipo.setDedicacion(dedicacion);
//        equipo.setFechaAlta(fechaAlta);
//        equipo.setFechaFin(fechaFin);
//        equipo.setFechaInicio(fechaInicio);
//        List<PrEquiposTrabajo> aux=new ArrayList<>();
//        aux.add(equipo);
//
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Test
//    public void givenNullFechaAltaWhenAsignarEquipoTrabajoThrowsException(){
//        //Given
//        Date fechaInicio=Date.valueOf("2020-01-1");
//        Date fechaFin=Date.valueOf("2020-12-31");
//        EmEmpleados empleado=new EmEmpleados();
//        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
//        Integer dedicacion=50;
//        PrProyectos proyecto=new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        java.util.Date fechaAlta= null;
//        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
//        equipo.setProyecto(proyecto);
//        equipo.setEmpleado(empleado);
//        equipo.setDedicacion(dedicacion);
//        equipo.setFechaAlta(fechaAlta);
//        equipo.setFechaFin(fechaFin);
//        equipo.setFechaInicio(fechaInicio);
//        List<PrEquiposTrabajo> aux=new ArrayList<>();
//        aux.add(equipo);
//
//        //When
//        Exception exception = null;
//        try{
//            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Test
//    public void givenEquipoTrabajoWhenAsignarEquipoTrabajoThenOK() throws IntranetException{
//        //Given
//        Date fechaInicio=Date.valueOf("2020-01-1");
//        Date fechaFin=Date.valueOf("2020-12-31");
//        EmEmpleados empleado=new EmEmpleados();
//        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
//        Integer dedicacion=50;
//        PrProyectos proyecto=new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
//        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
//        equipo.setProyecto(proyecto);
//        equipo.setEmpleado(empleado);
//        equipo.setDedicacion(dedicacion);
//        equipo.setFechaAlta(fechaAlta);
//        equipo.setFechaFin(fechaFin);
//        equipo.setFechaInicio(fechaInicio);
//        List<PrEquiposTrabajo> aux=new ArrayList<>();
//        List<EmEmpleados> empleadoList=new ArrayList<>();
//        empleadoList.add(empleado);
//        aux.add(equipo);
//        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleado);
//        when(empleadosRepository.findEmpleadosfromWorkTeam(any())).thenReturn(empleadoList);
//        when(equiposTrabajoRepository.findByIdProyecto(any())).thenReturn(aux);
//        when(equiposTrabajoRepository.findByIdEmpleadosDelProyecto(any())).thenReturn(empleadoList);
//
//        //Given
//        List<Mail> equipoTrabajoGiven = new ArrayList<>();
//        //When
//        List<Mail> equiposTrabajoFound = equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(equipoTrabajoGiven, equiposTrabajoFound);
//    }


}
