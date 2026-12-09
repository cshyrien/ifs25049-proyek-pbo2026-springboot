package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.Reminder;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IReminderRepository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.List;

public class JdbcReminderRepository extends JdbcRepository<Reminder> implements IReminderRepository {

    public JdbcReminderRepository(SqlExecutor sql) {
        super(sql, "reminders", "id, user_id, title, time_of_day, enabled, taken_on", "pengingat");
    }

    @Override
    protected Reminder map(ResultSet rs) throws SQLException {
        Date taken = rs.getDate("taken_on");
        LocalDate takenOn = taken == null ? null : taken.toLocalDate();
        return new Reminder(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("title"),
                rs.getTime("time_of_day").toLocalTime(),
                rs.getBoolean("enabled"),
                takenOn);
    }

    @Override
    public List<Reminder> findByUserId(int userId) {
        return sql.query(select() + " WHERE user_id = ? ORDER BY time_of_day, id", st -> st.setInt(1, userId),
                this::map, "Gagal membaca pengingat");
    }

    @Override
    public Reminder save(Reminder entity) {
        int id = sql.insert("""
                INSERT INTO reminders (user_id, title, time_of_day, enabled, taken_on)
                VALUES (?, ?, ?, ?, ?)
                """, st -> {
            st.setInt(1, entity.getUserId());
            st.setString(2, entity.getTitle());
            st.setTime(3, Time.valueOf(entity.getTimeOfDay()));
            st.setBoolean(4, entity.isEnabled());
            st.setDate(5, entity.getTakenOn() == null ? null : Date.valueOf(entity.getTakenOn()));
        }, "Gagal menyimpan pengingat");
        return entity.withId(id);
    }

    @Override
    public void update(Reminder entity) {
        sql.update("UPDATE reminders SET enabled = ?, taken_on = ? WHERE id = ?", st -> {
            st.setBoolean(1, entity.isEnabled());
            st.setDate(2, entity.getTakenOn() == null ? null : Date.valueOf(entity.getTakenOn()));
            st.setInt(3, entity.getId());
        }, "Gagal mengubah pengingat");
    }
}
