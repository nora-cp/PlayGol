
package es.deusto.ingenieria.prog3.playgol.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import es.deusto.ingenieria.prog3.playgol.db.TorneoDAO;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;
import es.deusto.ingenieria.prog3.playgol.gui.modelo.ModeloTablaTorneos;
import es.deusto.ingenieria.prog3.playgol.gui.renderer.RendererTorneos;

public class PanelTorneos extends JPanel {

	private static final long serialVersionUID = 1L;

	private JTable tablaTorneos;
	private ModeloTablaTorneos modelo;
	private TorneoDAO dao;

	public PanelTorneos() {

		setLayout(new BorderLayout(10, 10));

		dao = new TorneoDAO();

		JLabel lblTitulo = new JLabel("GESTION DE TORNEOS");

		JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));

		panelSuperior.add(lblTitulo);

		// Cargar los torneos de SQLite
		DatosCompeticion.torneos.clear();
		DatosCompeticion.torneos.addAll(dao.listar());

		modelo = new ModeloTablaTorneos(DatosCompeticion.torneos);

		tablaTorneos = new JTable(modelo);
		
		tablaTorneos.setDefaultRenderer(Object.class, new RendererTorneos());
		tablaTorneos.setDefaultRenderer(Integer.class, new RendererTorneos());
		
		tablaTorneos.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {
				// TODO Auto-generated method stubç
				if (e.getClickCount() == 2 && tablaTorneos.rowAtPoint(e.getPoint()) != -1) {
					consultarTorneo();
				}
			}		
		});
		
		tablaTorneos.addKeyListener(new KeyAdapter() {

			@Override
			public void keyPressed(KeyEvent e) {
				// TODO Auto-generated method stub
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					e.consume();
					consultarTorneo();
				} else if (e.getKeyCode() == KeyEvent.VK_DELETE) {
					eliminarTorneo();		
				}
			}
			
		});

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

		btnAnadir.addActionListener(e -> anadirTorneo());

		btnModificar.addActionListener(e -> modificarTorneo());

		btnEliminar.addActionListener(e -> eliminarTorneo());

		btnConsultar.addActionListener(e -> consultarTorneo());

		add(panelSuperior, BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);

		actualizarTabla();
	}

	// AÑADIR TORNEO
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

			Torneo torneo = new Torneo(0, nombre, temporada, estado);

			dao.insertar(torneo);

			actualizarTabla();

			if (torneo.getId() > 0) {

				JOptionPane.showMessageDialog(this, "Torneo añadido correctamente.");

			} else {

				JOptionPane.showMessageDialog(this,
						"No se ha podido guardar el torneo. " + "Comprueba la conexión con la base de datos.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// MODIFICAR TORNEO
	private void modificarTorneo() {

		Torneo torneo = obtenerTorneoSeleccionado();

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

				JOptionPane.showMessageDialog(this, "Los campos no pueden estar vacíos.");

				return;
			}

			torneo.setNombre(nombre);
			torneo.setTemporada(temporada);

			torneo.setEstado(comboEstado.getSelectedItem().toString());

			dao.modificar(torneo);

			actualizarTabla();

			JOptionPane.showMessageDialog(this, "Torneo modificado correctamente.");
		}
	}

	// ELIMINAR TORNEO
	private void eliminarTorneo() {

		Torneo torneo = obtenerTorneoSeleccionado();

		if (torneo == null) {
			return;
		}

		int opcion = JOptionPane.showConfirmDialog(this,
				"¿Seguro que quieres eliminar el torneo " + torneo.getNombre() + "?", "Eliminar torneo",
				JOptionPane.YES_NO_OPTION);

		if (opcion == JOptionPane.YES_OPTION) {

			dao.eliminar(torneo.getId());

			actualizarTabla();

			// Comprobar si sigue existiendo
			if (dao.buscarPorId(torneo.getId()) == null) {

				JOptionPane.showMessageDialog(this, "Torneo eliminado correctamente.");

			} else {

				JOptionPane.showMessageDialog(this,
						"No se puede eliminar el torneo. " + "Puede tener equipos o partidos asociados.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// CONSULTAR TORNEO
	private void consultarTorneo() {

		Torneo seleccionado = obtenerTorneoSeleccionado();

		if (seleccionado == null) {
			return;
		}

		// Consultar directamente SQLite
		Torneo torneo = dao.buscarPorId(seleccionado.getId());

		if (torneo == null) {

			JOptionPane.showMessageDialog(this, "No se ha encontrado el torneo.");

			return;
		}

		JOptionPane.showMessageDialog(
				this, "ID: " + torneo.getId() + "\nNombre: " + torneo.getNombre() + "\nTemporada: "
						+ torneo.getTemporada() + "\nEstado: " + torneo.getEstado(),
				"Información del torneo", JOptionPane.INFORMATION_MESSAGE);
	}

	// OBTENER TORNEO SELECCIONADO
	private Torneo obtenerTorneoSeleccionado() {

		int fila = tablaTorneos.getSelectedRow();

		if (fila == -1) {

			JOptionPane.showMessageDialog(this, "Selecciona un torneo.");

			return null;
		}

		fila = tablaTorneos.convertRowIndexToModel(fila);

		return modelo.getTorneoAt(fila);
	}

	// ACTUALIZAR TABLA
	public void actualizarTabla() {

		List<Torneo> torneosBD = dao.listar();

		DatosCompeticion.torneos.clear();
		DatosCompeticion.torneos.addAll(torneosBD);

		modelo.actualizarTabla();
	}
}
