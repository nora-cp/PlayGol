package es.deusto.ingenieria.prog3.playgol.gui.renderer;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class RendererTorneos extends DefaultTableCellRenderer{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final int COLUMNA_ESTADO = 3;
	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
			int row, int column) {
		// TODO Auto-generated method stub
		Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
	
		if (isSelected) {
			c.setBackground(new Color(184, 207, 229));
		} else {
			c.setBackground(row % 2 == 0 ? new Color(235, 242, 250) : Color.WHITE);
		}
		c.setForeground(Color.BLACK);
		c.setFont(table.getFont());
		
		if (column == COLUMNA_ESTADO && value != null) {
			c.setFont(table.getFont().deriveFont(Font.BOLD));
			switch( value.toString()) {
			case "En curso":
				c.setForeground(new Color(0, 130, 60));
				break;
			case "Pendiente":
				c.setForeground(new Color(220, 130, 0));
				break;
			case "Finalizado":
				c.setForeground(Color.GRAY);
				break;
			default:
				break;
			}
		}
		return c;
	}
	
	}

	
