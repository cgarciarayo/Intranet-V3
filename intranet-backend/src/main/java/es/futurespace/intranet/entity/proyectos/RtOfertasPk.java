package es.futurespace.intranet.entity.proyectos;

import lombok.Data;

import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Data
@Embeddable
public class RtOfertasPk implements Serializable {

    private int idProyecto;

    private int idTipoCal;

    private Date mes;

    public RtOfertasPk(){}

    public RtOfertasPk(int idProyecto, int idTipoCal, Date mes){


        this.idProyecto = idProyecto;
        this.idTipoCal = idTipoCal;
        this.mes = mes;

    }
}
