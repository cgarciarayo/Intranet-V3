package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.*;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RolesControllerTest{
    @InjectMocks
    private RolesController rolesController;

    @Mock
    private RolesService rolesService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this); }

    /**
     * Mock EmpleadosDTO
     * @return EmpleadosDTO
     */
    private EmpleadosDTO mockEmpleadosDTO() {
        EmpleadosDTO empleadosDTO = new EmpleadosDTO();
        empleadosDTO.setIdCiaEmpleado(0);
        return empleadosDTO;
    }

    @Test
    public void testGetAllRolesEmpleados() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmpleadosDTO>> result = null;

        List<EmpleadosDTO> empleadosDTOList = new ArrayList<>();
        empleadosDTOList.add(mockEmpleadosDTO());

        try {
            Mockito.when(rolesService.getAllEmpleadosWithIdRol(Mockito.anyInt(), Mockito.anyString()))
                    .thenReturn(empleadosDTOList);

            result = rolesController.getAllRolesEmpleados(0);
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
    @Test
    public void testGetRolesFrom() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EmpleadosDTO> result = null;

        try{
            EmpleadosDTO empleadosDTO = new EmpleadosDTO();
            empleadosDTO.setIdCiaEmpleado(0);

            Mockito.when(rolesService.getEmpleadoWithRoles(Mockito.any()))
                    .thenReturn(empleadosDTO);

            result = rolesController.getRolesFrom(Integer.valueOf(0));
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
    @Test
    public void testGetAllRolesEmpleadosExcept() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmpleadosDTO>> result = null;

        EmpleadosDTO empleadosDTO = new EmpleadosDTO();
        Integer roleUser = 8;
        CtRoles rol = new CtRoles();
        rol.setIdRol(roleUser);
        List<CtRoles> roles = Arrays.asList(rol);
        empleadosDTO.setRoles(roles);
        List<EmpleadosDTO> empleadosDTOList = Arrays.asList(empleadosDTO);

        try {
            Mockito.when(rolesService.getAllEmpleadosWithoutIdRol(Mockito.any(),Mockito.any()))
                    .thenReturn(empleadosDTOList);
            result = rolesController.getAllRolesEmpleadosExcept(roleUser.intValue());
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }
    @Test
    public void testAssignRoleToEmpleados() {
        MockSecurityTest.mockSecurity();
        EmRolesEmpleado rolesEmpleado=new EmRolesEmpleado();
        rolesEmpleado.setIdCiaEmpleado(0);
        CtRoles rol=new CtRoles();
        rol.setIdRol(8);
        rol.setNombre("ROLE_USER");
        rolesEmpleado.setCtRoles(rol);
        ResponseEntity<List<EmRolesEmpleado>> result = null;
        List<EmRolesEmpleado> rolesEmpleadoList =Arrays.asList(rolesEmpleado);
        List<Integer> empleadosIdCiasList =Arrays.asList(0);

        try {
            Mockito.when(rolesService.addRolesToAnEmpleado(
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any()))
                    .thenReturn(rolesEmpleadoList);
            result=rolesController.assignRoleToEmpleados(8,empleadosIdCiasList);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());

    }
    @Test
    public void testAssignRolesToEmpleado() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmRolesEmpleado>> result = null;
        EmRolesEmpleado rolesEmpleado=new EmRolesEmpleado();
        rolesEmpleado.setIdCiaEmpleado(0);
        CtRoles rol=new CtRoles();
        rol.setIdRol(8);
        rol.setNombre("ROLE_USER");
        rolesEmpleado.setCtRoles(rol);
        List<Integer> idRolesList =Arrays.asList(0);
        List<EmRolesEmpleado> rolesEmpleadoList =Arrays.asList(rolesEmpleado);
            try {
                Mockito.when(rolesService.addRolesToAnEmpleado(
                        Mockito.any(),
                        Mockito.any(),
                        Mockito.any()))
                        .thenReturn(rolesEmpleadoList);
                result=rolesController.assignRolesToEmpleado(8,idRolesList);

            } catch (IntranetException e) {
                throw new RuntimeException(e);
            }
            Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
            Assert.assertTrue(!result.getBody().isEmpty());
        }
    @Test
    public void testDeleteRolesFromAnEmpleado() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmRolesEmpleado>> result = null;
        List<Integer> idRolesList =Arrays.asList(0);
        try{
            Mockito.doNothing().when(rolesService).deleteRolesFromAnEmpleado(Mockito.any(),
                    Mockito.any(),
                    Mockito.any());
            result=rolesController.deleteRolesFromAnEmpleado(8,idRolesList);
    }catch(IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
    @Test
    public void testGetFilterOptions() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<Integer>> result = null;
        List<Integer> filterOptionsByIdRolList = Arrays.asList(0);
       try {
           Mockito.when(rolesService.getFilterOptionsByIdCia(Mockito.any()))
                   .thenReturn(filterOptionsByIdRolList);
           result = rolesController.getFilterOptions();
       }catch (Exception e){
           Assert.fail();
       }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());

    }
}