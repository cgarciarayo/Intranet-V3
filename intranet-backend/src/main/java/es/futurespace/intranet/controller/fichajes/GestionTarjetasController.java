package es.futurespace.intranet.controller.fichajes;


import es.futurespace.intranet.service.fichajes.GestionTarjetasService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api")
public class GestionTarjetasController {

    private static final Logger log = FsLogManager.getLogger(GestionTarjetasController.class);

    @Autowired
    private final GestionTarjetasService gestionTarjetasService;

    @Autowired
    public GestionTarjetasController(GestionTarjetasService gestionTarjetasService) {
        this.gestionTarjetasService = gestionTarjetasService;
    }

}
