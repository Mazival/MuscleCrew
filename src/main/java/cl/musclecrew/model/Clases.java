package cl.musclecrew.model;


import java.util.Arrays;
import java.util.List;

public class Clases extends Membresia implements IRenovable {
    public static final String TIPO = "Plan Clases Grupales";
    public static final List<String> DISCIPLINAS_VALIDAS = Arrays.asList("Spinning", "Funcional", "Yoga", "Zumba");

    private int clasesSemanales;
    private String disciplinaPrincipal;

    public Clases(String codigo, int fechaInicio, int duracionMeses, Socio socio,
                           int clasesSemanales, String disciplinaPrincipal){
        super(codigo, fechaInicio, duracionMeses, socio);
        setClasesSemanales(clasesSemanales);
        setDisciplinaPrincipal(disciplinaPrincipal);
    }

    @Override
    public double calcularCostoMensual() {
        double total = 20000 + (clasesSemanales * 3500);
        if ("Funcional".equals(disciplinaPrincipal)) total += 3000;
        return total;
    }

    @Override
    public double calcularCostoRenovacion() {
        double base = calcularCostoMensual();
        return (getDuracionMeses() >= 6) ? base * 0.90 : base;
    }

    @Override
    public String getTipoMembresia() {
        return "Plan Clases Grupales";
    }

    public int getClasesSemanales() { return clasesSemanales; }
    public void setClasesSemanales(int clasesSemanales) throws IllegalArgumentException {
        if (clasesSemanales < 2 || clasesSemanales > 7) {
            throw new IllegalArgumentException("Las clases semanales deben estar entre 2 y 7.");
        }
        this.clasesSemanales = clasesSemanales;
    }

    public String getDisciplinaPrincipal() { return disciplinaPrincipal; }
    public void setDisciplinaPrincipal(String disciplinaPrincipal) throws IllegalArgumentException {
        if (!DISCIPLINAS_VALIDAS.contains(disciplinaPrincipal)) {
            throw new IllegalArgumentException("Disciplina inválida. Opciones: " + DISCIPLINAS_VALIDAS);
        }
        this.disciplinaPrincipal = disciplinaPrincipal;

    }
}
