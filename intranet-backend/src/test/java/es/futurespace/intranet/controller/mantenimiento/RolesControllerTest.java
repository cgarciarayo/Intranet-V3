package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.service.mantenimiento.PuestosService;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import junit.framework.TestCase;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class RolesControllerTest{
    @InjectMocks
    private RolesController rolesController;

    @Mock
    private RolesService rolesService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this); }

    @Test
    public void testGetAllRolesEmpleados() {
    }

    public void testGetRolesFrom() {
    }

    public void testGetAllRolesEmpleadosExcept() {
    }

    public void testAssignRoleToEmpleados() {
    }

    public void testAssignRolesToEmpleado() {
    }

    public void testDeleteRolesFromAnEmpleado() {
    }

    public void testGetFilterOptions() {
    }
}