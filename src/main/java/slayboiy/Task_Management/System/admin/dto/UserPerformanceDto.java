package slayboiy.Task_Management.System.admin.dto;

import slayboiy.Task_Management.System.user.Role;

public record UserPerformanceDto(
        int rank,
        Long userId,
        String email,
        String firstName,
        String lastName,
        Role role,
        String avatarUrl,
        long completed,
        long completedOnTime,
        long completedLate,
        double onTimeRate
) {
}
