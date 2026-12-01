package es.deusto.ingenieria.prog3.playgol.gui.modelo;

import java.util.List;

import javax.swing.table.AbstractTableModel;

import es.deusto.ingenieria.prog3.playgol.domain.Partido;

public class ModeloTablaPartidos extends AbstractTableModel {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private String[] columnas = {
			 "ID", "Torneo", "Local", "Visitante",
	            "Fecha", "Resultado", "Estado"
    };
	
	private List<Partido> partidos;
	
	public ModeloTablaPartidos(List<Partido> partidos) {
		this.partidos = partidos;
	}

	@Override
	public int getRowCount() {
		// TODO Auto-generated method stub
		return partidos.size();
	}

	@Override
	public int getColumnCount() {
		// TODO Auto-generated method stub
		return columnas.length;
	}

	@Override
	public Object getValueAt(int fila, int columna) {
		// TODO Auto-generated method stub
		Partido partido = partidos.get(fila);
		
		switch (columna) {
		case 0:
			return partido.getId();
		case 1:
			return partido.getTorneo().getNombre();
		case 2:
			return partido.getEquipoLocal().getNombre();
		case 3:
			return partido.getEquipoVisitante().getNombre();
		case 4:
			return partido.getFecha();
		case 5:
			if (partido.isJugado()) {
				return partido.getGolesLocal() + " - "	+ partido.getGolesVisitante();
			}
			return "-";
		case 6: 
			return partido.isJugado() ? "Jugado" :"Pendiente";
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
	
	public Partido getPartidoAt(int fila) {
		return partidos.get(fila);
	}
	
	// IAG
	public void actualizarTabla() {
		fireTableDataChanged();
	}

}
