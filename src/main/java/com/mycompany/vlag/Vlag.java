

package com.mycompany.vlag;
import com.mycompany.vlag.dao.ClienteDAO;
import com.mycompany.vlag.modelo.Cliente;
import java.util.List;

public class Vlag {
  
 
    public static void main(String[] args) {
     ClienteDAO clienteDAO = new ClienteDAO();
        List<Cliente> clientes = clienteDAO.listarClientes();

        if (!clientes.isEmpty()) {
            System.out.println("\n--- LISTADO DE CLIENTES ---");
            for (Cliente cliente : clientes) {
                System.out.println("ID: " + cliente.getIdCliente() +
                                   " | Nombre: " + cliente.getNombre() + " " + cliente.getApellido() +
                                   " | Cédula: " + cliente.getCedula() +
                                   " | Dirección: " + cliente.getDireccion() +
                                   " | Teléfono: " + (cliente.getTelefono() != null ? cliente.getTelefono() : "Sin teléfono"));
            }
        } else {
            System.out.println("No se encontraron clientes registrados en la base de datos.");
        }
    }
}
