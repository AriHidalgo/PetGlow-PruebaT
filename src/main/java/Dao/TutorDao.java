package dao;

import model.Tutor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TutorDao implements BaseDao<Tutor> {

    private static final String SQL_LISTAR =
            "SELECT codigo, nombre_completo, telefono FROM tutor ORDER BY codigo";
    private static final String SQL_INSERTAR =
            "INSERT INTO tutor (codigo, nombre_completo, telefono) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE tutor SET nombre_completo = ?, telefono = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM tutor WHERE codigo = ?";
    private static final String SQL_SIGUIENTE_CODIGO =
            "SELECT CONCAT('T-', LPAD(COALESCE(MAX(CAST(SUBSTRING(codigo, 3) AS UNSIGNED)), 0) + 1, 3, '0')) FROM tutor";

    public List<Tutor> listar() throws SQLException {
        List<Tutor> tutores = new ArrayList<>();
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                tutores.add(new Tutor(
                        rs.getString("codigo"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")));
            }
        }
        return tutores;
    }
    @Override
    public void guardar(Tutor tutor) throws SQLException {
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)
        ) {
            ps.setString(1, tutor.getCodigo());
            ps.setString(2, tutor.getNombre());
            ps.setString(3, tutor.getTelefono());
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Tutor tutor) throws SQLException {
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)
        ) {
            ps.setString(1, tutor.getNombre());
            ps.setString(2, tutor.getTelefono());
            ps.setString(3, tutor.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe un tutor con código " + tutor.getCodigo() + ".");
            }
        }
    }

    @Override
    public void eliminar(Tutor tutor) throws SQLException {
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)
        ) {
            ps.setString(1, tutor.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe un tutor con código " + tutor.getCodigo() + ".");
            }
        }
    }

    public String siguienteCodigo() throws SQLException {
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_SIGUIENTE_CODIGO);
                ResultSet rs = ps.executeQuery()
        ) {
            rs.next();
            return rs.getString(1);
        }
    }
}
