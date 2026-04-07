package es.futurespace.intranet.service.rss;

import es.futurespace.intranet.excel.InformeIngresosAnualesProyectosExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.projection.ReporteProyectoProjection;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Log4j2
public class IngresosAnualesServiceImpl implements IngresosAnualesService {

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private InformeIngresosAnualesProyectosExcelView informeIngresosAnualesProyectosExcelView;

    public ModelAndView getInformeIngresoAnualExcel(HttpServletResponse response) throws IntranetException {
        Map<String, Object> mapaAuxiliar = new HashMap<>();

        List<ReporteProyectoProjection> reporte = proyectoRepository.obtenerReporteProyectos();
        mapaAuxiliar.put("reporte", reporte);
        return new ModelAndView(informeIngresosAnualesProyectosExcelView, mapaAuxiliar);
    }
}
