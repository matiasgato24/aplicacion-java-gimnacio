package com.mycompany.java.gimnacio.dao;

import com.mycompany.java.gimnacio.model.Membresia;
import java.sql.SQLException;
import java.util.List;

// Define las operaciones CRUD que debe ofrecer cualquier implementación DAO.
public interface MembresiaDAO {

    List<Membresia> listar() throws SQLException;

    void insertar(Membresia membresia) throws SQLException;

    void actualizar(Membresia membresia) throws SQLException;

    void eliminar(int idMembresia) throws SQLException;
}