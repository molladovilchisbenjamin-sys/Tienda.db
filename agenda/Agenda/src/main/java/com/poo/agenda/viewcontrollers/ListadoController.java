package com.poo.agenda.viewcontrollers;

import com.poo.agenda.App;
import com.poo.agenda.models.PersonaTabla;
import com.poo.agenda.models.ClienteDAO;
import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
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

    private App app;
    private ObservableList<PersonaTabla> registros;
    private final ClienteDAO dao = new ClienteDAO();
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        registros = FXCollections.observableArrayList();
        tblPersona.setItems(registros);
        
        cargaDatos();
        
        colNombre.setCellValueFactory(cellData -> cellData.getValue().nombreProperty());
        colApellidos.setCellValueFactory(cellData -> cellData.getValue().apellidosProperty());
        
        tblPersona.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> muestraDetallePersona(newValue));
        
        muestraDetallePersona(null);
    }   
    
    public void setApp(App mainApp) {
        this.app = mainApp;
    }
    
    private void cargaDatos() {
        registros.clear();
        registros.addAll(dao.obtenerTodos());
    }
     
    private void muestraDetallePersona(PersonaTabla reg) {
        if (reg != null) {
            lblNombre.setText(reg.getNombre());
            lblApellidos.setText(reg.getApellidos());
            lblDireccion.setText(reg.getDireccion());
            lblCodigoPostal.setText(String.valueOf(reg.getCodigoPostal()));
            lblCiudad.setText(reg.getCiudad());
            lblCumpleanios.setText(reg.getCumpleanios() != null ? reg.getCumpleanios().format(formatoFecha) : "");
        } else {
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
        PersonaTabla seleccionado = tblPersona.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            // Llamamos al DELETE del DAO
            if (dao.eliminar(seleccionado.getId())) {
                registros.remove(seleccionado);
            } else {
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("No se pudo eliminar");
                alert.setContentText("Hubo un problema al borrar de la base de datos.");
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Sin selección");
            alert.setHeaderText("Persona no seleccionada");
            alert.setContentText("Por favor selecciona una persona en la tabla.");
            alert.showAndWait();
        }
    }
    
    @FXML
    private void btnNuevo_Click() {
        PersonaTabla tempPerson = new PersonaTabla();
        boolean okClicked = muestraDialogoEditarPersona(tempPerson);
        if (okClicked) {
            registros.add(tempPerson);
        }
    }

    @FXML
    private void btnEditar_Click() {
        PersonaTabla reg = tblPersona.getSelectionModel().getSelectedItem();
        if (reg != null) {
            boolean okClicked = muestraDialogoEditarPersona(reg);
            if (okClicked) {
                muestraDetallePersona(reg);
                tblPersona.refresh(); 
            }
        } else {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("No Selection");
            alert.setHeaderText("No Person Selected");
            alert.setContentText("Please select a person in the table.");
            alert.showAndWait();
        }
    }
    
    public boolean muestraDialogoEditarPersona(PersonaTabla reg) {
       try {
           FXMLLoader loader = new FXMLLoader();
           loader.setLocation(App.class.getResource("/com/poo/agenda/views/edicion.fxml"));
           AnchorPane page = (AnchorPane) loader.load();

           Stage dialogStage = new Stage();
           dialogStage.setTitle("Edit Person");
           dialogStage.initModality(Modality.WINDOW_MODAL);
           Scene scene = new Scene(page);
           dialogStage.setScene(scene);

           EdicionController controller = loader.getController();
           controller.setEscenaDialogo(dialogStage);
           controller.setPersona(reg);

           dialogStage.showAndWait();

           return controller.siHayCambios();
       } catch (IOException e) {
           e.printStackTrace();
           return false;
       }
   }
}