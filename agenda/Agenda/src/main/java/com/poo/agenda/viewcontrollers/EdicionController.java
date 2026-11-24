package com.poo.agenda.viewcontrollers;

import com.poo.agenda.models.PersonaTabla;
import com.poo.agenda.models.ClienteDAO;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

public class EdicionController implements Initializable {
    
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellidos;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtCiudad;
    @FXML private TextField txtCodigoPostal;
    @FXML private TextField txtCumpleanios;

    private Stage dlgEditarPersona;
    private PersonaTabla reg;
    private boolean hayCambios = false;
    
    private final ClienteDAO dao = new ClienteDAO();
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {}

    @FXML
    private void btnAceptar_Click(ActionEvent event) {
        if (esEntradaValida()) {
            
            // Actualizamos los datos del objeto en memoria
            reg.setNombre(txtNombre.getText());
            reg.setApellidos(txtApellidos.getText());
            reg.setDireccion(txtDireccion.getText());
            reg.setCodigoPostal(Integer.parseInt(txtCodigoPostal.getText()));
            reg.setCiudad(txtCiudad.getText());
            if (!txtCumpleanios.getText().isEmpty()) {
                reg.setCumpleanios(LocalDate.parse(txtCumpleanios.getText(), formatoFecha));
            }

            boolean exito;
            
            // Si el ID es 0, usamos INSERT. Si no, usamos UPDATE.
            if (reg.getId() == 0) {
                exito = dao.insertar(reg);
            } else {
                exito = dao.actualizar(reg);
            }

            if (exito) {
                hayCambios = true;
                ((Stage) txtNombre.getScene().getWindow()).close();
            } else {
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Error al guardar");
                alert.setContentText("No se pudo guardar en la base de datos.");
                alert.showAndWait();
            }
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
        txtCodigoPostal.setText(reg.getCodigoPostal() == 0 ? "" : String.valueOf(reg.getCodigoPostal()));
        txtCiudad.setText(reg.getCiudad());
        
        if (reg.getCumpleanios() != null) {
            txtCumpleanios.setText(reg.getCumpleanios().format(formatoFecha));
        } else {
            txtCumpleanios.setText("");
        }
        txtCumpleanios.setPromptText("dd.MM.yyyy");
    }
    
    public void setEscenaDialogo(Stage stage) {
        this.dlgEditarPersona = stage;
    }
    
    public boolean siHayCambios() {
        return hayCambios;
    }
    
    private boolean esEntradaValida() {
        String errorMessage = "";

        if (txtNombre.getText() == null || txtNombre.getText().isEmpty()) {
            errorMessage += "No valid first name!\n"; 
        }
        if (txtApellidos.getText() == null || txtApellidos.getText().isEmpty()) {
            errorMessage += "No valid last name!\n"; 
        }
        if (txtDireccion.getText() == null || txtDireccion.getText().isEmpty()) {
            errorMessage += "No valid street!\n"; 
        }

        if (txtCodigoPostal.getText() == null || txtCodigoPostal.getText().isEmpty()) {
            errorMessage += "No valid postal code!\n"; 
        } else {
            try {
                Integer.parseInt(txtCodigoPostal.getText());
            } catch (NumberFormatException e) {
                errorMessage += "No valid postal code (must be an integer)!\n"; 
            }
        }

        if (txtCiudad.getText() == null || txtCiudad.getText().isEmpty()) {
            errorMessage += "No valid city!\n"; 
        }

        if (txtCumpleanios.getText() == null || txtCumpleanios.getText().isEmpty()) {
            errorMessage += "No valid birthday! Use format dd.MM.yyyy\n";
        } else {
            try {
                LocalDate.parse(txtCumpleanios.getText(), formatoFecha);
            } catch (Exception e) {
                errorMessage += "Invalid birthday format! Use dd.MM.yyyy (e.g., 04.01.2006)\n";
            }
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Invalid Fields");
            alert.setHeaderText("Please correct invalid fields");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
}