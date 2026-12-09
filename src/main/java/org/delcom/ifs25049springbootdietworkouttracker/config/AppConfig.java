package org.delcom.ifs25049springbootdietworkouttracker.config;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.ai.ClaudeFoodScanner;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.ai.JdkHttpTransport;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.ai.NoopFoodScanner;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.presenter.HealthPresenter;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.JdbcActivityLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.JdbcHealthProfileRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.JdbcMealLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.JdbcReminderRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.JdbcWorkoutLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.SchemaInitializer;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.SqlExecutor;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.security.CookieSigner;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.storage.FileStorage;
import org.delcom.ifs25049springbootdietworkouttracker.domain.port.IFoodScanner;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IActivityLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IHealthProfileRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IMealLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IReminderRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IWorkoutLogRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.ActivityUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.AuthUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.DietUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.HealthProfileUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.ReminderUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.ReportUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.UserUseCase;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.WorkoutUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;
import java.time.Clock;
import java.time.ZoneId;

/**
 * Composition root Spring: merakit dependency antar-layer.
 */
@Configuration
public class AppConfig {

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public SqlExecutor sqlExecutor(DataSource dataSource) {
        return new SqlExecutor(dataSource);
    }

    @Bean
    public IHealthProfileRepository healthProfileRepository(SqlExecutor sql) {
        return new JdbcHealthProfileRepository(sql);
    }

    @Bean
    public IWorkoutLogRepository workoutLogRepository(SqlExecutor sql) {
        return new JdbcWorkoutLogRepository(sql);
    }

    @Bean
    public IActivityLogRepository activityLogRepository(SqlExecutor sql) {
        return new JdbcActivityLogRepository(sql);
    }

    @Bean
    public IMealLogRepository mealLogRepository(SqlExecutor sql) {
        return new JdbcMealLogRepository(sql);
    }

    @Bean
    public IReminderRepository reminderRepository(SqlExecutor sql) {
        return new JdbcReminderRepository(sql);
    }

    @Bean
    public IFoodScanner foodScanner(
            @Value("${app.anthropic-api-key:}") String apiKey,
            @Value("${app.anthropic-model:claude-sonnet-5-5}") String model
    ) {
        if (apiKey == null || apiKey.isBlank()) {
            return new NoopFoodScanner();
        }
        return new ClaudeFoodScanner(apiKey, model, new JdkHttpTransport());
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository) {
        return new AuthUseCase(userRepository);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository userRepository) {
        return new UserUseCase(userRepository);
    }

    @Bean
    public HealthProfileUseCase healthProfileUseCase(IHealthProfileRepository repository) {
        return new HealthProfileUseCase(repository);
    }

    @Bean
    public WorkoutUseCase workoutUseCase(IWorkoutLogRepository logs, HealthProfileUseCase profiles) {
        return new WorkoutUseCase(logs, profiles);
    }

    @Bean
    public ActivityUseCase activityUseCase(IActivityLogRepository logs, HealthProfileUseCase profiles) {
        return new ActivityUseCase(logs, profiles);
    }

    @Bean
    public DietUseCase dietUseCase(IMealLogRepository meals, HealthProfileUseCase profiles, IFoodScanner scanner) {
        return new DietUseCase(meals, profiles, scanner);
    }

    @Bean
    public ReminderUseCase reminderUseCase(IReminderRepository repository) {
        return new ReminderUseCase(repository);
    }

    @Bean
    public ReportUseCase reportUseCase(
            IMealLogRepository meals,
            IWorkoutLogRepository workouts,
            IActivityLogRepository activities,
            HealthProfileUseCase profiles
    ) {
        return new ReportUseCase(meals, workouts, activities, profiles);
    }

    @Bean
    public HealthPresenter healthPresenter() {
        return new HealthPresenter();
    }

    /** Jam sistem dengan zona waktu pengguna, supaya "hari ini" benar walau server memakai UTC. */
    @Bean
    public Clock appClock(@Value("${app.timezone:Asia/Jakarta}") String timezone) {
        return Clock.system(ZoneId.of(timezone));
    }

    @Bean
    public CookieSigner cookieSigner(@Value("${app.secret:}") String secret) {
        CookieSigner signer = new CookieSigner(secret);
        AuthSession.configure(signer);
        return signer;
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir:uploads}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public ApplicationRunner seedRootAdmin(
            AuthUseCase authUseCase,
            @Value("${app.root-username:admin}") String rootUsername,
            @Value("${app.root-password:admin}") String rootPassword
    ) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    @Bean
    public WebMvcConfigurer uploadResourceConfigurer(FileStorage fileStorage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                String location = fileStorage.root().toUri().toString();
                if (!location.endsWith("/")) {
                    location = location + "/";
                }
                registry.addResourceHandler("/uploads/**").addResourceLocations(location);
            }
        };
    }
}
