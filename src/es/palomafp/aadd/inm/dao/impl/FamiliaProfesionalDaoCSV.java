package es.palomafp.aadd.inm.dao.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import es.palomafp.aadd.inm.dao.IFamiliaProfesionalDAO;
import es.palomafp.aadd.inm.gestor.GestorFicheroConfiguracion;
import es.palomafp.aadd.inm.vo.FamiliaProfesional;

/**
 *
 * FamiliaProfesionalDao: Clase que implementa las operaciones del interfaz
 * IFamiliaProfesionalDAO.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 3 oct 2025
 * 
 * 
 */

public class FamiliaProfesionalDaoCSV implements IFamiliaProfesionalDAO {
	private final static String RUTA_FICHERO_FAMILIAS_PROFESIONALES =GestorFicheroConfiguracion.getValorfromClave("familiaprofesional.fichero.ruta");
	private final static String RUTA_FICHERO_TMP_FAMILIAS_PROFESIONALES = GestorFicheroConfiguracion.getValorfromClave("familiaprofesional.ficherotmp.ruta");
	private static final String DELIMITADOR = GestorFicheroConfiguracion.getValorfromClave("familiaprofesional.fichero.separador");;

	private Path pathFichero = Paths.get(RUTA_FICHERO_FAMILIAS_PROFESIONALES);
	private Path pathFicheroTMP = Paths.get(RUTA_FICHERO_TMP_FAMILIAS_PROFESIONALES);

	@Override
	public FamiliaProfesional obtenerFamiliaProfesionalPorCodigo(String codigoFamilia) {
		FamiliaProfesional familiaProfesional = null;

		List<String> lineas;
		try {
			lineas = Files.readAllLines(pathFichero, StandardCharsets.UTF_8);
			List<String> lineasSinCabecera = lineas.subList(1, lineas.size());

			for (String linea : lineasSinCabecera) {
				// Procesar información de la Familia Profesional
				String[] camposFamilia = linea.split(DELIMITADOR);
				String codFamilia = camposFamilia[0].trim();
				String nombreFamilia = camposFamilia[1].trim();

				if (codigoFamilia != null && codigoFamilia.equals(codFamilia)) {
					familiaProfesional = new FamiliaProfesional();

					familiaProfesional.setCodigo(codFamilia);
					familiaProfesional.setNombre(nombreFamilia);

					break;
				}
			}
		} catch (IOException e) {
			System.err.println("Error al leer el fichero: " + RUTA_FICHERO_FAMILIAS_PROFESIONALES);
			e.printStackTrace();
		}

		return familiaProfesional;
	}

	@Override
	public List<FamiliaProfesional> obtenerListaFamiliasProfesionales() {
		List<FamiliaProfesional> listaFamilias = null;

		List<String> lineas;
		try {
			lineas = Files.readAllLines(pathFichero, StandardCharsets.UTF_8);
			List<String> lineasSinCabecera = lineas.subList(1, lineas.size());
			if (!lineasSinCabecera.isEmpty()) {
				listaFamilias = new ArrayList<>();
				for (String linea : lineasSinCabecera) {
					// Procesar información de la Familia Profesional
					String[] camposFamilia = linea.split(DELIMITADOR);
					String codFamilia = camposFamilia[0].trim();
					String nombreFamilia = camposFamilia[1].trim();

					FamiliaProfesional familiaProfesional = new FamiliaProfesional();

					familiaProfesional.setCodigo(codFamilia);
					familiaProfesional.setNombre(nombreFamilia);
//					System.out.println("familiaProfesional: " + familiaProfesional);

					
					listaFamilias.add(familiaProfesional);
				}
			}
		} catch (IOException e) {
			System.err.println("Error al leer el fichero: " + RUTA_FICHERO_FAMILIAS_PROFESIONALES);
			e.printStackTrace();
		}

		return listaFamilias;
	}

	/**
	 * Inserta una nueva familia profesional en el fichero CSV.
	 * 
	 * @param familiaProfesional Familia profesional a insertar.
	 */
	public void insertarFamiliaProfesional(FamiliaProfesional familiaProfesional) {
		String nuevaFamilia = String.format("%s%s%s\n", familiaProfesional.getCodigo(),DELIMITADOR, familiaProfesional.getNombre());

		try {
			Files.writeString(pathFichero, nuevaFamilia, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			System.err.println("Error al leer el fichero: " + RUTA_FICHERO_FAMILIAS_PROFESIONALES);
			e.printStackTrace();
		}
	}

	/**
	 * Elimina una familia profesional del fichero CSV.
	 * 
	 * @param codigoFamilia Código de la familia profesional a eliminar.
	 */
	public void eliminarFamiliaProfesional(String codigoFamilia) {
		List<FamiliaProfesional> listaFamilias = obtenerListaFamiliasProfesionales();

		if (listaFamilias != null) {
			listaFamilias.removeIf(familiaProfesional -> familiaProfesional.getCodigo().equals(codigoFamilia));

			insertarFamiliasProfesionalesFichero(listaFamilias);
		}
	}

	/**
	 * Actualiza el nombre de una familia profesional.
	 * 
	 * @param familiaProfesional Familia profesional con el código y el nuevo
	 *                           nombre.
	 */
	public void actualizarFamiliaProfesional(FamiliaProfesional familiaProfesional) {
		List<FamiliaProfesional> listaFamilias = obtenerListaFamiliasProfesionales();

		// Se cambia el valor del nombre de la familia.
		for (FamiliaProfesional familiaProf : listaFamilias) {
			if (familiaProf.getCodigo().equals(familiaProfesional.getCodigo())) {
				familiaProf.setNombre(familiaProfesional.getNombre());
			}
		}

		insertarFamiliasProfesionalesFichero(listaFamilias);
	}

	/**
	 * Inserta la lista de familias profesionales en el fichero CSV. Para ello
	 * primero crea un fichero temporal y luego renombra el fichero temporal al
	 * original.
	 * 
	 * @param listaFamilias Lista de familias profesionales a insertar.
	 */
	private void insertarFamiliasProfesionalesFichero(List<FamiliaProfesional> listaFamilias) {

		try {
			String cabecera = String.format("codigo_familia|nombre_familia\n");

			Files.writeString(pathFicheroTMP, cabecera, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
			
			for (FamiliaProfesional familiaProfesional : listaFamilias) {
				String nuevaFamilia = String.format("%s%s%s\n", familiaProfesional.getCodigo(), DELIMITADOR,
						familiaProfesional.getNombre());

				Files.writeString(pathFicheroTMP, nuevaFamilia, StandardOpenOption.APPEND);

			}
			// Se elimina el fichero original y se renombra el temporal
		} catch (IOException e) {
			System.err.println("Error al leer el fichero: " + RUTA_FICHERO_TMP_FAMILIAS_PROFESIONALES);
			e.printStackTrace();
		}

		// Se elimina el fichero original y se renombra el temporal
		organizarFicheros();
	}

	private void organizarFicheros() {
		try {
			// Borrado del fichero original
			Files.deleteIfExists(pathFichero);

			// Renombrado del fichero temporal
			Files.move(pathFicheroTMP, pathFichero, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			System.err.println("Error al renombrar el fichero: " + RUTA_FICHERO_TMP_FAMILIAS_PROFESIONALES);
			e.printStackTrace();
		}

	}

}
