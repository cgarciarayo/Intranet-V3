package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class PrOfertasServiceImplTest {

  private final static String USER_LOGGED_IN = "user";
  private final static Integer ID_PROJECT = 865;
  private final static Integer N_OFERTA = 1;
  private final static Integer N_VERSION = 2;
  private final static Integer N_REVISION = 3;
  private final static Integer ID_RESPONSABLE_COMERCIAL = 1000;
  private final static Integer ID_OFERTA = 1;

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
  public void givenNullIdProyectoWhenFindOfertasByProyectoThrowsException(){
    //Given
    Integer idProyecto = null;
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
    List<PrOfertas> prOfertasGiven = new ArrayList<>();

    //When
    List<PrOfertas> prOfertasFound = ofertasService.findByProyecto(ID_PROJECT, USER_LOGGED_IN);

    //Then
    Assert.assertEquals(prOfertasGiven, prOfertasFound);
  }

  //createOfertas
  @Test
  public void createOfertaWhenUserIsNullThrowsException() throws Exception {
    //Given
    String userLoggedIn = null;
    List<PrOfertas> listaOfertas = new ArrayList<>();
    PanelProyectoDTO panelProyectoDTO = new PanelProyectoDTO();

    //When
    ResponseEntity<PrOfertas> response = ofertasService.crearOfertas(listaOfertas,panelProyectoDTO,userLoggedIn);

    //Then
    Assert.assertEquals(response,new ResponseEntity<>(HttpStatus.UNAUTHORIZED));
  }

  //editarOfertas
  @Test
  public void updateOfertaWhenUserIsNullThrowsException() throws Exception {
    //Given
    String userLoggedIn = null;
    List<PrOfertas> listaOfertas = new ArrayList<>();
    PanelProyectoDTO panelProyectoDTO = new PanelProyectoDTO();

    //When
    ResponseEntity<Void> response = ofertasService.editarOfertas(listaOfertas,userLoggedIn);

    //Then
    Assert.assertEquals(response,new ResponseEntity<>(HttpStatus.UNAUTHORIZED));
  }

  //validateNOferta
  @Test
  public void validateNOfertaWhenNOfertaIsNullThrowsException(){
    //Given
    PrOfertas ofertaGiven = new PrOfertas();
    ofertaGiven.setNumeroOferta(null);

    //When
    Exception exception = null;
    try{
      ofertasService.validateNOferta(ofertaGiven, USER_LOGGED_IN);
    } catch (Exception e){
      exception = e;
    }
    //Then
    assert exception != null;
    Assert.assertEquals(IntranetException.class, exception.getClass());
  }

  @Test
  public void validateNOfertaWhenNOfertaIsNullThenOk() throws IntranetException {
    //Given
    PrOfertas ofertaGiven = new PrOfertas();
    ofertaGiven.setNumeroOferta(N_OFERTA);

    //When
    PrOfertas ofertaWhen = ofertasService.validateNOferta(ofertaGiven, USER_LOGGED_IN);

    //Then
    Assert.assertEquals(ofertaGiven, ofertaWhen);
  }

  //validateNVersion
  @Test
  public void validateNVersionWhenNOfertaIsNullThrowsException() {
    //Given
    PrOfertas ofertaGiven = new PrOfertas();
    ofertaGiven.setNumeroVersion(null);

    //When
    Exception exception = null;
    try{
      ofertasService.validateNVersion(ofertaGiven, USER_LOGGED_IN);
    } catch (Exception e){
      exception = e;
    }
    //Then
    assert exception != null;
    Assert.assertEquals(IntranetException.class, exception.getClass());
  }

  @Test
  public void validateNVersionWhenNOfertaIsNullThenOk() throws IntranetException {
    //Given
    PrOfertas ofertaGiven = new PrOfertas();
    ofertaGiven.setNumeroVersion(N_VERSION);

    //When
    PrOfertas ofertaWhen = ofertasService.validateNVersion(ofertaGiven, USER_LOGGED_IN);

    //Then
    Assert.assertEquals(ofertaGiven, ofertaWhen);
  }

  //validateNRevision
  @Test
  public void validateNRevisionWhenNOfertaIsNullThrowsException() {
    //Given
    PrOfertas ofertaGiven = new PrOfertas();
    ofertaGiven.setNumeroRevision(null);

    //When
    Exception exception = null;
    try{
      ofertasService.validateNRevision(ofertaGiven, USER_LOGGED_IN);
    } catch (Exception e){
      exception = e;
    }
    //Then
    assert exception != null;
    Assert.assertEquals(IntranetException.class, exception.getClass());
  }

  @Test
  public void validateNRevisionWhenNOfertaIsNullThenOk() throws IntranetException {
    //Given
    PrOfertas ofertaGiven = new PrOfertas();
    ofertaGiven.setNumeroRevision(N_REVISION);

    //When
    PrOfertas ofertaWhen = ofertasService.validateNRevision(ofertaGiven, USER_LOGGED_IN);

    //Then
    Assert.assertEquals(ofertaGiven, ofertaWhen);
  }

  //validateIdResponsableComercial
  @Test
  public void validateIdResponsableComercialWhenNOfertaIsNullThrowsException() {
    //Given
    PrOfertas ofertaGiven = new PrOfertas();
    ofertaGiven.setIdResponsableComercial(null);

    //When
    Exception exception = null;
    try{
      ofertasService.validateidResponsableComercial(ofertaGiven, USER_LOGGED_IN);
    } catch (Exception e){
      exception = e;
    }
    //Then
    assert exception != null;
    Assert.assertEquals(IntranetException.class, exception.getClass());
  }

//  @Test
//  public void validateIdResponsableComercialWhenNOfertaIsNullThenOk() throws IntranetException {
//    //Given
//    PrOfertas ofertaGiven = new PrOfertas();
//    EmEmpleados responsableComercial = new EmEmpleados();
//    responsableComercial.setIdCiaEmpleado(ID_RESPONSABLE_COMERCIAL);
//    ofertaGiven.setIdResponsableComercial(responsableComercial);
//
//    //When
//    PrOfertas ofertaWhen = ofertasService.validateidResponsableComercial(ofertaGiven, USER_LOGGED_IN);
//
//    //Then
//    Assert.assertEquals(ofertaGiven, ofertaWhen);
//  }

  //bajaOfertas
  @Test
  public void givenIdOfertaInesxistingWhenDeletingOfertaThrowsException() {
    //Given
    Integer idOferta = ID_OFERTA;
    Date fechaBaja = new Date();

    //When
    Exception exception = null;
    try{
      ofertasService.bajaOferta(idOferta, fechaBaja, USER_LOGGED_IN);
    } catch (Exception e){
      exception = e;
    }
    //Then
    assert exception != null;
    Assert.assertEquals(IntranetException.class, exception.getClass());
  }

}

