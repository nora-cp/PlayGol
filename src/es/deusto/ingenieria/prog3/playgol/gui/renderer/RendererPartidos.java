package es.deusto.ingenieria.prog3.playgol.gui.renderer;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class RendererPartidos extends DefaultTableCellRenderer {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final int COLUMNA_RESULTADO = 5;
	private static final int COLUMNA_ESTADO = 6;

	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
			int row, int column) {
		// TODO Auto-generated method stub
		
		
		Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
	
		int filaModelo =table.convertRowIndexToModel(row);
		boolean pendiente = "Pendiente".equals(table.getModel().getValueAt(filaModelo, COLUMNA_ESTADO));
		
		c.setForeground(Color.BLACK);
		c.setFont(table.getFont());
		
		if (isSelected) {
			c.setBackground(new Color(184, 207, 229));
			c.setForeground(Color.BLACK);
		} else  {
			c.setForeground(Color.BLACK);
			
			if (row % 2 == 0) {
				c.setBackground(new Color(235, 242, 250));
			} else {
				c.setBackground(Color.WHITE);
			}
		}
		if (column == COLUMNA_ESTADO) {
			c.setFont(table.getFont().deriveFont(Font.BOLD));
			c.setForeground(pendiente ? new Color(200, 120, 0) : new Color(0, 130, 60));
		}
		setHorizontalAlignment(column == COLUMNA_RESULTADO || column == COLUMNA_ESTADO ? CENTER : LEFT);

		return c;
	}	
	

}
