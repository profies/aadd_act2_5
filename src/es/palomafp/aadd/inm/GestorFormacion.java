package es.palomafp.aadd.inm;

import java.util.List;

import es.palomafp.aadd.inm.dao.ICicloDAO;
import es.palomafp.aadd.inm.dao.IFamiliaProfesionalDAO;
import es.palomafp.aadd.inm.dao.impl.CicloDaoJDBC;
import es.palomafp.aadd.inm.dao.impl.FamiliaProfesionalDaoJDBC;
import es.palomafp.aadd.inm.procesamiento.ProcesadorCicloGradoXML;
import es.palomafp.aadd.inm.vo.Ciclo;
import es.palomafp.aadd.inm.vo.FamiliaProfesional;

/**
 *
 * GestorFormacion: Clase que se encarga de gestionar Formación (Familias,
 * Grados y Ciclos)
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 2 oct 2025
 */
public class GestorFormacion {
	public static void main(String[] args) {
		// Se procesa el fichero XML ciclo_grado.xml
		ProcesadorCicloGradoXML procesadorCicloGradoXML = new ProcesadorCicloGradoXML();
		procesadorCicloGradoXML.procesarFicheroXML();
		
		String operacion = args[0]; // L: Listar, C: Consultar, I: Insertar, B: Borrar, M: Modificar
		String parametro1 = args[1]; 
		String parametro2 = args[2];  

		// Se declaran las variables como Interfaces y se construyen como
		// implementaciones.
		IFamiliaProfesionalDAO iFamiliaProfesionalDAO = new FamiliaProfesionalDaoJDBC();


		switch (operacion) {
		case "L":
			List<FamiliaProfesional> listaFamilias = iFamiliaProfesionalDAO.obtenerListaFamiliasProfesionales();
			System.out.println(listaFamilias);

			break;
		case "C": {
			FamiliaProfesional familiaProfesional = iFamiliaProfesionalDAO.obtenerFamiliaProfesionalPorCodigo(parametro1);
			System.out.println(familiaProfesional);

			break;
		}
		case "I": {
			FamiliaProfesional familiaProfesional = iFamiliaProfesionalDAO.obtenerFamiliaProfesionalPorCodigo(parametro1);
			// Si el código existe en el fichero se lanza mensaje
			if (familiaProfesional != null) {
				System.out.println("El código de familia profesional ya existe.");
			} else { // Inserción
				familiaProfesional = new FamiliaProfesional();
				familiaProfesional.setCodigo(parametro1);
				familiaProfesional.setNombre(parametro2);
				iFamiliaProfesionalDAO.insertarFamiliaProfesional(familiaProfesional);
			}

			break;
		}
		case "B": {
			iFamiliaProfesionalDAO.eliminarFamiliaProfesional(parametro1);
			break;
		}
		case "M": {
			FamiliaProfesional familiaProfesional = iFamiliaProfesionalDAO.obtenerFamiliaProfesionalPorCodigo(parametro1);
			familiaProfesional.setCodigo(parametro1);
			familiaProfesional.setNombre(parametro2);
			iFamiliaProfesionalDAO.actualizarFamiliaProfesional(familiaProfesional);
			break;
		}
		case "1": {
			ICicloDAO iCicloDAO = new CicloDaoJDBC();
			List<Ciclo> listaCiclos = iCicloDAO.obtenerListaCiclosPorFamiliaGrado(parametro1, parametro2);
			for (Ciclo ciclo : listaCiclos) {
				String textoImprimir = "El ciclo %s incluido en la familia de %s es un %s de la categoría %s";
				textoImprimir = String.format(textoImprimir, ciclo.getDescripcion(), ciclo.getFamilia().getNombre(),
						ciclo.getGrado().getNombre(), ciclo.getGrado().getCategoria());
				System.out.println(textoImprimir);
			}
			break;
		}
		}

	}
}
