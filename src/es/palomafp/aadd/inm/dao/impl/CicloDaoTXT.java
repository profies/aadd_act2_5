package es.palomafp.aadd.inm.dao.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import es.palomafp.aadd.inm.dao.ICicloDAO;
import es.palomafp.aadd.inm.dao.IFamiliaProfesionalDAO;
import es.palomafp.aadd.inm.dao.IGradoDAO;
import es.palomafp.aadd.inm.gestor.GestorFicheroConfiguracion;
import es.palomafp.aadd.inm.vo.Ciclo;
import es.palomafp.aadd.inm.vo.FamiliaProfesional;
import es.palomafp.aadd.inm.vo.Grado;

/**
 *
 * Ciclo: Clase que implementa las operaciones del interfaz ICicloDAO.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 3 oct 2025
 * 
 * 
 */

public class CicloDaoTXT implements ICicloDAO {
	private final static String RUTA_FICHERO_CICLOS = GestorFicheroConfiguracion.getValorfromClave("ciclo.fichero.ruta");
	private static final String DELIMITADOR = GestorFicheroConfiguracion.getValorfromClave("ciclo.fichero.separador");;

	private Path pathFichero = Paths.get(RUTA_FICHERO_CICLOS);

	@Override
	public Ciclo obtenerCicloPorCodigo(String codigoCiclo) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Ciclo> obtenerListaCiclosPorFamiliaGrado(String codigoFamilia, String codigoGrado) {
		List<Ciclo> listaCiclos = null;

		List<String> lineas;
		try {
			lineas = Files.readAllLines(pathFichero, StandardCharsets.UTF_8);
			List<String> lineasSinCabecera = lineas.subList(1, lineas.size());

			if (!lineasSinCabecera.isEmpty()) {
				listaCiclos = new ArrayList<Ciclo>();
				IGradoDAO iGradoDAO = new GradoDaoCSV();
				IFamiliaProfesionalDAO iFamiliaProfesionalDAO = new FamiliaProfesionalDaoJDBC();
				for (String linea : lineasSinCabecera) {
					// Procesar información de Ciclo
					String[] camposCiclo = linea.split(DELIMITADOR);
					String codCiclo = camposCiclo[0].strip();
					String nombreCiclo = camposCiclo[1].strip();
					String numeroHoras = camposCiclo[2].strip();
					String codFamilia = camposCiclo[3].strip();
					String codGrado = camposCiclo[4].strip();

					if ((codigoFamilia != null && codigoFamilia.equals(codFamilia))
							&& (codigoGrado != null && codigoGrado.equals(codGrado))) {
						Ciclo ciclo = new Ciclo();
						FamiliaProfesional familiaProfesional = iFamiliaProfesionalDAO
								.obtenerFamiliaProfesionalPorCodigo(codigoFamilia);
						Grado grado = iGradoDAO.obtenerGradoPorCodigo(codGrado);
						ciclo.setCodigo(codCiclo);
						ciclo.setDescripcion(nombreCiclo);
						ciclo.setNumeroHoras(Integer.parseInt(numeroHoras));	
						ciclo.setFamilia(familiaProfesional);
						ciclo.setGrado(grado);
						
						listaCiclos.add(ciclo);
					}
				}
			}
		} catch (IOException e) {
			System.err.println("Error al leer el fichero: " + RUTA_FICHERO_CICLOS);
			e.printStackTrace();
		}

		return listaCiclos;
	}

	@Override
	public void insertarCiclo(Ciclo ciclo) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void actualizarCiclo(Ciclo ciclo) {
		// TODO Auto-generated method stub
		
	}

}
