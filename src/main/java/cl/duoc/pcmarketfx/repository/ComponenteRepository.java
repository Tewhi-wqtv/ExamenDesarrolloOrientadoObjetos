package cl.duoc.pcmarketfx.repository;

import cl.duoc.pcmarketfx.dao.ComponenteDAO;
import cl.duoc.pcmarketfx.dao.IComponenteDAO;
import cl.duoc.pcmarketfx.model.Componente;
import cl.duoc.pcmarketfx.model.ComponenteOperacion;
import cl.duoc.pcmarketfx.model.ComponenteSoporte;
import cl.duoc.pcmarketfx.model.Proveedor;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComponenteRepository {

    private final IComponenteDAO dao;

    private final List<Componente> componentes =
            new ArrayList<>();

    public ComponenteRepository() {
        this(new ComponenteDAO());
    }

    public ComponenteRepository(IComponenteDAO dao) {
        this.dao = dao;
    }

    public List<Componente> listar() throws SQLException {

        List<Componente> datos = dao.listar();

        componentes.clear();
        componentes.addAll(datos);

        return List.copyOf(componentes);
    }

    public Componente buscarPorCodigo(String codigo)
            throws SQLException {

        return dao.buscarPorCodigo(codigo);
    }

    public ComponenteOperacion insertarOperacion(
            Proveedor proveedor,
            String marca,
            String nombreProducto,
            int precioBase,
            String categoria,
            String descripcion,
            String condicion,
            String dimensiones,
            String tecnologiaConexion,
            double temperaturaMaxima
    ) throws SQLException {

        ComponenteOperacion componente =
                dao.insertarOperacion(
                        proveedor,
                        marca,
                        nombreProducto,
                        precioBase,
                        categoria,
                        descripcion,
                        condicion,
                        dimensiones,
                        tecnologiaConexion,
                        temperaturaMaxima
                );

        componentes.add(componente);

        return componente;
    }

    public ComponenteSoporte insertarSoporte(
            Proveedor proveedor,
            String marca,
            String nombreProducto,
            int precioBase,
            String categoria,
            String descripcion,
            String condicion,
            String dimensiones,
            String formatoFisico,
            String materialPrincipal,
            String compatibilidadMontaje
    ) throws SQLException {

        ComponenteSoporte componente =
                dao.insertarSoporte(
                        proveedor,
                        marca,
                        nombreProducto,
                        precioBase,
                        categoria,
                        descripcion,
                        condicion,
                        dimensiones,
                        formatoFisico,
                        materialPrincipal,
                        compatibilidadMontaje
                );

        componentes.add(componente);

        return componente;
    }

    public void actualizar(Componente componente)
            throws SQLException {

        dao.actualizar(componente);

        componentes.removeIf(c ->
                c.getIdComponente().equals(
                        componente.getIdComponente()));

        componentes.add(componente);
    }

    public void eliminar(String codigo)
            throws SQLException {

        dao.eliminar(codigo);

        componentes.removeIf(c ->
                c.getIdComponente().equals(codigo));
    }

    public List<Componente> obtenerComponentes() {

        return List.copyOf(componentes);
    }
}