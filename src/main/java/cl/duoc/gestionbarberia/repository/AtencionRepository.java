package cl.duoc.gestionbarberia.repository;

import cl.duoc.gestionbarberia.dao.AtencionDAO;
import cl.duoc.gestionbarberia.dao.IAtencionDAO;
import cl.duoc.gestionbarberia.model.AtencionBarberia;

import java.sql.SQLException;
import java.util.List;

public class AtencionRepository {

    private final IAtencionDAO atencionDAO;

    public AtencionRepository() {
        this.atencionDAO = new AtencionDAO();
    }

    public AtencionRepository(IAtencionDAO atencionDAO) {
        this.atencionDAO = atencionDAO;
    }

    public List<AtencionBarberia> obtenerTodas() throws SQLException {
        return atencionDAO.listarTodas();
    }

    public boolean registrar(AtencionBarberia atencion) throws SQLException {
        return atencionDAO.insertar(atencion);
    }

    public boolean modificar(AtencionBarberia atencion) throws SQLException {
        return atencionDAO.actualizar(atencion);
    }

    public boolean eliminar(int idAtencion) throws SQLException {
        return atencionDAO.eliminar(idAtencion);
    }
}