package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import uniandes.dpoo.hamburguesas.mundo.*;

public class ComboTest {

    @Test
    void precio_con_descuento_y_redondeo() {
        ProductoMenu a = new ProductoMenu("Hamb", 10000);
        ProductoMenu b = new ProductoMenu("Papas", 3500);
        ProductoMenu c = new ProductoMenu("Gaseosa", 2800);

        ArrayList<ProductoMenu> items = new ArrayList<>();
        items.add(a); items.add(b); items.add(c);

        Combo combo = new Combo("Combo 1", 0.10, items);

        int suma = 10000 + 3500 + 2800; 
        int esperado = (int)Math.round(suma * (1.0 - 0.10)); 

        assertEquals("Combo 1", combo.getNombre());
        assertEquals(esperado, combo.getPrecio());

        String factura = combo.generarTextoFactura();
        assertTrue(factura.contains("Combo 1"));
        assertTrue(factura.contains(String.valueOf(esperado)));
    }

    @Test
    void sin_descuento() {
        ProductoMenu a = new ProductoMenu("Hamb", 9999);
        ArrayList<ProductoMenu> items = new ArrayList<>();
        items.add(a);

        Combo combo = new Combo("Solo Hamb", 0.0, items);
        assertEquals(9999, combo.getPrecio());
    }
}
