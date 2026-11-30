package es.deusto.ingenieria.prog3.playgol.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;

public class EquipoDAO {

	// Insertar equipo

	public void insertar(Equipo equipo) {

		String sql = "INSERT INTO equipo (nombre, ciudad, torneo_id) VALUES (?, ?, ?)";

		try (Connection con = ConexionBD.conectar();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, equipo.getNombre());
			ps.setString(2, equipo.getCiudad());

			if (equipo.getTorneo() != null) {
				ps.setInt(3, equipo.getTorneo().getId());
			} else {
				ps.setNull(3, java.sql.Types.INTEGER);
			}

			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					equipo.setId(rs.getInt(1));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// Listar todos los equipos
	public List<Equipo> listar() {
		List<Equipo> equipos = new ArrayList<>();

		String sql = "SELECT equipo.*, torneo.nombre AS nombre_torneo, " + "torneo.temporada, torneo.estado "
				+ "FROM equipo LEFT JOIN torneo ON equipo.torneo_id = torneo.id";

		try (Connection con = ConexionBD.conectar();
				Statement stmt = con.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				Torneo torneo = null;

				if (rs.getObject("torneo_id") != null) {
					torneo = new Torneo(rs.getInt("torneo_id"), rs.getString("nombre_torneo"),
							rs.getString("temporada"), rs.getString("estado"));
				}

				Equipo equipo = new Equipo(rs.getInt("id"), rs.getString("nombre"), rs.getString("ciudad"), torneo);

				equipos.add(equipo);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return equipos;
	}

	// Modificar equipo
	public void modificar(Equipo equipo) {
		String sql = "UPDATE equipo SET nombre=?, ciudad=?, torneo_id=? WHERE id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, equipo.getNombre());
			ps.setString(2, equipo.getCiudad());

			if (equipo.getTorneo() != null) {
				ps.setInt(3, equipo.getTorneo().getId());
			} else {
				ps.setNull(3, java.sql.Types.INTEGER);
			}

			ps.setInt(4, equipo.getId());
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// eliminar equipo
	public void eliminar(int id) {
		String sql = "DELETE FROM equipo WHERE id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// Buscar equipo por id
	public Equipo buscarPorId(int id) {
		String sql = "SELECT equipo.*, torneo.nombre AS nombre_torneo, " + "torneo.temporada, torneo.estado "
				+ "FROM equipo LEFT JOIN torneo ON equipo.torneo_id = torneo.id " + "WHERE equipo.id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					Torneo torneo = null;
					if (rs.getObject("torneo_id") != null) {

						torneo = new Torneo(rs.getInt("torneo_id"), rs.getString("nombre_torneo"),
								rs.getString("temporada"), rs.getString("estado"));
					}

					return new Equipo(rs.getInt("id"), rs.getString("nombre"), rs.getString("ciudad"), torneo);

				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return null;

	}

	// LISTAR EQUIPOS DE UN TORNEO
	public List<Equipo> listarPorTorneo(int torneoId) {

		List<Equipo> equipos = new ArrayList<>();

		String sql = "SELECT * FROM equipo WHERE torneo_id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, torneoId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {

					Torneo torneo = new TorneoDAO().buscarPorId(torneoId);

					Equipo equipo = new Equipo(rs.getInt("id"), rs.getString("nombre"), rs.getString("ciudad"), torneo);

					equipos.add(equipo);
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return equipos;
	}
}
