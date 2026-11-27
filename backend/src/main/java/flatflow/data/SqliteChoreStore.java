package flatflow.data;

import flatflow.model.Chore;
import flatflow.model.ChoreStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** ChoreStore backed by the chore table in SQLite. Every query uses ? placeholders. */
public class SqliteChoreStore implements ChoreStore {
    private final Database db;

    public SqliteChoreStore(Database db) {
        this.db = db;
    }

    @Override
    public Chore save(Chore chore) {
        String sql = "INSERT INTO chore(household_id, title, description, assignee_user_id, due_date, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = db.connect();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, chore.householdId());
            ps.setString(2, chore.title());
            ps.setString(3, chore.description());
            ps.setInt(4, chore.assigneeUserId());
            ps.setString(5, chore.dueDate());
            ps.setString(6, chore.status().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return chore.withId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    @Override
    public Optional<Chore> findById(int choreId) {
        List<Chore> found = query("SELECT * FROM chore WHERE id = ?", choreId);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(found.get(0));
    }

    @Override
    public List<Chore> findByHousehold(int householdId) {
        return query("SELECT * FROM chore WHERE household_id = ? ORDER BY due_date, id", householdId);
    }

    @Override
    public void updateStatus(int choreId, ChoreStatus status) {
        try (Connection con = db.connect();
             PreparedStatement ps = con.prepareStatement("UPDATE chore SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, choreId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    @Override
    public void delete(int choreId) {
        try (Connection con = db.connect();
             PreparedStatement ps = con.prepareStatement("DELETE FROM chore WHERE id = ?")) {
            ps.setInt(1, choreId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    /** Runs a SELECT with one number parameter and turns each row into a Chore. */
    private List<Chore> query(String sql, int param) {
        List<Chore> chores = new ArrayList<>();
        try (Connection con = db.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    chores.add(new Chore(
                            rs.getInt("id"),
                            rs.getInt("household_id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getInt("assignee_user_id"),
                            rs.getString("due_date"),
                            ChoreStatus.valueOf(rs.getString("status"))));
                }
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
        return chores;
    }
}