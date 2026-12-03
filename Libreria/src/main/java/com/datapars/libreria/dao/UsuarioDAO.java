package com.datapars.libreria.dao;

import com.datapars.libreria.db.DatabaseConnection;
import com.datapars.libreria.model.Empleado;
import com.datapars.libreria.model.Sesion;
import com.datapars.libreria.model.Usuario;
import java.sql.*;

public class UsuarioDAO {
    
    // Valida el Nombre del Empleado y la Contraseña del Rol
    public boolean validarLoginEmpleado(String nombreEmpleado, String password) throws SQLException {
        String sql = "SELECT u.id_usuario, u.username, u.password, u.rol, " +
                     "e.id_empleado, e.nombre, e.edad, e.rfc " +
                     "FROM empleado e " +
                     "INNER JOIN usuario u ON e.id_usuario = u.id_usuario " +
                     "WHERE e.nombre = ? AND u.password = ?";
                     
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreEmpleado);
            ps.setString(2, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("id_usuario"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setRol(rs.getString("rol"));
                    
                    Empleado e = new Empleado();
                    e.setIdEmpleado(rs.getInt("id_empleado"));
                    e.setNombre(rs.getString("nombre"));
                    e.setEdad(rs.getInt("edad"));
                    e.setRfc(rs.getString("rfc"));
                    e.setIdUsuario(u.getIdUsuario());
                    
                    Sesion.iniciarSesion(u, e);
                    return true;
                }
            }
        }
        return false;
    }

    public Usuario buscarPorRol(String rol) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE rol = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("id_usuario"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setRol(rs.getString("rol"));
                    return u;
                }
            }
        }
        return null;
    }

    public int insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuario(username, password, rol) VALUES(?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRol());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }
}