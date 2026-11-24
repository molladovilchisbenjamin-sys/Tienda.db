/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.poo.agenda.viewcontrollers;

//import com.example.modelo.Persona;
//import com.example.utils.Fechas;

import com.poo.agenda.App;
import com.poo.agenda.models.PersonaTabla;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ListadoController implements Initializable {
  
    @FXML private TableView<PersonaTabla> tblPersona;
    @FXML private TableColumn<PersonaTabla, String> colNombre;
    @FXML private TableColumn<PersonaTabla, String> colApellidos;

    @FXML private Label lblNombre;
    @FXML private Label lblApellidos;
    @FXML private Label lblDireccion;
    @FXML private Label lblCodigoPostal;
    @FXML private Label lblCiudad;
    @FXML private Label lblCumpleanios;

    // Para referencia a la app lanzadora.
    private App app;

    
    private ObservableList<PersonaTabla> registros;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Cargamos los datos para la tabla
        registros = FXCollections.observableArrayList();
        cargaDatos();
        
        // Inicializa la tabla de dos columnas con datos cruciales de la persona.
        colNombre.setCellValueFactory(cellData -> cellData.getValue().nombreProperty());
        colApellidos.setCellValueFactory(cellData -> cellData.getValue().apellidosProperty());
        
        // Ponemos un listener a la tabla que reporte un cambio en la selección.
        tblPersona.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> muestraDetallePersona(newValue));
        
        // Limpiamos los detalles de la persona.
        muestraDetallePersona(null);
    }   
    
    /**
     * El constructor por defecto.
     * El constructor por defecto no juega, pues es llamado antes de initialize().
     */
    public ListadoController() {}

    /**
     * Se llama por la aplicación principal para darse referencia a si misma (pues la ocupo mas adelante).
     * 
     * @param App
     */
    public void setApp(App mainApp) {
        this.app = mainApp;
    }
    
    private void cargaDatos() {
        registros.add(new PersonaTabla("Hans", "Muster"));
        registros.add(new PersonaTabla("Ruth", "Mueller"));
        registros.add(new PersonaTabla("Heinz", "Kurz"));
        registros.add(new PersonaTabla("Cornelia", "Meier"));
        registros.add(new PersonaTabla("Werner", "Meyer"));
        registros.add(new PersonaTabla("Lydia", "Kunz"));
        registros.add(new PersonaTabla("Anna", "Best"));
        registros.add(new PersonaTabla("Stefan", "Meier"));
        registros.add(new PersonaTabla("Martin", "Mueller"));
        
        this.tblPersona.setItems(registros);
    }
     
    private void muestraDetallePersona(PersonaTabla reg) {
        if (reg != null) {
            // Llena los campos con información de la Persona para la tabla.
            lblNombre.setText(reg.getNombre());
            lblApellidos.setText(reg.getApellidos());
            lblDireccion.setText(reg.getDireccion());
            lblCodigoPostal.setText(Integer.toString(reg.getCodigoPostal()));
            lblCiudad.setText(reg.getCuidad());

            //lblCumpleanios.setText(Fechas.format(persona.getCumpleanios()));
        } else {
            // El registro es nullo, limpio el texto.
            lblNombre.setText("");
            lblApellidos.setText("");
            lblDireccion.setText("");
            lblCodigoPostal.setText("");
            lblCiudad.setText("");

            lblCumpleanios.setText("");
        }
    }
    
    @FXML
    private void btnBorrar_Click() {
        int selectedIndex = tblPersona.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            tblPersona.getItems().remove(selectedIndex);
        } else {
            // Nada seleccionado.
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Sin selección");
            alert.setHeaderText("Persona no seleccionada");
            alert.setContentText("Por favor selecciona una persona en la tabla.");
            alert.showAndWait();
        }
    }
    
    /**
     * Invocado cuando se da clic en nuevo. Abre un dialogo personalizado para
     * agregar un nuevo registro.
    */
    @FXML
    private void btnNuevo_Click() {
        PersonaTabla tempPerson = new PersonaTabla();
        boolean okClicked = muestraDialogoEditarPersona(tempPerson);
        if (okClicked) {
            this.registros.add(tempPerson);
        }
    }

    /**
     * Called when the user clicks the edit button. Opens a dialog to edit
     * details for the selected person.
     */
    @FXML
    private void btnEditar_Click() {
        PersonaTabla reg = tblPersona.getSelectionModel().getSelectedItem();
        if (reg != null) {
            boolean okClicked = muestraDialogoEditarPersona(reg);
            if (okClicked) {
                muestraDetallePersona(reg);
            }

        } else {
            // Nothing selected.
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("No Selection");
            alert.setHeaderText("No Person Selected");
            alert.setContentText("Please select a person in the table.");
            alert.showAndWait();
        }
    }
    
    /**
    * Abre un dialogo para mantenimiento de registro. El usuario decide si se
    * guardan los datos.
    * 
    * @param reg el objeto a editar
    * @return true si se da clic en OK, false en otro caso.
    */
    public boolean muestraDialogoEditarPersona(PersonaTabla reg) {
       try {
           // Cargamos el fxml para llenar el dialogo.
           FXMLLoader loader = new FXMLLoader();
           loader.setLocation(App.class.getResource("/com/poo/agenda/views/edicion.fxml"));
           AnchorPane page = (AnchorPane) loader.load();

           // Create the dialog Stage.
           Stage dialogStage = new Stage();
           dialogStage.setTitle("Edit Person");
           dialogStage.initModality(Modality.WINDOW_MODAL);
           //dialogStage.initOwner(etapa);
           Scene scene = new Scene(page);
           dialogStage.setScene(scene);

           // Set the person into the controller.
           EdicionController controller = loader.getController();
           controller.setEscenaDialogo(dialogStage);
           controller.setPersona(reg);

           // Show the dialog and wait until the user closes it
           dialogStage.showAndWait();

           return controller.siHayCambios();
       } catch (IOException e) {
           e.printStackTrace();
           return false;
       }
   }
}

