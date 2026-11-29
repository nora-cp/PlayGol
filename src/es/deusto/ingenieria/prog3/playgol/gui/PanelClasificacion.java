package es.deusto.ingenieria.prog3.playgol.gui;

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
	
	public PanelClasificacion() {
		
		setLayout(new BorderLayout(10,10));
		
		JLabel lblTitulo = new JLabel("CLASIFICACION");	
		
		JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelSuperior.add(lblTitulo);
		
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
		
		btnActualizar.addActionListener(e -> actualizarClasificacion());
		
		add(panelSuperior,BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
		
	}

	
	
	private void actualizarClasificacion() {
		
		DefaultTableModel modeloPartidos =  PanelPartidos.getModeloCompartido();
		
		if(modeloPartidos == null || modeloPartidos.getRowCount() == 0) {
			JOptionPane.showMessageDialog(this, "No hay partidos registrados");
			
			return;
		}
		List<EquipoClasificacion> equipos = new ArrayList<>();
		
		//recorrer partidos
		for (int i = 0; i < modeloPartidos.getRowCount(); i++) {
			
			String local = modeloPartidos.getValueAt(i, 2).toString();
			String visitante = modeloPartidos.getValueAt(i, 3).toString();
			
			buscarOCrearEquipo(equipos,local);	
			buscarOCrearEquipo(equipos, visitante);
			
			String estado = modeloPartidos.getValueAt(i, 5).toString();
			
			//solo contabilizar partidos jugados
			if (!estado.equalsIgnoreCase("Jugado")) {
				continue;
			}
			
			String resultado = modeloPartidos.getValueAt(i, 4).toString();
			
			String[] goles = resultado.split("-");
			
			if (goles.length != 2) {
				continue;
			}
			
			try {
				
				int golesLocal = Integer.parseInt(goles[0].trim());
				int golesVisitante = Integer.parseInt(goles[1].trim());
				
				EquipoClasificacion eLocal = buscarEquipo(equipos, local);
				EquipoClasificacion eVisitante = buscarEquipo(equipos, visitante);
				
				eLocal.pj++;
				eVisitante.pj++;
				
				eLocal.gf += golesLocal;
				eLocal.gc += golesVisitante;
				
				eVisitante.gf += golesVisitante;
				eVisitante.gc += golesLocal;
				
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
				
			} catch (NumberFormatException ex) {
				System.out.println( "Resultado incorrecto en el partido" + i);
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
				
				if(e1.puntos != e2.puntos) {
					return Integer.compare(e2.puntos, e1.puntos);
				}
				
				if(e1.dg != e2.dg ) {
					return Integer.compare(e2.dg, e1.dg);
				}
				
				return Integer.compare(e2.gf, e1.gf);
			}
			
		});
		//vaciar tabla anterior
		modelo.setRowCount(0);
		
		//insertar clasificacion
		for (int i=0; i < equipos.size(); i++) {
			EquipoClasificacion e = equipos.get(i);
			
			modelo.addRow(new Object[] { i + 1, e.nombre, e.pj, e.pg, e.pe, e.pp, e.gf, e.gc, e.dg, e.puntos		
			});
		}
		
		JOptionPane.showMessageDialog(this, "Clasificacion actualizada.");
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
}
