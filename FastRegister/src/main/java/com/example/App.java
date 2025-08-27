package com.example;
import java.sql.Connection;
import java.sql.DriverManager;

import javax.swing.SwingUtilities;
 
public class App {
    
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            String db = "RFicheros2.db";
            String str = "jdbc:sqlite:" + System.getProperty("user.dir") + "/" + db;

            try {
                Class.forName("org.sqlite.JDBC");
                Connection conn = DriverManager.getConnection(str);
                
                // instanciamos la ventana main.
                new FastRegister(conn);
                
                // Cerramos la conexion solo en caso de que la ventana main sea cerrada
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try {
                        if (conn != null && !conn.isClosed()) {
                            conn.close();
                            System.out.println("Conexión cerrada correctamente");
                        }
                    } catch (Exception e) {
                        System.out.println("Error al cerrar conexión: " + e.getMessage());
                    }
                }));

            } catch (Exception e) {
                System.out.println("Connection failed: " + e.getMessage());
            }
        });
    }
}