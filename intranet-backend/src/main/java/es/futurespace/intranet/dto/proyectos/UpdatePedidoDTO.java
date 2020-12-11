package es.futurespace.intranet.dto.proyectos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

public class UpdatePedidoDTO {
    @JsonProperty("pedido")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private PedidoDTO pedido;

    @JsonProperty("fModi")
    private Date fModi;

    @JsonProperty("file")
    private MultipartFile file;

    @JsonProperty("nombreFichero")
    private String nombreFichero;

    public PedidoDTO getPedido() {
        return pedido;
    }

    public void setPedido(PedidoDTO pedido) {
        this.pedido = pedido;
    }

    /*public void setPedido(PedidoDTO pedido) {
        this.pedido = new Pedido(pedido);
    }*/

    public Date getfModi() {
        return fModi;
    }

    public void setfModi(Date fModi) {
        this.fModi = fModi;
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
