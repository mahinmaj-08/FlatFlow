package flatflow.filter;

import flatflow.model.Chore;
import flatflow.model.ChoreStatus;

/** Keeps chores with one status (PENDING or DONE). */
public class StatusFilter implements ChoreFilter {
    private final ChoreStatus status;

    public StatusFilter(ChoreStatus status) {
        this.status = status;
    }

    @Override
    public boolean matches(Chore chore) {
        return chore.status() == status;
    }
}