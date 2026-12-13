package cl.duoc.gestionbarberia.model;

import java.time.LocalDate;

public class ServicioCompleto extends AtencionBarberia {
    private boolean incluyeMascarilla;
    private static final double CARGO_MASCARILLA = 3500.0;
    private static final double DESCUENTO_COMBO = 0.10; // 10% de descuento sobre el precio base del combo

    public ServicioCompleto() {
    }

    public ServicioCompleto(int idAtencion, String nombreCliente, LocalDate fecha, String hora, double precioBase, Barbero barbero, boolean incluyeMascarilla) {
        super(idAtencion, nombreCliente, fecha, hora, precioBase, barbero);
        this.incluyeMascarilla = incluyeMascarilla;
    }

    public ServicioCompleto(String nombreCliente, LocalDate fecha, String hora, double precioBase, Barbero barbero, boolean incluyeMascarilla) {
        super(nombreCliente, fecha, hora, precioBase, barbero);
        this.incluyeMascarilla = incluyeMascarilla;
    }

    public boolean isIncluyeMascarilla() {
        return incluyeMascarilla;
    }

    public void setIncluyeMascarilla(boolean incluyeMascarilla) {
        this.incluyeMascarilla = incluyeMascarilla;
    }

    @Override
    public String getTipoServicio() {
        return "Servicio Completo";
    }

    @Override
    public double calcularTotal() {
        double subtotal = precioBase * (1 - DESCUENTO_COMBO);
        return incluyeMascarilla ? subtotal + CARGO_MASCARILLA : subtotal;
    }

    @Override
    public String obtenerDetalleBoleta() {
        String extra = incluyeMascarilla ? " + Mascarilla facial ($" + (int) CARGO_MASCARILLA + ")" : " (10% dcto combo aplicado)";
        return getTipoServicio() + extra + " - Barbero: " + barbero.getNombre() + " - Total: $" + (int) calcularTotal();
    }
}