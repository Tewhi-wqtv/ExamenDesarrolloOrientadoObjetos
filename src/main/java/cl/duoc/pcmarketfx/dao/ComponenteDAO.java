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

public class ComponenteDAO implements IComponenteDAO {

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

    public Componente crearDesdeFila(ResultSet rs, Proveedor proveedor) throws SQLException {
        String codigo = rs.getString("codigo");
        String estado = rs.getString("estado");
        String marca = rs.getString("marca");
        String nombre = rs.getString("nombre");
        int precioBase = rs.getInt("precio_base");
        String categoria = rs.getString("categoria");
        String descripcion = rs.getString("descripcion");
        String condicion = rs.getString("condicion");
        LocalDate fecha = rs.getDate("fecha_publicacion").toLocalDate();
        String dimensiones = rs.getString("dimensiones");

        if (rs.getString("tecnologia_conexion") != null) {
            return new ComponenteOperacion(codigo, proveedor, estado, marca, nombre, precioBase, categoria, descripcion, condicion, fecha, dimensiones, rs.getString("tecnologia_conexion"), rs.getDouble("temperatura_maxima"));
        } else {
            return new ComponenteSoporte(codigo, proveedor, estado, marca, nombre, precioBase, categoria, descripcion, condicion, fecha, dimensiones, rs.getString("formato_fisico"), rs.getString("material_principal"), rs.getString("compatibilidad_montaje"));
        }
    }
    public List<Componente> listar() throws SQLException {
        String sql = "SELECT c.*, a.tecnologia_conexion, a.temperatura_maxima, "
                + "b.formato_fisico, b.material_principal, b.compatibilidad_montaje "
                + "FROM componente c "
                + "LEFT JOIN componente_familia_a a ON c.codigo = a.codigo "
                + "LEFT JOIN componente_familia_b b ON c.codigo = b.codigo "
                + "ORDER BY c.codigo";
        List<Componente> lista = new ArrayList<>();
        ProveedorDAO proveedorDAO = new ProveedorDAO();

        try (Connection conexion = Conexion.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Proveedor proveedor = proveedorDAO.buscarPorId(rs.getString("id_proveedor"));
                lista.add(crearDesdeFila(rs, proveedor));

            }
        }
        return lista;
    }
    public Componente buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT c.*, a.tecnologia_conexion, a.temperatura_maxima, " + "b.formato_fisico, b.material_principal, b.compatibilidad_montaje " + "FROM componente c " + "LEFT JOIN componente_familia_a a ON c.codigo = a.codigo " + "LEFT JOIN componente_familia_b b ON c.codigo = b.codigo " + "WHERE c.codigo = ?";
        ProveedorDAO proveedorDAO = new ProveedorDAO();

        try (Connection conexion = Conexion.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Proveedor proveedor = proveedorDAO.buscarPorId(rs.getString("id_proveedor"));
                    return crearDesdeFila(rs, proveedor);
                }
            }
        }
        return null;
    }
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM componente WHERE codigo = ?";

        try (Connection conexion = Conexion.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe el componente con código " + codigo);
            }
        }
    }


    public void actualizar(Componente c) throws SQLException {
        String sqlBase = "UPDATE componente SET id_proveedor = ?, estado = ?, marca = ?, nombre = ?, precio_base = ?, descripcion = ?, condicion = ?, dimensiones = ? WHERE codigo = ?";

        Connection conexion = Conexion.obtenerConexion();
        try {
            conexion.setAutoCommit(false);

            try (PreparedStatement ps = conexion.prepareStatement(sqlBase)) {
                ps.setString(1, c.getProveedor().getIdProveedor());
                ps.setString(2, c.getEstado());
                ps.setString(3, c.getMarca());
                ps.setString(4, c.getNombreProducto());
                ps.setInt(5, c.getPrecioBase());
                ps.setString(6, c.getDescripcion());
                ps.setString(7, c.getCondicion());
                ps.setString(8, c.getDimensiones());
                ps.setString(9, c.getIdComponente());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No existe el componente con código " + c.getIdComponente());
                }
            }

            if (c instanceof ComponenteOperacion op) {
                String sqlA = "UPDATE componente_familia_a SET tecnologia_conexion = ?, temperatura_maxima = ? WHERE codigo = ?";
                try (PreparedStatement ps = conexion.prepareStatement(sqlA)) {
                    ps.setString(1, op.getTecnologiaConexion());
                    ps.setDouble(2, op.getTemperaturaMaxima());
                    ps.setString(3, op.getIdComponente());
                    ps.executeUpdate();
                }
            } else if (c instanceof ComponenteSoporte sop) {
                String sqlB = "UPDATE componente_familia_b SET formato_fisico = ?, material_principal = ?, compatibilidad_montaje = ? WHERE codigo = ?";
                try (PreparedStatement ps = conexion.prepareStatement(sqlB)) {
                    ps.setString(1, sop.getFormatoFisico());
                    ps.setString(2, sop.getMaterialPrincipal());
                    ps.setString(3, sop.getCompatibilidadMontaje());
                    ps.setString(4, sop.getIdComponente());
                    ps.executeUpdate();
                }
            }


            conexion.commit();
        } catch (SQLException e) {
            conexion.rollback();
            throw e;
        } finally {
            Conexion.cerrarConexion(conexion);
        }
    }
}

