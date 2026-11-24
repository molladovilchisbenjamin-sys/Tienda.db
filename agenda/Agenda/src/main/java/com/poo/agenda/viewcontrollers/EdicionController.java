package com.poo.agenda.viewcontrollers;

//import com.example.modelo.Persona;
//import com.example.utils.Fechas;
import com.poo.agenda.models.PersonaTabla;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

/**
 * FXML Controller class
 *
 * @author erick
 */
public class EdicionController implements Initializable {
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidos;
    @FXML
    private TextField txtDireccion;
    @FXML
    private TextField txtCiudad;
    @FXML
    private TextField txtCodigoPostal;
    @FXML
    private TextField txtCumpleanios;

    private Stage dlgEditarPersona;
    private PersonaTabla reg;
    private boolean hayCambios = false;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void btnAceptar_Click(ActionEvent event) {
        if (esEntradaValida()) {
            reg.setNombre(txtNombre.getText());
            reg.setApellidos(txtApellidos.getText());
            reg.setDireccion(txtDireccion.getText());
            reg.setCodigoPostal(Integer.parseInt(txtCodigoPostal.getText()));
            reg.setCuidad(txtCiudad.getText());
            //reg.setCumpleanios(Fechas.parse(txtCumpleanios.getText()));

            hayCambios = true;
            dlgEditarPersona.close();
        }
    }

    @FXML
    private void btnCancelar_Click(ActionEvent event) {
        dlgEditarPersona.close();
    }
    
    public void setPersona(PersonaTabla reg) {
        this.reg = reg;

        txtNombre.setText(reg.getNombre());
        txtApellidos.setText(reg.getApellidos());
        txtDireccion.setText(reg.getDireccion());
        txtCodigoPostal.setText(Integer.toString(reg.getCodigoPostal()));
        txtCiudad.setText(reg.getCuidad());
        //txtCumpleanios.setText(Fechas.format(persona.getCumpleanios()));
        txtCumpleanios.setPromptText("dd.mm.yyyy");
    }
    
    public void setEscenaDialogo(Stage stage) {
        this.dlgEditarPersona = stage;
    }
    
    public boolean siHayCambios() {
        return hayCambios;
    }
    
    private boolean esEntradaValida() {
        String errorMessage = "";

        if (txtNombre.getText() == null || txtNombre.getText().length() == 0) {
            errorMessage += "No valid first name!\n"; 
        }
        if (txtApellidos.getText() == null || txtApellidos.getText().length() == 0) {
            errorMessage += "No valid last name!\n"; 
        }
        if (txtDireccion.getText() == null || txtDireccion.getText().length() == 0) {
            errorMessage += "No valid street!\n"; 
        }

        if (txtCodigoPostal.getText() == null || txtCodigoPostal.getText().length() == 0) {
            errorMessage += "No valid postal code!\n"; 
        } else {
            // try to parse the postal code into an int.
            try {
                Integer.parseInt(txtCodigoPostal.getText());
            } catch (NumberFormatException e) {
                errorMessage += "No valid postal code (must be an integer)!\n"; 
            }
        }

        if (txtCiudad.getText() == null || txtCiudad.getText().length() == 0) {
            errorMessage += "No valid city!\n"; 
        }

        if (txtCumpleanios.getText() == null || txtCumpleanios.getText().length() == 0) {
            errorMessage += "No valid birthday!\n";
        } else {
            /*if (!Fechas.validDate(txtCumpleanios.getText())) {
                errorMessage += "No valid birthday. Use the format dd.mm.yyyy!\n";
            }*/
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            // Show the error message.
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Invalid Fields");
            alert.setHeaderText("Please correct invalid fields");
            alert.setContentText(errorMessage);
            alert.showAndWait();

            return false;
        }
    }
}
