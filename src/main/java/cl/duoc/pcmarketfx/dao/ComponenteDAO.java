package cl.duoc.pcmarketfx.dao;

import cl.duoc.pcmarketfx.model.Componente;
import cl.duoc.pcmarketfx.model.ComponenteOperacion;
import cl.duoc.pcmarketfx.model.ComponenteSoporte;
import cl.duoc.pcmarketfx.model.Proveedor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class ComponenteDAO {

    private String obtenerPrefijo(String categoria) {
        switch (categoria) {
            case "CPU":
                return "CPU";
            case "GPU":
                return "GPU";
            case "RAM":
                return "RAM";
            case "Almacenamiento":
                return "ALM";
            case "Placas madre":
                return "MB";
            case "Fuente de poder":
                return "PSU";
            case "Refrigeración":
                return "REF";
            case "Gabinetes":
                return "GAB";
            default:
                throw new IllegalArgumentException("La categoría no es válida");

        }
    }

    private String generarCodigo(Connection conexion, String categoria) throws SQLException {
        String prefijo = obtenerPrefijo(categoria);
        String sqlActualizar = "UPDATE correlativo SET ultimo_numero = ultimo_numero + 1 WHERE prefijo = ?";
        String sqlConsultar = "SELECT ultimo_numero FROM correlativo WHERE prefijo = ?";

        try (PreparedStatement psActualizar = conexion.prepareStatement(sqlActualizar);
             PreparedStatement psConsultar = conexion.prepareStatement(sqlConsultar)) {

            psActualizar.setString(1, prefijo);
            psActualizar.executeUpdate();

            psConsultar.setString(1, prefijo);
            try (ResultSet rs = psConsultar.executeQuery()) {
                if (rs.next()) {
                    int numero = rs.getInt("ultimo_numero");
                    return prefijo + "-" + String.format("%04d", numero);
                }
            }
        }
        throw new SQLException("No se encontró el correlativo " + prefijo);
    }

    private void insertarBase(Connection conexion, Componente c) throws SQLException {
        String sql = "INSERT INTO componente (codigo, id_proveedor, estado, marca, nombre, precio_base, " + "categoria, descripcion, condicion, fecha_publicacion, dimensiones) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, c.getIdComponente());
            ps.setString(2, c.getProveedor().getIdProveedor());
            ps.setString(3, c.getEstado());
            ps.setString(4, c.getMarca());
            ps.setString(5, c.getNombreProducto());
            ps.setInt(6, c.getPrecioBase());
            ps.setString(7, c.getCategoria());
            ps.setString(8, c.getDescripcion());
            ps.setString(9, c.getCondicion());
            ps.setDate(10, Date.valueOf(c.getFechaPublicacion()));
            ps.setString(11, c.getDimensiones());
            ps.executeUpdate();
        }
    }


    public ComponenteOperacion insertarOperacion(Proveedor proveedor, String marca, String nombreProducto, int precioBase, String categoria, String descripcion, String condicion, String dimensiones, String tecnologiaConexion, double temperaturaMaxima)
            throws SQLException {
        String sql = "INSERT INTO componente_familia_a (codigo, tecnologia_conexion, temperatura_maxima) " + "VALUES (?, ?, ?)";

        Connection conexion = Conexion.obtenerConexion();
        try {
            conexion.setAutoCommit(false);

            String codigo = generarCodigo(conexion, categoria);
            ComponenteOperacion c = new ComponenteOperacion(codigo, proveedor, "Disponible", marca, nombreProducto, precioBase, categoria, descripcion, condicion, LocalDate.now(), dimensiones, tecnologiaConexion, temperaturaMaxima);

            insertarBase(conexion, c);

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, c.getIdComponente());
                ps.setString(2, c.getTecnologiaConexion());
                ps.setDouble(3, c.getTemperaturaMaxima());
                ps.executeUpdate();
            }

            conexion.commit();
            return c;
        } catch (SQLException | IllegalArgumentException e) {
            conexion.rollback();
            throw e;
        } finally {
            Conexion.cerrarConexion(conexion);
        }
    }

    public ComponenteSoporte insertarSoporte(Proveedor proveedor, String marca, String nombreProducto, int precioBase, String categoria, String descripcion, String condicion, String dimensiones, String formatoFisico, String materialPrincipal, String compatibilidadMontaje)
            throws SQLException {
        String sql = "INSERT INTO componente_familia_b (codigo, formato_fisico, material_principal, " + "compatibilidad_montaje) VALUES (?, ?, ?, ?)";

        Connection conexion = Conexion.obtenerConexion();
        try {
            conexion.setAutoCommit(false);

            String codigo = generarCodigo(conexion, categoria);
            ComponenteSoporte c = new ComponenteSoporte(codigo, proveedor, "Disponible", marca, nombreProducto, precioBase, categoria, descripcion, condicion, LocalDate.now(), dimensiones, formatoFisico, materialPrincipal, compatibilidadMontaje);

            insertarBase(conexion, c);

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, c.getIdComponente());
                ps.setString(2, c.getFormatoFisico());
                ps.setString(3, c.getMaterialPrincipal());
                ps.setString(4, c.getCompatibilidadMontaje());
                ps.executeUpdate();
            }

            conexion.commit();
            return c;
        } catch (SQLException | IllegalArgumentException e) {
            conexion.rollback();
            throw e;
        } finally {
            Conexion.cerrarConexion(conexion);
        }
    }
}
