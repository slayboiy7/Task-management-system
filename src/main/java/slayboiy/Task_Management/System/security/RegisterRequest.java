package slayboiy.Task_Management.System.security;

public record RegisterRequest(
        String firstName,
        String lastName,
        String email,
        String password
) {
}
