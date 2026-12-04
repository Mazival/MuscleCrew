package cl.musclecrew.repository;

import cl.musclecrew.conexion.ConexionBD;
import cl.musclecrew.model.Socio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SocioRepository {

    public List<Socio> obtenerTodos() throws SQLException {
        List<Socio> socios = new ArrayList<>();
        String sql = "SELECT * FROM socio";

        try (Connection cnx = ConexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                socios.add(new Socio(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                ));
            }
        }
        return socios;
    }
}