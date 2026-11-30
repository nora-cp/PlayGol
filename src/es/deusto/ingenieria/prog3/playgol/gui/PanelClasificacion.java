package es.deusto.ingenieria.prog3.playgol.gui;

import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.Partido;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;
import es.deusto.ingenieria.prog3.playgol.gui.renderer.RendererClasificacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelClasificacion extends JPanel{
	
	private JTable tablaClasificacion;
	private DefaultTableModel modelo;
	private JComboBox<Torneo> comboTorneos;
	
	public PanelClasificacion() {
		
		setLayout(new BorderLayout(10,10));
		
		JLabel lblTitulo = new JLabel("CLASIFICACION");	
		
		comboTorneos = new JComboBox<>();
		
		JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
		
		panelSuperior.add(lblTitulo);
		panelSuperior.add(new JLabel("Torneo:"));
		panelSuperior.add(comboTorneos);
		
		String[] columnas = { "Posición", "Equipo", "PJ", "PG", "PE", "PP", "GF", "GC", "DG", "Puntos"				
		};
		
		modelo = new DefaultTableModel(null,columnas) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
			
		};
		
		tablaClasificacion = new JTable(modelo);
		
		tablaClasificacion.setDefaultRenderer(Object.class, new RendererClasificacion());
		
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


	
	
	private void actualizarClasificacion() {
		
		Torneo torneo = getTorneoSeleccionado();
		
		if (torneo == null) {
			JOptionPane.showMessageDialog(this, "Selecciona un torneo.");
			return;
		}
		
		List<EquipoClasificacion> equipos = new ArrayList<>();
		
		for (Equipo equipo : torneo.getEquipos()) {
			buscarOCrearEquipo(equipos, equipo.getNombre());
		}
		//recorrer partidos
		for (Partido partido: DatosCompeticion.partidos) {
			if(partido.getTorneo().getId() != torneo.getId()) {
				continue;
		}
			String local = partido.getEquipoLocal().getNombre();
			String visitante = partido.getEquipoVisitante().getNombre();

			buscarOCrearEquipo(equipos, local);
			buscarOCrearEquipo(equipos, visitante);
			
			//solo contar los jugados
			if (!partido.isJugado()) {
				continue;
			}
			
			int golesLocal = partido.getGolesLocal();
			int golesVisitante = partido.getGolesVisitante();
			
			EquipoClasificacion eLocal = buscarEquipo(equipos, local);
			EquipoClasificacion eVisitante = buscarEquipo(equipos, visitante);
			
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
		for (EquipoClasificacion equipo : equipos) {
			equipo.dg = equipo.gf - equipo.gc;
		}
		
		//ordenar clasificacion
		Collections.sort(equipos, new Comparator<EquipoClasificacion>() {
			
			@Override
			public int compare(EquipoClasificacion e1, EquipoClasificacion e2) {
				//puntos
				if(e1.puntos != e2.puntos) {
					return Integer.compare(e2.puntos, e1.puntos);
				}
				//diferencia de goles
				if(e1.dg != e2.dg ) {
					return Integer.compare(e2.dg, e1.dg);
				}
				//goles a favor
				return Integer.compare(e2.gf, e1.gf);
			}
		});
		
		//vaciar tabla anterior
		modelo.setRowCount(0);
		
		//mostrar clasificacion
		for (int i=0; i < equipos.size(); i++) {
			EquipoClasificacion e = equipos.get(i);
			
			modelo.addRow(new Object[] { i + 1, e.nombre, e.pj, e.pg, e.pe, e.pp, e.gf, e.gc, e.dg, e.puntos		
			});
		}		
	}
	
	private void buscarOCrearEquipo (List<EquipoClasificacion> equipos, String nombre) {
		
		if (buscarEquipo(equipos,nombre) == null)  {
			equipos.add(new EquipoClasificacion(nombre));
		}
	}
	
	private EquipoClasificacion buscarEquipo(List<EquipoClasificacion> equipos, String nombre) {
		
		for (EquipoClasificacion equipo:equipos) {
			if (equipo.nombre.equalsIgnoreCase(nombre)) {
				return equipo;
			}
		}
		return null;
	}
	
	//calcular estadisticas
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
	}
}
