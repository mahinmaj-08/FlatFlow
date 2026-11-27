package flatflow.web;

import flatflow.model.HouseholdUser;
import flatflow.service.BalanceCalculator;
import flatflow.service.ExpenseService;
import flatflow.service.HouseholdService;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.List;

/** GET/POST /api/expenses and GET /api/balances (frontend: expenses.js). */
public class ExpenseController {
    record ExpenseRequest(String description, String date, Long totalAmountCents, Integer payerUserId,
                          List<Integer> shareUserIds) {}

    private final ExpenseService expenses;
    private final BalanceCalculator balances;
    private final HouseholdService households;

    public ExpenseController(ExpenseService expenses, BalanceCalculator balances, HouseholdService households) {
        this.expenses = expenses;
        this.balances = balances;
        this.households = households;
    }

    public void register(Javalin app) {
        app.get("/api/expenses", ctx -> ctx.json(expenses.listFor(me(ctx))));

        app.post("/api/expenses", ctx -> {
            ExpenseRequest r = Bodies.read(ctx, ExpenseRequest.class);
            ctx.status(201).json(expenses.recordExpense(me(ctx), r.description(), r.date(),
                    r.totalAmountCents(), r.payerUserId(), r.shareUserIds()));
        });

        app.get("/api/balances", ctx -> ctx.json(balances.balancesFor(me(ctx).getHouseholdId())));
    }

    private HouseholdUser me(Context ctx) {
        return households.householdUser(SessionChecker.account(ctx));
    }
}