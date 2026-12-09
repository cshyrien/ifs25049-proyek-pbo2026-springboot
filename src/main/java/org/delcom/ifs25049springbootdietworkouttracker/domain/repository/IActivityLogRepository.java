package org.delcom.ifs25049springbootdietworkouttracker.domain.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityLog;

import java.time.LocalDate;
import java.util.List;

public interface IActivityLogRepository extends IRepository<ActivityLog, Integer> {
    List<ActivityLog> findByUserIdAndDateBetween(int userId, LocalDate from, LocalDate to);
}
