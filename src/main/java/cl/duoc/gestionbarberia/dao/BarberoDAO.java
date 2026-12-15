package cl.duoc.gestionbarberia.dao;

import cl.duoc.gestionbarberia.db.ConexionDB;
import cl.duoc.gestionbarberia.model.Barbero;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BarberoDAO implements IBarberoDAO {

    public List<Barbero> listarTodos() throws SQLException {
        List<Barbero> lista = new ArrayList<>();
        String sql = "SELECT id_barbero, nombre, especialidad, telefono FROM barbero ORDER BY id_barbero ASC";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Barbero b = new Barbero(
                        rs.getInt("id_barbero"),
                        rs.getString("nombre"),
                        rs.getString("especialidad"),
                        rs.getString("telefono")
                );
                lista.add(b);
            }
        }
        return lista;
    }

    public boolean insertar(Barbero barbero) throws SQLException {
        String sql = "INSERT INTO barbero (nombre, especialidad, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, barbero.getNombre());
            ps.setString(2, barbero.getEspecialidad());
            ps.setString(3, barbero.getTelefono());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        barbero.setIdBarbero(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean actualizar(Barbero barbero) throws SQLException {
        String sql = "UPDATE barbero SET nombre = ?, especialidad = ?, telefono = ? WHERE id_barbero = ?";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, barbero.getNombre());
            ps.setString(2, barbero.getEspecialidad());
            ps.setString(3, barbero.getTelefono());
            ps.setInt(4, barbero.getIdBarbero());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idBarbero) throws SQLException {
        String sql = "DELETE FROM barbero WHERE id_barbero = ?";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBarbero);
            return ps.executeUpdate() > 0;
        }
    }
}