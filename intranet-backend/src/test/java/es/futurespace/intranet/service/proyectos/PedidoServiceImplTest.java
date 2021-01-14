package es.futurespace.intranet.service.proyectos;


import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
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

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class PedidoServiceImplTest {

  @Mock
  private PedidoRepository pedidoRepository;

  @InjectMocks
  private PedidosProyectoServiceImpl pedidosProyectoService;

  @Before
  public void init(){
    MockitoAnnotations.initMocks(this);
  }

  //tieneAutorizacionParaSubirPedido
  @Test
  public void givenNullEmpleadoWhenAuthenticateUpdatePedidoThenReturnFalse() {
    //Given
    EmEmpleados emEmpleados = null;
    Integer idProyecto = 1;

    //When
    boolean authenticate = pedidosProyectoService.tieneAutorizacionParaSubirPedido(emEmpleados,idProyecto);

    //Then
    Assert.assertEquals(false, authenticate);
  }

  @Test
  public void givenNullIdProyectoWhenAuthenticateUpdatePedidoThenReturnFalse() {
    //Given
    EmEmpleados emEmpleados = null;
    Integer idProyecto = null;

    //When
    boolean authenticate = pedidosProyectoService.tieneAutorizacionParaSubirPedido(emEmpleados,idProyecto);

    //Then
    Assert.assertEquals(false, authenticate);
  }

  @Test
  public void givenEmpleadoDirectorWhenAuthenticateUpdatePedidoThenReturnTrue() {
    //Given
    List<Authority> roles = new ArrayList<>();
    roles.add(new Authority("ROLE_DIRECTOR"));
    EmEmpleados emEmpleados = new EmEmpleados();
    emEmpleados.setAuthorities(roles);
    Integer idProyecto = 1;

    //When
    boolean authenticate = pedidosProyectoService.tieneAutorizacionParaSubirPedido(emEmpleados,idProyecto);

    //Then
    Assert.assertEquals(true, authenticate);
  }

  @Test
  public void givenEmpleadoAdminWhenAuthenticateUpdatePedidoThenReturnTrue() {
    //Given
    List<Authority> roles = new ArrayList<>();
    roles.add(new Authority("ROLE_ADMIN"));
    EmEmpleados emEmpleados = new EmEmpleados();
    emEmpleados.setAuthorities(roles);
    Integer idProyecto = 1;

    //When
    boolean authenticate = pedidosProyectoService.tieneAutorizacionParaSubirPedido(emEmpleados,idProyecto);

    //Then
    Assert.assertEquals(true, authenticate);
  }

  @Test
  public void givenEmpleadonNotAdminOrDirectorWhenAuthenticateUpdatePedidoThenReturnFalse() {
    //Given
    List<Authority> roles = new ArrayList<>();
    roles.add(new Authority("ROLE_MANAGER"));
    EmEmpleados emEmpleados = new EmEmpleados();
    emEmpleados.setAuthorities(roles);
    Integer idProyecto = 1;

    //When
    boolean authenticate = pedidosProyectoService.tieneAutorizacionParaSubirPedido(emEmpleados,idProyecto);

    //Then
    Assert.assertEquals(false, authenticate);
  }

}
