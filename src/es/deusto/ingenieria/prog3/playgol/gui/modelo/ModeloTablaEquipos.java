package es.deusto.ingenieria.prog3.playgol.gui.modelo;

import java.util.List;

import javax.swing.table.AbstractTableModel;

import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;

public class ModeloTablaEquipos extends AbstractTableModel {


	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private String[] columnas = {
            "ID", "Nombre", "Ciudad", "Torneo"
    };
	
	private List<Equipo> equipos;
	
	public ModeloTablaEquipos(List<Equipo> equipos) {
		this.equipos = equipos;
	}

	@Override
	public int getRowCount() {
		// TODO Auto-generated method stub
		return equipos.size();
	}

	@Override
	public int getColumnCount() {
		// TODO Auto-generated method stub
		return columnas.length;
	}

	@Override
	public Object getValueAt(int fila, int columna) {
		// TODO Auto-generated method stub
		Equipo equipo = equipos.get(fila);
		
		switch (columna) {
		case 0:
			return equipo.getId();
		case 1:
			return equipo.getNombre();
		case 2:
			return equipo.getCiudad();
		case 3:
			if (equipo.getTorneo() != null) {
				return equipo.getTorneo().getNombre();
			}
			return "-";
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
	
	public Equipo getEquipoAt(int fila) {
		return equipos.get(fila);
	}
	
	// IAG
	public void actualizarTabla() {
		fireTableDataChanged();
	}
}
