package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.*;

public class ProductoAjustadoTest {

    @Test
    void precio_con_agregados_y_eliminados_y_texto() {
        ProductoMenu base = new ProductoMenu("Hamburguesa", 10000);
        Ingrediente tocineta = new Ingrediente("Tocineta", 2000);
        Ingrediente queso = new Ingrediente("Queso", 1500);
        Ingrediente cebolla = new Ingrediente("Cebolla", 500);

        ProductoAjustado pa = new ProductoAjustado(base);
        pa.agregarIngrediente(tocineta);
        pa.agregarIngrediente(queso);
        pa.eliminarIngrediente(cebolla); 

        assertEquals(10000 + 2000 + 1500, pa.getPrecio());
        assertEquals("Hamburguesa", pa.getNombre());

        String factura = pa.generarTextoFactura();
        assertTrue(factura.contains("+Tocineta"));
        assertTrue(factura.contains("+Queso"));
        assertTrue(factura.contains("-Cebolla"));
        assertTrue(factura.trim().endsWith(String.valueOf(pa.getPrecio())));
    }

    @Test
    void sin_ajustes_precio_es_base() {
        ProductoMenu base = new ProductoMenu("Sencilla", 8000);
        ProductoAjustado pa = new ProductoAjustado(base);
        assertEquals(8000, pa.getPrecio());
    }
}
