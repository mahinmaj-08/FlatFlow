package flatflow.service;

import flatflow.data.ChoreStore;
import flatflow.filter.ChoreFilter;
import flatflow.model.Chore;
import flatflow.model.ChoreStatus;
import flatflow.model.HouseholdUser;
import flatflow.model.Organizer;

import java.util.ArrayList;
import java.util.List;

/** Chore rules: list with filters, add, mark done or pending, delete (Organizer only). */
public class ChoreService {
    private final ChoreStore chores;
    private final HouseholdService households;

    public ChoreService(ChoreStore chores, HouseholdService households) {
        this.chores = chores;
        this.households = households;
    }

    /** The household's chores that match EVERY filter, earliest due date first. */
    public List<Chore> getChores(int householdId, List<ChoreFilter> filters) {
        List<Chore> result = new ArrayList<>();
        for (Chore chore : chores.findByHousehold(householdId)) {
            if (matchesAll(chore, filters)) {
                result.add(chore);
            }
        }
        return result;
    }

    public Chore addChore(HouseholdUser by, String title, String description, Integer assigneeUserId,
                          String dueDate, ChoreStatus status) {
        String cleanTitle = Check.text(title, "Title", 1, 80);
        String cleanDescription = Check.optionalText(description, "Description", 500);
        String due = Check.date(dueDate, "Due date");
        households.requireMember(by, assigneeUserId, "The assignee");
        ChoreStatus startStatus = (status == null) ? ChoreStatus.PENDING : status;
        Chore chore = new Chore(null, by.getHouseholdId(), cleanTitle, cleanDescription,
                assigneeUserId, due, startStatus);
        return chores.save(chore);
    }

    /** Any household member can mark a chore DONE (or back to PENDING). */
    public Chore setStatus(HouseholdUser by, int choreId, ChoreStatus status) {
        Chore chore = findInHousehold(by, choreId);
        chores.updateStatus(choreId, status);
        return chore.withStatus(status);
    }

    /** Only an Organizer can delete a chore: the parameter type makes sure of that. */
    public void deleteChore(Organizer by, int choreId) {
        findInHousehold(by, choreId);
        chores.delete(choreId);
    }

    private boolean matchesAll(Chore chore, List<ChoreFilter> filters) {
        for (ChoreFilter filter : filters) {
            if (!filter.matches(chore)) {
                return false;
            }
        }
        return true;
    }

    /** Finds a chore, but only inside the user's own household. */
    private Chore findInHousehold(HouseholdUser by, int choreId) {
        Chore chore = chores.findById(choreId).orElse(null);
        if (chore == null || chore.householdId() != by.getHouseholdId()) {
            throw ApiException.notFound("Chore not found");
        }
        return chore;
    }
}