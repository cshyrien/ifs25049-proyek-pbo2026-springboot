package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.Reminder;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IReminderRepository;

import java.util.List;

public class ReminderRepository extends AutoIdInMemoryRepository<Reminder> implements IReminderRepository {

    public ReminderRepository() {
        super(Reminder::getId, Reminder::withId);
    }

    @Override
    public List<Reminder> findByUserId(int userId) {
        return data.stream().filter(reminder -> reminder.getUserId() == userId).toList();
    }
}
