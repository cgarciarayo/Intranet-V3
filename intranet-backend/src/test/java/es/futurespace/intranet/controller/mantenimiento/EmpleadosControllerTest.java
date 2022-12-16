package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import org.apache.commons.lang3.StringUtils;
import org.jcp.xml.dsig.internal.dom.Utils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class EmpleadosControllerTest{

    @InjectMocks
    EmpleadosController empleadosController;

    @Mock
    EmpleadosService empleadosService;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
        List<EmEmpleados> empleadosList = new ArrayList<>();
        EmEmpleados empleado = new EmEmpleados();
    }

    public void testGetLoggedInEmployee() {
    }

    public void testGetAllEmployees() {
    }

    @Test
    @Ignore
    public void testGetEmpleados() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<Page<EmpleadoManagerSelectorDTO>> result = null;
        Pageable pageable = PageRequest.of(0, 8);;

        EmpleadoManagerSelectorDTO empleadoManagerSelectorDTO = new EmpleadoManagerSelectorDTO();
        empleadoManagerSelectorDTO.setIdCiaEmpleado(0);
        List<EmpleadoManagerSelectorDTO> empleadoManagerSelectorDTOList = Arrays.asList(empleadoManagerSelectorDTO);
        Page<EmpleadoManagerSelectorDTO> empleadoManagerSelectorDTOPage = new PageImpl<>(empleadoManagerSelectorDTOList, pageable, empleadoManagerSelectorDTOList.size());


        try {
            Mockito.when(empleadosService.getEmpleados(Mockito.anyBoolean(),Mockito.anyString(),
                            Mockito.any(Pageable.class), Mockito.anyString(), Mockito.anyInt()))
                    .thenReturn(empleadoManagerSelectorDTOPage);

            result = empleadosController.getEmpleados(pageable, StringUtils.EMPTY, true,
                    StringUtils.EMPTY, 0);

        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody().getContent() != null);

    }

    @Test
    public void testGetEmpleadosByIdCia() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EmEmpleados> result = null;
        EmEmpleados empleado = new EmEmpleados();

        Mockito.when(empleadosService.findEmpleadoByIdCia(Mockito.anyInt()))
                .thenReturn(empleado);

        try {
            result = empleadosController.getEmpleadosByIdCia(0);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }

    @Test
    public void testGetEmpleadosByIdsCia() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<EmEmpleados>> result = null;
        EmEmpleados empleado = new EmEmpleados();

        Mockito.when(empleadosService.findEmpleadoByIdCia(Mockito.anyInt()))
                .thenReturn(empleado);
        try {
            result = empleadosController.getEmpleadosByIdsCia(Arrays.asList(0));
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }


