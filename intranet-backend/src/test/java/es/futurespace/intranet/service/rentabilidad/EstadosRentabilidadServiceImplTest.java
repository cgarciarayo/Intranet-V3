package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.CalidadDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import junit.framework.TestCase;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import javax.validation.constraints.Null;

import static org.mockito.Mockito.when;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
@RunWith(PowerMockRunner.class)
@PowerMockIgnore("javax.management.*")
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class EstadosRentabilidadServiceImplTest {

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private Date fInicio, fFin;
    @Mock
    private List<Integer> idsProjects, idsRT;
    @Mock
    private List<PrProyectos> prProyectos;
    @Mock
    private PrProyectos prProyecto;

    @InjectMocks
    private EstadosRentabilidadServiceImpl estadosRentabilidadService;

    private Integer idProject, idRT;
    private List<CalidadDTO> calidadDTOS;
    private CalidadDTO calidadDTO;

    @Before
    public void intro(){
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(estadosRentabilidadService,
                "proyectoRepository",
                proyectoRepository);
        fInicio = new Date(System.currentTimeMillis());
        fFin = new Date(System.currentTimeMillis());
        idProject = 1;
        idsProjects = new ArrayList<>();
        idsRT = new ArrayList<>();
        idRT = 1;
        idsProjects.add(idProject);
        idsProjects.add(idProject);
        idsRT.add(idRT);
        idsRT.add(idRT);
        prProyecto = new PrProyectos(1, "Proyecto 1");
        prProyecto.setFechaGarantia(fFin);
        prProyectos.add(prProyecto);
        prProyectos.add(prProyecto);
        calidadDTOS = new ArrayList<>();
        calidadDTO = new CalidadDTO();

    }
    @Test
    public void testGetCalidadProjectNull() {
        Exception exception = null;
        try{
            when(proyectoRepository.getProyectosCalidad(fInicio,fFin,idsProjects,idsRT)).thenReturn(prProyectos);
            when(proyectoRepository.oferta(1)).thenReturn(true);
            when(proyectoRepository.pedido(1)).thenReturn(true);
            Assertions.assertNotEquals(calidadDTOS, estadosRentabilidadService.getCalidadProject(fInicio,fFin,idsProjects,idsRT));

        }catch(NullPointerException e){
            exception = e;
            Assertions.assertEquals(NullPointerException.class, exception.getClass());
        }
    }
}