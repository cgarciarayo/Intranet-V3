package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.EmpleadosLoginDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.SecurityUtils;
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
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class EmpleadosControllerTest {

    @InjectMocks
    EmpleadosController empleadosController;

    @Mock
    EmpleadosService empleadosService;

    @Mock
    AuthenticationFacade principal;

    private static EmEmpleados mockEmEmpleados() {
        CtOficinas ctOficinas = new CtOficinas();
        ctOficinas.setIdOficina(1);
        ctOficinas.setNombre("Oficina A");

        EmEmpleados emEmpleados = new EmEmpleados();
        emEmpleados.setOficina(ctOficinas);
        emEmpleados.setIdCiaEmpleado(0);
        return emEmpleados;
    }

    @Test
    public void testGetLoggedInEmployee() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EmpleadosLoginDTO> result=null;

        try {
            Mockito.when(empleadosService.obtenerEmpleadoAutenticado())
                    .thenReturn(mockEmEmpleados());

            result = empleadosController.getLoggedInEmployee();
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEmpleados() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Page<EmEmpleados>> result = null;

        EmEmpleados empleados = new EmEmpleados();
        Pageable pageable = PageRequest.of(0, 1);
        List<EmEmpleados> empleadosList = Arrays.asList(empleados);
        Page<EmEmpleados> empleadosPage = new
                PageImpl<>(empleadosList, pageable, empleadosList.size());

        try {
            Mockito.when(empleadosService.getEmpleados(Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(empleadosPage);
            result = empleadosController.getEmpleados(pageable, StringUtils.EMPTY, Boolean.TRUE,0);
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetEmpleadosSelector() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<Page<EmpleadoManagerSelectorDTO>> result = null;
        Pageable pageable = PageRequest.of(0, 1);


        EmpleadoManagerSelectorDTO empleadoManagerSelectorDTO = new EmpleadoManagerSelectorDTO();
        empleadoManagerSelectorDTO.setIdCiaEmpleado(0);
        List<EmpleadoManagerSelectorDTO> empleadoManagerSelectorDTOList = Arrays.asList(empleadoManagerSelectorDTO);
        Page<EmpleadoManagerSelectorDTO> empleadoManagerSelectorDTOPage = new PageImpl<>(empleadoManagerSelectorDTOList, pageable, empleadoManagerSelectorDTOList.size());


        try {
            Mockito.when(empleadosService.getEmpleados(Mockito.anyBoolean(), Mockito.anyString(),
                            Mockito.any(Pageable.class), Mockito.anyString(), Mockito.anyInt()))
                    .thenReturn(empleadoManagerSelectorDTOPage);


            result = empleadosController.getEmpleadosSelector(pageable, StringUtils.EMPTY, true,
                    StringUtils.EMPTY, 0,0);

        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody().getContent());

    }

    @Test
    public void testGetEmpleadosByIdCia() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EmEmpleados> result = null;
        EmEmpleados empleado = new EmEmpleados();

        try {
            Mockito.when(empleadosService.findEmpleadoByIdCia(Mockito.anyInt()))
                    .thenReturn(empleado);
            result = empleadosController.getEmpleadosByIdCia(0, 0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }


    @Test
    public void testNewEmployee() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EmEmpleados> result = null;

        try {
            EmEmpleados empleado = new EmEmpleados();
            empleado.setIdCiaEmpleado(0);

            Mockito.when(empleadosService.newEmployee(Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(empleado);

            result = empleadosController.newEmployee(new EmEmpleados(),0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdateEmployee() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EmEmpleados> result = null;

        try {
            EmEmpleados empleado = new EmEmpleados();
            empleado.setIdCiaEmpleado(0);

            Mockito.when(empleadosService.updateEmployee(Mockito.any(EmEmpleados.class), Mockito.any(), Mockito.any()))
                    .thenReturn(empleado);

            result = empleadosController.updateEmployee(new EmEmpleados(),0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdateIdCiaManagerEmployee() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EmEmpleados> result = null;

        EmEmpleados empleados = new EmEmpleados();
        empleados.setIdCiaEmpleado(0);

        try {
            Mockito.when(empleadosService.updateIdCiaManagerEmployee(Mockito.anyInt(), Mockito.anyInt(),
                            Mockito.anyInt(), Mockito.any()))
                    .thenReturn(empleados);

            result = empleadosController.updateIdCiaManagerEmployee(0, 1,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEmpleadosByPuesto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;
        CtPuestos puesto = new CtPuestos();
        puesto.setIdPuesto(0);
        puesto.setNombre("DEVELOPER");
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdPuesto(0);
        empleado.setPuesto(puesto);
        List<EmEmpleados> empleadosList = Arrays.asList(empleado);

        Mockito.when(empleadosService.findEmpleadoByIdPuesto(Mockito.anyInt()))
                .thenReturn(empleadosList);
        try {
            result = empleadosController.getEmpleadosByPuesto(0,0);
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetEmpleadosByPuestoTamSdm() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;
        List<EmEmpleados> empleados = new ArrayList<>();
        EmEmpleados empleado = new EmEmpleados();
        empleados.add(empleado);

        Mockito.when(empleadosService.findEmpleadoByIdPuestoTamSdm())
                .thenReturn(empleados);

        try {
            result = empleadosController.getEmpleadosByPuestoTamSdm(0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());


    }

    @Test
    public void testGetEmpleadoWithRol() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;

        EmEmpleados empleado = new EmEmpleados();
        Integer roleUser = 8;
        CtRoles rol = new CtRoles();
        rol.setIdRol(roleUser);
        rol.setNombre("ROLE_USER");
        List<CtRoles> roles = Arrays.asList(rol);
        empleado.setRoles(roles);
        List<EmEmpleados> empleados = Arrays.asList(empleado);

        Mockito.when(empleadosService.findEmpleadosWithIdRol(Mockito.any()))
                .thenReturn(empleados);

        try {
            result = empleadosController.getEmpleadoWithRol(roleUser.intValue(),0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetAllManagers() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<EmpleadosDTO>> result1 = null;
        ResponseEntity<List<EmpleadosDTO>> result2 = null;

        List<EmpleadosDTO> managers = new ArrayList<>();
        EmpleadosDTO manager = new EmpleadosDTO();
        managers.add(manager);

        try {
            Mockito.when(empleadosService.getAllManager(Mockito.anyBoolean()))
                    .thenReturn(managers);
            result1 = empleadosController.getAllManagers(true,0);
            result2 = empleadosController.getAllManagers(false,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assertions.assertTrue(!result1.getBody().isEmpty());
        Assertions.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assertions.assertTrue(!result2.getBody().isEmpty());
    }

    @Test
    public void testGetCountEmpleadosAssigned2Manager() {

        MockSecurityTest.mockSecurity();

        ResponseEntity<List<Integer>> result = null;
        List<Integer> idCiaEmpleados = Arrays.asList(0);

        try {
            Mockito.when(empleadosService.getCountEmployeesAssigned2Managers(Mockito.anyList()))
                    .thenReturn(idCiaEmpleados);
            result = empleadosController.getCountEmpleadosAssigned2Manager(new ArrayList<>(),0);
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetEmployeesByRTList() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaManager(0);
        List<EmEmpleados> empleadoList = Arrays.asList(empleado);
        List<Integer> idManagers = Arrays.asList(0, 1, 2);

        try {
            Mockito.when(empleadosService.getEmployeesByRTList(Mockito.anyList()))
                    .thenReturn(empleadoList);
            result = empleadosController.getEmployeesByRTList(idManagers,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetEmpleadosIdDeManagerExcelView() {

        MockSecurityTest.mockSecurity();
        ModelAndView excel = new ModelAndView();
        ModelAndView result = new ModelAndView();
        List<Integer> idsEmpleados = Arrays.asList(0, 1, 2, 3);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);


        try {
            Mockito.when(empleadosService.getEmpleadosIdDeManagerExcelView(Mockito.anyList(),
                            Mockito.any(HttpServletResponse.class)))
                    .thenReturn(excel);
            result = empleadosController.getEmpleadosIdDeManagerExcelView(idsEmpleados,
                    response,0);

        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatus());
    }

    @Test
    public void testGetRts() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;
        try {
            result = empleadosController.getRts(0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

    }

    @Test
    public void testGetRcs() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;
        try {
            result = empleadosController.getRcs(0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

}