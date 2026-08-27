package slayboiy.Task_Management.System.security;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already in use.");
        }

        UserEntity newUser = new UserEntity(
                request.email(),
                passwordEncoder.encode(request.password()),
                Role.EMPLOYEE,
                request.firstName(),
                request.lastName()
        );

        userRepository.save(newUser);
    }
}
