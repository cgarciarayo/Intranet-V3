package es.futurespace.intranet.service.mantenimiento.empleado;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.EmpleadosService;
import es.futurespace.intranet.service.mantenimiento.EmpleadosServiceImpl;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class EmpleadoPorManagerServImplTest {

        @Mock
        private EmpleadosRepository empleadoRepository;

        private ApplicationContextHolder applicationContextHolder;

        @InjectMocks
        private EmpleadosServiceImpl empleadoService;

        @Before
        public void init(){MockitoAnnotations.initMocks(this);}

        @Test
        public void givenNullIdCiaManagerThrowException() throws IntranetException {
            List<Integer> manager=new ArrayList<>();

            when(empleadoRepository.getOne(any())).thenReturn(null);
            //When
            Exception exception = null;
            try{
                    manager.add(-3);
                    empleadoService.getAllEmpleadoPorManager(manager);
            } catch (IntranetException e){
                exception = e;
            }

            //Then
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

}
