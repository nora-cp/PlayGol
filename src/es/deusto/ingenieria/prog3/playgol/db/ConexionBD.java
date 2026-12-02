package es.deusto.ingenieria.prog3.playgol.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

	 private static final String RUTA_DB = "resources/db/playgol.db";
	 private static final String URL = "jdbc:sqlite:" + RUTA_DB;
	
    public static Connection conectar() throws SQLException {
    	
    	 try {
             Path carpeta = Paths.get(RUTA_DB).getParent();
             if (carpeta != null) {
                 Files.createDirectories(carpeta);
             }
         } catch (IOException e) {
             throw new SQLException("No se pudo crear la carpeta de la base de datos: " + e.getMessage(), e);
         }

        Connection con = DriverManager.getConnection(URL);

        try (Statement stmt = con.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }

        return con;
    }

    public static void cerrar(Connection conexion) {

        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println(
                    "Error al cerrar la conexión: " + e.getMessage()
                );
            }
        }
    }
}
