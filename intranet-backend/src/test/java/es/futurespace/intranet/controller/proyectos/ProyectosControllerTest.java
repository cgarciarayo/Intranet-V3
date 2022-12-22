package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.proyectos.GestionProyectosService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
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
import org.springframework.web.servlet.ModelAndView;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProyectosControllerTest {
    @InjectMocks
    private ProyectosController proyectosController;

    @Mock
    private GestionProyectosService gestionProyectosService;

    @Mock
    private ProyectoService proyectoService;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void testGetProyectoDTO() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<ProyectosDTO> result = null;

        ProyectosDTO proyectosDTO = new ProyectosDTO();

        try {
            Mockito.when(proyectoService.getProyectoDTO(Mockito.any(), Mockito.any()))
                    .thenReturn(proyectosDTO);
            result = proyectosController.getProyectoDTO(0);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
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
            result = proyectosController.getProyectoInfoIA(0);
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }

    @Test
    public void testUpdateProyectoDTO() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<ProyectosDTO> result = null;
        ProyectosDTO proyectos = new ProyectosDTO();


        try {
            try {
                Mockito.when(proyectoService.updateProyectoDTO(Mockito.any(), Mockito.any()))
                        .thenReturn(proyectos);
            } catch (MessagingException e) {
                Assert.fail();
            }
            result = proyectosController.updateProyectoDTO(0, new ProyectosDTO());
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);

    }

    @Test
    public void testUpdateProyectosDTOs() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ProyectosDTO>> result = null;
        ProyectosDTO proyectos = new ProyectosDTO();
        List<ProyectosDTO> proyectosDTOList = Arrays.asList(proyectos);

        try {

            try {
                Mockito.when(proyectoService.updateProyectosDTO(Mockito.any()))
                        .thenReturn(proyectosDTOList);
            } catch (MessagingException e) {
                Assert.fail();
            } catch (InvocationTargetException e) {
                Assert.fail();
            } catch (IllegalAccessException e) {
                Assert.fail();
            }

            result = proyectosController.updateProyectosDTOs(proyectosDTOList);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void testCreateProyectoDTO() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<ProyectosDTO> result = null;
        ProyectosDTO proyectos = new ProyectosDTO();

        try {
            try {
                Mockito.when(proyectoService.createProyectoDTO(Mockito.any()))
                        .thenReturn(proyectos);
                result = proyectosController.createProyectoDTO(proyectos);
            } catch (IntranetException e) {
                Assert.fail();
            }
        } catch (MessagingException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);

    }

    @Test
    public void testCreateProyectosDTO() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ProyectosDTO>> result = null;
        ProyectosDTO proyectos = new ProyectosDTO();
        List<ProyectosDTO> proyectosDTOList = Arrays.asList(proyectos);

        try {
            try {
                Mockito.when(proyectoService.createProyectosDTO(Mockito.any()))
                        .thenReturn(proyectosDTOList);
                result = proyectosController.createProyectosDTO(proyectosDTOList);
            } catch (IntranetException e) {
                Assert.fail();
            }
        } catch (MessagingException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }

    @Test
    public void testGetProyectosPageableGestionProyectos() {
        MockSecurityTest.mockSecurity();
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
        Assert.assertTrue(result != null);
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

            result1 = proyectosController.getParentProjectsOfProjects(true);
            result2 = proyectosController.getParentProjectsOfProjects(false);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertTrue(result1 != null);
        Assert.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assert.assertTrue(result2 != null);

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
            result = proyectosController.getAllActiveProjects();
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }

    @Test
    public void testGetProjectsSelectorPageable() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Page<SelectorProyectosDTO>> result = null;

        SelectorProyectosDTO selectorProyectosDTO = new SelectorProyectosDTO();
        List<SelectorProyectosDTO> selectorProyectosDTOList = Arrays.asList(selectorProyectosDTO);

        Pageable pageable = PageRequest.of(0, 1);
        SolicitudListaProyectosDTO solicitudListaProyectosDTO = new SolicitudListaProyectosDTO();
        Page<SelectorProyectosDTO> selectorProyectosDTOPage = new PageImpl<>(selectorProyectosDTOList, pageable, selectorProyectosDTOList.size());
        solicitudListaProyectosDTO.setPageable(pageable);


        try {
            Mockito.when(gestionProyectosService.getSelectorProjectsPageable(Mockito.any(), Mockito.any(),
                            Mockito.any(), Mockito.any()))
                    .thenReturn(selectorProyectosDTOPage);
            result = proyectosController.getProjectsSelectorPageable(pageable, StringUtils.EMPTY, Boolean.TRUE, StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody().getContent() != null);
    }

    @Test
    public void testGetEmpleadosCanBeValidators() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> response = null;
        EmEmpleados empleado = new EmEmpleados();
        List<EmEmpleados> empleados = Arrays.asList(empleado);

        Mockito.when(proyectoService.getEmpleadosCanBeValidators())
                .thenReturn(empleados);
        try {
            response = proyectosController.getEmpleadosCanBeValidators();
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(response != null);
    }

    @Test
    public void testGetHijos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<PrProyectos>> response = null;
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(0);
        List<PrProyectos> prProyectosList = Arrays.asList(proyecto);

        Mockito.when(proyectoService.getHijos(Mockito.any()))
                .thenReturn(prProyectosList);
        try {
            response = proyectosController.getHijos(0);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(!response.getBody().isEmpty());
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
                    responseHttp, StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatus());
    }

    @Test
    public void testGetProjectsIdsByIdRT() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<Integer>> response = null;
        List<Integer> integerList = Arrays.asList(0, 1, 2, 3);

        try {
            Mockito.when(proyectoService.getProjectsIdsByIdRT(Mockito.any()))
                    .thenReturn(integerList);
            response = proyectosController.getProjectsIdsByIdRT(0);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(!response.getBody().isEmpty());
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
            response = proyectosController.getProjectsByIdsUE(integerList);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());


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
            response = proyectosController.getProjectsByIdRT(0);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(!response.getBody().isEmpty());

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
            response = proyectosController.getProjectsByIdRC(0);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(!response.getBody().isEmpty());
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
            response = proyectosController.getProjectsByIdValidador(0);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(!response.getBody().isEmpty());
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
            response = proyectosController.getProjectsByIdManager(0);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(!response.getBody().isEmpty());

    }

    @Test
    public void testGetAllEmployeesIdsByProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<Integer>> response = null;
        List<Integer> empleadosIds = new ArrayList<>();

        try {
            Mockito.when(proyectoService.getAllEmployeesIdsByProjectsIds(Mockito.any()))
                    .thenReturn(empleadosIds);
            response = proyectosController.getAllEmployeesIdsByProjects(empleadosIds);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());

    }

    @Test
    public void testGetAllEmployeessByProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> response = null;
        EmEmpleados empleado = new EmEmpleados();
        List<EmEmpleados> empleados = Arrays.asList(empleado);
        List<Integer> projectsIds = new ArrayList<>();

        try {
            Mockito.when(proyectoService.getAllEmployeesByProjectsIds(Mockito.any()))
                    .thenReturn(empleados);
            response = proyectosController.getAllEmployeessByProjects(projectsIds);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(!response.getBody().isEmpty());
    }

    @Test
    public void testGetRTsByIdProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> response = null;
        EmEmpleados empleado = new EmEmpleados();
        List<EmEmpleados> empleados = Arrays.asList(empleado);
        List<Integer> projectsIds = new ArrayList<>();

        try {
            Mockito.when(proyectoService.getRTsByIdProjects(Mockito.any()))
                    .thenReturn(empleados);
            response = proyectosController.getRTsByIdProjects(projectsIds);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(!response.getBody().isEmpty());
    }

    @Test
    public void testGetRCsByIdProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmEmpleados>> response = null;
        EmEmpleados empleado = new EmEmpleados();
        List<EmEmpleados> empleados = Arrays.asList(empleado);
        List<Integer> projectsIds = new ArrayList<>();

        try {
            Mockito.when(proyectoService.getRCsByIdProjects(Mockito.any()))
                    .thenReturn(empleados);
            response = proyectosController.getRCsByIdProjects(projectsIds);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertTrue(!response.getBody().isEmpty());
    }

    @Test
    public void testGetAllBySpecification() {
        Page<PrProyectos> response = null;

        List<PrProyectos> proyectosList = new ArrayList<>();
        PrProyectos proyecto = new PrProyectos();
        proyectosList.add(proyecto);
        Pageable page = PageRequest.of(0, 1);
        Page<PrProyectos> proyectosPage = new PageImpl<>(proyectosList, page, proyectosList.size());


        Mockito.when(proyectoService.findAllBySpecification(Mockito.any(), Mockito.any(Pageable.class)))
                .thenReturn(proyectosPage);

        response = proyectosController.getAllBySpecification(StringUtils.EMPTY, page);

        Assert.assertTrue(!response.getContent().isEmpty());

    }
}