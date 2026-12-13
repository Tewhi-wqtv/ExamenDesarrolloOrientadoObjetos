package cl.duoc.pcmarketfx.dao;

import cl.duoc.pcmarketfx.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO {
    private String generarId(Connection conexion) throws SQLException {
        String sqlActualizar = "UPDATE correlativo SET ultimo_numero = ultimo_numero + 1 WHERE prefijo = 'PROV'";
        String sqlConsultar = "SELECT ultimo_numero FROM correlativo WHERE prefijo = 'PROV'";

        try (PreparedStatement psActualizar = conexion.prepareStatement(sqlActualizar);
             PreparedStatement psConsultar = conexion.prepareStatement(sqlConsultar)) {

            psActualizar.executeUpdate();

            try (ResultSet rs = psConsultar.executeQuery()) {
                if (rs.next()) {
                    int numero = rs.getInt("ultimo_numero");
                    return String.format("%04d", numero);
                }
            }
        }
        throw new SQLException("No se encontró el correlativo PROV");
    }


    public Proveedor insertar(String nombreComercial, String correo, String telefono,
                              String rut, String direccion, String descripcion) throws SQLException {
        String sql = "INSERT INTO proveedor (id_proveedor, nombre_comercial, correo, telefono, rut, direccion, descripcion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conexion = Conexion.obtenerConexion();
        try {
            conexion.setAutoCommit(false);

            String id = generarId(conexion);
            Proveedor proveedor = new Proveedor(id, nombreComercial, correo, telefono, rut, direccion, descripcion);

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, proveedor.getIdProveedor());
                ps.setString(2, proveedor.getNombreComercial());
                ps.setString(3, proveedor.getCorreo());
                ps.setString(4, proveedor.getTelefono());
                ps.setString(5, proveedor.getRut());
                ps.setString(6, proveedor.getDireccion());
                ps.setString(7, proveedor.getDescripcion());
                ps.executeUpdate();
            }
            conexion.commit();
            return proveedor;

        } catch (SQLException | IllegalArgumentException e) {
            conexion.rollback();
            throw e;
        } finally {
            Conexion.cerrarConexion(conexion);

        }
    }
}