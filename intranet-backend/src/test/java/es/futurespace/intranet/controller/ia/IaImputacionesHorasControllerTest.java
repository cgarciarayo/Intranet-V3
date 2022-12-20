package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.ia.IaImputacionesHorasService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.configuration.IMockitoConfiguration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class IaImputacionesHorasControllerTest{

    @InjectMocks
    IaImputacionesHorasController iaImputacionesHorasController;

    @Mock
    IaImputacionesHorasService imputacionesHorasService;

    @Before
    public void init(){ MockitoAnnotations.initMocks(this); }

    @Test
    public void testGetAll() {
        MockSecurityTest.mockSecurity();
        List<ImputacionesEmpleadoDTO> imputacionesEmpleadoDTOS = new ArrayList<>();
        imputacionesEmpleadoDTOS.add(new ImputacionesEmpleadoDTO());

        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        List<Integer> idProyecto = new ArrayList<>();
        List<Integer> idunidad = new ArrayList<>();
        ResponseEntity<List<ImputacionesEmpleadoDTO>> result = null;

        try {
            Mockito.when(imputacionesHorasService.searchIasEmployee(Mockito.anyInt(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(imputacionesEmpleadoDTOS);
            result=iaImputacionesHorasController.getAll(0,fecha1,fecha2,idProyecto,idunidad);
        } catch (Exception e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetConsultaIAsEmpleadoExcel() {
        MockSecurityTest.mockSecurity();
        ModelAndView modelAndView = new ModelAndView();
        ModelAndView result = new ModelAndView();

        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        List<Integer> idProyecto =  Arrays.asList(0, 1, 2, 3);
        List<Integer> idunidad = Arrays.asList(0, 1, 2, 3);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);


        try{
            Mockito.when(imputacionesHorasService.getIAConsultaEmpleadoExcel(Mockito.anyInt(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(HttpServletResponse.class),Mockito.any())).thenReturn(modelAndView);
            result = iaImputacionesHorasController.getConsultaIAsEmpleadoExcel(Integer.valueOf(0),fecha1,fecha2,idProyecto,idunidad,response);
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatus());
    }
}