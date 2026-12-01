package es.deusto.ingenieria.prog3.playgol.gui.modelo;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

public class ModeloTablaClasificacion extends AbstractTableModel {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private String[] columnas = { "Posición", "Equipo", "PJ", "PG", "PE", "PP", "GF", "GC", "DG", "Puntos"				
	};
	
	private List<Object[]> datos;
	
	public ModeloTablaClasificacion() {
		datos = new ArrayList<>();
	}

	@Override
	public int getRowCount() {
		// TODO Auto-generated method stub
		return datos.size();
	}

	@Override
	public int getColumnCount() {
		// TODO Auto-generated method stub
		return columnas.length;
	}

	@Override
	public Object getValueAt(int fila, int columna) {
		// TODO Auto-generated method stub
		return datos.get(fila)[columna];
	}

	@Override
	public String getColumnName(int column) {
		// TODO Auto-generated method stub
		return columnas[column];
	}

	@Override
	public boolean isCellEditable(int rowIndex, int columnIndex) {
		// TODO Auto-generated method stub
		return false;
	}
	
	// IAG
	public void actualizarDatos(List<Object[]>  nuevosDatos) {
		datos.clear();
		datos.addAll(nuevosDatos);
		fireTableDataChanged();
	}
}
