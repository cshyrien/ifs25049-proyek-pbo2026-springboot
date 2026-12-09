package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IActivityLogRepository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class JdbcActivityLogRepository extends JdbcRepository<ActivityLog> implements IActivityLogRepository {

    public JdbcActivityLogRepository(SqlExecutor sql) {
        super(sql, "activity_logs",
                "id, user_id, activity_type, log_date, distance_km, duration_minutes, steps, calories_burned",
                "catatan aktivitas");
    }

    @Override
    protected ActivityLog map(ResultSet rs) throws SQLException {
        return new ActivityLog(
                rs.getInt("id"),
                rs.getInt("user_id"),
                ActivityType.valueOf(rs.getString("activity_type")),
                rs.getDate("log_date").toLocalDate(),
                rs.getDouble("distance_km"),
                rs.getInt("duration_minutes"),
                rs.getInt("steps"),
                rs.getInt("calories_burned"));
    }

    @Override
    public List<ActivityLog> findByUserIdAndDateBetween(int userId, LocalDate from, LocalDate to) {
        return sql.query(select() + " WHERE user_id = ? AND log_date BETWEEN ? AND ? ORDER BY log_date, id",
                st -> {
                    st.setInt(1, userId);
                    st.setDate(2, Date.valueOf(from));
                    st.setDate(3, Date.valueOf(to));
                }, this::map, "Gagal membaca catatan aktivitas");
    }

    @Override
    public ActivityLog save(ActivityLog entity) {
        int id = sql.insert("""
                INSERT INTO activity_logs (user_id, activity_type, log_date, distance_km, duration_minutes,
                    steps, calories_burned)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, st -> {
            st.setInt(1, entity.userId());
            st.setString(2, entity.type().name());
            st.setDate(3, Date.valueOf(entity.date()));
            st.setDouble(4, entity.distanceKm());
            st.setInt(5, entity.durationMinutes());
            st.setInt(6, entity.steps());
            st.setInt(7, entity.caloriesBurned());
        }, "Gagal menyimpan catatan aktivitas");
        return entity.withId(id);
    }

    @Override
    public void update(ActivityLog entity) {
        sql.update("""
                UPDATE activity_logs SET activity_type = ?, distance_km = ?, duration_minutes = ?,
                    steps = ?, calories_burned = ?
                WHERE id = ?
                """, st -> {
            st.setString(1, entity.type().name());
            st.setDouble(2, entity.distanceKm());
            st.setInt(3, entity.durationMinutes());
            st.setInt(4, entity.steps());
            st.setInt(5, entity.caloriesBurned());
            st.setInt(6, entity.id());
        }, "Gagal mengubah catatan aktivitas");
    }
}
