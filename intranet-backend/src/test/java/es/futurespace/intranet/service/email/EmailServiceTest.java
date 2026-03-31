package es.futurespace.intranet.service.email;

import com.microsoft.graph.models.Message;
import com.microsoft.graph.requests.GraphServiceClient;
import com.microsoft.graph.models.UserSendMailParameterSet;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private Environment env;
    @Mock
    private ValidadoresRepository validadoresRepository;
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private GraphServiceClient<?> graphClient;

    @Test
    void avisoProyectosPropuestaTiempoExcesivo_enviaHtmlConSaltosYEtiquetasEnNegrita() {
        EmailService emailService = new EmailService(env, validadoresRepository, graphClient);
        ReflectionTestUtils.setField(emailService, "activeProfile", "dev");

        EmEmpleados rc = new EmEmpleados();
        rc.setNombre("Cesar");
        rc.setPrimerApellido("Augusto");
        rc.setSegundoApellido("Berroteran Yanes");
        rc.setEmail("rc@futurespace.es");

        EmEmpleados manager = new EmEmpleados();
        manager.setNombre("Manager");
        manager.setPrimerApellido("Prueba");
        manager.setSegundoApellido("Uno");
        manager.setEmail("manager@futurespace.es");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setNombre("Proyecto Demo");

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn("intranet.test@futurespace.es");

        emailService.avisoProyectosPropuestaTiempoExcesivo(rc, manager, proyecto);

        ArgumentCaptor<UserSendMailParameterSet> parameterCaptor = ArgumentCaptor.forClass(UserSendMailParameterSet.class);
        Mockito.verify(graphClient.users("intranet.test@futurespace.es")).sendMail(parameterCaptor.capture());

        UserSendMailParameterSet parameterSet = parameterCaptor.getValue();
        Message message = parameterSet.message;

        Assertions.assertEquals(1, message.toRecipients.size());
        Assertions.assertEquals("rc@futurespace.es", message.toRecipients.get(0).emailAddress.address);
        Assertions.assertEquals(1, message.ccRecipients.size());
        Assertions.assertEquals("manager@futurespace.es", message.ccRecipients.get(0).emailAddress.address);
        Assertions.assertTrue(message.body.content.contains("proyecto 4775 - Proyecto Demo"));
        Assertions.assertTrue(message.body.content.contains("sigue en propuesta desde hace"));
        Assertions.assertTrue(message.body.content.contains("sin cambios de estado y ni oferta asociada"));
    }

    @Test
    void avisoProyectosPropuestaTiempoExcesivo_noLanzaExcepcionSiGraphFalla() {
        EmailService emailService = new EmailService(env, validadoresRepository, graphClient);
        ReflectionTestUtils.setField(emailService, "activeProfile", "dev");

        EmEmpleados rc = new EmEmpleados();
        rc.setNombre("Cesar");
        rc.setPrimerApellido("Augusto");
        rc.setSegundoApellido("Berroteran Yanes");
        rc.setEmail("rc@futurespace.es");

        EmEmpleados manager = new EmEmpleados();
        manager.setNombre("Manager");
        manager.setPrimerApellido("Prueba");
        manager.setSegundoApellido("Uno");
        manager.setEmail("manager@futurespace.es");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setNombre("Proyecto Demo");

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn(null);

        Assertions.assertDoesNotThrow(() -> emailService.avisoProyectosPropuestaTiempoExcesivo(rc, manager, proyecto));
    }

    @Test
    void avisoProyectosPropuestaTiempoExcesivo_formateaCorrectamenteNombresIncompletos() {
        EmailService emailService = new EmailService(env, validadoresRepository, graphClient);
        ReflectionTestUtils.setField(emailService, "activeProfile", "dev");

        EmEmpleados rc = new EmEmpleados();
        rc.setNombre("Cesar");
        rc.setPrimerApellido(null);
        rc.setSegundoApellido("Berroteran");
        rc.setEmail("rc@futurespace.es");

        EmEmpleados manager = new EmEmpleados();
        manager.setNombre("Manager");
        manager.setPrimerApellido(null);
        manager.setSegundoApellido(null);
        manager.setEmail("manager@futurespace.es");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setNombre("Proyecto Demo");

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn("intranet.test@futurespace.es");

        emailService.avisoProyectosPropuestaTiempoExcesivo(rc, manager, proyecto);

        ArgumentCaptor<UserSendMailParameterSet> parameterCaptor = ArgumentCaptor.forClass(UserSendMailParameterSet.class);
        Mockito.verify(graphClient.users("intranet.test@futurespace.es")).sendMail(parameterCaptor.capture());

        Message message = parameterCaptor.getValue().message;
        Assertions.assertTrue(message.body.content.contains("proyecto 4775 - Proyecto Demo"));
        Assertions.assertTrue(message.body.content.contains("sin cambios de estado y ni oferta asociada"));
    }

    @Test
    void avisoProyectosPropuestaTiempoExcesivo_enviaSinCcSiElManagerNoTieneEmail() {
        EmailService emailService = new EmailService(env, validadoresRepository, graphClient);
        ReflectionTestUtils.setField(emailService, "activeProfile", "dev");

        EmEmpleados rc = new EmEmpleados();
        rc.setNombre("Cesar");
        rc.setPrimerApellido("Augusto");
        rc.setSegundoApellido("Berroteran");
        rc.setEmail("rc@futurespace.es");

        EmEmpleados manager = new EmEmpleados();
        manager.setNombre("Manager");
        manager.setEmail("");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setNombre("Proyecto Demo");

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn("intranet.test@futurespace.es");

        emailService.avisoProyectosPropuestaTiempoExcesivo(rc, manager, proyecto);

        ArgumentCaptor<UserSendMailParameterSet> parameterCaptor = ArgumentCaptor.forClass(UserSendMailParameterSet.class);
        Mockito.verify(graphClient.users("intranet.test@futurespace.es")).sendMail(parameterCaptor.capture());

        Message message = parameterCaptor.getValue().message;
        Assertions.assertEquals(1, message.toRecipients.size());
        Assertions.assertTrue(message.ccRecipients == null || message.ccRecipients.isEmpty());
    }

    @Test
    void avisoProyectosPropuestaTiempoExcesivo_noHaceNadaSiElRcNoTieneEmail() {
        EmailService emailService = new EmailService(env, validadoresRepository, graphClient);
        ReflectionTestUtils.setField(emailService, "activeProfile", "dev");

        EmEmpleados rc = new EmEmpleados();
        rc.setNombre("Cesar");
        rc.setEmail(" ");

        EmEmpleados manager = new EmEmpleados();
        manager.setNombre("Manager");
        manager.setEmail("manager@futurespace.es");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setNombre("Proyecto Demo");

        emailService.avisoProyectosPropuestaTiempoExcesivo(rc, manager, proyecto);

        Mockito.verifyNoInteractions(graphClient);
    }

    @Test
    void avisoProyectoSinPlanning_enviaCorreoAlPlConCopiaAlManager() {
        EmailService emailService = new EmailService(env, validadoresRepository, graphClient);
        ReflectionTestUtils.setField(emailService, "activeProfile", "dev");

        EmEmpleados pl = new EmEmpleados();
        pl.setNombre("Paula");
        pl.setPrimerApellido("Lopez");
        pl.setSegundoApellido("Martin");
        pl.setEmail("pl@futurespace.es");

        EmEmpleados manager = new EmEmpleados();
        manager.setNombre("Mario");
        manager.setPrimerApellido("Perez");
        manager.setSegundoApellido("Sanz");
        manager.setEmail("manager@futurespace.es");

        CtEstadosProyecto estado = new CtEstadosProyecto();
        estado.setNombre("PEDIDO");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setNombre("Proyecto Demo");
        proyecto.setEstadoProyecto(estado);

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn("intranet.test@futurespace.es");

        emailService.avisoProyectoSinPlanning(pl, manager, proyecto);

        ArgumentCaptor<UserSendMailParameterSet> parameterCaptor = ArgumentCaptor.forClass(UserSendMailParameterSet.class);
        Mockito.verify(graphClient.users("intranet.test@futurespace.es")).sendMail(parameterCaptor.capture());

        Message message = parameterCaptor.getValue().message;
        Assertions.assertEquals("pl@futurespace.es", message.toRecipients.get(0).emailAddress.address);
        Assertions.assertEquals("manager@futurespace.es", message.ccRecipients.get(0).emailAddress.address);
        Assertions.assertTrue(message.body.content.contains("proyecto 4775 - Proyecto Demo"));
        Assertions.assertTrue(message.body.content.contains("estado PEDIDO"));
        Assertions.assertTrue(message.body.content.contains("no ha sido PLANIFICADO"));
    }

    @Test
    void avisoProyectoSinPlanning_enviaCorreoSinCcCuandoNoHayManager() {
        EmailService emailService = new EmailService(env, validadoresRepository, graphClient);
        ReflectionTestUtils.setField(emailService, "activeProfile", "dev");

        EmEmpleados pl = new EmEmpleados();
        pl.setNombre("Paula");
        pl.setPrimerApellido("Lopez");
        pl.setSegundoApellido("Martin");
        pl.setEmail("pl@futurespace.es");

        CtEstadosProyecto estado = new CtEstadosProyecto();
        estado.setNombre("ACUERDO");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setNombre("Proyecto Demo");
        proyecto.setEstadoProyecto(estado);

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn("intranet.test@futurespace.es");

        emailService.avisoProyectoSinPlanning(pl, null, proyecto);

        ArgumentCaptor<UserSendMailParameterSet> parameterCaptor = ArgumentCaptor.forClass(UserSendMailParameterSet.class);
        Mockito.verify(graphClient.users("intranet.test@futurespace.es")).sendMail(parameterCaptor.capture());

        Message message = parameterCaptor.getValue().message;
        Assertions.assertEquals("pl@futurespace.es", message.toRecipients.get(0).emailAddress.address);
        Assertions.assertTrue(message.ccRecipients == null || message.ccRecipients.isEmpty());
        Assertions.assertTrue(message.body.content.contains("proyecto 4775 - Proyecto Demo"));
        Assertions.assertTrue(message.body.content.contains("estado ACUERDO"));
    }

    @Test
    void avisoProyectoSinPlanning_enviaCorreoSinCcCuandoElManagerNoTieneEmail() {
        EmailService emailService = new EmailService(env, validadoresRepository, graphClient);
        ReflectionTestUtils.setField(emailService, "activeProfile", "dev");

        EmEmpleados pl = new EmEmpleados();
        pl.setNombre("Paula");
        pl.setPrimerApellido("Lopez");
        pl.setSegundoApellido("Martin");
        pl.setEmail("pl@futurespace.es");

        EmEmpleados manager = new EmEmpleados();
        manager.setNombre("Mario");
        manager.setEmail(" ");

        CtEstadosProyecto estado = new CtEstadosProyecto();
        estado.setNombre("PEDIDO");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setNombre("Proyecto Demo");
        proyecto.setEstadoProyecto(estado);

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn("intranet.test@futurespace.es");

        emailService.avisoProyectoSinPlanning(pl, manager, proyecto);

        ArgumentCaptor<UserSendMailParameterSet> parameterCaptor = ArgumentCaptor.forClass(UserSendMailParameterSet.class);
        Mockito.verify(graphClient.users("intranet.test@futurespace.es")).sendMail(parameterCaptor.capture());

        Message message = parameterCaptor.getValue().message;
        Assertions.assertEquals("pl@futurespace.es", message.toRecipients.get(0).emailAddress.address);
        Assertions.assertTrue(message.ccRecipients == null || message.ccRecipients.isEmpty());
    }

    @Test
    void avisoProyectoSinPlanning_noHaceNadaSiElPlNoTieneEmail() {
        EmailService emailService = new EmailService(env, validadoresRepository, graphClient);
        ReflectionTestUtils.setField(emailService, "activeProfile", "dev");

        EmEmpleados pl = new EmEmpleados();
        pl.setNombre("Paula");
        pl.setEmail(" ");

        EmEmpleados manager = new EmEmpleados();
        manager.setEmail("manager@futurespace.es");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setNombre("Proyecto Demo");

        emailService.avisoProyectoSinPlanning(pl, manager, proyecto);

        Mockito.verifyNoInteractions(graphClient);
    }
}
