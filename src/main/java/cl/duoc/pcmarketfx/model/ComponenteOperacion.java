package cl.duoc.pcmarketfx.model;

import java.time.LocalDate;

public class ComponenteOperacion extends Componente {
    private String tecnologiaConexion;
    private double temperaturaMaxima;

    public ComponenteOperacion(String idComponente, Proveedor proveedor,
                               String estado, String marca, String nombreProducto,
                               int precioBase, String categoria, String descripcion,
                               String condicion, LocalDate fechaPublicacion, String dimensiones,
                               String tecnologiaConexion, double temperaturaMaxima) {
        super(idComponente, proveedor, estado, marca,
                nombreProducto, precioBase, categoria,
                descripcion, condicion, fechaPublicacion, dimensiones);
        if (!categoria.equals("CPU")
                && !categoria.equals("GPU")
                && !categoria.equals("RAM")
                && !categoria.equals("Almacenamiento")) {
            throw new IllegalArgumentException("La categoria no corresponde a la familia de operacion");
        }
        setTecnologiaConexion(tecnologiaConexion);
        setTemperaturaMaxima(temperaturaMaxima);
    }

    public String getTecnologiaConexion() {
        return tecnologiaConexion;
    }

    public void setTecnologiaConexion(String tecnologiaConexion) {
        if (tecnologiaConexion == null || tecnologiaConexion.isBlank()) {
            throw new IllegalArgumentException("La tecnologia de conexion no puede estar vacia");
        }
        if (tecnologiaConexion.length() > 100)
            throw new IllegalArgumentException("La tecnologia de conexion no puede superar los 100 caracteres");
        this.tecnologiaConexion = tecnologiaConexion;
    }

    public double getTemperaturaMaxima() {
        return temperaturaMaxima;
    }

    public void setTemperaturaMaxima(double temperaturaMaxima) {
        if (temperaturaMaxima < 0 || temperaturaMaxima > 120) {
            throw new IllegalArgumentException("La temperatura maxima debe estar entre 0 y 120 grados");
        }
        this.temperaturaMaxima = temperaturaMaxima;
    }

    @Override
    public double calcularPrecioVenta() {
        return getPrecioBase() * 1.08;
    }
}
