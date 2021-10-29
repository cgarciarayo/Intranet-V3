package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.security.SecurityUtils;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class})
public class RolesServiceImplTest {

    private final static String ID_USER = "id";
    private final static Integer ID_CIA_EMPLEADO = 1;
    private final static Integer ID_ROL_USER = 8;
    private final static Integer ID_ROL_NOT_USER = 4;

    @Mock
    private RolesEmpleadoRepository rolesEmpleadoRepository;

    @Mock
    private EmpleadosRepository empleadosRepository;

    @InjectMocks
    private RolesServiceImpl rolesService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(rolesService,
                "rolesEmpleadoRepository",
                rolesEmpleadoRepository);
    }


    @Test
    public void givenNullIdRolWhenGetAllEmpleadosWithoutIdRolThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.getAllEmpleadosWithoutIdRol(null, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenInvalidIdRolWhenGetAllEmpleadosWithoutIdRolThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.getAllEmpleadosWithoutIdRol(-1, ID_USER);
        }catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenValidIdRolNotUserWhenGetAllEmpleadosWithoutIdRolThenOk() {

        //Given
        List<EmEmpleados> emEmpleadosList = new ArrayList<>();

        when(empleadosRepository.findEmpleadosWithoutConsultedIdRol(ID_ROL_NOT_USER)).thenReturn(emEmpleadosList);

        //When
        Exception exception = null;

        try{
            rolesService.getAllEmpleadosWithoutIdRol(ID_ROL_NOT_USER, ID_USER);
        }catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertNull(exception);
    }

    @Test
    public void givenValidIdRolUserWhenGetAllEmpleadosWithoutIdRolThenOk() {

        //Given
        List<EmEmpleados> emEmpleadosList = new ArrayList<>();

        when(empleadosRepository.findEmpleadosWithoutConsultedIdRol(ID_ROL_USER)).thenReturn(emEmpleadosList);

        //When
        Exception exception = null;

        try{
            rolesService.getAllEmpleadosWithoutIdRol(ID_ROL_USER, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        Assert.assertNull(exception);
    }




    @Test
    public void givenNullIdCiaEmpleadoWhenAssignRolesToAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.addRolesToAnEmpleado(null, new ArrayList<>(), ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenInvalidIdCiaEmpleadoWhenAssignRolesToAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.addRolesToAnEmpleado(-1, new ArrayList<>(), ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }



    @Test
    public void givenNullIdRolesListWhenAssignRolesToAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.addRolesToAnEmpleado(ID_CIA_EMPLEADO, null, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenIdRolesListWithInvalidIdRolWhenAssignRolesToAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        ArrayList<Integer> idRoles = new ArrayList<>();
        idRoles.add(1);
        idRoles.add(-1);

        try{
            rolesService.addRolesToAnEmpleado(ID_CIA_EMPLEADO, idRoles, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenIdRolesWithAlreadyExistingIdRolWhenAssignRolesToAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        ArrayList<Integer> idRoles = new ArrayList<>();
        idRoles.add(1);

        List<EmRolesEmpleado> rolesEmpleados = new ArrayList<>();
        EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
        rolEmpleado.setIdRol(ID_ROL_NOT_USER);
        rolEmpleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);

        rolesEmpleados.add(rolEmpleado);

        when(rolesEmpleadoRepository.findByIdRolAndIdCiaEmpleado(1, ID_CIA_EMPLEADO)).thenReturn(rolesEmpleados);

        try{
            rolesService.addRolesToAnEmpleado(ID_CIA_EMPLEADO, idRoles, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenIdRolesListWhenAssignRolesToAnEmpleadoThenOk() {

        //When
        Exception exception = null;

        ArrayList<Integer> idRoles = new ArrayList<>();
        idRoles.add(1);
        idRoles.add(2);

        EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
        rolEmpleado.setIdRol(1);
        rolEmpleado.setIdCiaEmpleado(2);
        rolEmpleado.setIdCiaUsuarioAlta(3);

        when(rolesEmpleadoRepository.save(rolEmpleado)).thenReturn(new EmRolesEmpleado());

        try{
            rolesService.addRolesToAnEmpleado(ID_CIA_EMPLEADO, idRoles, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        Assert.assertNull(exception);
    }


    @Test
    public void givenNullIdRolWhenAssignRoleToEmpleadosThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.addRoleToEmpleados(null, new ArrayList<>(), ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenInvalidIdRolWhenAssignRoleToEmpleadosThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.addRoleToEmpleados(-1, new ArrayList<>(), ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }



    @Test
    public void givenNullIdCiasEmpleadoListWhenAssignRoleToEmpleadosThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.addRoleToEmpleados(ID_ROL_NOT_USER, null, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenIdCiasEmpleadoListWithInvalidIdCiaEmpleadoWhenAssignRoleToEmpleadosThrowException() {

        //When
        Exception exception = null;

        ArrayList<Integer> idCiasEmpleado = new ArrayList<>();
        idCiasEmpleado.add(1);
        idCiasEmpleado.add(-1);

        try{
            rolesService.addRoleToEmpleados(ID_ROL_NOT_USER, idCiasEmpleado, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenIdCiasEmpleadoWithAlreadyExistingIdCiasEmpeladoAssignRoleToEmpleadosThrowException() {

        //When
        Exception exception = null;

        ArrayList<Integer> idRoles = new ArrayList<>();
        idRoles.add(1);

        List<EmRolesEmpleado> rolesEmpleados = new ArrayList<>();
        EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
        rolEmpleado.setIdRol(ID_ROL_NOT_USER);
        rolEmpleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);

        rolesEmpleados.add(rolEmpleado);

        when(rolesEmpleadoRepository.findByIdRolAndIdCiaEmpleado(1, ID_CIA_EMPLEADO)).thenReturn(rolesEmpleados);

        try{
            rolesService.addRoleToEmpleados(ID_CIA_EMPLEADO, idRoles, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenIdRolesListWhenAssignRoleToEmpleadosThenOk() {

        //When
        Exception exception = null;

        ArrayList<Integer> idRoles = new ArrayList<>();
        idRoles.add(1);
        idRoles.add(2);

        EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
        rolEmpleado.setIdRol(1);
        rolEmpleado.setIdCiaEmpleado(2);
        rolEmpleado.setIdCiaUsuarioAlta(3);

        when(rolesEmpleadoRepository.save(rolEmpleado)).thenReturn(new EmRolesEmpleado());

        try{
            rolesService.addRoleToEmpleados(ID_CIA_EMPLEADO, idRoles, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        Assert.assertNull(exception);
    }




    @Test
    public void givenNullIdCiaEmpleadoWhenDeleteRolesFromAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.deleteRolesFromAnEmpleado(null, new ArrayList<>(), ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenInvalidIdCiaEmpleadoWhenDeleteRolesFromAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.deleteRolesFromAnEmpleado(-1, new ArrayList<>(), ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }



    @Test
    public void givenNullIdRolesListWhenDeleteRolesFromAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        try{
            rolesService.deleteRolesFromAnEmpleado(ID_CIA_EMPLEADO, null, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenIdRolesListWithInvalidIdRolWhenDeleteRolesFromAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        ArrayList<Integer> idRoles = new ArrayList<>();
        idRoles.add(1);
        idRoles.add(-1);

        try{
            rolesService.deleteRolesFromAnEmpleado(ID_CIA_EMPLEADO, idRoles, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenNonExistingIdRoleWhenDeleteRolesFromAnEmpleadoThrowException() {

        //When
        Exception exception = null;

        ArrayList<Integer> idRoles = new ArrayList<>();
        idRoles.add(1);

        List<EmRolesEmpleado> rolesEmpleados = new ArrayList<>();

        when(rolesEmpleadoRepository.findByIdRolAndIdCiaEmpleado(1, ID_CIA_EMPLEADO)).thenReturn(rolesEmpleados);

        try{
            rolesService.deleteRolesFromAnEmpleado(ID_CIA_EMPLEADO, idRoles, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void givenIdRolesListWhenDeleteRolesFromAnEmpleadoThenOk() {

        //When
        Exception exception = null;

        ArrayList<Integer> idRoles = new ArrayList<>();
        idRoles.add(1);

        List<EmRolesEmpleado> rolesEmpleados = new ArrayList<>();
        EmRolesEmpleado rolEmpleado = new EmRolesEmpleado();
        rolEmpleado.setIdRol(1);
        rolEmpleado.setIdCiaEmpleado(2);
        rolEmpleado.setIdCiaUsuarioAlta(3);

        rolesEmpleados.add(rolEmpleado);

        when(rolesEmpleadoRepository.findByIdRolAndIdCiaEmpleado(1, ID_CIA_EMPLEADO)).thenReturn(rolesEmpleados);

        try{
            rolesService.deleteRolesFromAnEmpleado(ID_CIA_EMPLEADO, idRoles, ID_USER);
        }catch (Exception e){
            exception = e;
        }
        //Then
        Assert.assertNull(exception);
    }





}