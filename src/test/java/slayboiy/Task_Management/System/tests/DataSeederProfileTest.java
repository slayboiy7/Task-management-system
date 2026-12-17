package slayboiy.Task_Management.System.tests;

import org.assertj.core.api.Assertions;
import org.mockito.Mockito;

import slayboiy.Task_Management.System.user.DataSeeder;
import slayboiy.Task_Management.System.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class DataSeederProfileTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(DataSeeder.class)
            .withBean(UserRepository.class, () -> mock(UserRepository.class))
            .withBean(PasswordEncoder.class, () -> mock(PasswordEncoder.class));

    @Test
    void defaultProfileDoesNotEnableDemoAccounts() {
        contextRunner.withPropertyValues("spring.profiles.active=default")
                .run(context -> assertThat(context).doesNotHaveBean(DataSeeder.class));
    }

    @Test
    void demoProfileEnablesDemoAccounts() {
        contextRunner.withPropertyValues("spring.profiles.active=demo")
                .run(context -> assertThat(context).hasSingleBean(DataSeeder.class));
    }
}
