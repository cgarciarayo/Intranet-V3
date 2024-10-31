package es.futurespace.intranet.entity.comunicacion;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

/**
 * The type Cm documentos.
 */
@Entity
@Table(name = "CM_DOCUMENTOS")
@Data
public class CmDocumentos {

    @Id
    @Column(name = "idDocumento", length = 5, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idDocumento;

    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "idOficina", length = 2, nullable = false)
    private Integer idOficina;

    @Column(name = "url", length = 200, nullable = false)
    private String url;

    @Column(name = "fechaPublicacion", nullable = false)
    private java.sql.Date fechaPublicacion;

    @Column(name = "fechaAlta", nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", length = 4, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi", insertable = false)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 4)
    private Integer idCiaUsuarioModi;

    @ManyToOne
    @JoinColumn(name = "idOficina", nullable = false,
            referencedColumnName = "idOficina", insertable = false, updatable = false)
    private CtOficinas oficinas;
}
