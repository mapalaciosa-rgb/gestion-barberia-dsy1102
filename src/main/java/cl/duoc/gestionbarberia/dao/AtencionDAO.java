package cl.duoc.gestionbarberia.dao;

import cl.duoc.gestionbarberia.db.ConexionDB;
import cl.duoc.gestionbarberia.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AtencionDAO implements IAtencionDAO {

    public List<AtencionBarberia> listarTodas() throws SQLException {
        List<AtencionBarberia> lista = new ArrayList<>();
        String sql = "SELECT a.id_atencion, a.nombre_cliente, a.tipo_servicio, a.fecha, a.hora, " +
                "a.precio_base, a.extra, b.id_barbero, b.nombre, b.especialidad, b.telefono " +
                "FROM atencion a " +
                "INNER JOIN barbero b ON a.id_barbero = b.id_barbero " +
                "ORDER BY a.id_atencion ASC";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Barbero barbero = new Barbero(
                        rs.getInt("id_barbero"),
                        rs.getString("nombre"),
                        rs.getString("especialidad"),
                        rs.getString("telefono")
                );

                int idAtencion = rs.getInt("id_atencion");
                String cliente = rs.getString("nombre_cliente");
                String tipo = rs.getString("tipo_servicio");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                String hora = rs.getString("hora");
                double precioBase = rs.getDouble("precio_base");
                boolean extra = rs.getBoolean("extra");

                AtencionBarberia atencion = crearInstanciaPolimorfica(
                        idAtencion, cliente, tipo, fecha, hora, precioBase, barbero, extra
                );
                if (atencion != null) {
                    lista.add(atencion);
                }
            }
        }
        return lista;
    }

    public boolean insertar(AtencionBarberia atencion) throws SQLException {
        String sql = "INSERT INTO atencion (nombre_cliente, tipo_servicio, fecha, hora, precio_base, extra, id_barbero) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, atencion.getNombreCliente());
            ps.setString(2, atencion.getTipoServicio());
            ps.setDate(3, Date.valueOf(atencion.getFecha()));
            ps.setString(4, atencion.getHora());
            ps.setDouble(5, atencion.getPrecioBase());
            ps.setBoolean(6, obtenerExtra(atencion));
            ps.setInt(7, atencion.getBarbero().getIdBarbero());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        atencion.setIdAtencion(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean actualizar(AtencionBarberia atencion) throws SQLException {
        String sql = "UPDATE atencion SET nombre_cliente = ?, tipo_servicio = ?, fecha = ?, " +
                "hora = ?, precio_base = ?, extra = ?, id_barbero = ? WHERE id_atencion = ?";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, atencion.getNombreCliente());
            ps.setString(2, atencion.getTipoServicio());
            ps.setDate(3, Date.valueOf(atencion.getFecha()));
            ps.setString(4, atencion.getHora());
            ps.setDouble(5, atencion.getPrecioBase());
            ps.setBoolean(6, obtenerExtra(atencion));
            ps.setInt(7, atencion.getBarbero().getIdBarbero());
            ps.setInt(8, atencion.getIdAtencion());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idAtencion) throws SQLException {
        String sql = "DELETE FROM atencion WHERE id_atencion = ?";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idAtencion);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean obtenerExtra(AtencionBarberia atencion) {
        if (atencion instanceof CorteCabello) {
            return ((CorteCabello) atencion).isIncluyeLavado();
        } else if (atencion instanceof Barba) {
            return ((Barba) atencion).isToallaCaliente();
        } else if (atencion instanceof ServicioCompleto) {
            return ((ServicioCompleto) atencion).isIncluyeMascarilla();
        }
        return false;
    }

    private AtencionBarberia crearInstanciaPolimorfica(int id, String cliente, String tipo,
                                                       LocalDate fecha, String hora,
                                                       double precioBase, Barbero barbero, boolean extra) {
        switch (tipo) {
            case "Corte de Cabello":
                return new CorteCabello(id, cliente, fecha, hora, precioBase, barbero, extra);
            case "Barba":
                return new Barba(id, cliente, fecha, hora, precioBase, barbero, extra);
            case "Servicio Completo":
                return new ServicioCompleto(id, cliente, fecha, hora, precioBase, barbero, extra);
            default:
                return null;
        }
    }
}