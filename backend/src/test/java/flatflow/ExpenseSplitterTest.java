package flatflow;

import flatflow.model.Share;
import flatflow.service.ExpenseSplitter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The cent-split rule: shares always add up to the total, leftover cents go to the lowest ids. */
class ExpenseSplitterTest {
    private final ExpenseSplitter splitter = new ExpenseSplitter();

    @Test
    void evenSplit() {
        List<Share> shares = splitter.split(5430, List.of(1, 2, 3));
        assertEquals(List.of(new Share(1, 1810), new Share(2, 1810), new Share(3, 1810)), shares);
    }

    @Test
    void leftoverCentGoesToLowestId() {
        List<Share> shares = splitter.split(1000, List.of(3, 1, 2));   // $10.00 between 3 people
        assertEquals(List.of(new Share(1, 334), new Share(2, 333), new Share(3, 333)), shares);
    }

    @Test
    void sharesAlwaysAddUpToTheTotal() {
        long total = 0;
        for (Share share : splitter.split(1001, List.of(4, 5, 6, 7))) {
            total += share.cents();
        }
        assertEquals(1001, total);
    }

    @Test
    void onePersonPaysEverything() {
        assertEquals(List.of(new Share(9, 999)), splitter.split(999, List.of(9)));
    }
}