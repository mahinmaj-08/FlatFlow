package flatflow.model;

/** One roommate's part of an expense, in whole cents (from spike/cent-split). */
public record Share(int userId, long cents) {}