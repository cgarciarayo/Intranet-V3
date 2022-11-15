package es.futurespace.intranet.entity.iaMigracion;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "EM_IMPUTACIONES_HORAS")
public class EmImputacionesHoras {

    @EmbeddedId
    ImputacionesHorasFK id;

    @Column(name = "N_HORAS")
    private Float numeroHoras;

    @Column(name = "F_ALTA")
    private java.util.Date fechaAlta;

    @Column(name = "TX_USUALTA")
    private String usuarioAlta;

    @Column(name = "F_MODI")
    private java.util.Date fechaModi;

    @Column(name = "TX_USUMODI")
    private String usuarioModi;

    public EmImputacionesHoras() {
    }

    public ImputacionesHorasFK getId() {
        return id;
    }

    public void setId(ImputacionesHorasFK id) {
        this.id = id;
    }

    public Float getNumeroHoras() {
        return numeroHoras;
    }

    public void setNumeroHoras(Float numeroHoras) {
        this.numeroHoras = numeroHoras;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public String getUsuarioAlta() {
        return usuarioAlta;
    }

    public void setUsuarioAlta(String usuarioAlta) {
        this.usuarioAlta = usuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public String getUsuarioModi() {
        return usuarioModi;
    }

    public void setUsuarioModi(String usuarioModi) {
        this.usuarioModi = usuarioModi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmImputacionesHoras that = (EmImputacionesHoras) o;
        return Objects.equals(getId(), that.getId()) && Objects.equals(getNumeroHoras(), that.getNumeroHoras()) && Objects.equals(getFechaAlta(), that.getFechaAlta()) && Objects.equals(getUsuarioAlta(), that.getUsuarioAlta()) && Objects.equals(getFechaModi(), that.getFechaModi()) && Objects.equals(getUsuarioModi(), that.getUsuarioModi());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getNumeroHoras(), getFechaAlta(), getUsuarioAlta(), getFechaModi(), getUsuarioModi());
    }

    @Override
    public String toString() {
        return "EmImputacionesHoras{" +
                "id=" + id +
                ", numeroHoras=" + numeroHoras +
                ", fechaAlta=" + fechaAlta +
                ", usuarioAlta='" + usuarioAlta + '\'' +
                ", fechaModi=" + fechaModi +
                ", usuarioModi='" + usuarioModi + '\'' +
                '}';
    }
}
