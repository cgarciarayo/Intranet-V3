package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class IaImputacionesHorasServiceImplTest {
    @Mock
    private IaImputacionesHorasRepository imputacionesHorasRepository;

    @InjectMocks
    private IaImputacionesHorasServiceImpl iaImputacionesHorasService;
    private List<IaImputacionesHoras> iaImputacionesHorasList;
    private List<ImputacionesEmpleadoDTO> imputacionesEmpleadoDTOList;
    private ImputacionesEmpleadoDTO imputacionesEmpleadoDTO;
    private Date fecha;



    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
         fecha = new Date(System.currentTimeMillis());
        iaImputacionesHorasList = new ArrayList<>();
        imputacionesEmpleadoDTOList = new ArrayList<>();
        imputacionesEmpleadoDTO = new ImputacionesEmpleadoDTO();
        imputacionesEmpleadoDTO.setCodigo(13);
        imputacionesEmpleadoDTO.setNombre("Rigoberto study");
        imputacionesEmpleadoDTO.setUnidad("10");
        imputacionesEmpleadoDTO.setActividad("contabilida");
        imputacionesEmpleadoDTO.setFecha(fecha);
        imputacionesEmpleadoDTO.setHorasImputadas(1.5F);
       imputacionesEmpleadoDTO.setEstado("bien");


       imputacionesEmpleadoDTOList.add(imputacionesEmpleadoDTO);
    }

    @Test
    void testgetAllIas() {
        when(imputacionesHorasRepository.findAll()).thenReturn(iaImputacionesHorasList);
        assertEquals(iaImputacionesHorasList,iaImputacionesHorasService.getAllIas());


    }

    @Test
    void testSearchIasEmployee() {
        when(imputacionesHorasRepository.getIAsEmployeeIAs(1,fecha,fecha,).thenReturn(imputacionesEmpleadoDTOList));
        assertEquals(imputacionesEmpleadoDTOList,iaImputacionesHorasService.getAllIas());


    }

    @Test
    void getIAConsultaEmpleadoExcel() {
    }

    @Test
    void getEmpleadosSinImputacion() {
    }
}