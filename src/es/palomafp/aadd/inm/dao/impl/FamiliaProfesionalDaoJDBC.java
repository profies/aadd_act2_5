package es.palomafp.aadd.inm.dao.impl;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import es.palomafp.aadd.inm.dao.IFamiliaProfesionalDAO;
import es.palomafp.aadd.inm.gestor.GestorConexionJDBC;
import es.palomafp.aadd.inm.vo.FamiliaProfesional;

/**
 *
 * FamiliaProfesionalDaoJDBC: Clase que implementa las operaciones del interfaz
 * IFamiliaProfesionalDAO usando JDBC.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 7 nov 2025
 * 
 * 
 */

public class FamiliaProfesionalDaoJDBC implements IFamiliaProfesionalDAO {

	@Override
	public FamiliaProfesional obtenerFamiliaProfesionalPorCodigo(String codigoFamilia) {
		FamiliaProfesional familiaProfesional = null;
		String sentenciaSQL = "SELECT * FROM T_FAMILIA_PROFESIONAL WHERE codigo = '%s'";
		sentenciaSQL = String.format(sentenciaSQL, codigoFamilia);

		try (Connection conexion = GestorConexionJDBC.obtenerConexionJDBC();
				Statement statement = conexion.createStatement();
				ResultSet resultado = statement.executeQuery(sentenciaSQL);) {
			if (resultado.next()) {
				String codigo = resultado.getString("codigo");
				String nombre = resultado.getString("nombre");
				String urlImagenLogo = resultado.getString("url_img_logo");
				familiaProfesional = new FamiliaProfesional();
				familiaProfesional.setCodigo(codigo);
				familiaProfesional.setNombre(nombre);
				familiaProfesional.setUrlImageLogo(urlImagenLogo);
			}
		} catch (SQLException e) {
			e.printStackTrace();

		}
		return familiaProfesional;
	}

	@Override
	public List<FamiliaProfesional> obtenerListaFamiliasProfesionales() {
		List<FamiliaProfesional> listaFamiliasProfesionales = null;

		String sentenciaSQL = "SELECT * FROM T_FAMILIA_PROFESIONAL";

		try (Connection conexion = GestorConexionJDBC.obtenerConexionJDBC();
				Statement statement = conexion.createStatement();
				ResultSet resultado = statement.executeQuery(sentenciaSQL);) {
			listaFamiliasProfesionales = new java.util.ArrayList<FamiliaProfesional>();
			while (resultado.next()) {
				String codigo = resultado.getString("codigo");
				String nombre = resultado.getString("nombre");
				String urlImagenLogo = resultado.getString("url_img_logo");
				FamiliaProfesional familiaProfesional = new FamiliaProfesional();
				familiaProfesional.setCodigo(codigo);
				familiaProfesional.setNombre(nombre);
				familiaProfesional.setUrlImageLogo(urlImagenLogo);

				listaFamiliasProfesionales.add(familiaProfesional);
			}
		} catch (SQLException e) {
			e.printStackTrace();

		}

		return listaFamiliasProfesionales;
	}

	@Override
	public void insertarFamiliaProfesional(FamiliaProfesional familiaProfesional) {
		String sentenciaSQL = "INSERT INTO T_FAMILIA_PROFESIONAL  values ('%s', '%s', %s)";
		String urlImageLogo = (familiaProfesional.getUrlImageLogo()!=null)?("'" + familiaProfesional.getUrlImageLogo() + "'"):"NULL";
		sentenciaSQL = String.format(sentenciaSQL, familiaProfesional.getCodigo(), familiaProfesional.getNombre(), urlImageLogo);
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
	public void eliminarFamiliaProfesional(String codigoFamilia) {
		String sentenciaSQL = "DELETE FROM T_FAMILIA_PROFESIONAL WHERE codigo='%s'";
		sentenciaSQL = String.format(sentenciaSQL, codigoFamilia);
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
	public void actualizarFamiliaProfesional(FamiliaProfesional familiaProfesional) {
		String sentenciaSQL = "UPDATE T_FAMILIA_PROFESIONAL  set nombre= '%s', url_img_logo='%s' WHERE codigo='%s'";
		sentenciaSQL = String.format(sentenciaSQL, familiaProfesional.getNombre(), familiaProfesional.getUrlImageLogo(),
				familiaProfesional.getCodigo());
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
