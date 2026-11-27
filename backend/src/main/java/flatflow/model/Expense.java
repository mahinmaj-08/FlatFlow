package flatflow.model;

import java.util.List;

/**
 * A shared purchase. It owns its shares (composition on the poster):
 * the shares are saved together with the expense.
 */
public record Expense(Integer id, int householdId, String description, String date,
                      long totalAmountCents, int payerUserId, List<Share> shares) {

    /** How much this user owes for this expense (0 if they are not part of the split). */
    public long shareOf(int userId) {
        for (Share share : shares) {
            if (share.userId() == userId) {
                return share.cents();
            }
        }
        return 0;
    }

    /** The same expense with the id the database gave it. */
    public Expense withId(int newId) {
        return new Expense(newId, householdId, description, date, totalAmountCents, payerUserId, shares);
    }
}