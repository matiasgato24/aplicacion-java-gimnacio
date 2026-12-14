package com.mycompany.java.gimnacio.dao;

import com.mycompany.java.gimnacio.model.Membresia;
import java.sql.SQLException;
import java.util.List;

// Capa intermedia: ofrece al controlador métodos sencillos y delega en el DAO.
public class MembresiaRepository {

    private final MembresiaDAO dao;

    public MembresiaRepository(MembresiaDAO dao) {
        this.dao = dao;
    }

    public List<Membresia> listar() throws SQLException {
        return dao.listar();
    }

    public void insertar(Membresia membresia) throws SQLException {
        dao.insertar(membresia);
    }

    public void actualizar(Membresia membresia) throws SQLException {
        dao.actualizar(membresia);
    }

    public void eliminar(int idMembresia) throws SQLException {
        dao.eliminar(idMembresia);
    }
}