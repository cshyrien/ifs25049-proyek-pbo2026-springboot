package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.presenter.HealthPresenter;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.HealthProfile;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.HealthProfileUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.InputParser;

import java.time.DayOfWeek;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Data tubuh dan target: kalori harian, latihan per minggu, jarak, langkah, dan cheat day. */
@Route(value = "goals", layout = MainLayout.class)
@PageTitle("Target Saya")
public class GoalsView extends Div {
    private final HealthProfileUseCase profiles;
    private final HealthPresenter presenter;
    private User user;

    public GoalsView(IUserRepository userRepository, HealthProfileUseCase profiles, HealthPresenter presenter) {
        this.profiles = profiles;
        this.presenter = presenter;
        addClassName("dw-page");
        Optional<User> current = AuthSession.currentUser(userRepository);
        if (current.isPresent()) {
            user = current.get();
            render();
        }
    }

    private void render() {
        removeAll();
        HealthProfile profile = profiles.getOrCreate(user.getId());
        H1 title = new H1("Target dan Data Tubuh");
        title.addClassName("dw-page-title");

        Div bmi = Ui.statCard("BMI", String.format("%.1f", profile.bmi()),
                presenter.bmiCategory(profile.bmi()), "sky");
        bmi.addClassName("dw-stat--inline");

        TextField weight = field("Berat badan (kg)", String.valueOf(profile.getWeightKg()));
        TextField height = field("Tinggi badan (cm)", String.valueOf(profile.getHeightCm()));
        TextField calories = field("Target kalori harian (kkal)", String.valueOf(profile.getDailyCalorieTarget()));
        calories.setHelperText("Minimal 1.200 kkal demi kesehatan");
        TextField workouts = field("Target latihan per minggu (hari)", String.valueOf(profile.getWeeklyWorkoutTarget()));
        TextField distance = field("Target jarak per minggu (km)", String.valueOf(profile.getWeeklyDistanceTargetKm()));
        TextField steps = field("Target langkah harian", String.valueOf(profile.getDailyStepsTarget()));
        TextField snack = field("Batas kalori camilan per hari (kkal)", String.valueOf(profile.getSnackCalorieLimit()));

        Map<DayOfWeek, String> days = new LinkedHashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            days.put(day, presenter.dayName(day).substring(0, 3));
        }
        SegmentedControl<DayOfWeek> cheat = new SegmentedControl<>("Hari cheat day", days, profile.getCheatDay());

        Button save = new Button("Simpan target", event -> {
            try {
                profiles.update(
                        user.getId(),
                        InputParser.parseDecimal(weight.getValue(), "Berat badan"),
                        InputParser.parseDecimal(height.getValue(), "Tinggi badan"),
                        InputParser.parseInteger(calories.getValue(), "Target kalori"),
                        InputParser.parseInteger(workouts.getValue(), "Target latihan"),
                        InputParser.parseDecimal(distance.getValue(), "Target jarak"),
                        InputParser.parseInteger(steps.getValue(), "Target langkah"),
                        cheat.getValue(),
                        InputParser.parseInteger(snack.getValue(), "Batas camilan"));
                Ui.success("Target tersimpan");
                render();
            } catch (ValidationException ex) {
                Ui.error(ex.getMessage());
            }
        });
        save.addClassName("dw-btn");

        Div form = PageCard.wrap(false, weight, height, calories, workouts, distance, steps, snack,
                Ui.muted("Cheat day: hari bebas makan. Aturan camilan dan batas kalori tidak berlaku."), cheat, save);
        form.addClassName("dw-form");
        add(title, bmi, form);
    }

    private static TextField field(String label, String value) {
        TextField field = new TextField(label);
        field.setValue(value);
        return field;
    }
}
