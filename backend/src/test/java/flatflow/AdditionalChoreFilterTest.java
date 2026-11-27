package flatflow;

import flatflow.filter.AssigneeFilter;
import flatflow.filter.OverdueFilter;
import flatflow.filter.StatusFilter;
import flatflow.model.Chore;
import flatflow.model.ChoreStatus;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AdditionalChoreFilterTest {

    private static final LocalDate TODAY =
            LocalDate.of(2026, 11, 15);

    private Chore chore(int assignee, String due,
                        ChoreStatus status) {
        return new Chore(1, 1, "Clean kitchen", "",
                assignee, due, status);
    }

    @Test
    void futureChoreIsNotOverdue() {
        assertFalse(new OverdueFilter(TODAY).matches(
                chore(1, "2026-11-16", ChoreStatus.PENDING)));
    }

    @Test
    void pendingFilterAcceptsPendingChore() {
        assertTrue(new StatusFilter(ChoreStatus.PENDING).matches(
                chore(1, "2026-11-20", ChoreStatus.PENDING)));
    }

    @Test
    void pendingFilterRejectsDoneChore() {
        assertFalse(new StatusFilter(ChoreStatus.PENDING).matches(
                chore(1, "2026-11-20", ChoreStatus.DONE)));
    }

    @Test
    void combinedFiltersMatchCorrectChore() {
        Chore task = chore(3, "2026-11-14", ChoreStatus.PENDING);

        assertTrue(new AssigneeFilter(3).matches(task)
                && new OverdueFilter(TODAY).matches(task)
                && new StatusFilter(ChoreStatus.PENDING).matches(task));
    }
}
