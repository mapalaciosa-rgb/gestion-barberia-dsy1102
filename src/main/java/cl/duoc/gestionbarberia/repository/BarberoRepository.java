package cl.duoc.gestionbarberia.repository;

import cl.duoc.gestionbarberia.dao.BarberoDAO;
import cl.duoc.gestionbarberia.dao.IBarberoDAO;
import cl.duoc.gestionbarberia.model.Barbero;

import java.sql.SQLException;
import java.util.List;

public class BarberoRepository {

    private final IBarberoDAO barberoDAO;

    public BarberoRepository() {
        this.barberoDAO = new BarberoDAO();
    }

    public BarberoRepository(IBarberoDAO barberoDAO) {
        this.barberoDAO = barberoDAO;
    }

    public List<Barbero> obtenerTodos() throws SQLException {
        return barberoDAO.listarTodos();
    }

    public boolean registrar(Barbero barbero) throws SQLException {
        return barberoDAO.insertar(barbero);
    }

    public boolean modificar(Barbero barbero) throws SQLException {
        return barberoDAO.actualizar(barbero);
    }

    public boolean eliminar(int idBarbero) throws SQLException {
        return barberoDAO.eliminar(idBarbero);
    }
}