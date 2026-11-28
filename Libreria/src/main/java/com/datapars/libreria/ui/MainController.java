package com.datapars.libreria.ui;

import com.datapars.libreria.dao.ProductoDAO;
import com.datapars.libreria.dao.VentaDAO;
import com.datapars.libreria.model.Producto;
import com.datapars.libreria.model.Venta;
import com.datapars.libreria.service.VentaService;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML private TabPane mainTabPane;
    
    // Pestaña 1: Inventario
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTitulo, txtAutor, txtGenero, txtPrecio, txtExistencias;
    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colTipo, colTitulo, colAutor, colGenero;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colExistencias;

    // Pestaña 2: Venta
    @FXML private ComboBox<Producto> cmbProductos;
    @FXML private TextField txtCantidad;
    @FXML private TextArea txtDetallesProducto, txtResumenCompra;
    @FXML private Button btnVender;
    @FXML private VBox panelDetallesVenta;

    // Pestaña 3: Historial
    @FXML private TextField txtBuscarIdVenta;
    @FXML private TableView<Venta> tblVentas;
    @FXML private TableColumn<Venta, Integer> colVentaId;
    @FXML private TableColumn<Venta, String> colVentaFecha, colVentaProducto, colVentaEmpleado;
    @FXML private TableColumn<Venta, Integer> colVentaCantidad;
    @FXML private TableColumn<Venta, Double> colVentaTotal;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();
    private final VentaService ventaService = new VentaService();

    @FXML
    public void initialize() {
        // Animación 1: Desvanecimiento al cambiar de pestaña
        mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.getContent() != null) {
                FadeTransition ft = new FadeTransition(Duration.millis(400), newTab.getContent());
                ft.setFromValue(0.0);
                ft.setToValue(1.0);
                ft.play();
            }
        });

        cmbTipo.getItems().addAll("Libro", "Revista", "Comic");
        
        // Configurar Tablas...
        colId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colExistencias.setCellValueFactory(new PropertyValueFactory<>("existencias"));

        colVentaId.setCellValueFactory(new PropertyValueFactory<>("idVenta"));
        colVentaFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colVentaProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colVentaEmpleado.setCellValueFactory(new PropertyValueFactory<>("nombreEmpleado"));
        colVentaCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colVentaTotal.setCellValueFactory(new PropertyValueFactory<>("montoTotal"));

        // Listeners...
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

        cmbProductos.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtDetallesProducto.setText(
                    "Título: " + newVal.getTitulo() + "\n" +
                    "Autor: " + newVal.getAutor() + "\n" +
                    "Género: " + newVal.getGenero() + "\n" +
                    "Precio Unitario: $" + newVal.getPrecio() + "\n" +
                    "Stock Disponible: " + newVal.getExistencias()
                );
            }
        });

        cargarProductosEnTabla();
        cargarVentasEnTabla();
    }

    // --- MÉTODOS DE INVENTARIO (Se mantienen igual) ---
    private void cargarProductosEnTabla() {
        try {
            ObservableList<Producto> lista = FXCollections.observableArrayList(productoDAO.listarTodos());
            tblProductos.setItems(lista);
            cmbProductos.setItems(lista);
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleGuardarProducto() {
        try {
            if (cmbTipo.getValue() == null || txtTitulo.getText().isEmpty()) return;
            Producto p = new Producto();
            p.setTipo(cmbTipo.getValue());
            p.setTitulo(txtTitulo.getText());
            p.setAutor(txtAutor.getText());
            p.setGenero(txtGenero.getText());
            p.setPrecio(Double.parseDouble(txtPrecio.getText()));
            p.setExistencias(Integer.parseInt(txtExistencias.getText()));
            productoDAO.insertar(p);
            limpiarFormularioProducto();
            cargarProductosEnTabla();
            new Alert(Alert.AlertType.INFORMATION, "Producto guardado.").showAndWait();
        } catch (Exception e) { new Alert(Alert.AlertType.ERROR, "Error: " + e.getMessage()).showAndWait(); }
    }

    @FXML
    private void handleActualizarProducto() {
        Producto seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;
        try {
            seleccionado.setTipo(cmbTipo.getValue());
            seleccionado.setTitulo(txtTitulo.getText());
            seleccionado.setAutor(txtAutor.getText());
            seleccionado.setGenero(txtGenero.getText());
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
        if (seleccionado != null) {
            try {
                productoDAO.eliminar(seleccionado.getIdProducto());
                limpiarFormularioProducto();
                cargarProductosEnTabla();
            } catch (Exception e) { new Alert(Alert.AlertType.ERROR, "Error al eliminar.").showAndWait(); }
        }
    }

    private void limpiarFormularioProducto() {
        txtTitulo.clear(); txtAutor.clear(); txtGenero.clear(); 
        txtPrecio.clear(); txtExistencias.clear(); cmbTipo.setValue(null);
        tblProductos.getSelectionModel().clearSelection();
    }

    // --- MÉTODOS DE VENTA (Con animaciones) ---
    @FXML
    private void handleVender() {
        Producto seleccionado = cmbProductos.getValue();
        if (seleccionado == null || txtCantidad.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Selecciona un producto y cantidad.").showAndWait();
            return;
        }

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText());
            double total = ventaService.registrarVenta(seleccionado.getIdProducto(), cantidad, 1);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            txtResumenCompra.setText(
                "--- RECIBO DE VENTA ---\n" +
                "Fecha: " + LocalDateTime.now().format(formatter) + "\n" +
                "Atendido por: Empleado Mostrador\n" +
                "Producto: " + seleccionado.getTitulo() + "\n" +
                "Cantidad: " + cantidad + "\n" +
                "TOTAL A PAGAR: $" + total
            );

            // ANIMACIÓN 2: Efecto de desvanecimiento en el recibo
            FadeTransition ft = new FadeTransition(Duration.millis(800), txtResumenCompra);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.play();

            // ANIMACIÓN 3: Efecto "Rebote" (Pulso) en el panel al vender
            ScaleTransition st = new ScaleTransition(Duration.millis(200), panelDetallesVenta);
            st.setFromX(1.0); st.setFromY(1.0);
            st.setToX(1.02); st.setToY(1.02);
            st.setCycleCount(2);
            st.setAutoReverse(true);
            st.play();
            
            txtCantidad.clear();
            cmbProductos.setValue(null);
            txtDetallesProducto.clear();
            cargarProductosEnTabla();
            cargarVentasEnTabla();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    // --- MÉTODOS DE HISTORIAL ---
    private void cargarVentasEnTabla() {
        try {
            tblVentas.setItems(FXCollections.observableArrayList(ventaDAO.listarTodas()));
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleMostrarTodasVentas() {
        txtBuscarIdVenta.clear();
        cargarVentasEnTabla();
    }

    @FXML
    private void handleBuscarVenta() {
        try {
            int id = Integer.parseInt(txtBuscarIdVenta.getText());
            Venta v = ventaDAO.buscarPorId(id);
            if (v != null) {
                tblVentas.setItems(FXCollections.observableArrayList(v));
            } else {
                new Alert(Alert.AlertType.INFORMATION, "No se encontró la venta.").showAndWait();
                tblVentas.setItems(FXCollections.observableArrayList());
            }
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Ingresa un ID numérico válido.").showAndWait();
        } catch (Exception e) { e.printStackTrace(); }
    }
}