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

		// AÑADIR
		btnAnadir.addActionListener(e -> {

			DialogoEquipo dialogo = new DialogoEquipo(
					javax.swing.SwingUtilities.getWindowAncestor(this) instanceof javax.swing.JFrame
							? (javax.swing.JFrame) javax.swing.SwingUtilities.getWindowAncestor(this)
							: null);

			dialogo.setVisible(true);

			if (dialogo.isAceptado()) {

				int id = modelo.getRowCount() + 1;

				modelo.addRow(new Object[] { id, dialogo.getNombreEquipo(), dialogo.getCiudadEquipo(), "-" });
			}
		});

		// MODIFICAR
		btnModificar.addActionListener(e -> {

			int fila = tablaEquipos.getSelectedRow();

			if (fila == -1) {
				JOptionPane.showMessageDialog(this, "Selecciona un equipo.");
				return;
			}

			String nombreActual = modelo.getValueAt(fila, 1).toString();
			String ciudadActual = modelo.getValueAt(fila, 2).toString();

			String nuevoNombre = JOptionPane.showInputDialog(this, "Nuevo nombre:", nombreActual);

			if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
				return;
			}

			String nuevaCiudad = JOptionPane.showInputDialog(this, "Nueva ciudad:", ciudadActual);

			if (nuevaCiudad == null || nuevaCiudad.trim().isEmpty()) {
				return;
			}

			modelo.setValueAt(nuevoNombre.trim(), fila, 1);
			modelo.setValueAt(nuevaCiudad.trim(), fila, 2);
		});

		// ELIMINAR
		btnEliminar.addActionListener(e -> {

			int fila = tablaEquipos.getSelectedRow();

			if (fila == -1) {
				JOptionPane.showMessageDialog(this, "Selecciona un equipo.");
				return;
			}

			int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar este equipo?", "Confirmar eliminación",
					JOptionPane.YES_NO_OPTION);

			if (respuesta == JOptionPane.YES_OPTION) {
				modelo.removeRow(fila);
			}
		});

		// CONSULTAR
		btnConsultar.addActionListener(e -> {

			int fila = tablaEquipos.getSelectedRow();

			if (fila == -1) {
				JOptionPane.showMessageDialog(this, "Selecciona un equipo.");
				return;
			}

			JOptionPane.showMessageDialog(this,
					"ID: " + modelo.getValueAt(fila, 0) + "\nNombre: " + modelo.getValueAt(fila, 1) + "\nCiudad: "
							+ modelo.getValueAt(fila, 2) + "\nTorneo: " + modelo.getValueAt(fila, 3),
					"Información del equipo", JOptionPane.INFORMATION_MESSAGE);
		});

		add(panelSuperior, BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
	}

}
