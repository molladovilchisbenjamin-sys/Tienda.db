package com.datapars.libreria.dao;

import com.datapars.libreria.db.DatabaseConnection;
import com.datapars.libreria.model.DetalleVenta;
import com.datapars.libreria.model.Venta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {
    
    // 1. Guarda la "cabecera" de la venta
    public int insertar(Venta v, Connection conn) throws SQLException {
        String sql = "INSERT INTO venta(id_empleado, fecha, subtotal, iva, monto_total) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getIdEmpleado());
            ps.setString(2, v.getFecha());
            ps.setDouble(3, v.getSubtotal());
            ps.setDouble(4, v.getIva());
            ps.setDouble(5, v.getMontoTotal());
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    // 2. Guarda cada producto del carrito
    public void insertarDetalle(DetalleVenta d, Connection conn) throws SQLException {
        String sql = "INSERT INTO detalle_venta(id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getIdVenta());
            ps.setInt(2, d.getIdProducto());
            ps.setInt(3, d.getCantidad());
            ps.setDouble(4, d.getPrecioUnitario());
            ps.setDouble(5, d.getSubtotal());
            ps.executeUpdate();
        }
    }

    // 3. Listar ventas para el historial (ya no trae producto, solo el encabezado)
    public List<Venta> listarTodas() throws SQLException {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT v.id_venta, v.fecha, v.subtotal, v.iva, v.monto_total, " +
                     "e.nombre AS nombre_empleado " +
                     "FROM venta v " +
                     "LEFT JOIN empleado e ON v.id_empleado = e.id_empleado " +
                     "ORDER BY v.id_venta DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Venta v = new Venta();
                v.setIdVenta(rs.getInt("id_venta"));
                v.setFecha(rs.getString("fecha"));
                v.setSubtotal(rs.getDouble("subtotal"));
                v.setIva(rs.getDouble("iva"));
                v.setMontoTotal(rs.getDouble("monto_total"));
                v.setNombreEmpleado(rs.getString("nombre_empleado"));
                lista.add(v);
            }
        }
        return lista;
    }

    // 4. Buscar una venta específica
    public Venta buscarPorId(int id) throws SQLException {
        String sql = "SELECT v.id_venta, v.fecha, v.subtotal, v.iva, v.monto_total, " +
                     "e.nombre AS nombre_empleado " +
                     "FROM venta v " +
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
                    v.setSubtotal(rs.getDouble("subtotal"));
                    v.setIva(rs.getDouble("iva"));
                    v.setMontoTotal(rs.getDouble("monto_total"));
                    v.setNombreEmpleado(rs.getString("nombre_empleado"));
                    return v;
                }
            }
        }
        return null;
    }
    
    // 5. (Opcional) Obtener los productos de una venta para ver el ticket completo
    public List<DetalleVenta> listarDetalles(int idVenta) throws SQLException {
        List<DetalleVenta> lista = new ArrayList<>();
        String sql = "SELECT d.*, p.titulo AS nombre_producto FROM detalle_venta d " +
                     "LEFT JOIN producto p ON d.id_producto = p.id_producto " +
                     "WHERE d.id_venta = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleVenta d = new DetalleVenta();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setIdVenta(rs.getInt("id_venta"));
                    d.setIdProducto(rs.getInt("id_producto"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getDouble("precio_unitario"));
                    d.setSubtotal(rs.getDouble("subtotal"));
                    d.setNombreProducto(rs.getString("nombre_producto"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }
}