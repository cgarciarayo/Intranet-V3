package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.dto.mantenimiento.EmpleadoDTO;
import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.dto.proyectos.ProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.hibernate.annotations.Type;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Calendar;

@Entity
@Table(name = "PR_PEDIDOS")
public class Pedido {

    /**
     * Identificador único del pedido
     */
    @Id
    @Type(type = "long")
    @Column(name = "ID_PEDIDO", nullable = false)
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * EmmpleadoDTO
     */
    @NotNull(message = "No puede faltar el autor de la petición.")
    @ManyToOne
    @JoinColumn(name="idCiaUsuarioAutor",referencedColumnName = "idCiaEmpleado")
    private EmEmpleados autor;

    /**
     * ProtectoDTO
     */
    @NotNull(message = "No puede faltar el proyecto de la petición.")
    @ManyToOne
    @JoinColumn(name = "ID_PROYECTO", nullable = false)
    private Proyecto proyecto;

    /**
     * URL
     */
    @Type(type = "string")
    @Column(name = "TX_URI", nullable = false)
    private String url;

    /**
     * Comentario
     */
    @Size(max = 256)
    @Type(type = "string")
    @Column(name = "TX_COMENTARIO")
    private String comentario;

    /**
     * fAlta
     */
    @Type(type = "long")
    @Column(name = "F_ALTA", nullable = false, updatable = false)
    private Long fAlta;

    /**
     * UsuAlta
     */
    @Column(name = "idCiaUsuarioAlta", nullable = false, updatable = false)
    private Integer idCiaUsuarioAlta;

    /**
     * fBaja
     */
    @Type(type = "long")
    @Column(name = "F_BAJA")
    private Long fBaja;

    /**
     * UsuBaja
     */
    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    /**
     * fModi
     */
    @Type(type = "long")
    @Column(name = "F_MODI")
    private Long fModi;

    /**
     * UsuModi
     */
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    public Pedido(Long id, @NotNull(message = "No puede faltar el autor de la petición.") EmEmpleados autor, @NotNull(message = "No puede faltar el proyecto de la petición.") Proyecto proyecto, String url, @Size(max = 256) String comentario, Long fAlta, Integer idCiaUsuarioAlta, Long fBaja, Integer idCiaUsuarioBaja, Long fModi, Integer idCiaUsuarioModi) {
        this.id = id;
        this.autor = autor;
        this.proyecto = proyecto;
        this.url = url;
        this.comentario = comentario;
        this.fAlta = fAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fBaja = fBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
        this.fModi = fModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public Pedido() {
    }

    public PedidoDTO getPedidoDTO() {
        return new PedidoDTO(
                new EmpleadoDTO(getAutor()),
                new ProyectoDTO(getProyecto()),
                getUrl(),
                getComentario(),
                getfAlta(),
                getIdCiaUsuarioAlta(),
                getfBaja(), getIdCiaUsuarioBaja(),
                getfModi(), getIdCiaUsuarioModi()
        );
    }
    @PrePersist
    public void prePersist(){
        this.fAlta = Calendar.getInstance().getTimeInMillis();
    }

    @PreUpdate
    public void preUpdate(){
        this.fModi = Calendar.getInstance().getTimeInMillis();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EmEmpleados getAutor() {
        return autor;
    }

    public void setAutor(EmEmpleados autor) {
        this.autor = autor;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Long getfAlta() {
        return fAlta;
    }

    public void setfAlta(Long fAlta) {
        this.fAlta = fAlta;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Long getfBaja() {
        return fBaja;
    }

    public void setfBaja(Long fBaja) {
        this.fBaja = fBaja;
    }

    public Integer getIdCiaUsuarioBaja() {
        return idCiaUsuarioBaja;
    }

    public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public Long getfModi() {
        return fModi;
    }

    public void setfModi(Long fModi) {
        this.fModi = fModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    @Override
    public String toString() {
        return "Pedido{" +
                "id=" + id +
                ", autor=" + autor +
                ", proyecto=" + proyecto +
                ", url='" + url + '\'' +
                ", comentario='" + comentario + '\'' +
                ", fAlta=" + fAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fBaja=" + fBaja +
                ", idCiaUsuarioBaja=" + idCiaUsuarioBaja +
                ", fModi=" + fModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}
