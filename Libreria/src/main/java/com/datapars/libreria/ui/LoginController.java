package com.datapars.libreria.ui;

import com.datapars.libreria.dao.UsuarioDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField txtNombre;
    @FXML private PasswordField txtPass;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void handleLogin() {
        if (txtNombre.getText().isEmpty() || txtPass.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Ingresa tu nombre y contraseña.").showAndWait();
            return;
        }

        try {
            boolean acceso = usuarioDAO.validarLoginEmpleado(txtNombre.getText().trim(), txtPass.getText().trim());
            
            if (acceso) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/datapars/libreria/ui/main.fxml"));
                Stage stage = (Stage) txtNombre.getScene().getWindow();
                stage.setScene(new Scene(loader.load(), 950, 600)); 
                stage.setTitle("Librería - Sistema de Gestión");
                stage.centerOnScreen();
            } else {
                new Alert(Alert.AlertType.ERROR, "Nombre no registrado o contraseña incorrecta para su rol.").showAndWait();
            }
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Error al conectar: " + e.getMessage()).showAndWait();
        }
    }
}