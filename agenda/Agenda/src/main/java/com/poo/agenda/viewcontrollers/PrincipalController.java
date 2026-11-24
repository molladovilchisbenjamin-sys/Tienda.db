package com.poo.agenda.viewcontrollers;

import com.poo.agenda.App;
import java.io.IOException;
import javafx.fxml.FXML;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;


public final class PrincipalController implements Initializable{
    
    @FXML private BorderPane borderPane;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Aquí borderPanePrincipal YA está inyectado y no es null
        AnchorPane contenido = cargarAnchorPane("/com/poo/agenda/views/listado.fxml");

        // Se inserta dinámicamente por programación en las regiones del BorderPane
        if (contenido != null) {
            borderPane.setCenter(contenido);
        }
    }

    private AnchorPane cargarAnchorPane(String rutaFxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            return loader.load();
        } catch (IOException e) {
            System.err.println("No se pudo cargar el FXML: " + rutaFxml);
            e.printStackTrace();
            return null;
        }
    }
}
