package cl.musclecrew.repository;

import cl.musclecrew.conexion.ConexionBD;
import cl.musclecrew.model.*;

import cl.musclecrew.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MembresiaRepository {

    public List<Membresia> obtenerTodos() throws SQLException {
        List<Membresia> lista = new ArrayList<>();
        String sql = "SELECT m.*, s.nombre_completo, s.telefono, s.correo " +
                "FROM membresia m INNER JOIN socio s ON m.rut_socio = s.rut";

        try (Connection cnx = ConexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Socio socio = new Socio(
                        rs.getString("rut_socio"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                String codigo = rs.getString("codigo");
                int idTipo = rs.getInt("id_tipo");
                int fechaInicio = rs.getInt("fecha_inicio");
                int duracion = rs.getInt("duracion_meses");

                Membresia m = switch (idTipo) {
                    case 1 -> new Sala(
                            codigo, fechaInicio, duracion, socio,
                            rs.getString("horario_acceso"),
                            rs.getBoolean("eval_fisica")
                    );
                    case 2 -> new Clases(
                            codigo, fechaInicio, duracion, socio,
                            rs.getInt("clases_semanales"),
                            rs.getString("disciplina_principal")
                    );
                    case 3 -> new Personalizada(
                            codigo, fechaInicio, duracion, socio,
                            rs.getInt("sesiones_mensuales"),
                            rs.getString("objetivo_entrenamiento")
                    );
                    default -> throw new SQLException("Tipo de membresía desconocido en BD: " + idTipo);

                };
                lista.add(m);
            }
        }
        return lista;
    }

    public void insertar(Membresia membresia) throws SQLException {
        String sql = "INSERT INTO membresia " +
                "(codigo, id_tipo, rut_socio, fecha_inicio, duracion_meses, " +
                "horario_acceso, eval_fisica, clases_semanales, disciplina_principal, " +
                "sesiones_mensuales, objetivo_entrenamiento, costo_mensual) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, membresia.getCodigo());
            ps.setString(3, membresia.getSocio().getRut());
            ps.setInt(4, membresia.getFechaInicio());
            ps.setInt(5, membresia.getDuracionMeses());

            if (membresia instanceof Sala sala) {
                ps.setInt(2, 1);
                ps.setString(6, sala.getHorarioAcceso());
                ps.setBoolean(7, sala.isEvaluacionFisica());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);

            } else if (membresia instanceof Clases clases) {
                ps.setInt(2, 2);
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.BOOLEAN);
                ps.setInt(8, clases.getClasesSemanales());
                ps.setString(9, clases.getDisciplinaPrincipal());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);

            } else if (membresia instanceof Personalizada pers) {
                ps.setInt(2, 3);
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.BOOLEAN);
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, pers.getSesionesMensuales());
                ps.setString(11, pers.getObjetivoEntrenamiento());

            } else {
                throw new IllegalArgumentException("Tipo de membresía no soportado.");
            }

            ps.setDouble(12, membresia.calcularCostoMensual());
            ps.executeUpdate();
        }
    }

    public void actualizar(Membresia membresia) throws SQLException {
        String sql = "UPDATE membresia SET " +
                "rut_socio = ?, fecha_inicio = ?, duracion_meses = ?, " +
                "horario_acceso = ?, eval_fisica = ?, clases_semanales = ?, " +
                "disciplina_principal = ?, sesiones_mensuales = ?, objetivo_entrenamiento = ?, " +
                "costo_mensual = ? " +
                "WHERE codigo = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, membresia.getSocio().getRut());
            ps.setInt(2, membresia.getFechaInicio());
            ps.setInt(3, membresia.getDuracionMeses());

            if (membresia instanceof Sala sala) {
                ps.setString(4, sala.getHorarioAcceso());
                ps.setBoolean(5, sala.isEvaluacionFisica());
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);

            } else if (membresia instanceof Clases clases) {
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.BOOLEAN);
                ps.setInt(6, clases.getClasesSemanales());
                ps.setString(7, clases.getDisciplinaPrincipal());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);

            } else if (membresia instanceof Personalizada pers) {
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.BOOLEAN);
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setInt(8, pers.getSesionesMensuales());
                ps.setString(9, pers.getObjetivoEntrenamiento());

            } else {
                throw new IllegalArgumentException("Tipo de membresia no soportado.");
            }

            ps.setDouble(10, membresia.calcularCostoMensual());
            ps.setString(11, membresia.getCodigo());

            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM membresia WHERE codigo = ?";
        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }
}