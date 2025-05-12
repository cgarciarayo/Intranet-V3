package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.controller.vacaciones.VacacionesControllerBeca;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.vacaciones.PeriodosVacacionesService;
import es.futurespace.intranet.service.vacaciones.VacacionesService;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@ExtendWith(MockitoExtension.class)
public class VacacionesControllerBecaTest {

    @InjectMocks
    VacacionesControllerBeca controller;

    @Mock
    VacacionesService vacacionesService;

    @Mock
    CalendarioService calendarioService;

    @Mock
    EmpleadosService empleadosService;

    @Mock
    PeriodosVacacionesService periodosService;

    @Test
    public void testGetAllPeriodos() {
        MockSecurityTest.mockSecurity();
        List<VcPeriodosVacaciones> periodos = new ArrayList<>();
        periodos.add(new VcPeriodosVacaciones());

        Mockito.when(periodosService.getAllPeriodos()).thenReturn(periodos);

        try {
            ResponseEntity<List<VcPeriodosVacaciones>> response = controller.getAllPeriodos(0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
            Assertions.assertFalse(response.getBody().isEmpty());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }

    @Test
    public void testGetPeriodoById() {
        MockSecurityTest.mockSecurity();
        VcPeriodosVacaciones periodo = new VcPeriodosVacaciones();
        Mockito.when(periodosService.getPeriodoById(Mockito.anyInt()))
                .thenReturn(Optional.of(periodo));

        try {
            ResponseEntity<VcPeriodosVacaciones> response = controller.getPeriodoById(1, 0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
            Assertions.assertNotNull(response.getBody());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }

    @Test
    public void testGetPeriodosByEmpleado() {
        MockSecurityTest.mockSecurity();
        List<VcPeriodosVacaciones> list = new ArrayList<>();
        list.add(new VcPeriodosVacaciones());

        Mockito.when(periodosService.getByIdCiaEmpleado(Mockito.anyInt()))
                .thenReturn(list);

        try {
            ResponseEntity<List<VcPeriodosVacaciones>> response = controller.getPeriodosByEmpleado(1, 0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
            Assertions.assertFalse(response.getBody().isEmpty());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }

    @Test
    public void testCreatePeriodo() {
        MockSecurityTest.mockSecurity();
        VcPeriodosVacaciones newPeriodo = new VcPeriodosVacaciones();
        newPeriodo.setIdCiaUsuarioAlta(123);

        Mockito.when(periodosService.save(Mockito.any()))
                .thenReturn(newPeriodo);

        try {
            ResponseEntity<VcPeriodosVacaciones> response = controller.createPeriodo(newPeriodo, 0);
            Assertions.assertEquals(HttpStatus.CREATED, response.getStatusCode());
            Assertions.assertNotNull(response.getBody());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }

    @Test
    public void testUpdatePeriodo() {
        MockSecurityTest.mockSecurity();
        VcPeriodosVacaciones existing = new VcPeriodosVacaciones();
        existing.setFechaInicio(new java.sql.Date(System.currentTimeMillis()));
        existing.setFechaFin(new java.sql.Date(System.currentTimeMillis()));

        Mockito.when(periodosService.updatePeriodo(Mockito.anyInt(), Mockito.any()))
                .thenReturn(Optional.of(existing));

        try {
            ResponseEntity<?> response = controller.updatePeriodo(1, existing, 0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }

    @Test
    public void testGetPeriodosBySolicitud() {
        MockSecurityTest.mockSecurity();
        List<VcPeriodosVacaciones> list = new ArrayList<>();
        list.add(new VcPeriodosVacaciones());

        Mockito.when(periodosService.getByIdSolicitud(Mockito.anyInt()))
                .thenReturn(list);

        try {
            ResponseEntity<List<VcPeriodosVacaciones>> response = controller.getPeriodosBySolicitud(5, 0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
            Assertions.assertFalse(response.getBody().isEmpty());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }

    @Test
    public void testGetPeriodosByDateRange() {
        MockSecurityTest.mockSecurity();
        List<VcPeriodosVacaciones> list = new ArrayList<>();
        list.add(new VcPeriodosVacaciones());

        java.sql.Date from = java.sql.Date.valueOf("2023-01-01");
        java.sql.Date to = java.sql.Date.valueOf("2023-12-31");

        Mockito.when(periodosService.findByFechaBetween(Mockito.any(), Mockito.any()))
                .thenReturn(list);

        try {
            ResponseEntity<List<VcPeriodosVacaciones>> response = controller.getPeriodosByDateRange(from, to, 0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
            Assertions.assertFalse(response.getBody().isEmpty());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }

    @Test
    public void testGetPeriodosModificados() {
        MockSecurityTest.mockSecurity();
        List<VcPeriodosVacaciones> list = new ArrayList<>();
        list.add(new VcPeriodosVacaciones());

        java.util.Date since = new java.util.Date();

        Mockito.when(periodosService.findByFechaModiAfter(Mockito.any()))
                .thenReturn(list);

        try {
            ResponseEntity<List<VcPeriodosVacaciones>> response = controller.getPeriodosModificados(since, 0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
            Assertions.assertFalse(response.getBody().isEmpty());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }
}

