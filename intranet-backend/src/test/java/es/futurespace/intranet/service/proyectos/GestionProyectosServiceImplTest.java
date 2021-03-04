package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.cache.onstartup.TipoDesarrolloOnStartupCache;
import es.futurespace.intranet.cache.onstartup.TransicionEstadosProyectoOnStartupCache;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.Ofertas;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.Mail;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class, TransicionEstadosProyectoOnStartupCache.class})
public class GestionProyectosServiceImplTest {

    @Mock
    private ProyectoRepository proyectoRepository;
    @Mock
    private UnidadEjecucionRepository unidadEjecucionRepository;

    @InjectMocks
    private GestionProyectosServiceImpl gestionProyectosService;

    @Mock
    private ClienteRepository clienteRepository;

    @Before
    public void init() {

        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(TransicionEstadosProyectoOnStartupCache.class);
    }

    //Valid EU
    @Test
    public void givenNotValidExecutionUnitThrowsIntraneetException() {
        //Given
       List<Integer> unidadesEjecucion=new ArrayList<>();
       unidadesEjecucion.add(2345);
       unidadesEjecucion.add(2345);
        Pageable pageable = null;
        boolean active=false;
        String filtro="";
        Integer rol=3;
        List<Integer> idsCliente=new ArrayList<>();
        List<Integer> unidadesValidas=null;


        //When
        when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesValidas);
        Exception exception = null;
        try {
            gestionProyectosService.getProyectosPageableGestionProyectos(pageable, active,filtro,3,unidadesEjecucion,idsCliente);
        } catch (Exception e) {
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenIdUnidadEjecucionThenOk() throws IntranetException {
        //Given
        List<Integer> idsUnidadEjecucionGiven = new ArrayList<>();
        //When
        List<Integer> idsUnidadEjecucionFound = unidadEjecucionRepository.getUnidadesEjecucionValidas(idsUnidadEjecucionGiven);

        //Then
        Assert.assertEquals(idsUnidadEjecucionGiven, idsUnidadEjecucionFound);
    }


    //Valid idsCliente
    @Test
    public void givenNotValidIdsClienteThrowsIntraneetException() {
        //Given
        List<Integer> idsCliente=new ArrayList<>();
        idsCliente.add(2345);
        Pageable pageable = null;
        boolean active=false;
        String filtro="";
        Integer rol=3;
        List<Integer> clientesValidos=null;


        //When
        when(clienteRepository.getNumberValidClients(any())).thenReturn(clientesValidos);
        Exception exception = null;
        try {
            gestionProyectosService.getProyectosPageableGestionProyectos(pageable, active,filtro,3,null,idsCliente);
        } catch (Exception e) {
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

}
