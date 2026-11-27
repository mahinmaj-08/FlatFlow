package flatflow.data;

import flatflow.model.Chore;
import flatflow.model.ChoreStatus;

import java.util.List;
import java.util.Optional;

/** Saving and loading chores. ChoreService only knows this interface, not SQLite (SOLID report, DIP). */
public interface ChoreStore {
    /** Saves a new chore and returns it with its new id. */
    Chore save(Chore chore);

    Optional<Chore> findById(int choreId);

    /** All chores of one household, earliest due date first. */
    List<Chore> findByHousehold(int householdId);

    void updateStatus(int choreId, ChoreStatus status);

    void delete(int choreId);
}