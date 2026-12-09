package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.presenter.HealthPresenter;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DateRange;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ExerciseUnit;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ReportPeriod;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WeeklyWorkoutProgress;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutGuideItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutTask;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.guide.WorkoutGuide;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.InputParser;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.WorkoutUseCase;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Tracker workout: target mingguan, panduan latihan harian, dan riwayat. */
@Route(value = "workout", layout = MainLayout.class)
@PageTitle("Workout")
public class WorkoutView extends Div {
    private final WorkoutUseCase workoutUseCase;
    private final HealthPresenter presenter;
    private final Clock clock;
    private User user;

    public WorkoutView(
            IUserRepository userRepository,
            WorkoutUseCase workoutUseCase,
            HealthPresenter presenter,
            Clock clock
    ) {
        this.workoutUseCase = workoutUseCase;
        this.presenter = presenter;
        this.clock = clock;
        addClassName("dw-page");
        Optional<User> current = AuthSession.currentUser(userRepository);
        if (current.isPresent()) {
            user = current.get();
            render();
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private void render() {
        removeAll();
        H1 title = new H1("Workout Tracker");
        title.addClassName("dw-page-title");
        add(title, Ui.muted(presenter.formatDate(today())),
                weeklySection(), todaySection(), scheduleSection(), customSection(), historySection());
    }

    private Div weeklySection() {
        WeeklyWorkoutProgress progress = workoutUseCase.weekly(user.getId(), today());
        Div card = PageCard.wrap(false,
                Ui.progress("Target latihan minggu ini", progress.daysDone() + " dari " + progress.target() + " hari",
                        presenter.percent(progress.daysDone(), progress.target())),
                Ui.muted("Kalori terbakar dari workout minggu ini: " + presenter.formatKcal(progress.caloriesBurned())));
        return Ui.section("Goals mingguan", null, card);
    }

    private Div todaySection() {
        Div list = new Div();
        list.addClassName("dw-card");
        for (WorkoutTask task : workoutUseCase.planFor(user.getId(), today())) {
            WorkoutGuideItem item = task.item();
            Span name = new Span(item.exerciseName());
            name.addClassName("dw-row-title");
            Span target = new Span(item.target() + " " + item.unit().suffix() + " \u00b7 sekitar "
                    + presenter.formatKcal(item.estimatedCalories()));
            target.addClassName("dw-muted");
            Div info = new Div(name, target);
            info.addClassName("dw-row-info");

            Div actions = new Div();
            actions.addClassName("dw-row-actions");
            if (task.done()) {
                actions.add(Ui.chip("Selesai", "mint"), smallButton("Batalkan", () -> {
                    workoutUseCase.undo(user.getId(), task.logId());
                }));
            } else {
                actions.add(smallButton("Tandai selesai", () -> {
                    workoutUseCase.complete(user.getId(), today(), item);
                    Ui.success(item.exerciseName() + " selesai!");
                }));
            }
            Div row = new Div(info, actions);
            row.addClassName("dw-row");
            list.add(row);
        }
        return Ui.section("Panduan hari ini", "Ikuti latihan berikut lalu tandai yang sudah selesai.", list);
    }

    private Div scheduleSection() {
        Div list = new Div();
        list.addClassName("dw-card");
        for (DayOfWeek day : DayOfWeek.values()) {
            StringBuilder text = new StringBuilder();
            for (WorkoutGuideItem item : WorkoutGuide.forDay(day)) {
                if (text.length() > 0) {
                    text.append(", ");
                }
                text.append(item.exerciseName()).append(' ').append(item.target()).append(' ')
                        .append(item.unit().suffix());
            }
            Span dayName = new Span(presenter.dayName(day));
            dayName.addClassName("dw-row-title");
            Div row = new Div(dayName, new Span(text.toString()));
            row.addClassName("dw-row");
            if (day == today().getDayOfWeek()) {
                row.addClassName("dw-row--today");
            }
            list.add(row);
        }
        return Ui.section("Panduan seminggu", null, list);
    }

    private Div customSection() {
        TextField name = new TextField("Nama latihan");
        name.setPlaceholder("Contoh: Bersepeda");
        TextField amount = new TextField("Jumlah");
        amount.setPlaceholder("Contoh: 30");
        Map<ExerciseUnit, String> options = new LinkedHashMap<>();
        options.put(ExerciseUnit.REPS, "Repetisi");
        options.put(ExerciseUnit.SECONDS, "Detik");
        options.put(ExerciseUnit.MINUTES, "Menit");
        SegmentedControl<ExerciseUnit> unit = new SegmentedControl<>("Satuan latihan", options, ExerciseUnit.MINUTES);

        Button save = new Button("Catat latihan", event -> {
            try {
                int value = InputParser.parseInteger(amount.getValue(), "Jumlah");
                WorkoutLog log = workoutUseCase.logCustom(user.getId(), today(), name.getValue(), value, unit.getValue());
                Ui.success(log.exerciseName() + " tercatat (" + presenter.formatKcal(log.caloriesBurned()) + ")");
                render();
            } catch (ValidationException ex) {
                Ui.error(ex.getMessage());
            }
        });
        save.addClassName("dw-btn");
        Div form = PageCard.wrap(false, name, amount, unit, save);
        return Ui.section("Catat latihan lain", "Untuk latihan di luar panduan.", form);
    }

    private Div historySection() {
        DateRange week = ReportPeriod.WEEKLY.rangeOf(today());
        List<WorkoutLog> allLogs = workoutUseCase.logsBetween(user.getId(), week.start(), week.end());
        Div content = new Div();
        if (allLogs.isEmpty()) {
            content.add(PageCard.wrap(false, Ui.muted("Belum ada latihan tercatat minggu ini.")));
            return Ui.section("Riwayat minggu ini", presenter.formatRange(week), content);
        }

        TextField searchField = new TextField("Cari latihan");
        searchField.setPlaceholder("Ketik nama latihan...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.EAGER);

        ComboBox<String> filterBox = new ComboBox<>("Filter satuan");
        filterBox.setItems("Semua", "Repetisi", "Detik", "Menit");
        filterBox.setValue("Semua");

        ComboBox<String> sortBox = new ComboBox<>("Urutkan");
        sortBox.setItems("Terbaru", "Terlama", "Kalori tertinggi");
        sortBox.setValue("Terbaru");

        Div toolbar = new Div(searchField, filterBox, sortBox);
        toolbar.addClassName("dw-form-row");
        toolbar.getStyle()
                .set("display", "flex")
                .set("flex-wrap", "wrap")
                .set("gap", "0.75rem")
                .set("margin-bottom", "1rem");

        Div list = new Div();
        list.addClassName("dw-card");

        Runnable refreshList = () -> {
            list.removeAll();
            String query = searchField.getValue() == null ? "" : searchField.getValue().trim().toLowerCase(Locale.ROOT);
            String filter = filterBox.getValue() == null ? "Semua" : filterBox.getValue();
            String sort = sortBox.getValue() == null ? "Terbaru" : sortBox.getValue();

            Comparator<WorkoutLog> comparator = switch (sort) {
                case "Terlama" -> Comparator.comparing(WorkoutLog::date).thenComparingInt(WorkoutLog::id);
                case "Kalori tertinggi" -> Comparator.comparingInt(WorkoutLog::caloriesBurned).reversed();
                default -> Comparator.comparing(WorkoutLog::date).reversed()
                        .thenComparing(Comparator.comparingInt(WorkoutLog::id).reversed());
            };

            List<WorkoutLog> filtered = allLogs.stream()
                    .filter(l -> query.isEmpty() || l.exerciseName().toLowerCase(Locale.ROOT).contains(query))
                    .filter(l -> filter.equals("Semua")
                            || (filter.equals("Repetisi") && l.unit() == ExerciseUnit.REPS)
                            || (filter.equals("Detik") && l.unit() == ExerciseUnit.SECONDS)
                            || (filter.equals("Menit") && l.unit() == ExerciseUnit.MINUTES))
                    .sorted(comparator)
                    .toList();

            if (filtered.isEmpty()) {
                list.add(Ui.muted("Tidak ada riwayat latihan yang sesuai."));
                return;
            }

            for (WorkoutLog log : filtered) {
                Span name = new Span(log.exerciseName());
                name.addClassName("dw-row-title");
                Span detail = new Span(presenter.formatDate(log.date()) + " \u00b7 " + log.amount() + " "
                        + log.unit().suffix() + " \u00b7 " + presenter.formatKcal(log.caloriesBurned()));
                detail.addClassName("dw-muted");
                Div info = new Div(name, detail);
                info.addClassName("dw-row-info");
                Div actions = new Div(smallButton("Hapus", () -> Ui.confirmDelete(log.exerciseName(), () -> {
                    try {
                        workoutUseCase.undo(user.getId(), log.id());
                        Ui.success("Latihan dihapus");
                        render();
                    } catch (EntityNotFoundException | ValidationException ex) {
                        Ui.error(ex.getMessage());
                    }
                })));
                actions.addClassName("dw-row-actions");
                Div row = new Div(info, actions);
                row.addClassName("dw-row");
                list.add(row);
            }
        };

        searchField.addValueChangeListener(e -> refreshList.run());
        filterBox.addValueChangeListener(e -> refreshList.run());
        sortBox.addValueChangeListener(e -> refreshList.run());
        refreshList.run();

        content.add(toolbar, list);
        return Ui.section("Riwayat minggu ini", presenter.formatRange(week), content);
    }


    private Button smallButton(String text, Action action) {
        Button button = new Button(text, event -> {
            try {
                action.run();
                render();
            } catch (EntityNotFoundException | ValidationException ex) {
                Ui.error(ex.getMessage());
            }
        });
        button.addClassName("dw-btn-small");
        return button;
    }

    @FunctionalInterface
    private interface Action {
        void run() throws EntityNotFoundException, ValidationException;
    }
}
