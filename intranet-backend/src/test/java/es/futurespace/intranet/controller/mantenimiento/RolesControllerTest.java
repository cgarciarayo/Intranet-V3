package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class RolesControllerTest{
    @InjectMocks
    private RolesController rolesController;

    @Mock
    private RolesService rolesService;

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
        ResponseEntity<Page<EmpleadosDTO>> result = null;

        List<EmpleadosDTO> empleadosDTOList = new ArrayList<>();
        Pageable pageable = PageRequest.of(0, 1);
        empleadosDTOList.add(mockEmpleadosDTO());
        PageImpl empleadosDTOPage = new PageImpl<>(empleadosDTOList, pageable, empleadosDTOList.size());


        try {
            Mockito.when(rolesService.getAllEmpleadosWithIdRol(Mockito.anyInt(), Mockito.anyString(), Mockito.any(Pageable.class),
                            Mockito.anyString()))
                    .thenReturn(empleadosDTOPage);

            result = rolesController.getAllRolesEmpleados(StringUtils.EMPTY, pageable, 0,0);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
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

            result = rolesController.getRolesFrom(Integer.valueOf(0),0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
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
            result = rolesController.getAllRolesEmpleadosExcept(roleUser.intValue(),0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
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
            Mockito.when(rolesService.addRoleToEmpleados(
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any()))
                    .thenReturn(rolesEmpleadoList);
            result=rolesController.assignRoleToEmpleados(8,empleadosIdCiasList,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());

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
                result=rolesController.assignRolesToEmpleado(8,idRolesList,0);

            } catch (IntranetException e) {
                throw new RuntimeException(e);
            }
            Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
            Assertions.assertTrue(!result.getBody().isEmpty());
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
            result=rolesController.deleteRolesFromAnEmpleado(8,idRolesList,0);
    }catch(IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}