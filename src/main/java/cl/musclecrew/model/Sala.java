package cl.musclecrew.model;

import java.util.Arrays;
import java.util.List;

public class Sala extends Membresia implements IRenovable{
    public static final String TIPO = "Plan Sala";
    public static final List<String> HORARIOS_VALIDOS = Arrays.asList("Full Day", "Horario Valle");
    private String horarioAcceso;
    private boolean evaluacionFisica;

    public Sala(String codigo, int fechaInicio, int duracionMeses, Socio socio,
                         String horarioAcceso, boolean evaluacionFisica) {
        super(codigo, fechaInicio, duracionMeses, socio);
        setHorarioAcceso(horarioAcceso);
        setIncluyeEvaluacionFisica(evaluacionFisica);
    }

    public String getHorarioAcceso() {
        return horarioAcceso;
    }

    public void setHorarioAcceso(String horarioAcceso) {
        this.horarioAcceso = horarioAcceso;
    }

    public boolean isEvaluacionFisica() {
        return evaluacionFisica;
    }

    public void setIncluyeEvaluacionFisica(boolean evaluacionFisica) {
        this.evaluacionFisica = evaluacionFisica;
    }


    @Override
    public double calcularCostoMensual() {
        double total = 25000;
        if ("Full Day".equals(horarioAcceso)) total += 7000;
        if (evaluacionFisica) total += 5000;
        return total;
    }

    @Override
    public String getTipoMembresia(){
        return "Membresía Sala";
    }

    @Override
    public double calcularCostoRenovacion() {
        double base = calcularCostoMensual();
        return (getDuracionMeses() >= 6) ? base * 0.90 : base;
    }
}
