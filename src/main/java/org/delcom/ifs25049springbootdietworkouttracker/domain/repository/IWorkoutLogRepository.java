package org.delcom.ifs25049springbootdietworkouttracker.domain.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutLog;

import java.time.LocalDate;
import java.util.List;

public interface IWorkoutLogRepository extends IRepository<WorkoutLog, Integer> {
    List<WorkoutLog> findByUserIdAndDateBetween(int userId, LocalDate from, LocalDate to);
}
