package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.presenter.HealthPresenter;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivitySummary;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ActivityType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DateRange;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ReportPeriod;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.ActivityUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.HealthProfileUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.InputParser;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Tracker lari dan jalan: jarak, durasi, langkah, pace, dan kalori terbakar. */
@Route(value = "activity", layout = MainLayout.class)
@PageTitle("Lari & Jalan")
public class ActivityView extends Div {
    private final ActivityUseCase activityUseCase;
    private final HealthProfileUseCase profiles;
    private final HealthPresenter presenter;
    private final Clock clock;
    private User user;

    public ActivityView(
            IUserRepository userRepository,
            ActivityUseCase activityUseCase,
            HealthProfileUseCase profiles,
            HealthPresenter presenter,
            Clock clock
    ) {
        this.activityUseCase = activityUseCase;
        this.profiles = profiles;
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
        H1 title = new H1("Lari dan Jalan");
        title.addClassName("dw-page-title");
        add(title, Ui.muted(presenter.formatDate(today())), summarySection(), formSection(), historySection());
    }

    private Div summarySection() {
        DateRange week = ReportPeriod.WEEKLY.rangeOf(today());
        ActivitySummary summary = activityUseCase.summary(user.getId(), week.start(), week.end());
        HealthProfile profile = profiles.getOrCreate(user.getId());

        Div cards = new Div(
                Ui.statCard("Jarak", presenter.formatKm(summary.totalKm()),
                        "Target " + presenter.formatKm(profile.getWeeklyDistanceTargetKm()), "sky"),
                Ui.statCard("Langkah", presenter.formatNumber(summary.totalSteps()),
                        "Target harian " + presenter.formatNumber(profile.getDailyStepsTarget()), "mint"),
                Ui.statCard("Pace rata-rata", presenter.formatPace(summary.avgPaceSecondsPerKm()),
                        "Durasi " + presenter.formatDuration(summary.totalMinutes()), "sand"),
                Ui.statCard("Kalori terbakar", presenter.formatKcal(summary.totalCalories()),
                        "dari lari dan jalan", "pink"));
        cards.addClassName("dw-stat-grid");
        Div progress = PageCard.wrap(false, Ui.progress("Target jarak minggu ini",
                presenter.formatKm(summary.totalKm()) + " dari " + presenter.formatKm(profile.getWeeklyDistanceTargetKm()),
                presenter.percent(summary.totalKm(), profile.getWeeklyDistanceTargetKm())));
        return Ui.section("Ringkasan minggu ini", presenter.formatRange(week), cards, progress);
    }

    private Div formSection() {
        Map<ActivityType, String> options = new LinkedHashMap<>();
        options.put(ActivityType.RUNNING, ActivityType.RUNNING.label());
        options.put(ActivityType.WALKING, ActivityType.WALKING.label());
        SegmentedControl<ActivityType> type = new SegmentedControl<>("Jenis aktivitas", options, ActivityType.RUNNING);

        TextField distance = new TextField("Jarak (km)");
        distance.setPlaceholder("Contoh: 5,2");
        TextField duration = new TextField("Durasi (menit)");
        duration.setPlaceholder("Contoh: 32");
        TextField steps = new TextField("Langkah (opsional)");
        steps.setHelperText("Kosongkan untuk memakai perkiraan dari jarak");

        Button save = new Button("Simpan aktivitas", event -> {
            try {
                double km = InputParser.parseDecimal(distance.getValue(), "Jarak");
                int minutes = InputParser.parseInteger(duration.getValue(), "Durasi");
                int stepCount = steps.getValue().isBlank() ? 0 : InputParser.parseInteger(steps.getValue(), "Langkah");
                ActivityLog log = activityUseCase.log(user.getId(), today(), type.getValue(), km, minutes, stepCount);
                Ui.success(type.getValue().label() + " tersimpan: " + presenter.formatKm(log.distanceKm())
                        + ", pace " + presenter.formatPace(log.paceSecondsPerKm())
                        + ", " + presenter.formatKcal(log.caloriesBurned()));
                render();
            } catch (ValidationException ex) {
                Ui.error(ex.getMessage());
            }
        });
        save.addClassName("dw-btn");
        return Ui.section("Catat aktivitas", "Kalori dihitung dari berat badan di halaman Target.",
                PageCard.wrap(false, type, distance, duration, steps, save));
    }

