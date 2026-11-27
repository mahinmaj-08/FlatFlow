package flatflow;

import flatflow.filter.AssigneeFilter;
import flatflow.filter.OverdueFilter;
import flatflow.model.*;
import flatflow.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Chores, expenses and balances working together, using in-memory stores (no database file needed). */
class ChoreAndExpenseTest {
    private InMemoryStores stores;
    private ChoreService chores;
    private ExpenseService expenses;
    private BalanceCalculator balances;
    private HouseholdUser alex;    // Organizer
    private HouseholdUser sam;     // Member
    private HouseholdUser priya;   // Member

    @BeforeEach
    void setUp() {
        stores = new InMemoryStores();
        HouseholdService households = new HouseholdService(stores.households, stores.accounts, 6);
        chores = new ChoreService(stores.chores, households);
        expenses = new ExpenseService(stores.expenses, new ExpenseSplitter(), households);
        balances = new BalanceCalculator(stores.expenses, stores.households);

        int alexId = stores.accounts.createUser("Alex", "alex_1", "hash");
        int samId = stores.accounts.createUser("Sam", "sam_1", "hash");
        int priyaId = stores.accounts.createUser("Priya", "priya_1", "hash");
        Household h = households.create(account(alexId), "Maple St House");
        households.join(account(samId), h.inviteCode());
        households.join(account(priyaId), h.inviteCode());
        alex = households.householdUser(account(alexId));
        sam = households.householdUser(account(samId));
        priya = households.householdUser(account(priyaId));
    }

    private UserAccount account(int id) {
        return stores.accounts.findById(id).orElseThrow();
    }

    @Test
    void choresAreFilteredByAssigneeAndOverdue() {
        chores.addChore(alex, "Take out recycling", "", priya.getId(), "2026-11-14", null);
        chores.addChore(alex, "Clean bathroom", "", priya.getId(), "2026-11-20", null);
        chores.addChore(alex, "Vacuum", "", sam.getId(), "2026-11-10", null);

        LocalDate today = LocalDate.of(2026, 11, 15);
        List<Chore> priyasOverdue = chores.getChores(alex.getHouseholdId(),
                List.of(new AssigneeFilter(priya.getId()), new OverdueFilter(today)));

        assertEquals(1, priyasOverdue.size());
        assertEquals("Take out recycling", priyasOverdue.get(0).title());
    }

    @Test
    void anyMemberCanMarkAChoreDone() {
        Chore c = chores.addChore(alex, "Dishes", "", sam.getId(), "2026-11-20", null);
        assertEquals(ChoreStatus.PENDING, c.status());
        assertEquals(ChoreStatus.DONE, chores.setStatus(sam, c.id(), ChoreStatus.DONE).status());
    }

    @Test
    void badChoreInputIsRejected() {
        assertEquals(400, assertThrows(ApiException.class,
                () -> chores.addChore(alex, "", "", sam.getId(), "2026-11-20", null)).status());
        assertEquals(400, assertThrows(ApiException.class,
                () -> chores.addChore(alex, "Dishes", "", 999, "2026-11-20", null)).status());   // not a member
        assertEquals(400, assertThrows(ApiException.class,
                () -> chores.addChore(alex, "Dishes", "", sam.getId(), "next week", null)).status());
    }

    @Test
    void organizerCanDeleteAChore() {
        Chore c = chores.addChore(alex, "Dishes", "", sam.getId(), "2026-11-20", null);
        chores.deleteChore((Organizer) alex, c.id());
        assertTrue(chores.getChores(alex.getHouseholdId(), List.of()).isEmpty());
    }

    @Test
    void balancesMatchTheIoSpecExample() {
        // D1 I/O spec, Table 3: pizza $10.00 paid by Alex, groceries $54.30 paid by Sam, both split 3 ways
        expenses.recordExpense(alex, "Pizza", "2026-11-14", 1000L, alex.getId(),
                List.of(alex.getId(), sam.getId(), priya.getId()));
        expenses.recordExpense(alex, "Groceries", "2026-11-14", 5430L, sam.getId(),
                List.of(alex.getId(), sam.getId(), priya.getId()));

        List<Balance> b = balances.balancesFor(alex.getHouseholdId());
        assertEquals(-1144, b.get(0).balanceCents());   // Alex
        assertEquals(3287, b.get(1).balanceCents());    // Sam
        assertEquals(-2143, b.get(2).balanceCents());   // Priya
        assertEquals(0, b.get(0).balanceCents() + b.get(1).balanceCents() + b.get(2).balanceCents());
    }

    @Test
    void expenseListShowsYourShare() {
        expenses.recordExpense(alex, "Pizza", "2026-11-14", 1000L, alex.getId(),
                List.of(alex.getId(), sam.getId(), priya.getId()));
        ExpenseService.ExpenseSummary line = expenses.listFor(sam).get(0);
        assertEquals(1000, line.totalAmountCents());
        assertEquals(333, line.yourShareCents());
    }

    @Test
    void badExpenseInputIsRejected() {
        assertEquals(400, assertThrows(ApiException.class, () -> expenses.recordExpense(alex, "Pizza",
                "2026-11-14", 0L, alex.getId(), List.of(alex.getId()))).status());          // amount 0
        assertEquals(400, assertThrows(ApiException.class, () -> expenses.recordExpense(alex, "Pizza",
                "2026-11-14", 1000L, alex.getId(), List.of())).status());                    // nobody to split with
        assertEquals(400, assertThrows(ApiException.class, () -> expenses.recordExpense(alex, "Pizza",
                "2026-11-14", 1000L, alex.getId(), List.of(alex.getId(), alex.getId()))).status());   // picked twice
    }
}