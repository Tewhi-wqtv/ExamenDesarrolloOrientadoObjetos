package cl.duoc.pcmarketfx.model;

public class Proveedor {
    private final String idProveedor;
    private String nombreComercial;
    private String correo;
    private String telefono;
    private String rut;
    private String direccion;
    private String descripcion;

    public Proveedor(String idProveedor, String nombreComercial, String correo,
                     String telefono, String rut, String direccion, String descripcion) {
        if(idProveedor == null || !idProveedor.matches("[0-9]{4}")){
            throw new IllegalArgumentException("El ID debe tener 4 digitos");
        }
        this.idProveedor = idProveedor;
        setNombreComercial(nombreComercial);
        setCorreo(correo);
        setTelefono(telefono);
        setRut(rut);
        setDireccion(direccion);
        setDescripcion(descripcion);
    }


    public String getIdProveedor() {
        return idProveedor;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public void setNombreComercial(String nombreComercial) {
        if (nombreComercial == null || nombreComercial.isBlank()){
            throw new IllegalArgumentException("El nombre comercial no puede estar vacio");
        }
        if (nombreComercial.length()> 100){
            throw new IllegalArgumentException("El nombre comercial no puede superar los 100 caracteres");
        }
        this.nombreComercial = nombreComercial;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")){
            throw new IllegalArgumentException("El correo debe tener un @ y un punto. ejemplo: correo@ejemplo.com");
        }
        if (correo.length()> 100){
            throw new IllegalArgumentException("El correo no puede superar los 100 caracteres");
        }
        this.correo = correo;
        }


    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
            if(telefono == null || !telefono.matches("[0-9]{9}")){
                throw new IllegalArgumentException("El telefono debe tener 9 digitos");
            }
        this.telefono = telefono;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.matches("[0-9]{1,2}\\.[0-9]{3}\\.[0-9]{3}-[0-9kK]")) {
            throw new IllegalArgumentException("RUT inválido. Ej: 12.345.678-5");
        }
        this.rut = rut;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.isBlank()){
            throw new IllegalArgumentException("La direccion no puede estar vacia");
        }
        if (direccion.length()> 100){
            throw new IllegalArgumentException("La direccion no puede superar los 100 caracteres");
        }
        this.direccion = direccion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion== null || descripcion.isBlank()){
            throw new IllegalArgumentException("La descripcion no puede estar vacia");
        }
        if (descripcion.length()> 255){
            throw new IllegalArgumentException("La descripcion no puede superar los 255 caracteres");
        }
        this.descripcion = descripcion;
    }
}
