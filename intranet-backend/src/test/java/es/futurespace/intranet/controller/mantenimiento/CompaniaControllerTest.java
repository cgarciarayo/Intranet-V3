package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CompaniaDTO;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.CompaniaService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class CompaniaControllerTest {
    @InjectMocks
    private CompaniaController companiaController;

    @Mock
    private CompaniaService companiaService;

    @Test
    public void testGetCompaniaPageable() {
        MockSecurityTest.mockSecurity();

        Pageable pageable = PageRequest.of(0, 1);
        ResponseEntity<Page<CoCompania>> result = null;
        CoCompania compania = new CoCompania();
        List<CoCompania> coCompaniaList = Arrays.asList(compania);
        Page<CoCompania> companiaPage =
                new PageImpl<>(coCompaniaList, pageable, coCompaniaList.size());

        try {
            Mockito.when(companiaService.getCompaniaPageable(Mockito.any(Pageable.class), Mockito.any()))
                    .thenReturn(companiaPage);

            result = companiaController.getCompaniaPageable(pageable, StringUtils.EMPTY,true);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody().getContent());
    }

    @Test
    public void testGetCompaniaDTOPageable() {
        MockSecurityTest.mockSecurity();

        Pageable pageable = PageRequest.of(0, 1);
        ResponseEntity<Page<CompaniaDTO>> result = null;
        CompaniaDTO compania = new CompaniaDTO();
        List<CompaniaDTO> coCompaniaList = Arrays.asList(compania);
        Page<CompaniaDTO> companiaPage =
                new PageImpl<>(coCompaniaList, pageable, coCompaniaList.size());

        try {
            Mockito.when(companiaService.getCompaniaDTOPageable(Mockito.any(Pageable.class), Mockito.any()))
                    .thenReturn(companiaPage);
            result = companiaController.getCompaniaDTOPageable(pageable, StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody().getContent());
    }

    @Test
    public void testTestGetCompaniaDTOPageable() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CompaniaDTO> result = null;
        CompaniaDTO compania = new CompaniaDTO();

        try {
            Mockito.when(companiaService.getDefaultCompaniaDTO()).thenReturn(compania);
            result = companiaController.getCompaniaDTOPageable();
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdateCompania() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CoCompania> result = null;
        CoCompania compania = new CoCompania();
        compania.setIdCompania(0);

        try {
            Mockito.when(companiaService.updateCompania(Mockito.any()))
                    .thenReturn(compania);
            result = companiaController.updateCompania(compania);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testCreateCompania() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CoCompania> result = null;
        CoCompania compania = new CoCompania();
        compania.setIdCompania(0);

        try {
            Mockito.when(companiaService.createCompania(Mockito.any()))
                    .thenReturn(compania);
            result = companiaController.createCompania(compania);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaCompania(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CoCompania compania= new CoCompania();
        compania.setIdCompania(0);
        try{
            Mockito.when(companiaService.bajaCompania(Mockito.anyInt(),Mockito.anyString())).
                    thenReturn(compania);
            result = companiaController.bajaCompania(0);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK,result.getStatusCode());
    }


    @Test
    public void testActivarCompania(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<CoCompania> result = null;
        CoCompania compania = new CoCompania();
        compania.setIdCompania(0);
        try{
            Mockito.when(companiaService.activarCompania(Mockito.any(),Mockito.anyString())).
                    thenReturn(compania);
            result=companiaController.activarCompania(compania);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK,result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

    }
}