package com.cafeteria.modelos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoTest {

    @Test
    @DisplayName("Bebida aplica polimorfismo de precio segun el tamano")
    void bebidaCalculaPrecioSegunTamanio() {
        Bebida grande = new Bebida("Latte", 4.00, "Grande");
        Bebida mediana = new Bebida("Latte", 4.00, "Mediana");
        Bebida pequena = new Bebida("Latte", 4.00, "Pequeña");
        Bebida porDefecto = new Bebida("Americano", 3.00, "   ");

        assertEquals(5.50, grande.calcularPrecioFinal(), 0.001);
        assertEquals(4.00, mediana.calcularPrecioFinal(), 0.001);
        assertEquals(3.50, pequena.calcularPrecioFinal(), 0.001);
        assertEquals("Mediana", porDefecto.getTamanio());
        assertEquals("Bebida - Grande", grande.getCategoria());
    }

    @Test
    @DisplayName("Bebida pequena nunca produce precio negativo")
    void bebidaPequenaNoProducePrecioNegativo() {
        Bebida agua = new Bebida("Agua", 0.25, "Pequena");
        assertEquals(0.0, agua.calcularPrecioFinal(), 0.001);
    }

    @Test
    @DisplayName("Comida agrega recargo solo cuando requiere preparacion caliente")
    void comidaCalculaRecargoCaliente() {
        Comida panini = new Comida("Panini", 6.00, true);
        Comida ensalada = new Comida("Ensalada", 6.00, false);

        assertTrue(panini.isEsCaliente());
        assertFalse(ensalada.isEsCaliente());
        assertEquals(6.75, panini.calcularPrecioFinal(), 0.001);
        assertEquals(6.00, ensalada.calcularPrecioFinal(), 0.001);
        assertEquals("Comida caliente", panini.getCategoria());
        assertEquals("Comida fria", ensalada.getCategoria());
        assertEquals("Panini (Comida caliente) - $6.75", panini.toString());
    }

    @Test
    @DisplayName("Producto rechaza nombre vacio o precio negativo")
    void productoValidaInvariantes() {
        assertThrows(IllegalArgumentException.class, () -> new Bebida("", 3.00, "Mediana"));
        assertThrows(IllegalArgumentException.class, () -> new Bebida(null, 3.00, "Mediana"));
        assertThrows(IllegalArgumentException.class, () -> new Comida("Torta", -1.00, false));
    }
}
