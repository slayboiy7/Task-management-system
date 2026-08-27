package slayboiy.Task_Management.System.security;

public record UserDto(
        Long id,
        String email,
        Role role,
        String firstName,
        String lastName
) {
    public static UserDto from(UserEntity user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getFirstName(),
                user.getLastName()
        );
    }

}
