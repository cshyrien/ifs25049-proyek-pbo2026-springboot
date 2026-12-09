package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IWorkoutLogRepository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class JdbcWorkoutLogRepository extends JdbcRepository<WorkoutLog> implements IWorkoutLogRepository {

    public JdbcWorkoutLogRepository(SqlExecutor sql) {
        super(sql, "workout_logs", "id, user_id, log_date, exercise_name, amount, exercise_unit, calories_burned",
                "catatan workout");
    }

    @Override
    protected WorkoutLog map(ResultSet rs) throws SQLException {
        return new WorkoutLog(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getDate("log_date").toLocalDate(),
                rs.getString("exercise_name"),
                rs.getInt("amount"),
                ExerciseUnit.valueOf(rs.getString("exercise_unit")),
                rs.getInt("calories_burned"));
    }

    @Override
    public List<WorkoutLog> findByUserIdAndDateBetween(int userId, LocalDate from, LocalDate to) {
        return sql.query(select() + " WHERE user_id = ? AND log_date BETWEEN ? AND ? ORDER BY log_date, id",
                st -> {
                    st.setInt(1, userId);
                    st.setDate(2, Date.valueOf(from));
                    st.setDate(3, Date.valueOf(to));
                }, this::map, "Gagal membaca catatan workout");
    }

    @Override
    public WorkoutLog save(WorkoutLog entity) {
        int id = sql.insert("""
                INSERT INTO workout_logs (user_id, log_date, exercise_name, amount, exercise_unit, calories_burned)
                VALUES (?, ?, ?, ?, ?, ?)
                """, st -> {
            st.setInt(1, entity.userId());
            st.setDate(2, Date.valueOf(entity.date()));
            st.setString(3, entity.exerciseName());
            st.setInt(4, entity.amount());
            st.setString(5, entity.unit().name());
            st.setInt(6, entity.caloriesBurned());
        }, "Gagal menyimpan catatan workout");
        return entity.withId(id);
    }

    @Override
    public void update(WorkoutLog entity) {
        sql.update("""
                UPDATE workout_logs SET exercise_name = ?, amount = ?, exercise_unit = ?, calories_burned = ?
                WHERE id = ?
                """, st -> {
            st.setString(1, entity.exerciseName());
            st.setInt(2, entity.amount());
            st.setString(3, entity.unit().name());
            st.setInt(4, entity.caloriesBurned());
            st.setInt(5, entity.id());
        }, "Gagal mengubah catatan workout");
    }
}
