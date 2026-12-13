package cl.duoc.pcmarketfx.dao;

import cl.duoc.pcmarketfx.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLIntegrityConstraintViolationException;

public class ProveedorDAO implements IProveedorDAO{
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
        String sql = "INSERT INTO proveedor (id_proveedor, nombre_comercial, correo, telefono, rut, direccion, descripcion) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";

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

    @Override
    public List<Proveedor> listar() throws SQLException {
        String sql = "SELECT * FROM proveedor ORDER BY id_proveedor";
        List<Proveedor> lista = new ArrayList<>();


        try (Connection conexion = Conexion.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Proveedor p = new Proveedor(
                        rs.getString("id_proveedor"),
                        rs.getString("nombre_comercial"),
                        rs.getString("correo"),
                        rs.getString("telefono"),
                        rs.getString("rut"),
                        rs.getString("direccion"),
                        rs.getString("descripcion"));
                lista.add(p);

            }
        }

        return lista;
    }

    public Proveedor buscarPorId(String idProveedor) throws SQLException {
        String sql = "SELECT * FROM proveedor WHERE id_proveedor = ?";

        try (Connection conexion = Conexion.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, idProveedor);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Proveedor(
                            rs.getString("id_proveedor"),
                            rs.getString("nombre_comercial"),
                            rs.getString("correo"),
                            rs.getString("telefono"),
                            rs.getString("rut"),
                            rs.getString("direccion"),
                            rs.getString("descripcion"));
                }
            }
        }
        return null;
    }

    public void actualizar(Proveedor proveedor) throws SQLException {
        String sql = "UPDATE proveedor SET nombre_comercial = ?, correo = ?, telefono = ?, " + "rut = ?, direccion = ?, descripcion = ? WHERE id_proveedor = ?";

        try (Connection conexion = Conexion.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, proveedor.getNombreComercial());
            ps.setString(2, proveedor.getCorreo());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getRut());
            ps.setString(5, proveedor.getDireccion());
            ps.setString(6, proveedor.getDescripcion());
            ps.setString(7, proveedor.getIdProveedor());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe el proveedor con ID " + proveedor.getIdProveedor());
            }
        }
    }

    public void eliminar(String idProveedor) throws SQLException {
        String sql = "DELETE FROM proveedor WHERE id_proveedor = ?";

        try (Connection conexion = Conexion.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, idProveedor);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe el proveedor con ID " + idProveedor);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("No se puede eliminar el proveedor porque tiene componentes publicados");
        }
    }


}
