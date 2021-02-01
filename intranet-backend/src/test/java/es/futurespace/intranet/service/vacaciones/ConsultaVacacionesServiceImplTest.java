package es.futurespace.intranet.service.vacaciones;


import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.EmEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.vacaciones.PeticionesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosServiceImpl;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;


import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, EmEmpleados.class, AuthoritiesConstants.class})
public class ConsultaVacacionesServiceImplTest {

    @Mock
    private EmpleadosRepository empleadosRepository;
    
    @Mock
    private PeticionesVacacionesRepository peticionesVacacionesRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private ConsultaVacacionesServiceImpl consultaVacacionesServiceImpl;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getPeticionesVacacionesThrowException() throws Exception {

        Exception exception = null;
        try{
            consultaVacacionesServiceImpl.getPeticionesVacaciones("", new ArrayList(),new ArrayList(),'a' );
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    @Test
    public void getListEmEmpleadosFromRepositoryVacaciones() throws ParseException, IntranetException {
        Date fechaInicio=Date.valueOf("2019-04-15");
        Date fechaFin=Date.valueOf("2019-04-17");
        Date fechaAlta=Date.valueOf("2019-03-22");

        EmPeticionesVacaciones emPeticionesVacaciones = new EmPeticionesVacaciones();
        EmEstadosVacaciones emEstadosVacaciones = new EmEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdPeticionesVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(0);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio( fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(0);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<EmPeticionesVacaciones> listaEmPeticionesVacaciones = new ArrayList<>();
        listaEmPeticionesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(0);
        java.sql.Date fInicio = fechaInicio;
        java.sql.Date fFin = fechaFin;
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(peticionesVacacionesRepository.findPeticionesPorFechasYEmpleados(idsCiaEmpleados, fInicio, fFin, idsEstados)).thenReturn(listaEmPeticionesVacaciones);

        List<EmPeticionesVacaciones> peticiones = new ArrayList<>();
        peticiones.addAll(consultaVacacionesServiceImpl.getPeticionesVacaciones("2019-04-15 2019-04-17",idsCiaEmpleados,null,'D'));
        Assert.assertEquals(peticiones, listaEmPeticionesVacaciones);


    }

}
