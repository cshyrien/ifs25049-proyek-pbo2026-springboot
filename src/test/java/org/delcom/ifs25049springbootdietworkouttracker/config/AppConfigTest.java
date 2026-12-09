package org.delcom.ifs25049springbootdietworkouttracker.config;

import org.delcom.ifs25049springbootdietworkouttracker.adapter.ai.ClaudeFoodScanner;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.ai.NoopFoodScanner;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.repository.SqlExecutor;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.security.CookieSigner;
import org.delcom.ifs25049springbootdietworkouttracker.adapter.storage.FileStorage;
import org.delcom.ifs25049springbootdietworkouttracker.domain.port.IFoodScanner;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.AuthUseCase;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AppConfigTest {

    @TempDir
    Path tempDir;

    @Test
    void wiresBeans() throws Exception {
        AppConfig config = new AppConfig();
        DataSource dataSource = createDataSource();

        IUserRepository userRepository = config.userRepository(dataSource);
        SqlExecutor sql = config.sqlExecutor(dataSource);
        var profileRepository = config.healthProfileRepository(sql);
        var workoutRepository = config.workoutLogRepository(sql);
        var activityRepository = config.activityLogRepository(sql);
        var mealRepository = config.mealLogRepository(sql);
        var reminderRepository = config.reminderRepository(sql);
        IFoodScanner scanner = config.foodScanner("", "model");
        AuthUseCase authUseCase = config.authUseCase(userRepository);
        var profiles = config.healthProfileUseCase(profileRepository);

        assertNotNull(userRepository);
        assertNotNull(config.userUseCase(userRepository));
        assertNotNull(config.workoutUseCase(workoutRepository, profiles));
        assertNotNull(config.activityUseCase(activityRepository, profiles));
        assertNotNull(config.dietUseCase(mealRepository, profiles, scanner));
        assertNotNull(config.reminderUseCase(reminderRepository));
        assertNotNull(config.reportUseCase(mealRepository, workoutRepository, activityRepository, profiles));
        assertNotNull(config.healthPresenter());
        assertInstanceOf(NoopFoodScanner.class, scanner);
        assertInstanceOf(ClaudeFoodScanner.class, config.foodScanner("kunci", "model"));
        assertInstanceOf(CookieSigner.class, config.cookieSigner("rahasia"));

        Clock clock = config.appClock("Asia/Jakarta");
        assertEquals("Asia/Jakarta", clock.getZone().getId());

        FileStorage fileStorage = config.fileStorage(tempDir.toString());
        assertNotNull(fileStorage);

        config.seedRootAdmin(authUseCase, "admin", "admin")
                .run(new DefaultApplicationArguments());

        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class);
        var registration = mock(org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration.class);
        when(registry.addResourceHandler(anyString())).thenReturn(registration);
        when(registration.addResourceLocations(anyString())).thenReturn(registration);
        config.uploadResourceConfigurer(fileStorage).addResourceHandlers(registry);
        verify(registry).addResourceHandler("/uploads/**");
        verify(registration).addResourceLocations(anyString());
    }

    private DataSource createDataSource() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:appconfig_" + System.nanoTime() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        dataSource.setUser("sa");
        dataSource.setPassword("");
        return dataSource;
    }
}
