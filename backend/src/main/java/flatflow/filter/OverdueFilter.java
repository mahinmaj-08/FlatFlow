package flatflow.filter;

import flatflow.model.Chore;

import java.time.LocalDate;

/** Keeps chores that are still PENDING after their due date. "today" is passed in so tests can pick any day. */
public class OverdueFilter implements ChoreFilter {
    private final LocalDate today;

    public OverdueFilter(LocalDate today) {
        this.today = today;
    }

    @Override
    public boolean matches(Chore chore) {
        return chore.isOverdue(today);
    }
}