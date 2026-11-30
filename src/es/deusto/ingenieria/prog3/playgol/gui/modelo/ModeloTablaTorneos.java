package es.deusto.ingenieria.prog3.playgol.gui.modelo;

import java.util.List;

import javax.swing.table.AbstractTableModel;

import es.deusto.ingenieria.prog3.playgol.domain.Torneo;

public class ModeloTablaTorneos extends AbstractTableModel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private String[] columnas = {
            "ID", "Nombre", "Temporada", "Estado"
    };
	
	private List<Torneo> torneos;
	
	public ModeloTablaTorneos(List<Torneo> torneos) {
		this.torneos = torneos;
	}

	@Override
	public int getRowCount() {
		// TODO Auto-generated method stub
		return torneos.size();
	}

	@Override
	public int getColumnCount() {
		// TODO Auto-generated method stub
		return columnas.length;
	}

	@Override
	public Object getValueAt(int fila, int columna) {
		// TODO Auto-generated method stub
		Torneo torneo = torneos.get(fila);
		
		switch (columna) {
		case 0:
			return torneo.getId();
		case 1:
			return torneo.getNombre();
		case 2:
			return torneo.getTemporada();
		case 3:
			return torneo.getEstado();
		default:
			return null;
		}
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
	
	public Torneo getTorneoAt(int fila) {
		return torneos.get(fila);
	}
	
	// IAG
	public void actualizarTabla() {
		fireTableDataChanged();
	}

}
