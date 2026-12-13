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
}
