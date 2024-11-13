package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.FichaProyectoDTO;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.proyectos.GestionProyectosService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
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

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class ProyectosControllerTest {
    @InjectMocks
    private ProyectosController proyectosController;

    @Mock
    private GestionProyectosService gestionProyectosService;

    @Mock
    private ProyectoService proyectoService;

    @Test
    public void testGetProyectoDTO() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<ProyectosDTO> result = null;

        ProyectosDTO proyectosDTO = new ProyectosDTO();

        try {
            Mockito.when(proyectoService.getProyectoDTO(Mockito.any(), Mockito.any()))
                    .thenReturn(proyectosDTO);
            result = proyectosController.getProyectoDTO(0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }

    @Test
    public void testGetProyectoInfoIA() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<PrProyectos> result = null;
        PrProyectos proyectos = new PrProyectos();
        proyectos.setIdProyecto(0);

        try {
            Mockito.when(proyectoService.getProyectoInfoIA(Mockito.any(), Mockito.any()))
                    .thenReturn(proyectos);
            result = proyectosController.getProyectoInfoIA(0,0);
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }

    @Test
    public void testUpdateProyectoDTO() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<ProyectosDTO> result = null;
        ProyectosDTO proyectos = new ProyectosDTO();


        try {
            Mockito.when(proyectoService.updateProyectoDTO(Mockito.any(), Mockito.any()))
                    .thenReturn(proyectos);
            result = proyectosController.updateProyectoDTO(0, new ProyectosDTO(),0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);

    }

    @Test
    public void testUpdateProyectosDTOs() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ProyectosDTO>> result = null;
        ProyectosDTO proyectos = new ProyectosDTO();
        List<ProyectosDTO> proyectosDTOList = Arrays.asList(proyectos);

        try {
            Mockito.when(proyectoService.updateProyectosDTO(Mockito.any()))
                    .thenReturn(proyectosDTOList);

            result = proyectosController.updateProyectosDTOs(proyectosDTOList,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testCreateProyectoDTO() throws MessagingException, IntranetException {
        /*MockSecurityTest.mockSecurity();
        ResponseEntity<ProyectosDTO> result = null;
        ProyectosDTO proyectos = new ProyectosDTO();
        proyectos.setProyecto(new FichaProyectoDTO());
        proyectos.getProyecto().setIdProyecto(1);
        proyectos.getProyecto().setNombre("Hola");
        proyectos.getProyecto().setLugar("Test");
        proyectos.getProyecto().setIdTipoProyecto(1);
        proyectos.getProyecto().setIdCliente(1);
        proyectos.getProyecto().setIdUnidadEjecucion(1);
        proyectos.getProyecto().setIdCiaRC(0);
        proyectos.getProyecto().setIdCiaSegundoRT(0);
        proyectos.getProyecto().setIdEstadoProyecto(2);
        proyectos.getProyecto().setIdTipoGestorDocumental(0);
        Mockito.when(proyectoService.createProyectoDTO(Mockito.any(),Mockito.anyBoolean()))
                .thenReturn(proyectos);
        result = proyectosController.createProyectoDTO(proyectos,Boolean.TRUE, Boolean.FALSE);
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result);*/

    }
    @Test
    public void testProyectoPadreActividadDesarrollo() throws IntranetException {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<IaImputacionesProyectos>> result = null;
        List<IaImputacionesProyectos> iaImputacionesProyectos=new ArrayList<>();
        Mockito.when(proyectoService.pasarActividadDesarrolloProyectoHijo(Mockito.anyInt()))
                .thenReturn(iaImputacionesProyectos);
        result=proyectosController.getProyectoPadreActividadDesarrollo(0,0);
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }

    @Test
    public void testCreateProyectosDTO() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ProyectosDTO>> result = null;
        ProyectosDTO proyectos = new ProyectosDTO();
        List<ProyectosDTO> proyectosDTOList = Arrays.asList(proyectos);

        try {
            Mockito.when(proyectoService.createProyectosDTO(Mockito.any()))
                    .thenReturn(proyectosDTOList);
            result = proyectosController.createProyectosDTO(proyectosDTOList,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }

    @Test
    public void testGetProyectosPageableGestionProyectos() {
       /* MockSecurityTest.mockSecurity();
        ResponseEntity<Page<GestionProyectosDTO>> result = null;

        GestionProyectosDTO gestionProyectosDTO = new GestionProyectosDTO();
        List<GestionProyectosDTO> gestionProyectosDTOList = Arrays.asList(gestionProyectosDTO);

        Pageable pageable = PageRequest.of(0, 1);
        SolicitudListaProyectosDTO solicitudListaProyectosDTO = new SolicitudListaProyectosDTO();
        Page<GestionProyectosDTO> listaGestionProyectosDTO = new PageImpl<>(gestionProyectosDTOList, pageable, gestionProyectosDTOList.size());
        solicitudListaProyectosDTO.setPageable(pageable);


        try {
            Mockito.when(gestionProyectosService.getGestionProyectosDTO(Mockito.any(), Mockito.any()))
                    .thenReturn(listaGestionProyectosDTO);
            result = proyectosController.getProyectosPageableGestionProyectos(pageable, new SolicitudListaProyectosDTO(), StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result);*/
    }

    @Test
    public void testGetParentProjectsOfProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<PrProyectos>> result1 = null;
        ResponseEntity<List<PrProyectos>> result2 = null;
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(0);
        List<PrProyectos> proyectos = Arrays.asList(proyecto);


        try {
            Mockito.when(gestionProyectosService.getParentProjectsOfProjectsByCurrentUser(Mockito.anyBoolean()))
                    .thenReturn(proyectos);

            result1 = proyectosController.getParentProjectsOfProjects(true,0);
            result2 = proyectosController.getParentProjectsOfProjects(false,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assertions.assertNotNull(result1);

        Assertions.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assertions.assertNotNull(result2);
    }

    @Test
    public void testGetAllActiveProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<SelectorProyectosDTO>> result = null;
        SelectorProyectosDTO selectorProyectosDTO = new SelectorProyectosDTO();
        List<SelectorProyectosDTO> selectorProyectosDTOList = new ArrayList<>();
        selectorProyectosDTOList.add(selectorProyectosDTO);

        Mockito.when(gestionProyectosService.getAllActiveProjects()).thenReturn(selectorProyectosDTOList);
        try {
            result = proyectosController.getAllActiveProjects(0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }

    @Test
    public void testGetProjectsSelectorPageable() {
        ResponseEntity<Page<SelectorProyectosDTO>> result = null;

        SelectorProyectosDTO selectorProyectosDTO = new SelectorProyectosDTO();
        List<SelectorProyectosDTO> selectorProyectosDTOList = Arrays.asList(selectorProyectosDTO);

        Pageable pageable = PageRequest.of(0, 1);
        SolicitudListaProyectosDTO solicitudListaProyectosDTO = new SolicitudListaProyectosDTO();
        Page<SelectorProyectosDTO> selectorProyectosDTOPage = new PageImpl<>(selectorProyectosDTOList, pageable, selectorProyectosDTOList.size());
        solicitudListaProyectosDTO.setPageable(pageable);


        try {
            Mockito.when(gestionProyectosService.getSelectorProjectsPageable(Mockito.any(), Mockito.any(),
                            Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(selectorProyectosDTOPage);
            result = proyectosController.getProjectsSelectorPageable(pageable, StringUtils.EMPTY, Boolean.TRUE, StringUtils.EMPTY, 0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody().getContent());
    }

    @Test
    public void testGetEmpleadosCanBeValidators() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> response = null;
        EmEmpleados empleado = new EmEmpleados();
        List<EmEmpleados> empleados = Arrays.asList(empleado);

        try {
            Mockito.when(proyectoService.getEmpleadosCanBeValidators())
                    .thenReturn(empleados);
            response = proyectosController.getEmpleadosCanBeValidators(0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertNotNull(response);
    }

    @Test
    public void testGetHijos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<PrProyectos>> response = null;
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(0);
        List<PrProyectos> prProyectosList = Arrays.asList(proyecto);

        try {
            Mockito.when(proyectoService.getHijos(Mockito.any()))
                    .thenReturn(prProyectosList);
            response = proyectosController.getHijos(0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertTrue(!response.getBody().isEmpty());
    }

    @Test
    public void testGetConsultaExcel() {
        MockSecurityTest.mockSecurity();
        ModelAndView response = new ModelAndView();
        ModelAndView excel = new ModelAndView();
        HttpServletResponse responseHttp = Mockito.mock(HttpServletResponse.class);

        try {
            Mockito.when(gestionProyectosService.getProyectosExcelView(Mockito.any(),
                    Mockito.any(), Mockito.any()))
                    .thenReturn(excel);
            response = proyectosController.getConsultaExcel(new SolicitudListaProyectosDTO(),
                    responseHttp, StringUtils.EMPTY,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, response.getStatus());
    }

    @Test
    public void testGetProjectsIdsByIdRT() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<Integer>> response = null;
        List<Integer> integerList = Arrays.asList(0, 1, 2, 3);

        try {
            Mockito.when(proyectoService.getProjectsIdsByIdRT(Mockito.any()))
                    .thenReturn(integerList);
            response = proyectosController.getProjectsIdsByIdRT(0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertTrue(!response.getBody().isEmpty());
    }

    @Test
    public void testGetProjectsByIdsUE() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<SelectorProyectosDTO>> response = null;

        SelectorProyectosDTO selectorProyectosDTO = new SelectorProyectosDTO();
        selectorProyectosDTO.setIdProyecto(0);

        List<Integer> integerList = Arrays.asList(0, 1, 2, 3);

        try {
            Mockito.when(proyectoService.getAllProjectsByIdsUE(Mockito.any()))
                    .thenReturn(new ArrayList<>());
            response = proyectosController.getProjectsByIdsUE(integerList,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());


    }

    @Test
    public void testGetProjectsByIdRT() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<SelectorProyectosDTO>> response = null;

        SelectorProyectosDTO selectorProyectosDTO = new SelectorProyectosDTO();
        selectorProyectosDTO.setIdProyecto(0);
        List<SelectorProyectosDTO> selectorProyectosDTOList = Arrays.asList(selectorProyectosDTO);

        try {
            Mockito.when(proyectoService.getAllProjectsByIdRT(Mockito.any()))
                    .thenReturn(selectorProyectosDTOList);
            response = proyectosController.getProjectsByIdRT(0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertTrue(!response.getBody().isEmpty());

    }

    @Test
    public void testGetProjectsByIdRC() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<SelectorProyectosDTO>> response = null;
        SelectorProyectosDTO selectorProyectosDTO = new SelectorProyectosDTO();
        List<SelectorProyectosDTO> selectorProyectosDTOList = Arrays.asList(selectorProyectosDTO);

        try {
            Mockito.when(proyectoService.getAllProjectsByIdRC(Mockito.any()))
                    .thenReturn(selectorProyectosDTOList);
            response = proyectosController.getProjectsByIdRC(0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertTrue(!response.getBody().isEmpty());
    }

    @Test
    public void testGetProjectsByIdValidador() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<SelectorProyectosDTO>> response = null;
        SelectorProyectosDTO selectorProyectosDTO = new SelectorProyectosDTO();
        List<SelectorProyectosDTO> selectorProyectosDTOList = Arrays.asList(selectorProyectosDTO);

        try {
            Mockito.when(proyectoService.getAllProjectsByIdValidador(Mockito.any()))
                    .thenReturn(selectorProyectosDTOList);
            response = proyectosController.getProjectsByIdValidador(0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertTrue(!response.getBody().isEmpty());
    }

    @Test
    public void testGetProjectsByIdManager() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<SelectorProyectosDTO>> response = null;
        SelectorProyectosDTO selectorProyectosDTO = new SelectorProyectosDTO();
        List<SelectorProyectosDTO> selectorProyectosDTOList = Arrays.asList(selectorProyectosDTO);

        try {
            Mockito.when(proyectoService.getAllProjectsByIdManager(Mockito.any()))
                    .thenReturn(selectorProyectosDTOList);
            response = proyectosController.getProjectsByIdManager(0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertTrue(!response.getBody().isEmpty());

    }

    @Test
    public void testGetAllEmployeesIdsByProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<Integer>> response = null;
        List<Integer> empleadosIds = new ArrayList<>();

        try {
            Mockito.when(proyectoService.getAllEmployeesIdsByProjectsIds(Mockito.any()))
                    .thenReturn(empleadosIds);
            response = proyectosController.getAllEmployeesIdsByProjects(empleadosIds,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());

    }
}
