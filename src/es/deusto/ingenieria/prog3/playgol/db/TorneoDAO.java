package es.deusto.ingenieria.prog3.playgol.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import es.deusto.ingenieria.prog3.playgol.domain.Torneo;

public class TorneoDAO {

	// Insertar torneo

	public void insertar(Torneo torneo) {
		String sql = "INSERT INTO torneo (nombre, temporada, estado) VALUES (?, ?, ?)";

		try (Connection con = ConexionBD.conectar();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, torneo.getNombre());
			ps.setString(2, torneo.getTemporada());
			ps.setString(3, torneo.getEstado());

			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					torneo.setId(rs.getInt(1));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// Listar todos los torneos
	public List<Torneo> listar() {

		List<Torneo> torneos = new ArrayList<>();
		String sql = "SELECT * FROM torneo";

		try (Connection con = ConexionBD.conectar();
				Statement stmt = con.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {

				Torneo torneo = new Torneo(rs.getInt("id"), rs.getString("nombre"), rs.getString("temporada"),
						rs.getString("estado"));

				torneos.add(torneo);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return torneos;
	}

	// Modificar torneo
	public void modificar(Torneo torneo) {

		String sql = "UPDATE torneo SET nombre=?, temporada=?, estado=? WHERE id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, torneo.getNombre());
			ps.setString(2, torneo.getTemporada());
			ps.setString(3, torneo.getEstado());
			ps.setInt(4, torneo.getId());
			ps.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// Eliminar torneo
	public void eliminar(int id) {
		String sql = "DELETE FROM torneo WHERE id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			ps.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// Buscar torneo por id
	public Torneo buscarPorId(int id) {
		String sql = "SELECT * FROM torneo WHERE id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new Torneo(rs.getInt("id"), rs.getString("nombre"), rs.getString("temporada"),
							rs.getString("estado"));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return null;
	}

}
