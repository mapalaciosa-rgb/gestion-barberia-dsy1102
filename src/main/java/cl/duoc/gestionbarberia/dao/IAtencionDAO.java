package cl.duoc.gestionbarberia.dao;

import cl.duoc.gestionbarberia.model.AtencionBarberia;
import java.sql.SQLException;
import java.util.List;

public interface IAtencionDAO {
    List<AtencionBarberia> listarTodas() throws SQLException;
    boolean insertar(AtencionBarberia atencion) throws SQLException;
    boolean actualizar(AtencionBarberia atencion) throws SQLException;
    boolean eliminar(int idAtencion) throws SQLException;
}