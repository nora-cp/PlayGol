package es.deusto.ingenieria.prog3.playgol.gui.renderer;

import java.awt.Color;
import java.awt.Component;
import java.util.Arrays;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class RendererEquipos extends DefaultTableCellRenderer{

	private static final long serialVersionUID = 1L;

	@Override
	public Component getTableCellRendererComponent (
			JTable tabla,
			Object valor,
			boolean seleccionada,
			boolean tieneFoco,
			int fila,
			int columna) {
		Component componente = super.getTableCellRendererComponent(
				tabla, valor, seleccionada, tieneFoco, fila, columna);
		
		if (seleccionada ) {
			componente.setBackground(new Color(184, 207, 229));
			componente.setForeground(Color.BLACK);
		} else {
			componente.setBackground(Color.WHITE);
			componente.setForeground(Color.BLACK);
			
			if (fila %2 == 0) {
				componente.setBackground(new Color(235, 242, 250));
			}
		}
		
		return componente;
	}
		
	
}
