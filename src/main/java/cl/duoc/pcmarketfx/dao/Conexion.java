package cl.duoc.pcmarketfx.dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {
    private static final String ARCHIVO_CONFIGURACION = "db.properties";
    private static String url;
    private static String usuario;
    private static String contrasena;

    private Conexion(){

    }
    private static void cargarConfiguracion() {
        if (url != null) {
            return;

        }
        Properties propiedades = new Properties();
        try (FileInputStream archivo = new FileInputStream(ARCHIVO_CONFIGURACION)) {
            propiedades.load(archivo);
            url = propiedades.getProperty("db.url");
            usuario = propiedades.getProperty("db.usuario");
            contrasena = propiedades.getProperty("db.contrasena");
        } catch (IOException e) {
            throw new IllegalStateException("No se encontró " + ARCHIVO_CONFIGURACION, e);
        }
    }
    public static Connection obtenerConexion() throws SQLException {
        cargarConfiguracion();
        return DriverManager.getConnection(url, usuario, contrasena);
    }
    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.out.println("Error al cerrar la conexion " + e.getMessage());
            }
        }
    }
  }
