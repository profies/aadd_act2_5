package es.palomafp.aadd.inm.dao.impl;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import es.palomafp.aadd.inm.dao.ICicloDAO;
import es.palomafp.aadd.inm.gestor.GestorConexionJDBC;
import es.palomafp.aadd.inm.vo.Ciclo;
import es.palomafp.aadd.inm.vo.FamiliaProfesional;
import es.palomafp.aadd.inm.vo.Grado;

/**
 *
 * CicloDaoJDBC: Clase que implementa las operaciones del interfaz ICicloDAO
 * para JDBC.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 10 nov 2025
 * 
 * 
 */

public class CicloDaoJDBC implements ICicloDAO {

	@Override
	public Ciclo obtenerCicloPorCodigo(String codigoCiclo) {
		Ciclo ciclo = null;
		String sentenciaSQL = """
				SELECT c.codigo as codigo_ciclo, c.descripcion, c.numero_horas,
					   fp.codigo AS codigo_familia_profesional, fp.nombre AS nombre_familia_profesional, fp.url_img_logo,
					   g.codigo AS codigo_grado, g.nombre AS nombre_grado, g.categoria
				FROM T_CICLO c join T_FAMILIA_PROFESIONAL fp
					ON c.cod_familia_profesional = fp.codigo
				join T_GRADO g
					ON c.cod_grado  = g.codigo
				WHERE c.codigo = '%s'
				""";
		sentenciaSQL = String.format(sentenciaSQL, codigoCiclo);

		try (Connection conexion = GestorConexionJDBC.obtenerConexionJDBC();
				Statement statement = conexion.createStatement();
				ResultSet resultado = statement.executeQuery(sentenciaSQL);) {
			if (resultado.next()) {
				// Información del ciclo
				String descripcion = resultado.getString("descripcion");
				String numeroHoras = resultado.getString("numero_horas");
				ciclo = new Ciclo();
				ciclo.setCodigo(codigoCiclo);
				ciclo.setDescripcion(descripcion);
				ciclo.setNumeroHoras(Integer.parseInt(numeroHoras));
				// Información del Familia Profesional
				String codFamilia = resultado.getString("codigo_familia_profesional");
				String nombreFamilia = resultado.getString("nombre_familia_profesional");
				String urlImgLogo = resultado.getString("url_img_logo");
				FamiliaProfesional familiaProfesional = new FamiliaProfesional();
				familiaProfesional.setCodigo(codFamilia);
				familiaProfesional.setNombre(nombreFamilia);
				familiaProfesional.setUrlImageLogo(urlImgLogo);
				ciclo.setFamilia(familiaProfesional);

				// Información del grado
				String codGrado = resultado.getString("codigo_grado");
				String nombreGrado = resultado.getString("nombre_grado");
				String categotia = resultado.getString("categoria");
				Grado grado = new Grado();
				grado.setCodigo(codGrado);
				grado.setNombre(nombreGrado);
				grado.setCategoria(categotia);
				ciclo.setGrado(grado);

			}
		} catch (SQLException e) {
			e.printStackTrace();

		}
		return ciclo;
	}

	@Override
	public List<Ciclo> obtenerListaCiclosPorFamiliaGrado(String codigoFamilia, String codigoGrado) {
		List<Ciclo> listaCiclos = null;
		String sentenciaSQL = """
				SELECT c.codigo as codigo_ciclo, c.descripcion, c.numero_horas,
					   fp.codigo AS codigo_familia_profesional, fp.nombre AS nombre_familia_profesional, fp.url_img_logo,
					   g.codigo AS codigo_grado, g.nombre AS nombre_grado, g.categoria
				FROM T_CICLO c join T_FAMILIA_PROFESIONAL fp
					ON c.cod_familia_profesional = fp.codigo
				join T_GRADO g
					ON c.cod_grado  = g.codigo
				WHERE c.cod_grado = '%s' and cod_familia_profesional = '%s'
				""";
		sentenciaSQL = String.format(sentenciaSQL, codigoFamilia, codigoGrado);
		// System.out.println(sentenciaSQL);
		
		try (Connection conexion = GestorConexionJDBC.obtenerConexionJDBC();
				Statement statement = conexion.createStatement();
				ResultSet resultado = statement.executeQuery(sentenciaSQL);) {
			listaCiclos = new java.util.ArrayList<Ciclo>();
			while (resultado.next()) {
				// Información del ciclo
				String codigoCiclo = resultado.getString("codigo_ciclo");
				String descripcion = resultado.getString("descripcion");
				String numeroHoras = resultado.getString("numero_horas");
				Ciclo ciclo = new Ciclo();
				ciclo.setCodigo(codigoCiclo);
				ciclo.setDescripcion(descripcion);
				ciclo.setNumeroHoras(Integer.parseInt(numeroHoras));
				
				// Información del Familia Profesional
				String codFamilia = resultado.getString("codigo_familia_profesional");
				String nombreFamilia = resultado.getString("nombre_familia_profesional");
				String urlImgLogo = resultado.getString("url_img_logo");
				FamiliaProfesional familiaProfesional = new FamiliaProfesional();
				familiaProfesional.setCodigo(codFamilia);
				familiaProfesional.setNombre(nombreFamilia);
				familiaProfesional.setUrlImageLogo(urlImgLogo);
				ciclo.setFamilia(familiaProfesional);
				
				// Información del grado
				String codGrado = resultado.getString("codigo_grado");
				String nombreGrado = resultado.getString("nombre_grado");
				String categotia = resultado.getString("categoria");
				Grado grado = new Grado();
				grado.setCodigo(codGrado);
				grado.setNombre(nombreGrado);
				grado.setCategoria(categotia);
				ciclo.setGrado(grado);
				
				// Añadir ciclo a la lista				
				listaCiclos.add(ciclo);

			}
		} catch (SQLException e) {
			e.printStackTrace();

		}
		return listaCiclos;
	}

	@Override
	public void insertarCiclo(Ciclo ciclo) {
		String sentenciaSQL = "INSERT INTO T_CICLO (codigo, descripcion, numero_horas, cod_grado, cod_familia_profesional) values ('%s', '%s', %d, '%s', '%s')";
		sentenciaSQL = String.format(sentenciaSQL, ciclo.getCodigo(), ciclo.getDescripcion(), ciclo.getNumeroHoras(),
				ciclo.getGrado().getCodigo(), ciclo.getFamilia().getCodigo());
//		System.out.println(sentenciaSQL);

		// try con recursos "cerrables": Connection, Statement
		try (Connection conexion = GestorConexionJDBC.obtenerConexionJDBC();
				Statement stm = conexion.createStatement();) {
			stm.executeUpdate(sentenciaSQL);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void actualizarCiclo(Ciclo ciclo) {
		String sentenciaSQL = """
				UPDATE T_CICLO
				set descripcion= '%s', numero_horas=%d, cod_grado='%s', cod_familia_profesional='%s'
				WHERE codigo='%s'
				""";
		sentenciaSQL = String.format(sentenciaSQL, ciclo.getDescripcion(), ciclo.getNumeroHoras(),
				ciclo.getGrado().getCodigo(), ciclo.getFamilia().getCodigo(), ciclo.getCodigo());
//		System.out.println(sentenciaSQL);

		// try con recursos "cerrables": Connection, Statement
		try (Connection conexion = GestorConexionJDBC.obtenerConexionJDBC();
				Statement stm = conexion.createStatement();) {
			stm.executeUpdate(sentenciaSQL);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

}
