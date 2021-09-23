package es.futurespace.intranet.entity.fichajes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name ="AC_TARJETAS")
public class AcTarjetas {

        @Id
        @Column(name = "idTarjeta")
        @GeneratedValue(strategy=GenerationType.IDENTITY)
        private Integer idTarjeta;


        @Type(type = "string")
        @Column(name = "tarjeta", length = 50, nullable = false)
        private String tarjeta;

        @Column(name = "idCiaEmpleado")
        @GeneratedValue(strategy=GenerationType.IDENTITY)
        private Integer idCiaEmpleado;

        @Column(name = "idUsuario")
        @GeneratedValue(strategy=GenerationType.IDENTITY)
        private Integer idUsuario;

        @Type(type = "string")
        @Column(name = "tipoTarjeta", length = 50, nullable = false)
        private String tipoTarjeta;

        @Type(type = "string")
        @Column(name = "descripcion", length = 100, nullable = false)
        private String descripcion;

        @Column(name = "accesoCPD")
        private boolean accesoCPD;

        @Column(name = "accesoAlmacen")
        private boolean accesoAlmacen;

        @Type(type = "string")
        @Column(name = "procedencia", length = 15, nullable = false)
        private String procedencia;

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "fechaAltaTarjeta")
        private Date fechaAltaTarjeta;

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "fechaBajaTarjeta")
        private Date fechaBajaTarjeta;

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name="fechaAlta")
        private Date fechaAlta;

        @Type(type="integer")
        @Column(name="idCiaUsuarioAlta", length = 11, nullable = false)
        private Integer idCiaUsuarioAlta;

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name="fechaModi")
        private Date fechaModi;

        @Type(type="integer")
        @Column(name="idCiaUsuarioModi", length = 11)
        private Integer idCiaUsuarioModi;

        public String getTarjeta() {
                return tarjeta;
        }

        public void setTarjeta(String tarjeta) {
                this.tarjeta = tarjeta;
        }

        public Integer getIdCiaEmpleado() {
                return idCiaEmpleado;
        }

        public void setIdCiaEmpleado(Integer idCiaEmpleado) {
                this.idCiaEmpleado = idCiaEmpleado;
        }

        public Integer getIdUsuario() {
                return idUsuario;
        }

        public void setIdUsuario(Integer idUsuario) {
                this.idUsuario = idUsuario;
        }

        public String getTipoTarjeta() {
                return tipoTarjeta;
        }

        public void setTipoTarjeta(String tipoTarjeta) {
                this.tipoTarjeta = tipoTarjeta;
        }

        public String getDescripcion() {
                return descripcion;
        }

        public Integer getIdTarjeta() { return idTarjeta; }

        public void setIdTarjeta(Integer idTarjeta) { this.idTarjeta = idTarjeta; }

        public Date getFechaAltaTarjeta() { return fechaAltaTarjeta; }

        public void setFechaAltaTarjeta(Date fechaAltaTarjeta) { this.fechaAltaTarjeta = fechaAltaTarjeta; }

        public Date getFechaBajaTarjeta() { return fechaBajaTarjeta; }

        public void setFechaBajaTarjeta(Date fechaBajaTarjeta) { this.fechaBajaTarjeta = fechaBajaTarjeta; }

        public void setDescripcion(String descripcion) {
                this.descripcion = descripcion;
        }

        public String getProcedencia() {
                return procedencia;
        }

        public void setProcedencia(String procedencia) {
                this.procedencia = procedencia;
        }

        public Date getFechaAlta() {
                return fechaAlta;
        }

        public void setFechaAlta(Date fechaAlta) {
                this.fechaAlta = fechaAlta;
        }

        public Integer getIdCiaUsuarioAlta() {
                return idCiaUsuarioAlta;
        }

        public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
                this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        }

        public Date getFechaModi() {
                return fechaModi;
        }

        public void setFechaModi(Date fechaModi) {
                this.fechaModi = fechaModi;
        }

        public Integer getIdCiaUsuarioModi() {
                return idCiaUsuarioModi;
        }

        public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
                this.idCiaUsuarioModi = idCiaUsuarioModi;
        }


        public boolean getAccesoCPD() {
                return accesoCPD;
        }

        public void setAccesoCPD(boolean accesoCPD) {
                this.accesoCPD = accesoCPD;
        }

        public boolean getAccesoAlmacen() {
                return accesoAlmacen;
        }

        public void setAccesoAlmacen(boolean accesoAlmacen) {
                this.accesoAlmacen = accesoAlmacen;
        }


        @Override
        public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                AcTarjetas that = (AcTarjetas) o;
                return Objects.equals(idTarjeta, that.idTarjeta) && Objects.equals(tarjeta, that.tarjeta) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(idUsuario, that.idUsuario) && Objects.equals(tipoTarjeta, that.tipoTarjeta) && Objects.equals(descripcion, that.descripcion) && Objects.equals(accesoCPD, that.accesoCPD) && Objects.equals(accesoAlmacen, that.accesoAlmacen) && Objects.equals(procedencia, that.procedencia) && Objects.equals(fechaAltaTarjeta, that.fechaAltaTarjeta) && Objects.equals(fechaBajaTarjeta, that.fechaBajaTarjeta) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
        }

        @Override
        public int hashCode() {
                return Objects.hash(idTarjeta, tarjeta, idCiaEmpleado, idUsuario, tipoTarjeta, descripcion, accesoCPD, accesoAlmacen, procedencia, fechaAltaTarjeta, fechaBajaTarjeta, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi);
        }

        @Override
        public String toString() {
                return "AcTarjetas{" +
                        "idTarjeta=" + idTarjeta +
                        ", tarjeta='" + tarjeta + '\'' +
                        ", idCiaEmpleado=" + idCiaEmpleado +
                        ", idUsuario=" + idUsuario +
                        ", tipoTarjeta='" + tipoTarjeta + '\'' +
                        ", descripcion='" + descripcion + '\'' +
                        ", accesoCPD=" + accesoCPD +
                        ", accesoAlmacen=" + accesoAlmacen +
                        ", procedencia='" + procedencia + '\'' +
                        ", fechaAltaTarjeta=" + fechaAltaTarjeta +
                        ", fechaBajaTarjeta=" + fechaBajaTarjeta +
                        ", fechaAlta=" + fechaAlta +
                        ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                        ", fechaModi=" + fechaModi +
                        ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                        '}';
        }
}
