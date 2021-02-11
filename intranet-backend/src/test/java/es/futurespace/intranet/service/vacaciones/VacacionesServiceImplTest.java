package es.futurespace.intranet.service.vacaciones;


import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.controller.vacaciones.VacacionesController;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.http.ResponseEntity;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;
import java.util.Map;


import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, EmEmpleados.class, AuthoritiesConstants.class})
public class VacacionesServiceImplTest {

    @Mock
    private EmpleadosRepository empleadosRepository;
    
    @Mock
    private SolicitudesVacacionesRepository solicitudesVacacionesRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private VacacionesServiceImpl vacacionesServiceImpl;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getPeticionesVacacionesThrowException() throws Exception {

        Exception exception = null;
        try{
            vacacionesServiceImpl.getPeticionesVacaciones("", new ArrayList(),new ArrayList(),'a' );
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

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(0);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio( fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(0);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(0);
        java.sql.Date fInicio = fechaInicio;
        java.sql.Date fFin = fechaFin;
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fInicio, fFin, idsEstados)).thenReturn(listaEmSolicitudesVacaciones);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        peticiones.addAll(vacacionesServiceImpl.getPeticionesVacaciones("2019-04-15 2019-04-17",idsCiaEmpleados,null,'D'));
        Assert.assertEquals(peticiones, listaEmSolicitudesVacaciones);


    }

    @Test
    public void testGetValidateByPL() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        ResponseEntity<List<VcSolicitudesVacaciones>> listResponseEntity = vc.getValidateByPL();

    }

    @Test
    public void testGetValidateByManager() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        ResponseEntity<List<VcSolicitudesVacaciones>> listResponseEntity = vc.getValidateByManager();

    }

    @Test
    public void testGetValidateByRRHH() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        ResponseEntity<Map<Integer, List<VcSolicitudesVacaciones>>> listResponseEntity = vc.getValidateByRRHH();

    }

    @Test
    public void testSetHollidaysValidated() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        Integer idSolicitudesVacaciones = 3254;
        Integer idProyecto = null;
        ResponseEntity<Boolean> listResponseEntity = vc.setHollidaysValidated(idSolicitudesVacaciones,idProyecto);

    }

    @Test
    public void testSetHollidaysRejected() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        Integer idSolicitudesVacaciones = 3254;
        String motivo = "prueba rechazo";
        ResponseEntity<Boolean> listResponseEntity = vc.setHollidaysRejected(idSolicitudesVacaciones, motivo);

    }
}