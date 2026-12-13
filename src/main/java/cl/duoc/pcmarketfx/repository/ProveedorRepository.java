package cl.duoc.pcmarketfx.repository;

import cl.duoc.pcmarketfx.dao.IProveedorDAO;
import cl.duoc.pcmarketfx.dao.ProveedorDAO;
import cl.duoc.pcmarketfx.model.Proveedor;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorRepository {

    private final IProveedorDAO dao;

    private final List<Proveedor> proveedores =
            new ArrayList<>();

    public ProveedorRepository() {
        this(new ProveedorDAO());
    }

    public ProveedorRepository(IProveedorDAO dao) {
        this.dao = dao;
    }

    public List<Proveedor> listar() throws SQLException {

        List<Proveedor> datos = dao.listar();

        proveedores.clear();
        proveedores.addAll(datos);

        return List.copyOf(proveedores);
    }

    public Proveedor buscarPorId(String idProveedor)
            throws SQLException {

        return dao.buscarPorId(idProveedor);
    }

    public Proveedor insertar(String nombreComercial,
                              String correo,
                              String telefono,
                              String rut,
                              String direccion,
                              String descripcion)
            throws SQLException {

        Proveedor proveedor = dao.insertar(
                nombreComercial,
                correo,
                telefono,
                rut,
                direccion,
                descripcion
        );

        proveedores.add(proveedor);

        return proveedor;
    }

    public void actualizar(Proveedor proveedor)
            throws SQLException {

        dao.actualizar(proveedor);

        proveedores.removeIf(p ->
                p.getIdProveedor().equals(
                        proveedor.getIdProveedor()));

        proveedores.add(proveedor);
    }

    public void eliminar(String idProveedor)
            throws SQLException {

        dao.eliminar(idProveedor);

        proveedores.removeIf(p ->
                p.getIdProveedor().equals(idProveedor));
    }

    public List<Proveedor> obtenerProveedores() {

        return List.copyOf(proveedores);
    }
}