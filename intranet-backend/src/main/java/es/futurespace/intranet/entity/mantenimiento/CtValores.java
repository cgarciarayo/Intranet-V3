package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_VALORES")
public class CtValores {


    @Id
    @Column(name = "idValores", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idValores;


    @Column(name = "tipo", length = 3, nullable = false)
    @Type(type = "integer")
    private Integer tipo;

    @Column(name = "descripcion", length = 500, nullable = false)
    @Type(type = "string")
    private String descripcion;

    @Column(name = "clave", length = 50, nullable = false)
    @Type(type = "string")
    private String clave;

    @Column(name = "valor", length = 10, nullable = false)
    @Type(type = "integer")
    private Integer valor;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaAlta", nullable = false)
    private Date fechaAlta = new Date(System.currentTimeMillis());

    @Column(name="idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaModificacion")
    private Date fechaModificacion;

    @Column(name="idCiausuarioModificacion")
    private Integer idCiaUsuarioModificacion;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaBaja")
    private Date fechaBaja;

    @Column(name="idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    public CtValores() {
    }

    public CtValores(Integer idValores, Integer tipo, String descripcion, String clave, Integer valor,
                     Date fechaAlta, Integer idCiaUsuarioAlta,
                     Date fechaModificacion, Integer idCiaUsuarioModificacion,
                     Date fechaBaja, Integer idCiaUsuarioBaja) {
        this.idValores = idValores;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.clave = clave;
        this.valor = valor;
        this.fechaAlta = fechaAlta;
        this.fechaModificacion=fechaModificacion;
        this.fechaBaja=fechaBaja;
        this.idCiaUsuarioAlta =idCiaUsuarioAlta;
        this.idCiaUsuarioModificacion =idCiaUsuarioModificacion;
        this.idCiaUsuarioBaja =idCiaUsuarioBaja;
    }

    public Integer getIdValores() {
        return idValores;
    }

    public void setIdValores(Integer idValores) {
        this.idValores = idValores;
    }

    public Integer getTipo() {
        return tipo;
    }

    public void setTipo(Integer tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public Integer getValor() {
        return valor;
    }

    public void setValor(Integer valor) {
        this.valor = valor;
    }

    /**
     * Devuelve la fecha de alta del tipo cliente
     * @return devuelve la fecha de alta de tipo cliente que se genera al dar de alta un tipo cliente en la base de datos
     */

    public Date getFechaAltaAlta() {
        return fechaAlta;
    }

    /**
     * Modificar la fecha de alta
     * @param fechaAlta Date con la nueva fecha de alta que queremos generar
     */

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    /**
     * Devuelve el usuario de alta del tipo cleinte
     * @return Integer con el dientificador de usuario que da de alta un tipo cliente
     */

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    /**
     * Modifica el usuario que da de alta un tipo cliente
     * @param idCiaUsuarioAlta Integer con el idCia del usuario que queremos modificar
     */

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    /**
     * Devuelve la fecha de moficiación del tipo usuario
     * @return Date con la fecha de modificación de un tipo cliente que se genera en la BDD
     */

    public Date getFechaModificacion() {
        return fechaModificacion;
    }

    /**
     * Modifica la fecha de modificación de un tipo cliente
     * @param fechaModificacion Date con la nueva fecha de modificación
     */
    public void setFechaModificacion(Date fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    /**
     * Devuelve el usuario que ha realizado al modificación de un tipo cliente
     * @return Integer con el identificador del usuario que ha modificado un tipo cliente
     */
    public Integer getIdCiaUsuarioModificacion() {
        return idCiaUsuarioModificacion;
    }

    /**
     * Modifica el usuario que ha modificado un tipo cliente
     * @param idCiaUsuarioModificacion Integer con el nuevo usuario que ha modificado un tipo cliente
     */
    public void setIdCiaUsuarioModificacion(Integer idCiaUsuarioModificacion) {
        this.idCiaUsuarioModificacion = idCiaUsuarioModificacion;
    }

    /**
     * Devuelve la fecha de baja de un tipo cliente
     * @return Date generado en el back con la fecha de baja de un tipo cliente
     */

    public Date getFechaBaja() {
        return fechaBaja;
    }

    /**
     * Modifica la fehca de baja de un tipo cliente
     * @param fechaBaja Date con la nueva fecha de baja de un tipo cliente
     */

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    /**
     * Devuelve el usuario que da de baja un tipo cliente
     * @return integer con el identificador dle ususario que da de baja un tipo cliente.
     */

    public Integer getIdCiaUsuarioBaja() {
        return idCiaUsuarioBaja;
    }

    /**
     * Modifica el usuario que da de baja un tipo cliente
     * @param idCiaUsuarioBaja Integer con el usuario que da de baja un tipo cliente
     */

    public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((descripcion == null) ? 0 : descripcion.hashCode());
        result = prime * result + ((tipo == null) ? 0 : tipo.hashCode());
        result = prime * result + ((clave == null) ? 0 : clave.hashCode());
        result = prime * result + ((valor == null) ? 0 : valor.hashCode());
        result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
        result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
        result = prime * result + ((fechaModificacion == null) ? 0 : fechaModificacion.hashCode());
        result = prime * result + ((idValores == null) ? 0 : idValores.hashCode());
        result = prime * result + ((idCiaUsuarioAlta== null) ? 0 : idCiaUsuarioAlta.hashCode());
        result = prime * result + ((idCiaUsuarioModificacion == null) ? 0 : idCiaUsuarioModificacion.hashCode());
        result = prime * result + ((idCiaUsuarioBaja == null) ? 0 : idCiaUsuarioBaja.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        CtValores other = (CtValores) obj;
        if (descripcion == null) {
            if (other.descripcion != null)
                return false;
        } else if (!descripcion.equals(other.descripcion))
            return false;
        if (tipo == null) {
            if (other.tipo != null)
                return false;
        } else if (!tipo.equals(other.tipo))
            return false;
        if (clave == null) {
            if (other.clave != null)
                return false;
        } else if (!clave.equals(other.clave))
            return false;
        if (valor == null) {
            if (other.valor != null)
                return false;
        } else if (!valor.equals(other.valor))
            return false;
        if (fechaBaja == null) {
            if (other.fechaBaja != null)
                return false;
        } else if (!fechaBaja.equals(other.fechaBaja))
            return false;
        if (fechaAlta == null) {
            if (other.fechaAlta != null)
                return false;
        } else if (!fechaAlta.equals(other.fechaAlta))
            return false;
        if (fechaModificacion == null) {
            if (other.fechaModificacion != null)
                return false;
        } else if (!fechaModificacion.equals(other.fechaModificacion))
            return false;
        if (idValores == null) {
            if (other.idValores != null)
                return false;
        } else if (!idValores.equals(other.idValores))
            return false;
        if (idCiaUsuarioAlta == null) {
            if (other.idCiaUsuarioAlta != null)
                return false;
        } else if (!idCiaUsuarioAlta.equals(other.idCiaUsuarioAlta))
            return false;
        if (idCiaUsuarioModificacion == null) {
            if (other.idCiaUsuarioModificacion != null)
                return false;
        } else if (!idCiaUsuarioModificacion.equals(other.idCiaUsuarioModificacion))
            return false;
        if(idCiaUsuarioBaja==null){
            if(other.idCiaUsuarioBaja !=null )
                return false;
        }else if(!idCiaUsuarioBaja.equals(other.idCiaUsuarioBaja))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "Valores [id=" + idValores + ", descripcion=" + descripcion + "clave=" + clave +
                ",tipo=" + tipo + "valor=" + valor + ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta + ", fechaModificacion=" + fechaModificacion +
                ", idCiaUsuarioModificacion=" + idCiaUsuarioModificacion + ", fechaBaja=" + fechaBaja +
                ",idCiaUsuarioBaja=" + idCiaUsuarioBaja+"]";
    }

}
