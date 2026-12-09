package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

/** Progres latihan satu minggu terhadap targetnya. */
public record WeeklyWorkoutProgress(int daysDone, int target, int caloriesBurned) {
}
