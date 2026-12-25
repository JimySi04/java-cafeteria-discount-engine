# Java Cafeteria Discount Engine

[![Java CI (Maven)](https://github.com/JimySi04/java-cafeteria-discount-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/JimySi04/java-cafeteria-discount-engine/actions/workflows/ci.yml)

Aplicación de escritorio y motor extensible de reglas de descuento en **Java**, diseñada con arquitectura en capas, principios **SOLID (Open/Closed)**, programación funcional (`@FunctionalInterface` y expresiones lambda), interfaz gráfica en **Java Swing**, persistencia segura en **MySQL vía JDBC** y pruebas unitarias automatizadas con **Maven + JUnit 5**.

---

## Características principales

- **Arquitectura desacoplada en capas:** dominio (`modelos/`), persistencia (`persistencia/`) y presentación (`vista/`) ensamblados mediante inyección de dependencias en `App.java`.
- **Principio Abierto/Cerrado (OCP) con programación funcional:** el servicio `CalculadoraDescuento` acepta cualquier estrategia `ReglaDescuento` (lambdas o clases concretas) sin modificar el motor de cálculo.
- **Modelado Orientado a Objetos:** jerarquía polimórfica basada en `Producto` (`Bebida` y `Comida`) y DTO inmutable `ResultadoDescuento`.
- **Persistencia segura con JDBC:** conexión a MySQL utilizando `PreparedStatement`, cierre automático de recursos (`try-with-resources`), manejo controlado de `SQLException` y carga de credenciales vía variables de entorno o archivo local `.env` (sin credenciales hardcodeadas).
- **Calidad automatizada:** gestión de dependencias con **Maven**, suite de pruebas unitarias con **JUnit 5** e integración continua en **GitHub Actions**.

---

## Arquitectura del proyecto

```text
java-cafeteria-discount-engine/
├── pom.xml                                                 # Configuración Maven (Java 17+, MySQL JDBC, JUnit 5)
├── .env.example                                            # Plantilla de configuración de base de datos
├── .github/workflows/ci.yml                                # Pipeline CI en GitHub Actions (mvn test)
├── db/
│   └── Script_inicial.sql                                  # Script SQL opcional para crear base de datos y tabla
└── src/
    ├── main/java/com/cafeteria/
    │   ├── App.java                                        # Punto de entrada e inyección de dependencias
    │   ├── modelos/                                        # Lógica de negocio pura (POO, SOLID/OCP, lambdas)
    │   │   ├── Producto.java                               # Clase base abstracta con validaciones
    │   │   ├── Bebida.java                                 # Subclase polimórfica por tamaño
    │   │   ├── Comida.java                                 # Subclase polimórfica por preparación
    │   │   ├── ReglaDescuento.java                         # @FunctionalInterface (Strategy)
    │   │   ├── ResultadoDescuento.java                     # DTO inmutable con el resultado del cálculo
    │   │   └── CalculadoraDescuento.java                   # Motor extensible de descuentos (OCP)
    │   ├── persistencia/
    │   │   └── ConexionBD.java                             # Capa JDBC MySQL + lector de .env
    │   └── vista/
    │       └── VentanaCafeteria.java                       # Interfaz gráfica en Java Swing
    └── test/java/com/cafeteria/
        ├── modelos/
        │   ├── ProductoTest.java                           # Pruebas de herencia, polimorfismo e invariantes
        │   └── CalculadoraDescuentoTest.java               # Pruebas de reglas estándar, OCP y casos borde
        └── persistencia/
            └── ConexionBDEnvTest.java                      # Pruebas de lectura de configuración .env
```

---

## Diagrama de clases (UML)

```mermaid
classDiagram
    class Producto {
        <<abstract>>
        -String nombre
        -double precioBase
        +getNombre() String
        +getPrecioBase() double
        +calcularPrecioFinal()* double
        +getCategoria()* String
    }

    class Bebida {
        -String tamanio
        +getTamanio() String
        +calcularPrecioFinal() double
        +getCategoria() String
    }

    class Comida {
        -boolean esCaliente
        +isEsCaliente() boolean
        +calcularPrecioFinal() double
        +getCategoria() String
    }

    class ReglaDescuento {
        <<interface>>
        <<FunctionalInterface>>
        +calcularDescuento(double montoTotal) double
    }

    class ResultadoDescuento {
        -double montoOriginal
        -double descuentoAplicado
        -double montoFinal
        -String nombreRegla
        +tieneDescuento() boolean
    }

    class CalculadoraDescuento {
        +REGLA_ESTANDAR$ ReglaDescuento
        +REGLA_CLIENTE_FRECUENTE$ ReglaDescuento
        +calcular(double montoTotal) ResultadoDescuento
        +calcularConRegla(double, ReglaDescuento, String) ResultadoDescuento
    }

    class ConexionBD {
        -String urlConexion
        -String usuario
        -String password
        +verificarConexion() String
        +registrarDescuento(ResultadoDescuento) String
    }

    class VentanaCafeteria {
        -CalculadoraDescuento calculadora
        -ConexionBD conexionBD
    }

    Producto <|-- Bebida
    Producto <|-- Comida
    CalculadoraDescuento --> ReglaDescuento : usa
    CalculadoraDescuento ..> ResultadoDescuento : crea
    ConexionBD ..> ResultadoDescuento : persiste
    VentanaCafeteria --> CalculadoraDescuento : delega
    VentanaCafeteria --> ConexionBD : delega
```

---

## Requisitos

- **Java JDK 17 o superior** (verificado con JDK 21 y JDK 25 LTS).
- **Apache Maven 3.9+**.
- **MySQL 8+** *(opcional: el cálculo de descuentos y todas las pruebas unitarias funcionan sin necesidad de tener MySQL activo).*

---

## Configuración de base de datos (opcional)

1. Copia `.env.example` a `.env` en la raíz del proyecto y completa tus credenciales locales:
   ```env
   DB_URL=jdbc:mysql://localhost:3306/cafeteria_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   DB_USER=root
   DB_PASSWORD=tu_password_local
   ```
2. *(Opcional)* Ejecuta `db/Script_inicial.sql` en MySQL — la aplicación también crea automáticamente la tabla `historial_descuentos` al verificar la conexión.

---

## Compilación, pruebas y ejecución

### Ejecutar pruebas unitarias (JUnit 5)
```bash
mvn test
```

### Ejecutar la aplicación de escritorio (Swing)
```bash
mvn compile exec:java
```

### Empaquetar el proyecto
```bash
mvn package
```

---

## Tecnologías utilizadas

- **Java 17+** (POO, `@FunctionalInterface`, expresiones lambda, `java.nio.file`)
- **Apache Maven** (gestión de dependencias y ciclo de construcción)
- **JUnit 5 (Jupiter)** (pruebas unitarias)
- **Java Swing** (interfaz gráfica de escritorio)
- **JDBC + MySQL Connector/J** (`PreparedStatement`, `try-with-resources`)
- **GitHub Actions** (integración continua)
