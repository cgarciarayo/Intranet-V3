package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TiposActividadService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class TiposActividadControllerTest {

    @InjectMocks
    private TiposActividadController tiposActividadController;

    @Mock
    private TiposActividadService tiposActividadService;

    private CtTiposActividad mockCtTiposActividad() {
        CtTiposActividad ctTiposActividad = new CtTiposActividad();
        ctTiposActividad.setIdTipoActividad(0);
        ctTiposActividad.setNombre(StringUtils.EMPTY);
        ctTiposActividad.setIdCiaUsuarioAlta(0);
        return ctTiposActividad;
    }

    @Test
    public void testCreateTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposActividad> result = null;
        try {
            CtTiposActividad actividades = new CtTiposActividad();
            actividades.setIdTipoActividad(0);
            Mockito.when(tiposActividadService.createTipoActividad(Mockito.any()))
                    .thenReturn(actividades);

            result = tiposActividadController.createTipoActividad(new CtTiposActividad());
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(result.getBody());
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    public void testUpdateTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposActividad> result = null;

        try {
            Mockito.when(tiposActividadService.updateTipoActividad(Mockito.any()))
                    .thenReturn(mockCtTiposActividad());
            result = tiposActividadController.updateTipoActividad(mockCtTiposActividad());
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CtTiposActividad actividades = new CtTiposActividad();

        try {
            Mockito.when(tiposActividadService.bajaTipoActividad(Mockito.anyInt()))
                    .thenReturn(actividades);

            result = tiposActividadController.bajaTipoActividad(0);
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }

    @Test
    public void testGetAllTipoActividadFalse() throws IntranetException {
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        Mockito.when(tiposActividadService.getAllTipoActividad(Mockito.anyBoolean()))
                .thenReturn(ctTiposActividadList);
        result = tiposActividadController.getAllTipoActividad(false).getBody();

        assert result != null;
        Assertions.assertFalse(result.isEmpty());
    }

    @Test
    public void testGetTipoActividadProyecto0True() {
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        try {
            Mockito.when(tiposActividadService.getTipoActividadProyecto0(Mockito.anyBoolean()))
                    .thenReturn(ctTiposActividadList);
            result = tiposActividadController.getTipoActividadProyecto0(true).getBody();
        } catch (IntranetException e) {
            Assertions.fail();
        }

        assert result != null;
        Assertions.assertFalse(result.isEmpty());
    }

    @Test
    public void testgetTipoActividad() {
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        try {
            Mockito.when(tiposActividadService.getActividad(Mockito.anyBoolean()))
                    .thenReturn(ctTiposActividadList);
            result = tiposActividadController.getTipoActividad(true).getBody();
        } catch (IntranetException e){
            Assertions.fail();
        }

        assert result != null;
        Assertions.assertFalse(result.isEmpty());
    }

    @Test
    public void testGetActividadOtrosEstados() {
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        try {
            Mockito.when(tiposActividadService.getActividadOtrosEstados(Mockito.anyBoolean()))
                    .thenReturn(ctTiposActividadList);
            result = tiposActividadController.getTipoActividadEstados(true).getBody();
        } catch (IntranetException e){
            Assertions.fail();
        }

        assert result != null;
        Assertions.assertFalse(result.isEmpty());
    }

    @Test
    public void testGetTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposActividad> result = null;

        try {
            Integer idTipoActividad = Integer.valueOf(0);
            CtTiposActividad ctTiposActividad = new CtTiposActividad();

            Mockito.when(tiposActividadService.getTipoActividad(Mockito.any()))
                    .thenReturn(ctTiposActividad);

            result = tiposActividadController.getTipoActividad(idTipoActividad);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetAllActiveActivityTypesOnDateRange() {
        /*MockSecurityTest.mockSecurity();
        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());


        ResponseEntity<List<CtTiposActividad>> result = null;
        List<CtTiposActividad> actividades = new ArrayList<>();
        actividades.add(new CtTiposActividad());
        try {
            Mockito.when(tiposActividadService.getAllActiveActivityTypesOnDateRange(Mockito.any(), Mockito.any()))
                    .thenReturn(actividades);
            result = tiposActividadController.getAllActiveActivityTypesOnDateRange(fecha1, fecha2);
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());*/

    }

    @Test
    public void testAltaTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposActividad> result = null;

        try {
            CtTiposActividad tiposActividad = mockCtTiposActividad();

            Mockito.when(tiposActividadService.activarTipoActividad(Mockito.any()))
                    .thenReturn(tiposActividad);

            result = tiposActividadController.activarTipoActividad(tiposActividad);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}