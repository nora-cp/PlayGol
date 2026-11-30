package es.deusto.ingenieria.prog3.playgol.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.Partido;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;

public class PartidoDAO {

	// INSERTAR PARTIDO
	public void insertar(Partido partido) {

		String sql = "INSERT INTO partido "
				+ "(torneo_id, equipo_local_id, equipo_visitante_id, fecha, goles_local, goles_visitante, jugado) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";

		try (Connection con = ConexionBD.conectar();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			if (partido.getTorneo() != null) {
				ps.setInt(1, partido.getTorneo().getId());
			} else {
				ps.setNull(1, java.sql.Types.INTEGER);
			}

			ps.setInt(2, partido.getEquipoLocal().getId());
			ps.setInt(3, partido.getEquipoVisitante().getId());

			if (partido.getFecha() != null) {
				ps.setString(4, partido.getFecha().toString());
			} else {
				ps.setNull(4, java.sql.Types.VARCHAR);
			}

			ps.setInt(5, partido.getGolesLocal());
			ps.setInt(6, partido.getGolesVisitante());
			ps.setInt(7, partido.isJugado() ? 1 : 0);

			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					partido.setId(rs.getInt(1));
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// LISTAR TODOS LOS PARTIDOS
	public List<Partido> listar() {

		List<Partido> partidos = new ArrayList<>();

		String sql = "SELECT * FROM partido";

		try (Connection con = ConexionBD.conectar();
				Statement stmt = con.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {

				Partido partido = convertirPartido(rs);
				partidos.add(partido);
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return partidos;
	}

	// MODIFICAR PARTIDO
	public void modificar(Partido partido) {

		String sql = "UPDATE partido SET " + "torneo_id=?, equipo_local_id=?, equipo_visitante_id=?, fecha=?, "
				+ "goles_local=?, goles_visitante=?, jugado=? WHERE id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			if (partido.getTorneo() != null) {
				ps.setInt(1, partido.getTorneo().getId());
			} else {
				ps.setNull(1, java.sql.Types.INTEGER);
			}

			ps.setInt(2, partido.getEquipoLocal().getId());
			ps.setInt(3, partido.getEquipoVisitante().getId());

			if (partido.getFecha() != null) {
				ps.setString(4, partido.getFecha().toString());
			} else {
				ps.setNull(4, java.sql.Types.VARCHAR);
			}

			ps.setInt(5, partido.getGolesLocal());
			ps.setInt(6, partido.getGolesVisitante());
			ps.setInt(7, partido.isJugado() ? 1 : 0);
			ps.setInt(8, partido.getId());

			ps.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// ELIMINAR PARTIDO
	public void eliminar(int id) {

		String sql = "DELETE FROM partido WHERE id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			ps.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// BUSCAR PARTIDO POR ID
	public Partido buscarPorId(int id) {

		String sql = "SELECT * FROM partido WHERE id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {
					return convertirPartido(rs);
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return null;
	}

	// LISTAR PARTIDOS DE UN TORNEO
	public List<Partido> listarPorTorneo(int torneoId) {

		List<Partido> partidos = new ArrayList<>();

		String sql = "SELECT * FROM partido WHERE torneo_id=?";

		try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, torneoId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {
					partidos.add(convertirPartido(rs));
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return partidos;
	}

	// CONVERTIR RESULTADO DE SQL EN OBJETO PARTIDO
	private Partido convertirPartido(ResultSet rs) throws SQLException {

		int id = rs.getInt("id");

		int torneoId = rs.getInt("torneo_id");
		Torneo torneo = null;

		if (!rs.wasNull()) {
			torneo = new TorneoDAO().buscarPorId(torneoId);
		}

		int localId = rs.getInt("equipo_local_id");
		Equipo local = new EquipoDAO().buscarPorId(localId);

		int visitanteId = rs.getInt("equipo_visitante_id");
		Equipo visitante = new EquipoDAO().buscarPorId(visitanteId);

		String fechaTexto = rs.getString("fecha");
		LocalDate fecha = null;

		if (fechaTexto != null && !fechaTexto.isEmpty()) {
			fecha = LocalDate.parse(fechaTexto);
		}

		int golesLocal = rs.getInt("goles_local");
		int golesVisitante = rs.getInt("goles_visitante");
		boolean jugado = rs.getInt("jugado") == 1;

		Partido partido = new Partido(id, torneo, local, visitante, fecha, golesLocal, golesVisitante, jugado);

		// Se asignan también explícitamente, para corregir
		// los valores inicializados por el constructor actual.
		partido.setGolesLocal(golesLocal);
		partido.setGolesVisitante(golesVisitante);
		partido.setJugado(jugado);

		return partido;
	}
}
