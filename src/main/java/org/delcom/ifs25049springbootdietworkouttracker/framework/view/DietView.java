package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.presenter.HealthPresenter;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.storage.FileStorage;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.AllowedSnack;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.DailyDiet;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealLog;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealResult;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealRule;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.MealType;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ScannedFoodItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.EntityNotFoundException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ScanException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.guide.CleanEatingGuide;
import org.delcom.ifs25049springbootdietworkouttracker.domain.guide.SnackGuide;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.DietUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.HealthProfileUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.InputParser;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;

/** Tracker diet: kalori harian, pindai foto makanan, panduan clean eating, camilan, dan cheat day. */
@Route(value = "diet", layout = MainLayout.class)
@PageTitle("Diet")
public class DietView extends Div {
    private final DietUseCase dietUseCase;
    private final HealthProfileUseCase profiles;
    private final FileStorage fileStorage;
    private final HealthPresenter presenter;
    private final Clock clock;
    private User user;

    public DietView(
            IUserRepository userRepository,
            DietUseCase dietUseCase,
            HealthProfileUseCase profiles,
            FileStorage fileStorage,
            HealthPresenter presenter,
            Clock clock
    ) {
        this.dietUseCase = dietUseCase;
        this.profiles = profiles;
        this.fileStorage = fileStorage;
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
        H1 title = new H1("Diet Tracker");
        title.addClassName("dw-page-title");
        DailyDiet diet = dietUseCase.summary(user.getId(), today());
        add(title, Ui.muted(presenter.formatDate(today())), summarySection(diet), actionsSection(),
                guideSection(diet), mealsSection(), snackSection());
    }

    // ---------- ringkasan ----------

    private Div summarySection(DailyDiet diet) {
        Div content = new Div();
        if (diet.cheatDay()) {
            Span text = new Span("Hari ini cheat day: bebas makan apa saja. Batas kalori dan aturan camilan tidak berlaku.");
            Div alert = new Div(text);
            alert.addClassNames("dw-alert", "dw-alert--cheat");
            content.add(alert);
        }
        boolean over = diet.remaining() < 0;
        Div cards = new Div(
                Ui.statCard("Target harian", presenter.formatKcal(diet.target()), "dari halaman Target", "sky"),
                Ui.statCard("Sudah dimakan", presenter.formatKcal(diet.consumed()),
                        presenter.formatPercent(diet.consumed(), diet.target()) + " dari target", "mint"),
                Ui.statCard(over ? "Kelebihan" : "Kurang berapa lagi",
                        diet.cheatDay() ? "Bebas" : presenter.formatKcal(Math.abs(diet.remaining())),
                        presenter.remainingText(diet), over && !diet.cheatDay() ? "pink" : "sand"));
        cards.addClassName("dw-stat-grid");
        content.add(cards, PageCard.wrap(false, Ui.progress("Asupan kalori hari ini",
                presenter.formatKcal(diet.consumed()) + " / " + presenter.formatKcal(diet.target()),
                presenter.percent(diet.consumed(), diet.target()))));

        Div chips = new Div();
        chips.addClassName("dw-legend");
        for (MealType type : MealType.values()) {
            chips.add(Ui.chip(type.label() + ": " + presenter.formatKcal(diet.byMeal().get(type)), "sky"));
        }
        content.add(chips);
        return Ui.section("Kalori hari ini", null, content);
    }

    private Div actionsSection() {
        Button scan = new Button("Pindai foto makanan", event -> openScanDialog());
        scan.addClassName("dw-btn");
        Button manual = new Button("Tambah manual", event -> openManualDialog());
        manual.addClassNames("dw-btn", "dw-btn--ghost");
        Div row = new Div(scan, manual);
        row.addClassName("dw-hero-actions");
        return Ui.section("Catat makanan", dietUseCase.scannerAvailable()
                ? "Foto makananmu untuk mendapat perkiraan kalori tiap item."
                : "Pemindaian foto belum aktif (butuh LLM_API_KEY). Kamu tetap bisa mencatat manual.", row);
    }


    // ---------- panduan ----------

