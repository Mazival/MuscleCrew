package cl.musclecrew.model;

public abstract class Membresia {
    private String codigo;
    private int fechaInicio;
    private int duracionMeses;
    private Socio socio;


    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    public Membresia(String codigo, int fechaInicio, int duracionMeses, Socio socio) {
        setCodigo(codigo);
        setFechaInicio(fechaInicio);
        setDuracionMeses(duracionMeses);
        setSocio(socio);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede ser nulo ni vacío.");
        }
        this.codigo = codigo.trim();
    }

    public int getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(int fechaInicio) {
        if (fechaInicio < 1 || fechaInicio > 12){
            throw new IllegalArgumentException("La fecha de inicio no puede ser menor a 1 ni mayor a 12");
        }
        this.fechaInicio = fechaInicio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        if (duracionMeses < 1 || duracionMeses > 12){
            throw new IllegalArgumentException("La fecha de inicio no puede ser menor a 1 ni mayor a 12");
        }

        this.duracionMeses = duracionMeses;
    }

    public Socio getSocio() {
        return socio;
    }


    public abstract double calcularCostoMensual();

    public abstract String getTipoMembresia();
}
