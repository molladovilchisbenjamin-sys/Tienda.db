package com.datapars.libreria.dao;

import com.datapars.libreria.db.DatabaseConnection;
import com.datapars.libreria.model.Empleado;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {
    
    public void insertar(Empleado e) throws SQLException {
        String sql = "INSERT INTO empleado(nombre, edad, rfc, id_usuario) VALUES(?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setInt(2, e.getEdad());
            ps.setString(3, e.getRfc());
            ps.setInt(4, e.getIdUsuario());
            ps.executeUpdate();
        }
    }

    // NUEVO MÉTODO: Listar con JOIN para traer el Rol
    public List<Empleado> listarTodos() throws SQLException {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT e.id_empleado, e.nombre, e.edad, e.rfc, e.id_usuario, u.rol, u.username " +
                     "FROM empleado e " +
                     "INNER JOIN usuario u ON e.id_usuario = u.id_usuario";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Empleado e = new Empleado();
                e.setIdEmpleado(rs.getInt("id_empleado"));
                e.setNombre(rs.getString("nombre"));
                e.setEdad(rs.getInt("edad"));
                e.setRfc(rs.getString("rfc"));
                e.setIdUsuario(rs.getInt("id_usuario"));
                e.setRol(rs.getString("rol"));
                e.setUsername(rs.getString("username"));
                lista.add(e);
            }
        }
        return lista;
    }

    // NUEVO MÉTODO: Actualizar Empleado y su Rol
    public void actualizar(Empleado e) throws SQLException {
        String sql = "UPDATE empleado SET nombre=?, edad=?, rfc=?, id_usuario=? WHERE id_empleado=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setInt(2, e.getEdad());
            ps.setString(3, e.getRfc());
            ps.setInt(4, e.getIdUsuario()); // El id_usuario cambia si cambia el rol
            ps.setInt(5, e.getIdEmpleado());
            ps.executeUpdate();
        }
    }

    // NUEVO MÉTODO: Eliminar Empleado
    public void eliminar(int idEmpleado) throws SQLException {
        String sql = "DELETE FROM empleado WHERE id_empleado = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            ps.executeUpdate();
        }
    }
}