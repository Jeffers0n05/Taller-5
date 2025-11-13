package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ProductoMenuTest {

    @Test
    void getters_y_textoFactura() {
        ProductoMenu pm = new ProductoMenu("Corral", 12000);

        assertEquals("Corral", pm.getNombre());
        assertEquals(12000, pm.getPrecio());

        String factura = pm.generarTextoFactura();
        assertTrue(factura.contains("Corral"));
        assertTrue(factura.trim().endsWith("12000"));
    }
}
