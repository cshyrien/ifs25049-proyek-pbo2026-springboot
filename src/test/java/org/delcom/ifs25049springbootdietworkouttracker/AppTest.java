package org.delcom.ifs25049springbootdietworkouttracker;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.presenter.HealthPresenter;
import org.delcom.ifs25049springbootdietworkouttracker.domain.port.IFoodScanner;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IMealLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.AuthUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.DietUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.ReportUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.UserUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.WorkoutUseCase;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "app.anthropic-api-key=")
class AppTest {

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IMealLogRepository mealLogRepository;

    @Autowired
    private AuthUseCase authUseCase;

    @Autowired
    private UserUseCase userUseCase;

    @Autowired
    private DietUseCase dietUseCase;

    @Autowired
    private WorkoutUseCase workoutUseCase;

    @Autowired
    private ReportUseCase reportUseCase;

    @Autowired
    private HealthPresenter healthPresenter;

    @Autowired
    private IFoodScanner foodScanner;

    @Test
    void contextLoadsAndWiresCleanArchitectureBeans() {
        assertNotNull(userRepository);
        assertNotNull(mealLogRepository);
        assertNotNull(authUseCase);
        assertNotNull(userUseCase);
        assertNotNull(dietUseCase);
        assertNotNull(workoutUseCase);
        assertNotNull(reportUseCase);
        assertNotNull(healthPresenter);
    }

    @Test
    void foodScannerIsDisabledWithoutApiKey() {
        assertFalse(foodScanner.isAvailable());
    }

    @Test
    void mainDelegatesToSpringApplicationRun() throws Exception {
        ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
        try (MockedStatic<SpringApplication> mocked = mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(
                    eq(App.class),
                    any(String[].class)
            )).thenReturn(context);

            App.main(new String[]{"--server.port=0"});

            mocked.verify(() -> SpringApplication.run(
                    eq(App.class),
                    any(String[].class)
            ));
        }
    }
}
