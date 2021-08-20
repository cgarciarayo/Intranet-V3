package es.futurespace.intranet.controller.fichajes;


import es.futurespace.intranet.service.fichajes.gestionTarjetasService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api")
public class gestionTarjetasController {

    private static final Logger log = FsLogManager.getLogger(gestionTarjetasController.class);

    @Autowired
    private final gestionTarjetasService gestionTarjetasService;

    @Autowired
    public gestionTarjetasController(gestionTarjetasService gestionTarjetasService) {
        this.gestionTarjetasService = gestionTarjetasService;
    }

}
