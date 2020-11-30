package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.Ofertas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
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
public class OfertasServiceImplTest {

  private final static String USER_LOGGED_IN = "user";
  private final static Long ID_PROJECT = 0L;

  @Mock
  private OfertasRepository ofertasRepository;

  @InjectMocks
  private OfertasServiceImpl ofertasService;

  @Before
  public void init(){
    MockitoAnnotations.initMocks(this);
  }

  //findOfertasByProyecto
  @Test
  public void givenNullIdProyectoWhenFindOfertasByProyectoThrowException(){
    //Given
    Long idProyecto = null;
    //When
    Exception exception = null;
    try{
      ofertasService.findByProyecto(idProyecto, USER_LOGGED_IN);
    } catch (Exception e){
      exception = e;
    }
    //Then
    assert exception != null;
    Assert.assertEquals(IntranetException.class, exception.getClass());
  }

  @Test
  public void givenIdProyectoWhenFindOfertasByProyectoThenOk() throws IntranetException {
    //Given
    List<Ofertas> ofertasGiven = new ArrayList<>();

    //When
    List<Ofertas> ofertasFound = ofertasService.findByProyecto(ID_PROJECT, USER_LOGGED_IN);

    //Then
    Assert.assertEquals(ofertasGiven, ofertasFound);
  }

}

