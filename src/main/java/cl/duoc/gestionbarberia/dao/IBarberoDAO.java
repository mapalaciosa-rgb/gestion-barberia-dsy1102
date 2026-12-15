package cl.duoc.gestionbarberia.dao;

import cl.duoc.gestionbarberia.model.Barbero;
import java.sql.SQLException;
import java.util.List;

public interface IBarberoDAO {
    List<Barbero> listarTodos() throws SQLException;
    boolean insertar(Barbero barbero) throws SQLException;
    boolean actualizar(Barbero barbero) throws SQLException;
    boolean eliminar(int idBarbero) throws SQLException;
}