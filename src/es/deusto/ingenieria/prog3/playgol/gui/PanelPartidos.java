package es.deusto.ingenieria.prog3.playgol.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import es.deusto.ingenieria.prog3.playgol.db.EquipoDAO;
import es.deusto.ingenieria.prog3.playgol.db.PartidoDAO;
import es.deusto.ingenieria.prog3.playgol.db.TorneoDAO;
import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.Partido;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;
import es.deusto.ingenieria.prog3.playgol.gui.modelo.ModeloTablaPartidos;
import es.deusto.ingenieria.prog3.playgol.gui.renderer.RendererPartidos;

public class PanelPartidos extends JPanel{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTable tablaPartidos;
	private ModeloTablaPartidos modelo;	
	private JComboBox<Torneo> comboTorneos;
	private JProgressBar barraProgreso;
	private JButton btnGenerar;
	
	private final PartidoDAO partidoDao = new PartidoDAO();
	private final EquipoDAO equipoDao = new EquipoDAO();
	private final TorneoDAO torneoDao = new TorneoDAO();
	
	public PanelPartidos() {
		
		setLayout(new BorderLayout(10,10));
		
		JLabel lblTitulo = new JLabel("GESTIÓN DE PARTIDOS");
		
		JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
		
		comboTorneos = new JComboBox<>();
		
		panelSuperior.add(lblTitulo);
		panelSuperior.add(new JLabel("Torneo"));
		panelSuperior.add(comboTorneos);
				
		modelo = new ModeloTablaPartidos(DatosCompeticion.partidos);
			
		tablaPartidos = new JTable(modelo);
		
		tablaPartidos.setDefaultRenderer(Object.class, new RendererPartidos());
		tablaPartidos.setDefaultRenderer(Integer.class, new RendererPartidos());
		
		JScrollPane scroll = new JScrollPane(tablaPartidos);
		
		btnGenerar = new JButton("Generar partidos");
		JButton btnResultado = new JButton("Registrar resultado");
		JButton btnEliminar = new JButton("Eliminar");
		
		barraProgreso = new JProgressBar();
		barraProgreso.setStringPainted(true);
		barraProgreso.setVisible(false);
		
		JPanel panelBotones = new JPanel();
		panelBotones.add(barraProgreso);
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
	
	// cargar datos desde la base de datos
	private void cargarDatos() {
		DatosCompeticion.torneos.clear();
		DatosCompeticion.torneos.addAll(torneoDao.listar());
		
		DatosCompeticion.equipos.clear();
		DatosCompeticion.equipos.addAll(equipoDao.listar());
		
		DatosCompeticion.partidos.clear();
		DatosCompeticion.partidos.addAll(partidoDao.listar());
	}
	
	private void cargarTorneos() {
		
		Torneo seleccionado = getTorneoSeleccionado();
		
		comboTorneos.removeAllItems();
		
		for (Torneo torneo : DatosCompeticion.torneos) {
			comboTorneos.addItem(torneo);
			
			if (seleccionado != null && seleccionado.getId() == torneo.getId()) {
				comboTorneos.setSelectedItem(torneo);
			}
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
		List<Equipo> equipos = equipoDao.listarPorTorneo(torneo.getId());
		
		if (equipos.size() < 2) {
			JOptionPane.showMessageDialog(this, "El torneo necesita al menos 2 equipos");
			return;
		}
		
		List<Partido> partidosExistentes = partidoDao.listarPorTorneo(torneo.getId());
		
			if (!partidosExistentes.isEmpty()) {
				JOptionPane.showMessageDialog(this,"Este torneo ya tiene partidos generados");
				return;
			}
		
		List<Equipo[]> enfrentamientos = GeneradorPartidos.generar(equipos); 
		
		//IAG (herramienta: ChatGPT)
				//ADAPTADO (se sustituye el bucle de inserción por un hilo con barra de progreso)
		barraProgreso.setVisible(true);
		btnGenerar.setEnabled(false);
		
		new HiloGeneradorPartidos(torneo, enfrentamientos, barraProgreso, () -> {
			btnGenerar.setEnabled(true);
			cargarDatos();
			actualizarTabla();
			JOptionPane.showMessageDialog(this, "Partidos generados y guardados correctamente");
		}).start();
	}
	

	// ADAPTADO CON IA
	public void actualizarTabla() {
		
		if(modelo == null) {
			return;
		}
		
		cargarDatos();
		modelo.actualizarTabla();
		
		Torneo torneo = getTorneoSeleccionado();
		
		if (torneo == null) {
			tablaPartidos.setRowSorter(null);
			return;
		}
		
		TableRowSorter<ModeloTablaPartidos> sorter = new TableRowSorter<>(modelo);

        tablaPartidos.setRowSorter(sorter);

        sorter.setRowFilter(new RowFilter<ModeloTablaPartidos, Integer>() {

                    @Override
                    public boolean include(
                            Entry<? extends ModeloTablaPartidos, ? extends Integer> entry) {

                        int fila = entry.getIdentifier();

                        Partido partido = modelo.getPartidoAt(fila);

                        return partido.getTorneo().getId() == torneo.getId();
             }
          }          
        );
	}
		
	private Partido partidoSeleccionado() {
		int fila = tablaPartidos.getSelectedRow();
		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Seecciona un partido");
			return null;
		}
		
		int filaModelo = tablaPartidos.convertRowIndexToModel(fila);
		return modelo.getPartidoAt(filaModelo);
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
			
			partidoDao.modificar(partido);
			
			cargarDatos();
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
			partidoDao.eliminar(partido.getId());
			 cargarDatos();
			 actualizarTabla();
			 
			 JOptionPane.showMessageDialog(this, "Partido eliminado");
			 
		 }
	}
	
	public void recargarTorneos() {
		cargarDatos();
		cargarTorneos();
		actualizarTabla();
	}

}
