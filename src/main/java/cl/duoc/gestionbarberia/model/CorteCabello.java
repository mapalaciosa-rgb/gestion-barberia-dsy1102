package cl.duoc.gestionbarberia.model;

import java.time.LocalDate;

public class CorteCabello extends AtencionBarberia {
    private boolean incluyeLavado;
    private static final double CARGO_LAVADO = 2500.0;

    public CorteCabello() {
    }

    public CorteCabello(int idAtencion, String nombreCliente, LocalDate fecha, String hora, double precioBase, Barbero barbero, boolean incluyeLavado) {
        super(idAtencion, nombreCliente, fecha, hora, precioBase, barbero);
        this.incluyeLavado = incluyeLavado;
    }

    public CorteCabello(String nombreCliente, LocalDate fecha, String hora, double precioBase, Barbero barbero, boolean incluyeLavado) {
        super(nombreCliente, fecha, hora, precioBase, barbero);
        this.incluyeLavado = incluyeLavado;
    }

    public boolean isIncluyeLavado() {
        return incluyeLavado;
    }

    public void setIncluyeLavado(boolean incluyeLavado) {
        this.incluyeLavado = incluyeLavado;
    }

    @Override
    public String getTipoServicio() {
        return "Corte de Cabello";
    }

    @Override
    public double calcularTotal() {
        return incluyeLavado ? precioBase + CARGO_LAVADO : precioBase;
    }

    @Override
    public String obtenerDetalleBoleta() {
        String extra = incluyeLavado ? " + Lavado capilar ($" + (int) CARGO_LAVADO + ")" : " (Sin lavado)";
        return getTipoServicio() + extra + " - Barbero: " + barbero.getNombre() + " - Total: $" + (int) calcularTotal();
    }
}