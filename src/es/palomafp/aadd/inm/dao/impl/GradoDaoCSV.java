package es.palomafp.aadd.inm.dao.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import es.palomafp.aadd.inm.dao.IGradoDAO;
import es.palomafp.aadd.inm.gestor.GestorFicheroConfiguracion;
import es.palomafp.aadd.inm.vo.Grado;

/**
 *
 * GradoDao: Clase que implementa las operaciones del interfaz IGradoDAO.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 3 oct 2025
 * 
 * 
 */

public class GradoDaoCSV implements IGradoDAO {
	private final static String RUTA_FICHERO_GRADOS = GestorFicheroConfiguracion.getValorfromClave("grado.fichero.ruta");
	private static final String DELIMITADOR = GestorFicheroConfiguracion.getValorfromClave("grado.fichero.separador");;

	private Path pathFichero = Paths.get(RUTA_FICHERO_GRADOS);

	@Override
	public Grado obtenerGradoPorCodigo(String codigoGrado) {
		Grado grado = null;

		List<String> lineas;
		try {
			lineas = Files.readAllLines(pathFichero, StandardCharsets.UTF_8);
			List<String> lineasSinCabecera = lineas.subList(1, lineas.size());

			for (String linea : lineasSinCabecera) {
				// Procesar información de un Grado
				String[] camposGrado = linea.split(DELIMITADOR);
				String codGrado = camposGrado[0].strip();
				String descripcionGrado = camposGrado[1].strip();
				String categoriaGrado = camposGrado[2].strip();

				if (codigoGrado != null && codigoGrado.equals(codGrado)) {
					grado = new Grado();

					grado.setCodigo(codGrado);
					grado.setNombre(descripcionGrado);
					grado.setCategoria(categoriaGrado);

					break;
				}
			}
		} catch (IOException e) {
			System.err.println("Error al leer el fichero: " + RUTA_FICHERO_GRADOS);
			e.printStackTrace();
		}
		return grado;
	}

	@Override
	public void actualizarGrado(Grado grado) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void insertarGrado(Grado grado) {
		// TODO Auto-generated method stub
		
	}

}
