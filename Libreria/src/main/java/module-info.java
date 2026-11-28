module com.datapars.libreria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.datapars.libreria to javafx.fxml;
    opens com.datapars.libreria.ui to javafx.fxml;       // Vital para que funcionen los controladores
    opens com.datapars.libreria.model to javafx.base;    // Vital para los ComboBox y TableView
    
    exports com.datapars.libreria;
}