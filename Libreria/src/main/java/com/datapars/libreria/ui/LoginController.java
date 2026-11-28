package com.datapars.libreria.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;

    @FXML
    private void handleLogin() {
        if (txtUser.getText().equals("admin") && txtPass.getText().equals("1234")) {
            try {
                // Ruta corregida apuntando a la carpeta ui
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/datapars/libreria/ui/main.fxml"));
                Stage stage = (Stage) txtUser.getScene().getWindow();
                stage.setScene(new Scene(loader.load(), 600, 450));
                stage.setTitle("Librería - Sistema de Ventas");
                stage.centerOnScreen();
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Error al cargar la ventana principal: " + e.getMessage()).showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Credenciales incorrectas. Usa admin/1234");
            alert.showAndWait();
        }
    }
}