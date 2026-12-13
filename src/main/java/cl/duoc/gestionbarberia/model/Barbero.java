package cl.duoc.gestionbarberia.model;

public class Barbero {
    private int idBarbero;
    private String nombre;
    private String especialidad;
    private String telefono;

    public Barbero() {
    }

    public Barbero(int idBarbero, String nombre, String especialidad, String telefono) {
        this.idBarbero = idBarbero;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.telefono = telefono;
    }

    public Barbero(String nombre, String especialidad, String telefono) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.telefono = telefono;
    }

    public int getIdBarbero() {
        return idBarbero;
    }

    public void setIdBarbero(int idBarbero) {
        this.idBarbero = idBarbero;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // Permite que los ComboBox de JavaFX muestren el nombre y especialidad de forma legible
    @Override
    public String toString() {
        return nombre + " (" + especialidad + ")";
    }
}