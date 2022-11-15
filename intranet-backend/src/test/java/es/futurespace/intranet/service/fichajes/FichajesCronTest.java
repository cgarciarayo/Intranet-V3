package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcMantenimientoFichajes;
import es.futurespace.intranet.entity.fichajes.AcTipoFichaje;
import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.repository.fichajes.AcMantenimientoFichajesRepository;
import es.futurespace.intranet.repository.fichajes.GestionTarjetasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.enums.ValoresEnum;
import es.futurespace.intranet.utils.mail.MailSender;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.core.env.Environment;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class FichajesCronTest {

    @InjectMocks
    private FichajesCron fichajesCron;

    @Mock
    private AcFichajesRepository acFichajesRepository;

    @Mock
    private AcHorasTotalesRepository acHorasTotalesRepository;

    @Mock
    private AcMantenimientoFichajesRepository acMantenimientoFichajesRepository;

    @Mock
    private EmpleadosService empleadosService;

    @Mock
    private EmpleadosRepository empleadosRepository;

    @Mock
    private GestionTarjetasRepository gestionTarjetasRepository;

    @Mock
    private GestionTarjetasService gestionTarjetasService;

    @Mock
    private Environment env;

    @Mock
    private ValoresRepository valoresRepository;

    @Mock
    private MailSender mailSender;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SecurityUtils.class);

        ReflectionTestUtils.setField(fichajesCron, "gestionTarjetasRepository", gestionTarjetasRepository);
        ReflectionTestUtils.setField(fichajesCron, "empleadosRepository", empleadosRepository);
        ReflectionTestUtils.setField(fichajesCron, "env", env);
        ReflectionTestUtils.setField(fichajesCron, "acFichajesRepository", acFichajesRepository);
        ReflectionTestUtils.setField(fichajesCron, "acHorasTotalesRepository", acHorasTotalesRepository);
        ReflectionTestUtils.setField(fichajesCron, "acMantenimientoFichajesRepository", acMantenimientoFichajesRepository);
        ReflectionTestUtils.setField(fichajesCron, "empleadosService", empleadosService);
        ReflectionTestUtils.setField(fichajesCron, "gestionTarjetasService", gestionTarjetasService);
        ReflectionTestUtils.setField(fichajesCron, "valoresRepository", valoresRepository);
        ReflectionTestUtils.setField(fichajesCron, "mailSender", mailSender);

        when(SecurityUtils.getCurrentUserLogin()).thenReturn(this.getClass().getSimpleName());
    }

    @Test
    public void givenValidFichajeAndEmpleadoWhenCheckConnectionTimeThenOk(){

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(4001);
        empleado.setNombre("Manuel");
        empleado.setIdOficina(1);
        AcFichajes fichaje = new AcFichajes();
        fichaje.setAcTipoFichaje(new AcTipoFichaje());
        fichaje.getAcTipoFichaje().setTipoFichaje(1);
        fichaje.setAcTipoProcedencia(new AcTipoProcedencia());
        fichaje.getAcTipoProcedencia().setIdProcedencia(1);
        fichaje.getAcTipoProcedencia().setNombre("Madrid");
        fichaje.setHoraFichaje(new Date());
        AcMantenimientoFichajes mantenimientoFichaje = new AcMantenimientoFichajes();
        mantenimientoFichaje.setFechaRegistro(new Date());

        CtValores valorUmbral1 = new CtValores();
        valorUmbral1.setValor(10);
        CtValores valorUmbral2 = new CtValores();
        valorUmbral2.setValor(16);
        CtValores periodo = new CtValores();
        periodo.setValor(2);

        when(acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(any(),any())).thenReturn(fichaje);
        when(acFichajesRepository.getCurrentTimestamp()).thenReturn(new Date());
        when(env.getProperty(any())).thenReturn("Europe/Madrid");
        when(acMantenimientoFichajesRepository.findMantenimientoById(anyInt())).thenReturn(mantenimientoFichaje);
        when(valoresRepository.findCtValoresById(ValoresEnum.UMBRAL_NOTIFICACION_CONEXION_PROLONGADA.getId()))
                .thenReturn(valorUmbral1);
        when(valoresRepository.findCtValoresById(ValoresEnum.UMBRAL_CORTE_CONEXION.getId()))
                .thenReturn(valorUmbral2);
        when(valoresRepository.findCtValoresById(ValoresEnum.PERIODO_NOTIFICACION_CONEXION_PROLONGADA.getId())).thenReturn(periodo);

        //When
        Exception exception = null;
        int result = -1;
        try{
            result = fichajesCron.checkConnectionTime(fichaje,empleado);
        } catch (Exception e){
            exception = e;
        }
        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(result,0);
    }
}
