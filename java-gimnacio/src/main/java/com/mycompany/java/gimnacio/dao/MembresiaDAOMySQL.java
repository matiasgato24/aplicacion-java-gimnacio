package com.mycompany.java.gimnacio.dao;

import com.mycompany.java.gimnacio.database.DatabaseConnection;
import com.mycompany.java.gimnacio.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Implementación SQL del DAO: ejecuta las operaciones sobre las tablas de MariaDB/MySQL.
public class MembresiaDAOMySQL implements MembresiaDAO {

    @Override
    public List<Membresia> listar() throws SQLException {

        List<Membresia> lista = new ArrayList<>();

        String sql = """
            SELECT m.*, s.codigo_socio, s.nombre,
                   s.telefono, s.correo
            FROM membresia m
            INNER JOIN socio s ON m.id_socio = s.id_socio
            ORDER BY m.id_membresia DESC
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Socio socio = new Socio(
                        rs.getInt("id_socio"),
                        rs.getString("codigo_socio"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                String tipo = rs.getString("tipo");

                Membresia membresia;

                if ("DIARIA".equals(tipo)) {

                    membresia = new MembresiaDiaria(
                            rs.getInt("id_membresia"),
                            rs.getString("codigo"),
                            rs.getDate("fecha_inicio").toLocalDate(),
                            rs.getDate("fecha_termino").toLocalDate(),
                            rs.getString("estado"),
                            socio,
                            rs.getString("franja_horaria"),
                            rs.getInt("dias_semana")
                    );

                } else {

                    membresia = new MembresiaMensual(
                            rs.getInt("id_membresia"),
                            rs.getString("codigo"),
                            rs.getDate("fecha_inicio").toLocalDate(),
                            rs.getDate("fecha_termino").toLocalDate(),
                            rs.getString("estado"),
                            socio,
                            rs.getInt("sesiones_entrenador"),
                            rs.getBoolean("clases_grupales")
                    );
                }

                lista.add(membresia);
            }
        }

        return lista;
    }

    @Override
    public void insertar(Membresia m) throws SQLException {

        String sqlSocio = """
            INSERT INTO socio
            (codigo_socio, nombre, telefono, correo)
            VALUES (?, ?, ?, ?)
        """;

        String sqlMembresia = """
            INSERT INTO membresia
            (codigo, fecha_inicio, fecha_termino, estado,
             tipo, franja_horaria, dias_semana,
             sesiones_entrenador, clases_grupales, id_socio)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int idSocio;

                String buscarSocio = """
                    SELECT id_socio FROM socio
                    WHERE codigo_socio = ?
                """;

                try (PreparedStatement ps = con.prepareStatement(buscarSocio)) {

                    ps.setString(1, m.getSocio().getCodigoSocio());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            idSocio = rs.getInt("id_socio");
                        } else {

                            try (PreparedStatement insertarSocio =
                                    con.prepareStatement(
                                            sqlSocio,
                                            Statement.RETURN_GENERATED_KEYS)) {

                                insertarSocio.setString(
                                        1, m.getSocio().getCodigoSocio());
                                insertarSocio.setString(
                                        2, m.getSocio().getNombre());
                                insertarSocio.setString(
                                        3, m.getSocio().getTelefono());
                                insertarSocio.setString(
                                        4, m.getSocio().getCorreo());

                                insertarSocio.executeUpdate();

                                try (ResultSet claves =
                                        insertarSocio.getGeneratedKeys()) {

                                    claves.next();
                                    idSocio = claves.getInt(1);
                                }
                            }
                        }
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sqlMembresia)) {

                    ps.setString(1, m.getCodigo());
                    ps.setDate(2, Date.valueOf(m.getFechaInicio()));
                    ps.setDate(3, Date.valueOf(m.getFechaTermino()));
                    ps.setString(4, m.getEstado());

                    if (m instanceof MembresiaDiaria diaria) {

                        ps.setString(5, "DIARIA");
                        ps.setString(6, diaria.getFranjaHoraria());
                        ps.setInt(7, diaria.getDiasSemana());
                        ps.setNull(8, Types.INTEGER);
                        ps.setNull(9, Types.TINYINT);

                    } else if (m instanceof MembresiaMensual premium) {

                        ps.setString(5, "MENSUAL");
                        ps.setNull(6, Types.VARCHAR);
                        ps.setNull(7, Types.INTEGER);
                        ps.setInt(8, premium.getSesionesEntrenador());
                        ps.setBoolean(9, premium.isClasesGrupales());

                    } else {
                        throw new SQLException("Tipo de membresía desconocido.");
                    }

                    ps.setInt(10, idSocio);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public void actualizar(Membresia m) throws SQLException {

        String sqlSocio = """
            UPDATE socio
            SET nombre = ?, telefono = ?, correo = ?
            WHERE id_socio = ?
        """;

        String sql = """
            UPDATE membresia
            SET fecha_inicio = ?, fecha_termino = ?,
                estado = ?, franja_horaria = ?, dias_semana = ?,
                sesiones_entrenador = ?, clases_grupales = ?
            WHERE id_membresia = ?
        """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(sqlSocio)) {
                    ps.setString(1, m.getSocio().getNombre());
                    ps.setString(2, m.getSocio().getTelefono());
                    ps.setString(3, m.getSocio().getCorreo());
                    ps.setInt(4, m.getSocio().getIdSocio());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setDate(1, Date.valueOf(m.getFechaInicio()));
                    ps.setDate(2, Date.valueOf(m.getFechaTermino()));
                    ps.setString(3, m.getEstado());

                    if (m instanceof MembresiaDiaria diaria) {
                        ps.setString(4, diaria.getFranjaHoraria());
                        ps.setInt(5, diaria.getDiasSemana());
                        ps.setNull(6, Types.INTEGER);
                        ps.setNull(7, Types.TINYINT);
                    } else if (m instanceof MembresiaMensual premium) {
                        ps.setNull(4, Types.VARCHAR);
                        ps.setNull(5, Types.INTEGER);
                        ps.setInt(6, premium.getSesionesEntrenador());
                        ps.setBoolean(7, premium.isClasesGrupales());
                    }

                    ps.setInt(8, m.getIdMembresia());
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public void eliminar(int idMembresia) throws SQLException {

        String sql = "DELETE FROM membresia WHERE id_membresia = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idMembresia);
            ps.executeUpdate();
        }
    }
}