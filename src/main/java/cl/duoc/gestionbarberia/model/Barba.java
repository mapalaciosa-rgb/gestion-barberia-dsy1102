package cl.duoc.gestionbarberia.model;

import java.time.LocalDate;

public class Barba extends AtencionBarberia {
    private boolean toallaCaliente;
    private static final double CARGO_TOALLA = 2000.0;

    public Barba() {
    }

    public Barba(int idAtencion, String nombreCliente, LocalDate fecha, String hora, double precioBase, Barbero barbero, boolean toallaCaliente) {
        super(idAtencion, nombreCliente, fecha, hora, precioBase, barbero);
        this.toallaCaliente = toallaCaliente;
    }

    public Barba(String nombreCliente, LocalDate fecha, String hora, double precioBase, Barbero barbero, boolean toallaCaliente) {
        super(nombreCliente, fecha, hora, precioBase, barbero);
        this.toallaCaliente = toallaCaliente;
    }

    public boolean isToallaCaliente() {
        return toallaCaliente;
    }

    public void setToallaCaliente(boolean toallaCaliente) {
        this.toallaCaliente = toallaCaliente;
    }

    @Override
    public String getTipoServicio() {
        return "Barba";
    }

    @Override
    public double calcularTotal() {
        return toallaCaliente ? precioBase + CARGO_TOALLA : precioBase;
    }

    @Override
    public String obtenerDetalleBoleta() {
        String extra = toallaCaliente ? " + Ritual toalla caliente ($" + (int) CARGO_TOALLA + ")" : " (Estándar)";
        return getTipoServicio() + extra + " - Barbero: " + barbero.getNombre() + " - Total: $" + (int) calcularTotal();
    }
}