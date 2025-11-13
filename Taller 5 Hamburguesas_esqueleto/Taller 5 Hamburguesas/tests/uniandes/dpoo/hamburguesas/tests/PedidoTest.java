package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import uniandes.dpoo.hamburguesas.mundo.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

public class PedidoTest {

    @TempDir
    Path tmp;

    @Test
    void totales_y_textoFactura() {
        Pedido p = new Pedido("Carlos", "Calle 123");
        ProductoMenu a = new ProductoMenu("Hamb", 10000);
        ProductoMenu b = new ProductoMenu("Papas", 3000);

        ProductoAjustado aj = new ProductoAjustado(new ProductoMenu("Hamb Doble", 12000));
        aj.agregarIngrediente(new Ingrediente("Queso", 1500));

        p.agregarProducto(a);
        p.agregarProducto(b);
        p.agregarProducto(aj);

        int neto = 10000 + 3000 + (12000 + 1500); // 26500
        int iva = (int)Math.round(neto * 0.19);
        int total = neto + iva;

        assertEquals(neto, p.getPrecioNetoPedido());
        assertEquals(iva, p.getPrecioIVAPedido());
        assertEquals(total, p.getPrecioTotalPedido());

        String fac = p.generarTextoFactura();
        assertTrue(fac.contains("Carlos"));
        assertTrue(fac.contains("Calle 123"));
        assertTrue(fac.contains("Hamb"));
        assertTrue(fac.contains("Papas"));
        assertTrue(fac.contains("Hamb Doble"));
        assertTrue(fac.contains("Precio Neto"));
        assertTrue(fac.contains(String.valueOf(neto)));
        assertTrue(fac.contains("IVA"));
        assertTrue(fac.contains(String.valueOf(iva)));
        assertTrue(fac.contains("Precio Total"));
        assertTrue(fac.contains(String.valueOf(total)));
    }

    @Test
    void guardarFactura_escribe_archivo() throws IOException {
        Pedido p = new Pedido("Ana", "Av 45");
        p.agregarProducto(new ProductoMenu("Agua", 2000));

        File archivo = tmp.resolve("factura_test.txt").toFile();
        p.guardarFactura(archivo);

        assertTrue(archivo.exists());
        String texto = Files.readString(archivo.toPath());
        assertTrue(texto.contains("Ana"));
        assertTrue(texto.contains("Agua"));
        assertTrue(texto.contains("Precio Total"));
    }
}
