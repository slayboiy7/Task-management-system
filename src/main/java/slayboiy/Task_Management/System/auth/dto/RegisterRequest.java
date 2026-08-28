package slayboiy.Task_Management.System.auth.dto;

public record RegisterRequest(
        String firstName,
        String lastName,
        String email,
        String password
) {
}
