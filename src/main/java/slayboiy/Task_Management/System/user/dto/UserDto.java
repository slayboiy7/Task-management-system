package slayboiy.Task_Management.System.user.dto;

import slayboiy.Task_Management.System.user.Role;
import slayboiy.Task_Management.System.user.UserEntity;

public record UserDto(
        Long id,
        String email,
        Role role,
        String firstName,
        String lastName,
        String avatarUrl
) {
    public static UserDto from(UserEntity user) {
        String avatarUrl = user.getAvatar() == null
                ? null
                : "/api/users/" + user.getId() + "/avatar?v=" + user.getAvatarUpdatedAt();

        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getFirstName(),
                user.getLastName(),
                avatarUrl
        );
    }
}
