package cl.musclecrew.model;

import java.util.Arrays;
import java.util.List;

public class Personalizada extends Membresia{
    public static final String TIPO = "Plan Personalizado";
    public static final List<String> OBJETIVOS_VALIDOS = Arrays.asList(
            "Hipertrofia", "Pérdida de peso", "Acondicionamiento", "Rehabilitación"
    );

    private int sesionesMensuales;
    private String objetivoEntrenamiento;

    public Personalizada(String codigo, int fechaInicio, int duracionMeses, Socio socio,
                                  int sesionesMensuales, String objetivoEntrenamiento)  {
        super(codigo, fechaInicio, duracionMeses, socio);
        setSesionesMensuales(sesionesMensuales);
        setObjetivoEntrenamiento(objetivoEntrenamiento);
    }

    @Override
    public double calcularCostoMensual() {
        double total = 40000 + (sesionesMensuales * 6000);
        if ("Rehabilitación".equals(objetivoEntrenamiento)) total -= 5000;
        return total;
    }

    @Override
    public String getTipoMembresia() {
        return "Plan Personalizado";
    }

    public int getSesionesMensuales() { return sesionesMensuales; }
    public void setSesionesMensuales(int sesionesMensuales) throws IllegalArgumentException {
        if (sesionesMensuales < 4 || sesionesMensuales > 20) {
            throw new IllegalArgumentException("Las sesiones mensuales deben estar entre 4 y 20.");
        }
        this.sesionesMensuales = sesionesMensuales;
    }

    public String getObjetivoEntrenamiento() { return objetivoEntrenamiento; }
    public void setObjetivoEntrenamiento(String objetivoEntrenamiento) throws IllegalArgumentException {
        if (!OBJETIVOS_VALIDOS.contains(objetivoEntrenamiento)) {
            throw new IllegalArgumentException("Objetivo inválido. Opciones: " + OBJETIVOS_VALIDOS);
        }
        this.objetivoEntrenamiento = objetivoEntrenamiento;
    }

}
