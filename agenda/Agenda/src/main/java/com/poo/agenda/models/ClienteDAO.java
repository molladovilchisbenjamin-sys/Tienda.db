package com.poo.agenda.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    // 1. SELECT (Leer todos los registros)
    public List<PersonaTabla> obtenerTodos() {
        List<PersonaTabla> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, apellidos, direccion, codigo_postal, ciudad, cumpleanos FROM clientes";
        
        try (Connection cnx = Conexion.getConexion();
             Statement stmt = cnx.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                LocalDate fecha = null;
                String fechaStr = rs.getString("cumpleanos");
                if (fechaStr != null && !fechaStr.isEmpty()) {
                    try { fecha = LocalDate.parse(fechaStr, formatoFecha); } catch (Exception e) {}
                }

                lista.add(new PersonaTabla(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("direccion"),
                    rs.getInt("codigo_postal"),
                    rs.getString("ciudad"),
                    fecha
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error en SELECT: " + e.getMessage());
        }
        return lista;
    }

    // 2. INSERT (Guardar un registro nuevo)
    public boolean insertar(PersonaTabla p) {
        String sql = "INSERT INTO clientes (nombre, apellidos, direccion, codigo_postal, ciudad, cumpleanos) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection cnx = Conexion.getConexion();
             PreparedStatement pst = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
             
            pst.setString(1, p.getNombre());
            pst.setString(2, p.getApellidos());
            pst.setString(3, p.getDireccion());
            pst.setInt(4, p.getCodigoPostal());
            pst.setString(5, p.getCiudad());
            pst.setString(6, p.getCumpleanios() != null ? p.getCumpleanios().format(formatoFecha) : "");
            
            int filas = pst.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = pst.getGeneratedKeys()) {
                    if (keys.next()) p.setId(keys.getInt(1)); // Asignar ID generado
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Error en INSERT: " + e.getMessage());
        }
        return false;
    }

    // 3. UPDATE (Actualizar un registro existente)
    public boolean actualizar(PersonaTabla p) {
        String sql = "UPDATE clientes SET nombre = ?, apellidos = ?, direccion = ?, codigo_postal = ?, ciudad = ?, cumpleanos = ? WHERE id = ?";
        
        try (Connection cnx = Conexion.getConexion();
             PreparedStatement pst = cnx.prepareStatement(sql)) {
             
            pst.setString(1, p.getNombre());
            pst.setString(2, p.getApellidos());
            pst.setString(3, p.getDireccion());
            pst.setInt(4, p.getCodigoPostal());
            pst.setString(5, p.getCiudad());
            pst.setString(6, p.getCumpleanios() != null ? p.getCumpleanios().format(formatoFecha) : "");
            pst.setInt(7, p.getId());
            
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error en UPDATE: " + e.getMessage());
        }
        return false;
    }

    // 4. DELETE (Eliminar un registro por su ID)
    public boolean eliminar(int id) {
        String sql = "DELETE FROM clientes WHERE id = ?";
        
        try (Connection cnx = Conexion.getConexion();
             PreparedStatement pst = cnx.prepareStatement(sql)) {
             
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error en DELETE: " + e.getMessage());
        }
        return false;
    }
}