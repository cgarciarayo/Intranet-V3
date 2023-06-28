package es.futurespace.intranet.dto.proyectos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class PedidoPanelProyectoDTO {
    @JsonProperty("prPedidos")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private PrPedidos prPedidos;

    @JsonProperty("file")
    private MultipartFile file;

    @JsonProperty("nombreFichero")
    private String nombreFichero;
}
