package es.deusto.ingenieria.prog3.playgol.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class PanelTorneos extends JPanel {

	private JTable tablaTorneos;
	private DefaultTableModel modelo;

	public PanelTorneos() {

		setLayout(new BorderLayout(10, 10));
		JLabel lblTitulo = new JLabel("GESTION DE TORNEOS");

		JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelSuperior.add(lblTitulo);

		// Tabla

		String[] columnas = { "ID", "Nombre", "Temporada", "Estado" };

		modelo = new DefaultTableModel(null, columnas) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tablaTorneos = new JTable(modelo);

		JScrollPane scroll = new JScrollPane(tablaTorneos);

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

		// AÑADIR TORNEO
		btnAnadir.addActionListener(e -> anadirTorneo());

		// MODIFICAR TORNEO
		btnModificar.addActionListener(e -> modificarTorneo());

		// ELIMINAR TORNEO
		btnEliminar.addActionListener(e -> eliminarTorneo());

		// CONSULTAR TORNEO
		btnConsultar.addActionListener(e -> consultarTorneo());

		add(panelSuperior, BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
		
	}

	private void anadirTorneo() {

		JTextField txtNombre = new JTextField();
		JTextField txtTemporada = new JTextField();

		String[] estados = { "Pendiente", "En curso", "Finalizado" };

		javax.swing.JComboBox<String> comboEstado = new javax.swing.JComboBox<>(estados);

		JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

		panel.add(new JLabel("Nombre:"));
		panel.add(txtNombre);

		panel.add(new JLabel("Temporada:"));
		panel.add(txtTemporada);

		panel.add(new JLabel("Estado:"));
		panel.add(comboEstado);

		int opcion = JOptionPane.showConfirmDialog(this, panel, "Añadir torneo", JOptionPane.OK_CANCEL_OPTION);

		if (opcion == JOptionPane.OK_OPTION) {

			String nombre = txtNombre.getText().trim();
			String temporada = txtTemporada.getText().trim();
			String estado = comboEstado.getSelectedItem().toString();

			if (nombre.isEmpty() || temporada.isEmpty()) {

				JOptionPane.showMessageDialog(this, "Debes rellenar nombre y temporada.");

				return;
			}

			int id = obtenerNuevoID();

			modelo.addRow(new Object[] { id, nombre, temporada, estado });
		}
	}

	private void modificarTorneo() {

		int fila = tablaTorneos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un torneo.");
			return;
		}

		JTextField txtNombre = new JTextField(modelo.getValueAt(fila, 1).toString());

		JTextField txtTemporada = new JTextField(modelo.getValueAt(fila, 2).toString());

		String[] estados = { "Pendiente", "En curso", "Finalizado" };

		javax.swing.JComboBox<String> comboEstado = new javax.swing.JComboBox<>(estados);

		comboEstado.setSelectedItem(modelo.getValueAt(fila, 3).toString());

		JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

		panel.add(new JLabel("Nombre:"));
		panel.add(txtNombre);

		panel.add(new JLabel("Temporada:"));
		panel.add(txtTemporada);

		panel.add(new JLabel("Estado:"));
		panel.add(comboEstado);

		int opcion = JOptionPane.showConfirmDialog(this, panel, "Modificar torneo", JOptionPane.OK_CANCEL_OPTION);

		if (opcion == JOptionPane.OK_OPTION) {

			if (txtNombre.getText().trim().isEmpty() || txtTemporada.getText().trim().isEmpty()) {

				JOptionPane.showMessageDialog(this, "Los campos no pueden estar vacíos.");
				return;
			}

			modelo.setValueAt(txtNombre.getText().trim(), fila, 1);
			modelo.setValueAt(txtTemporada.getText().trim(), fila, 2);
			modelo.setValueAt(comboEstado.getSelectedItem(), fila, 3);
		}
	}

	private void eliminarTorneo() {

		int fila = tablaTorneos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un torneo.");
			return;
		}

		int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres eliminar el torneo?", "Eliminar torneo",
				JOptionPane.YES_NO_OPTION);

		if (opcion == JOptionPane.YES_OPTION) {
			modelo.removeRow(fila);
		}
	}

	private void consultarTorneo() {

		int fila = tablaTorneos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un torneo.");
			return;
		}

		JOptionPane.showMessageDialog(this,
				"ID: " + modelo.getValueAt(fila, 0) + "\nNombre: " + modelo.getValueAt(fila, 1) + "\nTemporada: "
						+ modelo.getValueAt(fila, 2) + "\nEstado: " + modelo.getValueAt(fila, 3),
				"Información del torneo", JOptionPane.INFORMATION_MESSAGE);
	}

	private int obtenerNuevoID() {

		int max = 0;

		for (int i = 0; i < modelo.getRowCount(); i++) {

			int id = Integer.parseInt(modelo.getValueAt(i, 0).toString());

			if (id > max) {
				max = id;
			}
		}
		return max + 1;
	}
}
