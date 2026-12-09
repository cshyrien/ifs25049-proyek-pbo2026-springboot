package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.presenter.HealthPresenter;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DailyDiet;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ProgressReport;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.Reminder;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ReportPeriod;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.WorkoutTask;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.DietUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.ReminderUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.ReportUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.WorkoutUseCase;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Beranda: hero bertema sky blue, pengingat harian (vitamin), dan laporan progres
 * yang bisa dipilih harian, mingguan, atau bulanan.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Diet & Workout Tracker")
public class LandingView extends Div {
    private static final String HERO_IMAGE = "images/hero.svg";

    private final ReminderUseCase reminderUseCase;
    private final ReportUseCase reportUseCase;
    private final DietUseCase dietUseCase;
    private final WorkoutUseCase workoutUseCase;
    private final HealthPresenter presenter;
    private final Clock clock;

    private final Div reminderBox = new Div();
    private final Div reportBody = new Div();
    private User user;

    public LandingView(
            IUserRepository userRepository,
            ReminderUseCase reminderUseCase,
            ReportUseCase reportUseCase,
            DietUseCase dietUseCase,
            WorkoutUseCase workoutUseCase,
            HealthPresenter presenter,
            Clock clock
    ) {
        this.reminderUseCase = reminderUseCase;
        this.reportUseCase = reportUseCase;
        this.dietUseCase = dietUseCase;
        this.workoutUseCase = workoutUseCase;
        this.presenter = presenter;
        this.clock = clock;
        addClassName("dw-page");

        Optional<User> current = AuthSession.currentUser(userRepository);
        if (current.isPresent()) {
            user = current.get();
            add(memberHero(), todaySection(), remindersSection(), reportSection());
        } else {
            add(guestHero(), featuresSection(), stepsSection());
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private Div hero(String eyebrow, String subtitle, Component... actions) {
        Span eyebrowSpan = new Span(eyebrow);
        eyebrowSpan.addClassName("dw-eyebrow");
        H1 title = new H1("Go Get Your Body Goals!");
        title.addClassName("dw-hero-title");
        Paragraph sub = new Paragraph(subtitle);
        sub.addClassName("dw-hero-sub");
        Div actionRow = new Div(actions);
        actionRow.addClassName("dw-hero-actions");

        Div text = new Div(eyebrowSpan, title, sub, actionRow);
        text.addClassName("dw-hero-text");
        Image art = new Image(HERO_IMAGE, "Ilustrasi olahraga dan makan sehat");
        art.addClassName("dw-hero-art");

        Div hero = new Div(text, art);
        hero.addClassName("dw-hero");
        return hero;
    }

    private Div guestHero() {
        RouterLink start = new RouterLink("Mulai Sekarang", RegisterView.class);
        start.addClassNames("dw-btn-link", "dw-btn-link--solid");
        RouterLink login = new RouterLink("Saya Sudah Punya Akun", LoginView.class);
        login.addClassNames("dw-btn-link");
        return hero("Diet, workout, lari, dan jalan dalam satu tempat",
                "Catat makananmu, ikuti panduan workout harian, pantau langkah dan pace, "
                        + "lalu lihat progresmu setiap hari, minggu, atau bulan.", start, login);
    }

    private Div memberHero() {
        String name = user.getFullName().isBlank() ? user.getUsername() : user.getFullName().split(" ")[0];
        RouterLink workout = new RouterLink("Mulai Workout", WorkoutView.class);
        workout.addClassNames("dw-btn-link", "dw-btn-link--solid");
        RouterLink diet = new RouterLink("Catat Makanan", DietView.class);
        diet.addClassNames("dw-btn-link");
        return hero(presenter.greeting(LocalTime.now(clock)) + ", " + name + "! " + presenter.formatDate(today()),
                "Satu langkah kecil hari ini membawamu lebih dekat ke targetmu.", workout, diet);
    }

    private Div featuresSection() {
        Div grid = new Div(
                featureCard("Workout Tracker", "Target latihan per minggu dan panduan harian, misalnya "
                        + "jumping jacks 100x dan push up 50x."),
                featureCard("Lari dan Jalan", "Catat jarak, durasi, langkah, pace, dan kalori yang terbakar "
                        + "dari setiap sesi."),
                featureCard("Diet Tracker", "Foto makananmu, lihat perkiraan kalorinya, dan pantau sisa kalori "
                        + "hari ini. Ada panduan clean eating dan cheat day."));
        grid.addClassName("dw-feature-grid");
        return Ui.section("Tiga tracker untuk gaya hidup sehat", null, grid);
    }

    private Div featureCard(String title, String text) {
        H3 heading = new H3(title);
        heading.addClassName("dw-feature-title");
        Paragraph body = new Paragraph(text);
        body.addClassName("dw-muted");
        Div card = new Div(heading, body);
        card.addClassName("dw-card");
        return card;
    }

    private Div stepsSection() {
        Div steps = new Div(
                featureCard("1. Daftar", "Buat akun gratis dan atur target harianmu."),
                featureCard("2. Catat", "Isi makan, workout, serta lari dan jalan setiap hari."),
                featureCard("3. Pantau", "Lihat laporan harian, mingguan, atau bulanan."));
        steps.addClassName("dw-feature-grid");
        return Ui.section("Cara kerjanya", null, steps);
    }

    private Div todaySection() {
        DailyDiet diet = dietUseCase.summary(user.getId(), today());
        List<WorkoutTask> plan = workoutUseCase.planFor(user.getId(), today());
        long done = plan.stream().filter(WorkoutTask::done).count();

        Div grid = new Div(
                Ui.statCard("Sisa kalori hari ini", diet.cheatDay() ? "Bebas" : presenter.formatKcal(
                                Math.max(0, diet.remaining())),
                        presenter.remainingText(diet), "sky"),
                Ui.statCard("Panduan workout", done + " / " + plan.size(), "latihan selesai hari ini", "mint"));
        grid.addClassName("dw-stat-grid");
        return Ui.section("Hari ini", null, grid);
    }

    // ---------- pengingat ----------

    private Div remindersSection() {
        Div section = Ui.section("Pengingat", "Jangan lupa minum vitamin atau suplemen setelah sarapan.", reminderBox);
        reminderBox.addClassName("dw-card");
        renderReminders();
        return section;
    }

    private void renderReminders() {
        reminderBox.removeAll();
        LocalDate today = today();
        LocalTime now = LocalTime.now(clock);

        for (Reminder due : reminderUseCase.due(user.getId(), today, now)) {
            Span banner = new Span("Waktunya: " + due.getTitle() + " (" + presenter.formatTime(due.getTimeOfDay()) + ")");
            banner.getElement().setAttribute("role", "status");
            Div alert = new Div(banner);
            alert.addClassNames("dw-alert", "dw-alert--due");
            reminderBox.add(alert);
        }

        for (Reminder reminder : reminderUseCase.list(user.getId())) {
            Span title = new Span(reminder.getTitle());
            title.addClassName("dw-row-title");
            Div info = new Div(title, Ui.chip(presenter.formatTime(reminder.getTimeOfDay()), "sky"));
            info.addClassName("dw-row-info");

            Div actions = new Div();
            actions.addClassName("dw-row-actions");
            if (reminder.isTakenOn(today)) {
                actions.add(Ui.chip("Sudah hari ini", "mint"), actionButton("Batal", () -> {
                    reminderUseCase.undoTaken(user.getId(), reminder.getId());
                }));
            } else {
                actions.add(actionButton("Sudah", () -> {
                    reminderUseCase.markTaken(user.getId(), reminder.getId(), today);
                }));
            }
            actions.add(actionButton("Hapus", () -> reminderUseCase.delete(user.getId(), reminder.getId())));

            Div row = new Div(info, actions);
            row.addClassName("dw-row");
            reminderBox.add(row);
        }

        TextField title = new TextField("Pengingat baru");
        title.setPlaceholder("Contoh: Minum air putih");
        TextField time = new TextField("Jam (HH:mm)");
        time.setPlaceholder("08:00");
        Button add = new Button("Tambah", event -> {
            try {
                LocalTime parsed = LocalTime.parse(time.getValue().trim());
                reminderUseCase.add(user.getId(), title.getValue(), parsed);
                Ui.success("Pengingat ditambahkan");
                renderReminders();
            } catch (DateTimeParseException ex) {
                Ui.error("Format jam harus HH:mm, contoh 08:00");
            } catch (ValidationException ex) {
                Ui.error(ex.getMessage());
            }
        });
        add.addClassName("dw-btn");
        Div form = new Div(title, time, add);
        form.addClassName("dw-form-row");
        reminderBox.add(form);
    }

    /** Tombol kecil yang menjalankan aksi pengingat lalu menyegarkan daftar. */
    private Button actionButton(String text, ReminderAction action) {
        Button button = new Button(text, event -> {
            try {
                action.run();
                renderReminders();
            } catch (EntityNotFoundException | ValidationException ex) {
                Ui.error(ex.getMessage());
            }
        });
        button.addClassName("dw-btn-small");
        return button;
    }

    @FunctionalInterface
    private interface ReminderAction {
        void run() throws EntityNotFoundException, ValidationException;
    }

    // ---------- laporan ----------

    private Div reportSection() {
        Map<ReportPeriod, String> options = new LinkedHashMap<>();
        for (ReportPeriod period : ReportPeriod.values()) {
            options.put(period, period.label());
        }
        SegmentedControl<ReportPeriod> selector =
                new SegmentedControl<>("Periode laporan", options, ReportPeriod.WEEKLY);
        selector.addValueChangeListener(this::renderReport);

        reportBody.addClassName("dw-report-body");
        renderReport(ReportPeriod.WEEKLY);
        return Ui.section("Laporan progres", "Pilih periode untuk melihat ringkasan kalori, latihan, dan aktivitasmu.",
                selector, reportBody);
    }

    private void renderReport(ReportPeriod period) {
        reportBody.removeAll();
        ProgressReport report = reportUseCase.build(user.getId(), period, today());

        Paragraph range = Ui.muted(report.period().label() + ": " + presenter.formatRange(report.range()));

        Div cards = new Div(
                Ui.statCard("Kalori masuk", presenter.formatKcal(report.caloriesIn()),
                        "Target " + presenter.formatKcal(report.calorieTarget()), "sky"),
                Ui.statCard("Kalori terbakar", presenter.formatKcal(report.caloriesBurned()),
                        "Bersih " + presenter.formatKcal(report.netCalories()), "pink"),
                Ui.statCard("Hari latihan", report.workoutDays() + " / " + report.workoutTarget(),
                        "target periode ini", "mint"),
                Ui.statCard("Lari dan jalan", presenter.formatKm(report.distanceKm()),
                        "Pace rata-rata " + presenter.formatPace(report.avgPaceSecondsPerKm()), "sand"));
        cards.addClassName("dw-stat-grid");

        Div bars = new Div(
                Ui.progress("Kalori masuk", presenter.formatPercent(report.caloriesIn(), report.calorieTarget()),
                        presenter.percent(report.caloriesIn(), report.calorieTarget())),
                Ui.progress("Hari latihan", report.workoutDays() + " dari " + report.workoutTarget(),
                        presenter.percent(report.workoutDays(), report.workoutTarget())),
                Ui.progress("Jarak", presenter.formatKm(report.distanceKm()) + " dari "
                                + presenter.formatKm(report.distanceTargetKm()),
                        presenter.percent(report.distanceKm(), report.distanceTargetKm())),
                Ui.progress("Langkah", presenter.formatNumber(report.steps()) + " dari "
                                + presenter.formatNumber(report.stepsTarget()),
                        presenter.percent(report.steps(), report.stepsTarget())));
        bars.addClassName("dw-progress-list");

        boolean daily = period == ReportPeriod.DAILY;
        H3 chartTitle = new H3(daily ? "Kalori masuk per waktu makan" : "Kalori masuk dan terbakar");
        chartTitle.addClassName("dw-subtitle");
        Div legend = new Div(Ui.chip("Masuk", "sky"));
        if (!daily) {
            legend.add(Ui.chip("Terbakar", "pink"));
        }
        legend.addClassName("dw-legend");

        reportBody.add(range, cards, bars, chartTitle, legend, new MiniBarChart(report.buckets(), !daily));
    }
}
