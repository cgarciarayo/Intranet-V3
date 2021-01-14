package es.futurespace.intranet.dto.proyectos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import es.futurespace.intranet.entity.proyectos.PrPedido;
import org.springframework.web.multipart.MultipartFile;

public class PedidoDTO {
    @JsonProperty("prPedido")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private PrPedido prPedido;

    @JsonProperty("file")
    private MultipartFile file;

    @JsonProperty("nombreFichero")
    private String nombreFichero;

    public PrPedido getPedido() {
        return prPedido;
    }

    public void setPedido(PrPedido prPedido) {
        this.prPedido = prPedido;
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
