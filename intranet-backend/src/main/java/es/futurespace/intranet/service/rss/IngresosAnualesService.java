package es.futurespace.intranet.service.rss;

import es.futurespace.intranet.exception.IntranetException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.ModelAndView;

public interface IngresosAnualesService {

    ModelAndView getInformeIngresoAnualExcel(HttpServletResponse response) throws IntranetException;
}
