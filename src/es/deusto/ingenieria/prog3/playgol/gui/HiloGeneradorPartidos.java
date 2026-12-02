package es.deusto.ingenieria.prog3.playgol.gui;

import java.time.LocalDate;
import java.util.List;

import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

import es.deusto.ingenieria.prog3.playgol.db.PartidoDAO;
import es.deusto.ingenieria.prog3.playgol.domain.Equipo;
import es.deusto.ingenieria.prog3.playgol.domain.Partido;
import es.deusto.ingenieria.prog3.playgol.domain.Torneo;

public class HiloGeneradorPartidos extends Thread{
	
	private final Torneo torneo;
	private final List<Equipo[]> enfrentamientos;
	private final JProgressBar barra;
	private final Runnable alTerminar;
	private final PartidoDAO partidoDao = new PartidoDAO();
	
	public HiloGeneradorPartidos(Torneo torneo, List<Equipo[]> enfrentamientos, JProgressBar barra,
			Runnable alTerminar) {
		super("Hilo-GeneradorPartidos");
		this.torneo = torneo;
		this.enfrentamientos = enfrentamientos;
		this.barra = barra;
		this.alTerminar = alTerminar;
	}

	@Override
	public void run() {

		int total = enfrentamientos.size();
		
		SwingUtilities.invokeLater(() ->  {
			barra.setMaximum(total);
			barra.setValue(0);
			barra.setVisible(true);
		});
		
		int hechos = 0;
		for (Equipo[] par : enfrentamientos) {
			Partido partido = new Partido(0, torneo, par[0], par[1], LocalDate.now(), 0, 0, false);
			partidoDao.insertar(partido);
			hechos++;
			
			final int progreso = hechos;
			SwingUtilities.invokeLater(() -> barra.setValue(progreso));
			
			try {
				Thread.sleep(80);
				
			}catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
			
		}
		
		SwingUtilities.invokeLater(() -> {
			barra.setVisible(true);
			alTerminar.run();
		});;
	}
	
	
	
	

}
