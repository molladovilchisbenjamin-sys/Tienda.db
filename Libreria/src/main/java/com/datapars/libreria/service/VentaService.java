package com.datapars.libreria.service;

import com.datapars.libreria.dao.ProductoDAO;
import com.datapars.libreria.dao.VentaDAO;
import com.datapars.libreria.model.Producto;
import com.datapars.libreria.model.Venta;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class VentaService {
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();

    public double registrarVenta(int idProducto, int cantidad, int idEmpleado) throws SQLException {
        Producto p = productoDAO.buscarPorId(idProducto);
        if (p == null) throw new IllegalArgumentException("Producto no encontrado.");
        if (p.getExistencias() < cantidad) throw new IllegalArgumentException("No hay suficientes existencias. Stock actual: " + p.getExistencias());
        
        double montoTotal = p.getPrecio() * cantidad;
        
        // 1. Descontar del inventario
        p.setExistencias(p.getExistencias() - cantidad);
        productoDAO.actualizar(p);

        // 2. Registrar la venta
        Venta v = new Venta();
        v.setIdProducto(idProducto);
        v.setIdEmpleado(idEmpleado);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        v.setFecha(LocalDateTime.now().format(formatter));
        
        v.setCantidad(cantidad);
        v.setMontoTotal(montoTotal);
        
        ventaDAO.insertar(v);
        return montoTotal;
    }
}