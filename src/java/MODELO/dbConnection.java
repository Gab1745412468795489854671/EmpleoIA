package MODELO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class dbConnection {

    static String url = "jdbc:mysql://localhost:3306/empleoia?useSSL=false&serverTimezone=UTC";
    static String user = "root";
    static String pass = "root"; // si no tienes contraseña, déjalo vacío ""

    public static Connection conectar() {
        Connection con = null;
        try {
            // 👇 Esto carga el driver de MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            con = DriverManager.getConnection(url, user, pass);
            System.out.println("✅ Conexión exitosa a la base de datos.");
        } catch (ClassNotFoundException e) {
            System.out.println("❌ No se encontró el driver de MySQL.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ Error al conectar a la base de datos.");
            e.printStackTrace();
        }
        return con;
    }
}
