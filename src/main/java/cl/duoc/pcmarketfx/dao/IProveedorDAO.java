package cl.duoc.pcmarketfx.dao;

import cl.duoc.pcmarketfx.model.Proveedor;

import java.sql.SQLException;
import java.util.List;

public interface IProveedorDAO {

    List<Proveedor> listar() throws SQLException;

    Proveedor buscarPorId(String idProveedor) throws SQLException;

    Proveedor insertar(String nombreComercial,
                       String correo,
                       String telefono,
                       String rut,
                       String direccion,
                       String descripcion) throws SQLException;

    void actualizar(Proveedor proveedor) throws SQLException;

    void eliminar(String idProveedor) throws SQLException;
}