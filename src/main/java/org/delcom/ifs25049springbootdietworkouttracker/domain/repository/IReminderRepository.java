package org.delcom.ifs25049springbootdietworkouttracker.domain.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.Reminder;

import java.util.List;

public interface IReminderRepository extends IRepository<Reminder, Integer> {
    List<Reminder> findByUserId(int userId);
}
