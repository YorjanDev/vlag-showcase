

package com.mycompany.vlag;
import com.mycompany.vlag.modelo.Cliente;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
 import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;






public class Vlag {
    private static final String URL = "jdbc:mysql://localhost:3306/restaurantecomandas";
     private static final String USUARIO = "root";
      private static final String CONTRASENA = "";
      private static Connection conexion = null;
      
     public static Connection obtenerConexion() {
        if (conexion == null) {
            try {
              
                Class.forName("com.mysql.cj.jdbc.Driver");
               
                conexion = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
                System.out.println("Conexión exitosa a la base de datos.");
            } catch (ClassNotFoundException e) {
                System.err.println("Error: No se encontró el driver JDBC.");
                e.printStackTrace();
            } catch (SQLException e) {
                System.err.println("Error al conectar a la base de datos.");
                e.printStackTrace();
            }
        }
        return conexion;
    }
    
    public static void cerrarConexion() {
        if (conexion != null) {
            try {
                conexion.close();
                System.out.println("Conexión cerrada.");
                conexion = null; // Resetear la conexión a null
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión.");
                e.printStackTrace();
            }
        }
    }
    
    
     public static List<Cliente> listarClientes() {
        List<Cliente> listaDeClientes = new ArrayList<>();
        Connection con = null;
        Statement statement = null;
        ResultSet resultSet = null;
        try {
            con = obtenerConexion();
            if (con != null) {
                String sql = "SELECT id_cliente, nombre, apellido, cedula, direccion, telefono FROM gestion_cliente";
                statement = con.createStatement();
                resultSet = statement.executeQuery(sql);
                while (resultSet.next()) {
                    Cliente cliente = new Cliente();
                    cliente.setIdCliente(resultSet.getInt("id_cliente"));
                    cliente.setNombre(resultSet.getString("nombre"));
                    cliente.setApellido(resultSet.getString("apellido"));
                    cliente.setCedula(resultSet.getString("cedula"));
                    cliente.setDireccion(resultSet.getString("direccion"));
                    cliente.setTelefono(resultSet.getString("telefono"));
                    listaDeClientes.add(cliente);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar los clientes: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (resultSet != null) resultSet.close();
                if (statement != null) statement.close();
                cerrarConexion();
            } catch (SQLException e) {
                System.err.println("Error al cerrar los recursos: " + e.getMessage());
            }
        }
        return listaDeClientes;
    }
  

    public static void main(String[] args) {
     List<Cliente> clientes = listarClientes();
        
        if (!clientes.isEmpty()) {
            System.out.println("\n--- LISTADO DE CLIENTES ---");
            for (Cliente cliente : clientes) {
                System.out.println("ID: " + cliente.getIdCliente() +
                                   " | Nombre: " + cliente.getNombre() + " " + cliente.getApellido() +
                                   " | Cedula: " + cliente.getCedula() +
                                   " | Direccion: " + cliente.getDireccion() +
                                   " | Telefono: " + (cliente.getTelefono() != null ? cliente.getTelefono() : "Sin teléfono"));
            }
        } else {
            System.out.println("No se encontraron clientes registrados en la base de datos.");
        }
    }
}
