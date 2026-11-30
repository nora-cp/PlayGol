package es.deusto.ingenieria.prog3.playgol.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.Partido;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;

public class PanelPartidos extends JPanel{
	
	private JTable tablaPartidos;
	private DefaultTableModel modelo;	
	private JComboBox<Torneo> comboTorneos;
	
	public PanelPartidos() {
		
		setLayout(new BorderLayout(10,10));
		
		JLabel lblTitulo = new JLabel("GESTIÓN DE PARTIDOS");
		
		JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
		
		comboTorneos = new JComboBox<>();
		
		panelSuperior.add(lblTitulo);
		panelSuperior.add(new JLabel("Torneo"));
		panelSuperior.add(comboTorneos);
		
		String[] columnas = {"ID", "Torneo", "Local", "Visitante", "Fecha", "Resultado", "Estado"};
		
		modelo = new DefaultTableModel(null, columnas) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
			
		tablaPartidos = new JTable(modelo);
		
		JScrollPane scroll = new JScrollPane(tablaPartidos);
		
		JButton btnGenerar = new JButton("Generar partidos");
		JButton btnResultado = new JButton("Registrar resultado");
		JButton btnEliminar = new JButton("Eliminar");
		
		JPanel panelBotones = new JPanel();
		panelBotones.add(btnGenerar);
		panelBotones.add(btnResultado);
		panelBotones.add(btnEliminar);
		
		cargarTorneos();
		
		comboTorneos.addActionListener(e -> actualizarTabla());
		
		// añadir
		btnGenerar.addActionListener(e -> generarPartidos());
		
		// registrar resultado
		btnResultado.addActionListener(e -> registrarResultado());
		
		//Eliminar
		btnEliminar.addActionListener(e -> eliminarPartido());
		
		
		add(panelSuperior,BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
		
		actualizarTabla();
	}
	
	private void cargarTorneos() {
		comboTorneos.removeAllItems();
		
		for (Torneo torneo : DatosCompeticion.torneos) {
			comboTorneos.addItem(torneo);
		}
	}
	
	private Torneo getTorneoSeleccionado() {
		return (Torneo) comboTorneos.getSelectedItem();
	}
	
	private void generarPartidos() {
		Torneo torneo = getTorneoSeleccionado();
		
		if (torneo == null) {
			JOptionPane.showMessageDialog(this, "Primero debes crear un torneo");
			return;
		}
		List<Equipo> equipos = torneo.getEquipos();
		
		if (equipos.size() < 2) {
			JOptionPane.showMessageDialog(this, "El torneo necesita al menos 2 equipos");
			return;
		}
		
		for (Partido partido : DatosCompeticion.partidos) {
			if (partido.getTorneo().getId() == torneo.getId()) {
				JOptionPane.showMessageDialog(this,"Este torneo ya tiene partidos generados");
				return;
			}
		}
		List<Equipo[]> enfrentamientos = GeneradorPartidos.generar(equipos); 
		
		int id = obtenerNuevoID();
		
		for (Equipo[] enfrentamiento : enfrentamientos) {
			Partido partido = new Partido(id, torneo, enfrentamiento[0], enfrentamiento[1], LocalDate.now(), 0, 0, false);
			DatosCompeticion.partidos.add(partido);
			torneo.agregarPartido(partido);
			
			id++;
		}
		
		actualizarTabla();
		JOptionPane.showMessageDialog(this, "Partidos generados correctamente");
	}
	
	private int obtenerNuevoID() {
		int idMayor = 0;
		for (Partido partido : DatosCompeticion.partidos) {
			if (partido.getId() > idMayor) {
				idMayor = partido.getId();
			}
		}
		
		return idMayor + 1;
	}
	
	public void actualizarTabla() {
		modelo.setRowCount(0);
		
		Torneo torneo = getTorneoSeleccionado();
		
		if (torneo == null) {
			return;
		}
		
		for(Partido partido: DatosCompeticion.partidos) {
			if (partido.getTorneo().getId() == torneo.getId()) {
				String resultado;
				
				if (partido.isJugado()) {
					resultado = partido.getGolesLocal() + " - " + partido.getGolesVisitante();
				} else {
					resultado = "-";
				}
				
				String estado = partido.isJugado() ? "Jugado" : "Pendiente";
				
				modelo.addRow(new Object[] {
						partido.getId(),
						partido.getTorneo().getNombre(),
						partido.getEquipoLocal().getNombre(),
						partido.getEquipoVisitante().getNombre(),
						partido.getFecha(),
						resultado,
						estado
				});
								
			}
		}
	}
	
	private Partido buscarPartido(int id) {
		for (Partido partido : DatosCompeticion.partidos) {
			if  (partido.getId() == id) {
				return partido;
			}
		}
		return null;
	}
	
	private Partido partidoSeleccionado() {
		int fila = tablaPartidos.getSelectedRow();
		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Seecciona un partido");
			return null;
		}
		
		int id = (int) modelo.getValueAt(fila, 0);
		return buscarPartido(id);
	}
	
	private void registrarResultado( ) {
		Partido partido = partidoSeleccionado();
		
		if (partido == null) {
			return;
		}
		
		if(partido.isJugado()) {
			JOptionPane.showMessageDialog(this, "El partido ya tiene resultado");
			return;
		}
		
		String golesLocal = JOptionPane.showInputDialog(this, "Goles de " + partido.getEquipoLocal().getNombre());
		
		if (golesLocal == null) {
			return;
		}
		
		String golesVisitante = JOptionPane.showInputDialog(this, "Goles de " + partido.getEquipoVisitante().getNombre());

		if (golesVisitante == null) {
			return;
		}
		
		try {
			int gl = Integer.parseInt(golesLocal);
			int gv = Integer.parseInt(golesVisitante);
			
			partido.registrarResultado(gl, gv);
			
			actualizarTabla();
			
			JOptionPane.showMessageDialog(this, "Resultado registrado correctamente");
			
		}catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(this, "Introduce numeros enteros válidos.");
			
		} catch (IllegalArgumentException e) {
			JOptionPane.showMessageDialog(this, e.getMessage());
			
		}
	}
	
	private void eliminarPartido() {
		Partido partido = partidoSeleccionado();
		
		if (partido == null) {
			return;	
		}
		
		int respuesta = JOptionPane.showConfirmDialog(this, "¿Quieres eliminar el partido seleccionado?",
				"Confirmar eliminación", JOptionPane.YES_NO_OPTION);
		
		if (respuesta == JOptionPane.YES_OPTION) {
			 DatosCompeticion.partidos.remove(partido);
			 partido.getTorneo().eliminarPartido(partido);
			 actualizarTabla();
			 
		 }
	}
	
	public void recargarTorneos() {
		cargarTorneos();
		actualizarTabla();
	}
	
	
}
