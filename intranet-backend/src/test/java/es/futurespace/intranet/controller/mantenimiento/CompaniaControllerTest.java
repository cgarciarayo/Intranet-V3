package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CompaniaDTO;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.CompaniaService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
public class CompaniaControllerTest {

    @InjectMocks
    private CompaniaController companiaController;

    @Mock
    private CompaniaService companiaService;

    @Test
    public void testGetCompaniaPageable() throws IntranetException {
        MockSecurityTest.mockSecurity();

        Pageable pageable = PageRequest.of(0, 1);
        CompaniaDTO companiaDTO = new CompaniaDTO();
        companiaDTO.setIdCompania(1);
        companiaDTO.setNombre("Test Compania");

        List<CompaniaDTO> companiaDTOList = List.of(companiaDTO);
        Page<CompaniaDTO> companiaPage = new PageImpl<>(companiaDTOList, pageable, companiaDTOList.size());

        Mockito.when(companiaService.getCompaniaDTOPageable(Mockito.any(Pageable.class), Mockito.any()))
                .thenReturn(companiaPage);

        ResponseEntity<Page<CompaniaDTO>> result = companiaController.getCompaniaDTOPageable(pageable, StringUtils.EMPTY,0);

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(Objects.requireNonNull(result.getBody()).getContent());
    }

    @Test
    public void testGetCompaniaDTOPageable() throws IntranetException {
        MockSecurityTest.mockSecurity();

        Pageable pageable = PageRequest.of(0, 1);
        CompaniaDTO compania = new CompaniaDTO();
        List<CompaniaDTO> coCompaniaList = List.of(compania);
        Page<CompaniaDTO> companiaPage = new PageImpl<>(coCompaniaList, pageable, coCompaniaList.size());

        Mockito.when(companiaService.getCompaniaDTOPageable(Mockito.any(Pageable.class), Mockito.any()))
                .thenReturn(companiaPage);

        ResponseEntity<Page<CompaniaDTO>> result = companiaController.getCompaniaDTOPageable(pageable, StringUtils.EMPTY,0);

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(Objects.requireNonNull(result.getBody()).getContent());
    }

    @Test
    public void testGetDefaultCompaniaDTO() throws IntranetException {
        /*MockSecurityTest.mockSecurity();

        CompaniaDTO compania = new CompaniaDTO();

        Mockito.when(companiaService.getDefaultCompaniaDTO()).thenReturn(compania);

        ResponseEntity<CompaniaDTO> result = companiaController.getDefaultCompaniaDTO();

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());*/
    }

    @Test
    public void testUpdateCompania() throws IntranetException {
        MockSecurityTest.mockSecurity();

        CoCompania compania = new CoCompania();
        compania.setIdCompania(0);

        Mockito.when(companiaService.updateCompania(Mockito.any())).thenReturn(compania);

        ResponseEntity<CoCompania> result = companiaController.updateCompania(compania,0);

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testCreateCompania() throws IntranetException {
        MockSecurityTest.mockSecurity();

        CoCompania compania = new CoCompania();
        compania.setIdCompania(0);

        Mockito.when(companiaService.createCompania(Mockito.any())).thenReturn(compania);

        ResponseEntity<CoCompania> result = companiaController.createCompania(compania,0);

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaCompania() throws IntranetException {
        MockSecurityTest.mockSecurity();

        CoCompania compania = new CoCompania();
        compania.setIdCompania(0);

        Mockito.when(companiaService.bajaCompania(Mockito.anyInt(), Mockito.anyString())).thenReturn(compania);

        ResponseEntity<Void> result = companiaController.bajaCompania(0,0);

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    public void testActivarCompania() throws IntranetException {
        MockSecurityTest.mockSecurity();

        CoCompania compania = new CoCompania();
        compania.setIdCompania(0);

        Mockito.when(companiaService.activarCompania(Mockito.any(), Mockito.anyString())).thenReturn(compania);

        ResponseEntity<CoCompania> result = companiaController.activarCompania(compania,0);

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}