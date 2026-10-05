/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vlag.dao;
import com.mycompany.vlag.modelo.Cliente;
import com.mycompany.vlag.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Jesus
 */
public class ClienteDAO {
    public List<Cliente> listarClientes() {
        List<Cliente> listaDeClientes = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, apellido, cedula, direccion, telefono FROM gestion_cliente";

        try (Connection con = DatabaseManager.obtenerConexion();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet resultSet = stmt.executeQuery()) {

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

        } catch (SQLException e) {
            System.err.println("Error al listar los clientes: " + e.getMessage());
            e.printStackTrace();
        }

        return listaDeClientes;
    }
}
