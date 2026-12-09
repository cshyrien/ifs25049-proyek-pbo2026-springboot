package org.delcom.ifs25049springbootdietworkouttracker.adapter.repository;

import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Basis repository JDBC: operasi baca dan hapus umum untuk satu tabel. */
public abstract class JdbcRepository<T> implements IRepository<T, Integer> {
    protected final SqlExecutor sql;
    private final String table;
    private final String columns;
    private final String label;

    protected JdbcRepository(SqlExecutor sql, String table, String columns, String label) {
        this.sql = sql;
        this.table = table;
        this.columns = columns;
        this.label = label;
    }

    protected abstract T map(ResultSet rs) throws SQLException;

    protected String select() {
        return "SELECT " + columns + " FROM " + table;
    }

    @Override
    public List<T> findAll() {
        return sql.query(select() + " ORDER BY id", statement -> { }, this::map, "Gagal membaca " + label);
    }

    @Override
    public Optional<T> findById(Integer id) {
        return sql.queryOne(select() + " WHERE id = ?", statement -> statement.setInt(1, id),
                this::map, "Gagal membaca " + label);
    }

    @Override
    public boolean deleteById(Integer id) {
        return sql.update("DELETE FROM " + table + " WHERE id = ?", statement -> statement.setInt(1, id),
                "Gagal menghapus " + label) > 0;
    }

    @Override
    public List<T> findBy(Predicate<T> predicate) {
        return findAll().stream().filter(predicate).toList();
    }
}
