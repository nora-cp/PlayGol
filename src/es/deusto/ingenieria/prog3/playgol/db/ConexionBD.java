package es.deusto.ingenieria.prog3.playgol.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:playgol.db";

    public static Connection conectar() throws SQLException {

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
