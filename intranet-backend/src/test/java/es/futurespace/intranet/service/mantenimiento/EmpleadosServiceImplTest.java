package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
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

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

    @RunWith(PowerMockRunner.class)
    @PowerMockIgnore({"javax.management.*"})
    @PrepareForTest({SecurityUtils.class, EmEmpleados.class, AuthoritiesConstants.class})
    public class EmpleadosServiceImplTest {

        private final static int ID = 0;
        private final static String NAME = "TEST";

        private static final Integer ID_CIA_EMPLEADO = 1;
        private static final String TARJETA = "t4rj3t4" ;
        private static final BigDecimal HORAS_SEMANALES = new BigDecimal(40);
        private static final Date FECHA_ALTA_CIA = new Date(System.currentTimeMillis());
        private static final Date FECHA_BAJA_CIA = null;
        private static final String NOMBRE = "nombre";
        private static final String PRIMER_APELLIDO = "primerApellido";
        private static final String EMAIL = "email@mail.com";
        private static final Integer ID_PUESTO = 7;
        private static final Integer ID_OFICINA = 1;
        private static final Integer ID_CIA_MANAGER = 0;
        private static final String USER_LOGGED_IN = "userLoggedIn";
        private static final Integer USER_ID_CIA = 0;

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

        @Test
        public void givenNonExistingManagerWhenExportToExcelThrowException() {
            //Given
            List<Integer> idCiaManager =new ArrayList<>();
            idCiaManager.add(1111);

            when(empleadosRepository.save(any())).thenReturn(null);
            when(empleadosRepository.getOne(any())).thenReturn(null);

            //When
            Exception exception = null;
            try{
                empleadosService.getEmpleadosIdDeManagerExcelView(idCiaManager, null);
            } catch (IntranetException e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNonExistingManagerWhenGetCountEmpleadosThrowException() {
            //Given
            List<Integer> idCiaManager =new ArrayList<>();
            idCiaManager.add(1111);

            when(empleadosRepository.save(any())).thenReturn(null);
            when(empleadosRepository.getOne(any())).thenReturn(null);

            //When
            Exception exception = null;
            try{
                empleadosService.getCountEmployeesAssigned2Managers(idCiaManager);
            } catch (IntranetException e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNonExistingManagerGetEmpleadosCanBeAssigned2ManagerThrowException() {
            //Given
            Integer idCiaManager = 1111;

            when(empleadosRepository.save(any())).thenReturn(null);
            when(empleadosRepository.getOne(any())).thenReturn(null);

            //When
            Exception exception = null;
            try{
                empleadosService.getAllActiveEmpleadosCanBeAssigned2ThisManager(idCiaManager);
            } catch (IntranetException e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNullHoursPerWeekWhenCreateOrUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();

            empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(null);
            empleado.setNombre(NOMBRE);
            empleado.setPrimerApellido(PRIMER_APELLIDO);
            empleado.setFechaAltaCia(FECHA_ALTA_CIA);
            empleado.setEmail(EMAIL);
            empleado.setIdPuesto(ID_PUESTO);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(ID_CIA_MANAGER);

            //When
            Exception exception = null;
            try{
                empleadosService.newEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNullNameWhenCreateOrUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();

            empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(HORAS_SEMANALES);
            empleado.setNombre(null);
            empleado.setPrimerApellido(PRIMER_APELLIDO);
            empleado.setFechaAltaCia(FECHA_ALTA_CIA);
            empleado.setEmail(EMAIL);
            empleado.setIdPuesto(ID_PUESTO);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(ID_CIA_MANAGER);

            //When
            Exception exception = null;
            try{
                empleadosService.newEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNullSurnameWhenCreateOrUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();

            empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(HORAS_SEMANALES);
            empleado.setNombre(NOMBRE);
            empleado.setPrimerApellido(null);
            empleado.setFechaAltaCia(FECHA_ALTA_CIA);
            empleado.setEmail(EMAIL);
            empleado.setIdPuesto(ID_PUESTO);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(ID_CIA_MANAGER);

            //When
            Exception exception = null;
            try{
                empleadosService.newEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNullCompanyJoiningDateWhenCreateOrUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();

            empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(HORAS_SEMANALES);
            empleado.setNombre(NOMBRE);
            empleado.setPrimerApellido(PRIMER_APELLIDO);
            empleado.setFechaAltaCia(null);
            empleado.setEmail(EMAIL);
            empleado.setIdPuesto(ID_PUESTO);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(ID_CIA_MANAGER);

            //When
            Exception exception = null;
            try{
                empleadosService.newEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenInvalidCompanyLeavingDateWhenCreateOrUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();
            LocalDate fechaBajaAux = (FECHA_ALTA_CIA.toLocalDate()).minusDays(1);
            Date fechaBaja = Date.valueOf(fechaBajaAux);

            empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(HORAS_SEMANALES);
            empleado.setNombre(NOMBRE);
            empleado.setPrimerApellido(PRIMER_APELLIDO);
            empleado.setFechaAltaCia(FECHA_ALTA_CIA);
            empleado.setFechaBajaCia(fechaBaja);
            empleado.setEmail(EMAIL);
            empleado.setIdPuesto(ID_PUESTO);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(ID_CIA_MANAGER);

            //When
            Exception exception = null;
            try{
                empleadosService.newEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNullEmailWhenCreateOrUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();

            empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(HORAS_SEMANALES);
            empleado.setNombre(NOMBRE);
            empleado.setPrimerApellido(PRIMER_APELLIDO);
            empleado.setFechaAltaCia(FECHA_ALTA_CIA);
            empleado.setEmail(null);
            empleado.setIdPuesto(ID_PUESTO);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(ID_CIA_MANAGER);

            //When
            Exception exception = null;
            try{
                empleadosService.newEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNullPositionIDWhenCreateOrUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();

            empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(HORAS_SEMANALES);
            empleado.setNombre(NOMBRE);
            empleado.setPrimerApellido(PRIMER_APELLIDO);
            empleado.setFechaAltaCia(FECHA_ALTA_CIA);
            empleado.setEmail(EMAIL);
            empleado.setIdPuesto(null);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(ID_CIA_MANAGER);

            //When
            Exception exception = null;
            try{
                empleadosService.newEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNullCompanyIdOfManagerWhenCreateOrUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();

            empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(HORAS_SEMANALES);
            empleado.setNombre(NOMBRE);
            empleado.setPrimerApellido(PRIMER_APELLIDO);
            empleado.setFechaAltaCia(FECHA_ALTA_CIA);
            empleado.setEmail(EMAIL);
            empleado.setIdPuesto(ID_PUESTO);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(null);

            //When
            Exception exception = null;
            try{
                empleadosService.newEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        @Test
        public void givenNotFoundEmployeeWhenUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();

            empleado.setIdCiaEmpleado(ID_CIA_EMPLEADO);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(HORAS_SEMANALES);
            empleado.setNombre(NOMBRE);
            empleado.setPrimerApellido(PRIMER_APELLIDO);
            empleado.setFechaAltaCia(FECHA_ALTA_CIA);
            empleado.setEmail(EMAIL);
            empleado.setIdPuesto(ID_PUESTO);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(ID_CIA_MANAGER);

            //When
            Exception exception = null;
            try{
                empleadosService.updateEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

        // TODO: Simular respuesta de la base de datos para que pueda realizarse este test.
        @Ignore
        @Test
        public void givenCompanyIdAlreadyExistsEmployeeWhenUpdateEmployeeThrowException() {
            //Given
            EmEmpleados empleado = new EmEmpleados();

            empleado.setIdCiaEmpleado(0);
            empleado.setTarjeta(TARJETA);
            empleado.setHorasSemanales(HORAS_SEMANALES);
            empleado.setNombre(NOMBRE);
            empleado.setPrimerApellido(PRIMER_APELLIDO);
            empleado.setFechaAltaCia(FECHA_ALTA_CIA);
            empleado.setEmail(EMAIL);
            empleado.setIdPuesto(ID_PUESTO);
            empleado.setIdOficina(ID_OFICINA);
            empleado.setIdCiaManager(ID_CIA_MANAGER);

            //When
            Exception exception = null;
            try{
                empleadosService.newEmployee(empleado,USER_ID_CIA,USER_LOGGED_IN);
            } catch (Exception e){
                exception = e;
            }

            //Then
            assert exception != null;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }

    }
