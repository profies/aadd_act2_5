package es.palomafp.aadd.inm.gestor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * GestorConexionJDBC: Clase que realiza la gestión de la conexión JDBC.
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 6 nov 2025
 * 
 * 
 */

public class GestorConexionJDBC {

	// Constructor privado para evitar instanciación
	private GestorConexionJDBC() {
	}
	
	public static Connection obtenerConexionJDBC() {
		Connection conexion = null;
		String driverJDBC= GestorFicheroConfiguracion.getValorfromClave("jdbc.driver");
		try {
			Class.forName(driverJDBC);

			String urlJDBC= GestorFicheroConfiguracion.getValorfromClave("jdbc.url");
			String usuario= GestorFicheroConfiguracion.getValorfromClave("jdbc.usuario");
			String password= GestorFicheroConfiguracion.getValorfromClave("jdbc.password");
			
			conexion=DriverManager.getConnection(urlJDBC, usuario, password);
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}	
		return conexion;
	}
}

