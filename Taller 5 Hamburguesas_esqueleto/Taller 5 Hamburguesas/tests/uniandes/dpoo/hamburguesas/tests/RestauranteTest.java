package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import uniandes.dpoo.hamburguesas.mundo.*;
import uniandes.dpoo.hamburguesas.excepciones.*;

import java.io.*;
import java.nio.file.*;
import java.util.List;

public class RestauranteTest {

    @TempDir
    Path tmp;
    private Path dataDir;

    @BeforeEach
    void setup() throws IOException {
        dataDir = Files.createDirectory(tmp.resolve("data"));
    }

    private Path writeIngredientes(String... lineas) throws IOException {
        Path p = dataDir.resolve("ingredientes.txt");
        Files.write(p, List.of(lineas), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return p;
    }
    private Path writeMenu(String... lineas) throws IOException {
        Path p = dataDir.resolve("menu.txt");
        Files.write(p, List.of(lineas), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return p;
    }
    private Path writeCombos(String... lineas) throws IOException {
        Path p = dataDir.resolve("combos.txt");
        Files.write(p, List.of(lineas), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return p;
    }

    @Test
    void cargar_ok_e_iniciar_cerrar_pedido_genera_factura() throws Exception {
        Path ing = writeIngredientes("Queso;1500","Tocineta;2000");
        Path men = writeMenu("Hamburguesa;10000","Papas;3000","Gaseosa;2800");
        Path comb = writeCombos("Combo1;10%;Hamburguesa;Papas;Gaseosa");

        Restaurante r = new Restaurante();
        r.cargarInformacionRestaurante(ing.toFile(), men.toFile(), comb.toFile());

        assertEquals(2, r.getIngredientes().size());
        assertEquals(3, r.getMenuBase().size());
        assertEquals(1, r.getMenuCombos().size());

        String originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", tmp.toString());
        try {
            r.iniciarPedido("Cliente", "Dir 1");
            r.getPedidoEnCurso().agregarProducto(r.getMenuBase().get(0));
            r.cerrarYGuardarPedido();

            Path facturas = tmp.resolve("facturas");
            assertTrue(Files.exists(facturas));

            try (DirectoryStream<Path> ds = Files.newDirectoryStream(facturas)) {
                assertTrue(ds.iterator().hasNext(), "No se generó ninguna factura");
            }

            assertFalse(r.getPedidos().isEmpty());
        } finally {
            System.setProperty("user.dir", originalUserDir);
        }
    }

    @Test
    void cargar_ingrediente_repetido_lanza() throws IOException {
        Path ing = writeIngredientes("Queso;1500","Queso;1500");
        Path men = writeMenu("Hamb;10000");
        Path comb = writeCombos("C1;10%;Hamb");

        Restaurante r = new Restaurante();
        assertThrows(IngredienteRepetidoException.class,
            () -> r.cargarInformacionRestaurante(ing.toFile(), men.toFile(), comb.toFile()));
    }

    @Test
    void cargar_producto_repetido_en_menu_lanza() throws IOException {
        Path ing = writeIngredientes("Queso;1500");
        Path men = writeMenu("Hamb;10000","Hamb;9000");
        Path comb = writeCombos("C1;10%;Hamb");

        Restaurante r = new Restaurante();
        assertThrows(ProductoRepetidoException.class,
            () -> r.cargarInformacionRestaurante(ing.toFile(), men.toFile(), comb.toFile()));
    }

    @Test
    void cargar_combo_con_producto_faltante_lanza() throws IOException {
        Path ing = writeIngredientes("Queso;1500");
        Path men = writeMenu("Hamb;10000");
        Path comb = writeCombos("C1;10%;Hamb;Papas");

        Restaurante r = new Restaurante();
        assertThrows(ProductoFaltanteException.class,
            () -> r.cargarInformacionRestaurante(ing.toFile(), men.toFile(), comb.toFile()));
    }

    @Test
    void iniciarPedido_con_pedido_en_curso_lanza() throws Exception {
        Path ing = writeIngredientes("Queso;1500");
        Path men = writeMenu("Hamb;10000");
        Path comb = writeCombos("C1;0%;Hamb");

        Restaurante r = new Restaurante();
        r.cargarInformacionRestaurante(ing.toFile(), men.toFile(), comb.toFile());

        r.iniciarPedido("A", "x");
        assertThrows(YaHayUnPedidoEnCursoException.class, () -> r.iniciarPedido("B", "y"));
    }

    @Test
    void cerrar_sin_pedido_lanza() {
        Restaurante r = new Restaurante();
        assertThrows(NoHayPedidoEnCursoException.class, () -> r.cerrarYGuardarPedido());
    }
}
