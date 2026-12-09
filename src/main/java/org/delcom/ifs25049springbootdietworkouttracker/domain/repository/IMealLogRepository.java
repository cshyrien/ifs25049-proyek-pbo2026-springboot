package org.delcom.ifs25049springbootdietworkouttracker.domain.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealLog;

import java.time.LocalDate;
import java.util.List;

public interface IMealLogRepository extends IRepository<MealLog, Integer> {
    List<MealLog> findByUserIdAndDateBetween(int userId, LocalDate from, LocalDate to);
}
