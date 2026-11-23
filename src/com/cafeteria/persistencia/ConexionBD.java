package com.cafeteria.persistencia;

import com.cafeteria.modelo.ResultadoDescuento;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestiona la conexion JDBC a la base de datos local en MySQL y las operaciones
 * basicas de persistencia.
 *
 * Utiliza try-with-resources en todas las operaciones para garantizar el cierre
 * automatico de conexiones, sentencias y resultados, y captura SQLException de
 * forma controlada sin acoplarse a la interfaz grafica.
 */
public class ConexionBD {

    public static final String URL_DEFECTO =
            "jdbc:mysql://localhost:3306/cafeteria_db"
                    + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static final String USUARIO_DEFECTO = "root";
    public static final String PASSWORD_DEFECTO = "";

    private final String urlConexion;
    private final String usuario;
    private final String password;

    /**
     * Crea la configuracion tomando las variables de entorno DB_URL, DB_USER y DB_PASSWORD
     * si estan definidas; en caso contrario utiliza los valores locales por defecto.
     */
    public ConexionBD() {
        this(
                obtenerVariable("DB_URL", URL_DEFECTO),
                obtenerVariable("DB_USER", USUARIO_DEFECTO),
                obtenerVariable("DB_PASSWORD", PASSWORD_DEFECTO)
        );
    }

    public ConexionBD(String urlConexion, String usuario, String password) {
        this.urlConexion = urlConexion;
        this.usuario = usuario;
        this.password = password;
    }

    private static String obtenerVariable(String nombre, String valorDefecto) {
        String valor = System.getenv(nombre);
        return (valor != null && !valor.trim().isEmpty()) ? valor.trim() : valorDefecto;
    }

    /**
     * Intenta establecer una conexion con la base de datos MySQL y ejecutar
     * una consulta simple de verificacion.
     *
     * @return mensaje descriptivo con el estado de la conexion o el error capturado.
     */
    public String verificarConexion() {
        String sqlCrearTabla = "CREATE TABLE IF NOT EXISTS historial_descuentos ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "monto_original DECIMAL(10,2) NOT NULL, "
                + "descuento DECIMAL(10,2) NOT NULL, "
                + "monto_final DECIMAL(10,2) NOT NULL, "
                + "regla VARCHAR(120) NOT NULL, "
                + "fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        try (Connection conexion = DriverManager.getConnection(urlConexion, usuario, password);
             Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate(sqlCrearTabla);

            try (ResultSet resultado = sentencia.executeQuery("SELECT COUNT(*) FROM historial_descuentos")) {
                int totalRegistros = resultado.next() ? resultado.getInt(1) : 0;
                return "[BD] Conexion exitosa a MySQL (cafeteria_db).\n"
                        + "[BD] Recursos cerrados automaticamente con try-with-resources.\n"
                        + "[BD] Registros en historial_descuentos: " + totalRegistros;
            }
        } catch (SQLException e) {
            return "[BD - ERROR] No fue posible conectar con MySQL.\n"
                    + "Detalle SQLException: " + e.getMessage() + "\n"
                    + "Nota: El calculo de descuentos sigue disponible. Verifique que el servicio MySQL este activo, "
                    + "las credenciales (DB_USER / DB_PASSWORD) y que mysql-connector-j.jar este en el classpath.";
        }
    }

    /**
     * Intenta guardar un calculo de descuento en la base de datos MySQL.
     *
     * @param resultado resultado del calculo de descuento a persistir.
     * @return mensaje con el estado del guardado.
     */
    public String registrarDescuento(ResultadoDescuento resultado) {
        String sqlInsertar = "INSERT INTO historial_descuentos "
                + "(monto_original, descuento, monto_final, regla) VALUES (?, ?, ?, ?)";

        try (Connection conexion = DriverManager.getConnection(urlConexion, usuario, password);
             PreparedStatement ps = conexion.prepareStatement(sqlInsertar)) {

            ps.setDouble(1, resultado.getMontoOriginal());
            ps.setDouble(2, resultado.getDescuentoAplicado());
            ps.setDouble(3, resultado.getMontoFinal());
            ps.setString(4, resultado.getNombreRegla());
            ps.executeUpdate();
            return "[BD] Calculo guardado correctamente en MySQL (historial_descuentos).";
        } catch (SQLException e) {
            return "[BD - AVISO] No se registro en BD (SQLException: " + e.getMessage() + ").";
        }
    }
}
