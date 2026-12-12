package dao;

import model.*;
import model.enums.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class OrdenDao implements BaseDao<OrdenAtencion> {

    private static final String SQL_LISTAR =
            "SELECT o.codigo, o.mascota_id, o.tipo_servicio, o.estado, "
                    + "b.tipo_shampoo, b.tipo_secado, b.incluye_perfume, b.incluye_deslanado, "
                    + "l.acabado_una, l.metodo_cepillado, l.limpieza_oidos, l.limpieza_lagrimales, "
                    + "c.tipo_corte, c.nivel_enredos, c.largo_pelo_cm, c.accesorio "
                    + "FROM orden_atencion o "
                    + "LEFT JOIN bano b     ON b.codigo_orden = o.codigo "
                    + "LEFT JOIN limpieza l ON l.codigo_orden = o.codigo "
                    + "LEFT JOIN corte c    ON c.codigo_orden = o.codigo "
                    + "ORDER BY o.codigo";

    private static final String SQL_INSERTAR_ORDEN =
            "INSERT INTO orden_atencion (codigo, mascota_id, tipo_servicio, estado) VALUES (?, ?, ?, ?)";
    private static final String SQL_INSERTAR_BANO =
            "INSERT INTO bano (tipo_shampoo, tipo_secado, incluye_perfume, incluye_deslanado, codigo_orden) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_LIMPIEZA =
            "INSERT INTO limpieza (acabado_una, metodo_cepillado, limpieza_oidos, limpieza_lagrimales, codigo_orden) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_CORTE =
            "INSERT INTO corte (tipo_corte, nivel_enredos, largo_pelo_cm, accesorio, codigo_orden) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR_ORDEN =
            "UPDATE orden_atencion SET mascota_id = ?, estado = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_BANO =
            "UPDATE bano SET tipo_shampoo = ?, tipo_secado = ?, incluye_perfume = ?, incluye_deslanado = ? WHERE codigo_orden = ?";
    private static final String SQL_ACTUALIZAR_LIMPIEZA =
            "UPDATE limpieza SET acabado_una = ?, metodo_cepillado = ?, limpieza_oidos = ?, limpieza_lagrimales = ? WHERE codigo_orden = ?";
    private static final String SQL_ACTUALIZAR_CORTE =
            "UPDATE corte SET tipo_corte = ?, nivel_enredos = ?, largo_pelo_cm = ?, accesorio = ? WHERE codigo_orden = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM orden_atencion WHERE codigo = ?";

    private static final String SQL_SIGUIENTE_CODIGO =
            "SELECT CONCAT('PG-', LPAD(COALESCE(MAX(CAST(SUBSTRING(codigo, 4) AS UNSIGNED)), 0) + 1, 4, '0')) FROM orden_atencion";


    public List<OrdenAtencion> listar(Map<Integer, Mascota> mascotas) throws SQLException {
        List<OrdenAtencion> ordenes = new ArrayList<>();
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                String codigo = rs.getString("codigo");
                Mascota mascota = mascotas.get(rs.getInt("mascota_id"));


                OrdenAtencion orden = switch (rs.getString("tipo_servicio")) {
                    case "BANO" -> new Bano(codigo, mascota,
                            TipoShampoo.valueOf(rs.getString("tipo_shampoo")),
                            TipoSecado.valueOf(rs.getString("tipo_secado")),
                            rs.getBoolean("incluye_perfume"),
                            rs.getBoolean("incluye_deslanado"));
                    case "LIMPIEZA" -> new Limpieza(codigo, mascota,
                            AcabadoUna.valueOf(rs.getString("acabado_una")),
                            MetodoCepillado.valueOf(rs.getString("metodo_cepillado")),
                            rs.getBoolean("limpieza_oidos"),
                            rs.getBoolean("limpieza_lagrimales"));
                    case "CORTE" -> new Corte(codigo, mascota,
                            TipoCorte.valueOf(rs.getString("tipo_corte")),
                            NivelEnredos.valueOf(rs.getString("nivel_enredos")),
                            rs.getInt("largo_pelo_cm"),
                            Accesorio.valueOf(rs.getString("accesorio")));
                    default -> throw new SQLException("Tipo de servicio desconocido en la orden " + codigo + ".");
                };


                orden.setEstado(Estado.valueOf(rs.getString("estado")));
                ordenes.add(orden);
            }
        }
        return ordenes;
    }


    @Override
    public void guardar(OrdenAtencion orden) throws SQLException {
        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);   // inicia la transacción
            try {
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_ORDEN)) {
                    ps.setString(1, orden.getCodigo());
                    ps.setInt(2, orden.getMascota().getId());
                    ps.setString(3, tipoServicio(orden));
                    ps.setString(4, orden.getEstado().name());
                    ps.executeUpdate();
                }
                escribirSubtipo(con, orden, true);
                con.commit();            // las dos tablas quedaron bien: se confirma
            } catch (SQLException e) {
                con.rollback();          // algo falló: se deshace TODO
                throw e;
            }
        }
    }



    @Override
    public void actualizar(OrdenAtencion orden) throws SQLException {
        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_ORDEN)) {
                    ps.setInt(1, orden.getMascota().getId());
                    ps.setString(2, orden.getEstado().name());
                    ps.setString(3, orden.getCodigo());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No existe una orden con código " + orden.getCodigo() + ".");
                    }
                }
                escribirSubtipo(con, orden, false);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }


    @Override
    public void eliminar(OrdenAtencion orden) throws SQLException {
        try (
                Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)
        ) {
            ps.setString(1, orden.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe una orden con código " + orden.getCodigo() + ".");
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


    private String tipoServicio(OrdenAtencion orden) {
        if (orden instanceof Bano) return "BANO";
        if (orden instanceof Limpieza) return "LIMPIEZA";
        return "CORTE";
    }


    private void escribirSubtipo(Connection con, OrdenAtencion orden, boolean esNueva) throws SQLException {
        if (orden instanceof Bano b) {
            try (PreparedStatement ps = con.prepareStatement(esNueva ? SQL_INSERTAR_BANO : SQL_ACTUALIZAR_BANO)) {
                ps.setString(1, b.getTipoShampoo().name());
                ps.setString(2, b.getTipoSecado().name());
                ps.setBoolean(3, b.isIncluyePerfume());
                ps.setBoolean(4, b.isIncluyeDeslanado());
                ps.setString(5, b.getCodigo());
                ps.executeUpdate();
            }
        } else if (orden instanceof Limpieza l) {
            try (PreparedStatement ps = con.prepareStatement(esNueva ? SQL_INSERTAR_LIMPIEZA : SQL_ACTUALIZAR_LIMPIEZA)) {
                ps.setString(1, l.getAcabadoUna().name());
                ps.setString(2, l.getMetodoCepillado().name());
                ps.setBoolean(3, l.isLimpiezaOidos());
                ps.setBoolean(4, l.isLimpiezaLagrimales());
                ps.setString(5, l.getCodigo());
                ps.executeUpdate();
            }
        } else if (orden instanceof Corte c) {
            try (PreparedStatement ps = con.prepareStatement(esNueva ? SQL_INSERTAR_CORTE : SQL_ACTUALIZAR_CORTE)) {
                ps.setString(1, c.getTipoCorte().name());
                ps.setString(2, c.getNivelEnredos().name());
                ps.setInt(3, c.getLargoPeloCm());
                ps.setString(4, c.getAccesorio().name());
                ps.setString(5, c.getCodigo());
                ps.executeUpdate();
            }
        }
    }
}