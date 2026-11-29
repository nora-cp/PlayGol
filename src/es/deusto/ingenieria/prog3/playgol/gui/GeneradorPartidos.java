package es.deusto.ingenieria.prog3.playgol.gui;

import java.util.ArrayList;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import es.deusto.ingenieria.prog3.playgol.domain.Equipo;

public class GeneradorPartidos {
	
	public static List<Equipo[]> generar(List<Equipo> equipos) {
		
		List<Equipo[]> partidos = new ArrayList<>();
		
		if (equipos == null || equipos.size() < 2) {
			return partidos;
		}
		
	
		
		//generar partidos sin repetir
		for (int i = 0; i < equipos.size(); i++) {
			
			for (int j = i + 1; j < equipos.size(); j++) {
				
				Equipo local = equipos.get(i);
				Equipo visitante = equipos.get(j);
				
				partidos.add(new Equipo[] {
						local, 
						visitante
				});
			}
		}
		return partidos;
	}

}
