package flatflow.service;

import flatflow.model.Share;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Splits an amount in whole cents equally (from spike/cent-split).
 * Everyone gets total / n (rounded down). The leftover cents go one each to the lowest user ids,
 * so the shares always add up exactly to the total. Example: 1000 between 3 -> 334, 333, 333.
 */
public class ExpenseSplitter {

    public List<Share> split(long totalCents, List<Integer> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            throw new IllegalArgumentException("At least one member is required");
        }
        List<Integer> sorted = new ArrayList<>(memberIds);
        Collections.sort(sorted);   // lowest id first

        long base = totalCents / sorted.size();
        long leftover = totalCents % sorted.size();

        List<Share> shares = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            long cents = base;
            if (i < leftover) {
                cents = cents + 1;   // one leftover cent each, starting with the lowest id
            }
            shares.add(new Share(sorted.get(i), cents));
        }
        return shares;
    }
}