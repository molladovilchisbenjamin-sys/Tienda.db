package com.datapars.libreria.service;

import com.datapars.libreria.dao.ProductoDAO;
import com.datapars.libreria.dao.VentaDAO;
import com.datapars.libreria.db.DatabaseConnection;
import com.datapars.libreria.model.DetalleVenta;
import com.datapars.libreria.model.Venta;
import com.lowagie.text.Document;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class VentaService {
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();

    // Registra un carrito completo (List<DetalleVenta>)
    public Venta registrarVenta(List<DetalleVenta> carrito, int idEmpleado) throws SQLException {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        // 1. Calcular totales
        double subtotal = 0;
        for (DetalleVenta d : carrito) {
            subtotal += d.getSubtotal();
        }
        double iva = subtotal * 0.16;
        double total = subtotal + iva;

        // 2. Crear la cabecera de la venta
        Venta venta = new Venta();
        venta.setIdEmpleado(idEmpleado);
        venta.setFecha(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        venta.setSubtotal(subtotal);
        venta.setIva(iva);
        venta.setMontoTotal(total);

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // INICIAR TRANSACCIÓN

            // 3. Guardar la cabecera y obtener su ID
            int idVentaGenerado = ventaDAO.insertar(venta, conn);
            venta.setIdVenta(idVentaGenerado);

            // 4. Guardar cada detalle y descontar stock
            for (DetalleVenta d : carrito) {
                d.setIdVenta(idVentaGenerado);
                ventaDAO.insertarDetalle(d, conn);
                productoDAO.descontarStock(d.getIdProducto(), d.getCantidad(), conn);
            }

            conn.commit(); // CONFIRMAR TRANSACCIÓN (Si todo salió bien)
            return venta;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // CANCELAR TODO SI HAY ERROR
                    System.err.println("Transacción cancelada (Rollback) por error.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    // Generación de PDF (se mantiene igual)
    public void generarTicketPDF(String nombreArchivo, String contenido) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(nombreArchivo));
        document.open();
        document.add(new Paragraph(contenido, FontFactory.getFont(FontFactory.COURIER, 12)));
        document.close();
    }
}