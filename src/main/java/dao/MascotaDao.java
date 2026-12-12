package dao;

import model.Mascota;
import model.Tutor;
import model.enums.Tamano;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MascotaDao implements BaseDao<Mascota> {

    private static final String SQL_LISTAR =
            "SELECT id, nombre, raza, tamano, edad_anios, condicion_salud, requiere_cuidado, tutor_codigo "
                    + "FROM mascota ORDER BY nombre";
    private static final String SQL_INSERTAR =
            "INSERT INTO mascota (nombre, raza, tamano, edad_anios, condicion_salud, requiere_cuidado, tutor_codigo) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE mascota SET nombre = ?, raza = ?, tamano = ?, edad_anios = ?, condicion_salud = ?, "
                    + "requiere_cuidado = ?, tutor_codigo = ? WHERE id = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM mascota WHERE id = ?";


    public List<Mascota> listar(Map<String, Tutor> tutores) throws SQLException {
        List<Mascota> mascotas = new ArrayList<>();
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Tutor tutor = tutores.get(rs.getString("tutor_codigo"));
                Mascota mascota = new Mascota(
                        rs.getString("nombre"),
                        rs.getString("raza"),
                        Tamano.valueOf(rs.getString("tamano")),
                        rs.getInt("edad_anios"),
                        rs.getString("condicion_salud"),
                        rs.getBoolean("requiere_cuidado"),
                        tutor);
                mascota.setId(rs.getInt("id"));
                mascotas.add(mascota);
            }
        }
        return mascotas;
    }

    @Override
    public void guardar(Mascota mascota) throws SQLException {
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)
        ) {
            cargarParametros(ps, mascota);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    mascota.setId(claves.getInt(1));
                }
            }
        }
    }

    @Override
    public void actualizar(Mascota mascota) throws SQLException {
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)
        ) {
            cargarParametros(ps, mascota);
            ps.setInt(8, mascota.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe una mascota con id " + mascota.getId() + ".");
            }
        }
    }


    @Override
    public void eliminar(Mascota mascota) throws SQLException {
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)
        ) {
            ps.setInt(1, mascota.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe una mascota con id " + mascota.getId() + ".");
            }
        }
    }

    private void cargarParametros(PreparedStatement ps, Mascota mascota) throws SQLException {
        ps.setString(1, mascota.getNombreMascota());
        ps.setString(2, mascota.getRaza());
        ps.setString(3, mascota.getTamano().name());
        ps.setInt(4, mascota.getEdadAnios());
        ps.setString(5, mascota.getCondicionSalud());
        ps.setBoolean(6, mascota.isRequiereCuidado());
        ps.setString(7, mascota.getTutor().getCodigo());
    }
}