/*
    public void testGetAllActivesEmployeesOnDateRange() {
        MockSecurityTest.mockSecurity();

        Date date1 =  new Date();
        Date date2 =  new Date();

        ResponseEntity<List<EmEmpleados>> result = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        EmEmpleados empleado = new EmEmpleados();

        Mockito.when(empleadosService.getAllActiveEmployeesOnDateRange(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(empleadosList);

        try {
            result = empleadosController.getAllActivesEmployeesOnDateRange(date1,date2);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);

    }

 */

    @Test
    public void testNewEmployee() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EmEmpleados> result = null;

        try {
            EmEmpleados empleado = new EmEmpleados();
            empleado.setIdCiaEmpleado(0);

            Mockito.when(empleadosService.newEmployee(Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(empleado);

            result = empleadosController.newEmployee(new EmEmpleados());
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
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

            result = empleadosController.updateEmployee(new EmEmpleados());
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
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

            result = empleadosController.updateIdCiaManagerEmployee(0, 1);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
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
            result = empleadosController.getEmpleadosByPuesto(0);
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    @Ignore
    public void testGetEmpleadosByPuestoTamSdm() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;
        List<EmEmpleados> empleados = null;
        EmEmpleados empleado = new EmEmpleados();
        empleados.add(empleado);

        Mockito.when(empleadosService.findEmpleadoByIdPuestoTamSdm())
                .thenReturn(empleados);

        try {
            result = empleadosController.getEmpleadosByPuestoTamSdm();
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());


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
            result = empleadosController.getEmpleadoWithRol(roleUser.intValue());
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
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
            result1 = empleadosController.getAllManagers(true);
            result2 = empleadosController.getAllManagers(false);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertTrue(!result1.getBody().isEmpty());
        Assert.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assert.assertTrue(!result2.getBody().isEmpty());
    }

    @Test
    public void testGetEmployeesManagerCanAssign() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<EmpleadoManagerSelectorDTO>> result = null;
        EmpleadoManagerSelectorDTO empleadoManagerSelectorDTO = new EmpleadoManagerSelectorDTO();
        empleadoManagerSelectorDTO.setIdCiaManager(0);
        List<EmpleadoManagerSelectorDTO> empleadoManagerSelectorDTOList =
                Arrays.asList(empleadoManagerSelectorDTO);

        try {
            Mockito.when(empleadosService.getAllActiveEmpleadosCanBeAssigned2ThisManager(Mockito.anyInt()))
                    .thenReturn(empleadoManagerSelectorDTOList);

            result = empleadosController.getEmployeesManagerCanAssign(0);
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());

    }

    @Test
    public void testGetCountEmpleadosAssigned2Manager() {

        MockSecurityTest.mockSecurity();

        ResponseEntity<List<Integer>> result = null;
        List<Integer> idCiaEmpleados = Arrays.asList(0);

        try {
            Mockito.when(empleadosService.getCountEmployeesAssigned2Managers(Mockito.anyList()))
                    .thenReturn(idCiaEmpleados);
            result = empleadosController.getCountEmpleadosAssigned2Manager(new ArrayList<>());
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetAllEmpleadosPorManager() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<List<EmEmpleados>>> result = null;
        List<Integer> idsManager = Arrays.asList(0);
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaManager(0);
        List<EmEmpleados> empleadosList = Arrays.asList(empleado);
        List<List<EmEmpleados>> empleadosList2 = Arrays.asList(empleadosList);

        try {
            Mockito.when(empleadosService.getAllEmpleadoPorManager(Mockito.anyList()))
                    .thenReturn(empleadosList2);
            result = empleadosController.getAllEmpleadosPorManager(idsManager);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetEmployeesByIdCiaManager() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaManager(0);
        List<EmEmpleados> empleadoList = Arrays.asList(empleado);

        Mockito.when(empleadosService.getEmployeeByIdCiaManager(Mockito.anyInt()))
                .thenReturn(empleadoList);

        try {
            result = empleadosController.getEmployeesByIdCiaManager(0);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());

    }

    @Test
    public void testGetEmployeesByManagerList() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaManager(0);
        List<EmEmpleados> empleadoList = Arrays.asList(empleado);
        List<Integer> idManagers = Arrays.asList(0, 1, 2);

        Mockito.when(empleadosService.getEmployeesByManagers(Mockito.anyList()))
                .thenReturn(empleadoList);

        try {
            result = empleadosController.getEmployeesByManagerList(idManagers);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetEmployeesByRTList() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> result = null;
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaManager(0);
        List<EmEmpleados> empleadoList = Arrays.asList(empleado);
        List<Integer> idManagers = Arrays.asList(0, 1, 2);

        Mockito.when(empleadosService.getEmployeesByRTList(Mockito.anyList()))
                .thenReturn(empleadoList);

        try {
            result = empleadosController.getEmployeesByRTList(idManagers);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    //De momento no lo voy a crear porque probablemente este método se elimine
    public void testGetManagerUser() {

    }

    public void testGetEmpleadosIdDeManagerExcelView() {
    }

    public void testGetRts() {
    }

    public void testGetRcs() {
    }

    public void testGetEmpleadosByIdCiaValidador() {
    }

    public void testGetEmpleadosByIdCiaRC() {
    }
}