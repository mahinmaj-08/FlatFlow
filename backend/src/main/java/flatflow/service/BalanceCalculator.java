package flatflow.service;

import flatflow.data.ExpenseStore;
import flatflow.data.HouseholdStore;
import flatflow.model.Balance;
import flatflow.model.UserAccount;

import java.util.ArrayList;
import java.util.List;

/**
 * balance = total paid - total of your shares (D1 I/O spec, "Balances").
 * Worked out every time, never stored, so it can't go out of date. All balances add up to 0.
 */
public class BalanceCalculator {
    private final ExpenseStore expenses;
    private final HouseholdStore households;

    public BalanceCalculator(ExpenseStore expenses, HouseholdStore households) {
        this.expenses = expenses;
        this.households = households;
    }

    public List<Balance> balancesFor(int householdId) {
        List<Balance> balances = new ArrayList<>();
        for (UserAccount member : households.members(householdId)) {
            long paid = expenses.totalPaidBy(member.id());
            long owed = expenses.totalSharesOf(member.id());
            balances.add(new Balance(member.id(), member.displayName(), paid - owed));
        }
        return balances;
    }
}