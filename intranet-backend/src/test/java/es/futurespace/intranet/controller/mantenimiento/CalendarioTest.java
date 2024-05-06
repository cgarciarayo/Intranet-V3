package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.calendario.TiposJornadaDatosVacacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class CalendarioTest {

    @InjectMocks
    CalendarioController calendarioController;

    @Mock
    CalendarioService calendarioService;

    @Test
    public void getCalendarByOfficeAndYearTest(){
        MockSecurityTest.mockSecurity();
        List<CaCalendarios> calendariosList = new ArrayList<>();
        calendariosList.add(new CaCalendarios());
        ResponseEntity<List<CaCalendarios>> result = null;
        try{
            Mockito.when(calendarioService.getCalendarByIdOfficeAndYear(Mockito.any(),Mockito.any())).thenReturn(calendariosList);
            result=calendarioController.getCalendarByOfficeAndYear(0,0);
         } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void getWorkdayTypesByIdOfficeAndYearTest(){
        MockSecurityTest.mockSecurity();
        List<CaTiposJornadas> caTiposJornadas= new ArrayList<>();
        caTiposJornadas.add(new CaTiposJornadas());
        ResponseEntity<List<CaTiposJornadas>> result = null;

        try{
            Mockito.when(calendarioService.getWorkdayTypesByIdOfficeAndYear(Mockito.any(),Mockito.any())).thenReturn(caTiposJornadas);
            result=calendarioController.getWorkdayTypesByIdOfficeAndYear(0,0);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void getVacationsDataByIdOfficeAndYearTest(){
        MockSecurityTest.mockSecurity();
        CaCalendariosVacaciones caCalendariosVacaciones=new CaCalendariosVacaciones();
        ResponseEntity<CaCalendariosVacaciones> result = null;

        try{
            Mockito.when(calendarioService.getVacationDataByIdOfficeAndYear(Mockito.any(),Mockito.any())).thenReturn(caCalendariosVacaciones);
            result = calendarioController.getVacationsDataByIdOfficeAndYear(0,0);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void updateWorkdayTypesTest(){
        MockSecurityTest.mockSecurity();
        List<CaTiposJornadas> caTiposJornadas = new ArrayList<>();
        caTiposJornadas.add(new CaTiposJornadas());
        ResponseEntity<List<CaTiposJornadas>> result = null;

        try{
            Mockito.when(calendarioService.saveOrUpdateWorkdayTypes(Mockito.any())).thenReturn(caTiposJornadas);
            result=calendarioController.updateWorkdayTypes(caTiposJornadas);
        } catch (IntranetException e){
            Assertions.fail();
        } catch (Exception e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());

    }

    @Test
    public void updateVacationDataTest(){
        MockSecurityTest.mockSecurity();
        CaCalendariosVacaciones caCalendariosVacaciones = new CaCalendariosVacaciones();
        caCalendariosVacaciones.setIdCalendarioVacaciones(0);
        ResponseEntity<CaCalendariosVacaciones> result = null;
        try{
            Mockito.when(calendarioService.saveOrUpdateVacationData(Mockito.any())).thenReturn(caCalendariosVacaciones);
            result = calendarioController.updateVacationData(caCalendariosVacaciones);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void updateWorkdayTypesAndVacationDataTest(){
        MockSecurityTest.mockSecurity();
        TiposJornadaDatosVacacionesDTO tiposJornadaDatosVacacionesDTO = new TiposJornadaDatosVacacionesDTO();
        ResponseEntity<TiposJornadaDatosVacacionesDTO> result = null;

        List<CaTiposJornadas> tiposJornadasActualizadasList = new ArrayList<>();
        tiposJornadasActualizadasList.add(new CaTiposJornadas());

        CaCalendariosVacaciones datosVacaciones = new CaCalendariosVacaciones();

        try{
            Mockito.when(calendarioService.saveOrUpdateWorkdayTypes(Mockito.any())).thenReturn(tiposJornadasActualizadasList);
            Mockito.when(calendarioService.saveOrUpdateVacationData(Mockito.any())).thenReturn(datosVacaciones);
            result = calendarioController.updateWorkdayTypesAndVacationData(tiposJornadaDatosVacacionesDTO);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void updateCalendarTest(){
        MockSecurityTest.mockSecurity();
        List<CaCalendarios> calendariosList= new ArrayList<>();
        calendariosList.add(new CaCalendarios());
        ResponseEntity<List<CaCalendarios>> result = null;

        try {
            Mockito.when(calendarioService.saveOrUpdateCalendar(Mockito.any())).thenReturn(calendariosList);
            result = calendarioController.updateCalendar(calendariosList);
        } catch (IntranetException e){
            Assertions.fail();
        } catch (Exception e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

//    @Test
//    public void deleteCalendarTest(){
//        MockSecurityTest.mockSecurity();
//        List<CaCalendarios> calendariosList = new ArrayList<>();
//        calendariosList.add(new CaCalendarios());
//        ResponseEntity<List<CaCalendarios>> result = null;
//
//        try{
//            Mockito.when(calendarioService.deleteCalendar(Mockito.any())).thenReturn(calendariosList);
//            result = calendarioController.deleteCalendar(calendariosList);
//        } catch (IntranetException e){
//            Assert.fail();
//        } catch (Exception e){
//            Assert.fail();
//        }
//        Assert.assertEquals(HttpStatus.OK,result.getStatusCode());
//        Assert.assertNotNull(result.getBody());
//    }

    @Test
    public void getCalendarsByEmployeeAndDatesTest(){
        MockSecurityTest.mockSecurity();

        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        List<CaCalendarios> calendariosList = new ArrayList<>();
        calendariosList.add(new CaCalendarios());


        ResponseEntity<List<CaCalendarios>> result = null;

        try{
            Mockito.when(calendarioService.getCalendarsByEmployeeAndDates(Mockito.anyInt(),Mockito.any(),Mockito.any())).
                    thenReturn(calendariosList);
            result=calendarioController.getCalendarsByEmployeeAndDates(0, fecha1,fecha2);
        } catch (IntranetException e){
            Assertions.fail();
        } catch (Exception e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK,result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void findWorkingDaysBetweenDatesTest(){
        MockSecurityTest.mockSecurity();

        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        ResponseEntity<Integer> result = null;

        try{
            Mockito.when(calendarioService.findWorkingDaysBetweenDates(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(0);
            result =calendarioController.findWorkingDaysBetweenDates(fecha1,fecha2,0);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK,result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}