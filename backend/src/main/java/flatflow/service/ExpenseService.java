package flatflow.service;

import flatflow.data.ExpenseStore;
import flatflow.model.Expense;
import flatflow.model.HouseholdUser;
import flatflow.model.Share;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Records an expense: checks the input, asks the splitter for shares, then saves everything. */
public class ExpenseService {
    private static final long MAX_CENTS = 10_000_000;   // $100,000: stops typos like 5430000

    private final ExpenseStore expenses;
    private final ExpenseSplitter splitter;
    private final HouseholdService households;

    public ExpenseService(ExpenseStore expenses, ExpenseSplitter splitter, HouseholdService households) {
        this.expenses = expenses;
        this.splitter = splitter;
        this.households = households;
    }

    public Expense recordExpense(HouseholdUser by, String description, String date, Long totalAmountCents,
                                 Integer payerUserId, List<Integer> shareUserIds) {
        String cleanDescription = Check.text(description, "Description", 1, 80);
        String day = Check.date(date, "Date");
        if (totalAmountCents == null || totalAmountCents <= 0) {
            throw ApiException.badRequest("Enter an amount above zero");
        }
        if (totalAmountCents > MAX_CENTS) {
            throw ApiException.badRequest("Amount is too large");
        }
        households.requireMember(by, payerUserId, "The payer");
        if (shareUserIds == null || shareUserIds.isEmpty()) {
            throw ApiException.badRequest("Pick at least one member to split with");
        }
        if (new HashSet<>(shareUserIds).size() != shareUserIds.size()) {
            throw ApiException.badRequest("A member was picked twice");
        }
        for (Integer userId : shareUserIds) {
            households.requireMember(by, userId, "Everyone in the split");
        }

        List<Share> shares = splitter.split(totalAmountCents, shareUserIds);
        Expense expense = new Expense(null, by.getHouseholdId(), cleanDescription, day,
                totalAmountCents, payerUserId, shares);
        return expenses.save(expense);
    }

    /** One line of the expenses page, including "your share". */
    public record ExpenseSummary(int id, String description, String date, long totalAmountCents,
                                 int payerUserId, long yourShareCents) {}

    public List<ExpenseSummary> listFor(HouseholdUser me) {
        List<ExpenseSummary> list = new ArrayList<>();
        for (Expense e : expenses.findByHousehold(me.getHouseholdId())) {
            list.add(new ExpenseSummary(e.id(), e.description(), e.date(), e.totalAmountCents(),
                    e.payerUserId(), e.shareOf(me.getId())));
        }
        return list;
    }
}