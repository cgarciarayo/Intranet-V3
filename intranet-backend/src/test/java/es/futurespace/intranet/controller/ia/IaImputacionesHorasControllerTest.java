package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.ia.IaImputacionesHorasService;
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
import org.springframework.web.servlet.ModelAndView;


import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class IaImputacionesHorasControllerTest{

    @InjectMocks
    IaImputacionesHorasController iaImputacionesHorasController;

    @Mock
    IaImputacionesHorasService imputacionesHorasService;

    @Test
    public void testGetAll() {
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
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testGetConsultaIAsEmpleadoExcel() {
        MockSecurityTest.mockSecurity();
        ModelAndView result = new ModelAndView();
        result.setStatus(HttpStatus.OK);
        java.sql.Date fecha1 = new java.sql.Date(System.currentTimeMillis());
        java.sql.Date fecha2 = new java.sql.Date(System.currentTimeMillis());
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);

        try{
            Mockito.when(imputacionesHorasService.getIAConsultaEmpleadoExcel(Mockito.anyInt(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(HttpServletResponse.class),Mockito.any())).thenReturn(result);
            result = iaImputacionesHorasController.getConsultaIAsEmpleadoExcel(0,fecha1,fecha2,new ArrayList<>(),new ArrayList<>(),response);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatus());
    }
}