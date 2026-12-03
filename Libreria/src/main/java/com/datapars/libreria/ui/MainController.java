package com.datapars.libreria.ui;

import com.datapars.libreria.dao.EmpleadoDAO;
import com.datapars.libreria.dao.ProductoDAO;
import com.datapars.libreria.dao.UsuarioDAO;
import com.datapars.libreria.dao.VentaDAO;
import com.datapars.libreria.model.Empleado;
import com.datapars.libreria.model.Producto;
import com.datapars.libreria.model.Sesion;
import com.datapars.libreria.model.Usuario;
import com.datapars.libreria.model.Venta;
import com.datapars.libreria.service.VentaService;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainController {

    @FXML private TabPane mainTabPane;
    @FXML private Tab tabInventario, tabVenta, tabHistorial, tabEmpleado;

    // Inventario
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTitulo, txtAutor, txtGenero, txtPrecio, txtExistencias;
    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, Integer> colId, colExistencias;
    @FXML private TableColumn<Producto, String> colTipo, colTitulo, colAutor, colGenero;
    @FXML private TableColumn<Producto, Double> colPrecio;

    // Venta
    @FXML private ComboBox<Producto> cmbProductos;
    @FXML private TextField txtCantidad;
    @FXML private TextArea txtDetallesProducto, txtResumenCompra;
    @FXML private Button btnVender;
    @FXML private VBox panelDetallesVenta;

    // Historial
    @FXML private TextField txtBuscarIdVenta;
    @FXML private TableView<Venta> tblVentas;
    @FXML private TableColumn<Venta, Integer> colVentaId, colVentaCantidad;
    @FXML private TableColumn<Venta, String> colVentaFecha, colVentaProducto, colVentaEmpleado;
    @FXML private TableColumn<Venta, Double> colVentaTotal;

    // Empleados
    @FXML private TextField txtEmpNombre, txtEmpEdad, txtEmpRfc;
    @FXML private ComboBox<String> cmbEmpRol;
    @FXML private TableView<Empleado> tblEmpleados;
    @FXML private TableColumn<Empleado, Integer> colEmpId, colEmpEdad;
    @FXML private TableColumn<Empleado, String> colEmpNombre, colEmpRfc, colEmpRol, colEmpUser;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();
    private final VentaService ventaService = new VentaService();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();

    @FXML
    public void initialize() {
        configurarPermisos();

        mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.getContent() != null) {
                FadeTransition ft = new FadeTransition(Duration.millis(400), newTab.getContent());
                ft.setFromValue(0.0); ft.setToValue(1.0); ft.play();
            }
        });

        cmbTipo.getItems().addAll("Libro", "Revista", "Comic", "Manga", "Novela", "Diccionario", "Enciclopedia", "Cuento", "Poesía", "Biografía");
        cmbEmpRol.getItems().addAll("Administrador", "Mostrador");
        
        colId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colExistencias.setCellValueFactory(new PropertyValueFactory<>("existencias"));

        colVentaId.setCellValueFactory(new PropertyValueFactory<>("idVenta"));
        colVentaFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colVentaCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colVentaTotal.setCellValueFactory(new PropertyValueFactory<>("montoTotal"));
        
        colVentaProducto.setCellValueFactory(cellData -> {
            String nombre = cellData.getValue().getNombreProducto();
            return new SimpleStringProperty(nombre != null ? nombre : "Elemento eliminado");
        });

        colVentaEmpleado.setCellValueFactory(cellData -> {
            String nombre = cellData.getValue().getNombreEmpleado();
            return new SimpleStringProperty(nombre != null ? nombre : "Empleado despedido");
        });

        colEmpId.setCellValueFactory(new PropertyValueFactory<>("idEmpleado"));
        colEmpNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEmpEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));
        colEmpRfc.setCellValueFactory(new PropertyValueFactory<>("rfc"));
        colEmpRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
        colEmpUser.setCellValueFactory(new PropertyValueFactory<>("username")); // Muestra 'admin' o 'mostrador'

        txtCantidad.setTextFormatter(new TextFormatter<>(change -> change.getControlNewText().matches("\\d*") ? change : null));
        txtExistencias.setTextFormatter(new TextFormatter<>(change -> change.getControlNewText().matches("\\d*") ? change : null));
        txtEmpEdad.setTextFormatter(new TextFormatter<>(change -> change.getControlNewText().matches("\\d*") ? change : null));

        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                cmbTipo.setValue(newSelection.getTipo());
                txtTitulo.setText(newSelection.getTitulo());
                txtAutor.setText(newSelection.getAutor());
                txtGenero.setText(newSelection.getGenero());
                txtPrecio.setText(String.valueOf(newSelection.getPrecio()));
                txtExistencias.setText(String.valueOf(newSelection.getExistencias()));
            }
        });

        tblEmpleados.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtEmpNombre.setText(newSelection.getNombre());
                txtEmpEdad.setText(String.valueOf(newSelection.getEdad()));
                txtEmpRfc.setText(newSelection.getRfc());
                cmbEmpRol.setValue(newSelection.getRol());
            }
        });

        cmbProductos.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtDetallesProducto.setText(
                    "Título: " + newVal.getTitulo() + "\n" +
                    "Autor: " + newVal.getAutor() + "\n" +
                    "Género: " + newVal.getGenero() + "\n" +
                    "Precio Unitario: $" + String.format("%.2f", newVal.getPrecio()) + "\n" +
                    "Stock Disponible: " + newVal.getExistencias()
                );
            }
        });

        cargarProductosEnTabla();
        cargarVentasEnTabla();
        cargarEmpleadosEnTabla();
    }

    private void configurarPermisos() {
        Usuario user = Sesion.getUsuarioActual();
        if (user == null) return;
        String rol = user.getRol().trim().toLowerCase();
        
        mainTabPane.getTabs().removeAll(tabInventario, tabVenta, tabHistorial, tabEmpleado);

        if (rol.equals("administrador")) {
            mainTabPane.getTabs().addAll(tabInventario, tabVenta, tabHistorial, tabEmpleado);
        } else {
            mainTabPane.getTabs().add(tabVenta);
        }
    }

    // --- INVENTARIO ---
    private void cargarProductosEnTabla() {
        try {
            ObservableList<Producto> lista = FXCollections.observableArrayList(productoDAO.listarTodos());
            tblProductos.setItems(lista);
            cmbProductos.setItems(lista);
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleGuardarProducto() {
        if (cmbTipo.getValue() == null || txtTitulo.getText().isEmpty() || txtAutor.getText().isEmpty() || txtPrecio.getText().isEmpty() || txtExistencias.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Todos los campos son obligatorios.").showAndWait();
            return;
        }
        try {
            Producto p = new Producto();
            p.setTipo(cmbTipo.getValue());
            p.setTitulo(txtTitulo.getText().trim());
            p.setAutor(txtAutor.getText().trim());
            p.setGenero(txtGenero.getText().trim());
            p.setPrecio(Double.parseDouble(txtPrecio.getText()));
            p.setExistencias(Integer.parseInt(txtExistencias.getText()));

            productoDAO.insertarOActualizar(p);
            limpiarFormularioProducto();
            cargarProductosEnTabla();
            new Alert(Alert.AlertType.INFORMATION, "Producto guardado/actualizado.").showAndWait();
        } catch (Exception e) { new Alert(Alert.AlertType.ERROR, "Error: " + e.getMessage()).showAndWait(); }
    }

    @FXML
    private void handleActualizarProducto() {
        Producto seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;
        try {
            seleccionado.setTipo(cmbTipo.getValue());
            seleccionado.setTitulo(txtTitulo.getText().trim());
            seleccionado.setAutor(txtAutor.getText().trim());
            seleccionado.setGenero(txtGenero.getText().trim());
            seleccionado.setPrecio(Double.parseDouble(txtPrecio.getText()));
            seleccionado.setExistencias(Integer.parseInt(txtExistencias.getText()));
            productoDAO.actualizar(seleccionado);
            limpiarFormularioProducto();
            cargarProductosEnTabla();
            new Alert(Alert.AlertType.INFORMATION, "Producto actualizado.").showAndWait();
        } catch (Exception e) { new Alert(Alert.AlertType.ERROR, "Error: " + e.getMessage()).showAndWait(); }
    }

    @FXML
    private void handleEliminarProducto() {
        Producto seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar '" + seleccionado.getTitulo() + "'?", ButtonType.OK, ButtonType.CANCEL);
        if (confirmacion.showAndWait().get() == ButtonType.OK) {
            try {
                productoDAO.eliminar(seleccionado.getIdProducto());
                limpiarFormularioProducto();
                cargarProductosEnTabla();
                cargarVentasEnTabla();
            } catch (Exception e) { new Alert(Alert.AlertType.ERROR, "Error al eliminar.").showAndWait(); }
        }
    }

    private void limpiarFormularioProducto() {
        txtTitulo.clear(); txtAutor.clear(); txtGenero.clear(); txtPrecio.clear(); txtExistencias.clear(); cmbTipo.setValue(null);
        tblProductos.getSelectionModel().clearSelection();
    }

    // --- VENTA ---
    @FXML
    private void handleVender() {
        Producto seleccionado = cmbProductos.getValue();
        if (seleccionado == null || txtCantidad.getText().isEmpty()) return;

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText());
            if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");

            int idEmpleadoLogueado = Sesion.getEmpleadoActual().getIdEmpleado();
            Venta venta = ventaService.registrarVenta(seleccionado.getIdProducto(), cantidad, idEmpleadoLogueado);
            
            double subtotal = seleccionado.getPrecio() * cantidad;
            double iva = subtotal * 0.16;
            
            String ticket = "--- RECIBO DE VENTA ---\n" +
                "ID Venta: " + venta.getIdVenta() + "\n" +
                "Fecha: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "\n" +
                "Atendido por: " + Sesion.getEmpleadoActual().getNombre() + "\n" +
                "--------------------------------\n" +
                "Producto: " + seleccionado.getTitulo() + "\n" +
                "Cantidad: " + cantidad + "\n" +
                String.format("Subtotal: $%.2f\n", subtotal) +
                String.format("IVA (16%%): $%.2f\n", iva) +
                String.format("TOTAL A PAGAR: $%.2f", venta.getMontoTotal());
            
            txtResumenCompra.setText(ticket);

            FadeTransition ft = new FadeTransition(Duration.millis(800), txtResumenCompra);
            ft.setFromValue(0.0); ft.setToValue(1.0); ft.play();
            ScaleTransition st = new ScaleTransition(Duration.millis(200), panelDetallesVenta);
            st.setToX(1.02); st.setToY(1.02); st.setCycleCount(2); st.setAutoReverse(true); st.play();

            String nombreArchivo = "Ticket_Venta_" + venta.getIdVenta() + ".pdf";
            try {
                ventaService.generarTicketPDF(nombreArchivo, ticket);
                new Alert(Alert.AlertType.INFORMATION, "Venta exitosa.\nTicket: " + nombreArchivo).showAndWait();
            } catch (Exception ex) { new Alert(Alert.AlertType.WARNING, "Venta exitosa. Error PDF: " + ex.getMessage()).showAndWait(); }
            
            txtCantidad.clear(); cmbProductos.setValue(null); txtDetallesProducto.clear();
            cargarProductosEnTabla(); cargarVentasEnTabla();

        } catch (Exception e) { new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait(); }
    }

    // --- HISTORIAL ---
    private void cargarVentasEnTabla() {
        try { tblVentas.setItems(FXCollections.observableArrayList(ventaDAO.listarTodas())); } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleMostrarTodasVentas() {
        txtBuscarIdVenta.clear();
        cargarVentasEnTabla();
    }

    @FXML
    private void handleBuscarVenta() {
        try {
            Venta v = ventaDAO.buscarPorId(Integer.parseInt(txtBuscarIdVenta.getText()));
            if (v != null) tblVentas.setItems(FXCollections.observableArrayList(v));
            else { new Alert(Alert.AlertType.INFORMATION, "No encontrada.").showAndWait(); tblVentas.setItems(FXCollections.observableArrayList()); }
        } catch (Exception e) { new Alert(Alert.AlertType.ERROR, "ID inválido.").showAndWait(); }
    }

    // --- EMPLEADOS ---
    private void cargarEmpleadosEnTabla() {
        try { tblEmpleados.setItems(FXCollections.observableArrayList(empleadoDAO.listarTodos())); } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleGuardarEmpleado() {
        if (txtEmpNombre.getText().isEmpty() || txtEmpEdad.getText().isEmpty() || txtEmpRfc.getText().isEmpty() || cmbEmpRol.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Todos los campos son obligatorios.").showAndWait();
            return;
        }

        try {
            String nombre = txtEmpNombre.getText().trim();
            String rolSeleccionado = cmbEmpRol.getValue();

            // Validar que el nombre no esté repetido (para que el login no se confunda)
            for (Empleado emp : tblEmpleados.getItems()) {
                if (emp.getNombre().equalsIgnoreCase(nombre)) {
                    new Alert(Alert.AlertType.ERROR, "Ya existe un empleado con ese nombre. El nombre debe ser único para el login.").showAndWait();
                    return;
                }
            }

            Usuario usuarioBase = usuarioDAO.buscarPorRol(rolSeleccionado);
            if (usuarioBase == null) {
                new Alert(Alert.AlertType.ERROR, "No existe un rol configurado en la base de datos.").showAndWait();
                return;
            }

            Empleado e = new Empleado();
            e.setNombre(nombre);
            e.setEdad(Integer.parseInt(txtEmpEdad.getText()));
            e.setRfc(txtEmpRfc.getText().trim().toUpperCase());
            e.setIdUsuario(usuarioBase.getIdUsuario()); 
            
            empleadoDAO.insertar(e);
            
            new Alert(Alert.AlertType.INFORMATION, 
                "Empleado registrado.\n\n" +
                "Para ingresar, use:\n" +
                "Nombre: " + e.getNombre() + "\n" +
                "Contraseña: " + usuarioBase.getPassword()).showAndWait();
            
            limpiarFormularioEmpleado();
            cargarEmpleadosEnTabla();
            
        } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, "Error: " + ex.getMessage()).showAndWait(); }
    }

    @FXML
    private void handleActualizarEmpleado() {
        Empleado seleccionado = tblEmpleados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        try {
            String nuevoRol = cmbEmpRol.getValue();
            if (seleccionado.getIdEmpleado() == Sesion.getEmpleadoActual().getIdEmpleado() && !seleccionado.getRol().equals(nuevoRol)) {
                new Alert(Alert.AlertType.ERROR, "No puedes cambiar tu propio rol de administrador.").showAndWait();
                return;
            }

            int nuevoIdUsuario = seleccionado.getIdUsuario();
            if (!seleccionado.getRol().equals(nuevoRol)) {
                Usuario nuevoUsuarioBase = usuarioDAO.buscarPorRol(nuevoRol);
                if (nuevoUsuarioBase != null) {
                    nuevoIdUsuario = nuevoUsuarioBase.getIdUsuario();
                }
            }

            seleccionado.setNombre(txtEmpNombre.getText().trim());
            seleccionado.setEdad(Integer.parseInt(txtEmpEdad.getText()));
            seleccionado.setRfc(txtEmpRfc.getText().trim().toUpperCase());
            seleccionado.setIdUsuario(nuevoIdUsuario);

            empleadoDAO.actualizar(seleccionado);
            limpiarFormularioEmpleado();
            cargarEmpleadosEnTabla();
            new Alert(Alert.AlertType.INFORMATION, "Empleado actualizado.").showAndWait();
        } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, "Error: " + ex.getMessage()).showAndWait(); }
    }

    @FXML
    private void handleEliminarEmpleado() {
        Empleado seleccionado = tblEmpleados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;
        if (seleccionado.getIdEmpleado() == Sesion.getEmpleadoActual().getIdEmpleado()) {
            new Alert(Alert.AlertType.ERROR, "No puedes eliminarte a ti mismo.").showAndWait();
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar a '" + seleccionado.getNombre() + "'?", ButtonType.OK, ButtonType.CANCEL);
        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                empleadoDAO.eliminar(seleccionado.getIdEmpleado());
                limpiarFormularioEmpleado();
                cargarEmpleadosEnTabla();
            } catch (Exception e) { new Alert(Alert.AlertType.ERROR, "Error al eliminar.").showAndWait(); }
        }
    }

    private void limpiarFormularioEmpleado() {
        txtEmpNombre.clear(); txtEmpEdad.clear(); txtEmpRfc.clear(); cmbEmpRol.setValue(null);
        tblEmpleados.getSelectionModel().clearSelection();
    }

    // --- CERRAR SESIÓN ---
    @FXML
    private void handleCerrarSesion() {
        Sesion.cerrarSesion();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/datapars/libreria/ui/login.fxml"));
            Stage stage = (Stage) mainTabPane.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 850, 550));
            stage.setTitle("Librería - Iniciar Sesión");
            stage.centerOnScreen();
        } catch (Exception e) { e.printStackTrace(); }
    }
}