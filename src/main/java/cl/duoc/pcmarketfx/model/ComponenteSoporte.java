package cl.duoc.pcmarketfx.model;

import java.time.LocalDate;

public class ComponenteSoporte extends Componente {
    private String formatoFisico;
    private String materialPrincipal;
    private String compatibilidadMontaje;

    public ComponenteSoporte(String idComponente, Proveedor proveedor, String estado,
                             String marca, String nombreProducto, int precioBase,
                             String categoria, String descripcion, String condicion,
                             LocalDate fechaPublicacion, String dimensiones, String formatoFisico,
                             String materialPrincipal, String compatibilidadMontaje) {
        super(idComponente, proveedor, estado, marca,
                nombreProducto, precioBase, categoria,
                descripcion, condicion, fechaPublicacion, dimensiones);
        if (!categoria.equals("Placas madre")
                && !categoria.equals("Fuente de poder")
                && !categoria.equals("Refrigeración")
                && !categoria.equals("Gabinetes")) {
            throw new IllegalArgumentException("La categoria no corresponde a la familia de soporte");
        }
        setFormatoFisico(formatoFisico);
        setMaterialPrincipal(materialPrincipal);
        setCompatibilidadMontaje(compatibilidadMontaje);
    }

    public String getFormatoFisico() {
        return formatoFisico;
    }

    public void setFormatoFisico(String formatoFisico) {
        if (formatoFisico == null || formatoFisico.isBlank()) {
            throw new IllegalArgumentException("El formato fisico no puede estar vacio");
        }
        if (formatoFisico.length() > 100) {
            throw new IllegalArgumentException("El formato fisico no puede superar los 100 caracteres");
        }
        this.formatoFisico = formatoFisico;
    }

    public String getMaterialPrincipal() {
        return materialPrincipal;
    }

    public void setMaterialPrincipal(String materialPrincipal) {
        if (materialPrincipal == null || materialPrincipal.isBlank()) {
            throw new IllegalArgumentException("El material principal no puede estar vacio");
        }
        if (materialPrincipal.length() > 100) {
            throw new IllegalArgumentException("El material principal no puede superar los 100 caracteres");
        }
        this.materialPrincipal = materialPrincipal;
    }

    public String getCompatibilidadMontaje() {
        return compatibilidadMontaje;
    }

    public void setCompatibilidadMontaje(String compatibilidadMontaje) {
        if (compatibilidadMontaje == null || compatibilidadMontaje.isBlank()) {
            throw new IllegalArgumentException("La compatibilidad del montaje no puede estar vacia");
        }
        if (compatibilidadMontaje.length() > 100) {
            throw new IllegalArgumentException("La compatibilidad de montaje no puede superar los 100 caracteres");
        }
        this.compatibilidadMontaje = compatibilidadMontaje;
    }

    @Override
    public double calcularPrecioVenta() {
        return getPrecioBase() + 4000;
    }
}


