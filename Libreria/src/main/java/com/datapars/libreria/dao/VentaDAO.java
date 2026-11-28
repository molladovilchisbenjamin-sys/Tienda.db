package com.datapars.libreria.dao;

import com.datapars.libreria.db.DatabaseConnection;
import com.datapars.libreria.model.Venta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {
    
    public void insertar(Venta v) throws SQLException {
        String sql = "INSERT INTO venta(id_producto, id_empleado, fecha, cantidad, monto_total) VALUES(?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, v.getIdProducto());
            ps.setInt(2, v.getIdEmpleado());
            ps.setString(3, v.getFecha());
            ps.setInt(4, v.getCantidad());
            ps.setDouble(5, v.getMontoTotal());
            ps.executeUpdate();
        }
    }

    public List<Venta> listarTodas() throws SQLException {
        List<Venta> lista = new ArrayList<>();
        // Usamos LEFT JOIN para traer los nombres reales a la tabla de historial
        String sql = "SELECT v.id_venta, v.fecha, v.cantidad, v.monto_total, " +
                     "p.titulo AS nombre_producto, e.nombre AS nombre_empleado " +
                     "FROM venta v " +
                     "LEFT JOIN producto p ON v.id_producto = p.id_producto " +
                     "LEFT JOIN empleado e ON v.id_empleado = e.id_empleado";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Venta v = new Venta();
                v.setIdVenta(rs.getInt("id_venta"));
                v.setFecha(rs.getString("fecha"));
                v.setCantidad(rs.getInt("cantidad"));
                v.setMontoTotal(rs.getDouble("monto_total"));
                v.setNombreProducto(rs.getString("nombre_producto"));
                v.setNombreEmpleado(rs.getString("nombre_empleado"));
                lista.add(v);
            }
        }
        return lista;
    }

    public Venta buscarPorId(int id) throws SQLException {
        String sql = "SELECT v.id_venta, v.fecha, v.cantidad, v.monto_total, " +
                     "p.titulo AS nombre_producto, e.nombre AS nombre_empleado " +
                     "FROM venta v " +
                     "LEFT JOIN producto p ON v.id_producto = p.id_producto " +
                     "LEFT JOIN empleado e ON v.id_empleado = e.id_empleado " +
                     "WHERE v.id_venta = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Venta v = new Venta();
                    v.setIdVenta(rs.getInt("id_venta"));
                    v.setFecha(rs.getString("fecha"));
                    v.setCantidad(rs.getInt("cantidad"));
                    v.setMontoTotal(rs.getDouble("monto_total"));
                    v.setNombreProducto(rs.getString("nombre_producto"));
                    v.setNombreEmpleado(rs.getString("nombre_empleado"));
                    return v;
                }
            }
        }
        return null;
    }
}