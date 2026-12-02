package slayboiy.Task_Management.System.user;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            System.out.println("No users found. Seeding initial users...");

            UserEntity admin = new UserEntity(
                    "admin@test.com",
                    passwordEncoder.encode("password"),
                    Role.ADMIN,
                    "Vadim",
                    "Gornostaev"
            );
            userRepository.save(admin);

            UserEntity manager = new UserEntity(
                    "manager@test.com",
                    passwordEncoder.encode("password"),
                    Role.MANAGER,
                    "Dmitriy",
                    "Piankov"
            );
            userRepository.save(manager);

            UserEntity employee = new UserEntity(
                    "employee@test.com",
                    passwordEncoder.encode("password"),
                    Role.EMPLOYEE,
                    "Artem",
                    "Shuchalin"
            );
            userRepository.save(employee);

            System.out.println("Initial users seeded successfully!");
        }
    }
}
