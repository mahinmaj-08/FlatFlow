package flatflow.model;

import java.time.LocalDate;

/**
 * A household task. Field names match what the frontend sends and reads (chores.js).
 * dueDate is a "YYYY-MM-DD" string, the same format as the date box on the page.
 */
public record Chore(Integer id, int householdId, String title, String description,
                    int assigneeUserId, String dueDate, ChoreStatus status) {

    /** Overdue = still PENDING and the due date is before today. */
    public boolean isOverdue(LocalDate today) {
        return status == ChoreStatus.PENDING && LocalDate.parse(dueDate).isBefore(today);
    }

    /** The same chore with a new status (records can't be changed, so we make a copy). */
    public Chore withStatus(ChoreStatus newStatus) {
        return new Chore(id, householdId, title, description, assigneeUserId, dueDate, newStatus);
    }

    /** The same chore with the id the database gave it. */
    public Chore withId(int newId) {
        return new Chore(newId, householdId, title, description, assigneeUserId, dueDate, status);
    }
}