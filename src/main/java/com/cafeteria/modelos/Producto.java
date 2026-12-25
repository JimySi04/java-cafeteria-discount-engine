package com.cafeteria.modelos;

import java.util.Locale;

/**
 * Clase base abstracta que representa un producto ofrecido en la cafeteria.
 * Aplica encapsulamiento y define el contrato polimorfico para el calculo
 * del precio final segun el tipo concreto de producto.
 */
public abstract class Producto {

    private final String nombre;
    private final double precioBase;

    public Producto(String nombre, double precioBase) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacio.");
        }
        if (precioBase < 0) {
            throw new IllegalArgumentException("El precio base no puede ser negativo.");
        }
        this.nombre = nombre.trim();
        this.precioBase = precioBase;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    /**
     * Calcula el precio final del producto aplicando las reglas propias de cada subclase.
     *
     * @return precio final del producto.
     */
    public abstract double calcularPrecioFinal();

    /**
     * Retorna la categoria del producto (ej. Bebida, Comida).
     *
     * @return nombre de la categoria.
     */
    public abstract String getCategoria();

    @Override
    public String toString() {
        return String.format(Locale.US, "%s (%s) - $%.2f", nombre, getCategoria(), calcularPrecioFinal());
    }
}
