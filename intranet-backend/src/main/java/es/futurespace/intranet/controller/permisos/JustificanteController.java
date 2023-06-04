package es.futurespace.intranet.controller.permisos;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.permisos.JusiticanteService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping(ApiConstants.OFERTASCONTROLLER_PATH)
@Log4j2
public class JustificanteController {

    private JusiticanteService jusiticanteService;

    public ResponseEntity<String> altaJustificante(@RequestParam("file") MultipartFile multipartFile) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            if (!multipartFile.isEmpty()) {
                // Se obtiene la extensión del archivo adjunto a la oferta
                String extension = multipartFile.getOriginalFilename().split("\\.")[1];
                if (!extension.equals("pdf") && !extension.equals("docx") && !extension.equals("xlsx"))
                    return ResponseEntity.status(500).body(null);

            }
            log.info(LogConstants.LOG_CREATE_NUEVOJUSTIFICANTE, userLoggedIn, RequestMethod.POST, multipartFile.getOriginalFilename());

        }catch (Exception e){
            log.error(e);
            throw new IntranetException(e);
        }
        return null;
    }



}
