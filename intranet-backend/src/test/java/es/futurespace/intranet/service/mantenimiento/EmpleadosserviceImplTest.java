package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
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

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

    @RunWith(PowerMockRunner.class)
    @PowerMockIgnore({"javax.management.*"})
    @PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
    public class EmpleadosserviceImplTest {

        private final static int ID = 0;
        private final static String NAME = "TEST";

        @Mock
        private EmpleadosRepository empleadosRepository;

        private ApplicationContextHolder applicationContextHolder;

        @InjectMocks
        private EmpleadosServiceImpl empleadosService;

        @Before
        public void init(){
            MockitoAnnotations.initMocks(this);
        }

        //Create
        @Test
        public void givenNonExistingManagerThrowException() throws Exception {
            //Given
            List<Integer> idCiaManager =new ArrayList<>();
            idCiaManager.add(1111);

            when(empleadosRepository.save(any())).thenReturn(null);
            when(empleadosRepository.getOne(any())).thenReturn(null);

            //When
            Exception exception = null;
            try{
                empleadosService.getAllEmpleadoPorManager(idCiaManager);
            } catch (IntranetException e){
                exception = e;
            }

            //Then
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }


    }
