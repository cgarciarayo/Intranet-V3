package es.futurespace.intranet.dto.proyectos;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.web.multipart.MultipartFile;

public class SavePedidoDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("file")
    private MultipartFile file;

    @JsonProperty("nombreFichero")
    private String nombreFichero;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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