package org.delcom.ifs25049springbootdietworkouttracker.domain.entity;

/** Item panduan workout beserta status penyelesaiannya pada tanggal tertentu. */
public record WorkoutTask(WorkoutGuideItem item, boolean done, int logId) {
}
