package cl.musclecrew.model;

public class Socio {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Socio(String rut, String nombreCompleto, String telefono, String correo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() { return rut; }
    public void setRut(String rut) throws IllegalArgumentException {
        if (rut == null || !rut.matches("^[0-9]{7,8}-[0-9kK]$")) {
            throw new IllegalArgumentException("El RUT debe tener formato válido (ej: 12345678-9).");
        }
        this.rut = rut.toUpperCase();
    }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) throws IllegalArgumentException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del socio es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) throws IllegalArgumentException {
        if (telefono == null || !telefono.matches("^[0-9]{9}$")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono;
    }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) throws IllegalArgumentException {
        if (correo == null || !correo.contains("@") || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar un correo electrónico válido.");
        }
        this.correo = correo.trim();
    }
    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }

}
