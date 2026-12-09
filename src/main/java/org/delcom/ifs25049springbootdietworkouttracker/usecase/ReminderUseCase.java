package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.Reminder;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IReminderRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Logika pengingat harian, misalnya minum vitamin setelah sarapan. */
public class ReminderUseCase {
    public static final String DEFAULT_TITLE = "Minum vitamin atau suplemen setelah sarapan";
    public static final LocalTime DEFAULT_TIME = LocalTime.of(8, 0);

    private final IReminderRepository repository;

    public ReminderUseCase(IReminderRepository repository) {
        this.repository = repository;
    }

    /** Daftar pengingat pengguna; pengingat vitamin bawaan dibuat bila pengguna belum punya. */
    public List<Reminder> list(int userId) {
        List<Reminder> existing = repository.findByUserId(userId);
        if (existing.isEmpty()) {
            repository.save(new Reminder(0, userId, DEFAULT_TITLE, DEFAULT_TIME, true, null));
            return repository.findByUserId(userId);
        }
        return existing;
    }

    public Reminder add(int userId, String title, LocalTime time) throws ValidationException {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Judul pengingat tidak boleh kosong");
        }
        if (title.trim().length() > 100) {
            throw new ValidationException("Judul pengingat maksimal 100 karakter");
        }
        if (time == null) {
            throw new ValidationException("Jam pengingat wajib diisi");
        }
        return repository.save(new Reminder(0, userId, title.trim(), time, true, null));
    }

    public void markTaken(int userId, int id, LocalDate date) throws EntityNotFoundException, ValidationException {
        Reminder reminder = owned(userId, id);
        reminder.markTaken(date);
        repository.update(reminder);
    }

    public void undoTaken(int userId, int id) throws EntityNotFoundException, ValidationException {
        Reminder reminder = owned(userId, id);
        reminder.clearTaken();
        repository.update(reminder);
    }

    public void setEnabled(int userId, int id, boolean enabled) throws EntityNotFoundException, ValidationException {
        Reminder reminder = owned(userId, id);
        reminder.setEnabled(enabled);
        repository.update(reminder);
    }

    public void delete(int userId, int id) throws EntityNotFoundException, ValidationException {
        owned(userId, id);
        repository.deleteById(id);
    }

    /** Pengingat yang sudah waktunya tetapi belum ditandai selesai hari ini. */
    public List<Reminder> due(int userId, LocalDate today, LocalTime now) {
        return list(userId).stream().filter(reminder -> reminder.isDue(today, now)).toList();
    }

    private Reminder owned(int userId, int id) throws EntityNotFoundException, ValidationException {
        Reminder reminder = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(id));
        if (reminder.getUserId() != userId) {
            throw new ValidationException("Pengingat bukan milik pengguna ini");
        }
        return reminder;
    }
}
