package es.futurespace.intranet.entity.comunicacion;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CM_VIDEOS")
@Data
public class CmVideos {

    @Id
    @Column(name = "idVideo", length = 5, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idVideo;

    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "descripcion", length = 200)
    private String descripcion;

    @Column(name = "url", length = 200, nullable = false)
    private String url;

    @Column(name = "fechaPublicacion", nullable = false)
    private java.sql.Date fechaPublicacion; //TOFO: JAVA SQL DATE!

    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", length = 4, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 4)
    private Integer idCiaUsuarioModi;

    @Column(name = "idTipoVideo")
    private Integer idTipoVideo;
}