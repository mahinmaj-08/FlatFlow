package flatflow;

import flatflow.filter.AssigneeFilter;
import flatflow.filter.OverdueFilter;
import flatflow.filter.StatusFilter;
import flatflow.model.Chore;
import flatflow.model.ChoreStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Two checks per filter: one chore that should match, one that should not. */
class ChoreFilterTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 15);

    private static Chore chore(int assignee, String due, ChoreStatus status) {
        return new Chore(1, 1, "Take out recycling", "", assignee, due, status);
    }

    @Test
    void assigneeFilterKeepsThatPersonsChores() {
        assertTrue(new AssigneeFilter(3).matches(chore(3, "2026-11-20", ChoreStatus.PENDING)));
    }

    @Test
    void assigneeFilterSkipsOtherPeoplesChores() {
        assertFalse(new AssigneeFilter(3).matches(chore(2, "2026-11-20", ChoreStatus.PENDING)));
    }

    @Test
    void pendingChoreFromYesterdayIsOverdue() {
        assertTrue(new OverdueFilter(TODAY).matches(chore(1, "2026-11-14", ChoreStatus.PENDING)));
    }

    @Test
    void doneOrDueTodayIsNotOverdue() {
        assertFalse(new OverdueFilter(TODAY).matches(chore(1, "2026-11-14", ChoreStatus.DONE)));
        assertFalse(new OverdueFilter(TODAY).matches(chore(1, "2026-11-15", ChoreStatus.PENDING)));
    }

    @Test
    void statusFilterKeepsMatchingStatus() {
        assertTrue(new StatusFilter(ChoreStatus.DONE).matches(chore(1, "2026-11-20", ChoreStatus.DONE)));
    }

    @Test
    void statusFilterSkipsOtherStatus() {
        assertFalse(new StatusFilter(ChoreStatus.DONE).matches(chore(1, "2026-11-20", ChoreStatus.PENDING)));
    }
}