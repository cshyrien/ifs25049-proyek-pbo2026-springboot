package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IActivityLogRepository;

import java.time.LocalDate;
import java.util.List;

public class ActivityLogRepository extends AutoIdInMemoryRepository<ActivityLog> implements IActivityLogRepository {

    public ActivityLogRepository() {
        super(ActivityLog::id, ActivityLog::withId);
    }

    @Override
    public List<ActivityLog> findByUserIdAndDateBetween(int userId, LocalDate from, LocalDate to) {
        return data.stream()
                .filter(log -> log.userId() == userId && !log.date().isBefore(from) && !log.date().isAfter(to))
                .toList();
    }
}
