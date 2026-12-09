package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IMealLogRepository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class JdbcMealLogRepository extends JdbcRepository<MealLog> implements IMealLogRepository {

    public JdbcMealLogRepository(SqlExecutor sql) {
        super(sql, "meal_logs", "id, user_id, log_date, meal_type, food_name, calories, photo_path, scanned",
                "catatan makanan");
    }

    @Override
    protected MealLog map(ResultSet rs) throws SQLException {
        return new MealLog(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getDate("log_date").toLocalDate(),
                MealType.valueOf(rs.getString("meal_type")),
                rs.getString("food_name"),
                rs.getInt("calories"),
                rs.getString("photo_path"),
                rs.getBoolean("scanned"));
    }

    @Override
    public List<MealLog> findByUserIdAndDateBetween(int userId, LocalDate from, LocalDate to) {
        return sql.query(select() + " WHERE user_id = ? AND log_date BETWEEN ? AND ? ORDER BY log_date, id",
                st -> {
                    st.setInt(1, userId);
                    st.setDate(2, Date.valueOf(from));
                    st.setDate(3, Date.valueOf(to));
                }, this::map, "Gagal membaca catatan makanan");
    }

    @Override
    public MealLog save(MealLog entity) {
        int id = sql.insert("""
                INSERT INTO meal_logs (user_id, log_date, meal_type, food_name, calories, photo_path, scanned)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, st -> {
            st.setInt(1, entity.userId());
            st.setDate(2, Date.valueOf(entity.date()));
            st.setString(3, entity.mealType().name());
            st.setString(4, entity.foodName());
            st.setInt(5, entity.calories());
            st.setString(6, entity.photoPath());
            st.setBoolean(7, entity.scanned());
        }, "Gagal menyimpan catatan makanan");
        return entity.withId(id);
    }

    @Override
    public void update(MealLog entity) {
        sql.update("""
                UPDATE meal_logs SET meal_type = ?, food_name = ?, calories = ?, photo_path = ?
                WHERE id = ?
                """, st -> {
            st.setString(1, entity.mealType().name());
            st.setString(2, entity.foodName());
            st.setInt(3, entity.calories());
            st.setString(4, entity.photoPath());
            st.setInt(5, entity.id());
        }, "Gagal mengubah catatan makanan");
    }
}
