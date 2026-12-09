package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IHealthProfileRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.util.Optional;

public class JdbcHealthProfileRepository extends JdbcRepository<HealthProfile> implements IHealthProfileRepository {

    public JdbcHealthProfileRepository(SqlExecutor sql) {
        super(sql, "health_profiles",
                "id, user_id, weight_kg, height_cm, daily_calorie_target, weekly_workout_target, "
                        + "weekly_distance_target_km, daily_steps_target, cheat_day, snack_calorie_limit",
                "profil kesehatan");
    }

    @Override
    protected HealthProfile map(ResultSet rs) throws SQLException {
        return new HealthProfile(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getDouble("weight_kg"),
                rs.getDouble("height_cm"),
                rs.getInt("daily_calorie_target"),
                rs.getInt("weekly_workout_target"),
                rs.getDouble("weekly_distance_target_km"),
                rs.getInt("daily_steps_target"),
                DayOfWeek.valueOf(rs.getString("cheat_day")),
                rs.getInt("snack_calorie_limit"));
    }

    @Override
    public Optional<HealthProfile> findByUserId(int userId) {
        return sql.queryOne(select() + " WHERE user_id = ?", st -> st.setInt(1, userId),
                this::map, "Gagal membaca profil kesehatan");
    }

    @Override
    public HealthProfile save(HealthProfile entity) {
        int id = sql.insert("""
                INSERT INTO health_profiles (user_id, weight_kg, height_cm, daily_calorie_target,
                    weekly_workout_target, weekly_distance_target_km, daily_steps_target, cheat_day,
                    snack_calorie_limit)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, st -> {
            st.setInt(1, entity.getUserId());
            st.setDouble(2, entity.getWeightKg());
            st.setDouble(3, entity.getHeightCm());
            st.setInt(4, entity.getDailyCalorieTarget());
            st.setInt(5, entity.getWeeklyWorkoutTarget());
            st.setDouble(6, entity.getWeeklyDistanceTargetKm());
            st.setInt(7, entity.getDailyStepsTarget());
            st.setString(8, entity.getCheatDay().name());
            st.setInt(9, entity.getSnackCalorieLimit());
        }, "Gagal menyimpan profil kesehatan");
        return entity.withId(id);
    }

    @Override
    public void update(HealthProfile entity) {
        sql.update("""
                UPDATE health_profiles SET weight_kg = ?, height_cm = ?, daily_calorie_target = ?,
                    weekly_workout_target = ?, weekly_distance_target_km = ?, daily_steps_target = ?,
                    cheat_day = ?, snack_calorie_limit = ?
                WHERE id = ?
                """, st -> {
            st.setDouble(1, entity.getWeightKg());
            st.setDouble(2, entity.getHeightCm());
            st.setInt(3, entity.getDailyCalorieTarget());
            st.setInt(4, entity.getWeeklyWorkoutTarget());
            st.setDouble(5, entity.getWeeklyDistanceTargetKm());
            st.setInt(6, entity.getDailyStepsTarget());
            st.setString(7, entity.getCheatDay().name());
            st.setInt(8, entity.getSnackCalorieLimit());
            st.setInt(9, entity.getId());
        }, "Gagal mengubah profil kesehatan");
    }
}
