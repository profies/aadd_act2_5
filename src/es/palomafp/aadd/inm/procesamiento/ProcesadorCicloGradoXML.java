package es.palomafp.aadd.inm.procesamiento;

import java.io.File;

import es.palomafp.aadd.inm.dao.ICicloDAO;
import es.palomafp.aadd.inm.dao.IGradoDAO;
import es.palomafp.aadd.inm.dao.impl.CicloDaoJDBC;
import es.palomafp.aadd.inm.dao.impl.GradoDaoJDBC;
import es.palomafp.aadd.inm.gestor.GestorFicheroConfiguracion;
import es.palomafp.aadd.inm.vo.Ciclo;
import es.palomafp.aadd.inm.vo.FamiliaProfesional;
import es.palomafp.aadd.inm.vo.Grado;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.dataformat.xml.XmlMapper;

/**
 *
 * Procesador_Ciclo_Grado_XML: Clase que realiza el procesamiento del fichero
 * XML ciclo_grado.mxl
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 10 nov 2025
 * 
 * 
 */

public class ProcesadorCicloGradoXML {
	private static String RUTA_FICHERO_XML = GestorFicheroConfiguracion.getValorfromClave("ciclogrado.fichero.ruta");

	public void procesarFicheroXML() {
		JsonNode nodoRaiz = obtenerJsonNodeDeFicheroXML();

		// Obtener los nodos "grado"
		ArrayNode grados = convertirJsonNodeEnArrayNode(nodoRaiz.path("grados").path("grado"));
		for (JsonNode nodoGrado : grados) {
			String codigoGrado = nodoGrado.path("codigo_nivel").asString();
			String nombreGrado = nodoGrado.path("nombre_nivel").asString();
			String categoria = nodoGrado.path("categoria").asString();

			// Insertar el grado en BBDD si no existe, si existe actualizarlo
			IGradoDAO gradoDAO = new GradoDaoJDBC();
			Grado gradoBBDD = gradoDAO.obtenerGradoPorCodigo(codigoGrado);
			if (gradoBBDD == null) {
				Grado nuevoGrado = new Grado();
				nuevoGrado.setCodigo(codigoGrado);
				nuevoGrado.setNombre(nombreGrado);
				nuevoGrado.setCategoria(categoria);
				gradoDAO.insertarGrado(nuevoGrado);
				System.out.println("Grado insertado en BBDD.");
			} else {
				System.out.println("El grado ya existe en BBDD.");
				gradoBBDD.setNombre(nombreGrado);
				gradoBBDD.setCategoria(categoria);
				gradoDAO.actualizarGrado(gradoBBDD);
			}
		}

		// Obtener los nodos "ciclo"
		ArrayNode ciclos = convertirJsonNodeEnArrayNode(nodoRaiz.path("ciclos").path("ciclo"));
		for (JsonNode nodoCiclo : ciclos) {
			String codigoCiclo= nodoCiclo.path("codigo_titulacion").asString();
			String descripionCiclo = nodoCiclo.path("nombre_titulacion").asString();
			String numeroHoras = nodoCiclo.path("numero_horas").asString();
			String codigoFamilia = nodoCiclo.path("codigo_familia").asString();
			String codigoGrado = nodoCiclo.path("codigo_nivel").asString();
			
			// Insertar el ciclo en BBDD si no existe, si existe actualizarlo
			ICicloDAO cicloDAO = new CicloDaoJDBC();
			Ciclo cicloBBDD = cicloDAO.obtenerCicloPorCodigo(codigoCiclo);
			if(cicloBBDD == null) {
				Ciclo nuevoCiclo = new Ciclo();
				nuevoCiclo.setCodigo(codigoCiclo);
				nuevoCiclo.setDescripcion(descripionCiclo);
				nuevoCiclo.setNumeroHoras(Integer.parseInt(numeroHoras));
				
				FamiliaProfesional familiaProfesional = new FamiliaProfesional();
				familiaProfesional.setCodigo(codigoFamilia);
				nuevoCiclo.setFamilia(familiaProfesional);
				
				Grado grado = new Grado();
				grado.setCodigo(codigoGrado);				
				nuevoCiclo.setGrado(grado);
				
				cicloDAO.insertarCiclo(nuevoCiclo);
				System.out.println("Ciclo insertado en BBDD.");
			} else {
				System.out.println("El ciclo ya existe en BBDD.");
				cicloBBDD.setDescripcion(descripionCiclo);
				cicloBBDD.setNumeroHoras(Integer.parseInt(numeroHoras));
				
				FamiliaProfesional familiaProfesional = new FamiliaProfesional();
				familiaProfesional.setCodigo(codigoFamilia);
				cicloBBDD.setFamilia(familiaProfesional);
				
				Grado grado = new Grado();
				grado.setCodigo(codigoGrado);				
				cicloBBDD.setGrado(grado);
				
				cicloDAO.actualizarCiclo(cicloBBDD);
			}
		}	

	}

	private JsonNode obtenerJsonNodeDeFicheroXML() {
		// Cargar el XML
		XmlMapper xmlMapper = new XmlMapper();
		JsonNode root = xmlMapper.readTree(new File(RUTA_FICHERO_XML));

		return root;
	}

	private ArrayNode convertirJsonNodeEnArrayNode(JsonNode node) {
		ObjectMapper mapper = new ObjectMapper();
		if (node.isArray()) {
			return (ArrayNode) node;
		} else {
			ArrayNode arrayNode = mapper.createArrayNode();
			if (!node.isMissingNode()) {
				arrayNode.add(node);
			}
			return arrayNode;
		}
	}
}
