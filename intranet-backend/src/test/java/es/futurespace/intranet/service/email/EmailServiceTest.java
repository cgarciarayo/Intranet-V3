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

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn("intranet.test@futurespace.es");

        emailService.avisoProyectosPropuestaTiempoExcesivo(rc, manager, 4775);

        ArgumentCaptor<UserSendMailParameterSet> parameterCaptor = ArgumentCaptor.forClass(UserSendMailParameterSet.class);
        Mockito.verify(graphClient.users("intranet.test@futurespace.es")).sendMail(parameterCaptor.capture());

        UserSendMailParameterSet parameterSet = parameterCaptor.getValue();
        Message message = parameterSet.message;

        Assertions.assertEquals(1, message.toRecipients.size());
        Assertions.assertEquals("rc@futurespace.es", message.toRecipients.get(0).emailAddress.address);
        Assertions.assertEquals(1, message.ccRecipients.size());
        Assertions.assertEquals("manager@futurespace.es", message.ccRecipients.get(0).emailAddress.address);
        Assertions.assertTrue(message.body.content.contains("<strong>Responsable comercial:</strong> Cesar Augusto Berroteran Yanes."));
        Assertions.assertTrue(message.body.content.contains("<strong>Manager en copia:</strong> Manager Prueba Uno."));
        Assertions.assertTrue(message.body.content.contains("<br/><br/>"));
        Assertions.assertTrue(message.body.content.contains("<br/>"));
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

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn(null);

        Assertions.assertDoesNotThrow(() -> emailService.avisoProyectosPropuestaTiempoExcesivo(rc, manager, 4775));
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

        Mockito.when(env.getProperty("azure.mail.from-address")).thenReturn("intranet.test@futurespace.es");

        emailService.avisoProyectosPropuestaTiempoExcesivo(rc, manager, 4775);

        ArgumentCaptor<UserSendMailParameterSet> parameterCaptor = ArgumentCaptor.forClass(UserSendMailParameterSet.class);
        Mockito.verify(graphClient.users("intranet.test@futurespace.es")).sendMail(parameterCaptor.capture());

        Message message = parameterCaptor.getValue().message;
        Assertions.assertTrue(message.body.content.contains("<strong>Responsable comercial:</strong> Cesar Berroteran."));
        Assertions.assertTrue(message.body.content.contains("<strong>Manager en copia:</strong> Manager."));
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
}
