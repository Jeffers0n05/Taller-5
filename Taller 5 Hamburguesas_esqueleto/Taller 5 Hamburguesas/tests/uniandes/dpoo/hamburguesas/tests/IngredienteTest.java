package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Ingrediente;

public class IngredienteTest {

    private Ingrediente ingrediente;

    @BeforeEach
    void setUp() {
        ingrediente = new Ingrediente("tomate", 1000);
    }

    @AfterEach
    void tearDown() {
        ingrediente = null;
    }

    @Test
    void testGetNombre() {
        assertEquals("tomate", ingrediente.getNombre());
    }

    @Test
    void testGetCostoAdicional() {
        assertEquals(1000, ingrediente.getCostoAdicional());
    }

    @Test
    void testCostoCeroValido() {
        Ingrediente i = new Ingrediente("lechuga", 0);
        assertEquals(0, i.getCostoAdicional());
    }
}