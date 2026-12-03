module com.datapars.libreria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires com.github.librepdf.openpdf; // Para los PDFs
    requires java.desktop;                // Requerido por OpenPDF para fuentes

    opens com.datapars.libreria to javafx.fxml;
    opens com.datapars.libreria.ui to javafx.fxml;
    opens com.datapars.libreria.model to javafx.base;
    
    exports com.datapars.libreria;
}