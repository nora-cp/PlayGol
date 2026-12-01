package es.deusto.ingenieria.prog3.playgol.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class CrearTablas {

	public static void crear() {

		try (Connection con = ConexionBD.conectar(); Statement stmt = con.createStatement()) {

			// Tabla de usuarios
			stmt.executeUpdate("CREATE TABLE IF NOT EXISTS usuario (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "nombre TEXT NOT NULL, " + "nombreUsuario TEXT NOT NULL UNIQUE, " + "contrasena TEXT NOT NULL)");

			// Tabla de torneos
			stmt.executeUpdate("CREATE TABLE IF NOT EXISTS torneo (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "nombre TEXT NOT NULL, " + "temporada TEXT NOT NULL, " + "estado TEXT NOT NULL)");

			// Tabla de equipos
			stmt.executeUpdate("CREATE TABLE IF NOT EXISTS equipo (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "nombre TEXT NOT NULL, " + "ciudad TEXT NOT NULL, " + "torneo_id INTEGER, "
					+ "FOREIGN KEY (torneo_id) REFERENCES torneo(id))");

			// Tabla de partidos
			stmt.executeUpdate("CREATE TABLE IF NOT EXISTS partido (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "torneo_id INTEGER, " + "equipo_local_id INTEGER, " + "equipo_visitante_id INTEGER, "
					+ "fecha TEXT, " + "goles_local INTEGER DEFAULT 0, " + "goles_visitante INTEGER DEFAULT 0, "
					+ "jugado INTEGER DEFAULT 0, " + "FOREIGN KEY (torneo_id) REFERENCES torneo(id), "
					+ "FOREIGN KEY (equipo_local_id) REFERENCES equipo(id), "
					+ "FOREIGN KEY (equipo_visitante_id) REFERENCES equipo(id))");

			// Crear usuario inicial si no existe
			String sql = "INSERT OR IGNORE INTO usuario " + "(nombre, nombreUsuario, contrasena) " + "VALUES (?, ?, ?)";

			try (PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setString(1, "Administrador");
				ps.setString(2, "admin");
				ps.setString(3, "1234");

				ps.executeUpdate();
			}

			System.out.println("Base de datos y tablas preparadas correctamente.");

		} catch (SQLException e) {

			System.err.println("Error al preparar la base de datos: " + e.getMessage());
		}
	}
}
