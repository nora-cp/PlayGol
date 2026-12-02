package es.deusto.ingenieria.prog3.playgol.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrdenacionRecursiva {
	
	private OrdenacionRecursiva() {
	}
		
		public static  <T> List<T> mergeSort(List<T> lista, Comparator<? super T> criterio) {
			if (lista.size() <= 1) {
				return new ArrayList<>(lista);
			}
			
			int mitad = lista.size() / 2;
			
			List<T> izquierda =mergeSort(lista.subList(0, mitad), criterio);
			List<T> derecha =mergeSort(lista.subList(mitad, lista.size()), criterio);
			
			return mezclar(izquierda, derecha, criterio); 
		}
		
		private static  <T> List<T> mezclar(List<T> izq,List<T> der, Comparator<? super T> criterio) {
			
			List<T> resultado = new ArrayList<T>(izq.size() + der.size());
			int i = 0;
			int j = 0;
			
			while (i< izq.size() && j < der.size()) {
				if (criterio.compare(izq.get(i), der.get(j)) <= 0) {
					resultado.add(izq.get(i++));
				} else {
					resultado.add(der.get(j++));
				}
			}
			while (i < izq.size()) {
				resultado.add(izq.get(i++));
			}
			while (i < der.size()) {
				resultado.add(der.get(j++));
			}
			
			return resultado;	
		}
		
		public static <T> int busquedaBinaria(List<T> ordenada, T buscado, Comparator<? super T> criterio) {
			return busquedaBinaria(ordenada, buscado, criterio, 0, ordenada.size() - 1);
		}
		
		private static <T> int busquedaBinaria(List<T> lista, T buscado, Comparator<? super T> criterio, int inicio,
				int fin) {
			if (inicio > fin) {
				return -1;
			}
			int medio = (inicio + fin) / 2;
			int comparacion = criterio.compare(buscado, lista.get(medio));
			
			if (comparacion == 0) {
				return medio;
			} else if (comparacion < 0) {
				return busquedaBinaria(lista, buscado, criterio, inicio, medio-1);
			} else {
				return busquedaBinaria(lista, buscado, criterio, medio + 1, fin);
			}
		}
 }
