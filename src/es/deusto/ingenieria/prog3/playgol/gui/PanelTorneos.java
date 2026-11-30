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
import javax.swing.JComboBox;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;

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

		actualizarTabla();
	}

	private void anadirTorneo() {

		JTextField txtNombre = new JTextField();
		JTextField txtTemporada = new JTextField();

		String[] estados = { "Pendiente", "En curso", "Finalizado" };

		JComboBox<String> comboEstado = new JComboBox<>(estados);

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

			Torneo torneo = new Torneo(
					id,
					nombre,
					temporada,
					estado
				);
			DatosCompeticion.torneos.add(torneo);
			
			actualizarTabla();
			
			JOptionPane.showMessageDialog(
					this,
					"Torneo añadido correctamente"
				);
		}
	}

	private void modificarTorneo() {

		int fila = tablaTorneos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un torneo.");
			return;
			}
			
			int id = Integer.parseInt(
					modelo.getValueAt(fila,  0).toString()
			);
			
			Torneo torneo = buscarTorneo(id);
			
			if (torneo == null) {
				return;
			}
		

		JTextField txtNombre = new JTextField(torneo.getNombre());

		JTextField txtTemporada = new JTextField(torneo.getTemporada());

		String[] estados = { "Pendiente", "En curso", "Finalizado" };

		JComboBox<String> comboEstado = new JComboBox<>(estados);
		comboEstado.setSelectedItem(torneo.getEstado());

		JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

		panel.add(new JLabel("Nombre:"));
		panel.add(txtNombre);

		panel.add(new JLabel("Temporada:"));
		panel.add(txtTemporada);

		panel.add(new JLabel("Estado:"));
		panel.add(comboEstado);

		int opcion = JOptionPane.showConfirmDialog(this, panel, "Modificar torneo", JOptionPane.OK_CANCEL_OPTION);

		if (opcion == JOptionPane.OK_OPTION) {


			String nombre = txtNombre.getText().trim();
			String temporada = txtTemporada.getText().trim();
			
			if (nombre.isEmpty() || temporada.isEmpty()) {
			    JOptionPane.showMessageDialog(
			        this,
			        "Los campos no pueden estar vacíos."
			    );
			    return;
			}
			
			torneo.setNombre(nombre);
			torneo.setTemporada(temporada);
			torneo.setEstado(comboEstado.getSelectedItem().toString());
			
			actualizarTabla();
			
			JOptionPane.showMessageDialog(
					this,
					"Torneo modificado correctamente"
			);
		}
	}

	private void eliminarTorneo() {

		int fila = tablaTorneos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un torneo.");
			return;
		}
		
		int id = Integer.parseInt(
			    modelo.getValueAt(fila, 0).toString()
			);
		
		Torneo torneo = buscarTorneo(id);

		if (torneo == null) {
		    return;
		}
		
		if (!torneo.getEquipos().isEmpty()) {
		    JOptionPane.showMessageDialog(
		        this,
		        "No puedes eliminar un torneo que tenga equipos."
		    );
		    return;
		}

		int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres eliminar el torneo?", "Eliminar torneo",
				JOptionPane.YES_NO_OPTION);

		if (opcion == JOptionPane.YES_OPTION) {
			DatosCompeticion.torneos.remove(torneo);

			actualizarTabla();

			JOptionPane.showMessageDialog(
			    this,
			    "Torneo eliminado correctamente."
			);
		}
	}

	private void consultarTorneo() {

		int fila = tablaTorneos.getSelectedRow();

		if (fila == -1) {
			JOptionPane.showMessageDialog(this,  "Selecciona un torneo.");
			return;
		}
		int id = Integer.parseInt(
				modelo.getValueAt(fila, 0).toString());
		
		Torneo torneo = buscarTorneo(id);

				if (torneo != null) {

				    JOptionPane.showMessageDialog(
				        this,
				        "ID: " + torneo.getId()
				        + "\nNombre: " + torneo.getNombre()
				        + "\nTemporada: " + torneo.getTemporada()
				        + "\nEstado: " + torneo.getEstado()
				        + "\nNúmero de equipos: " + torneo.getEquipos().size(),
				        "Información del torneo",
				        JOptionPane.INFORMATION_MESSAGE
				    );
				}
			return;
		}


	private int obtenerNuevoID() {

		int max = 0;

		for (Torneo torneo : DatosCompeticion.torneos) {

            if (torneo.getId() > max) {
                max = torneo.getId();
            }
        }
		
		return max + 1;
	}
	
	// BUSCAR TORNEO
    private Torneo buscarTorneo(int id) {

        for (Torneo torneo : DatosCompeticion.torneos) {

            if (torneo.getId() == id) {
                return torneo;
            }
        }

        return null;
    }

    // ACTUALIZAR TABLA
    public void actualizarTabla() {

        modelo.setRowCount(0);

        for (Torneo torneo : DatosCompeticion.torneos) {

            modelo.addRow(new Object[] {
                torneo.getId(),
                torneo.getNombre(),
                torneo.getTemporada(),
                torneo.getEstado()
            });
        }
    }
}
