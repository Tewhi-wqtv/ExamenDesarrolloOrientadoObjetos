package cl.duoc.pcmarketfx.dao;

import cl.duoc.pcmarketfx.model.Componente;
import cl.duoc.pcmarketfx.model.ComponenteOperacion;
import cl.duoc.pcmarketfx.model.ComponenteSoporte;
import cl.duoc.pcmarketfx.model.Proveedor;

import java.sql.SQLException;
import java.util.List;

public interface IComponenteDAO {

    List<Componente> listar() throws SQLException;

    Componente buscarPorCodigo(String codigo) throws SQLException;

    ComponenteOperacion insertarOperacion(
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
    ) throws SQLException;

    ComponenteSoporte insertarSoporte(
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
    ) throws SQLException;

    void actualizar(Componente componente) throws SQLException;

    void eliminar(String codigo) throws SQLException;
}