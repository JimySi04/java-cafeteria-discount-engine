package com.cafeteria.modelos;

/**
 * Interfaz funcional que define el contrato para aplicar una regla de descuento.
 *
 * Permite cumplir con el Principio Abierto/Cerrado (OCP de SOLID), ya que se pueden
 * definir nuevas estrategias de descuento mediante clases o expresiones lambda sin
 * modificar la logica existente del calculador.
 */
@FunctionalInterface
public interface ReglaDescuento {

    /**
     * Calcula el valor del descuento a aplicar sobre un monto total.
     *
     * @param montoTotal monto total del pedido antes del descuento.
     * @return valor monetario del descuento calculado.
     */
    double calcularDescuento(double montoTotal);
}