    private Div historySection() {
        LocalDate from = today().minusDays(29);
        List<ActivityLog> allLogs = activityUseCase.logsBetween(user.getId(), from, today());
        Div content = new Div();
        if (allLogs.isEmpty()) {
            content.add(PageCard.wrap(false, Ui.muted("Belum ada aktivitas dalam 30 hari terakhir.")));
            return Ui.section("Riwayat 30 hari terakhir", null, content);
        }

        TextField searchField = new TextField("Cari aktivitas / tanggal");
        searchField.setPlaceholder("Contoh: Lari atau 08 Des...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.EAGER);

        ComboBox<String> filterBox = new ComboBox<>("Filter jenis");
        filterBox.setItems("Semua", ActivityType.RUNNING.label(), ActivityType.WALKING.label());
        filterBox.setValue("Semua");

        ComboBox<String> sortBox = new ComboBox<>("Urutkan");
        sortBox.setItems("Terbaru", "Terlama", "Jarak terjauh", "Kalori tertinggi");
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

            Comparator<ActivityLog> comparator = switch (sort) {
                case "Terlama" -> Comparator.comparing(ActivityLog::date).thenComparingInt(ActivityLog::id);
                case "Jarak terjauh" -> Comparator.comparingDouble(ActivityLog::distanceKm).reversed();
                case "Kalori tertinggi" -> Comparator.comparingInt(ActivityLog::caloriesBurned).reversed();
                default -> Comparator.comparing(ActivityLog::date).reversed()
                        .thenComparing(Comparator.comparingInt(ActivityLog::id).reversed());
            };

            List<ActivityLog> filtered = allLogs.stream()
                    .filter(l -> {
                        if (query.isEmpty()) return true;
                        String text = (l.type().label() + " " + presenter.formatDate(l.date())).toLowerCase(Locale.ROOT);
                        return text.contains(query);
                    })
                    .filter(l -> filter.equals("Semua") || l.type().label().equalsIgnoreCase(filter))
                    .sorted(comparator)
                    .toList();

            if (filtered.isEmpty()) {
                list.add(Ui.muted("Tidak ada riwayat aktivitas yang sesuai."));
                return;
            }

            for (ActivityLog log : filtered) {
                Span title = new Span(log.type().label() + " " + presenter.formatKm(log.distanceKm()));
                title.addClassName("dw-row-title");
                Span detail = new Span(presenter.formatDate(log.date()) + " \u00b7 "
                        + presenter.formatDuration(log.durationMinutes()) + " \u00b7 pace "
                        + presenter.formatPace(log.paceSecondsPerKm()) + " \u00b7 "
                        + presenter.formatNumber(log.steps()) + " langkah \u00b7 "
                        + presenter.formatKcal(log.caloriesBurned()));
                detail.addClassName("dw-muted");
                Div info = new Div(title, detail);
                info.addClassName("dw-row-info");

                Button delete = new Button("Hapus", event -> Ui.confirmDelete(
                        log.type().label() + " " + presenter.formatKm(log.distanceKm()), () -> {
                            try {
                                activityUseCase.delete(user.getId(), log.id());
                                Ui.success("Aktivitas dihapus");
                                render();
                            } catch (EntityNotFoundException | ValidationException ex) {
                                Ui.error(ex.getMessage());
                            }
                        }));
                delete.addClassName("dw-btn-small");
                Div actions = new Div(delete);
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
        return Ui.section("Riwayat 30 hari terakhir", null, content);
    }

}
