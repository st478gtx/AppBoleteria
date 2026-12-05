package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConnection {
	
	private static String URL = EnvConfig.get("DB_URL");
	private static final String USR = EnvConfig.get("DB_USER");
	private static final String PSW = EnvConfig.get("DB_PASSWORD");

	public static Connection getConnection() {
		Connection con = null;
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			con = DriverManager.getConnection(URL, USR, PSW);
		} catch (ClassNotFoundException e) {
			System.out.println("Error >> Driver no instalado: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Error >> de conexion con la BD; " + e.getMessage());
		}

		return con;
	}
	
	public static boolean probarConexion() {

		try (Connection con = getConnection()) {

			// getConnection() devuelve null cuando falla; el motivo ya lo imprimio alli
			if (con == null) {
				System.err.println("No se pudo conectar con MySQL");
				return false;
			}

	        if (con.isValid(3)) {
	            System.out.println("MySQL conectado correctamente");
	            System.out.println("Base de datos: " +
	                    con.getCatalog());

	            return true;
	        }

	        return false;

	    } catch (SQLException e) {

	        System.err.println("Error MySQL: " + e.getMessage());
	        return false;
	    }
    }
}
