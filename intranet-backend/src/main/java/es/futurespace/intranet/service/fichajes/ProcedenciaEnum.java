package es.futurespace.intranet.service.fichajes;

public enum ProcedenciaEnum {
    FICHAJE_ONLINE("Fichaje Online", 0),
    MADRID("Madrid", 1),
    CUENCA("Cuenca", 2);
    private int idProcedencia;
    private String nombre;

    ProcedenciaEnum(String nombre, int idProcedencia) {
        this.idProcedencia = idProcedencia;
        this.nombre = nombre;
    }

    public int getIdProcedencia() {
        return idProcedencia;
    }

    public void setIdProcedencia(int idProcedencia) {
        this.idProcedencia = idProcedencia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public static String getNombreByIdProcedencia(int idProcedencia){
        for(ProcedenciaEnum procedenciaEnum : ProcedenciaEnum.values()){
            if(procedenciaEnum.getIdProcedencia() == idProcedencia)
                return procedenciaEnum.getNombre();
        }
        return null;
    }
}
