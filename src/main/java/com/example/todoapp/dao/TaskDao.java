package com.example.todoapp.dao;

import com.example.todoapp.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskDao {

    private static final Logger log = LoggerFactory.getLogger(TaskDao.class);

    /*
     * Base SQLite en mémoire :
     * tout disparaît quand l'application s'arrête.
     */
    private static final String DB_URL =
            "jdbc:sqlite:file:tasks?mode=memory&cache=shared";

    /*
     * Connexion persistante obligatoire
     * sinon SQLite détruit la DB mémoire.
     */
    private final Connection keepAliveConnection;

    public TaskDao() {
        try {
            keepAliveConnection = DriverManager.getConnection(DB_URL);
            initTable();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void initTable() {

        String sql = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id          INTEGER PRIMARY KEY,
                    title       TEXT    NOT NULL,
                    description TEXT    NOT NULL,
                    done        INTEGER NOT NULL DEFAULT 0
                )
                """;

        try (Statement stmt = keepAliveConnection.createStatement()) {

            stmt.execute(sql);

            log.info("Table tasks initialisée.");

        } catch (SQLException e) {

            log.error("Erreur init table", e);

            throw new RuntimeException(e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
    private Task mapRow(ResultSet rs) throws SQLException {

        return new Task(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getInt("done") == 1
        );
    }

    private int findSmallestAvailableId(Connection conn)
            throws SQLException {

        String sql = "SELECT id FROM tasks ORDER BY id ASC";

        try (
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)
        ) {

            int expectedId = 1;

            while (rs.next()) {

                int currentId = rs.getInt("id");

                if (currentId != expectedId) {
                    return expectedId;
                }

                expectedId++;
            }

            return expectedId;
        }
    }
    public Task save(Task task) {

        String sql =
                "INSERT INTO tasks(id, title, description, done) VALUES (?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int id = findSmallestAvailableId(conn);

            ps.setInt(1, id);
            ps.setString(2, task.title());
            ps.setString(3, task.description());
            ps.setInt(4, task.done() ? 1 : 0);

            ps.executeUpdate();

            log.info("Tâche créée avec id={}", id);

            return new Task(
                    id,
                    task.title(),
                    task.description(),
                    task.done()
            );

        } catch (SQLException e) {

            log.error("Erreur save", e);

            throw new RuntimeException(e);
        }
    }

    public Optional<Task> findById(int id) {

        String sql = "SELECT * FROM tasks WHERE id = ?";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {

            log.error("Erreur findById", e);

            throw new RuntimeException(e);
        }
    }

    public List<Task> findAll() {

        String sql = "SELECT * FROM tasks ORDER BY id ASC";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            List<Task> tasks = new ArrayList<>();

            while (rs.next()) {
                tasks.add(mapRow(rs));
            }

            return tasks;

        } catch (SQLException e) {

            log.error("Erreur findAll", e);

            throw new RuntimeException(e);
        }
    }

    public void update(Task task) {

        String sql =
                "UPDATE tasks SET title=?, description=?, done=? WHERE id=?";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, task.title());
            ps.setString(2, task.description());
            ps.setInt(3, task.done() ? 1 : 0);
            ps.setInt(4, task.id());

            ps.executeUpdate();

            log.info("Task {} updated", task.id());

        } catch (SQLException e) {

            log.error("Erreur update", e);

            throw new RuntimeException(e);
        }
    }

    public boolean deleteById(int id) {

        String sql = "DELETE FROM tasks WHERE id=?";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            log.error("Erreur deleteById", e);

            throw new RuntimeException(e);
        }
    }

    public void deleteAll() {

        String sql = "DELETE FROM tasks";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);

            log.info("Toutes les tâches supprimées.");

        } catch (SQLException e) {

            log.error("Erreur deleteAll", e);

            throw new RuntimeException(e);
        }
    }

    public int count() {

        String sql = "SELECT COUNT(*) FROM tasks";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            return rs.next()
                    ? rs.getInt(1)
                    : 0;

        } catch (SQLException e) {

            log.error("Erreur count", e);

            throw new RuntimeException(e);
        }
    }
}