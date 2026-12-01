package es.deusto.ingenieria.prog3.playgol.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;
import java.util.List;
import javax.swing.table.TableRowSorter;
import es.deusto.ingenieria.prog3.playgol.db.EquipoDAO;
import es.deusto.ingenieria.prog3.playgol.db.TorneoDAO;
import es.deusto.ingenieria.prog3.playgol.gui.modelo.ModeloTablaEquipos;
import es.deusto.ingenieria.prog3.playgol.gui.renderer.RendererEquipos;

public class PanelEquipos extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTable tablaEquipos;
	private ModeloTablaEquipos modelo;
	private EquipoDAO equipoDAO;
	private TorneoDAO torneoDAO;

	public PanelEquipos() {
		equipoDAO = new EquipoDAO();
		torneoDAO = new TorneoDAO();

		setLayout(new BorderLayout(10, 10));

		JLabel lblTitulo = new JLabel("GESTIÓN DE EQUIPOS");

		JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));

		panelSuperior.add(lblTitulo);

		// Tabla

		cargarDatos();

		modelo = new ModeloTablaEquipos(DatosCompeticion.equipos);

		tablaEquipos = new JTable(modelo);

		tablaEquipos.setRowSorter(new TableRowSorter<>(modelo));

		RendererEquipos renderer = new RendererEquipos();
		tablaEquipos.setDefaultRenderer(Object.class, renderer);
		tablaEquipos.setDefaultRenderer(Integer.class, renderer);

		JScrollPane scroll = new JScrollPane(tablaEquipos);

		// Botones

		JButton btnAnadir = new JButton("Añadir");
		JButton btnModificar = new JButton("Modificar");
		JButton btnEliminar = new JButton("Eliminar");
		JButton btnConsultar = new JButton("Consultar");

		JPanel panelBotones = new JPanel();
		panelBotones.add(btnAnadir);
		panelBotones.add(btnModificar);
		panelBotones.add(btnEliminar);
		panelBotones.add(btnConsultar);

		btnAnadir.addActionListener(e -> anadirEquipo());
		btnModificar.addActionListener(e -> modificarEquipo());
		btnEliminar.addActionListener(e -> eliminarEquipo());
		btnConsultar.addActionListener(e -> consultarEquipo());

		add(panelSuperior, BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);

	}

	// CARGAR EQUIPOS Y TORNEOS DESDE LA BASE DE DATOS
	private void cargarDatos() {
		List<Torneo> torneos = torneoDAO.listar();
		DatosCompeticion.torneos.clear();
		DatosCompeticion.torneos.addAll(torneos);

		List<Equipo> equipos = equipoDAO.listar();
		DatosCompeticion.equipos.clear();
		DatosCompeticion.equipos.addAll(equipos);

	}

	// AÑADIR EQUIPO
	private void anadirEquipo() {

		DatosCompeticion.torneos.clear();
		DatosCompeticion.torneos.addAll(torneoDAO.listar());

		if (DatosCompeticion.torneos.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Primero debes crear un torneo.");
			return;
		}

		JTextField txtNombre = new JTextField();
		JTextField txtCiudad = new JTextField();

		JComboBox<Torneo> comboTorneos = new JComboBox<>(DatosCompeticion.torneos.toArray(new Torneo[0]));

		JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

		panel.add(new JLabel("Nombre:"));
		panel.add(txtNombre);

		panel.add(new JLabel("Ciudad:"));
		panel.add(txtCiudad);

		panel.add(new JLabel("Torneo:"));
		panel.add(comboTorneos);

		int opcion = JOptionPane.showConfirmDialog(this, panel, "Añadir equipo", JOptionPane.OK_CANCEL_OPTION);

		if (opcion == JOptionPane.OK_OPTION) {

			String nombre = txtNombre.getText().trim();
			String ciudad = txtCiudad.getText().trim();
			Torneo torneo = (Torneo) comboTorneos.getSelectedItem();

			if (nombre.isEmpty() || ciudad.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Debes rellenar el nombre y la ciudad.");
				return;
			}

			if (torneo == null) {
				JOptionPane.showMessageDialog(this, "Debes seleccionar un torneo.");
				return;
			}

			Equipo equipo = new Equipo(0, nombre, ciudad, torneo);
			equipoDAO.insertar(equipo);

			if (equipo.getId() > 0) {
				cargarDatos();
				modelo.actualizarTabla();

				JOptionPane.showMessageDialog(this, "Equipo añadido correctamente.");
			} else {
				JOptionPane.showMessageDialog(this,
						"No se ha podido añadir el equipo. Comprueba la conexión con la base de datos.");
			}
		}
	}

	// MODIFICAR EQUIPO
	private void modificarEquipo() {
		Equipo equipo = obtenerEquipoSeleccionado();

		if (equipo == null) {
			return;
		}

		JTextField txtNombre = new JTextField(equipo.getNombre());
		JTextField txtCiudad = new JTextField(equipo.getCiudad());

		JComboBox<Torneo> comboTorneos = new JComboBox<>(torneoDAO.listar().toArray(new Torneo[0]));

		if (equipo.getTorneo() != null) {
			for (int i = 0; i < comboTorneos.getItemCount(); i++) {
				Torneo torneoCombo = comboTorneos.getItemAt(i);

				if (torneoCombo.getId() == equipo.getTorneo().getId()) {
					comboTorneos.setSelectedIndex(i);
					break;
				}
			}
		}

		JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

		panel.add(new JLabel("Nombre:"));
		panel.add(txtNombre);

		panel.add(new JLabel("Ciudad:"));
		panel.add(txtCiudad);

		panel.add(new JLabel("Torneo:"));
		panel.add(comboTorneos);

		int opcion = JOptionPane.showConfirmDialog(this, panel, "Modificar equipo", JOptionPane.OK_CANCEL_OPTION);

		if (opcion != JOptionPane.OK_OPTION) {
			return;
		}

		String nombre = txtNombre.getText().trim();
		String ciudad = txtCiudad.getText().trim();
		Torneo torneo = (Torneo) comboTorneos.getSelectedItem();

		if (nombre.isEmpty() || ciudad.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Los campos no pueden estar vacios.");
			return;
		}

		if (torneo == null) {
			JOptionPane.showMessageDialog(this, "Debes seleccionar un torneo.");
			return;

		}

		equipo.setNombre(nombre);
		equipo.setCiudad(ciudad);
		equipo.setTorneo(torneo);

		equipoDAO.modificar(equipo);

		cargarDatos();

		modelo.actualizarTabla();

		JOptionPane.showMessageDialog(this, "Equipo modificado correctamente");

	}

	// ELIMINAR EQUIPO
	private void eliminarEquipo() {

		Equipo equipo = obtenerEquipoSeleccionado();

		if (equipo == null) {
			return;
		}

		int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres eliminar el equipo?", "Eliminar equipo",
				JOptionPane.YES_NO_OPTION);

		if (opcion == JOptionPane.YES_OPTION) {

			equipoDAO.eliminar(equipo.getId());

			cargarDatos();
			modelo.actualizarTabla();

			if (buscarEquipo(equipo.getId()) != null) {
				JOptionPane.showMessageDialog(this, "No se puede eliminar equipo porque tiene partidos asociados.");

			} else {
				JOptionPane.showMessageDialog(this, "Equipo eliminado correctamente");
			}

		}
	}

	// CONSULTAR EQUIPO
	private void consultarEquipo() {

		Equipo equipo = obtenerEquipoSeleccionado();

		if (equipo == null) {
			return;
		}

		String nombreTorneo = "-";

		if (equipo.getTorneo() != null) {
			nombreTorneo = equipo.getTorneo().getNombre();
		}

		JOptionPane
				.showMessageDialog(this,
						"ID: " + equipo.getId() + "\nNombre: " + equipo.getNombre() + "\nCiudad: " + equipo.getCiudad()
								+ "\nTorneo: " + nombreTorneo,
						"Información del equipo", JOptionPane.INFORMATION_MESSAGE);
	}

	// BUSCAR EQUIPO POR ID
	private Equipo buscarEquipo(int id) {

		for (Equipo equipo : DatosCompeticion.equipos) {
			if (equipo.getId() == id) {
				return equipo;
			}
		}

		return null;
	}

	private Equipo obtenerEquipoSeleccionado() {
		int fila = tablaEquipos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un equipo de la tabla.");
			return null;
		}
		return modelo.getEquipoAt(tablaEquipos.convertRowIndexToModel(fila));
	}

	// ACTUALIZAR TABLA
	public void actualizarTabla() {

		cargarDatos();
		if (modelo != null) {
			modelo.actualizarTabla();
		}
	}
}
