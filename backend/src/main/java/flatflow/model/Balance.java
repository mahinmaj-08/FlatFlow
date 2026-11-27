package flatflow.model;

/** Paid minus owed for one roommate. Positive = others owe them; negative = they owe. */
public record Balance(int userId, String displayName, long balanceCents) {}