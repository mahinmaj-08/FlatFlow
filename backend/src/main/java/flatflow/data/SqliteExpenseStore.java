package flatflow.data;

import flatflow.model.Expense;
import flatflow.model.Share;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** ExpenseStore backed by the expense and expense_share tables in SQLite. */
public class SqliteExpenseStore implements ExpenseStore {
    private final Database db;

    public SqliteExpenseStore(Database db) {
        this.db = db;
    }

    /**
     * Saves the expense and all its shares in ONE transaction:
     * either everything is saved, or nothing is (no half-saved expenses).
     */
    @Override
    public Expense save(Expense expense) {
        String expenseSql = "INSERT INTO expense(household_id, description, date, amount_cents, payer_user_id) "
                          + "VALUES (?, ?, ?, ?, ?)";
        String shareSql = "INSERT INTO expense_share(expense_id, user_id, amount_cents) VALUES (?, ?, ?)";
        try (Connection con = db.connect()) {
            con.setAutoCommit(false);   // start the transaction
            try {
                int expenseId;
                try (PreparedStatement ps = con.prepareStatement(expenseSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, expense.householdId());
                    ps.setString(2, expense.description());
                    ps.setString(3, expense.date());
                    ps.setLong(4, expense.totalAmountCents());
                    ps.setInt(5, expense.payerUserId());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        expenseId = keys.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(shareSql)) {
                    for (Share share : expense.shares()) {
                        ps.setInt(1, expenseId);
                        ps.setInt(2, share.userId());
                        ps.setLong(3, share.cents());
                        ps.executeUpdate();
                    }
                }
                con.commit();           // everything worked: save it
                return expense.withId(expenseId);
            } catch (SQLException e) {
                con.rollback();         // something failed: undo all of it
                throw e;
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    @Override
    public List<Expense> findByHousehold(int householdId) {
        String sql = "SELECT * FROM expense WHERE household_id = ? ORDER BY date DESC, id DESC";
        List<Expense> expenses = new ArrayList<>();
        try (Connection con = db.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, householdId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    expenses.add(new Expense(
                            id,
                            rs.getInt("household_id"),
                            rs.getString("description"),
                            rs.getString("date"),
                            rs.getLong("amount_cents"),
                            rs.getInt("payer_user_id"),
                            sharesOf(con, id)));
                }
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
        return expenses;
    }

    @Override
    public long totalPaidBy(int userId) {
        return sum("SELECT COALESCE(SUM(amount_cents), 0) FROM expense WHERE payer_user_id = ?", userId);
    }

    @Override
    public long totalSharesOf(int userId) {
        return sum("SELECT COALESCE(SUM(amount_cents), 0) FROM expense_share WHERE user_id = ?", userId);
    }

    /** Loads the shares of one expense, using the connection that is already open. */
    private List<Share> sharesOf(Connection con, int expenseId) throws SQLException {
        List<Share> shares = new ArrayList<>();
        String sql = "SELECT user_id, amount_cents FROM expense_share WHERE expense_id = ? ORDER BY user_id";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, expenseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    shares.add(new Share(rs.getInt("user_id"), rs.getLong("amount_cents")));
                }
            }
        }
        return shares;
    }

    /** Runs a "SELECT SUM(...)" query for one user and returns the number. */
    private long sum(String sql, int userId) {
        try (Connection con = db.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }
}