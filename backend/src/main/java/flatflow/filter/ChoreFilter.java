package flatflow.filter;

import flatflow.model.Chore;

/**
 * One rule for the chore list (SOLID report, OCP). A new filter, such as "due this week",
 * is a new class: ChoreService never has to change.
 */
public interface ChoreFilter {
    boolean matches(Chore chore);
}