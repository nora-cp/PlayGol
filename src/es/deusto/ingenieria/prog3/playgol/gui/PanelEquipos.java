package es.deusto.ingenieria.prog3.playgol.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;

public class PanelEquipos extends JPanel {

	private JTable tablaEquipos;
	private DefaultTableModel modelo;

	public PanelEquipos() {
		setLayout(new BorderLayout(10, 10));

		JLabel lblTitulo = new JLabel("GESTION DE EQUIPOS");

		JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));

		panelSuperior.add(lblTitulo);

		// Tabla

		String[] columnas = { "ID", "Nombre", "Ciudad", "Torneo" };

		modelo = new DefaultTableModel(null, columnas) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tablaEquipos = new JTable(modelo);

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

		actualizarTabla();

	}

	// AÑADIR EQUIPO
	private void anadirEquipo() {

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

			int id = obtenerNuevoID();

			Equipo equipo = new Equipo(id, nombre, ciudad, torneo);

			DatosCompeticion.equipos.add(equipo);
			torneo.agregarEquipo(equipo);

			actualizarTabla();

			JOptionPane.showMessageDialog(this, "Equipo añadido correctamente.");
		}
	}

	// MODIFICAR EQUIPO
	private void modificarEquipo() {

		int fila = tablaEquipos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un equipo.");
			return;
		}

		int id = Integer.parseInt(modelo.getValueAt(fila, 0).toString());

		Equipo equipo = buscarEquipo(id);

		if (equipo == null) {
			return;
		}

		JTextField txtNombre = new JTextField(equipo.getNombre());
		JTextField txtCiudad = new JTextField(equipo.getCiudad());

		JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));

		panel.add(new JLabel("Nombre:"));
		panel.add(txtNombre);

		panel.add(new JLabel("Ciudad:"));
		panel.add(txtCiudad);

		int opcion = JOptionPane.showConfirmDialog(this, panel, "Modificar equipo", JOptionPane.OK_CANCEL_OPTION);

		if (opcion == JOptionPane.OK_OPTION) {

			String nombre = txtNombre.getText().trim();
			String ciudad = txtCiudad.getText().trim();

			if (nombre.isEmpty() || ciudad.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Los campos no pueden estar vacíos.");
				return;
			}

			equipo.setNombre(nombre);
			equipo.setCiudad(ciudad);

			actualizarTabla();

			JOptionPane.showMessageDialog(this, "Equipo modificado correctamente.");
		}
	}

	// ELIMINAR EQUIPO
	private void eliminarEquipo() {

		int fila = tablaEquipos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un equipo.");
			return;
		}

		int id = Integer.parseInt(modelo.getValueAt(fila, 0).toString());

		Equipo equipo = buscarEquipo(id);

		if (equipo == null) {
			return;
		}

		int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres eliminar el equipo?", "Eliminar equipo",
				JOptionPane.YES_NO_OPTION);

		if (opcion == JOptionPane.YES_OPTION) {

			DatosCompeticion.equipos.remove(equipo);

			if (equipo.getTorneo() != null) {
				equipo.getTorneo().eliminarEquipo(equipo);
			}

			actualizarTabla();

			JOptionPane.showMessageDialog(this, "Equipo eliminado correctamente.");
		}
	}

	// CONSULTAR EQUIPO
	private void consultarEquipo() {

		int fila = tablaEquipos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un equipo.");
			return;
		}

		int id = Integer.parseInt(modelo.getValueAt(fila, 0).toString());

		Equipo equipo = buscarEquipo(id);

		if (equipo != null) {

			String nombreTorneo = "-";

			if (equipo.getTorneo() != null) {
				nombreTorneo = equipo.getTorneo().getNombre();
			}

			JOptionPane.showMessageDialog(
					this, "ID: " + equipo.getId() + "\nNombre: " + equipo.getNombre() + "\nCiudad: "
							+ equipo.getCiudad() + "\nTorneo: " + nombreTorneo,
					"Información del equipo", JOptionPane.INFORMATION_MESSAGE);
		}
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

	// OBTENER NUEVO ID
	private int obtenerNuevoID() {

		int max = 0;

		for (Equipo equipo : DatosCompeticion.equipos) {
			if (equipo.getId() > max) {
				max = equipo.getId();
			}
		}

		return max + 1;
	}

	// ACTUALIZAR TABLA
	public void actualizarTabla() {

		modelo.setRowCount(0);

		for (Equipo equipo : DatosCompeticion.equipos) {

			String nombreTorneo = "-";

			if (equipo.getTorneo() != null) {
				nombreTorneo = equipo.getTorneo().getNombre();
			}

			modelo.addRow(new Object[] { equipo.getId(), equipo.getNombre(), equipo.getCiudad(), nombreTorneo });
		}
	}
}
