package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IMealLogRepository;

import java.time.LocalDate;
import java.util.List;

public class MealLogRepository extends AutoIdInMemoryRepository<MealLog> implements IMealLogRepository {

    public MealLogRepository() {
        super(MealLog::id, MealLog::withId);
    }

    @Override
    public List<MealLog> findByUserIdAndDateBetween(int userId, LocalDate from, LocalDate to) {
        return data.stream()
                .filter(log -> log.userId() == userId && !log.date().isBefore(from) && !log.date().isAfter(to))
                .toList();
    }
}
