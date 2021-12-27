package es.futurespace.intranet.dto.vacaciones;

import java.util.Objects;

public class RespuestaValidacionSolicitudesDTO {

    private Integer idSolicitud;

    /**
     * Si esta a true significa que se ha validado y si está a false, se ha rechazado
     */
    private boolean isValidada;
    private String comentario;

    public Integer getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public boolean getIsValidada() {
        return isValidada;
    }

    public void setIsValidada(boolean validada) {
        isValidada = validada;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RespuestaValidacionSolicitudesDTO that = (RespuestaValidacionSolicitudesDTO) o;
        return getIsValidada() == that.getIsValidada() && Objects.equals(getIdSolicitud(), that.getIdSolicitud()) && Objects.equals(getComentario(), that.getComentario());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdSolicitud(), getIsValidada(), getComentario());
    }

    @Override
    public String toString() {
        return "RespuestaValidacionSolicitudesDTO{" +
                "idSolicitud=" + idSolicitud +
                ", isValidada=" + isValidada +
                ", comentario='" + comentario + '\'' +
                '}';
    }
}