    private Div guideSection(DailyDiet diet) {
        Div todayList = new Div();
        todayList.addClassName("dw-card");
        for (MealRule rule : dietUseCase.guideFor(user.getId(), today())) {
            Span name = new Span(rule.mealType().label());
            name.addClassName("dw-row-title");
            Span requirement = new Span(rule.requirement());
            Div info = new Div(name, requirement);
            info.addClassName("dw-row-info");
            int eaten = diet.byMeal().get(rule.mealType());
            Div actions = new Div(rule.free()
                    ? Ui.chip("Bebas", "pink")
                    : Ui.chip("Target " + presenter.formatKcal(rule.targetCalories()), "sky"));
            if (eaten > 0) {
                actions.add(Ui.chip("Tercatat " + presenter.formatKcal(eaten), "mint"));
            }
            actions.addClassName("dw-row-actions");
            Div row = new Div(info, actions);
            row.addClassName("dw-row");
            todayList.add(row);
        }

        HealthProfile profile = profiles.getOrCreate(user.getId());
        Div schedule = new Div();
        schedule.addClassName("dw-card");
        schedule.setVisible(false);
        for (DayOfWeek day : DayOfWeek.values()) {
            H3 dayTitle = new H3(presenter.dayName(day) + (day == profile.getCheatDay() ? " (cheat day)" : ""));
            dayTitle.addClassName("dw-subtitle");
            schedule.add(dayTitle);
            for (MealRule rule : CleanEatingGuide.forDay(day, profile.getCheatDay())) {
                Span line = new Span(rule.mealType().label() + ": " + rule.requirement());
                line.addClassName("dw-line");
                schedule.add(line);
            }
        }
        Button toggle = new Button("Lihat jadwal seminggu");
        toggle.addClassName("dw-btn-small");
        toggle.addClickListener(event -> {
            schedule.setVisible(!schedule.isVisible());
            toggle.setText(schedule.isVisible() ? "Sembunyikan jadwal" : "Lihat jadwal seminggu");
        });
        return Ui.section("Panduan clean eating hari ini", "Sarapan selalu memuat telur rebus, sayur, dan protein.",
                todayList, toggle, schedule);
    }

    private Div snackSection() {
        HealthProfile profile = profiles.getOrCreate(user.getId());
        Div allowed = new Div();
        allowed.addClassName("dw-legend");
        for (AllowedSnack snack : SnackGuide.allowed()) {
            allowed.add(Ui.chip(snack.name() + " (" + snack.calories() + " kkal)", "mint"));
        }
        Div avoid = new Div();
        avoid.addClassName("dw-legend");
        for (String item : SnackGuide.avoid()) {
            avoid.add(Ui.chip(item, "pink"));
        }
        H3 allowedTitle = new H3("Boleh dikonsumsi");
        allowedTitle.addClassName("dw-subtitle");
        H3 avoidTitle = new H3("Sebaiknya dihindari");
        avoidTitle.addClassName("dw-subtitle");
        Div card = PageCard.wrap(false, allowedTitle, allowed, avoidTitle, avoid);
        return Ui.section("Aturan camilan",
                "Batas camilan " + presenter.formatKcal(profile.getSnackCalorieLimit())
                        + " per hari. Di cheat day semuanya bebas.", card);
    }

 // ---------- daftar makanan ----------

