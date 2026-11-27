package flatflow.web;

import flatflow.filter.AssigneeFilter;
import flatflow.filter.ChoreFilter;
import flatflow.filter.OverdueFilter;
import flatflow.filter.StatusFilter;
import flatflow.model.ChoreStatus;
import flatflow.model.HouseholdUser;
import flatflow.model.Organizer;
import flatflow.service.ApiException;
import flatflow.service.ChoreService;
import flatflow.service.HouseholdService;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * GET/POST /api/chores, PATCH and DELETE /api/chores/{id} (frontend: chores.js).
 * Turns ?assignee= and ?status= (PENDING, DONE or OVERDUE) into ChoreFilter objects.
 */
public class ChoreController {
    record ChoreRequest(String title, String description, Integer assigneeUserId, String dueDate, String status) {}
    record StatusRequest(String status) {}

    private final ChoreService chores;
    private final HouseholdService households;
    private final ZoneId zone;   // decides what "today" is, for overdue chores

    public ChoreController(ChoreService chores, HouseholdService households, ZoneId zone) {
        this.chores = chores;
        this.households = households;
        this.zone = zone;
    }

    public void register(Javalin app) {
        app.get("/api/chores", ctx -> {
            HouseholdUser me = me(ctx);
            ctx.json(chores.getChores(me.getHouseholdId(), filtersFrom(ctx)));
        });

        app.post("/api/chores", ctx -> {
            ChoreRequest r = Bodies.read(ctx, ChoreRequest.class);
            ChoreStatus status = (r.status() == null) ? null : parseStatus(r.status());
            ctx.status(201).json(chores.addChore(me(ctx), r.title(), r.description(),
                    r.assigneeUserId(), r.dueDate(), status));
        });

        app.patch("/api/chores/{id}", ctx -> {
            StatusRequest r = Bodies.read(ctx, StatusRequest.class);
            ctx.json(chores.setStatus(me(ctx), choreId(ctx), parseStatus(r.status())));
        });

        app.delete("/api/chores/{id}", ctx -> {
            HouseholdUser me = me(ctx);
            if (!(me instanceof Organizer)) {
                throw ApiException.forbidden("Only the household organizer can delete chores");
            }
            chores.deleteChore((Organizer) me, choreId(ctx));
            ctx.json(Map.of("ok", true));
        });
    }

    /** Builds the list of filters from the page's ?assignee= and ?status= options. */
    private List<ChoreFilter> filtersFrom(Context ctx) {
        List<ChoreFilter> filters = new ArrayList<>();

        String assignee = ctx.queryParam("assignee");
        if (assignee != null && !assignee.isBlank()) {
            filters.add(new AssigneeFilter(toNumber(assignee)));
        }

        String status = ctx.queryParam("status");
        if (status != null && !status.isBlank()) {
            if (status.equalsIgnoreCase("OVERDUE")) {
                filters.add(new OverdueFilter(LocalDate.now(zone)));
            } else {
                filters.add(new StatusFilter(parseStatus(status)));
            }
        }
        return filters;
    }

    private HouseholdUser me(Context ctx) {
        return households.householdUser(SessionChecker.account(ctx));
    }

    private static ChoreStatus parseStatus(String text) {
        try {
            return ChoreStatus.valueOf(text.trim().toUpperCase());
        } catch (Exception e) {
            throw ApiException.badRequest("Status must be PENDING or DONE");
        }
    }

    private static int choreId(Context ctx) {
        return toNumber(ctx.pathParam("id"));
    }

    private static int toNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw ApiException.badRequest("Expected a number but got \"" + text + "\"");
        }
    }
}