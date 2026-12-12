package cl.duoc.pcmarketfx.model;

import java.util.List;

public class CalculadoraDescuento {
    public double calcularPrecio(Componente componente, List<Componente> componentes){
        int contador = 0;
        for (Componente c: componentes){
            if(c.getProveedor().getIdProveedor().equals(componente.getProveedor().getIdProveedor())){
                contador++;
            }
        }
        double precioFinal = componente.calcularPrecioVenta();
        if (contador>= 3 ){
            precioFinal = precioFinal *0.90;
        }
        return precioFinal;
    }

}
