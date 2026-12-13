package cl.duoc.gestionbarberia.model;

import java.time.LocalDate;

public abstract class AtencionBarberia implements Facturable {
    protected int idAtencion;
    protected String nombreCliente;
    protected LocalDate fecha;
    protected String hora;
    protected double precioBase;
    protected Barbero barbero;

    public AtencionBarberia() {
    }

    public AtencionBarberia(int idAtencion, String nombreCliente, LocalDate fecha, String hora, double precioBase, Barbero barbero) {
        this.idAtencion = idAtencion;
        this.nombreCliente = nombreCliente;
        this.fecha = fecha;
        this.hora = hora;
        this.precioBase = precioBase;
        this.barbero = barbero;
    }

    public AtencionBarberia(String nombreCliente, LocalDate fecha, String hora, double precioBase, Barbero barbero) {
        this.nombreCliente = nombreCliente;
        this.fecha = fecha;
        this.hora = hora;
        this.precioBase = precioBase;
        this.barbero = barbero;
    }

    public abstract String getTipoServicio();

    public int getIdAtencion() {
        return idAtencion;
    }

    public void setIdAtencion(int idAtencion) {
        this.idAtencion = idAtencion;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public Barbero getBarbero() {
        return barbero;
    }

    public void setBarbero(Barbero barbero) {
        this.barbero = barbero;
    }
}