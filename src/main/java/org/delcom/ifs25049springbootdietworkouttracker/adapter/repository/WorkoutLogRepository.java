package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IWorkoutLogRepository;

import java.time.LocalDate;
import java.util.List;

public class WorkoutLogRepository extends AutoIdInMemoryRepository<WorkoutLog> implements IWorkoutLogRepository {

    public WorkoutLogRepository() {
        super(WorkoutLog::id, WorkoutLog::withId);
    }

    @Override
    public List<WorkoutLog> findByUserIdAndDateBetween(int userId, LocalDate from, LocalDate to) {
        return data.stream()
                .filter(log -> log.userId() == userId && !log.date().isBefore(from) && !log.date().isAfter(to))
                .toList();
    }
}
