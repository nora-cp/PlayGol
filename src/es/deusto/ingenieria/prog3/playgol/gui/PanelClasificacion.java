package es.deusto.ingenieria.prog3.playgol.gui;

import es.deusto.ingenieria.prog3.playgol.db.EquipoDAO;
import es.deusto.ingenieria.prog3.playgol.db.PartidoDAO;
import es.deusto.ingenieria.prog3.playgol.db.TorneoDAO;
import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.OrdenacionRecursiva;
import es.deusto.ingenieria.prog3.playgol.domain.Partido;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;
import es.deusto.ingenieria.prog3.playgol.gui.modelo.ModeloTablaClasificacion;
import es.deusto.ingenieria.prog3.playgol.gui.renderer.RendererClasificacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import es.deusto.ingenieria.prog3.playgol.domain.OrdenacionRecursiva;
import es.deusto.ingenieria.prog3.playgol.domain.OrdenacionRecursiva;

public class PanelClasificacion extends JPanel{
	
	private JTable tablaClasificacion;
	private ModeloTablaClasificacion modelo;
	private JComboBox<Torneo> comboTorneos;
	
	
	private final PartidoDAO partidoDao = new PartidoDAO();
	private final EquipoDAO equipoDao = new EquipoDAO();
	private final TorneoDAO torneoDao = new TorneoDAO();
	
	public PanelClasificacion() {
		
		setLayout(new BorderLayout(10,10));
		
		JLabel lblTitulo = new JLabel("CLASIFICACION");	
		
		comboTorneos = new JComboBox<>();
		
		JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
		
		panelSuperior.add(lblTitulo);
		panelSuperior.add(new JLabel("Torneo:"));
		panelSuperior.add(comboTorneos);
		
		
		
		modelo = new ModeloTablaClasificacion();
		
		tablaClasificacion = new JTable(modelo);
		
		tablaClasificacion.setDefaultRenderer(Object.class, new RendererClasificacion());
		tablaClasificacion.setDefaultRenderer(Integer.class, new RendererClasificacion());
		
		JScrollPane scroll = new JScrollPane(tablaClasificacion);
		JButton btnActualizar =  new JButton("Actualizar clasificacion");
		
		JPanel panelBotones = new JPanel();
		panelBotones.add(btnActualizar);
		
		cargarTorneos();
		
		comboTorneos.addActionListener(e -> actualizarClasificacion());
		
		btnActualizar.addActionListener(e -> actualizarClasificacion());
		
		add(panelSuperior,BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
		
		actualizarClasificacion();
	}
	//cargar torneos desde la base de datos
	private void cargarTorneos() {
		
		Torneo seleccionado = (Torneo) comboTorneos.getSelectedItem();
		
		comboTorneos.removeAllItems();
		
		List<Torneo> torneos = torneoDao.listar();
		
		DatosCompeticion.torneos.clear();
		DatosCompeticion.torneos.addAll(torneos);
		
		for (Torneo torneo : torneos) {
			comboTorneos.addItem(torneo);
			
			if (seleccionado != null && seleccionado.getId() == torneo.getId()) {
				comboTorneos.setSelectedItem(torneo);
			}
		}
	}
	
	private Torneo getTorneoSeleccionado() {
		return (Torneo) comboTorneos.getSelectedItem();
	}

	
	private void actualizarClasificacion() {
		
		Torneo torneo = getTorneoSeleccionado();
		
		if (torneo == null) {
			modelo.actualizarDatos(new ArrayList<Object[]>());;
			return;
		}
		
		List<Equipo> equiposBD = equipoDao.listarPorTorneo(torneo.getId());
		List<Partido> partidosBD = partidoDao.listarPorTorneo(torneo.getId());
		
		List<EquipoClasificacion> clasificacion = new ArrayList<>();
		
		for (Equipo equipo : equiposBD) {
			clasificacion.add(new EquipoClasificacion(equipo.getNombre()));
		}
		//recorrer partidos
		for (Partido partido: partidosBD) {
			//solo contar los jugados

			if(!partido.isJugado()) {
				continue;
		}
			String nombreLocal = partido.getEquipoLocal().getNombre();
			String nombreVisitante = partido.getEquipoVisitante().getNombre();
			
			EquipoClasificacion eLocal = buscarEquipo(clasificacion, nombreLocal);
			EquipoClasificacion eVisitante = buscarEquipo(clasificacion, nombreVisitante);
			
			if(eLocal == null || eVisitante == null ) {
				continue;
			}
			
			int golesLocal = partido.getGolesLocal();
			int golesVisitante = partido.getGolesVisitante();
			
			//partidos jugados
				eLocal.pj++;
				eVisitante.pj++;
			//goles
				eLocal.gf += golesLocal;
				eLocal.gc += golesVisitante;
				
				eVisitante.gf += golesVisitante;
				eVisitante.gc += golesLocal;
			//resultado	
				if (golesLocal > golesVisitante) {
					eLocal.pg++;
					eLocal.puntos+=3;
					eVisitante.pp++;
					
				} else if (golesLocal < golesVisitante) {
					eVisitante.pg++;
					eVisitante.puntos+=3;
					eLocal.pp++;
					
				} else {
					eLocal.pe++;
					eVisitante.pe++;
					
					eLocal.puntos++;
					eVisitante.puntos++;
				}	
		}
		
		//calcular diferencia de goles
		for (EquipoClasificacion equipo : clasificacion) {
			equipo.dg = equipo.gf - equipo.gc;
		}
		
		//ordenar clasificacion //IAG : crear el comparador
		Comparator<EquipoClasificacion> criterio = Comparator
				.comparingInt((EquipoClasificacion e) -> e.puntos).reversed()
				.thenComparing(Comparator.comparingInt((EquipoClasificacion e) -> e.dg).reversed())
				.thenComparing(Comparator.comparingInt((EquipoClasificacion e) -> e.gf).reversed());
		
		clasificacion = OrdenacionRecursiva.mergeSort(clasificacion, criterio);
		
		List<Object[]> datos = new ArrayList<>();
		
		for (int i=0; i < clasificacion.size(); i++) {
			
			EquipoClasificacion e = clasificacion.get(i);
			
			datos.add(new Object[] { i + 1, e.nombre, e.pj, e.pg, e.pe, e.pp, e.gf, e.gc, e.dg, e.puntos		
			});
		}	
		modelo.actualizarDatos(datos);
	}
	
	
	private EquipoClasificacion buscarEquipo(List<EquipoClasificacion> equipos, String nombre) {
		
		for (EquipoClasificacion equipo:equipos) {
			if (equipo.nombre.equalsIgnoreCase(nombre)) {
				return equipo;
			}
		}
		return null;
	}
	
	//clase para calcular estadisticas
	private static class EquipoClasificacion {
		String nombre;
		
		int pj;
		int pg;
		int pe;
		int pp;
		int gf;
		int gc;
		int dg;
		int puntos;
		
		public EquipoClasificacion(String nombre) {
			this.nombre = nombre;
		}
	}
	
	public JTable getTablaClasificacion() {
		return tablaClasificacion;
	}
	
	public void recargarTorneos() {
		cargarTorneos();
		actualizarClasificacion();
	}
}
