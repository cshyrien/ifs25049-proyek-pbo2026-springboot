package org.delcom.ifs25049springbootdietworkouttracker.usecase;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.ReminderRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.Reminder;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReminderUseCaseTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 16);
    private ReminderUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ReminderUseCase(new ReminderRepository());
    }

    @Test
    void defaultVitaminReminderIsCreatedOnce() {
        List<Reminder> first = useCase.list(1);
        assertEquals(1, first.size());
        assertEquals(ReminderUseCase.DEFAULT_TITLE, first.get(0).getTitle());
        assertEquals(ReminderUseCase.DEFAULT_TIME, first.get(0).getTimeOfDay());
        assertEquals(1, useCase.list(1).size());
    }

    @Test
    void dueRemindersFollowTime() throws Exception {
        assertTrue(useCase.due(1, TODAY, LocalTime.of(7, 0)).isEmpty());
        assertEquals(1, useCase.due(1, TODAY, LocalTime.of(9, 0)).size());

        int id = useCase.list(1).get(0).getId();
        useCase.markTaken(1, id, TODAY);
        assertTrue(useCase.due(1, TODAY, LocalTime.of(9, 0)).isEmpty());
        useCase.undoTaken(1, id);
        assertEquals(1, useCase.due(1, TODAY, LocalTime.of(9, 0)).size());
    }

    @Test
    void addValidation() throws Exception {
        Reminder added = useCase.add(1, " Minum air ", LocalTime.of(10, 30));
        assertEquals("Minum air", added.getTitle());
        assertThrows(ValidationException.class, () -> useCase.add(1, null, LocalTime.NOON));
        assertThrows(ValidationException.class, () -> useCase.add(1, " ", LocalTime.NOON));
        assertThrows(ValidationException.class, () -> useCase.add(1, "x".repeat(101), LocalTime.NOON));
        assertThrows(ValidationException.class, () -> useCase.add(1, "Minum air", null));
    }

    @Test
    void enableDisableAndDelete() throws Exception {
        int id = useCase.list(1).get(0).getId();
        useCase.setEnabled(1, id, false);
        assertTrue(useCase.due(1, TODAY, LocalTime.of(9, 0)).isEmpty());
        assertFalse(useCase.list(1).get(0).isEnabled());
        useCase.setEnabled(1, id, true);
        useCase.delete(1, id);
        // daftar kosong akan membuat ulang pengingat bawaan
        assertEquals(1, useCase.list(1).size());
    }

    @Test
    void ownershipChecks() {
        int id = useCase.list(1).get(0).getId();
        assertThrows(ValidationException.class, () -> useCase.markTaken(2, id, TODAY));
        assertThrows(EntityNotFoundException.class, () -> useCase.markTaken(1, 999, TODAY));
        assertThrows(ValidationException.class, () -> useCase.delete(2, id));
    }
}
