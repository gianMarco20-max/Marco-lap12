package com.ucv.lab12.repository;

import com.ucv.lab12.config.DatabaseConfig;
import com.ucv.lab12.model.Videojuego;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VideojuegoRepository implements IVideojuegoRepository {

    private final DatabaseConfig dbConfig;

    public VideojuegoRepository(DatabaseConfig dbConfig) {
        this.dbConfig = dbConfig;
    }

    @Override
    public List<Videojuego> findAll() {
        return findByFilters("", "");
    }

    @Override
    public List<Videojuego> findByFilters(String nombre, String consola) {
        String sql = """
                SELECT v.IdVideojuego, v.Consola, v.Nombre, v.Genero, v.Clasificacion,
                       v.Descripcion, v.IdDistribuidor, d.RazonSocial AS Distribuidor
                FROM Videojuego v
                INNER JOIN Distribuidor d ON d.IdDistribuidor = v.IdDistribuidor
                WHERE v.Nombre LIKE ?
                  AND v.Consola LIKE ?
                ORDER BY v.Nombre
                """;
        List<Videojuego> list = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + (nombre == null ? "" : nombre.trim()) + "%");
            ps.setString(2, "%" + (consola == null ? "" : consola.trim()) + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar videojuegos", e);
        }
        return list;
    }

    @Override
    public void save(Videojuego v) {
        String sql = """
                INSERT INTO Videojuego
                    (Consola, Nombre, Genero, Clasificacion, Descripcion, IdDistribuidor)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getConsola());
            ps.setString(2, v.getNombre());
            ps.setString(3, v.getGenero());
            ps.setString(4, nvl(v.getClasificacion()));
            ps.setString(5, nvl(v.getDescripcion()));
            ps.setInt(6, v.getIdDistribuidor());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar videojuego", e);
        }
    }

    @Override
    public void update(Videojuego v) {
        String sql = """
                UPDATE Videojuego
                SET Consola = ?,
                    Nombre = ?,
                    Genero = ?,
                    Clasificacion = ?,
                    Descripcion = ?,
                    IdDistribuidor = ?
                WHERE IdVideojuego = ?
                """;
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getConsola());
            ps.setString(2, v.getNombre());
            ps.setString(3, v.getGenero());
            ps.setString(4, nvl(v.getClasificacion()));
            ps.setString(5, nvl(v.getDescripcion()));
            ps.setInt(6, v.getIdDistribuidor());
            ps.setInt(7, v.getIdVideojuego());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar videojuego", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM Videojuego WHERE IdVideojuego = ?";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar videojuego", e);
        }
    }

    @Override
    public void deleteAll(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return;
        StringBuilder sb = new StringBuilder("DELETE FROM Videojuego WHERE IdVideojuego IN (");
        for (int i = 0; i < ids.size(); i++) {
            sb.append(i == 0 ? "?" : ",?");
        }
        sb.append(")");

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < ids.size(); i++) {
                ps.setInt(i + 1, ids.get(i));
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar videojuegos en bloque", e);
        }
    }

    private Videojuego mapRow(ResultSet rs) throws SQLException {
        return new Videojuego(
            rs.getInt("IdVideojuego"),
            rs.getString("Consola"),
            rs.getString("Nombre"),
            rs.getString("Genero"),
            rs.getString("Clasificacion"),
            rs.getString("Descripcion"),
            rs.getInt("IdDistribuidor"),
            rs.getString("Distribuidor")
        );
    }

    private String nvl(String value) {
        return value == null ? "" : value.trim();
    }
}
