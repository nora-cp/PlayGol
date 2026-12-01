
package es.deusto.ingenieria.prog3.playgol.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import es.deusto.ingenieria.prog3.playgol.domain.Usuario;

public class UsuarioDAO {

	// Insertar usuario
	public boolean insertar(Usuario usuario) {

		String sql = "INSERT INTO usuario (nombre, nombreUsuario, contrasena) " + "VALUES (?, ?, ?)";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, usuario.getNombre());
			ps.setString(2, usuario.getNombreUsuario());
			ps.setString(3, usuario.getContrasena());

			return ps.executeUpdate() > 0;

		} catch (SQLException e) {

			System.err.println("Error al insertar usuario: " + e.getMessage());

			return false;
		}
	}

	// Listar usuarios
	public List<Usuario> listar() {

		List<Usuario> usuarios = new ArrayList<>();

		String sql = "SELECT * FROM usuario";

		try (Connection con = ConexionBD.conectar();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {

				Usuario usuario = new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("nombreUsuario"),
						rs.getString("contrasena"));

				usuarios.add(usuario);
			}

		} catch (SQLException e) {

			System.err.println("Error al consultar usuarios: " + e.getMessage());
		}

		return usuarios;
	}

	// Buscar usuario por nombre de usuario
	public Usuario buscarPorNombreUsuario(String nombreUsuario) {

		String sql = "SELECT * FROM usuario WHERE nombreUsuario = ?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, nombreUsuario);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {

					return new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("nombreUsuario"),
							rs.getString("contrasena"));
				}
			}

		} catch (SQLException e) {

			System.err.println("Error al buscar usuario: " + e.getMessage());
		}

		return null;
	}

	// Validar login
	public Usuario validarLogin(String nombreUsuario, String contrasena) {

		String sql = "SELECT * FROM usuario " + "WHERE nombreUsuario = ? AND contrasena = ?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, nombreUsuario);
			ps.setString(2, contrasena);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {

					return new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("nombreUsuario"),
							rs.getString("contrasena"));
				}
			}

		} catch (SQLException e) {

			System.err.println("Error al validar el login: " + e.getMessage());
		}

		return null;
	}
}