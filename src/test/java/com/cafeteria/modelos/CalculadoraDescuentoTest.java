package com.cafeteria.modelos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalculadoraDescuentoTest {

    @Test
    @DisplayName("Regla estandar aplica 0% cuando el monto es menor o igual a $10 y 15% cuando supera $10")
    void reglaEstandarEvaluaUmbralCorrectamente() {
        CalculadoraDescuento calculadora = new CalculadoraDescuento();

        ResultadoDescuento sinDescuento = calculadora.calcular(10.00);
        assertFalse(sinDescuento.tieneDescuento());
        assertEquals(0.00, sinDescuento.getDescuentoAplicado(), 0.001);
        assertEquals(10.00, sinDescuento.getMontoFinal(), 0.001);

        ResultadoDescuento conDescuento = calculadora.calcular(20.00);
        assertTrue(conDescuento.tieneDescuento());
        assertEquals(3.00, conDescuento.getDescuentoAplicado(), 0.001);
        assertEquals(17.00, conDescuento.getMontoFinal(), 0.001);
    }

    @Test
    @DisplayName("Regla cliente frecuente aplica 10% hasta $25 y 25% sobre $25")
    void reglaClienteFrecuenteEvaluaTramos() {
        CalculadoraDescuento calculadora = new CalculadoraDescuento(
                CalculadoraDescuento.REGLA_CLIENTE_FRECUENTE,
                "Cliente frecuente"
        );

        ResultadoDescuento tramoBajo = calculadora.calcular(20.00);
        assertEquals(2.00, tramoBajo.getDescuentoAplicado(), 0.001);
        assertEquals(18.00, tramoBajo.getMontoFinal(), 0.001);

        ResultadoDescuento tramoAlto = calculadora.calcular(40.00);
        assertEquals(10.00, tramoAlto.getDescuentoAplicado(), 0.001);
        assertEquals(30.00, tramoAlto.getMontoFinal(), 0.001);
    }

    @Test
    @DisplayName("OCP: permite inyectar nuevas reglas lambda sin modificar CalculadoraDescuento")
    void soportaReglasPersonalizadasConLambdas() {
        CalculadoraDescuento calculadora = new CalculadoraDescuento();
        ReglaDescuento happyHour = monto -> monto * 0.30;

        ResultadoDescuento resultado = calculadora.calcularConRegla(50.00, happyHour, "Happy Hour 30%");

        assertEquals(15.00, resultado.getDescuentoAplicado(), 0.001);
        assertEquals(35.00, resultado.getMontoFinal(), 0.001);
        assertEquals("Happy Hour 30%", resultado.getNombreRegla());
    }

    @Test
    @DisplayName("Acota descuentos invalidos (negativos o superiores al monto) y rechaza entradas nulas o negativas")
    void protegeLimitesYEntradasInvalidas() {
        CalculadoraDescuento calculadora = new CalculadoraDescuento();

        ResultadoDescuento descuentoNegativo = calculadora.calcularConRegla(15.00, m -> -5.0, "Negativa");
        assertEquals(0.0, descuentoNegativo.getDescuentoAplicado(), 0.001);
        assertEquals(15.00, descuentoNegativo.getMontoFinal(), 0.001);

        ResultadoDescuento descuentoExcesivo = calculadora.calcularConRegla(15.00, m -> m * 2.0, "Excesiva");
        assertEquals(15.00, descuentoExcesivo.getDescuentoAplicado(), 0.001);
        assertEquals(0.0, descuentoExcesivo.getMontoFinal(), 0.001);

        assertThrows(IllegalArgumentException.class, () -> calculadora.calcular(-1.0));
        assertThrows(NullPointerException.class, () -> new CalculadoraDescuento(null, "Nula"));
    }
}
