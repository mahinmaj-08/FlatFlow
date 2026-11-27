package flatflow.web;

import flatflow.filter.OverdueFilter;
import flatflow.filter.StatusFilter;
import flatflow.model.Balance;
import flatflow.model.Chore;
import flatflow.model.ChoreStatus;
import flatflow.model.HouseholdUser;
import flatflow.service.BalanceCalculator;
import flatflow.service.ChoreService;
import flatflow.service.HouseholdService;
import io.javalin.Javalin;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/** GET /api/dashboard: everything the dashboard shows, in one response (frontend: dashboard.js). */
public class DashboardController {
    record Dashboard(long yourBalanceCents, int pendingCount, int overdueCount,
                     List<Chore> chores, List<Balance> balances) {}

    private final ChoreService chores;
    private final BalanceCalculator balances;
    private final HouseholdService households;
    private final ZoneId zone;

    public DashboardController(ChoreService chores, BalanceCalculator balances,
                               HouseholdService households, ZoneId zone) {
        this.chores = chores;
        this.balances = balances;
        this.households = households;
        this.zone = zone;
    }

    public void register(Javalin app) {
        app.get("/api/dashboard", ctx -> {
            HouseholdUser me = households.householdUser(SessionChecker.account(ctx));

            List<Chore> pending = chores.getChores(me.getHouseholdId(),
                    List.of(new StatusFilter(ChoreStatus.PENDING)));
            OverdueFilter overdue = new OverdueFilter(LocalDate.now(zone));
            int overdueCount = 0;
            for (Chore chore : pending) {
                if (overdue.matches(chore)) {
                    overdueCount++;
                }
            }

            List<Balance> all = balances.balancesFor(me.getHouseholdId());
            long myBalance = 0;
            for (Balance balance : all) {
                if (balance.userId() == me.getId()) {
                    myBalance = balance.balanceCents();
                }
            }

            ctx.json(new Dashboard(myBalance, pending.size(), overdueCount, pending, all));
        });
    }
}