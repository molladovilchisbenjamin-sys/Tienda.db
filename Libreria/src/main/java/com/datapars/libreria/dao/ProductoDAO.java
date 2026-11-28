package com.datapars.libreria.dao;

import com.datapars.libreria.db.DatabaseConnection;
import com.datapars.libreria.model.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    
    public void insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO producto(tipo, titulo, autor, genero, precio, existencias) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getTipo());
            ps.setString(2, p.getTitulo());
            ps.setString(3, p.getAutor());
            ps.setString(4, p.getGenero());
            ps.setDouble(5, p.getPrecio());
            ps.setInt(6, p.getExistencias());
            ps.executeUpdate();
        }
    }

    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM producto";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    public Producto buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM producto WHERE id_producto = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearProducto(rs);
            }
        }
        return null;
    }

    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE producto SET tipo=?, titulo=?, autor=?, genero=?, precio=?, existencias=? WHERE id_producto=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getTipo());
            ps.setString(2, p.getTitulo());
            ps.setString(3, p.getAutor());
            ps.setString(4, p.getGenero());
            ps.setDouble(5, p.getPrecio());
            ps.setInt(6, p.getExistencias());
            ps.setInt(7, p.getIdProducto());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Método auxiliar para no repetir código
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setTipo(rs.getString("tipo"));
        p.setTitulo(rs.getString("titulo"));
        p.setAutor(rs.getString("autor"));
        p.setGenero(rs.getString("genero"));
        p.setPrecio(rs.getDouble("precio"));
        p.setExistencias(rs.getInt("existencias"));
        return p;
    }
}