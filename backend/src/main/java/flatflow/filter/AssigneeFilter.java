package flatflow.filter;

import flatflow.model.Chore;

/** Keeps only the chores of one person. */
public class AssigneeFilter implements ChoreFilter {
    private final int assigneeUserId;

    public AssigneeFilter(int assigneeUserId) {
        this.assigneeUserId = assigneeUserId;
    }

    @Override
    public boolean matches(Chore chore) {
        return chore.assigneeUserId() == assigneeUserId;
    }
}