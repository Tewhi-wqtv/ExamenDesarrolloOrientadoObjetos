package cl.duoc.pcmarketfx.model;

import java.time.LocalDate;

public abstract class Componente implements Calculable {
    private final String idComponente;
    private Proveedor proveedor;
    private String estado;
    private String marca;
    private String nombreProducto;
    private int precioBase;
    private final String categoria;
    private String descripcion;
    private String condicion;
    private final LocalDate fechaPublicacion;
    private String dimensiones;


    public Componente(String idComponente, Proveedor proveedor, String estado, String marca,
                      String nombreProducto, int precioBase, String categoria, String descripcion,
                      String condicion, LocalDate fechaPublicacion, String dimensiones) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria es obligatoria");
        }
        String prefijo = obtenerPrefijo(categoria);
        if (idComponente == null || !idComponente.matches(prefijo + "-[0-9]{4}")) {
            throw new IllegalArgumentException("La ID no tiene formato correcto");
        }
        if (fechaPublicacion == null) {
            throw new IllegalArgumentException("La fecha de publicacion es obligatoria");
        }
        this.idComponente = idComponente;
        this.categoria = categoria;
        this.fechaPublicacion = fechaPublicacion;


        setProveedor(proveedor);
        setEstado(estado);
        setMarca(marca);
        setNombreProducto(nombreProducto);
        setPrecioBase(precioBase);
        setDescripcion(descripcion);
        setCondicion(condicion);
        setDimensiones(dimensiones);


    }

    public String getIdComponente() {
        return idComponente;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Debe seleccionar un proveedor");
        }
        this.proveedor = proveedor;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || (!estado.equals("Disponible")
                && !estado.equals("Reservado")
                && !estado.equals("Vendido")
                && !estado.equals("Entregado"))) {
            throw new IllegalArgumentException("El estado no es valido");
        }
        this.estado = estado;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacia");
        }
        if (marca.length() > 100) {
            throw new IllegalArgumentException("La marca no puede superar los 100 caracteres");
        }
        this.marca = marca;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        if (nombreProducto == null || nombreProducto.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacia");
        }
        if (nombreProducto.length() > 100) {
            throw new IllegalArgumentException("El nombre del producto no puede superar los 100 caracteres");
        }
        this.nombreProducto = nombreProducto;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < 1 || precioBase > 10000000) {
            throw new IllegalArgumentException("El precio debe estar 1 y 10000000");
        }
        this.precioBase = precioBase;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripcion no puede estar vacia");
        }
        if (descripcion.length() > 255) {
            throw new IllegalArgumentException("La descripcion no puede superar los 255");
        }
        this.descripcion = descripcion;
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        if (condicion == null || (!condicion.equals("Nuevo")
                && !condicion.equals("Usado")
                && !condicion.equals("Reacondicionado"))) {
            throw new IllegalArgumentException("La condicion no es valida");
        }
        this.condicion = condicion;
    }

    public LocalDate getFechaPublicacion() {
        return fechaPublicacion;
    }

    public String getDimensiones() {
        return dimensiones;
    }

    public void setDimensiones(String dimensiones) {
        if (dimensiones == null || dimensiones.isBlank()) {
            throw new IllegalArgumentException("Las dimensiones no pueden estar vacia");
        }
        if (dimensiones.length() > 100) {
            throw new IllegalArgumentException("Las dimesiones no pueden tener mas de 100 caracteres");
        }
        this.dimensiones = dimensiones;
    }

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
                throw new IllegalArgumentException("La categoria no es valida");
        }
    }

    public abstract double calcularPrecioVenta();
}

