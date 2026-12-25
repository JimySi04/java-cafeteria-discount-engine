package com.cafeteria.modelos;

import java.util.Objects;

/**
 * Servicio de dominio encargado de calcular descuentos sobre los pedidos de la cafeteria.
 *
 * Cumple con el Principio Abierto/Cerrado (OCP) de SOLID: esta clase no necesita
 * modificarse cuando se agregan nuevas reglas de descuento; basta con inyectar o pasar
 * una nueva implementacion de {@link ReglaDescuento} (por ejemplo, una expresion lambda).
 *
 * Ademas mantiene alta cohesion y bajo acoplamiento al no depender de la interfaz grafica.
 */
public class CalculadoraDescuento {

    /**
     * Regla estandar implementada mediante expresion lambda:
     * si el monto total supera $10.00 se aplica un 15 % de descuento; de lo contrario, 0 %.
     */
    public static final ReglaDescuento REGLA_ESTANDAR =
            montoTotal -> (montoTotal > 10.0) ? montoTotal * 0.15 : 0.0;

    /**
     * Regla adicional de ejemplo (extensible sin modificar esta clase) para demostrar OCP:
     * si el monto supera $25.00 se aplica un 25 % de descuento; de lo contrario, 10 %.
     */
    public static final ReglaDescuento REGLA_CLIENTE_FRECUENTE =
            montoTotal -> (montoTotal > 25.0) ? montoTotal * 0.25 : montoTotal * 0.10;

    private final ReglaDescuento reglaActiva;
    private final String nombreRegla;

    public CalculadoraDescuento() {
        this(REGLA_ESTANDAR, "Descuento estandar (> $10: 15%, <= $10: 0%)");
    }

    public CalculadoraDescuento(ReglaDescuento reglaActiva, String nombreRegla) {
        this.reglaActiva = Objects.requireNonNull(reglaActiva, "La regla de descuento no puede ser nula.");
        this.nombreRegla = (nombreRegla == null || nombreRegla.trim().isEmpty())
                ? "Regla personalizada"
                : nombreRegla.trim();
    }

    /**
     * Evalua la regla activa sobre el monto indicado.
     *
     * @param montoTotal monto total del pedido (debe ser mayor o igual a cero).
     * @return resultado estructurado con monto original, descuento y monto final.
     */
    public ResultadoDescuento calcular(double montoTotal) {
        return calcularConRegla(montoTotal, this.reglaActiva, this.nombreRegla);
    }

    /**
     * Permite aplicar cualquier regla de descuento (lambda o clase) de forma dinamica.
     *
     * @param montoTotal monto total del pedido.
     * @param regla      regla de descuento a evaluar.
     * @param descripcion descripcion legible de la regla aplicada.
     * @return resultado estructurado del calculo.
     */
    public ResultadoDescuento calcularConRegla(double montoTotal, ReglaDescuento regla, String descripcion) {
        if (montoTotal < 0) {
            throw new IllegalArgumentException("El monto total no puede ser negativo.");
        }
        Objects.requireNonNull(regla, "La regla de descuento no puede ser nula.");

        double descuento = regla.calcularDescuento(montoTotal);
        if (descuento < 0) {
            descuento = 0.0;
        } else if (descuento > montoTotal) {
            descuento = montoTotal;
        }
        return new ResultadoDescuento(montoTotal, descuento, descripcion);
    }
}
