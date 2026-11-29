package es.deusto.ingenieria.prog3.playgol.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import es.deusto.ingenieria.prog3.playgol.domain.Usuario;

public class UsuarioDAO {

	// INSERTAR USUARIO
	public void insertar(Usuario usuario) {

		String sql = "INSERT INTO usuario (nombre, nombreUsuario, contrasena) VALUES (?, ?, ?)";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, usuario.getNombre());
			ps.setString(2, usuario.getNombreUsuario());
			ps.setString(3, usuario.getContrasena());

			ps.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// LISTAR USUARIOS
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
			e.printStackTrace();
		}

		return usuarios;
	}

	// BUSCAR USUARIO POR NOMBRE DE USUARIO
	public Usuario buscarPorNombreUsuario(String nombreUsuario) {

		String sql = "SELECT * FROM usuario WHERE nombreUsuario=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, nombreUsuario);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {

					return new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("nombreUsuario"),
							rs.getString("contrasena"));
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return null;
	}

	// VALIDAR LOGIN
	public Usuario validarLogin(String nombreUsuario, String contrasena) {

		String sql = "SELECT * FROM usuario WHERE nombreUsuario=? AND contrasena=?";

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
			e.printStackTrace();
		}

		return null;
	}
}
