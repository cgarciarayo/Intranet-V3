package es.futurespace.intranet.entity.proyectos;

import lombok.Data;

import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;

@Embeddable
@Data
public class RtOfertasPk implements Serializable {

    private int idProyecto;

    private int idTipoCal;

    private Date mes;
}
