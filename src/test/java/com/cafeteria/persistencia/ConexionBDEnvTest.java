package com.cafeteria.persistencia;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConexionBDEnvTest {

    @Test
    @DisplayName("cargarArchivoEnv parsea claves, ignora comentarios y limpia comillas")
    void cargarArchivoEnvParseaCorrectamente(@TempDir Path tempDir) throws IOException {
        Path envFile = tempDir.resolve(".env");
        String contenido = String.join("\n",
                "# Comentario de prueba",
                "",
                "DB_URL=\"jdbc:mysql://localhost:3306/cafeteria_test\"",
                "DB_USER='cafeteria_user'",
                "DB_PASSWORD=secreto_local",
                "LINEA_SIN_IGUAL"
        );
        Files.writeString(envFile, contenido, StandardCharsets.UTF_8);

        Map<String, String> valores = ConexionBD.cargarArchivoEnv(envFile.toString());

        assertEquals(3, valores.size());
        assertEquals("jdbc:mysql://localhost:3306/cafeteria_test", valores.get("DB_URL"));
        assertEquals("cafeteria_user", valores.get("DB_USER"));
        assertEquals("secreto_local", valores.get("DB_PASSWORD"));
    }

    @Test
    @DisplayName("cargarArchivoEnv retorna mapa vacio si el archivo no existe")
    void cargarArchivoEnvRetornaVacioSiNoExiste(@TempDir Path tempDir) {
        Path inexistente = tempDir.resolve("no_existe.env");
        Map<String, String> valores = ConexionBD.cargarArchivoEnv(inexistente.toString());
        assertTrue(valores.isEmpty());
    }
}
