package es.futurespace.intranet.dto.proyectos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import org.springframework.web.multipart.MultipartFile;

public class PedidoDTO {
    @JsonProperty("prPedidos")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private PrPedidos prPedidos;

    @JsonProperty("file")
    private MultipartFile file;

    @JsonProperty("nombreFichero")
    private String nombreFichero;

    public PrPedidos getPedido() {
        return prPedidos;
    }

    public void setPedido(PrPedidos prPedidos) {
        this.prPedidos = prPedidos;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public String getNombreFichero() {
        return nombreFichero;
    }

    public void setNombreFichero(String nombreFichero) {
        this.nombreFichero = nombreFichero;
    }
}
