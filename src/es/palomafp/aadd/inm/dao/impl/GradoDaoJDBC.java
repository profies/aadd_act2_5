package es.palomafp.aadd.inm.dao.impl;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import es.palomafp.aadd.inm.dao.IGradoDAO;
import es.palomafp.aadd.inm.gestor.GestorConexionJDBC;
import es.palomafp.aadd.inm.vo.Grado;

/**
 *
 * GradoDaoJDBC: Clase que implementa las operaciones del interfaz IGradoDAO
 * para JDBC.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 10 nov 2025
 * 
 * 
 */

public class GradoDaoJDBC implements IGradoDAO {

	@Override
	public Grado obtenerGradoPorCodigo(String codigoGrado) {
		Grado grado = null;
		String sentenciaSQL = "SELECT * FROM T_GRADO WHERE codigo = '%s'";
		sentenciaSQL = String.format(sentenciaSQL, codigoGrado);

		try (Connection conexion = GestorConexionJDBC.obtenerConexionJDBC();
				Statement statement = conexion.createStatement();
				ResultSet resultado = statement.executeQuery(sentenciaSQL);) {
			if (resultado.next()) {
				String codigo = resultado.getString("codigo");
				String nombre = resultado.getString("nombre");
				String categoria = resultado.getString("categoria");
				grado = new Grado();
				grado.setCodigo(codigo);
				grado.setNombre(nombre);
				grado.setCategoria(categoria);
			}
		} catch (SQLException e) {
			e.printStackTrace();

		}
		return grado;
	}

	@Override
	public void actualizarGrado(Grado grado) {
		String sentenciaSQL = "UPDATE T_GRADO set nombre= '%s', categoria='%s' WHERE codigo='%s'";
		sentenciaSQL = String.format(sentenciaSQL, grado.getNombre(), grado.getCategoria(), grado.getCodigo());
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
	public void insertarGrado(Grado grado) {
		String sentenciaSQL = "INSERT INTO T_GRADO (codigo, nombre, categoria ) values ('%s', '%s', '%s')";
		sentenciaSQL = String.format(sentenciaSQL, grado.getCodigo(), grado.getNombre(), grado.getCategoria());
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
