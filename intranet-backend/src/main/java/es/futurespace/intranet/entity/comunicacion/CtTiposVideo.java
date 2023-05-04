package es.futurespace.intranet.entity.comunicacion;

import lombok.Data;

import javax.persistence.*;

@Entity
@Table(name = "CT_TIPOS_VIDEO")
@Data
public class CtTiposVideo {

    @Id
    @Column(name = "idTipoVideo", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoVideo;

    @Column(name = "nombre", length = 50, nullable = false)
    private String nombre; //TODO: Not nullable en bbdd
}