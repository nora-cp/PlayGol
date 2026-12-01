package es.deusto.ingenieria.prog3.playgol.gui.renderer;

import java.awt.Color;
import java.awt.Component;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class RendererPartidos extends DefaultTableCellRenderer {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
			int row, int column) {
		// TODO Auto-generated method stub
		Component componente = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
	
		if (isSelected) {
			componente.setBackground(new Color(184, 207, 229));
			componente.setForeground(Color.BLACK);
		} else  {
			componente.setForeground(Color.BLACK);
			
			if (row % 2 == 0) {
				componente.setBackground(new Color(235, 242, 250));
			} else {
				componente.setBackground(Color.WHITE);
			}
		}
		return componente;
	}	
	

}
