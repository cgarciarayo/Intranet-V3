package es.futurespace.intranet.entity.comunicacion;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "CM_NOTIFICACIONES", schema = "INTRANET_V3")
@Data
public class CmNotificaciones {

    @Id
    @Column(name = "id", length = 5, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 100, nullable = false)
    private String titulo;

    @Column(length = 100)
    private String subtitulo;

    @Column(length = 200, nullable = false)
    private String descripcion;

    @Column(length = 20)
    private String autor;

    @Column(name = "fechaAlta", nullable = false)
    private Date fechaAlta;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "fechaModificacion")
    private Date fechaModificacion;

    @Column(nullable = false)
    private Boolean activo;

    @ManyToOne
    @JoinColumn(name = "idCategoria", nullable = false)
    private CmCategorias categoria;

    @Column(length = 20)
    private String relacionados;
}
