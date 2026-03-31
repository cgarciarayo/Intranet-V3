package es.futurespace.intranet.controller.rrhh;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.rss.IngresosAnualesServiceImpl;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.RolesEnum;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(ApiConstants.PROYECTOS_PATH)
@Log4j2
public class InformeIngresosAnualesController {

    @Autowired
    private IngresosAnualesServiceImpl ingresosAnualesService;
    /**
     * Método para exportar el Informe Económico
     * @return Devuelve una lista de objetos
     * @throws IntranetException
     */
    @PostMapping(value = ApiConstants.INFORME_INGRESOS_ANUALES_CONTROLLER, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getInformesEconomicos(HttpServletResponse response) throws IntranetException {
        List<String> nombreRoles = SecurityUtils.getCurrentUser().getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        if (!nombreRoles.contains(RolesEnum.ROLE_ADMIN.getNombre())) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(),
                    InformeIngresosAnualesController.class, "ROL NO AUTORIZADO");
            throw new IntranetException(InformeIngresosAnualesController.class);
        }

        return ingresosAnualesService.getInformeIngresoAnualExcel(response);
    }
}
