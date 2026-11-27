package flatflow.data;

import flatflow.model.Expense;

import java.util.List;

/** Saving and loading expenses, and the totals needed for balances. */
public interface ExpenseStore {
    /** Saves the expense AND its shares together, and returns it with its new id. */
    Expense save(Expense expense);

    /** All expenses of one household with their shares, newest first. */
    List<Expense> findByHousehold(int householdId);

    /** Total this user has paid for shared purchases, in cents. */
    long totalPaidBy(int userId);

    /** Total of this user's shares (what they owe), in cents. */
    long totalSharesOf(int userId);
}