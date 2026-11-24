module com.poo.agenda {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.poo.agenda to javafx.fxml;
    exports com.poo.agenda;
    
    opens com.poo.agenda.viewcontrollers to javafx.fxml;
    exports com.poo.agenda.viewcontrollers;
}
