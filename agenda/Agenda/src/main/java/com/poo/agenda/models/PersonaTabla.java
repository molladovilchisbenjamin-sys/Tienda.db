package com.poo.agenda.models;

import java.time.LocalDate;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class PersonaTabla {
    private final IntegerProperty id;
    private final StringProperty nombre;
    private final StringProperty apellidos;
    private final StringProperty direccion;
    private final IntegerProperty codigoPostal;
    private final StringProperty ciudad;
    private final ObjectProperty<LocalDate> cumpleanios;

    public PersonaTabla() {
        this(0, null, null, null, 0, null, null);
    }

    // Constructor para la base de datos
    public PersonaTabla(int id, String nombre, String apellidos, String direccion, int codigoPostal, String ciudad, LocalDate cumpleanios) {
        this.id = new SimpleIntegerProperty(id);
        this.nombre = new SimpleStringProperty(nombre);
        this.apellidos = new SimpleStringProperty(apellidos);
        this.direccion = new SimpleStringProperty(direccion);
        this.codigoPostal = new SimpleIntegerProperty(codigoPostal);
        this.ciudad = new SimpleStringProperty(ciudad);
        this.cumpleanios = new SimpleObjectProperty<>(cumpleanios);
    }

    // --- ID ---
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    // --- Nombre ---
    public String getNombre() { return nombre.get(); }
    public void setNombre(String nombre) { this.nombre.set(nombre); }
    public StringProperty nombreProperty() { return nombre; }

    // --- Apellidos ---
    public String getApellidos() { return apellidos.get(); }
    public void setApellidos(String apellidos) { this.apellidos.set(apellidos); }
    public StringProperty apellidosProperty() { return apellidos; }

    // --- Direccion ---
    public String getDireccion() { return direccion.get(); }
    public void setDireccion(String direccion) { this.direccion.set(direccion); }
    public StringProperty direccionProperty() { return direccion; }

    // --- Codigo Postal ---
    public int getCodigoPostal() { return codigoPostal.get(); }
    public void setCodigoPostal(int codigoPostal) { this.codigoPostal.set(codigoPostal); }
    public IntegerProperty codigoPostalProperty() { return codigoPostal; }

    // --- Ciudad (Corregido el error de escritura) ---
    public String getCiudad() { return ciudad.get(); }
    public void setCiudad(String ciudad) { this.ciudad.set(ciudad); }
    public StringProperty ciudadProperty() { return ciudad; }

    // --- Cumpleaños ---
    public LocalDate getCumpleanios() { return cumpleanios.get(); }
    public void setCumpleanios(LocalDate cumpleanios) { this.cumpleanios.set(cumpleanios); }
    public ObjectProperty<LocalDate> cumpleaniosProperty() { return cumpleanios; }
}