        private Div mealsSection() {
            List<MealLog> allMeals = dietUseCase.mealsOn(user.getId(), today());
            Div content = new Div();
            if (allMeals.isEmpty()) {
                content.add(PageCard.wrap(false, Ui.muted("Belum ada makanan tercatat hari ini.")));
                return Ui.section("Makanan hari ini", null, content);
            }

        TextField searchField = new TextField("Cari makanan");
        searchField.setPlaceholder("Ketik nama makanan...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.EAGER);

        ComboBox<String> filterBox = new ComboBox<>("Filter waktu makan");
        filterBox.setItems("Semua", "Sarapan", "Makan Siang", "Makan Malam", "Camilan");
        filterBox.setValue("Semua");

        ComboBox<String> sortBox = new ComboBox<>("Urutkan");
        sortBox.setItems("Terbaru", "Terlama", "Kalori tertinggi", "Kalori terendah");
        sortBox.setValue("Terbaru");

        Div toolbar = new Div(searchField, filterBox, sortBox);
        toolbar.addClassName("dw-form-row");
        toolbar.getStyle()
                .set("display", "flex")
                .set("flex-wrap", "wrap")
                .set("gap", "0.75rem")
                .set("margin-bottom", "1rem");

        Div listContainer = new Div();

        Runnable refreshList = () -> {
            listContainer.removeAll();
            String query = searchField.getValue() == null ? "" : searchField.getValue().trim().toLowerCase(Locale.ROOT);
            String selectedFilter = filterBox.getValue() == null ? "Semua" : filterBox.getValue();
            String selectedSort = sortBox.getValue() == null ? "Terbaru" : sortBox.getValue();

            Comparator<MealLog> comparator = switch (selectedSort) {
                case "Terlama" -> Comparator.comparingInt(MealLog::id);
                case "Kalori tertinggi" -> Comparator.comparingInt(MealLog::calories).reversed();
                case "Kalori terendah" -> Comparator.comparingInt(MealLog::calories);
                default -> Comparator.comparingInt(MealLog::id).reversed();
            };

            List<MealLog> filtered = allMeals.stream()
                    .filter(m -> query.isEmpty() || m.foodName().toLowerCase(Locale.ROOT).contains(query))
                    .filter(m -> selectedFilter.equals("Semua") || m.mealType().label().equalsIgnoreCase(selectedFilter))
                    .sorted(comparator)
                    .toList();

            if (filtered.isEmpty()) {
                listContainer.add(PageCard.wrap(false, Ui.muted("Tidak ada makanan yang cocok dengan pencarian/filter.")));
                return;
            }

            Div card = new Div();
            card.addClassName("dw-card");
            for (MealLog meal : filtered) {
                card.add(mealRow(meal));
            }
            listContainer.add(card);
        };

        searchField.addValueChangeListener(e -> refreshList.run());
        filterBox.addValueChangeListener(e -> refreshList.run());
        sortBox.addValueChangeListener(e -> refreshList.run());
        refreshList.run();

        content.add(toolbar, listContainer);
        return Ui.section("Makanan hari ini", null, content);
    }

    private Div mealRow(MealLog meal) {
        Div info = new Div();
        info.addClassName("dw-row-info");
        if (meal.photoPath() != null && !meal.photoPath().isBlank()) {
            String url = "/uploads/" + meal.photoPath();
            Image image = new Image(url, "");
            image.addClassName("dw-thumb");
            Button thumb = new Button(image);
            thumb.addClassName("dw-thumb-button");
            thumb.getElement().setAttribute("aria-label", "Perbesar foto " + meal.foodName());
            thumb.addClickListener(event -> ImagePreviewDialog.open(url, "Foto " + meal.foodName()));
            info.add(thumb);
        }
        Span name = new Span(meal.foodName());
        name.addClassName("dw-row-title");
        Span kcal = new Span(meal.mealType().label() + " \u00b7 " + presenter.formatKcal(meal.calories()));
        kcal.addClassName("dw-muted");
        Div text = new Div(name, kcal);
        text.addClassName("dw-row-info");
        info.add(text);

        Div actions = new Div();
        actions.addClassName("dw-row-actions");
        if (meal.scanned()) {
            actions.add(Ui.chip("Hasil pindai", "sky"));
        }
        Button delete = new Button("Hapus", event -> Ui.confirmDelete(meal.foodName(), () -> {
            try {
                dietUseCase.delete(user.getId(), meal.id());
                Ui.success("Makanan dihapus");
                render();
            } catch (EntityNotFoundException | ValidationException ex) {
                Ui.error(ex.getMessage());
            }
        }));
        delete.addClassName("dw-btn-small");
        actions.add(delete);

        Div row = new Div(info, actions);
        row.addClassName("dw-row");
        return row;
    }


    // ---------- dialog ----------

    private MealType defaultMeal() {
        int hour = LocalTime.now(clock).getHour();
        if (hour < 11) {
            return MealType.BREAKFAST;
        }
        if (hour < 15) {
            return MealType.LUNCH;
        }
        if (hour < 18) {
            return MealType.SNACK;
        }
        return MealType.DINNER;
    }

    private SegmentedControl<MealType> mealSelector() {
        Map<MealType, String> options = new LinkedHashMap<>();
        for (MealType type : MealType.values()) {
            options.put(type, type.label());
        }
        return new SegmentedControl<>("Waktu makan", options, defaultMeal());
    }

    private void openManualDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Tambah makanan manual");
        dialog.addClassName("dw-dialog");
        SegmentedControl<MealType> meal = mealSelector();
        TextField name = new TextField("Nama makanan");
        TextField kcal = new TextField("Kalori (kkal)");
        Button save = new Button("Simpan", event -> {
            try {
                int calories = InputParser.parseInteger(kcal.getValue(), "Kalori");
                MealResult result = dietUseCase.addMeal(user.getId(), today(), meal.getValue(),
                        name.getValue(), calories, null, false);
                dialog.close();
                Ui.success(result.meal().foodName() + " tersimpan");
                result.warnings().forEach(Ui::warn);
                render();
            } catch (ValidationException ex) {
                Ui.error(ex.getMessage());
            }
        });
        save.addClassName("dw-btn");
        Button cancel = new Button("Batal", event -> dialog.close());
        Div content = new Div(meal, name, kcal);
        content.addClassName("dw-form");
        dialog.add(content);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    /** Satu baris hasil pindai yang bisa diedit sebelum disimpan. */
    private record ScanRow(TextField name, TextField kcal, Div container) {
    }

    private void openScanDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Pindai foto makanan");
        dialog.addClassName("dw-dialog");

        SegmentedControl<MealType> meal = mealSelector();
        byte[][] photoData = new byte[1][];
        String[] photoName = new String[1];
        Upload upload = new Upload(UploadHandler.inMemory((metadata, bytes) -> {
            photoName[0] = metadata.fileName();
            photoData[0] = bytes;
        }));
        upload.setAcceptedMimeTypes("image/png", "image/jpeg", "image/webp");
        upload.setAcceptedFileExtensions(".png", ".jpg", ".jpeg", ".webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(4 * 1024 * 1024);

        Div results = new Div();
        results.addClassName("dw-form");
        List<ScanRow> rows = new ArrayList<>();
        Button save = new Button("Simpan semua");
        save.addClassName("dw-btn");
        save.setVisible(false);

        ProgressBar scanProgress = new ProgressBar();
        scanProgress.setIndeterminate(true);
        scanProgress.setVisible(false);
        scanProgress.setWidthFull();

        Button scan = new Button("Pindai");
        scan.addClickListener(event -> {
            if (!dietUseCase.scannerAvailable()) {
                Ui.warn("Pemindaian foto belum aktif. Isi LLM_API_KEY, atau tambah makanan secara manual.");
                return;
            }
            if (photoData[0] == null) {
                Ui.error("Pilih foto makanan terlebih dahulu");
                return;
            }
            scanProgress.setVisible(true);
            scan.setEnabled(false);
            try {
                List<ScannedFoodItem> items = dietUseCase.scan(photoData[0], mimeOf(photoName[0]));
                results.removeAll();
                rows.clear();
                for (ScannedFoodItem item : items) {
                    addScanRow(results, rows, item);
                }
                save.setVisible(true);
                Ui.success(items.size() + " item terdeteksi. Periksa dan ubah bila perlu.");
            } catch (ScanException ex) {
                Ui.error(ex.getMessage());
            } finally {
                scanProgress.setVisible(false);
                scan.setEnabled(true);
            }
        });
        scan.addClassNames("dw-btn", "dw-btn--ghost");

        save.addClickListener(event -> saveScanned(dialog, meal.getValue(), photoName[0], photoData[0], rows));
        Button cancel = new Button("Batal", event -> dialog.close());

        Div content = new Div(meal, upload, scan, scanProgress,
                Ui.muted("Hasil pindai berupa perkiraan, bukan angka gizi pasti."), results);
        content.addClassName("dw-form");
        dialog.add(content);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private void addScanRow(Div results, List<ScanRow> rows, ScannedFoodItem item) {
        TextField name = new TextField("Makanan");
        name.setValue(item.portion().isBlank() ? item.name() : item.name() + " (" + item.portion() + ")");
        TextField kcal = new TextField("Kalori (kkal)");
        kcal.setValue(String.valueOf(item.calories()));
        Div container = new Div(name, kcal);
        container.addClassName("dw-form-row");
        ScanRow row = new ScanRow(name, kcal, container);
        Button remove = new Button("Hapus", event -> {
            rows.remove(row);
            results.remove(container);
        });
        remove.addClassName("dw-btn-small");
        container.add(remove);
        rows.add(row);
        results.add(container);
    }

    private void saveScanned(Dialog dialog, MealType type, String fileName, byte[] data, List<ScanRow> rows) {
        if (rows.isEmpty()) {
            Ui.error("Tidak ada item untuk disimpan");
            return;
        }
        try {
            List<Integer> calories = new ArrayList<>();
            for (ScanRow row : rows) {
                if (row.name().getValue().isBlank()) {
                    Ui.error("Nama makanan tidak boleh kosong");
                    return;
                }
                calories.add(InputParser.parseInteger(row.kcal().getValue(), "Kalori"));
            }
            String path = fileStorage.store("meals", fileName, new ByteArrayInputStream(data));
            List<String> warnings = new ArrayList<>();
            for (int i = 0; i < rows.size(); i++) {
                MealResult result = dietUseCase.addMeal(user.getId(), today(), type,
                        rows.get(i).name().getValue(), calories.get(i), path, true);
                warnings.addAll(result.warnings());
            }
            dialog.close();
            Ui.success(rows.size() + " item makanan tersimpan");
            warnings.forEach(Ui::warn);
            render();
        } catch (ValidationException | IOException ex) {
            Ui.error(ex.getMessage());
        }
    }

    private static String mimeOf(String fileName) {
        String lower = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        return null;
    }
}
